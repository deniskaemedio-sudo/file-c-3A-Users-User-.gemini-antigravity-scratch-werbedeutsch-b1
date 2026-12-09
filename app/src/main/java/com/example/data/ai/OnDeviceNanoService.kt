package com.example.data.ai

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.data.model.WordEntity
import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.GenerativeModel
import com.google.mlkit.genai.prompt.ImagePart
import com.google.mlkit.genai.prompt.TextPart
import com.google.mlkit.genai.prompt.generateContentRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * On-device offline AI service powered by Gemini Nano via ML Kit GenAI Prompt API.
 * All ML Kit calls are safely guarded so devices without AICore / Gemini Nano never crash.
 * Caller MUST invoke [close] when the owning ViewModel is cleared.
 */
class OnDeviceNanoService {

    private val modelLock = Any()
    @Volatile
    private var modelInstance: GenerativeModel? = null
    @Volatile
    private var isClosed: Boolean = false
    private val downloadMutex = Mutex()
    private val inferenceMutex = Mutex()

    private val _statusState = MutableStateFlow<NanoStatusState>(NanoStatusState.Checking)
    val statusState: StateFlow<NanoStatusState> = _statusState.asStateFlow()

    private fun getOrCreateModel(): GenerativeModel? {
        synchronized(modelLock) {
            if (isClosed) return null
            if (modelInstance != null) return modelInstance
            return runCatching {
                Generation.getClient().also { modelInstance = it }
            }.getOrNull()
        }
    }

    suspend fun refreshStatus(): NanoStatusState = withContext(Dispatchers.IO) {
        val current = _statusState.value
        if (current is NanoStatusState.Downloading && downloadMutex.isLocked) {
            return@withContext current
        }
        val model = getOrCreateModel()
        if (model == null) {
            val state = NanoStatusState.Unavailable("AICore / Gemini Nano недоступен на этом устройстве")
            _statusState.value = state
            return@withContext state
        }

        val resolved = try {
            val status = withTimeoutOrNull(4_000L) {
                model.checkStatus()
            }
            when (status) {
                FeatureStatus.AVAILABLE -> NanoStatusState.Available
                FeatureStatus.DOWNLOADABLE -> NanoStatusState.Downloadable
                FeatureStatus.DOWNLOADING -> NanoStatusState.Downloading()
                FeatureStatus.UNAVAILABLE -> NanoStatusState.Unavailable(
                    "Модель Gemini Nano не поддерживается на этом устройстве"
                )
                null -> NanoStatusState.Unavailable(
                    "Служба AICore не ответила — Gemini Nano недоступен на этом устройстве"
                )
                else -> NanoStatusState.Unavailable("Неизвестный статус Gemini Nano")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (err: Exception) {
            NanoStatusState.Unavailable(err.localizedMessage ?: "Gemini Nano недоступен")
        }

        _statusState.value = resolved
        resolved
    }

    suspend fun downloadModel(): NanoStatusState = withContext(Dispatchers.IO) {
        downloadMutex.withLock {
            val model = getOrCreateModel()
            if (model == null) {
                val unavailable = NanoStatusState.Unavailable("Устройство не поддерживает Gemini Nano")
                _statusState.value = unavailable
                return@withLock unavailable
            }

            var totalBytes = 0L
            _statusState.value = NanoStatusState.Downloading(0L, 0L)

            val result = try {
                model.download().collect { status ->
                    when (status) {
                        is DownloadStatus.DownloadStarted -> {
                            totalBytes = status.bytesToDownload
                            _statusState.value = NanoStatusState.Downloading(
                                bytesDownloaded = 0L,
                                totalBytes = totalBytes
                            )
                        }
                        is DownloadStatus.DownloadProgress -> {
                            _statusState.value = NanoStatusState.Downloading(
                                bytesDownloaded = status.totalBytesDownloaded,
                                totalBytes = totalBytes
                            )
                        }
                        DownloadStatus.DownloadCompleted -> {
                            _statusState.value = NanoStatusState.Available
                        }
                        is DownloadStatus.DownloadFailed -> {
                            _statusState.value = NanoStatusState.Downloadable
                        }
                    }
                }
                _statusState.value
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                refreshStatus()
            }
            result
        }
    }

    private suspend fun ensureNanoReady(): AiResult.Error? {
        return when (val status = refreshStatus()) {
            NanoStatusState.Available -> null
            NanoStatusState.Downloadable -> AiResult.Error(
                kind = GeminiErrorKind.NANO_DOWNLOADABLE,
                userMessage = "Локальная модель Gemini Nano готова к загрузке. Скачайте её в 1 клик для офлайн-работы.",
                nanoDownloadable = true
            )
            is NanoStatusState.Downloading -> AiResult.Error(
                kind = GeminiErrorKind.NANO_DOWNLOADING,
                userMessage = "Локальный ИИ Gemini Nano ещё скачивается. Дождитесь завершения загрузки."
            )
            NanoStatusState.Checking -> AiResult.Error(
                kind = GeminiErrorKind.NANO_UNAVAILABLE,
                userMessage = "Проверяем доступность Gemini Nano. Попробуйте через секунду."
            )
            is NanoStatusState.Unavailable -> AiResult.Error(
                kind = GeminiErrorKind.NANO_UNAVAILABLE,
                userMessage = "Встроенный Gemini Nano не поддерживается этим устройством. Используйте облачный API-ключ в Настройках.",
                detail = status.reason
            )
        }
    }

    suspend fun scanOrGenerateCard(
        descriptionHint: String,
        localImagePath: String?
    ): AiResult<AiGeneratedCard> = withContext(Dispatchers.IO) {
        ensureNanoReady()?.let { return@withContext it }

        val model = getOrCreateModel()
            ?: return@withContext AiResult.Error(
                kind = GeminiErrorKind.NANO_UNAVAILABLE,
                userMessage = "Gemini Nano недоступен на этом устройстве."
            )

        val bitmap = if (!localImagePath.isNullOrBlank()) {
            decodeScaledBitmap(localImagePath, maxSidePx = 768)
        } else {
            null
        }

        if (bitmap == null && descriptionHint.isBlank()) {
            return@withContext AiResult.Error(
                kind = GeminiErrorKind.PARSE_ERROR,
                userMessage = "Добавьте фото или введите короткое описание термина."
            )
        }

        val prompt = buildString {
            appendLine("Du bist ein deutscher Werbetechnik-Meister (Niveau B1). Gib NUR ein JSON-Objekt ohne Markdown zurück:")
            appendLine("""{"processStage":1,"wordType":"Инструмент","article":"der","word":"Rakel","pluralOrPerfekt":"Pl: -","translationRu":"ракель","workshopTerm":"Filzrakel","breakdown":"","exampleDe":"Nimm den Rakel für die Folie.","exampleRu":"Возьми ракель для плёнки.","imageSearchQuery":"squeegee vinyl"}""")
            appendLine("Erlaubte processStage: 1..7. Erlaubte wordType: Инструмент | Материал | Оборудование | Конструкция / Деталь | Действие / Глагол | Фраза / Брак / Документ. Erlaubte article: der | die | das | verb | phrase.")
            if (bitmap != null) {
                appendLine("Analysiere das Foto aus der Werbetechnik-Werkstatt.")
            }
            if (descriptionHint.isNotBlank()) {
                appendLine("Hinweis/Begriff: \"$descriptionHint\".")
            }
            append("Gib nur das JSON für genau EINEN deutschen Fachbegriff aus:")
        }

        val startMs = System.currentTimeMillis()
        try {
            var rawText = ""
            var multimodalFailed = false

            if (bitmap != null) {
                try {
                    val req = generateContentRequest(ImagePart(bitmap), TextPart(prompt)) {
                        temperature = 0.25f
                    }
                    rawText = inferenceMutex.withLock {
                        withTimeout(30_000L) {
                            model.generateContent(req).candidates.firstOrNull()?.text.orEmpty()
                        }
                    }
                } catch (e: TimeoutCancellationException) {
                    multimodalFailed = true
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    multimodalFailed = true
                }
            }

            if ((bitmap == null || multimodalFailed) && descriptionHint.isNotBlank()) {
                try {
                    val req = generateContentRequest(TextPart(prompt)) {
                        temperature = 0.25f
                    }
                    rawText = inferenceMutex.withLock {
                        withTimeout(30_000L) {
                            model.generateContent(req).candidates.firstOrNull()?.text.orEmpty()
                        }
                    }
                } catch (e: TimeoutCancellationException) {
                    rawText = ""
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    rawText = ""
                }
            }

            val elapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
            val parsed = AiJsonParser.parseGeneratedCard(rawText)

            if (parsed != null && parsed.word.isNotBlank()) {
                AiResult.Success(parsed, AiSource.ON_DEVICE, elapsed)
            } else if (bitmap != null && descriptionHint.isBlank()) {
                AiResult.Error(
                    kind = GeminiErrorKind.NANO_PHOTO_HINT,
                    userMessage = "Локальный ИИ лучше работает с текстом — добавьте пару слов описания или подключите облачный ключ",
                    detail = rawText.take(160)
                )
            } else {
                AiResult.Error(
                    kind = GeminiErrorKind.PARSE_ERROR,
                    userMessage = "Локальный ИИ не смог разобрать ответ. Уточните описание или используйте облачный режим.",
                    detail = rawText.take(160)
                )
            }
        } catch (e: TimeoutCancellationException) {
            AiResult.Error(
                kind = GeminiErrorKind.UNKNOWN,
                userMessage = "Локальный Gemini Nano не успел ответить за 30 сек. Попробуйте ещё раз.",
                detail = e.toString()
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (bitmap != null && descriptionHint.isBlank()) {
                AiResult.Error(
                    kind = GeminiErrorKind.NANO_PHOTO_HINT,
                    userMessage = "Локальный ИИ лучше работает с текстом — добавьте пару слов описания или подключите облачный ключ",
                    detail = e.localizedMessage.orEmpty()
                )
            } else {
                AiResult.Error(
                    kind = GeminiErrorKind.UNKNOWN,
                    userMessage = "Ошибка локального Gemini Nano: ${e.localizedMessage ?: "попробуйте снова"}",
                    detail = e.toString()
                )
            }
        } finally {
            bitmap?.recycle()
        }
    }

    suspend fun sendDialogTurn(
        scenario: AiDialogScenario,
        level: AiDialogLevel,
        focusWords: List<WordEntity>,
        history: List<AiDialogHistoryItem>,
        userMessageDe: String?
    ): AiResult<AiDialogTurnResponse> = withContext(Dispatchers.IO) {
        ensureNanoReady()?.let { return@withContext it }

        val model = getOrCreateModel()
            ?: return@withContext AiResult.Error(
                kind = GeminiErrorKind.NANO_UNAVAILABLE,
                userMessage = "Gemini Nano недоступен на этом устройстве."
            )

        val shortVocab = focusWords.take(5).joinToString(", ") { it.fullGermanDisplay }
            .ifBlank { "der Leuchtkasten, die Folie, der Rakel, die Montage" }

        // Compact prompt + ONLY last 5 turns so Gemini Nano stays well inside its ~4000-token window
        val recentTurns = history.takeLast(5)
        val prompt = buildString {
            appendLine("Rollenspiel Werbetechnik (${level.code}). Rolle: ${scenario.rolePartnerDe}. Szene: ${scenario.subtitleDe}.")
            appendLine("Nutze Wörter: $shortVocab.")
            appendLine("Antworte NUR als JSON ohne Markdown:")
            appendLine("""{"replyDe":"1-2 kurze deutsche Sätze mit Frage","replyRu":"Перевод на русский","feedback":null,"quickHintsDe":["Antwort 1","Antwort 2"],"usefulTerms":[{"processStage":${scenario.stages.first().stageNumber},"wordType":"Материал","article":"die","word":"Folie","pluralOrPerfekt":"Pl: -n","translationRu":"плёнка","workshopTerm":"","breakdown":"","exampleDe":"Die Folie ist fertig.","exampleRu":"Плёнка готова.","imageSearchQuery":"vinyl film"}]}""")
            appendLine("Wenn Nutzer Fehler machte, setze feedback: {\"correctedDe\":\"...\",\"explanationRu\":\"...\"}.")
            if (recentTurns.isNotEmpty()) {
                appendLine("Verlauf:")
                recentTurns.forEach { turn ->
                    val speaker = if (turn.isUser) "Nutzer" else "Du"
                    appendLine("$speaker: ${turn.textDe}")
                }
            }
            if (userMessageDe == null) {
                append("Starte jetzt das Gespräch mit kurzer Begrüßung und erster Frage (JSON):")
            } else {
                appendLine("Nutzer: $userMessageDe")
                append("Deine Antwort (JSON):")
            }
        }

        val startMs = System.currentTimeMillis()
        try {
            val req = generateContentRequest(TextPart(prompt)) {
                temperature = 0.55f
            }
            val rawText = inferenceMutex.withLock {
                withTimeout(30_000L) {
                    model.generateContent(req).candidates.firstOrNull()?.text.orEmpty().trim()
                }
            }
            val elapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)

            val parsed = AiJsonParser.parseDialogTurn(rawText, fallbackStage = scenario.stages.first())
            if (parsed != null && parsed.replyDe.isNotBlank()) {
                AiResult.Success(parsed, AiSource.ON_DEVICE, elapsed)
            } else if (rawText.isNotBlank() && !rawText.startsWith("{") && !rawText.startsWith("```")) {
                // Graceful plain-text fallback if small Nano model responded in plain German instead of JSON
                AiResult.Success(
                    data = AiDialogTurnResponse(
                        replyDe = rawText.take(400),
                        replyRu = "Перевод недоступен в коротком офлайн-ответе",
                        feedback = null,
                        quickHintsDe = listOf("Alles klar, machen wir so.", "Kannst du das kurz prüfen?"),
                        usefulTerms = emptyList()
                    ),
                    source = AiSource.ON_DEVICE,
                    latencyMs = elapsed
                )
            } else {
                AiResult.Error(
                    kind = GeminiErrorKind.PARSE_ERROR,
                    userMessage = "Локальный ИИ вернул неполный ответ. Попробуйте отправить сообщение ещё раз.",
                    detail = rawText.take(160)
                )
            }
        } catch (e: TimeoutCancellationException) {
            AiResult.Error(
                kind = GeminiErrorKind.UNKNOWN,
                userMessage = "Локальный Gemini Nano не успел ответить за 30 сек. Попробуйте ещё раз.",
                detail = e.toString()
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AiResult.Error(
                kind = GeminiErrorKind.UNKNOWN,
                userMessage = "Ошибка локального Gemini Nano: ${e.localizedMessage ?: "попробуйте снова"}",
                detail = e.toString()
            )
        }
    }

    suspend fun generateMasterTip(
        word: WordEntity
    ): AiResult<AiMasterTip> = withContext(Dispatchers.IO) {
        ensureNanoReady()?.let { return@withContext it }

        val model = getOrCreateModel()
            ?: return@withContext AiResult.Error(
                kind = GeminiErrorKind.NANO_UNAVAILABLE,
                userMessage = "Gemini Nano недоступен на этом устройстве."
            )

        val prompt = buildString {
            appendLine("Du bist ein deutscher Werbetechnik-Meister. Erkläre für einen russischsprachigen Kollegen (B1) kurz als JSON ohne Markdown:")
            appendLine("""{"whereUsedRu":"Где применяют в цеху (1-2 предл. на русском)","differenceRu":"С чем путают и отличие (1-2 предл. на русском)","extraPhraseDe":"Короткая живая фраза на немецком","extraPhraseRu":"Перевод фразы на русский"}""")
            appendLine("Begriff: ${word.fullGermanDisplay} — ${word.russianTranslation} (${word.parsedStage.subtitleDe}).")
            if (word.workshopTerm.isNotBlank()) appendLine("Werkstatt: ${word.workshopTerm}.")
            append("JSON:")
        }

        val startMs = System.currentTimeMillis()
        try {
            val req = generateContentRequest(TextPart(prompt)) {
                temperature = 0.4f
            }
            val rawText = inferenceMutex.withLock {
                withTimeout(30_000L) {
                    model.generateContent(req).candidates.firstOrNull()?.text.orEmpty().trim()
                }
            }
            val elapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)

            val parsed = AiJsonParser.parseMasterTip(rawText, AiSource.ON_DEVICE)
            if (parsed != null && parsed.whereUsedRu.isNotBlank()) {
                AiResult.Success(parsed, AiSource.ON_DEVICE, elapsed)
            } else {
                AiResult.Error(
                    kind = GeminiErrorKind.PARSE_ERROR,
                    userMessage = "Локальный ИИ не смог сформировать совет. Попробуйте ещё раз.",
                    detail = rawText.take(160)
                )
            }
        } catch (e: TimeoutCancellationException) {
            AiResult.Error(
                kind = GeminiErrorKind.UNKNOWN,
                userMessage = "Локальный Gemini Nano не успел сформировать совет за 30 сек.",
                detail = e.toString()
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AiResult.Error(
                kind = GeminiErrorKind.UNKNOWN,
                userMessage = "Ошибка локального Gemini Nano: ${e.localizedMessage ?: "попробуйте снова"}",
                detail = e.toString()
            )
        }
    }

    suspend fun generateWordDialogue(
        word: WordEntity
    ): AiResult<WordMiniDialogue> = withContext(Dispatchers.IO) {
        ensureNanoReady()?.let { return@withContext it }

        val model = getOrCreateModel()
            ?: return@withContext AiResult.Error(
                kind = GeminiErrorKind.NANO_UNAVAILABLE,
                userMessage = "Gemini Nano недоступен на этом устройстве."
            )

        val prompt = buildString {
            appendLine("Schreibe einen kurzen natürlichen Werbetechnik-Dialog (4 Zeilen, Deutsch B1) als JSON ohne Markdown:")
            appendLine("""{"situationRu":"Ситуация (4-6 слов по-русски)","lines":[{"speakerDe":"Meister","textDe":"...","textRu":"..."},{"speakerDe":"Kollege","textDe":"...","textRu":"..."},{"speakerDe":"Meister","textDe":"...","textRu":"..."},{"speakerDe":"Kollege","textDe":"...","textRu":"..."}]}""")
            appendLine("Begriff: ${word.fullGermanDisplay} (${word.russianTranslation}), Bereich: ${word.parsedStage.subtitleDe}.")
            append("JSON:")
        }

        val startMs = System.currentTimeMillis()
        try {
            val req = generateContentRequest(TextPart(prompt)) {
                temperature = 0.55f
            }
            val rawText = inferenceMutex.withLock {
                withTimeout(30_000L) {
                    model.generateContent(req).candidates.firstOrNull()?.text.orEmpty().trim()
                }
            }
            val elapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
            val parsed = AiJsonParser.parseWordMiniDialogue(rawText, AiSource.ON_DEVICE)
            if (parsed != null && parsed.lines.size >= 2) {
                AiResult.Success(parsed, AiSource.ON_DEVICE, elapsed)
            } else {
                AiResult.Error(
                    kind = GeminiErrorKind.PARSE_ERROR,
                    userMessage = "Локальный ИИ не смог составить диалог. Попробуйте ещё раз.",
                    detail = rawText.take(160)
                )
            }
        } catch (e: TimeoutCancellationException) {
            AiResult.Error(
                kind = GeminiErrorKind.UNKNOWN,
                userMessage = "Локальный Gemini Nano не успел составить диалог за 30 сек.",
                detail = e.toString()
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AiResult.Error(
                kind = GeminiErrorKind.UNKNOWN,
                userMessage = "Ошибка локального Gemini Nano: ${e.localizedMessage ?: "попробуйте снова"}",
                detail = e.toString()
            )
        }
    }

    suspend fun selectBestImageFromCollage(
        collageBitmap: Bitmap,
        prompt: String
    ): AiResult<AiImageRerankChoice> = withContext(Dispatchers.IO) {
        ensureNanoReady()?.let { return@withContext it }

        val model = getOrCreateModel()
            ?: return@withContext AiResult.Error(
                kind = GeminiErrorKind.NANO_UNAVAILABLE,
                userMessage = "Gemini Nano недоступен на этом устройстве."
            )

        val compactPrompt = buildString {
            appendLine(prompt)
            append("""Antworte NUR als JSON ohne Markdown: {"bestIndex":1..6 oder -1,"reasonRu":"3-6 слов","suggestedQuery":""}""")
        }

        val startMs = System.currentTimeMillis()
        try {
            val req = generateContentRequest(ImagePart(collageBitmap), TextPart(compactPrompt)) {
                temperature = 0.15f
            }
            val rawText = inferenceMutex.withLock {
                withTimeout(30_000L) {
                    model.generateContent(req).candidates.firstOrNull()?.text.orEmpty().trim()
                }
            }
            val elapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
            val parsed = AiJsonParser.parseImageRerank(rawText)
            if (parsed != null) {
                AiResult.Success(parsed, AiSource.ON_DEVICE, elapsed)
            } else {
                AiResult.Error(
                    kind = GeminiErrorKind.NANO_PHOTO_HINT,
                    userMessage = "Локальный Gemini Nano не смог оценить коллаж — подключите облачный API-ключ для точного визуального отбора.",
                    detail = rawText.take(160)
                )
            }
        } catch (e: TimeoutCancellationException) {
            AiResult.Error(
                kind = GeminiErrorKind.NANO_PHOTO_HINT,
                userMessage = "Локальный Gemini Nano не успел оценить коллаж — подключите облачный ключ в Настройках.",
                detail = e.toString()
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AiResult.Error(
                kind = GeminiErrorKind.NANO_PHOTO_HINT,
                userMessage = "Локальный Gemini Nano не поддерживает анализ коллажа на этом устройстве — используйте облачный ключ в Настройках.",
                detail = e.localizedMessage.orEmpty()
            )
        }
    }

    suspend fun generateSectionDeck(
        mode: WorkshopDeckMode,
        topic: String,
        existingGermanWords: List<String>,
        targetCount: Int = 6
    ): AiResult<AiGeneratedSectionDraft> = withContext(Dispatchers.IO) {
        ensureNanoReady()?.let { return@withContext it }

        val model = getOrCreateModel()
            ?: return@withContext AiResult.Error(
                kind = GeminiErrorKind.NANO_UNAVAILABLE,
                userMessage = "Gemini Nano недоступен на этом устройстве."
            )

        val count = targetCount.coerceIn(5, 6)
        val trimmedTopic = topic.trim().ifBlank { mode.labelRu }
        val existingShort = existingGermanWords.take(20).joinToString(", ")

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

        val prompt = buildString {
            appendLine("Du bist ein deutscher Werbetechnik-Meister (B1). Erstelle GENAU $count kompakte Fachbegriffe als JSON ohne Markdown:")
            appendLine("""{"sectionTitleRu":"Название","sectionSubtitleDe":"Titel","sectionDescriptionRu":"Кратко","iconKey":"$fallbackIcon","accentHex":"$fallbackAccent","cards":[{"processStage":4,"wordType":"Действие / Глагол","article":"verb","word":"laminieren","pluralOrPerfekt":"hat laminiert","translationRu":"ламинировать","workshopTerm":"","breakdown":"","exampleDe":"Wir laminieren den Druck.","exampleRu":"Мы ламинируем печать.","imageSearchQuery":"laminator"}]}""")
            if (mode == WorkshopDeckMode.VERBS) {
                appendLine("NUR deutsche Verben aus der Werbetechnik (article=\"verb\", wordType=\"Действие / Глагол\").")
            }
            appendLine("Thema: \"$trimmedTopic\". Halte Beispiele sehr kurz (max. 6 Wörter).")
            if (existingShort.isNotBlank()) {
                appendLine("Nicht wiederholen: $existingShort.")
            }
            append("JSON:")
        }

        val startMs = System.currentTimeMillis()
        try {
            val req = generateContentRequest(TextPart(prompt)) {
                temperature = 0.3f
            }
            val rawText = inferenceMutex.withLock {
                withTimeout(35_000L) {
                    model.generateContent(req).candidates.firstOrNull()?.text.orEmpty().trim()
                }
            }
            val elapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
            val parsed = AiJsonParser.parseSectionDraft(
                rawText = rawText,
                fallbackTitleRu = trimmedTopic,
                fallbackIconKey = fallbackIcon,
                fallbackAccentHex = fallbackAccent,
                webSources = emptyList(),
                usedWebSearch = false
            )
            if (parsed != null && parsed.cards.isNotEmpty()) {
                val notice = if (mode == WorkshopDeckMode.WEB_DISCOVERY) {
                    "Офлайн-режим Nano (без выхода в интернет): собрана компактная подборка из базы модели"
                } else null
                AiResult.Success(
                    data = parsed.copy(cards = parsed.cards.take(6)),
                    source = AiSource.ON_DEVICE,
                    latencyMs = elapsed,
                    fallbackNoticeRu = notice
                )
            } else {
                AiResult.Error(
                    kind = GeminiErrorKind.PARSE_ERROR,
                    userMessage = "Локальный Gemini Nano не смог собрать раздел целиком. Подключите облачный ключ в Настройках для генерации больших подборок.",
                    detail = rawText.take(160)
                )
            }
        } catch (e: TimeoutCancellationException) {
            AiResult.Error(
                kind = GeminiErrorKind.UNKNOWN,
                userMessage = "Локальный Gemini Nano не успел собрать раздел за 35 сек. Попробуйте ещё раз или подключите облачный ключ.",
                detail = e.toString()
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AiResult.Error(
                kind = GeminiErrorKind.UNKNOWN,
                userMessage = "Ошибка локального Gemini Nano: ${e.localizedMessage ?: "попробуйте снова"}",
                detail = e.toString()
            )
        }
    }

    suspend fun auditWordsBatch(
        words: List<WordEntity>
    ): AiResult<List<AiWordAuditSuggestion>> = withContext(Dispatchers.IO) {
        ensureNanoReady()?.let { return@withContext it }

        val model = getOrCreateModel()
            ?: return@withContext AiResult.Error(
                kind = GeminiErrorKind.NANO_UNAVAILABLE,
                userMessage = "Gemini Nano недоступен на этом устройстве."
            )

        val limited = words.take(6)
        val inspectedById = limited.associateBy { it.id }

        val prompt = buildString {
            appendLine("Prüfe diese deutschen Werbetechnik-Wörter auf echte Fehler (Artikel, Rechtschreibung, Übersetzung). Gib NUR JSON zurück:")
            appendLine("""{"issues":[{"wordId":1,"article":null,"word":null,"grammarForm":null,"translationRu":null,"workshopTerm":null,"exampleDe":null,"exampleRu":null,"reasonRu":"Причина"}]}""")
            appendLine("Wenn alles korrekt ist: {\"issues\":[]}.")
            limited.forEach { w ->
                appendLine("id=${w.id} | ${w.fullGermanDisplay} (${w.grammarForm}) = ${w.russianTranslation} | Ex: ${w.exampleDe}")
            }
            append("JSON:")
        }

        val startMs = System.currentTimeMillis()
        try {
            val req = generateContentRequest(TextPart(prompt)) {
                temperature = 0.1f
            }
            val rawText = inferenceMutex.withLock {
                withTimeout(30_000L) {
                    model.generateContent(req).candidates.firstOrNull()?.text.orEmpty().trim()
                }
            }
            val elapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
            val parsed = AiJsonParser.parseAuditSuggestions(rawText, inspectedById)
            if (parsed == null) {
                AiResult.Error(
                    kind = GeminiErrorKind.PARSE_ERROR,
                    userMessage = "Локальный Gemini Nano вернул неполный ответ при аудите. Попробуйте ещё раз.",
                    detail = rawText.take(160)
                )
            } else {
                AiResult.Success(parsed, AiSource.ON_DEVICE, elapsed)
            }
        } catch (e: TimeoutCancellationException) {
            AiResult.Error(
                kind = GeminiErrorKind.UNKNOWN,
                userMessage = "Локальный Gemini Nano не успел проверить пакет за 30 сек. Попробуйте ещё раз.",
                detail = e.toString()
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AiResult.Error(
                kind = GeminiErrorKind.UNKNOWN,
                userMessage = "Ошибка локального Gemini Nano при аудите: ${e.localizedMessage ?: "попробуйте снова"}",
                detail = e.toString()
            )
        }
    }

    fun close() {
        synchronized(modelLock) {
            isClosed = true
            runCatching { modelInstance?.close() }
            modelInstance = null
        }
    }

    private fun decodeScaledBitmap(filePath: String, maxSidePx: Int): Bitmap? {
        val file = File(filePath)
        if (!file.exists() || !file.isFile) return null
        return runCatching {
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
            if (longestDecoded > maxSidePx) {
                val scale = maxSidePx.toFloat() / longestDecoded.toFloat()
                val targetW = (decoded.width * scale).roundToInt().coerceAtLeast(1)
                val targetH = (decoded.height * scale).roundToInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }
        }.getOrNull()
    }
}
