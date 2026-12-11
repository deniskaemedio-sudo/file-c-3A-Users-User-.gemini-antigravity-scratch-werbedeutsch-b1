package com.example.data.ai

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.example.data.local.UserPrefsStore
import com.example.data.model.WordEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.URLEncoder
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Direct REST client for Gemini Developer API (BYOK — user's personal API key).
 * Architecture:
 * - Strict 3.0+ text-model discovery sorted by version DESCENDING (legacy 1.0/1.5/2.0/2.5 & non-text excluded)
 * - Persistent blockedModels blacklist: HTTP 404 or "no longer available" permanently blocks a model and costs 0 attempts
 * - Deterministic fallback chain starting strictly from DataStore selectedModelId:
 *   selectedModelId -> gemini-3.5-flash-lite -> gemini-3.5-flash -> gemini-3.8-flash (max 3 real network attempts, 1500ms pause on 503)
 * - Split timeouts: Light (15s connect / 25s read) vs Heavy Workshop/Audit (15s connect / 50s read)
 * - Zero-thinking budget on fast JSON requests + cooperative HTTP cancellation
 */
class GeminiCloudService(
    private val blockedModelsProvider: suspend () -> Set<String> = { emptySet() },
    private val onBlockModel: suspend (String) -> Unit = {}
) {

    // Light requests: connection test, 1 card scan, master tip, dialog turn, photo collage, model list
    private val lightClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .callTimeout(35, TimeUnit.SECONDS)
        .build()

    // Heavy requests: AI Workshop section generation & dictionary batch audit
    // Shares connection pool & dispatcher with lightClient
    private val heavyClient: OkHttpClient = lightClient.newBuilder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(50, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .callTimeout(65, TimeUnit.SECONDS)
        .build()

    fun close() {
        runCatching { lightClient.dispatcher.cancelAll() }
        runCatching { lightClient.dispatcher.executorService.shutdown() }
        runCatching { lightClient.connectionPool.evictAll() }
    }

    private suspend fun Call.awaitResponse(): Response = suspendCancellableCoroutine { cont ->
        cont.invokeOnCancellation {
            runCatching { cancel() }
        }
        enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (cont.isActive) {
                    cont.resumeWithException(e)
                }
            }

            override fun onResponse(call: Call, response: Response) {
                if (cont.isActive) {
                    cont.resume(response)
                } else {
                    response.close()
                }
            }
        })
    }

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private data class CachedModelsEntry(
        val keyHash: Int,
        val fetchedAtMs: Long,
        val models: List<CloudGeminiModel>
    )

    @Volatile
    private var cachedModelsEntry: CachedModelsEntry? = null

    private suspend fun markModelBlocked(modelId: String) {
        val normalized = modelId.trim().removePrefix("models/").lowercase()
        if (normalized.isBlank()) return
        onBlockModel(normalized)
        cachedModelsEntry?.let { entry ->
            val filtered = entry.models.filterNot { it.id.equals(normalized, ignoreCase = true) }
            if (filtered.size != entry.models.size) {
                cachedModelsEntry = entry.copy(models = filtered)
            }
        }
    }

    /**
     * Fetches the live list of current (3.0+) text generateContent Gemini models available for [apiKey],
     * excluding legacy 1.x/2.x models, non-text models, and any locally blocked 404 models.
     * Sorted strictly by version number DESCENDING (e.g. 3.8, 3.5, 3.0).
     */
    suspend fun listAvailableModels(
        apiKey: String,
        forceRefresh: Boolean = false
    ): AiResult<List<CloudGeminiModel>> = withContext(Dispatchers.IO) {
        val cleanKey = UserPrefsStore.sanitizeApiKey(apiKey)
        if (cleanKey.isEmpty()) {
            return@withContext AiResult.Error(
                kind = GeminiErrorKind.NO_API_KEY,
                userMessage = "API-ключ Gemini не задан. Добавьте бесплатный ключ в Настройках ИИ."
            )
        }

        val blockedNow = blockedModelsProvider()
        val now = System.currentTimeMillis()
        val keyHash = cleanKey.hashCode()
        val cached = cachedModelsEntry
        if (!forceRefresh &&
            cached != null &&
            cached.keyHash == keyHash &&
            (now - cached.fetchedAtMs) < MODELS_CACHE_TTL_MS &&
            cached.models.isNotEmpty()
        ) {
            val filteredCached = cached.models.filterNot { it.id.lowercase() in blockedNow }
            return@withContext AiResult.Success(
                data = filteredCached,
                source = AiSource.CLOUD,
                latencyMs = 1L
            )
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models?pageSize=100"
        val request = Request.Builder()
            .url(url)
            .get()
            .header("x-goog-api-key", cleanKey)
            .header("Accept", "application/json")
            .build()

        val startMs = System.currentTimeMillis()
        try {
            lightClient.newCall(request).awaitResponse().use { response ->
                val elapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val apiErrMsg = extractApiErrorMessage(bodyStr)
                    return@withContext mapHttpError(response.code, apiErrMsg)
                }

                val parsed = parseModelsList(bodyStr, blockedNow)
                cachedModelsEntry = CachedModelsEntry(
                    keyHash = keyHash,
                    fetchedAtMs = System.currentTimeMillis(),
                    models = parsed
                )
                AiResult.Success(
                    data = parsed,
                    source = AiSource.CLOUD,
                    latencyMs = elapsed
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: UnknownHostException) {
            AiResult.Error(
                kind = GeminiErrorKind.NO_INTERNET,
                userMessage = "Нет подключения к сети. Словарь и обычные тренировки работают офлайн.",
                detail = e.localizedMessage.orEmpty()
            )
        } catch (e: SocketTimeoutException) {
            AiResult.Error(
                kind = GeminiErrorKind.SERVER_OVERLOADED,
                userMessage = "Превышено время ожидания сети при загрузке моделей. Проверьте интернет или VPN.",
                detail = "TIMEOUT [models]: ${e.localizedMessage.orEmpty()}"
            )
        } catch (e: IOException) {
            AiResult.Error(
                kind = GeminiErrorKind.NO_INTERNET,
                userMessage = "Ошибка сети при загрузке моделей Gemini. Проверьте интернет или VPN.",
                detail = e.localizedMessage.orEmpty()
            )
        } catch (e: Exception) {
            AiResult.Error(
                kind = GeminiErrorKind.UNKNOWN,
                userMessage = "Не удалось получить список моделей: ${e.localizedMessage ?: "попробуйте снова"}",
                detail = e.toString()
            )
        }
    }

    /**
     * Picks the best non-blocked 3.5+ Lite model (strictly preferring gemini-3.5-flash-lite
     * or the highest-version non-blocked 3.5+ Lite model).
     */
    fun pickFastLite35PlusModel(
        models: List<CloudGeminiModel>,
        blockedModels: Set<String>
    ): String {
        val blockedLower = blockedModels.map { it.lowercase() }.toSet()
        val eligible = models.filter { m ->
            val lower = m.id.lowercase()
            lower !in blockedLower &&
                !UserPrefsStore.isLegacyGeminiModel(m.id) &&
                UserPrefsStore.isVersionAtLeast(m.id, 2, 5)
        }

        // First: exact priority default gemini-2.5-flash-lite or gemini-2.5-flash if present & unblocked
        eligible.firstOrNull {
            it.id.equals(UserPrefsStore.FAST_LITE_GEMINI_MODEL_ID, ignoreCase = true)
        }?.let { return it.id }

        eligible.firstOrNull {
            it.id.equals(UserPrefsStore.DEFAULT_GEMINI_MODEL_ID, ignoreCase = true)
        }?.let { return it.id }

        // Next: first non-blocked 2.5+ Lite or Flash model
        eligible.firstOrNull { it.isLite }?.let { return it.id }
        eligible.firstOrNull { it.isFlash }?.let { return it.id }

        // Fallback to non-blocked default priority model
        return UserPrefsStore.PRIORITY_MODEL_IDS
            .firstOrNull { it.lowercase() !in blockedLower }
            ?: UserPrefsStore.DEFAULT_GEMINI_MODEL_ID
    }

    fun pickBestModel(
        models: List<CloudGeminiModel>,
        blockedModels: Set<String> = emptySet(),
        preferLite: Boolean = false,
        excludeId: String? = null
    ): String? {
        val blockedLower = blockedModels.map { it.lowercase() }.toSet()
        if (preferLite) {
            return pickFastLite35PlusModel(models, blockedLower)
        }
        val eligible = models.filter { m ->
            val lower = m.id.lowercase()
            lower !in blockedLower &&
                !UserPrefsStore.isLegacyGeminiModel(m.id) &&
                (excludeId == null || !m.id.equals(excludeId, ignoreCase = true))
        }
        for (priorityId in UserPrefsStore.PRIORITY_MODEL_IDS) {
            if (excludeId != null && priorityId.equals(excludeId, ignoreCase = true)) continue
            eligible.firstOrNull { it.id.equals(priorityId, ignoreCase = true) }?.let { return it.id }
        }
        return eligible.firstOrNull { it.isFlash && it.isLite }?.id
            ?: eligible.firstOrNull { it.isFlash }?.id
            ?: eligible.firstOrNull()?.id
            ?: UserPrefsStore.PRIORITY_MODEL_IDS.firstOrNull {
                it.lowercase() !in blockedLower &&
                    (excludeId == null || !it.equals(excludeId, ignoreCase = true))
            }
    }

    suspend fun testConnectionWithDiscovery(
        apiKey: String,
        requestedModelId: String
    ): Pair<AiResult<String>, List<CloudGeminiModel>> {
        val cleanKey = UserPrefsStore.sanitizeApiKey(apiKey)
        if (cleanKey.isEmpty()) {
            return AiResult.Error(
                kind = GeminiErrorKind.NO_API_KEY,
                userMessage = "API-ключ Gemini не задан. Добавьте бесплатный ключ в Настройках ИИ."
            ) to emptyList()
        }

        val discovered = when (val listRes = listAvailableModels(cleanKey, forceRefresh = true)) {
            is AiResult.Success -> listRes.data
            is AiResult.Error -> {
                if (listRes.kind in setOf(
                        GeminiErrorKind.INVALID_KEY,
                        GeminiErrorKind.GEO_RESTRICTED,
                        GeminiErrorKind.NO_INTERNET
                    )
                ) {
                    return listRes to emptyList()
                }
                emptyList()
            }
        }

        val blockedNow = blockedModelsProvider()
        val sanitizedRequested = UserPrefsStore.sanitizeModelId(requestedModelId)
        val startModel = if (sanitizedRequested.lowercase() !in blockedNow) {
            sanitizedRequested
        } else {
            UserPrefsStore.PRIORITY_MODEL_IDS.firstOrNull { it.lowercase() !in blockedNow }
                ?: UserPrefsStore.DEFAULT_GEMINI_MODEL_ID
        }

        val contents = JSONArray().apply {
            put(
                JSONObject().apply {
                    put("role", "user")
                    put(
                        "parts",
                        JSONArray().apply {
                            put(JSONObject().put("text", "Antworte nur mit JSON: {\"status\":\"ok\"}"))
                        }
                    )
                }
            )
        }

        val pingRes = executeGenerateContentTextOnly(
            apiKey = cleanKey,
            modelId = startModel,
            systemPrompt = "Du bist ein Verbindungstest. Antworte extrem kurz im JSON-Format.",
            contents = contents,
            expectJson = true,
            temperature = 0.0,
            isHeavyRequest = false,
            isConnectionPing = true
        )

        val finalResult = when (pingRes) {
            is AiResult.Success -> {
                val resolved = pingRes.resolvedModelId ?: startModel
                val autoSwitchNote = pingRes.fallbackNoticeRu ?: if (
                    !resolved.equals(requestedModelId.trim().removePrefix("models/"), ignoreCase = true)
                ) {
                    "Автоматически выбрана рабочая модель: $resolved"
                } else {
                    null
                }
                AiResult.Success(
                    data = "OK",
                    source = AiSource.CLOUD,
                    latencyMs = pingRes.latencyMs,
                    fallbackNoticeRu = autoSwitchNote,
                    resolvedModelId = resolved
                )
            }
            is AiResult.Error -> pingRes
        }

        val latestBlocked = blockedModelsProvider()
        val refreshedList = (cachedModelsEntry
            ?.takeIf { it.keyHash == cleanKey.hashCode() }
            ?.models
            ?: discovered
        ).filterNot { it.id.lowercase() in latestBlocked }

        return finalResult to refreshedList
    }

    suspend fun scanOrGenerateCard(
        apiKey: String,
        modelId: String,
        descriptionHint: String,
        localImagePath: String?
    ): AiResult<AiGeneratedCard> {
        val base64Jpeg = if (!localImagePath.isNullOrBlank()) {
            compressImageFileToBase64Jpeg(localImagePath)
        } else {
            null
        }

        if (base64Jpeg == null && descriptionHint.isBlank()) {
            return AiResult.Error(
                kind = GeminiErrorKind.PARSE_ERROR,
                userMessage = "Добавьте фото или введите описание/слово для ИИ"
            )
        }

        val systemPrompt = """
            Du bist ein deutscher Meister für Werbetechnik (Schilder- und Lichtreklamehersteller) und Deutschlehrer (Niveau B1).
            Analysiere das Foto und/oder die Beschreibung und identifiziere genau EINEN präzisen deutschen Fachbegriff aus der Werbetechnik.
            Antworte AUSSCHLIESSLICH mit einem validen JSON-Objekt ohne Markdown-Codeblöcke mit genau diesen Feldern:
            {
              "processStage": 1..7 (Integer: 1=Aufmaß & Planung, 2=Grafik & Druckvorstufe, 3=Druck & Plotten, 4=Werkstatt & Lichtbau, 5=Folierung & Verklebung, 6=Montage & Sicherheit, 7=Abnahme & Wartung),
              "wordType": genau einer dieser 6 Werte: "Инструмент", "Материал", "Оборудование", "Конструкция / Деталь", "Действие / Глагол", "Фраза / Брак / Документ",
              "article": genau einer von "der", "die", "das", "verb", "phrase",
              "word": "Deutscher Fachbegriff OHNE Artikel (z.B. Alu-Verbundplatte oder entgittern)",
              "pluralOrPerfekt": "Pl: -n / Pl: -e / Sg / hat ... (kurze Grammatikform)",
              "translationRu": "Точный профессиональный перевод на русский",
              "workshopTerm": "Wie man es kurz in der Werkstatt nennt / Marke / Slang (z.B. Dibond, Forex, Rakel — oder leerer String wenn nicht üblich)",
              "breakdown": "Zerlegung von Komposita mit bestimmtem Artikel des Grundworts (z.B. Schaufenster + die Beschriftung — oder leer bei einfachen Wörtern)",
              "exampleDe": "Ein natürlicher, kurzer Arbeitssatz auf Deutsch (B1) aus der Werbetechnik-Werkstatt",
              "exampleRu": "Перевод этого примера на русский",
              "imageSearchQuery": "Kurzer, präziser deutscher oder englischer Suchbegriff für Wikimedia/Wikipedia Fotos"
            }
        """.trimIndent()

        val userPromptText = buildString {
            if (base64Jpeg != null) {
                append("Bestimme das Werkzeug, Material, Bauteil, Etikett oder Gerät auf diesem Foto im Kontext der deutschen Werbetechnik. ")
            }
            if (descriptionHint.isNotBlank()) {
                append("Zusätzlicher Hinweis / Beschreibung vom Nutzer: \"$descriptionHint\". ")
            }
            append("Gib alle JSON-Felder vollständig und fachlich korrekt zurück.")
        }

        val parts = JSONArray().apply {
            if (base64Jpeg != null) {
                put(
                    JSONObject().put(
                        "inlineData",
                        JSONObject().apply {
                            put("mimeType", "image/jpeg")
                            put("data", base64Jpeg)
                        }
                    )
                )
            }
            put(JSONObject().put("text", userPromptText))
        }

        val contents = JSONArray().apply {
            put(
                JSONObject().apply {
                    put("role", "user")
                    put("parts", parts)
                }
            )
        }

        return when (
            val raw = executeGenerateContentTextOnly(
                apiKey = apiKey,
                modelId = modelId,
                systemPrompt = systemPrompt,
                contents = contents,
                expectJson = true,
                temperature = 0.25,
                isHeavyRequest = false
            )
        ) {
            is AiResult.Error -> raw
            is AiResult.Success -> {
                val parsed = AiJsonParser.parseGeneratedCard(raw.data)
                if (parsed != null && parsed.word.isNotBlank()) {
                    AiResult.Success(
                        data = parsed,
                        source = AiSource.CLOUD,
                        latencyMs = raw.latencyMs,
                        fallbackNoticeRu = raw.fallbackNoticeRu,
                        resolvedModelId = raw.resolvedModelId
                    )
                } else {
                    AiResult.Error(
                        kind = GeminiErrorKind.PARSE_ERROR,
                        userMessage = "Облачный ИИ вернул неожиданный формат. Попробуйте ещё раз или уточните описание.",
                        detail = raw.data.take(220)
                    )
                }
            }
        }
    }

    suspend fun sendDialogTurn(
        apiKey: String,
        modelId: String,
        scenario: AiDialogScenario,
        level: AiDialogLevel,
        focusWords: List<WordEntity>,
        history: List<AiDialogHistoryItem>,
        userMessageDe: String?
    ): AiResult<AiDialogTurnResponse> {
        val vocabLine = if (focusWords.isNotEmpty()) {
            focusWords.joinToString(", ") { "${it.fullGermanDisplay} (${it.russianTranslation})" }
        } else {
            "der Leuchtkasten, die Folie, der Rakel, die Montage, der Korrekturabzug"
        }

        val levelDirective = when (level) {
            AiDialogLevel.B1 -> "Sprich auf klarem Niveau B1: verständliche, kurze Arbeitssätze, geduldig und praxisnah."
            AiDialogLevel.B2 -> "Sprich auf Niveau B2 wie in einer echten deutschen Werbetechnik-Werkstatt: direkt, mit echtem Fachjargon und Werkstatt-Slang."
        }

        val systemPrompt = """
            Du führst ein realistisches Rollenspiel in einer deutschen Werbetechnik-Werkstatt (Schilder- und Lichtreklamehersteller).
            Szenario: ${scenario.subtitleDe} (${scenario.titleRu}).
            Deine Rolle: ${scenario.rolePartnerDe}.
            Kontext: ${scenario.contextPromptDe}
            Sprachniveau: $levelDirective
            Baue im Laufe des Gesprächs möglichst natürlich einige dieser Lernwörter des Nutzers ein: $vocabLine.

            Antworte bei JEDEM Zug AUSSCHLIESSLICH als valides JSON-Objekt ohne Markdown-Fences mit genau diesem Schema:
            {
              "replyDe": "Deine natürliche Antwort auf Deutsch (1-3 Sätze, mit konkreter Rückfrage oder nächstem Arbeitsschritt)",
              "replyRu": "Точный перевод твоей реплики на русский язык",
              "feedback": null ODER {
                "correctedDe": "Wie ein deutscher Meister/Kollege die letzte Nachricht des Nutzers natürlich gesagt hätte",
                "explanationRu": "Короткое и дружелюбное объяснение ошибки (артикль, падеж, порядок слов или термин) в 1-2 предложения"
              },
              "quickHintsDe": ["2 bis 3 kurze, natürliche deutsche Antwort-Ideen für den Nutzer"],
              "usefulTerms": [
                {
                  "processStage": 1..7,
                  "wordType": "Инструмент"|"Материал"|"Оборудование"|"Конструкция / Деталь"|"Действие / Глагол"|"Фраза / Брак / Документ",
                  "article": "der"|"die"|"das"|"verb"|"phrase",
                  "word": "Fachbegriff aus deiner Antwort ohne Artikel",
                  "pluralOrPerfekt": "Pl: ... / hat ...",
                  "translationRu": "Перевод на русский",
                  "workshopTerm": "Werkstatt-Slang oder leer",
                  "breakdown": "Wortzerlegung oder leer",
                  "exampleDe": "Kurzer Beispielsatz B1",
                  "exampleRu": "Перевод примера",
                  "imageSearchQuery": "Suchbegriff für Foto"
                }
              ]
            }
            Regeln:
            - Wenn der Nutzer noch nichts gesagt hat (Gesprächsstart) ODER die letzte Nachricht des Nutzers grammatikalisch und fachlich korrekt ist, setze "feedback": null.
            - Liefere in "usefulTerms" 1 bis 3 wirklich nützliche Fachbegriffe aus deiner aktuellen Antwort.
            - Liefere in "quickHintsDe" 2 bis 3 kurze Antwort-Vorschläge auf Deutsch.
        """.trimIndent()

        val contents = JSONArray()
        history.takeLast(14).forEach { msg ->
            contents.put(
                JSONObject().apply {
                    put("role", if (msg.isUser) "user" else "model")
                    put(
                        "parts",
                        JSONArray().apply {
                            put(JSONObject().put("text", msg.textDe))
                        }
                    )
                }
            )
        }

        val currentPrompt = if (userMessageDe == null) {
            "Starte das Gespräch jetzt in deiner Rolle (${scenario.rolePartnerDe}) mit einer realistischen Begrüßung und einer ersten konkreten Frage zum Auftrag."
        } else {
            userMessageDe
        }

        contents.put(
            JSONObject().apply {
                put("role", "user")
                put(
                    "parts",
                    JSONArray().apply {
                        put(JSONObject().put("text", currentPrompt))
                    }
                )
            }
        )

        return when (
            val raw = executeGenerateContentTextOnly(
                apiKey = apiKey,
                modelId = modelId,
                systemPrompt = systemPrompt,
                contents = contents,
                expectJson = true,
                temperature = 0.65,
                isHeavyRequest = false
            )
        ) {
            is AiResult.Error -> raw
            is AiResult.Success -> {
                val parsed = AiJsonParser.parseDialogTurn(raw.data, fallbackStage = scenario.stages.first())
                if (parsed != null && parsed.replyDe.isNotBlank()) {
                    AiResult.Success(
                        data = parsed,
                        source = AiSource.CLOUD,
                        latencyMs = raw.latencyMs,
                        fallbackNoticeRu = raw.fallbackNoticeRu,
                        resolvedModelId = raw.resolvedModelId
                    )
                } else {
                    AiResult.Error(
                        kind = GeminiErrorKind.PARSE_ERROR,
                        userMessage = "Не удалось разобрать ответ облачного ИИ. Попробуйте отправить сообщение ещё раз.",
                        detail = raw.data.take(220)
                    )
                }
            }
        }
    }

    suspend fun generateMasterTip(
        apiKey: String,
        modelId: String,
        word: WordEntity
    ): AiResult<AiMasterTip> {
        val systemPrompt = """
            Du bist ein erfahrener deutscher Werbetechnik-Meister (Schilder- und Lichtreklamehersteller), der einem russischsprachigen Kollegen (Deutsch B1) Praxis-Tipps gibt.
            Antworte AUSSCHLIESSLICH als valides JSON-Objekt ohne Markdown-Fences mit genau diesen 4 Feldern:
            {
              "whereUsedRu": "1) Где и когда это реально применяют в немецком цеху/на монтаже (2-3 конкретных предложения на русском с немецкими терминами)",
              "differenceRu": "2) С чем чаще всего путают и в чём практическое отличие (например, gegossene vs. kalandrierte Folie, Dibond vs. Forex и т.д., 2-3 предложения на русском с немецкими терминами)",
              "extraPhraseDe": "3) Ещё одна живая рабочая фраза на немецком (B1/B2), которую реально говорят коллеги в цеху с этим словом",
              "extraPhraseRu": "Перевод этой рабочей фразы на русский"
            }
        """.trimIndent()

        val userPrompt = buildString {
            append("Термин: ${word.fullGermanDisplay}\n")
            if (word.grammarForm.isNotBlank()) append("Форма: ${word.grammarForm}\n")
            append("Перевод: ${word.russianTranslation}\n")
            append("Этап: ${word.parsedStage.titleRu} (${word.parsedStage.subtitleDe})\n")
            if (word.workshopTerm.isNotBlank()) append("В цеху называют: ${word.workshopTerm}\n")
            if (word.exampleDe.isNotBlank()) append("Уже есть пример (придумай ДРУГУЮ фразу): ${word.exampleDe}\n")
            append("Дай компактную и полезную практическую шпаргалку мастера.")
        }

        val contents = JSONArray().apply {
            put(
                JSONObject().apply {
                    put("role", "user")
                    put(
                        "parts",
                        JSONArray().apply {
                            put(JSONObject().put("text", userPrompt))
                        }
                    )
                }
            )
        }

        return when (
            val raw = executeGenerateContentTextOnly(
                apiKey = apiKey,
                modelId = modelId,
                systemPrompt = systemPrompt,
                contents = contents,
                expectJson = true,
                temperature = 0.45,
                isHeavyRequest = false
            )
        ) {
            is AiResult.Error -> raw
            is AiResult.Success -> {
                val parsed = AiJsonParser.parseMasterTip(raw.data, AiSource.CLOUD)
                if (parsed != null && parsed.whereUsedRu.isNotBlank()) {
                    AiResult.Success(
                        data = parsed,
                        source = AiSource.CLOUD,
                        latencyMs = raw.latencyMs,
                        fallbackNoticeRu = raw.fallbackNoticeRu,
                        resolvedModelId = raw.resolvedModelId
                    )
                } else {
                    AiResult.Error(
                        kind = GeminiErrorKind.PARSE_ERROR,
                        userMessage = "Не удалось прочитать совет облачного ИИ. Попробуйте ещё раз.",
                        detail = raw.data.take(220)
                    )
                }
            }
        }
    }

    suspend fun generateWordDialogue(
        apiKey: String,
        modelId: String,
        word: WordEntity
    ): AiResult<WordMiniDialogue> {
        val systemPrompt = """
            Du bist ein deutscher Werbetechnik-Meister (Schilder- und Lichtreklamehersteller).
            Erstelle einen sehr natürlichen, realistischen Mini-Dialog (genau 4 kurze Repliken zwischen 2 Personen in der Werkstatt, beim Aufmaß oder auf der Montage — Deutsch Niveau B1/B2, echte gesprochene Alltagssprache, kein steifes Lehrbuchdeutsch).
            Das Zielwort muss mindestens 1-2 Mal natürlich und grammatisch korrekt vorkommen.
            Antworte AUSSCHLIESSLICH als valides JSON ohne Markdown-Fences:
            {
              "situationRu": "Короткое описание ситуации на русском (4-7 слов)",
              "lines": [
                {"speakerDe": "Meister", "textDe": "Живая реплика на немецком", "textRu": "Естественный перевод на русский"},
                {"speakerDe": "Monteur", "textDe": "Ответ коллеги на немецком", "textRu": "Перевод на русский"},
                {"speakerDe": "Meister", "textDe": "Продолжение на немецком", "textRu": "Перевод на русский"},
                {"speakerDe": "Monteur", "textDe": "Завершающая реплика на немецком", "textRu": "Перевод на русский"}
              ]
            }
        """.trimIndent()

        val userPrompt = buildString {
            append("Целевой термин: ${word.fullGermanDisplay}\n")
            if (word.grammarForm.isNotBlank()) append("Форма: ${word.grammarForm}\n")
            append("Перевод: ${word.russianTranslation}\n")
            append("Этап: ${word.parsedStage.titleRu} (${word.parsedStage.subtitleDe})\n")
            if (word.workshopTerm.isNotBlank()) append("В цеху говорят: ${word.workshopTerm}\n")
            append("Придумай живой, правдоподобный рабочий диалог из 4 реплик.")
        }

        val contents = JSONArray().apply {
            put(
                JSONObject().apply {
                    put("role", "user")
                    put(
                        "parts",
                        JSONArray().apply {
                            put(JSONObject().put("text", userPrompt))
                        }
                    )
                }
            )
        }

        return when (
            val raw = executeGenerateContentTextOnly(
                apiKey = apiKey,
                modelId = modelId,
                systemPrompt = systemPrompt,
                contents = contents,
                expectJson = true,
                temperature = 0.65,
                isHeavyRequest = false
            )
        ) {
            is AiResult.Error -> raw
            is AiResult.Success -> {
                val parsed = AiJsonParser.parseWordMiniDialogue(raw.data, AiSource.CLOUD)
                if (parsed != null && parsed.lines.size >= 2) {
                    AiResult.Success(
                        data = parsed,
                        source = AiSource.CLOUD,
                        latencyMs = raw.latencyMs,
                        fallbackNoticeRu = raw.fallbackNoticeRu,
                        resolvedModelId = raw.resolvedModelId
                    )
                } else {
                    AiResult.Error(
                        kind = GeminiErrorKind.PARSE_ERROR,
                        userMessage = "Не удалось разобрать диалог от ИИ. Попробуйте ещё раз.",
                        detail = raw.data.take(220)
                    )
                }
            }
        }
    }

    suspend fun selectBestImageFromCollage(
        apiKey: String,
        modelId: String,
        collageBitmap: Bitmap,
        prompt: String
    ): AiResult<AiImageRerankChoice> = withContext(Dispatchers.IO) {
        val base64Jpeg = runCatching {
            val out = ByteArrayOutputStream()
            collageBitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        }.getOrNull() ?: return@withContext AiResult.Error(
            kind = GeminiErrorKind.PARSE_ERROR,
            userMessage = "Не удалось подготовить коллаж для ИИ."
        )

        val systemPrompt = """
            Du bist ein strenger visueller Qualitätsprüfer für deutsche Werbetechnik (Schilder- und Lichtreklamehersteller).
            Du prüfst 3x2 Bildcollagen mit den Nummern 1 bis 6.
            Antworte AUSSCHLIESSLICH mit einem validen JSON-Objekt ohne Markdown-Codeblöcke:
            {"bestIndex": 1..6 oder -1, "reasonRu": "коротко 3-6 слов на русском", "suggestedQuery": "опциональный короткий запрос на английском/немецком для Wikimedia Commons, если bestIndex == -1, иначе пустая строка"}
        """.trimIndent()

        val contents = JSONArray().apply {
            put(
                JSONObject().apply {
                    put("role", "user")
                    put(
                        "parts",
                        JSONArray().apply {
                            put(
                                JSONObject().put(
                                    "inlineData",
                                    JSONObject().apply {
                                        put("mimeType", "image/jpeg")
                                        put("data", base64Jpeg)
                                    }
                                )
                            )
                            put(JSONObject().put("text", prompt))
                        }
                    )
                }
            )
        }

        val raw = executeGenerateContentTextOnly(
            apiKey = apiKey,
            modelId = modelId,
            systemPrompt = systemPrompt,
            contents = contents,
            expectJson = true,
            temperature = 0.1,
            isHeavyRequest = false
        )

        when (raw) {
            is AiResult.Error -> raw
            is AiResult.Success -> {
                val parsed = AiJsonParser.parseImageRerank(raw.data)
                if (parsed != null) {
                    AiResult.Success(
                        data = parsed,
                        source = AiSource.CLOUD,
                        latencyMs = raw.latencyMs,
                        fallbackNoticeRu = raw.fallbackNoticeRu,
                        resolvedModelId = raw.resolvedModelId
                    )
                } else {
                    AiResult.Error(
                        kind = GeminiErrorKind.PARSE_ERROR,
                        userMessage = "ИИ вернул неожиданный формат при выборе фото.",
                        detail = raw.data.take(220)
                    )
                }
            }
        }
    }

    /**
     * Generates a compact themed Werbetechnik vocabulary deck (strictly 8-10 essential terms)
     * starting strictly from DataStore selectedModelId with heavy timeouts (15s connect / 50s read).
     */
    suspend fun generateSectionDeck(
        apiKey: String,
        modelId: String,
        mode: WorkshopDeckMode,
        topic: String,
        existingGermanWords: List<String>,
        targetCount: Int = 9,
        onStatusUpdate: (String) -> Unit = {}
    ): AiResult<AiGeneratedSectionDraft> {
        val count = targetCount.coerceIn(8, 10)
        val trimmedTopic = topic.trim().ifBlank {
            when (mode) {
                WorkshopDeckMode.VERBS -> "Главные глаголы для наружной рекламы и монтажа"
                WorkshopDeckMode.WEB_DISCOVERY -> "Виды наружной рекламы и световых вывесок в Германии"
                WorkshopDeckMode.CUSTOM_TOPIC -> "Специальные термины Werbetechnik"
            }
        }
        val existingSample = existingGermanWords
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .take(60)
            .joinToString(", ")

        val modeDirective = when (mode) {
            WorkshopDeckMode.VERBS -> """
                FOKUS: Generiere GENAU 8 bis 10 der WICHTIGSTEN deutschen VERBEN aus der Werbetechnik (Folierung, Druck, Werkstatt, Montage).
                Auch wenn das Thema "alle Verben" lautet: liefere STRIKT nur 8 bis 10 Kernverben pro Durchgang!
                Für JEDES Wort MUSS gelten: "article": "verb", "wordType": "Действие / Глагол", "pluralOrPerfekt": "Perfekt (z.B. hat foliert)".
                Setze iconKey = "verbs" und accentHex = "#00897B".
            """.trimIndent()

            WorkshopDeckMode.WEB_DISCOVERY -> """
                FOKUS: Liefere GENAU 8 bis 10 der wichtigsten echten Werbeanlagen-Typen aus der deutschen Außenwerbung / Lichtwerbung (z.B. Pylon, Spannrahmen, Ausleger, Profilbuchstaben, City-Light-Poster, Vollverklebung, Digital Signage).
                Setze iconKey = "web" und accentHex = "#1E88E5".
            """.trimIndent()

            WorkshopDeckMode.CUSTOM_TOPIC -> """
                FOKUS: Erstelle eine kompakte Fachwortschatz-Sammlung (B1/B2) mit GENAU 8 bis 10 der wichtigsten Begriffe zum Thema.
                Setze einen passenden iconKey aus ("spark", "verbs", "light", "wrap", "tools", "web") und einen Hex-Farbton accentHex.
            """.trimIndent()
        }

        val systemPrompt = """
            Du bist ein deutscher Werbetechnik-Meister und Deutschlehrer (B1).
            $modeDirective
            KOMPAKT-REGELN (schnelles JSON ohne Fülltext):
            - Liefere GENAU $count Einträge (strikt 8 bis 10, NIEMALS mehr als 10!).
            - Keine Duplikate mit vorhandenen Wörtern.
            - Sehr kurze Sätze (exampleDe/exampleRu max. 6-8 Wörter), prägnante translationRu (1-3 Wörter), sectionDescriptionRu max. 1 kurzer Satz.
            - Antworte AUSSCHLIESSLICH mit validem JSON ohne Markdown:
            {
              "sectionTitleRu": "Название раздела (до 36 символов)",
              "sectionSubtitleDe": "Kurzer Titel",
              "sectionDescriptionRu": "1 короткое предложение",
              "iconKey": "verbs" | "light" | "web" | "wrap" | "tools" | "spark",
              "accentHex": "#1E88E5",
              "cards": [
                {
                  "processStage": 1..7,
                  "wordType": "Инструмент"|"Материал"|"Оборудование"|"Конструкция / Деталь"|"Действие / Глагол"|"Фраза / Брак / Документ",
                  "article": "der"|"die"|"das"|"verb"|"phrase",
                  "word": "Begriff OHNE Artikel",
                  "pluralOrPerfekt": "Pl: ... / hat ...",
                  "translationRu": "Короткий перевод",
                  "workshopTerm": "",
                  "breakdown": "",
                  "exampleDe": "Kurzer B1-Satz (6-8 Wörter)",
                  "exampleRu": "Короткий перевод",
                  "imageSearchQuery": "2 Suchwörter"
                }
              ]
            }
        """.trimIndent()

        val userPrompt = buildString {
            appendLine("Thema: \"$trimmedTopic\"")
            appendLine("Anzahl: genau $count wichtigste Begriffe (strikt 8-10, kompakter JSON ohne Wasser).")
            if (existingSample.isNotBlank()) {
                appendLine("Nicht wiederholen: $existingSample")
            }
            append("Nur valides JSON.")
        }

        val contents = JSONArray().apply {
            put(
                JSONObject().apply {
                    put("role", "user")
                    put(
                        "parts",
                        JSONArray().apply {
                            put(JSONObject().put("text", userPrompt))
                        }
                    )
                }
            )
        }

        val fallbackIcon = when (mode) {
            WorkshopDeckMode.VERBS -> "verbs"
            WorkshopDeckMode.WEB_DISCOVERY -> "web"
            WorkshopDeckMode.CUSTOM_TOPIC -> "spark"
        }
        val fallbackAccent = when (mode) {
            WorkshopDeckMode.VERBS -> "#00897B"
            WorkshopDeckMode.WEB_DISCOVERY -> "#1E88E5"
            WorkshopDeckMode.CUSTOM_TOPIC -> "#6D4C41"
        }

        val wantWebSearch = mode == WorkshopDeckMode.WEB_DISCOVERY
        var usedWebSearch = false
        var webSources = emptyList<WebSourceLink>()
        var extraFallbackNotice: String? = null

        val rawResponse: AiResult<String> = if (wantWebSearch) {
            val groundedAttempt = executeGenerateContent(
                apiKey = apiKey,
                modelId = modelId,
                systemPrompt = systemPrompt,
                contents = contents,
                expectJson = false,
                temperature = 0.3,
                enableGoogleSearch = true,
                isHeavyRequest = true,
                maxRealAttempts = 2,
                maxOutputTokens = 2400,
                onStatusUpdate = onStatusUpdate
            )
            when (groundedAttempt) {
                is AiResult.Success -> {
                    val parsedCheck = AiJsonParser.parseSectionDraft(
                        rawText = groundedAttempt.data.text,
                        fallbackTitleRu = trimmedTopic,
                        fallbackIconKey = fallbackIcon,
                        fallbackAccentHex = fallbackAccent,
                        webSources = groundedAttempt.data.webSources,
                        usedWebSearch = true
                    )
                    if (parsedCheck != null) {
                        usedWebSearch = true
                        webSources = groundedAttempt.data.webSources
                        AiResult.Success(
                            data = groundedAttempt.data.text,
                            source = AiSource.CLOUD,
                            latencyMs = groundedAttempt.latencyMs,
                            fallbackNoticeRu = groundedAttempt.fallbackNoticeRu,
                            resolvedModelId = groundedAttempt.resolvedModelId
                        )
                    } else {
                        val jsonModel = groundedAttempt.resolvedModelId ?: modelId
                        extraFallbackNotice = "Веб-поиск вернул свободный текст — компактный JSON через $jsonModel"
                        executeGenerateContentTextOnly(
                            apiKey = apiKey,
                            modelId = jsonModel,
                            systemPrompt = systemPrompt,
                            contents = contents,
                            expectJson = true,
                            temperature = 0.3,
                            isHeavyRequest = true,
                            maxRealAttempts = 2,
                            maxOutputTokens = 2400,
                            onStatusUpdate = onStatusUpdate
                        )
                    }
                }
                is AiResult.Error -> {
                    if (groundedAttempt.kind in setOf(
                            GeminiErrorKind.BAD_REQUEST,
                            GeminiErrorKind.PARSE_ERROR
                        )
                    ) {
                        extraFallbackNotice = "Веб-поиск недоступен для выбранной модели — собран компактный JSON"
                        executeGenerateContentTextOnly(
                            apiKey = apiKey,
                            modelId = modelId,
                            systemPrompt = systemPrompt,
                            contents = contents,
                            expectJson = true,
                            temperature = 0.3,
                            isHeavyRequest = true,
                            maxRealAttempts = 2,
                            maxOutputTokens = 2400,
                            onStatusUpdate = onStatusUpdate
                        )
                    } else {
                        groundedAttempt
                    }
                }
            }
        } else {
            executeGenerateContentTextOnly(
                apiKey = apiKey,
                modelId = modelId,
                systemPrompt = systemPrompt,
                contents = contents,
                expectJson = true,
                temperature = 0.3,
                isHeavyRequest = true,
                maxRealAttempts = 3,
                maxOutputTokens = 2400,
                onStatusUpdate = onStatusUpdate
            )
        }

        return when (rawResponse) {
            is AiResult.Error -> rawResponse
            is AiResult.Success -> {
                val parsed = AiJsonParser.parseSectionDraft(
                    rawText = rawResponse.data,
                    fallbackTitleRu = trimmedTopic,
                    fallbackIconKey = fallbackIcon,
                    fallbackAccentHex = fallbackAccent,
                    webSources = webSources,
                    usedWebSearch = usedWebSearch
                )
                if (parsed != null && parsed.cards.isNotEmpty()) {
                    AiResult.Success(
                        data = parsed.copy(cards = parsed.cards.take(10)),
                        source = AiSource.CLOUD,
                        latencyMs = rawResponse.latencyMs,
                        fallbackNoticeRu = rawResponse.fallbackNoticeRu ?: extraFallbackNotice,
                        resolvedModelId = rawResponse.resolvedModelId
                    )
                } else {
                    AiResult.Error(
                        kind = GeminiErrorKind.PARSE_ERROR,
                        userMessage = "ИИ не смог собрать список карточек для раздела. Попробуйте уточнить тему.",
                        detail = rawResponse.data.take(220)
                    )
                }
            }
        }
    }

    /**
     * Audits a batch of existing dictionary words using heavy timeouts (15s connect / 50s read).
     */
    suspend fun auditWordsBatch(
        apiKey: String,
        modelId: String,
        words: List<WordEntity>,
        onStatusUpdate: (String) -> Unit = {}
    ): AiResult<List<AiWordAuditSuggestion>> {
        if (words.isEmpty()) {
            return AiResult.Success(emptyList(), AiSource.CLOUD, 1L)
        }
        val inspectedById = words.associateBy { it.id }

        val systemPrompt = """
            Du bist ein sorgfältiger deutscher Lektor und Werbetechnik-Meister.
            Prüfe diese Wörterbuch-Karten (Deutsch B1 -> Russisch) auf ECHTE Fehler:
            1. Falscher Artikel (der/die/das) oder Wortart (verb/phrase)
            2. Rechtschreibfehler / Großschreibung
            3. Falsche Plural- oder Perfekt-Form
            4. Fachlich falsche russische Übersetzung (Werbetechnik)
            5. Grammatikfehler im Beispiel (exampleDe / exampleRu)

            REGELN:
            - Melde NUR echte Fehler! Wenn alles korrekt ist: {"issues": []}.
            - Unveränderte Felder auf null setzen. Halte reasonRu sehr kurz (1 Satz).
            - Antworte AUSSCHLIESSLICH als valides JSON ohne Markdown:
            {
              "issues": [
                {
                  "wordId": 123,
                  "article": "der"|"die"|"das"|"verb"|"phrase"|null,
                  "word": "Korrigiertes Wort ohne Artikel oder null",
                  "grammarForm": "Korrigierte Form oder null",
                  "translationRu": "Korrigierte Übersetzung oder null",
                  "workshopTerm": "Besserer Werkstatt-Begriff oder null",
                  "exampleDe": "Korrigierter kurzer B1-Satz oder null",
                  "exampleRu": "Korrigierte Übersetzung oder null",
                  "reasonRu": "Краткое объяснение ошибки (1 предложение)"
                }
              ]
            }
        """.trimIndent()

        val cardsArray = JSONArray()
        words.forEach { w ->
            cardsArray.put(
                JSONObject().apply {
                    put("wordId", w.id)
                    put("article", w.parsedType.shortBadge)
                    put("word", w.germanWord)
                    put("grammarForm", w.grammarForm)
                    put("translationRu", w.russianTranslation)
                    put("workshopTerm", w.workshopTerm)
                    put("exampleDe", w.exampleDe)
                    put("exampleRu", w.exampleRu)
                }
            )
        }

        val contents = JSONArray().apply {
            put(
                JSONObject().apply {
                    put("role", "user")
                    put(
                        "parts",
                        JSONArray().apply {
                            put(
                                JSONObject().put(
                                    "text",
                                    "Prüfe diese ${words.size} Karten auf echte Fehler und liefere nur notwendige Korrekturen als JSON:\n${cardsArray}"
                                )
                            )
                        }
                    )
                }
            )
        }

        return when (
            val raw = executeGenerateContentTextOnly(
                apiKey = apiKey,
                modelId = modelId,
                systemPrompt = systemPrompt,
                contents = contents,
                expectJson = true,
                temperature = 0.1,
                isHeavyRequest = true,
                maxRealAttempts = 3,
                maxOutputTokens = 2200,
                onStatusUpdate = onStatusUpdate
            )
        ) {
            is AiResult.Error -> raw
            is AiResult.Success -> {
                val parsed = AiJsonParser.parseAuditSuggestions(raw.data, inspectedById)
                if (parsed == null) {
                    AiResult.Error(
                        kind = GeminiErrorKind.PARSE_ERROR,
                        userMessage = "ИИ вернул неполный или некорректный JSON при аудите. Попробуйте проверить пакет ещё раз.",
                        detail = raw.data.take(180)
                    )
                } else {
                    AiResult.Success(
                        data = parsed,
                        source = AiSource.CLOUD,
                        latencyMs = raw.latencyMs,
                        fallbackNoticeRu = raw.fallbackNoticeRu,
                        resolvedModelId = raw.resolvedModelId
                    )
                }
            }
        }
    }

    private data class RawCloudPayload(
        val text: String,
        val webSources: List<WebSourceLink> = emptyList()
    )

    private suspend fun executeGenerateContentTextOnly(
        apiKey: String,
        modelId: String,
        systemPrompt: String,
        contents: JSONArray,
        expectJson: Boolean,
        temperature: Double,
        isHeavyRequest: Boolean = false,
        maxRealAttempts: Int = 3,
        isConnectionPing: Boolean = false,
        maxOutputTokens: Int? = null,
        onStatusUpdate: (String) -> Unit = {}
    ): AiResult<String> {
        return when (
            val res = executeGenerateContent(
                apiKey = apiKey,
                modelId = modelId,
                systemPrompt = systemPrompt,
                contents = contents,
                expectJson = expectJson,
                temperature = temperature,
                enableGoogleSearch = false,
                isHeavyRequest = isHeavyRequest,
                maxRealAttempts = maxRealAttempts,
                isConnectionPing = isConnectionPing,
                maxOutputTokens = maxOutputTokens,
                onStatusUpdate = onStatusUpdate
            )
        ) {
            is AiResult.Error -> res
            is AiResult.Success -> AiResult.Success(
                data = res.data.text,
                source = res.source,
                latencyMs = res.latencyMs,
                fallbackNoticeRu = res.fallbackNoticeRu,
                resolvedModelId = res.resolvedModelId
            )
        }
    }

    /**
     * Core request executor with deterministic fallback chain:
     * selectedModelId -> gemini-3.5-flash-lite -> gemini-3.5-flash -> gemini-3.8-flash
     * (skipping blockedModels).
     * - HTTP 404 / "no longer available" immediately adds model to blockedModels and does NOT count against maxRealAttempts.
     * - HTTP 503 pauses 1500ms before moving to the next model in the chain (max 3 real network attempts).
     */
    private suspend fun executeGenerateContent(
        apiKey: String,
        modelId: String,
        systemPrompt: String,
        contents: JSONArray,
        expectJson: Boolean,
        temperature: Double,
        enableGoogleSearch: Boolean = false,
        isHeavyRequest: Boolean = false,
        maxRealAttempts: Int = 3,
        isConnectionPing: Boolean = false,
        maxOutputTokens: Int? = null,
        onStatusUpdate: (String) -> Unit = {}
    ): AiResult<RawCloudPayload> = withContext(Dispatchers.IO) {
        val cleanKey = UserPrefsStore.sanitizeApiKey(apiKey)
        if (cleanKey.isEmpty()) {
            return@withContext AiResult.Error(
                kind = GeminiErrorKind.NO_API_KEY,
                userMessage = "API-ключ Gemini не задан. Добавьте бесплатный ключ в Настройках ИИ."
            )
        }

        val httpClient = if (isHeavyRequest) heavyClient else lightClient
        val readTimeoutSec = if (isHeavyRequest) 50 else 25
        val blockedNow = blockedModelsProvider().map { it.lowercase() }.toMutableSet()
        val initialModel = UserPrefsStore.sanitizeModelId(modelId)

        val candidateChain = buildOrderedFallbackChain(
            selectedModelId = initialModel,
            blockedLower = blockedNow,
            cleanKey = cleanKey
        )

        if (candidateChain.isEmpty()) {
            return@withContext AiResult.Error(
                kind = GeminiErrorKind.MODEL_NOT_FOUND,
                userMessage = "Все проверенные облачные модели оказались недоступны (404). Обновите список моделей в Настройках или используйте Gemini Nano."
            )
        }

        val attemptSummaries = mutableListOf<String>()
        var realAttempts = 0
        var lastError: AiResult.Error? = null
        var firstRealError: AiResult.Error? = null
        var sawOverloaded = false
        var sawRateLimited = false

        for (candidate in candidateChain) {
            if (realAttempts >= maxRealAttempts) break
            val candidateLower = candidate.lowercase()
            if (candidateLower in blockedNow) continue

            val isFirstStep = attemptSummaries.isEmpty()
            onStatusUpdate(
                when {
                    enableGoogleSearch && isFirstStep -> "Веб-поиск через $candidate"
                    isFirstStep -> "Запрос к $candidate"
                    else -> "Резервный запрос к $candidate"
                }
            )

            val attempt = executeGenerateContentWithCompatRetry(
                httpClient = httpClient,
                readTimeoutSec = readTimeoutSec,
                cleanKey = cleanKey,
                cleanModel = candidate,
                systemPrompt = systemPrompt,
                contents = contents,
                expectJson = expectJson,
                temperature = temperature,
                enableGoogleSearch = enableGoogleSearch,
                isConnectionPing = isConnectionPing,
                maxOutputTokens = maxOutputTokens
            )

            if (attempt is AiResult.Success) {
                val switchedFromInitial = !candidate.equals(initialModel, ignoreCase = true)
                val notice = if (switchedFromInitial) {
                    when (firstRealError?.kind) {
                        GeminiErrorKind.SERVER_OVERLOADED ->
                            "$initialModel перегружена (503/таймаут) — ответ через $candidate"
                        GeminiErrorKind.RATE_LIMITED ->
                            "Лимит $initialModel (429) — ответ через $candidate"
                        GeminiErrorKind.BAD_REQUEST ->
                            "$initialModel отклонила запрос (400) — ответ через $candidate"
                        else ->
                            "Автоматически выбрана рабочая модель: $candidate"
                    }
                } else {
                    null
                }
                return@withContext attempt.copy(
                    fallbackNoticeRu = notice,
                    resolvedModelId = candidate
                )
            }

            val err = attempt as AiResult.Error
            attemptSummaries.add("$candidate: ${compactDiagnosticTag(err)}")

            // HTTP 404 or "no longer available": permanently block model and DO NOT consume attempt budget
            if (err.kind == GeminiErrorKind.MODEL_NOT_FOUND) {
                markModelBlocked(candidate)
                blockedNow.add(candidateLower)
                lastError = err
                continue
            }

            // Hard auth / geo / offline errors: abort immediately without fallback
            if (err.kind in setOf(
                    GeminiErrorKind.INVALID_KEY,
                    GeminiErrorKind.GEO_RESTRICTED,
                    GeminiErrorKind.NO_INTERNET
                )
            ) {
                return@withContext err
            }

            realAttempts++
            if (firstRealError == null) firstRealError = err
            lastError = err
            if (err.kind == GeminiErrorKind.SERVER_OVERLOADED) sawOverloaded = true
            if (err.kind == GeminiErrorKind.RATE_LIMITED) sawRateLimited = true

            // Pause 1500ms specifically on HTTP 503 before trying the next model in chain
            val isHttp503 = err.detail.contains("HTTP 503", ignoreCase = true) ||
                (err.kind == GeminiErrorKind.SERVER_OVERLOADED && !err.detail.startsWith("TIMEOUT", ignoreCase = true))
            val hasNextUnblocked = candidateChain
                .dropWhile { !it.equals(candidate, ignoreCase = true) }
                .drop(1)
                .any { it.lowercase() !in blockedNow }

            if (realAttempts < maxRealAttempts && isHttp503 && hasNextUnblocked) {
                onStatusUpdate("Модель $candidate перегружена (503) — переключение…")
                delay(1500L)
            }
        }

        val fallbackBaseError = firstRealError ?: lastError ?: AiResult.Error(
            kind = GeminiErrorKind.MODEL_NOT_FOUND,
            userMessage = "Не удалось подобрать рабочую облачную модель."
        )
        val finalKind = when {
            sawOverloaded -> GeminiErrorKind.SERVER_OVERLOADED
            sawRateLimited -> GeminiErrorKind.RATE_LIMITED
            else -> fallbackBaseError.kind
        }
        val summaryMsg = when (finalKind) {
            GeminiErrorKind.SERVER_OVERLOADED ->
                "Облачные модели Google перегружены (503) или не ответили вовремя. Попробуйте позже или используйте локальный Gemini Nano."
            GeminiErrorKind.RATE_LIMITED ->
                "Достигнут лимит бесплатного API-ключа (429). Подождите минуту или используйте локальный Gemini Nano."
            else -> fallbackBaseError.userMessage
        }
        val detailWithTried = buildString {
            if (fallbackBaseError.detail.isNotBlank()) append(fallbackBaseError.detail)
            if (attemptSummaries.size > 1) {
                if (isNotEmpty()) append("\n")
                append("Проверенные модели: ${attemptSummaries.joinToString(" · ")}")
            }
        }
        fallbackBaseError.copy(
            kind = finalKind,
            userMessage = summaryMsg,
            detail = detailWithTried
        )
    }

    /**
     * Deterministic fallback order:
     * selectedModelId -> gemini-3.5-flash-lite -> gemini-3.5-flash -> gemini-3.8-flash
     * (skipping blockedModels; appending any other discovered non-blocked 3.5+ Flash models only as safety tail).
     */
    private fun buildOrderedFallbackChain(
        selectedModelId: String,
        blockedLower: Set<String>,
        cleanKey: String
    ): List<String> {
        val result = mutableListOf<String>()
        val seen = hashSetOf<String>()

        fun addIfValid(id: String) {
            val clean = id.trim().removePrefix("models/")
            val lower = clean.lowercase()
            if (clean.isNotEmpty() &&
                lower !in blockedLower &&
                !UserPrefsStore.isLegacyGeminiModel(clean) &&
                seen.add(lower)
            ) {
                result.add(clean)
            }
        }

        // 1. Always start strictly from DataStore selectedModelId
        addIfValid(selectedModelId)

        // 2. Fixed priority chain: gemini-3.5-flash-lite -> gemini-3.5-flash -> gemini-3.8-flash
        UserPrefsStore.PRIORITY_MODEL_IDS.forEach { addIfValid(it) }

        // 3. Safety tail: any other discovered non-blocked 2.5+ Flash models sorted by version DESC
        val cachedForKey = cachedModelsEntry
            ?.takeIf { it.keyHash == cleanKey.hashCode() }
            ?.models
            .orEmpty()
        cachedForKey
            .filter { it.isFlash && UserPrefsStore.isVersionAtLeast(it.id, 2, 5) }
            .forEach { addIfValid(it.id) }

        return result
    }

    private fun compactDiagnosticTag(err: AiResult.Error): String {
        val raw = err.detail
        val httpMatch = Regex("HTTP\\s+(\\d{3})").find(raw)
        if (httpMatch != null) return httpMatch.groupValues[1]
        if (raw.startsWith("TIMEOUT", ignoreCase = true)) return "timeout"
        return when (err.kind) {
            GeminiErrorKind.SERVER_OVERLOADED -> "503"
            GeminiErrorKind.RATE_LIMITED -> "429"
            GeminiErrorKind.MODEL_NOT_FOUND -> "404"
            GeminiErrorKind.BAD_REQUEST -> "400"
            GeminiErrorKind.PARSE_ERROR -> "empty"
            else -> err.kind.name.lowercase()
        }
    }

    private fun supportsZeroThinkingBudget(modelId: String): Boolean {
        val lower = modelId.trim().lowercase()
        if (!lower.startsWith("gemini-")) return false
        if (lower.contains("pro")) return false
        val version = UserPrefsStore.extractGeminiVersion(lower) ?: return false
        // thinkingBudget=0 is a Gemini 2.5 Flash parameter; Gemini 3.x rejects it with HTTP 400
        return version.first == 2 && version.second >= 5 && lower.contains("flash")
    }

    private suspend fun executeGenerateContentWithCompatRetry(
        httpClient: OkHttpClient,
        readTimeoutSec: Int,
        cleanKey: String,
        cleanModel: String,
        systemPrompt: String,
        contents: JSONArray,
        expectJson: Boolean,
        temperature: Double,
        enableGoogleSearch: Boolean,
        isConnectionPing: Boolean,
        maxOutputTokens: Int?
    ): AiResult<RawCloudPayload> {
        // Disable thinking on fast JSON calls & connection pings for snappy latency on Gemini 3.x Flash models
        val shouldDisableThinking = (expectJson || isConnectionPing) &&
            !enableGoogleSearch &&
            supportsZeroThinkingBudget(cleanModel)

        val primary = executeGenerateContentOnce(
            httpClient = httpClient,
            readTimeoutSec = readTimeoutSec,
            cleanKey = cleanKey,
            cleanModel = cleanModel,
            systemPrompt = systemPrompt,
            contents = contents,
            expectJson = expectJson,
            temperature = temperature,
            enableGoogleSearch = enableGoogleSearch,
            compatMinimalPayload = false,
            disableThinking = shouldDisableThinking,
            maxOutputTokens = maxOutputTokens
        )
        // If the model rejected thinkingConfig / responseMimeType / systemInstruction with HTTP 400
        // (and NOT "no longer available", which maps to MODEL_NOT_FOUND), retry once with a minimal payload.
        if (primary is AiResult.Error && primary.kind == GeminiErrorKind.BAD_REQUEST) {
            return executeGenerateContentOnce(
                httpClient = httpClient,
                readTimeoutSec = readTimeoutSec,
                cleanKey = cleanKey,
                cleanModel = cleanModel,
                systemPrompt = systemPrompt,
                contents = contents,
                expectJson = false,
                temperature = temperature,
                enableGoogleSearch = false,
                compatMinimalPayload = true,
                disableThinking = false,
                maxOutputTokens = maxOutputTokens
            )
        }
        return primary
    }

    private fun cloneContentsWithInlinedSystemPrompt(
        contents: JSONArray,
        systemPrompt: String
    ): JSONArray {
        val cloned = JSONArray(contents.toString())
        if (systemPrompt.isBlank()) return cloned
        val prefix = "INSTRUCTIONS:\n$systemPrompt\n\nREQUEST:\n"
        for (i in 0 until cloned.length()) {
            val item = cloned.optJSONObject(i) ?: continue
            if (item.optString("role") == "user") {
                val parts = item.optJSONArray("parts") ?: continue
                for (p in 0 until parts.length()) {
                    val part = parts.optJSONObject(p) ?: continue
                    if (part.has("text")) {
                        part.put("text", prefix + part.optString("text"))
                        return cloned
                    }
                }
                parts.put(JSONObject().put("text", prefix))
                return cloned
            }
        }
        return cloned
    }

    private suspend fun executeGenerateContentOnce(
        httpClient: OkHttpClient,
        readTimeoutSec: Int,
        cleanKey: String,
        cleanModel: String,
        systemPrompt: String,
        contents: JSONArray,
        expectJson: Boolean,
        temperature: Double,
        enableGoogleSearch: Boolean = false,
        compatMinimalPayload: Boolean = false,
        disableThinking: Boolean = false,
        maxOutputTokens: Int? = null
    ): AiResult<RawCloudPayload> {
        val encodedModel = URLEncoder.encode(cleanModel, "UTF-8")
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$encodedModel:generateContent"

        val effectiveContents = if (compatMinimalPayload && systemPrompt.isNotBlank()) {
            cloneContentsWithInlinedSystemPrompt(contents, systemPrompt)
        } else {
            contents
        }

        val payload = JSONObject().apply {
            if (!compatMinimalPayload && systemPrompt.isNotBlank()) {
                put(
                    "systemInstruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", systemPrompt))
                    )
                )
            }
            put("contents", effectiveContents)
            if (enableGoogleSearch && !compatMinimalPayload) {
                put(
                    "tools",
                    JSONArray().put(
                        JSONObject().put("google_search", JSONObject())
                    )
                )
            }
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", temperature)
                    if (maxOutputTokens != null) {
                        put("maxOutputTokens", maxOutputTokens)
                    }
                    if (expectJson && !enableGoogleSearch && !compatMinimalPayload) {
                        put("responseMimeType", "application/json")
                    }
                    if (disableThinking && !compatMinimalPayload) {
                        put("thinkingConfig", JSONObject().put("thinkingBudget", 0))
                    }
                }
            )
        }

        val request = Request.Builder()
            .url(url)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .header("x-goog-api-key", cleanKey)
            .header("Accept", "application/json")
            .build()

        val startMs = System.currentTimeMillis()
        return try {
            httpClient.newCall(request).awaitResponse().use { response ->
                val elapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
                val bodyStr = response.body?.string().orEmpty()

                if (!response.isSuccessful) {
                    val apiErrMsg = extractApiErrorMessage(bodyStr)
                    return mapHttpError(response.code, apiErrMsg, cleanModel)
                }

                val extracted = extractCandidateText(bodyStr)
                if (extracted.isBlank()) {
                    val blockInfo = extractBlockOrFinishReason(bodyStr)
                    return AiResult.Error(
                        kind = GeminiErrorKind.PARSE_ERROR,
                        userMessage = if (blockInfo.isNotBlank()) {
                            "ИИ не вернул текст ($blockInfo). Попробуйте переформулировать запрос."
                        } else {
                            "ИИ вернул пустой ответ. Попробуйте повторить запрос."
                        },
                        detail = "model=$cleanModel ${blockInfo.ifBlank { bodyStr.take(180) }}"
                    )
                }

                val sources = if (enableGoogleSearch) extractGroundingSources(bodyStr) else emptyList()

                AiResult.Success(
                    data = RawCloudPayload(text = extracted, webSources = sources),
                    source = AiSource.CLOUD,
                    latencyMs = elapsed,
                    resolvedModelId = cleanModel
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: UnknownHostException) {
            AiResult.Error(
                kind = GeminiErrorKind.NO_INTERNET,
                userMessage = "Нет подключения к сети. Словарь и обычные тренировки работают офлайн.",
                detail = e.localizedMessage.orEmpty()
            )
        } catch (e: SocketTimeoutException) {
            AiResult.Error(
                kind = GeminiErrorKind.SERVER_OVERLOADED,
                userMessage = "Модель $cleanModel не ответила за $readTimeoutSec сек (таймаут).",
                detail = "TIMEOUT [$cleanModel]: ${e.localizedMessage.orEmpty()}"
            )
        } catch (e: IOException) {
            AiResult.Error(
                kind = GeminiErrorKind.NO_INTERNET,
                userMessage = "Сбой сетевого соединения с Gemini. Проверьте интернет или VPN.",
                detail = e.localizedMessage.orEmpty()
            )
        } catch (e: Exception) {
            AiResult.Error(
                kind = GeminiErrorKind.UNKNOWN,
                userMessage = "Ошибка запроса к ИИ: ${e.localizedMessage ?: "попробуйте снова"}",
                detail = e.toString()
            )
        }
    }

    private fun extractApiErrorMessage(bodyStr: String): String {
        return runCatching {
            JSONObject(bodyStr).optJSONObject("error")?.optString("message").orEmpty()
        }.getOrDefault("")
    }

    private fun mapHttpError(
        code: Int,
        apiMessage: String,
        modelId: String? = null
    ): AiResult.Error {
        val lower = apiMessage.lowercase()
        val detailLine = buildString {
            append("HTTP $code")
            if (!modelId.isNullOrBlank()) append(" [$modelId]")
            if (apiMessage.isNotBlank()) append(": ${apiMessage.take(220)}")
        }
        return when {
            code == 404 || lower.contains("no longer available") -> {
                AiResult.Error(
                    kind = GeminiErrorKind.MODEL_NOT_FOUND,
                    userMessage = "Модель недоступна для вашего ключа (HTTP $code) и скрыта из списка.",
                    detail = detailLine
                )
            }
            lower.contains("location is not supported") ||
                lower.contains("not available in your country") ||
                (lower.contains("region") && code == 400) -> {
                AiResult.Error(
                    kind = GeminiErrorKind.GEO_RESTRICTED,
                    userMessage = "Gemini API ограничен для текущего региона/IP. Включите VPN или используйте локальный Gemini Nano.",
                    detail = detailLine
                )
            }
            code == 401 ||
                lower.contains("api key") ||
                lower.contains("api_key") ||
                lower.contains("key_invalid") -> {
                AiResult.Error(
                    kind = GeminiErrorKind.INVALID_KEY,
                    userMessage = "Неверный или отключённый API-ключ. Проверьте ключ в Настройках.",
                    detail = detailLine
                )
            }
            code == 403 -> {
                AiResult.Error(
                    kind = GeminiErrorKind.INVALID_KEY,
                    userMessage = "Доступ запрещён для этого API-ключа (HTTP 403). Проверьте ключ и ограничения в Google AI Studio.",
                    detail = detailLine
                )
            }
            code == 400 -> {
                AiResult.Error(
                    kind = GeminiErrorKind.BAD_REQUEST,
                    userMessage = "Запрос отклонён сервером Gemini (HTTP 400). Попробуйте другую модель в Настройках.",
                    detail = detailLine
                )
            }
            code == 429 -> {
                AiResult.Error(
                    kind = GeminiErrorKind.RATE_LIMITED,
                    userMessage = "Достигнут лимит бесплатного ключа (429). Подождите минуту или переключитесь на ${UserPrefsStore.FAST_LITE_GEMINI_MODEL_ID}.",
                    detail = detailLine
                )
            }
            code in setOf(500, 502, 503, 504) ||
                lower.contains("high demand") ||
                lower.contains("overloaded") ||
                lower.contains("temporarily unavailable") -> {
                AiResult.Error(
                    kind = GeminiErrorKind.SERVER_OVERLOADED,
                    userMessage = "Сервер Gemini временно перегружен (HTTP $code). Переключитесь на быструю Lite-модель или используйте локальный Gemini Nano.",
                    detail = detailLine
                )
            }
            else -> {
                AiResult.Error(
                    kind = GeminiErrorKind.UNKNOWN,
                    userMessage = "Сервер Gemini временно недоступен (HTTP $code). Попробуйте позже.",
                    detail = detailLine
                )
            }
        }
    }

    /**
     * Extracts text parts from the first candidate while skipping internal thinking parts (`"thought": true`).
     */
    private fun extractCandidateText(rawResponseJson: String): String {
        return runCatching {
            val root = JSONObject(rawResponseJson)
            val candidates = root.optJSONArray("candidates") ?: return ""
            if (candidates.length() == 0) return ""
            val content = candidates.optJSONObject(0)?.optJSONObject("content") ?: return ""
            val parts = content.optJSONArray("parts") ?: return ""

            val answerParts = StringBuilder()
            for (i in 0 until parts.length()) {
                val part = parts.optJSONObject(i) ?: continue
                val partText = part.optString("text").orEmpty()
                if (partText.isEmpty()) continue
                val isThought = part.optBoolean("thought", false)
                if (!isThought) {
                    answerParts.append(partText)
                }
            }
            answerParts.toString().trim()
        }.getOrDefault("")
    }

    private fun extractBlockOrFinishReason(rawResponseJson: String): String {
        return runCatching {
            val root = JSONObject(rawResponseJson)
            val blockReason = root.optJSONObject("promptFeedback")?.optString("blockReason").orEmpty()
            if (blockReason.isNotBlank()) return "blockReason=$blockReason"
            val finishReason = root.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optString("finishReason")
                .orEmpty()
            if (finishReason.isNotBlank() && finishReason != "STOP") "finishReason=$finishReason" else ""
        }.getOrDefault("")
    }

    private fun extractGroundingSources(rawResponseJson: String): List<WebSourceLink> {
        return runCatching {
            val root = JSONObject(rawResponseJson)
            val candidate = root.optJSONArray("candidates")?.optJSONObject(0) ?: return emptyList()
            val grounding = candidate.optJSONObject("groundingMetadata") ?: return emptyList()
            val chunks = grounding.optJSONArray("groundingChunks") ?: return emptyList()
            val sources = mutableListOf<WebSourceLink>()
            for (i in 0 until chunks.length()) {
                val webObj = chunks.optJSONObject(i)?.optJSONObject("web") ?: continue
                val url = webObj.optString("uri").trim()
                val title = webObj.optString("title").trim().ifBlank { url }
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    sources.add(WebSourceLink(title = title, url = url))
                }
            }
            sources.distinctBy { it.url }.take(6)
        }.getOrDefault(emptyList())
    }

    /**
     * Parses GET /v1beta/models keeping ONLY current (3.0+) text generateContent Gemini models,
     * excluding 1.0/1.5/2.0/2.5, non-text models (embedding, imagen, veo, tts, audio, aqa...),
     * and locally blocked models. Sorted strictly by version number DESCENDING (e.g. 3.8, 3.5, 3.0).
     */
    private fun parseModelsList(
        rawJson: String,
        blockedModels: Set<String>
    ): List<CloudGeminiModel> {
        val blockedLower = blockedModels.map { it.lowercase() }.toSet()
        return runCatching {
            val root = JSONObject(rawJson)
            val arr = root.optJSONArray("models") ?: return emptyList()
            val rawModels = mutableListOf<CloudGeminiModel>()

            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val fullName = obj.optString("name").trim()
                val id = fullName.removePrefix("models/").trim()
                if (id.isBlank()) continue

                val lower = id.lowercase()
                if (!lower.startsWith("gemini-")) continue
                if (UserPrefsStore.isLegacyGeminiModel(id)) continue
                if (lower in blockedLower) continue
                if (EXCLUDED_MODEL_TOKENS.any { lower.contains(it) }) continue

                val methods = obj.optJSONArray("supportedGenerationMethods")
                var supportsGenerate = false
                if (methods != null) {
                    for (mIdx in 0 until methods.length()) {
                        if (methods.optString(mIdx) == "generateContent") {
                            supportsGenerate = true
                            break
                        }
                    }
                }
                if (!supportsGenerate) continue

                val displayName = obj.optString("displayName").trim().ifBlank { id }
                rawModels.add(
                    CloudGeminiModel(
                        id = id,
                        displayName = displayName,
                        isFlash = lower.contains("flash"),
                        isLite = lower.contains("lite"),
                        isRecommended = false
                    )
                )
            }

            // Sort strictly by version number DESCENDING (e.g. 3.8 before 3.5 before 3.0), NOT alphabetically
            val sorted = rawModels
                .distinctBy { it.id.lowercase() }
                .sortedWith(
                    compareByDescending<CloudGeminiModel> {
                        UserPrefsStore.extractGeminiVersion(it.id)?.first ?: 0
                    }.thenByDescending {
                        UserPrefsStore.extractGeminiVersion(it.id)?.second ?: 0
                    }.thenBy { modelTierWithinSameVersion(it.id) }
                )
                .take(16)

            if (sorted.isEmpty()) {
                emptyList()
            } else {
                val preferredRecId = sorted.firstOrNull {
                    it.id.equals(UserPrefsStore.DEFAULT_GEMINI_MODEL_ID, ignoreCase = true)
                }?.id ?: sorted.firstOrNull {
                    it.id.equals(UserPrefsStore.FAST_LITE_GEMINI_MODEL_ID, ignoreCase = true)
                }?.id ?: sorted.firstOrNull { it.isFlash }?.id
                    ?: sorted.first().id

                sorted.map { item ->
                    item.copy(isRecommended = item.id.equals(preferredRecId, ignoreCase = true))
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun modelTierWithinSameVersion(id: String): Int {
        val lower = id.lowercase()
        val isUnstable = lower.contains("preview") || lower.contains("exp")
        val base = when {
            lower.contains("flash") && lower.contains("lite") -> 0
            lower.contains("flash") -> 10
            lower.contains("pro") -> 20
            else -> 30
        }
        return base + if (isUnstable) 5 else 0
    }

    private suspend fun compressImageFileToBase64Jpeg(
        filePath: String,
        maxSidePx: Int = 1024,
        jpegQuality: Int = 80
    ): String? = withContext(Dispatchers.IO) {
        val file = File(filePath)
        if (!file.exists() || !file.isFile) return@withContext null

        runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, boundsOpts)
            val srcW = boundsOpts.outWidth
            val srcH = boundsOpts.outHeight
            if (srcW <= 0 || srcH <= 0) return@runCatching null

            var sampleSize = 1
            val longestSrc = max(srcW, srcH)
            while (longestSrc / (sampleSize * 2) >= maxSidePx) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
                ?: return@runCatching null

            val longestDecoded = max(decoded.width, decoded.height)
            val finalBitmap = if (longestDecoded > maxSidePx) {
                val scale = maxSidePx.toFloat() / longestDecoded.toFloat()
                val targetW = (decoded.width * scale).roundToInt().coerceAtLeast(1)
                val targetH = (decoded.height * scale).roundToInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            val out = ByteArrayOutputStream()
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, jpegQuality, out)
            finalBitmap.recycle()

            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        }.getOrNull()
    }

    companion object {
        private const val MODELS_CACHE_TTL_MS = 10L * 60L * 1000L
        private val EXCLUDED_MODEL_TOKENS = listOf(
            "embedding",
            "imagen",
            "image",
            "vision",
            "veo",
            "tts",
            "audio",
            "live",
            "aqa",
            "robotics",
            "computer-use",
            "deep-research",
            "lyria",
            "dialog",
            "learnlm",
            "thinking-exp",
            "bison",
            "gecko",
            "gemma"
        )
    }
}
