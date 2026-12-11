package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.audio.GermanTtsManager
import com.example.data.ai.AiDialogScenario
import com.example.data.ai.NanoStatusState
import com.example.data.local.JsonImportSummary
import com.example.data.local.WorkshopDialogueProvider
import com.example.data.model.ProcessStage
import com.example.data.model.ThemeMode
import com.example.data.model.WordEntity
import com.example.notifications.StudyReminderManager
import com.example.ui.components.Floating3DDock
import com.example.ui.components.FloatingDockItem
import com.example.ui.components.NoriNotificationRationaleDialog
import com.example.ui.components.StudioCanvasBackground
import com.example.ui.screens.AddCardScreen
import com.example.ui.screens.AiDialogScreen
import com.example.ui.screens.AiWorkshopScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.ArticleSprintScreen
import com.example.ui.screens.CaseGrammarTrainingScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.FlashcardsSessionScreen
import com.example.ui.screens.HandsFreeAudioScreen
import com.example.ui.screens.InteractiveSchematicScreen
import com.example.ui.screens.LexiconDeepAnalysisScreen
import com.example.ui.screens.PhrasebookScreen
import com.example.ui.screens.PictureQuizScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShadowingTrainingScreen
import com.example.ui.screens.SpellingTrainingScreen
import com.example.ui.screens.StageDetailScreen
import com.example.ui.screens.TesterFeedbackScreen
import com.example.ui.screens.TrainingHubScreen
import com.example.ui.screens.VerbTrainerScreen
import com.example.ui.screens.WordDetailScreen
import com.example.ui.screens.WorkshopTab
import com.example.ui.theme.WerbeDeutschTheme
import com.example.ui.viewmodel.WerbeViewModel
import kotlinx.coroutines.launch

enum class MainTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    DASHBOARD(R.string.nav_dashboard, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "tab_dashboard"),
    DICTIONARY(R.string.nav_dictionary, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "tab_dictionary"),
    TRAINING(R.string.nav_training, Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter, "tab_training"),
    ADD(R.string.nav_add, Icons.Rounded.AddCircle, Icons.Outlined.AddCircleOutline, "tab_add")
}

private sealed interface OverlayRoute {
    data object None : OverlayRoute
    data class StageDetail(val stage: ProcessStage) : OverlayRoute
    data class InteractiveSchematics(val initialSchematicId: String? = null) : OverlayRoute
    data class WordDetail(
        val wordId: Long,
        val returnToStage: ProcessStage? = null,
        val returnToSchematicId: String? = null,
        val returnRoute: OverlayRoute? = null
    ) : OverlayRoute
    data class Settings(val returnRoute: OverlayRoute = OverlayRoute.None) : OverlayRoute
    data class AiDialog(
        val initialScenario: AiDialogScenario? = null,
        val returnRoute: OverlayRoute = OverlayRoute.None
    ) : OverlayRoute
    data class AiWorkshop(val initialTab: WorkshopTab = WorkshopTab.SECTIONS) : OverlayRoute
    data class TesterFeedback(
        val screenContext: String,
        val wordContext: String = "",
        val returnRoute: OverlayRoute = OverlayRoute.None
    ) : OverlayRoute
    data class Flashcards(
        val cards: List<WordEntity>,
        val title: String,
        val returnToStage: ProcessStage? = null
    ) : OverlayRoute
    data class ArticleSprint(
        val nouns: List<WordEntity>,
        val returnToStage: ProcessStage? = null
    ) : OverlayRoute
    data class PictureQuiz(
        val targets: List<WordEntity>,
        val title: String,
        val returnToStage: ProcessStage? = null
    ) : OverlayRoute
    data class HandsFreeAudio(
        val cards: List<WordEntity>,
        val scopeLabel: String,
        val returnToStage: ProcessStage? = null
    ) : OverlayRoute
    data class SpellingTraining(
        val cards: List<WordEntity>,
        val title: String,
        val returnToStage: ProcessStage? = null
    ) : OverlayRoute
    data class Shadowing(
        val cards: List<WordEntity>,
        val title: String,
        val returnToStage: ProcessStage? = null
    ) : OverlayRoute
    data class CaseGrammar(
        val words: List<WordEntity>,
        val title: String,
        val returnToStage: ProcessStage? = null
    ) : OverlayRoute
    data object Phrasebook : OverlayRoute
    data object Analytics : OverlayRoute
    data object VerbTrainer : OverlayRoute
    data object LexiconAnalysis : OverlayRoute
}

@Composable
fun WerbeDeutschApp(
    openTrainerTrigger: Int = 0,
    viewModel: WerbeViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val sessionLimit by viewModel.sessionLimit.collectAsStateWithLifecycle()
    val isDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val allWords by viewModel.allWords.collectAsStateWithLifecycle()
    val customSections by viewModel.customSections.collectAsStateWithLifecycle()
    val selectedCustomSectionId by viewModel.selectedCustomSectionId.collectAsStateWithLifecycle()
    val workshopDraftState by viewModel.workshopDraftState.collectAsStateWithLifecycle()
    val dictionaryAuditState by viewModel.dictionaryAuditState.collectAsStateWithLifecycle()
    val feedbackEntries by viewModel.feedbackEntries.collectAsStateWithLifecycle()
    val dictionaryStageScopedWords by viewModel.dictionaryStageScopedWords.collectAsStateWithLifecycle()
    val filteredWords by viewModel.filteredWords.collectAsStateWithLifecycle()
    val fetchingWordIds by viewModel.fetchingWordIds.collectAsStateWithLifecycle()
    val dashboardStats by viewModel.dashboardStats.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedStage by viewModel.selectedStage.collectAsStateWithLifecycle()
    val selectedTermTag by viewModel.selectedTermTag.collectAsStateWithLifecycle()
    val selectedWordKind by viewModel.selectedWordKind.collectAsStateWithLifecycle()
    val selectedDifficulty by viewModel.selectedDifficulty.collectAsStateWithLifecycle()
    val favoritesOnly by viewModel.favoritesOnlyFilter.collectAsStateWithLifecycle()
    val dictionarySort by viewModel.dictionarySort.collectAsStateWithLifecycle()
    val bestSprintStreak by viewModel.bestSprintStreak.collectAsStateWithLifecycle()
    val flashcardGermanFirst by viewModel.flashcardGermanFirst.collectAsStateWithLifecycle()
    val aiMode by viewModel.aiMode.collectAsStateWithLifecycle()
    val nanoStatus by viewModel.nanoStatus.collectAsStateWithLifecycle()
    val aiCheckingWordIds by viewModel.aiCheckingWordIds.collectAsStateWithLifecycle()
    val uncheckedAiPhotoCount by viewModel.uncheckedAiPhotoCount.collectAsStateWithLifecycle()
    val batchPhotoCheckProgress by viewModel.batchPhotoCheckProgress.collectAsStateWithLifecycle()
    val geminiApiKey by viewModel.geminiApiKey.collectAsStateWithLifecycle()
    val geminiModelId by viewModel.geminiModelId.collectAsStateWithLifecycle()
    val blockedModels by viewModel.blockedModels.collectAsStateWithLifecycle()
    val availableCloudModels by viewModel.availableCloudModels.collectAsStateWithLifecycle()
    val isLoadingCloudModels by viewModel.isLoadingCloudModels.collectAsStateWithLifecycle()
    val cloudModelsError by viewModel.cloudModelsError.collectAsStateWithLifecycle()
    val aiAutoSpeak by viewModel.aiAutoSpeak.collectAsStateWithLifecycle()
    val ttsVoiceName by viewModel.ttsVoiceName.collectAsStateWithLifecycle()
    val ttsSpeechRate by viewModel.ttsSpeechRate.collectAsStateWithLifecycle()
    val reminderSettings by viewModel.reminderSettings.collectAsStateWithLifecycle()
    val notificationPromptShown by viewModel.notificationPromptShown.collectAsStateWithLifecycle()
    val masterTipsMap by viewModel.masterTipsMap.collectAsStateWithLifecycle()
    val wordDialoguesMap by viewModel.wordDialoguesMap.collectAsStateWithLifecycle()

    val allWordsMap = remember(allWords) { allWords.associateBy { it.id } }

    var activeTab by rememberSaveable { mutableStateOf(MainTab.DASHBOARD) }
    var overlayRoute by remember { mutableStateOf<OverlayRoute>(OverlayRoute.None) }
    var showStartupNotifRationale by remember { mutableStateOf(false) }

    LaunchedEffect(openTrainerTrigger) {
        if (openTrainerTrigger > 0) {
            overlayRoute = OverlayRoute.None
            activeTab = MainTab.TRAINING
        }
    }

    LaunchedEffect(notificationPromptShown) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !notificationPromptShown &&
            !StudyReminderManager.isRuntimeNotificationPermissionGranted(context)
        ) {
            showStartupNotifRationale = true
        }
    }

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.showSnackbar(msg)
        }
    }

    val startupNotifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.markNotificationPromptShown()
        if (granted) {
            viewModel.updateReminderSettings(
                enabled = true,
                hour = reminderSettings.hour,
                minute = reminderSettings.minute
            )
            showMessage("Нори напомнит о немецком в ${reminderSettings.formattedTime}!")
        }
    }

    fun triggerNanoDownload() {
        showMessage("Запускаем загрузку локального ИИ (Gemini Nano)...")
        viewModel.downloadNanoModel { finalState ->
            when (finalState) {
                NanoStatusState.Available -> showMessage("📱 Gemini Nano загружен и готов к офлайн-работе!")
                is NanoStatusState.Unavailable -> showMessage("Устройство не поддерживает Gemini Nano")
                else -> showMessage("Не удалось завершить загрузку Gemini Nano — проверьте Wi-Fi")
            }
        }
    }

    fun formatImportMessage(summary: JsonImportSummary): String {
        val photosSuffix = if (summary.restoredPhotosCount > 0) {
            " · восстановлено фото: ${summary.restoredPhotosCount}"
        } else {
            ""
        }
        return if (summary.updatedCount > 0) {
            "Добавлено ${summary.importedCount} новых, обновлено ${summary.updatedCount} слов$photosSuffix"
        } else {
            "Добавлено ${summary.importedCount} новых слов, пропущено ${summary.skippedDuplicates} дубликатов$photosSuffix"
        }
    }

    fun closeSubRoute(
        returnToStage: ProcessStage?,
        returnToSchematicId: String? = null,
        returnRoute: OverlayRoute? = null
    ) {
        overlayRoute = when {
            returnRoute != null -> returnRoute
            returnToSchematicId != null -> OverlayRoute.InteractiveSchematics(returnToSchematicId)
            returnToStage != null -> OverlayRoute.StageDetail(returnToStage)
            else -> OverlayRoute.None
        }
    }

    val ttsManager = remember(context) {
        GermanTtsManager(context = context, onStatusMessage = { msg -> showMessage(msg) })
    }
    val availableGermanVoices by ttsManager.availableGermanVoices.collectAsStateWithLifecycle()
    val activeVoiceSummary by ttsManager.activeVoiceSummary.collectAsStateWithLifecycle()

    LaunchedEffect(ttsManager, ttsVoiceName, ttsSpeechRate) {
        ttsManager.configure(
            preferredVoiceName = ttsVoiceName,
            speechRate = ttsSpeechRate
        )
    }

    DisposableEffect(ttsManager) {
        onDispose {
            ttsManager.shutdown()
        }
    }

    WerbeDeutschTheme(darkTheme = isDarkTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (val route = overlayRoute) {
                is OverlayRoute.StageDetail -> {
                    val stageWords = remember(allWords, route.stage) {
                        allWords.filter { it.parsedStage == route.stage }
                    }
                    StageDetailScreen(
                        stage = route.stage,
                        stageWords = stageWords,
                        fetchingWordIds = fetchingWordIds,
                        canLaunchQuiz = stageWords.isNotEmpty() && allWords.size >= 4,
                        onBack = { overlayRoute = OverlayRoute.None },
                        onStudyStageFlashcards = { pool, title ->
                            val batch = viewModel.buildSessionBatch(pool, sessionLimit)
                            if (batch.isNotEmpty()) {
                                overlayRoute = OverlayRoute.Flashcards(
                                    cards = batch,
                                    title = title,
                                    returnToStage = route.stage
                                )
                            }
                        },
                        onQuizStage = { pool, title ->
                            val batch = viewModel.buildSessionBatch(pool, sessionLimit)
                            if (batch.isNotEmpty() && allWords.size >= 4) {
                                overlayRoute = OverlayRoute.PictureQuiz(
                                    targets = batch,
                                    title = title,
                                    returnToStage = route.stage
                                )
                            }
                        },
                        onSprintStage = { pool ->
                            val stageNouns = pool.filter { it.isEligibleForArticleSprint }
                            val batch = viewModel.buildSessionBatch(stageNouns, sessionLimit)
                            if (batch.isNotEmpty()) {
                                overlayRoute = OverlayRoute.ArticleSprint(
                                    nouns = batch,
                                    returnToStage = route.stage
                                )
                            }
                        },
                        onHandsFreeStage = { pool, scopeLabel ->
                            val batch = viewModel.buildSessionBatch(pool, sessionLimit)
                            if (batch.isNotEmpty()) {
                                overlayRoute = OverlayRoute.HandsFreeAudio(
                                    cards = batch,
                                    scopeLabel = scopeLabel,
                                    returnToStage = route.stage
                                )
                            }
                        },
                        onWordClick = { word ->
                            overlayRoute = OverlayRoute.WordDetail(
                                wordId = word.id,
                                returnToStage = route.stage
                            )
                        },
                        onToggleFavorite = { word -> viewModel.toggleFavorite(word.id) },
                        onSpeakText = { text -> ttsManager.speak(text) }
                    )
                }

                is OverlayRoute.InteractiveSchematics -> {
                    InteractiveSchematicScreen(
                        allWords = allWords,
                        initialSchematicId = route.initialSchematicId,
                        onBack = { overlayRoute = OverlayRoute.None },
                        onSpeak = { text -> ttsManager.speak(text) },
                        onOpenWordInDictionary = { wordId, schematicId ->
                            overlayRoute = OverlayRoute.WordDetail(
                                wordId = wordId,
                                returnToSchematicId = schematicId
                            )
                        },
                        onAddHotspotToDictionary = { hotspot ->
                            val alreadyExists = allWords.any {
                                it.germanWord.trim().equals(hotspot.germanWord.trim(), ignoreCase = true)
                            }
                            if (!alreadyExists) {
                                viewModel.addCustomWord(
                                    germanWord = hotspot.germanWord,
                                    wordType = hotspot.wordType,
                                    grammarForm = hotspot.grammarForm,
                                    russianTranslation = hotspot.russianTranslation,
                                    processStage = hotspot.processStage,
                                    termTag = hotspot.termTag,
                                    exampleDe = hotspot.exampleDe,
                                    exampleRu = hotspot.exampleRu,
                                    workshopTerm = hotspot.workshopTerm,
                                    breakdown = hotspot.breakdown,
                                    imageSearchQuery = "",
                                    localPhotoPath = null,
                                    remotePhotoUrl = null
                                ) { created ->
                                    showMessage("«${created.fullGermanDisplay}» добавлено в ваш словарь")
                                }
                            } else {
                                showMessage("Это слово уже есть в словаре")
                            }
                        }
                    )
                }

                is OverlayRoute.WordDetail -> {
                    val wordFlow = remember(route.wordId) { viewModel.observeWord(route.wordId) }
                    val observedWord by wordFlow.collectAsStateWithLifecycle(initialValue = allWordsMap[route.wordId])
                    val currentWord = observedWord
                    if (currentWord != null) {
                        WordDetailScreen(
                            word = currentWord,
                            isAutoFetching = currentWord.id in fetchingWordIds,
                            isAiCheckingPhoto = currentWord.id in aiCheckingWordIds,
                            cachedMasterTip = masterTipsMap[currentWord.id],
                            cachedWordDialogue = wordDialoguesMap[currentWord.id],
                            photoStorageManager = viewModel.photoStorageManager,
                            onBack = {
                                ttsManager.stop()
                                closeSubRoute(route.returnToStage, route.returnToSchematicId, route.returnRoute)
                            },
                            onToggleFavorite = { viewModel.toggleFavorite(currentWord.id) },
                            onSpeak = { text, slow -> ttsManager.speak(text, slow) },
                            onSpeakDialogueLine = { textDe, speakerIdx ->
                                ttsManager.speakDialogueLineAndAwait(textDe, speakerIdx)
                            },
                            onStopSpeaking = { ttsManager.stop() },
                            onLocalPhotoSelected = { uri ->
                                viewModel.updateWordLocalPhoto(currentWord.id, uri) { ok ->
                                    showMessage(if (ok) "Фото сохранено офлайн" else "Не удалось загрузить фото")
                                }
                            },
                            onRemotePhotoSelected = { url ->
                                viewModel.updateWordRemotePhoto(currentWord.id, url)
                            },
                            onRemovePhotoAndDisableAuto = {
                                viewModel.removePhotoAndDisableAutoFetch(currentWord.id)
                                showMessage("Возвращена встроенная 3D-иллюстрация")
                            },
                            onAutoCheckPhotoWithAi = { targetWord ->
                                viewModel.triggerOnTheFlyAiPhotoCheck(targetWord)
                            },
                            onAiRerankWebPhotos = { descriptor, candidates ->
                                viewModel.rerankWebPhotosWithAi(descriptor, candidates)
                            },
                            onFetchMasterTip = { targetWord ->
                                viewModel.fetchMasterTipForWord(targetWord)
                            },
                            onGenerateWordDialogue = { targetWord ->
                                viewModel.fetchDialogueForWord(targetWord)
                            },
                            onPracticeInAiDialog = { targetWord ->
                                overlayRoute = OverlayRoute.AiDialog(
                                    initialScenario = WorkshopDialogueProvider.recommendedScenarioForStage(targetWord.parsedStage),
                                    returnRoute = route
                                )
                            },
                            onOpenAiSettings = {
                                overlayRoute = OverlayRoute.Settings(returnRoute = route)
                            },
                            onSwitchToFastLiteModel = {
                                viewModel.switchToFastLiteModel()
                            },
                            onDownloadNano = { triggerNanoDownload() },
                            onEditWord = { german, type, grammar, ru, stage, tag, exDe, exRu, workshop, breakdown, imageQuery, disableAuto ->
                                viewModel.updateWordDetails(
                                    wordId = currentWord.id,
                                    germanWord = german,
                                    wordType = type,
                                    grammarForm = grammar,
                                    russianTranslation = ru,
                                    processStage = stage,
                                    termTag = tag,
                                    exampleDe = exDe,
                                    exampleRu = exRu,
                                    workshopTerm = workshop,
                                    breakdown = breakdown,
                                    imageSearchQuery = imageQuery,
                                    disableAutoImage = disableAuto
                                ) {
                                    showMessage("Изменения сохранены")
                                }
                            },
                            onSearchWebPhotos = { query -> viewModel.searchWebPhotos(query) },
                            onDeleteCustomWord = {
                                viewModel.deleteCustomWord(currentWord.id) {
                                    closeSubRoute(route.returnToStage, route.returnToSchematicId, route.returnRoute)
                                    showMessage("Карточка удалена")
                                }
                            },
                            onOpenWordFeedback = {
                                overlayRoute = OverlayRoute.TesterFeedback(
                                    screenContext = "Карточка слова",
                                    wordContext = "${currentWord.fullGermanDisplay} — ${currentWord.russianTranslation}",
                                    returnRoute = route
                                )
                            },
                            onShowMessage = { showMessage(it) }
                        )
                    } else {
                        LaunchedEffect(route.wordId) {
                            closeSubRoute(route.returnToStage, route.returnToSchematicId, route.returnRoute)
                        }
                    }
                }

                is OverlayRoute.Settings -> {
                    SettingsScreen(
                        currentThemeMode = themeMode,
                        currentSessionLimit = sessionLimit,
                        totalWordsCount = allWords.size,
                        currentAiMode = aiMode,
                        nanoStatus = nanoStatus,
                        geminiApiKey = geminiApiKey,
                        geminiModelId = geminiModelId,
                        blockedModels = blockedModels,
                        availableCloudModels = availableCloudModels,
                        isLoadingCloudModels = isLoadingCloudModels,
                        cloudModelsError = cloudModelsError,
                        uncheckedAiPhotoCount = uncheckedAiPhotoCount,
                        batchPhotoCheckProgress = batchPhotoCheckProgress,
                        onSelectThemeMode = { viewModel.setThemeMode(it) },
                        onSelectSessionLimit = { viewModel.setSessionLimit(it) },
                        onSelectAiMode = { viewModel.setAiMode(it) },
                        onRefreshNanoStatus = { viewModel.refreshNanoStatus() },
                        onDownloadNanoModel = { triggerNanoDownload() },
                        onSaveGeminiApiKey = { viewModel.setGeminiApiKey(it) },
                        onSaveGeminiModelId = { viewModel.setGeminiModelId(it) },
                        onRefreshCloudModels = { key ->
                            viewModel.refreshAvailableCloudModels(apiKeyOverride = key, autoSelectIfMissing = true)
                        },
                        onTestGeminiConnection = { key, model ->
                            viewModel.testGeminiConnection(key, model)
                        },
                        onStartBatchAiPhotoCheck = { viewModel.startBatchAiPhotoCheck(10) },
                        onStopBatchAiPhotoCheck = { viewModel.stopBatchAiPhotoCheck() },
                        onExportJsonToUri = { uri ->
                            viewModel.exportBackup(uri) { res ->
                                res.onSuccess { count ->
                                    showMessage("Экспортировано $count слов в JSON")
                                }.onFailure { err ->
                                    showMessage("Ошибка экспорта: ${err.localizedMessage ?: "неизвестная"}")
                                }
                            }
                        },
                        onImportJsonFromUri = { uri, updateExisting ->
                            viewModel.importBackupFromFile(uri, updateExisting) { res ->
                                res.onSuccess { summary ->
                                    showMessage(formatImportMessage(summary))
                                }.onFailure { err ->
                                    showMessage("Ошибка импорта: ${err.localizedMessage ?: "неверный формат JSON"}")
                                }
                            }
                        },
                        onImportJsonText = { rawJson, updateExisting ->
                            viewModel.importBackupFromText(rawJson, updateExisting) { res ->
                                res.onSuccess { summary ->
                                    showMessage(formatImportMessage(summary))
                                }.onFailure { err ->
                                    showMessage("Ошибка JSON: ${err.localizedMessage ?: "проверьте синтаксис массива"}")
                                }
                            }
                        },
                        onExportZipToUri = { uri ->
                            viewModel.exportZipBackup(uri) { res ->
                                res.onSuccess { summary ->
                                    showMessage("ZIP сохранён: ${summary.wordsCount} слов и ${summary.photosCount} фото")
                                }.onFailure { err ->
                                    showMessage("Ошибка экспорта ZIP: ${err.localizedMessage ?: "неизвестная"}")
                                }
                            }
                        },
                        onImportZipFromUri = { uri, updateExisting ->
                            viewModel.importZipBackup(uri, updateExisting) { res ->
                                res.onSuccess { summary ->
                                    showMessage(formatImportMessage(summary))
                                }.onFailure { err ->
                                    showMessage("Ошибка импорта ZIP: ${err.localizedMessage ?: "неверный архив"}")
                                }
                            }
                        },
                        dailyGoalWords = dashboardStats.dailyGoalWords,
                        reminderSettings = reminderSettings,
                        onSelectDailyGoal = { goal -> viewModel.setDailyGoalWords(goal) },
                        onUpdateReminderSettings = { enabled, hour, minute ->
                            viewModel.updateReminderSettings(enabled, hour, minute)
                        },
                        feedbackEntriesCount = feedbackEntries.size,
                        onOpenTesterFeedback = {
                            overlayRoute = OverlayRoute.TesterFeedback(
                                screenContext = "Настройки / Общий UX",
                                returnRoute = route
                            )
                        },
                        availableGermanVoices = availableGermanVoices,
                        activeVoiceSummary = activeVoiceSummary,
                        selectedTtsVoiceName = ttsVoiceName,
                        ttsSpeechRate = ttsSpeechRate,
                        onSelectTtsVoiceName = { voiceName ->
                            viewModel.setTtsVoiceName(voiceName)
                            ttsManager.configure(voiceName, ttsSpeechRate)
                        },
                        onSelectTtsSpeechRate = { rate ->
                            viewModel.setTtsSpeechRate(rate)
                            ttsManager.configure(ttsVoiceName, rate)
                        },
                        onPreviewVoice = { sampleText ->
                            ttsManager.speak(sampleText, slow = false)
                        },
                        onShowMessage = { showMessage(it) },
                        onBack = { overlayRoute = route.returnRoute }
                    )
                }

                is OverlayRoute.AiWorkshop -> {
                    AiWorkshopScreen(
                        allWords = allWords,
                        customSections = customSections,
                        draftState = workshopDraftState,
                        auditState = dictionaryAuditState,
                        initialTab = route.initialTab,
                        onSyncOfflineVerbsSection = {
                            viewModel.syncOfflineVerbsSection { result ->
                                showMessage("Раздел «${result.sectionTitleRu}» обновлён (${result.linkedExistingWordsCount} глаголов)")
                            }
                        },
                        onGenerateDraft = { mode, topic, targetSectionId ->
                            viewModel.generateWorkshopSectionDraft(
                                mode = mode,
                                topic = topic,
                                targetExistingSectionId = targetSectionId
                            )
                        },
                        onRetryWithNanoOffline = {
                            viewModel.retryWorkshopDraftWithNanoOffline()
                        },
                        onCancelGeneration = {
                            viewModel.cancelWorkshopGeneration()
                            showMessage("Запрос отменён")
                        },
                        onApproveDraft = { titleRu, cards, includeExistingVerbs ->
                            viewModel.approveAndSaveWorkshopDraft(
                                customSectionTitleRu = titleRu,
                                selectedCards = cards,
                                includeExistingVerbs = includeExistingVerbs
                            ) { saved ->
                                showMessage(
                                    "Раздел «${saved.sectionTitleRu}» сохранён: новых слов ${saved.addedNewWordsCount}, привязано из базы ${saved.linkedExistingWordsCount}"
                                )
                            }
                        },
                        onDismissDraft = { viewModel.clearWorkshopDraft() },
                        onOpenSectionInDictionary = { section ->
                            viewModel.resetDictionaryFilters()
                            viewModel.selectCustomSection(section.section.id)
                            activeTab = MainTab.DICTIONARY
                            overlayRoute = OverlayRoute.None
                        },
                        onTrainSectionFlashcards = { section ->
                            val sectionWords = allWords.filter { it.id in section.wordIds }
                            val batch = viewModel.buildSessionBatch(sectionWords, sessionLimit)
                            if (batch.isNotEmpty()) {
                                overlayRoute = OverlayRoute.Flashcards(
                                    cards = batch,
                                    title = section.section.titleRu
                                )
                            }
                        },
                        onDeleteSection = { sectionId ->
                            viewModel.deleteCustomSection(sectionId) {
                                showMessage("Раздел удалён (слова сохранены в словаре)")
                            }
                        },
                        onRunAuditBatch = { scopeOpt ->
                            viewModel.runDictionaryAuditBatch(scopeOpt)
                        },
                        onCancelAudit = {
                            viewModel.cancelDictionaryAudit()
                            showMessage("Проверка отменена")
                        },
                        onApplyAuditSuggestions = { selected ->
                            viewModel.applyApprovedAuditSuggestions(selected) { count ->
                                showMessage("Исправлено карточек: $count")
                            }
                        },
                        onOpenAiSettings = {
                            overlayRoute = OverlayRoute.Settings(returnRoute = route)
                        },
                        onSwitchToFastLiteModel = {
                            viewModel.switchToFastLiteModel()
                        },
                        onDownloadNano = { triggerNanoDownload() },
                        onOpenFeedback = {
                            overlayRoute = OverlayRoute.TesterFeedback(
                                screenContext = "ИИ-мастерская",
                                returnRoute = route
                            )
                        },
                        onBack = { overlayRoute = OverlayRoute.None }
                    )
                }

                is OverlayRoute.TesterFeedback -> {
                    TesterFeedbackScreen(
                        entries = feedbackEntries,
                        initialScreenContext = route.screenContext,
                        initialWordContext = route.wordContext,
                        onSaveEntry = { rating, cat, screenCtx, wordCtx, comment ->
                            viewModel.addTesterFeedback(
                                rating = rating,
                                category = cat,
                                screenContext = screenCtx,
                                wordContext = wordCtx,
                                comment = comment
                            )
                        },
                        onDeleteEntry = { viewModel.deleteTesterFeedback(it) },
                        onClearAll = {
                            viewModel.clearAllTesterFeedback()
                            showMessage("Журнал отзывов очищен")
                        },
                        onBuildShareReport = { list -> viewModel.buildFeedbackShareText(list) },
                        onShowMessage = { showMessage(it) },
                        onBack = { overlayRoute = route.returnRoute }
                    )
                }

                is OverlayRoute.AiDialog -> {
                    AiDialogScreen(
                        allWords = allWords,
                        autoSpeakEnabled = aiAutoSpeak,
                        initialScenario = route.initialScenario,
                        onToggleAutoSpeak = { viewModel.setAiAutoSpeak(it) },
                        onBuildFocusWords = { scenario -> viewModel.buildAiDialogFocusWords(scenario) },
                        onSendDialogTurn = { scenario, level, focusWords, history, userMsg ->
                            viewModel.sendAiDialogTurn(scenario, level, focusWords, history, userMsg)
                        },
                        onAddTermToDictionary = { card ->
                            val alreadyExists = allWords.any {
                                it.germanWord.trim().equals(card.word.trim(), ignoreCase = true)
                            }
                            if (!alreadyExists) {
                                viewModel.addCustomWord(
                                    germanWord = card.word,
                                    wordType = card.wordType,
                                    grammarForm = card.pluralOrPerfekt,
                                    russianTranslation = card.translationRu,
                                    processStage = card.processStage,
                                    termTag = card.termTag,
                                    exampleDe = card.exampleDe,
                                    exampleRu = card.exampleRu,
                                    workshopTerm = card.workshopTerm,
                                    breakdown = card.breakdown,
                                    imageSearchQuery = card.imageSearchQuery,
                                    localPhotoPath = null,
                                    remotePhotoUrl = null
                                ) { created ->
                                    showMessage("«${created.fullGermanDisplay}» добавлено в ваш словарь")
                                }
                            } else {
                                showMessage("Это слово уже есть в словаре")
                            }
                        },
                        onSpeak = { text -> ttsManager.speak(text) },
                        onOpenAiSettings = {
                            overlayRoute = OverlayRoute.Settings(returnRoute = route)
                        },
                        onSwitchToFastLiteModel = {
                            viewModel.switchToFastLiteModel()
                        },
                        onDownloadNano = { triggerNanoDownload() },
                        onShowMessage = { showMessage(it) },
                        onBack = { overlayRoute = route.returnRoute }
                    )
                }

                is OverlayRoute.Flashcards -> {
                    FlashcardsSessionScreen(
                        initialCards = route.cards,
                        allWordsMap = allWordsMap,
                        germanFirst = flashcardGermanFirst,
                        title = route.title,
                        onToggleGermanFirst = { viewModel.setFlashcardGermanFirst(it) },
                        onRateWord = { id, rating -> viewModel.rateWord(id, rating) },
                        onToggleFavorite = { id -> viewModel.toggleFavorite(id) },
                        onSpeak = { text -> ttsManager.speak(text) },
                        onBack = { closeSubRoute(route.returnToStage) }
                    )
                }

                is OverlayRoute.ArticleSprint -> {
                    ArticleSprintScreen(
                        nouns = route.nouns,
                        bestStreak = bestSprintStreak,
                        onStreakUpdated = { viewModel.recordSprintStreak(it) },
                        onMarkMistake = { id, mistake -> viewModel.markMistake(id, mistake) },
                        onSpeak = { text -> ttsManager.speak(text) },
                        onBack = { closeSubRoute(route.returnToStage) }
                    )
                }

                is OverlayRoute.PictureQuiz -> {
                    PictureQuizScreen(
                        targetWords = route.targets,
                        allWordsPool = allWords,
                        title = route.title,
                        onMarkMistake = { id, mistake -> viewModel.markMistake(id, mistake) },
                        onSpeak = { text -> ttsManager.speak(text) },
                        onBack = { closeSubRoute(route.returnToStage) }
                    )
                }

                is OverlayRoute.HandsFreeAudio -> {
                    HandsFreeAudioScreen(
                        initialWords = route.cards,
                        allWordsMap = allWordsMap,
                        scopeLabel = route.scopeLabel,
                        ttsManager = ttsManager,
                        onToggleFavorite = { id -> viewModel.toggleFavorite(id) },
                        onBack = { closeSubRoute(route.returnToStage) }
                    )
                }

                is OverlayRoute.SpellingTraining -> {
                    SpellingTrainingScreen(
                        cards = route.cards,
                        title = route.title,
                        onMarkMistake = { id, mistake -> viewModel.markMistake(id, mistake) },
                        onSpeak = { text -> ttsManager.speak(text) },
                        onBack = { closeSubRoute(route.returnToStage) }
                    )
                }

                is OverlayRoute.Shadowing -> {
                    ShadowingTrainingScreen(
                        cards = route.cards,
                        title = route.title,
                        onMarkMistake = { id, mistake -> viewModel.markMistake(id, mistake) },
                        onSpeak = { text, slow -> ttsManager.speak(text, slow) },
                        onShowMessage = { showMessage(it) },
                        onBack = {
                            ttsManager.stop()
                            closeSubRoute(route.returnToStage)
                        }
                    )
                }

                is OverlayRoute.CaseGrammar -> {
                    CaseGrammarTrainingScreen(
                        words = route.words,
                        title = route.title,
                        onMarkMistake = { id, mistake -> viewModel.markMistake(id, mistake) },
                        onSpeak = { text -> ttsManager.speak(text) },
                        onBack = {
                            ttsManager.stop()
                            closeSubRoute(route.returnToStage)
                        }
                    )
                }

                OverlayRoute.Phrasebook -> {
                    PhrasebookScreen(
                        onSpeak = { text, slow -> ttsManager.speak(text, slow) },
                        onStopSpeaking = { ttsManager.stop() },
                        onBack = { overlayRoute = OverlayRoute.None }
                    )
                }

                OverlayRoute.Analytics -> {
                    AnalyticsScreen(
                        stats = dashboardStats,
                        allWords = allWords,
                        onWordClick = { word ->
                            overlayRoute = OverlayRoute.WordDetail(word.id)
                        },
                        onPracticeHardestWords = { hardest ->
                            if (hardest.isNotEmpty()) {
                                overlayRoute = OverlayRoute.Flashcards(
                                    cards = hardest,
                                    title = "Топ-10 сложных слов"
                                )
                            }
                        },
                        onBack = { overlayRoute = OverlayRoute.None }
                    )
                }

                OverlayRoute.VerbTrainer -> {
                    VerbTrainerScreen(
                        allWords = allWords,
                        onSpeak = { text, slow -> ttsManager.speak(text, slow) },
                        onMarkMistake = { id, mistake -> viewModel.markMistake(id, mistake) },
                        onOpenWordDetail = { wordId ->
                            overlayRoute = OverlayRoute.WordDetail(
                                wordId = wordId,
                                returnRoute = OverlayRoute.VerbTrainer
                            )
                        },
                        onLaunchVerbFlashcards = { verbs ->
                            val batch = viewModel.buildSessionBatch(verbs, sessionLimit)
                            if (batch.isNotEmpty()) {
                                overlayRoute = OverlayRoute.Flashcards(
                                    cards = batch,
                                    title = "Глаголы Werbetechnik"
                                )
                            }
                        },
                        onLaunchVerbShadowing = { verbs ->
                            val batch = viewModel.buildSessionBatch(verbs, sessionLimit)
                            if (batch.isNotEmpty()) {
                                overlayRoute = OverlayRoute.Shadowing(
                                    cards = batch,
                                    title = "Произношение глаголов"
                                )
                            }
                        },
                        onBack = {
                            ttsManager.stop()
                            overlayRoute = OverlayRoute.None
                        }
                    )
                }

                OverlayRoute.LexiconAnalysis -> {
                    LexiconDeepAnalysisScreen(
                        allWords = allWords,
                        onSpeak = { text, slow -> ttsManager.speak(text, slow) },
                        onOpenWordDetail = { wordId ->
                            overlayRoute = OverlayRoute.WordDetail(
                                wordId = wordId,
                                returnRoute = OverlayRoute.LexiconAnalysis
                            )
                        },
                        onOpenVerbTrainer = {
                            overlayRoute = OverlayRoute.VerbTrainer
                        },
                        onBack = {
                            ttsManager.stop()
                            overlayRoute = OverlayRoute.None
                        }
                    )
                }

                OverlayRoute.None -> {
                    BackHandler(enabled = activeTab != MainTab.DASHBOARD) {
                        activeTab = MainTab.DASHBOARD
                    }
                    StudioCanvasBackground(modifier = Modifier.fillMaxSize()) {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val useNavRail = maxWidth >= 840.dp
                            val dockItems = MainTab.entries.map { tab ->
                                FloatingDockItem(
                                    id = tab.name,
                                    label = stringResource(tab.labelRes),
                                    selectedIcon = tab.selectedIcon,
                                    unselectedIcon = tab.unselectedIcon,
                                    testTagName = tab.tag
                                )
                            }

                            Row(modifier = Modifier.fillMaxSize()) {
                                if (useNavRail) {
                                    NavigationRail(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ) {
                                        MainTab.entries.forEach { tab ->
                                            val selected = activeTab == tab
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = { activeTab = tab },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = stringResource(tab.labelRes)
                                                    )
                                                },
                                                label = { Text(stringResource(tab.labelRes)) },
                                                modifier = Modifier.testTag(tab.tag)
                                            )
                                        }
                                    }
                                }

                                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                    when (activeTab) {
                                        MainTab.DASHBOARD -> {
                                            DashboardScreen(
                                                stats = dashboardStats,
                                                customSections = customSections,
                                                sessionLimit = sessionLimit,
                                                onStartReviewToday = {
                                                    val now = System.currentTimeMillis()
                                                    val due = allWords.filter { it.isDueForReview(now) }
                                                    val batch = viewModel.buildSessionBatch(due, sessionLimit)
                                                    if (batch.isNotEmpty()) {
                                                        overlayRoute = OverlayRoute.Flashcards(
                                                            cards = batch,
                                                            title = "Повторение на сегодня"
                                                        )
                                                    }
                                                },
                                                onStartAllFlashcards = {
                                                    val batch = viewModel.buildSessionBatch(allWords, sessionLimit)
                                                    if (batch.isNotEmpty()) {
                                                        overlayRoute = OverlayRoute.Flashcards(
                                                            cards = batch,
                                                            title = "Повторение слов"
                                                        )
                                                    }
                                                },
                                                onCycleSessionLimit = {
                                                    viewModel.cycleSessionLimit()
                                                },
                                                onPracticeMistakesAndFavorites = {
                                                    val difficult = allWords.filter { it.isDifficultOrFavorite }
                                                    val batch = viewModel.buildSessionBatch(difficult, sessionLimit)
                                                    if (batch.isNotEmpty()) {
                                                        overlayRoute = OverlayRoute.PictureQuiz(
                                                            targets = batch,
                                                            title = "Ошибки и избранное"
                                                        )
                                                    }
                                                },
                                                onOpenInteractiveSchematics = {
                                                    overlayRoute = OverlayRoute.InteractiveSchematics()
                                                },
                                                onOpenAiWorkshop = {
                                                    overlayRoute = OverlayRoute.AiWorkshop()
                                                },
                                                onOpenPhrasebook = {
                                                    overlayRoute = OverlayRoute.Phrasebook
                                                },
                                                onOpenVerbTrainer = {
                                                    overlayRoute = OverlayRoute.VerbTrainer
                                                },
                                                onOpenLexiconAnalysis = {
                                                    overlayRoute = OverlayRoute.LexiconAnalysis
                                                },
                                                onOpenAnalytics = {
                                                    overlayRoute = OverlayRoute.Analytics
                                                },
                                                onCustomSectionClick = { summary ->
                                                    viewModel.resetDictionaryFilters()
                                                    viewModel.selectCustomSection(summary.section.id)
                                                    activeTab = MainTab.DICTIONARY
                                                },
                                                onOpenSettings = {
                                                    overlayRoute = OverlayRoute.Settings()
                                                },
                                                onStageClick = { stage ->
                                                    overlayRoute = OverlayRoute.StageDetail(stage)
                                                },
                                                onQuickSearch = { query ->
                                                    viewModel.resetDictionaryFilters()
                                                    viewModel.updateSearchQuery(query)
                                                    activeTab = MainTab.DICTIONARY
                                                },
                                                onOpenTrainingHub = {
                                                    activeTab = MainTab.TRAINING
                                                }
                                            )
                                        }

                                    MainTab.DICTIONARY -> {
                                        DictionaryScreen(
                                            words = filteredWords,
                                            stageScopedWords = dictionaryStageScopedWords,
                                            customSections = customSections,
                                            fetchingWordIds = fetchingWordIds,
                                            searchQuery = searchQuery,
                                            selectedStage = selectedStage,
                                            selectedCustomSectionId = selectedCustomSectionId,
                                            selectedTermTag = selectedTermTag,
                                            selectedWordKind = selectedWordKind,
                                            selectedDifficulty = selectedDifficulty,
                                            favoritesOnly = favoritesOnly,
                                            sortOption = dictionarySort,
                                            onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                            onSelectStage = { viewModel.selectStage(it) },
                                            onSelectCustomSection = { viewModel.selectCustomSection(it) },
                                            onSelectTermTag = { viewModel.selectTermTag(it) },
                                            onSelectWordKind = { viewModel.selectWordKind(it) },
                                            onSelectDifficulty = { viewModel.selectDifficulty(it) },
                                            onToggleFavoritesFilter = { viewModel.toggleFavoritesFilter() },
                                            onSelectSortOption = { viewModel.selectDictionarySort(it) },
                                            onResetFilters = { viewModel.resetDictionaryFilters() },
                                            onToggleFavorite = { word -> viewModel.toggleFavorite(word.id) },
                                            onWordClick = { word ->
                                                overlayRoute = OverlayRoute.WordDetail(word.id)
                                            },
                                            onSpeakWord = { word ->
                                                ttsManager.speak(word.spokenGermanText)
                                            },
                                            onOpenLexiconAnalysis = {
                                                overlayRoute = OverlayRoute.LexiconAnalysis
                                            }
                                        )
                                    }

                                    MainTab.TRAINING -> {
                                        TrainingHubScreen(
                                            allWords = allWords,
                                            customSections = customSections,
                                            bestSprintStreak = bestSprintStreak,
                                            sessionLimit = sessionLimit,
                                            onLaunchFlashcards = { trainingScope ->
                                                val cards = viewModel.buildSessionBatch(
                                                    trainingScope.filterWords(allWords),
                                                    sessionLimit
                                                )
                                                if (cards.isNotEmpty()) {
                                                    overlayRoute = OverlayRoute.Flashcards(
                                                        cards = cards,
                                                        title = "Флеш-карточки · ${trainingScope.labelRu}"
                                                    )
                                                }
                                            },
                                            onLaunchArticleSprint = { trainingScope ->
                                                val nouns = viewModel.buildSessionBatch(
                                                    trainingScope.filterWords(allWords).filter { it.isEligibleForArticleSprint },
                                                    sessionLimit
                                                )
                                                if (nouns.isNotEmpty()) {
                                                    overlayRoute = OverlayRoute.ArticleSprint(nouns = nouns)
                                                }
                                            },
                                            onLaunchPictureQuiz = { trainingScope ->
                                                val targets = viewModel.buildSessionBatch(
                                                    trainingScope.filterWords(allWords),
                                                    sessionLimit
                                                )
                                                if (targets.isNotEmpty()) {
                                                    overlayRoute = OverlayRoute.PictureQuiz(
                                                        targets = targets,
                                                        title = "Тест · ${trainingScope.labelRu}"
                                                    )
                                                }
                                            },
                                            onLaunchHandsFreeAudio = { trainingScope ->
                                                val cards = viewModel.buildSessionBatch(
                                                    trainingScope.filterWords(allWords),
                                                    sessionLimit
                                                )
                                                if (cards.isNotEmpty()) {
                                                    overlayRoute = OverlayRoute.HandsFreeAudio(
                                                        cards = cards,
                                                        scopeLabel = trainingScope.labelRu
                                                    )
                                                }
                                            },
                                            onLaunchSpelling = { trainingScope ->
                                                val cards = viewModel.buildSessionBatch(
                                                    trainingScope.filterWords(allWords),
                                                    sessionLimit
                                                )
                                                if (cards.isNotEmpty()) {
                                                    overlayRoute = OverlayRoute.SpellingTraining(
                                                        cards = cards,
                                                        title = "Письмо · ${trainingScope.labelRu}"
                                                    )
                                                }
                                            },
                                            onLaunchShadowing = { trainingScope ->
                                                val cards = viewModel.buildSessionBatch(
                                                    trainingScope.filterWords(allWords),
                                                    sessionLimit
                                                )
                                                if (cards.isNotEmpty()) {
                                                    overlayRoute = OverlayRoute.Shadowing(
                                                        cards = cards,
                                                        title = "Произношение · ${trainingScope.labelRu}"
                                                    )
                                                }
                                            },
                                            onLaunchCaseGrammar = { trainingScope ->
                                                val words = trainingScope.filterWords(allWords)
                                                overlayRoute = OverlayRoute.CaseGrammar(
                                                    words = words.ifEmpty { allWords },
                                                    title = "Падежи · ${trainingScope.labelRu}"
                                                )
                                            },
                                            onOpenInteractiveSchematics = {
                                                overlayRoute = OverlayRoute.InteractiveSchematics()
                                            },
                                            onOpenAiDialog = {
                                                overlayRoute = OverlayRoute.AiDialog()
                                            },
                                            onOpenAiWorkshop = {
                                                overlayRoute = OverlayRoute.AiWorkshop()
                                            },
                                            onOpenVerbTrainer = {
                                                overlayRoute = OverlayRoute.VerbTrainer
                                            },
                                            onOpenLexiconAnalysis = {
                                                overlayRoute = OverlayRoute.LexiconAnalysis
                                            }
                                        )
                                    }

                                    MainTab.ADD -> {
                                        AddCardScreen(
                                            allWords = allWords,
                                            photoStorageManager = viewModel.photoStorageManager,
                                            onPersistPickedPhoto = { uri -> viewModel.persistPickedPhoto(uri) },
                                            onSearchWebPhotos = { query -> viewModel.searchWebPhotos(query) },
                                            onAiRerankWebPhotos = { descriptor, candidates ->
                                                viewModel.rerankWebPhotosWithAi(descriptor, candidates)
                                            },
                                            onScanCardWithAi = { hint, localPath ->
                                                viewModel.scanCardWithAi(hint, localPath)
                                            },
                                            onOpenAiSettings = {
                                                overlayRoute = OverlayRoute.Settings()
                                            },
                                            onSwitchToFastLiteModel = {
                                                viewModel.switchToFastLiteModel()
                                            },
                                            onDownloadNano = { triggerNanoDownload() },
                                            onOpenExistingWord = { existingId ->
                                                overlayRoute = OverlayRoute.WordDetail(existingId)
                                            },
                                            onSaveCard = { german, type, grammar, ru, stage, tag, exDe, exRu, workshop, breakdown, imageQuery, localPath, remoteUrl ->
                                                viewModel.addCustomWord(
                                                    germanWord = german,
                                                    wordType = type,
                                                    grammarForm = grammar,
                                                    russianTranslation = ru,
                                                    processStage = stage,
                                                    termTag = tag,
                                                    exampleDe = exDe,
                                                    exampleRu = exRu,
                                                    workshopTerm = workshop,
                                                    breakdown = breakdown,
                                                    imageSearchQuery = imageQuery,
                                                    localPhotoPath = localPath,
                                                    remotePhotoUrl = remoteUrl
                                                ) { created ->
                                                    showMessage("Карточка «${created.fullGermanDisplay}» добавлена в этап ${created.processStage}")
                                                }
                                            },
                                            onShowMessage = { showMessage(it) }
                                        )
                                    }
                                    }
                                    if (!useNavRail) {
                                        Floating3DDock(
                                            items = dockItems,
                                            selectedId = activeTab.name,
                                            onSelect = { id ->
                                                MainTab.entries.firstOrNull { it.name == id }?.let { activeTab = it }
                                            },
                                            modifier = Modifier.align(Alignment.BottomCenter)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (overlayRoute == OverlayRoute.None) 104.dp else 16.dp)
            )

            if (showStartupNotifRationale && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                NoriNotificationRationaleDialog(
                    onConfirmAllow = {
                        showStartupNotifRationale = false
                        viewModel.markNotificationPromptShown()
                        startupNotifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    },
                    onDismissLater = {
                        showStartupNotifRationale = false
                        viewModel.markNotificationPromptShown()
                    }
                )
            }
        }
    }
}
