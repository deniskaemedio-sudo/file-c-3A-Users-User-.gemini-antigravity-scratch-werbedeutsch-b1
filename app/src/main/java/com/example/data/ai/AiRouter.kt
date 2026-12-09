package com.example.data.ai

import android.graphics.Bitmap
import com.example.data.model.WordEntity
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.StateFlow

/**
 * Hybrid AI Router that transparently dispatches requests between:
 * - Cloud Gemini Developer API (BYOK) via [GeminiCloudService]
 * - On-Device Gemini Nano (offline) via [OnDeviceNanoService]
 */
class AiRouter(
    private val cloudService: GeminiCloudService = GeminiCloudService(),
    private val nanoService: OnDeviceNanoService = OnDeviceNanoService()
) {
    val nanoStatus: StateFlow<NanoStatusState> = nanoService.statusState

    suspend fun refreshNanoStatus(): NanoStatusState = nanoService.refreshStatus()

    suspend fun downloadNanoModel(): NanoStatusState = nanoService.downloadModel()

    suspend fun listCloudModels(
        apiKey: String,
        forceRefresh: Boolean = false
    ): AiResult<List<CloudGeminiModel>> = cloudService.listAvailableModels(apiKey, forceRefresh)

    fun pickFastLite35PlusModel(
        models: List<CloudGeminiModel>,
        blockedModels: Set<String>
    ): String = cloudService.pickFastLite35PlusModel(models, blockedModels)

    fun pickBestCloudModel(
        models: List<CloudGeminiModel>,
        blockedModels: Set<String> = emptySet(),
        preferLite: Boolean = false
    ): String? = cloudService.pickBestModel(models, blockedModels = blockedModels, preferLite = preferLite)

    suspend fun testHybridConnection(
        apiKey: String,
        modelId: String
    ): HybridConnectionTestResult = coroutineScope {
        val nanoDeferred = async { nanoService.refreshStatus() }
        val cloudDeferred = async {
            if (apiKey.trim().isNotEmpty()) {
                cloudService.testConnectionWithDiscovery(
                    apiKey = apiKey,
                    requestedModelId = modelId
                )
            } else {
                AiResult.Error(
                    kind = GeminiErrorKind.NO_API_KEY,
                    userMessage = "Облачный API-ключ не указан"
                ) to emptyList()
            }
        }

        val (cloud, discovered) = cloudDeferred.await()
        val nano = nanoDeferred.await()
        val resolvedModel = (cloud as? AiResult.Success)?.resolvedModelId

        HybridConnectionTestResult(
            cloudResult = cloud,
            nanoStatus = nano,
            resolvedModelId = resolvedModel,
            discoveredModels = discovered
        )
    }

    suspend fun scanOrGenerateCard(
        mode: AiMode,
        apiKey: String,
        modelId: String,
        descriptionHint: String,
        localImagePath: String?
    ): AiResult<AiGeneratedCard> = route(
        mode = mode,
        apiKey = apiKey,
        cloudCall = {
            cloudService.scanOrGenerateCard(
                apiKey = apiKey,
                modelId = modelId,
                descriptionHint = descriptionHint,
                localImagePath = localImagePath
            )
        },
        nanoCall = {
            nanoService.scanOrGenerateCard(
                descriptionHint = descriptionHint,
                localImagePath = localImagePath
            )
        }
    )

    suspend fun sendDialogTurn(
        mode: AiMode,
        apiKey: String,
        modelId: String,
        scenario: AiDialogScenario,
        level: AiDialogLevel,
        focusWords: List<WordEntity>,
        history: List<AiDialogHistoryItem>,
        userMessageDe: String?
    ): AiResult<AiDialogTurnResponse> = route(
        mode = mode,
        apiKey = apiKey,
        cloudCall = {
            cloudService.sendDialogTurn(
                apiKey = apiKey,
                modelId = modelId,
                scenario = scenario,
                level = level,
                focusWords = focusWords,
                history = history,
                userMessageDe = userMessageDe
            )
        },
        nanoCall = {
            nanoService.sendDialogTurn(
                scenario = scenario,
                level = level,
                focusWords = focusWords,
                history = history,
                userMessageDe = userMessageDe
            )
        }
    )

    suspend fun generateMasterTip(
        mode: AiMode,
        apiKey: String,
        modelId: String,
        word: WordEntity
    ): AiResult<AiMasterTip> = route(
        mode = mode,
        apiKey = apiKey,
        cloudCall = {
            cloudService.generateMasterTip(
                apiKey = apiKey,
                modelId = modelId,
                word = word
            )
        },
        nanoCall = {
            nanoService.generateMasterTip(word = word)
        }
    )

    suspend fun generateWordDialogue(
        mode: AiMode,
        apiKey: String,
        modelId: String,
        word: WordEntity
    ): AiResult<WordMiniDialogue> = route(
        mode = mode,
        apiKey = apiKey,
        cloudCall = {
            cloudService.generateWordDialogue(
                apiKey = apiKey,
                modelId = modelId,
                word = word
            )
        },
        nanoCall = {
            nanoService.generateWordDialogue(word = word)
        }
    )

    suspend fun selectBestImageFromCollage(
        mode: AiMode,
        apiKey: String,
        modelId: String,
        collageBitmap: Bitmap,
        prompt: String
    ): AiResult<AiImageRerankChoice> = route(
        mode = mode,
        apiKey = apiKey,
        cloudCall = {
            cloudService.selectBestImageFromCollage(
                apiKey = apiKey,
                modelId = modelId,
                collageBitmap = collageBitmap,
                prompt = prompt
            )
        },
        nanoCall = {
            nanoService.selectBestImageFromCollage(
                collageBitmap = collageBitmap,
                prompt = prompt
            )
        }
    )

    suspend fun generateSectionDeck(
        mode: AiMode,
        apiKey: String,
        modelId: String,
        deckMode: WorkshopDeckMode,
        topic: String,
        existingGermanWords: List<String>,
        targetCount: Int = 9,
        onStatusUpdate: (String) -> Unit = {}
    ): AiResult<AiGeneratedSectionDraft> = route(
        mode = mode,
        apiKey = apiKey,
        onStatusUpdate = onStatusUpdate,
        cloudCall = {
            cloudService.generateSectionDeck(
                apiKey = apiKey,
                modelId = modelId,
                mode = deckMode,
                topic = topic,
                existingGermanWords = existingGermanWords,
                targetCount = targetCount,
                onStatusUpdate = onStatusUpdate
            )
        },
        nanoCall = {
            nanoService.generateSectionDeck(
                mode = deckMode,
                topic = topic,
                existingGermanWords = existingGermanWords,
                targetCount = 6
            )
        }
    )

    suspend fun auditWordsBatch(
        mode: AiMode,
        apiKey: String,
        modelId: String,
        words: List<WordEntity>,
        onStatusUpdate: (String) -> Unit = {}
    ): AiResult<List<AiWordAuditSuggestion>> = route(
        mode = mode,
        apiKey = apiKey,
        onStatusUpdate = onStatusUpdate,
        cloudCall = {
            cloudService.auditWordsBatch(
                apiKey = apiKey,
                modelId = modelId,
                words = words,
                onStatusUpdate = onStatusUpdate
            )
        },
        nanoCall = {
            nanoService.auditWordsBatch(words = words)
        }
    )

    private suspend fun <T> route(
        mode: AiMode,
        apiKey: String,
        onStatusUpdate: (String) -> Unit = {},
        cloudCall: suspend () -> AiResult<T>,
        nanoCall: suspend () -> AiResult<T>
    ): AiResult<T> {
        return when (mode) {
            AiMode.CLOUD_ONLY -> cloudCall()
            AiMode.ON_DEVICE_ONLY -> {
                onStatusUpdate("Запрос к локальному Gemini Nano")
                nanoCall()
            }
            AiMode.AUTO -> routeAuto(apiKey, onStatusUpdate, cloudCall, nanoCall)
        }
    }

    private suspend fun <T> routeAuto(
        apiKey: String,
        onStatusUpdate: (String) -> Unit = {},
        cloudCall: suspend () -> AiResult<T>,
        nanoCall: suspend () -> AiResult<T>
    ): AiResult<T> {
        val hasKey = apiKey.trim().isNotEmpty()

        if (hasKey) {
            val cloudResult = cloudCall()
            if (cloudResult is AiResult.Success) {
                return cloudResult
            }
            val cloudError = cloudResult as AiResult.Error
            val canFallbackToNano = cloudError.kind == GeminiErrorKind.NO_INTERNET ||
                cloudError.kind == GeminiErrorKind.RATE_LIMITED ||
                cloudError.kind == GeminiErrorKind.SERVER_OVERLOADED ||
                cloudError.kind == GeminiErrorKind.GEO_RESTRICTED ||
                cloudError.kind == GeminiErrorKind.MODEL_NOT_FOUND

            if (!canFallbackToNano) {
                return cloudError
            }

            return when (nanoService.refreshStatus()) {
                NanoStatusState.Available -> {
                    onStatusUpdate("Переключение на Gemini Nano (офлайн)")
                    val notice = when (cloudError.kind) {
                        GeminiErrorKind.NO_INTERNET ->
                            "Нет сети — автоматически переключено на локальный Gemini Nano (5–6 терминов)"
                        GeminiErrorKind.GEO_RESTRICTED ->
                            "Облако ограничено в регионе — автоматически переключено на локальный Gemini Nano"
                        GeminiErrorKind.SERVER_OVERLOADED ->
                            "Облако Gemini перегружено (503/таймаут) — автоматически переключено на локальный Gemini Nano"
                        GeminiErrorKind.MODEL_NOT_FOUND ->
                            "Облачные модели недоступны (404) — автоматически переключено на локальный Gemini Nano"
                        else ->
                            "Лимит облачного ключа (429) — автоматически переключено на локальный Gemini Nano"
                    }
                    when (val nanoRes = nanoCall()) {
                        is AiResult.Success -> nanoRes.copy(fallbackNoticeRu = notice)
                        is AiResult.Error -> nanoRes
                    }
                }
                NanoStatusState.Downloadable -> {
                    cloudError.copy(
                        userMessage = "${cloudError.userMessage} Можно скачать локальный Gemini Nano для офлайн-резерва.",
                        nanoDownloadable = true
                    )
                }
                else -> cloudError
            }
        }

        // No cloud API key entered: transparently try Gemini Nano on device
        onStatusUpdate("Запрос к локальному Gemini Nano")
        return when (nanoService.refreshStatus()) {
            NanoStatusState.Available -> nanoCall()
            NanoStatusState.Downloadable -> AiResult.Error(
                kind = GeminiErrorKind.NANO_DOWNLOADABLE,
                userMessage = "Облачный ключ не задан, но телефон поддерживает офлайн-модель Gemini Nano. Скачайте её в 1 клик или добавьте бесплатный API-ключ в Настройках ИИ.",
                nanoDownloadable = true
            )
            is NanoStatusState.Downloading -> AiResult.Error(
                kind = GeminiErrorKind.NANO_DOWNLOADING,
                userMessage = "Идёт загрузка локальной модели Gemini Nano. Подождите окончания загрузки или добавьте облачный API-ключ в Настройках ИИ."
            )
            else -> AiResult.Error(
                kind = GeminiErrorKind.NO_API_KEY,
                userMessage = "На этом устройстве нет встроенного Gemini Nano, а облачный ключ не задан. Добавьте бесплатный API-ключ Google AI Studio за 1 минуту в Настройках ИИ."
            )
        }
    }

    fun close() {
        nanoService.close()
        cloudService.close()
    }
}
