package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.DailyActivityPoint
import com.example.data.local.DailyStudyProgress
import com.example.data.local.JsonImportSummary
import com.example.data.local.MasterTipCache
import com.example.data.local.PhotoStorageManager
import com.example.data.local.ReminderSettings
import com.example.data.local.StreakSnapshot
import com.example.data.local.StreakStatus
import com.example.data.local.TesterFeedbackCategory
import com.example.data.local.TesterFeedbackEntry
import com.example.data.local.TesterFeedbackStore
import com.example.data.local.UserPrefsStore
import com.example.data.local.WordBackupManager
import com.example.data.local.ZipExportSummary
import com.example.data.model.CustomSectionSummary
import com.example.data.model.DifficultyLevel
import com.example.data.model.ProcessStage
import com.example.data.model.ReviewRating
import com.example.data.model.SessionLimit
import com.example.data.model.TermTag
import com.example.data.model.ThemeMode
import com.example.data.model.WordEntity
import com.example.data.model.WordKind
import com.example.data.model.WordType
import com.example.notifications.StudyReminderManager
import com.example.data.ai.AiDialogHistoryItem
import com.example.data.ai.AiDialogLevel
import com.example.data.ai.AiDialogScenario
import com.example.data.ai.AiDialogTurnResponse
import com.example.data.ai.AiGeneratedCard
import com.example.data.ai.AiGeneratedSectionDraft
import com.example.data.ai.AiImagePickerRerankResult
import com.example.data.ai.AiImageSelector
import com.example.data.ai.AiMasterTip
import com.example.data.ai.AiMode
import com.example.data.ai.AiPhotoTermDescriptor
import com.example.data.ai.AiResult
import com.example.data.ai.AiRouter
import com.example.data.ai.AiSource
import com.example.data.ai.AiWordAuditSuggestion
import com.example.data.ai.AiWordPhotoOutcome
import com.example.data.ai.BatchPhotoCheckProgress
import com.example.data.ai.CloudGeminiModel
import com.example.data.ai.GeminiCloudService
import com.example.data.ai.GeminiErrorKind
import com.example.data.ai.HybridConnectionTestResult
import com.example.data.ai.NanoStatusState
import com.example.data.ai.WordMiniDialogue
import com.example.data.ai.WorkshopDeckMode
import com.example.data.remote.WebPhotoCandidate
import com.example.data.remote.WebPhotoSearchResult
import com.example.data.remote.WikimediaImageService
import com.example.data.repository.SectionSaveResult
import com.example.data.repository.WordRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

data class StageProgressItem(
    val stage: ProcessStage,
    val totalCount: Int,
    val learnedCount: Int,
    val inProgressCount: Int,
    val dueCount: Int
) {
    val progressFraction: Float
        get() = if (totalCount == 0) 0f else learnedCount.toFloat() / totalCount.toFloat()

    val partialFraction: Float
        get() = if (totalCount == 0) 0f else (learnedCount + inProgressCount * 0.5f)
            .coerceAtMost(totalCount.toFloat()) / totalCount.toFloat()
}

data class DashboardStats(
    val totalWords: Int = 0,
    val learnedWords: Int = 0,
    val dueTodayCount: Int = 0,
    val difficultOrFavoriteCount: Int = 0,
    val bestSprintStreak: Int = 0,
    val dailyStreakDays: Int = 0,
    val reviewedTodayCount: Int = 0,
    val dailyGoalWords: Int = 15,
    val streakSnapshot: StreakSnapshot = StreakSnapshot(
        currentStreak = 0,
        previousBrokenStreak = 0,
        lastStudyDay = -1L,
        todayEpochDay = 0L,
        status = StreakStatus.NO_STREAK,
        comebackAlreadySent = false
    ),
    val last7DaysActivity: List<DailyActivityPoint> = emptyList(),
    val stageStats: List<StageProgressItem> = emptyList()
) {
    val overallProgress: Float
        get() = if (totalWords == 0) 0f else learnedWords.toFloat() / totalWords.toFloat()
}

enum class DictionarySortOption(val labelRu: String) {
    DEFAULT("По порядку"),
    DUE_FIRST("К повторению"),
    ALPHABETICAL("А–Я (DE)"),
    CUSTOM_FIRST("Мои сначала")
}

enum class AuditScopeOption(val labelRu: String) {
    ALL_ROTATING("Весь словарь (до 12 слов)"),
    VERBS_ONLY("Только глаголы"),
    CUSTOM_ADDED("Добавленные вручную"),
    DIFFICULT_FAVORITES("Избранное и ошибки")
}

data class WorkshopDraftUiState(
    val isLoading: Boolean = false,
    val loadingMessage: String = "",
    val startedAtMillis: Long = 0L,
    val mode: WorkshopDeckMode = WorkshopDeckMode.VERBS,
    val sourceTopic: String = "",
    val targetExistingSectionId: Long? = null,
    val draft: AiGeneratedSectionDraft? = null,
    val source: AiSource? = null,
    val latencyMs: Long = 0L,
    val fallbackNoticeRu: String? = null,
    val error: AiResult.Error? = null
)

data class DictionaryAuditUiState(
    val isRunning: Boolean = false,
    val loadingMessage: String = "",
    val startedAtMillis: Long = 0L,
    val checkedInLastBatch: Int = 0,
    val totalAuditedInSession: Int = 0,
    val suggestions: List<AiWordAuditSuggestion> = emptyList(),
    val source: AiSource? = null,
    val latencyMs: Long = 0L,
    val fallbackNoticeRu: String? = null,
    val error: AiResult.Error? = null,
    val statusMessage: String? = null
)

class WerbeViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    val photoStorageManager = PhotoStorageManager(application)
    private val backupManager = WordBackupManager(application)
    private val prefsStore = UserPrefsStore(application)
    private val aiRouter = AiRouter(
        cloudService = GeminiCloudService(
            blockedModelsProvider = { prefsStore.getBlockedModelsOnce() },
            onBlockModel = { modelId -> prefsStore.addBlockedModel(modelId) }
        )
    )
    private val masterTipCache = MasterTipCache(application)
    private val testerFeedbackStore = TesterFeedbackStore(application)
    private val repository = WordRepository(
        wordDao = database.wordDao(),
        customSectionDao = database.customSectionDao(),
        prefsStore = prefsStore,
        photoStorageManager = photoStorageManager,
        backupManager = backupManager,
        wikimediaService = WikimediaImageService()
    )
    private val aiImageSelector = AiImageSelector(
        context = application,
        aiRouter = aiRouter,
        repository = repository
    )

    private val fetchSemaphore = Semaphore(3)
    private val attemptedOnTheFlyAiPhotoIds = mutableSetOf<Long>()
    private val auditedWordIdsInSession = mutableSetOf<Long>()
    private var batchPhotoJob: Job? = null
    private var workshopJob: Job? = null
    private var auditJob: Job? = null

    private val _aiCheckingWordIds = MutableStateFlow<Set<Long>>(emptySet())
    val aiCheckingWordIds: StateFlow<Set<Long>> = _aiCheckingWordIds.asStateFlow()

    private val _batchPhotoCheckProgress = MutableStateFlow(BatchPhotoCheckProgress())
    val batchPhotoCheckProgress: StateFlow<BatchPhotoCheckProgress> = _batchPhotoCheckProgress.asStateFlow()

    private val _availableCloudModels = MutableStateFlow<List<CloudGeminiModel>>(emptyList())
    val availableCloudModels: StateFlow<List<CloudGeminiModel>> = _availableCloudModels.asStateFlow()

    private val _isLoadingCloudModels = MutableStateFlow(false)
    val isLoadingCloudModels: StateFlow<Boolean> = _isLoadingCloudModels.asStateFlow()

    private val _cloudModelsError = MutableStateFlow<AiResult.Error?>(null)
    val cloudModelsError: StateFlow<AiResult.Error?> = _cloudModelsError.asStateFlow()

    private val _workshopDraftState = MutableStateFlow(WorkshopDraftUiState())
    val workshopDraftState: StateFlow<WorkshopDraftUiState> = _workshopDraftState.asStateFlow()

    private val _dictionaryAuditState = MutableStateFlow(DictionaryAuditUiState())
    val dictionaryAuditState: StateFlow<DictionaryAuditUiState> = _dictionaryAuditState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedStage = MutableStateFlow<ProcessStage?>(null)
    val selectedStage: StateFlow<ProcessStage?> = _selectedStage.asStateFlow()

    private val _selectedCustomSectionId = MutableStateFlow<Long?>(null)
    val selectedCustomSectionId: StateFlow<Long?> = _selectedCustomSectionId.asStateFlow()

    private val _selectedTermTag = MutableStateFlow<TermTag?>(null)
    val selectedTermTag: StateFlow<TermTag?> = _selectedTermTag.asStateFlow()

    private val _selectedWordKind = MutableStateFlow<WordKind?>(null)
    val selectedWordKind: StateFlow<WordKind?> = _selectedWordKind.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow<DifficultyLevel?>(null)
    val selectedDifficulty: StateFlow<DifficultyLevel?> = _selectedDifficulty.asStateFlow()

    private val _favoritesOnlyFilter = MutableStateFlow(false)
    val favoritesOnlyFilter: StateFlow<Boolean> = _favoritesOnlyFilter.asStateFlow()

    private val _dictionarySort = MutableStateFlow(DictionarySortOption.DEFAULT)
    val dictionarySort: StateFlow<DictionarySortOption> = _dictionarySort.asStateFlow()

    val dailyStudyProgress: StateFlow<DailyStudyProgress> = prefsStore.dailyStudyProgress.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DailyStudyProgress()
    )

    val reminderSettings: StateFlow<ReminderSettings> = prefsStore.reminderSettings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ReminderSettings()
    )

    val fetchingWordIds: StateFlow<Set<Long>> = repository.fetchingWordIds

    val feedbackEntries: StateFlow<List<TesterFeedbackEntry>> = testerFeedbackStore.entries

    val allWords: StateFlow<List<WordEntity>> = repository.allWords.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val customSections: StateFlow<List<CustomSectionSummary>> = repository.customSections.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val uncheckedAiPhotoCount: StateFlow<Int> = allWords
        .map { words -> words.count { it.isEligibleForAiImageCheck } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val bestSprintStreak: StateFlow<Int> = repository.bestSprintStreak.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val flashcardGermanFirst: StateFlow<Boolean> = repository.flashcardGermanFirst.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val themeMode: StateFlow<ThemeMode> = repository.themeMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ThemeMode.LIGHT
    )

    val sessionLimit: StateFlow<SessionLimit> = repository.sessionLimit.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SessionLimit.TWENTY
    )

    val aiMode: StateFlow<AiMode> = prefsStore.aiMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AiMode.AUTO
    )

    val nanoStatus: StateFlow<NanoStatusState> = aiRouter.nanoStatus

    val geminiApiKey: StateFlow<String> = prefsStore.geminiApiKey.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    val geminiModelId: StateFlow<String> = prefsStore.geminiModelId.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserPrefsStore.DEFAULT_GEMINI_MODEL_ID
    )

    val blockedModels: StateFlow<Set<String>> = prefsStore.blockedModels.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    val aiAutoSpeak: StateFlow<Boolean> = prefsStore.aiAutoSpeak.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    val ttsVoiceName: StateFlow<String> = prefsStore.ttsVoiceName.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    val ttsSpeechRate: StateFlow<Float> = prefsStore.ttsSpeechRate.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserPrefsStore.DEFAULT_TTS_SPEECH_RATE
    )

    val notificationPromptShown: StateFlow<Boolean> = prefsStore.notificationPromptShown.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    val masterTipsMap: StateFlow<Map<Long, AiMasterTip>> = masterTipCache.tips

    private val _wordDialoguesMap = MutableStateFlow<Map<Long, WordMiniDialogue>>(emptyMap())
    val wordDialoguesMap: StateFlow<Map<Long, WordMiniDialogue>> = _wordDialoguesMap.asStateFlow()

    /**
     * Words filtered by search query and selected Stage ONLY (before TermTag / Favorites filters),
     * used to show accurate live counts on Row 2 chips ("Материал (4)", "Оборудование (0)").
     */
    val dictionaryStageScopedWords: StateFlow<List<WordEntity>> = combine(
        allWords,
        searchQuery,
        selectedStage,
        selectedCustomSectionId,
        customSections
    ) { words, query, stage, sectionId, sections ->
        val trimmed = query.trim().lowercase()
        val sectionWordIds = sectionId?.let { id ->
            sections.firstOrNull { it.section.id == id }?.wordIds
        }
        words.filter { word ->
            val matchesStage = stage == null || word.parsedStage == stage
            val matchesSection = sectionWordIds == null || word.id in sectionWordIds
            val matchesQuery = trimmed.isEmpty() ||
                word.germanWord.lowercase().contains(trimmed) ||
                word.fullGermanDisplay.lowercase().contains(trimmed) ||
                word.russianTranslation.lowercase().contains(trimmed) ||
                word.grammarForm.lowercase().contains(trimmed) ||
                word.workshopTerm.lowercase().contains(trimmed) ||
                word.breakdown.lowercase().contains(trimmed)
            matchesStage && matchesSection && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val filteredWords: StateFlow<List<WordEntity>> = combine(
        dictionaryStageScopedWords,
        selectedTermTag,
        selectedWordKind,
        selectedDifficulty,
        combine(favoritesOnlyFilter, dictionarySort) { favOnly, sortOpt -> favOnly to sortOpt }
    ) { scopedWords, tag, wordKind, difficulty, (favOnly, sortOpt) ->
        val filtered = scopedWords.filter { word ->
            val matchesTag = tag == null || word.parsedTermTag == tag
            val matchesKind = wordKind == null || word.parsedKind == wordKind
            val matchesDifficulty = difficulty == null || word.parsedDifficulty == difficulty
            val matchesFav = !favOnly || word.isDifficultOrFavorite
            matchesTag && matchesKind && matchesDifficulty && matchesFav
        }
        val now = System.currentTimeMillis()
        when (sortOpt) {
            DictionarySortOption.DEFAULT -> filtered
            DictionarySortOption.DUE_FIRST -> filtered.sortedWith(
                compareByDescending<WordEntity> { it.isDueForReview(now) }
                    .thenByDescending { it.hasMistake }
                    .thenBy { it.srsLevel }
                    .thenBy { it.germanWord.lowercase() }
            )
            DictionarySortOption.ALPHABETICAL -> filtered.sortedBy { it.germanWord.lowercase() }
            DictionarySortOption.CUSTOM_FIRST -> filtered.sortedWith(
                compareBy<WordEntity> { it.isBuiltIn }
                    .thenByDescending { it.id }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val dashboardStats: StateFlow<DashboardStats> = combine(
        allWords,
        bestSprintStreak,
        dailyStudyProgress,
        prefsStore.streakSnapshot
    ) { words, bestStreak, dailyProgress, streakSnap ->
        val now = System.currentTimeMillis()
        val stages = ProcessStage.entries.sortedBy { it.stageNumber }.map { stage ->
            val inStage = words.filter { it.parsedStage == stage }
            StageProgressItem(
                stage = stage,
                totalCount = inStage.size,
                learnedCount = inStage.count { it.isLearned },
                inProgressCount = inStage.count { it.srsLevel == 2 },
                dueCount = inStage.count { it.isDueForReview(now) }
            )
        }
        DashboardStats(
            totalWords = words.size,
            learnedWords = words.count { it.isLearned },
            dueTodayCount = words.count { it.isDueForReview(now) },
            difficultOrFavoriteCount = words.count { it.isDifficultOrFavorite },
            bestSprintStreak = bestStreak,
            dailyStreakDays = dailyProgress.streakDays,
            reviewedTodayCount = dailyProgress.reviewedToday,
            dailyGoalWords = dailyProgress.dailyGoal,
            streakSnapshot = streakSnap,
            last7DaysActivity = dailyProgress.last7Days,
            stageStats = stages
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardStats()
    )

    init {
        viewModelScope.launch {
            masterTipCache.loadFromDisk()
        }
        viewModelScope.launch {
            testerFeedbackStore.loadFromDisk()
        }
        viewModelScope.launch {
            aiRouter.refreshNanoStatus()
        }
        viewModelScope.launch {
            val savedKey = prefsStore.getGeminiApiKeyOnce().trim()
            if (savedKey.isNotEmpty()) {
                refreshAvailableCloudModels(apiKeyOverride = savedKey, autoSelectIfMissing = true)
            }
        }
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            val app = getApplication<Application>()
            val hasPerm = StudyReminderManager.hasNotificationPermission(app)
            val reminder = prefsStore.ensureDefaultReminderEnabledIfUnset(hasPerm)
            if (reminder.enabled && hasPerm) {
                StudyReminderManager.scheduleDailyReminder(
                    context = app,
                    hour = reminder.hour,
                    minute = reminder.minute
                )
            }
        }
    }

    fun observeWord(wordId: Long): Flow<WordEntity?> = repository.observeWord(wordId)

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectStage(stage: ProcessStage?) {
        _selectedStage.value = stage
        if (stage != null) {
            _selectedCustomSectionId.value = null
        }
    }

    fun selectCustomSection(sectionId: Long?) {
        _selectedCustomSectionId.value = sectionId
        if (sectionId != null) {
            _selectedStage.value = null
        }
    }

    fun selectTermTag(tag: TermTag?) {
        _selectedTermTag.value = tag
    }

    fun selectWordKind(kind: WordKind?) {
        _selectedWordKind.value = kind
    }

    fun selectDifficulty(level: DifficultyLevel?) {
        _selectedDifficulty.value = level
    }

    fun toggleFavoritesFilter() {
        _favoritesOnlyFilter.value = !_favoritesOnlyFilter.value
    }

    fun selectDictionarySort(sort: DictionarySortOption) {
        _dictionarySort.value = sort
    }

    fun resetDictionaryFilters() {
        _selectedStage.value = null
        _selectedCustomSectionId.value = null
        _selectedTermTag.value = null
        _selectedWordKind.value = null
        _selectedDifficulty.value = null
        _favoritesOnlyFilter.value = false
        _dictionarySort.value = DictionarySortOption.DEFAULT
    }

    fun toggleFavorite(wordId: Long) {
        viewModelScope.launch {
            repository.toggleFavorite(wordId)
        }
    }

    fun markMistake(wordId: Long, hasMistake: Boolean) {
        viewModelScope.launch {
            repository.setWordMistake(wordId, hasMistake)
            prefsStore.recordStudyActivity(1)
        }
    }

    fun rateWord(wordId: Long, rating: ReviewRating) {
        viewModelScope.launch {
            repository.applySpacedRepetition(wordId, rating)
            prefsStore.recordStudyActivity(1)
        }
    }

    fun recordSprintStreak(streak: Int) {
        viewModelScope.launch {
            repository.recordSprintStreak(streak)
        }
    }

    fun setFlashcardGermanFirst(germanFirst: Boolean) {
        viewModelScope.launch {
            repository.setFlashcardGermanFirst(germanFirst)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun setSessionLimit(limit: SessionLimit) {
        viewModelScope.launch {
            repository.setSessionLimit(limit)
        }
    }

    fun cycleSessionLimit() {
        val entries = SessionLimit.entries
        val nextIdx = (entries.indexOf(sessionLimit.value) + 1) % entries.size
        setSessionLimit(entries[nextIdx])
    }

    fun setAiMode(mode: AiMode) {
        synchronized(attemptedOnTheFlyAiPhotoIds) { attemptedOnTheFlyAiPhotoIds.clear() }
        viewModelScope.launch {
            prefsStore.setAiMode(mode)
        }
    }

    fun refreshNanoStatus() {
        viewModelScope.launch {
            aiRouter.refreshNanoStatus()
        }
    }

    fun downloadNanoModel(onFinished: (NanoStatusState) -> Unit = {}) {
        viewModelScope.launch {
            val state = aiRouter.downloadNanoModel()
            if (state is NanoStatusState.Available) {
                synchronized(attemptedOnTheFlyAiPhotoIds) { attemptedOnTheFlyAiPhotoIds.clear() }
            }
            onFinished(state)
        }
    }

    fun setGeminiApiKey(apiKey: String) {
        synchronized(attemptedOnTheFlyAiPhotoIds) { attemptedOnTheFlyAiPhotoIds.clear() }
        _cloudModelsError.value = null
        viewModelScope.launch {
            prefsStore.setGeminiApiKey(apiKey)
        }
    }

    fun setGeminiModelId(modelId: String) {
        synchronized(attemptedOnTheFlyAiPhotoIds) { attemptedOnTheFlyAiPhotoIds.clear() }
        viewModelScope.launch {
            prefsStore.setGeminiModelId(modelId)
        }
    }

    fun switchToFastLiteModel(): String {
        val chosen = aiRouter.pickFastLite35PlusModel(
            models = _availableCloudModels.value,
            blockedModels = blockedModels.value
        )
        synchronized(attemptedOnTheFlyAiPhotoIds) { attemptedOnTheFlyAiPhotoIds.clear() }
        viewModelScope.launch {
            prefsStore.setGeminiModelId(chosen)
        }
        return chosen
    }

    fun setAiAutoSpeak(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.setAiAutoSpeak(enabled)
        }
    }

    fun setTtsVoiceName(voiceName: String) {
        viewModelScope.launch {
            prefsStore.setTtsVoiceName(voiceName)
        }
    }

    fun setTtsSpeechRate(rate: Float) {
        viewModelScope.launch {
            prefsStore.setTtsSpeechRate(rate)
        }
    }

    fun setDailyGoalWords(goal: Int) {
        viewModelScope.launch {
            prefsStore.setDailyGoalWords(goal)
        }
    }

    fun updateReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            prefsStore.setReminderSettings(enabled = enabled, hour = hour, minute = minute)
            val app = getApplication<Application>()
            if (enabled) {
                StudyReminderManager.scheduleDailyReminder(app, hour, minute)
            } else {
                StudyReminderManager.cancelDailyReminder(app)
            }
        }
    }

    fun markNotificationPromptShown() {
        viewModelScope.launch {
            prefsStore.markNotificationPromptShown()
        }
    }

    fun refreshAvailableCloudModels(
        apiKeyOverride: String? = null,
        autoSelectIfMissing: Boolean = true
    ) {
        viewModelScope.launch {
            val key = (apiKeyOverride ?: prefsStore.getGeminiApiKeyOnce()).trim()
            if (key.isEmpty()) {
                _availableCloudModels.value = emptyList()
                _cloudModelsError.value = AiResult.Error(
                    kind = GeminiErrorKind.NO_API_KEY,
                    userMessage = "Сначала вставьте ваш Gemini API-ключ, чтобы загрузить доступные модели."
                )
                return@launch
            }

            _isLoadingCloudModels.value = true
            _cloudModelsError.value = null
            try {
                when (val res = aiRouter.listCloudModels(key, forceRefresh = true)) {
                    is AiResult.Success -> {
                        val blocked = prefsStore.getBlockedModelsOnce()
                        val models = res.data.filterNot { it.id.lowercase() in blocked }
                        _availableCloudModels.value = models
                        if (autoSelectIfMissing && models.isNotEmpty()) {
                            val currentModel = prefsStore.getGeminiModelIdOnce()
                            val currentBlockedOrLegacy = currentModel.lowercase() in blocked ||
                                UserPrefsStore.isLegacyGeminiModel(currentModel)
                            if (currentBlockedOrLegacy) {
                                aiRouter.pickBestCloudModel(models, blockedModels = blocked)?.let { best ->
                                    prefsStore.setGeminiModelId(best)
                                }
                            }
                        }
                    }
                    is AiResult.Error -> {
                        _cloudModelsError.value = res
                    }
                }
            } finally {
                _isLoadingCloudModels.value = false
            }
        }
    }

    private suspend fun persistResolvedModelIfChanged(
        requestedModel: String,
        resolvedModel: String?
    ) {
        if (!resolvedModel.isNullOrBlank() &&
            !resolvedModel.equals(requestedModel.trim(), ignoreCase = true)
        ) {
            prefsStore.setGeminiModelId(resolvedModel)
            synchronized(attemptedOnTheFlyAiPhotoIds) { attemptedOnTheFlyAiPhotoIds.clear() }
        }
    }

    suspend fun testGeminiConnection(
        apiKeyOverride: String? = null,
        modelIdOverride: String? = null
    ): HybridConnectionTestResult {
        val key = (apiKeyOverride ?: prefsStore.getGeminiApiKeyOnce()).trim()
        val requestedModel = (modelIdOverride ?: prefsStore.getGeminiModelIdOnce()).trim()
            .ifBlank { UserPrefsStore.DEFAULT_GEMINI_MODEL_ID }
        val result = aiRouter.testHybridConnection(
            apiKey = key,
            modelId = requestedModel
        )
        if (result.discoveredModels.isNotEmpty()) {
            _availableCloudModels.value = result.discoveredModels
            _cloudModelsError.value = null
        }
        persistResolvedModelIfChanged(requestedModel, result.resolvedModelId)
        return result
    }

    suspend fun scanCardWithAi(
        descriptionHint: String,
        localImagePath: String?
    ): AiResult<AiGeneratedCard> {
        val mode = prefsStore.getAiModeOnce()
        val key = prefsStore.getGeminiApiKeyOnce()
        val model = prefsStore.getGeminiModelIdOnce()
        val res = aiRouter.scanOrGenerateCard(
            mode = mode,
            apiKey = key,
            modelId = model,
            descriptionHint = descriptionHint,
            localImagePath = localImagePath
        )
        if (res is AiResult.Success) {
            persistResolvedModelIfChanged(model, res.resolvedModelId)
        }
        return res
    }

    fun buildAiDialogFocusWords(scenario: AiDialogScenario): List<WordEntity> {
        val stageSet = scenario.stages.toSet()
        val stageWords = allWords.value.filter { it.parsedStage in stageSet }
        val pool = if (stageWords.size >= 6) stageWords else allWords.value
        return pool.sortedWith(
            compareByDescending<WordEntity> { it.isFavorite }
                .thenByDescending { it.hasMistake }
                .thenBy { it.srsLevel }
                .thenBy { it.reviewCount }
        ).take(8)
    }

    suspend fun sendAiDialogTurn(
        scenario: AiDialogScenario,
        level: AiDialogLevel,
        focusWords: List<WordEntity>,
        history: List<AiDialogHistoryItem>,
        userMessageDe: String?
    ): AiResult<AiDialogTurnResponse> {
        val mode = prefsStore.getAiModeOnce()
        val key = prefsStore.getGeminiApiKeyOnce()
        val model = prefsStore.getGeminiModelIdOnce()
        val res = aiRouter.sendDialogTurn(
            mode = mode,
            apiKey = key,
            modelId = model,
            scenario = scenario,
            level = level,
            focusWords = focusWords,
            history = history,
            userMessageDe = userMessageDe
        )
        if (res is AiResult.Success) {
            persistResolvedModelIfChanged(model, res.resolvedModelId)
        }
        return res
    }

    suspend fun fetchMasterTipForWord(word: WordEntity): AiResult<AiMasterTip> {
        val mode = prefsStore.getAiModeOnce()
        val key = prefsStore.getGeminiApiKeyOnce()
        val model = prefsStore.getGeminiModelIdOnce()
        val res = aiRouter.generateMasterTip(
            mode = mode,
            apiKey = key,
            modelId = model,
            word = word
        )
        if (res is AiResult.Success) {
            persistResolvedModelIfChanged(model, res.resolvedModelId)
            masterTipCache.putTip(word.id, res.data)
        }
        return res
    }

    suspend fun fetchDialogueForWord(word: WordEntity): AiResult<WordMiniDialogue> {
        val mode = prefsStore.getAiModeOnce()
        val key = prefsStore.getGeminiApiKeyOnce()
        val model = prefsStore.getGeminiModelIdOnce()
        val res = aiRouter.generateWordDialogue(
            mode = mode,
            apiKey = key,
            modelId = model,
            word = word
        )
        if (res is AiResult.Success) {
            persistResolvedModelIfChanged(model, res.resolvedModelId)
            _wordDialoguesMap.update { current -> current + (word.id to res.data) }
        }
        return res
    }

    /**
     * Entry Point 1: Automatic on-the-fly AI Image Reranking when opening WordDetailScreen.
     * Runs quietly in the background only if eligible and an AI backend (Cloud key or Nano) is ready.
     */
    fun triggerOnTheFlyAiPhotoCheck(word: WordEntity) {
        if (!word.isEligibleForAiImageCheck) return

        viewModelScope.launch {
            val mode = prefsStore.getAiModeOnce()
            val key = prefsStore.getGeminiApiKeyOnce().trim()
            val model = prefsStore.getGeminiModelIdOnce()
            val hasCloudKey = key.isNotEmpty()
            val nanoReady = nanoStatus.value is NanoStatusState.Available
            val canRunNow = when (mode) {
                AiMode.CLOUD_ONLY -> hasCloudKey
                AiMode.ON_DEVICE_ONLY -> nanoReady
                AiMode.AUTO -> hasCloudKey || nanoReady
            }
            if (!canRunNow) return@launch

            val added = synchronized(attemptedOnTheFlyAiPhotoIds) {
                attemptedOnTheFlyAiPhotoIds.add(word.id)
            }
            if (!added) return@launch

            _aiCheckingWordIds.update { it + word.id }
            try {
                aiImageSelector.selectAndSaveBestPhotoForWord(
                    word = word,
                    mode = mode,
                    apiKey = key,
                    modelId = model
                )
            } finally {
                _aiCheckingWordIds.update { it - word.id }
            }
        }
    }

    /**
     * Entry Point 2: Interactive AI Reranking inside WebPhotoPickerDialog.
     */
    suspend fun rerankWebPhotosWithAi(
        term: AiPhotoTermDescriptor,
        candidates: List<WebPhotoCandidate>
    ): AiResult<AiImagePickerRerankResult> {
        val mode = prefsStore.getAiModeOnce()
        val key = prefsStore.getGeminiApiKeyOnce()
        val model = prefsStore.getGeminiModelIdOnce()
        val res = aiImageSelector.rerankCandidatesForPicker(
            term = term,
            candidates = candidates,
            mode = mode,
            apiKey = key,
            modelId = model
        )
        if (res is AiResult.Success) {
            persistResolvedModelIfChanged(model, res.resolvedModelId)
        }
        return res
    }

    /**
     * Entry Point 3: Rate-limited batch photo check (10 words at a time, 2.5s pause) from SettingsScreen.
     */
    fun startBatchAiPhotoCheck(batchSize: Int = 10) {
        if (batchPhotoJob?.isActive == true) return
        val targets = allWords.value
            .filter { it.isEligibleForAiImageCheck }
            .take(batchSize)

        if (targets.isEmpty()) {
            _batchPhotoCheckProgress.value = BatchPhotoCheckProgress(
                isRunning = false,
                finishMessage = "Все предметные слова уже проверены ИИ ✅"
            )
            return
        }

        batchPhotoJob = viewModelScope.launch {
            var processed = 0
            var updated = 0
            var disabled = 0
            var errorMsg: String? = null

            _batchPhotoCheckProgress.value = BatchPhotoCheckProgress(
                isRunning = true,
                totalInBatch = targets.size,
                processedCount = 0,
                currentWordLabel = targets.first().fullGermanDisplay
            )

            try {
                for ((index, word) in targets.withIndex()) {
                    val mode = prefsStore.getAiModeOnce()
                    val key = prefsStore.getGeminiApiKeyOnce()
                    val model = prefsStore.getGeminiModelIdOnce()

                    _batchPhotoCheckProgress.update {
                        it.copy(
                            isRunning = true,
                            currentWordLabel = word.fullGermanDisplay
                        )
                    }
                    _aiCheckingWordIds.update { it + word.id }
                    val outcome = try {
                        aiImageSelector.selectAndSaveBestPhotoForWord(
                            word = word,
                            mode = mode,
                            apiKey = key,
                            modelId = model
                        )
                    } finally {
                        _aiCheckingWordIds.update { it - word.id }
                    }

                    when (outcome) {
                        is AiWordPhotoOutcome.Selected -> {
                            processed++
                            updated++
                        }
                        is AiWordPhotoOutcome.DisabledToIcon -> {
                            processed++
                            disabled++
                        }
                        is AiWordPhotoOutcome.Skipped -> {
                            processed++
                        }
                        is AiWordPhotoOutcome.Failed -> {
                            val fatalKinds = setOf(
                                GeminiErrorKind.NO_API_KEY,
                                GeminiErrorKind.INVALID_KEY,
                                GeminiErrorKind.GEO_RESTRICTED,
                                GeminiErrorKind.BAD_REQUEST,
                                GeminiErrorKind.MODEL_NOT_FOUND,
                                GeminiErrorKind.RATE_LIMITED,
                                GeminiErrorKind.NO_INTERNET,
                                GeminiErrorKind.NANO_DOWNLOADABLE,
                                GeminiErrorKind.NANO_DOWNLOADING,
                                GeminiErrorKind.NANO_UNAVAILABLE
                            )
                            if (outcome.error.kind in fatalKinds) {
                                errorMsg = buildString {
                                    append(outcome.error.userMessage)
                                    if (outcome.error.detail.isNotBlank()) {
                                        append("\n(${outcome.error.detail})")
                                    }
                                }
                                break
                            } else {
                                processed++
                            }
                        }
                    }

                    _batchPhotoCheckProgress.update {
                        it.copy(
                            processedCount = processed,
                            updatedCount = updated,
                            disabledToIconCount = disabled
                        )
                    }

                    // 2.5s cooldown between AI calls to respect free-tier RPM limits
                    if (index < targets.lastIndex) {
                        delay(2500L)
                    }
                }

                val summary = if (errorMsg == null) {
                    "Готово! Проверено $processed из ${targets.size}: подобрано фото — $updated, оставлена иконка — $disabled."
                } else null

                _batchPhotoCheckProgress.value = BatchPhotoCheckProgress(
                    isRunning = false,
                    totalInBatch = targets.size,
                    processedCount = processed,
                    updatedCount = updated,
                    disabledToIconCount = disabled,
                    finishMessage = summary,
                    errorMessage = errorMsg
                )
            } catch (_: CancellationException) {
                _batchPhotoCheckProgress.value = BatchPhotoCheckProgress(
                    isRunning = false,
                    totalInBatch = targets.size,
                    processedCount = processed,
                    updatedCount = updated,
                    disabledToIconCount = disabled,
                    finishMessage = "Остановлено: проверено $processed из ${targets.size} (фото — $updated, иконка — $disabled)."
                )
            }
        }
    }

    fun stopBatchAiPhotoCheck() {
        batchPhotoJob?.cancel()
        batchPhotoJob = null
    }

    override fun onCleared() {
        super.onCleared()
        batchPhotoJob?.cancel()
        aiRouter.close()
    }

    /**
     * Slices a training word list according to the user's configured SessionLimit (10 / 20 / 30 / All),
     * prioritizing cards with mistakes, low SRS level, and oldest review timestamps.
     */
    fun buildSessionBatch(
        candidates: List<WordEntity>,
        limit: SessionLimit = sessionLimit.value,
        shuffleWithinPriority: Boolean = true
    ): List<WordEntity> {
        val maxCards = limit.maxCards ?: return if (shuffleWithinPriority) candidates.shuffled() else candidates
        if (candidates.size <= maxCards) {
            return if (shuffleWithinPriority) candidates.shuffled() else candidates
        }
        val prioritized = candidates.sortedWith(
            compareByDescending<WordEntity> { it.hasMistake }
                .thenBy { it.srsLevel }
                .thenBy { it.nextReviewAt }
                .thenBy { it.lastReviewedAt }
        ).take(maxCards)
        return if (shuffleWithinPriority) prioritized.shuffled() else prioritized
    }

    suspend fun persistPickedPhoto(uri: Uri): String? {
        return photoStorageManager.persistImageFromUri(uri)
    }

    fun updateWordLocalPhoto(wordId: Long, sourceUri: Uri, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val savedPath = photoStorageManager.persistImageFromUri(sourceUri)
            if (savedPath != null) {
                repository.updateWordLocalPhoto(wordId, savedPath)
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun updateWordRemotePhoto(wordId: Long, remoteUrl: String) {
        viewModelScope.launch {
            repository.updateWordRemotePhoto(wordId, remoteUrl)
        }
    }

    fun removePhotoAndDisableAutoFetch(wordId: Long) {
        viewModelScope.launch {
            repository.removePhotoAndDisableAutoFetch(wordId)
        }
    }

    suspend fun searchWebPhotos(query: String): WebPhotoSearchResult {
        return repository.searchWebPhotos(query = query, limit = 8)
    }

    fun addCustomWord(
        germanWord: String,
        wordType: WordType,
        grammarForm: String,
        russianTranslation: String,
        processStage: ProcessStage,
        termTag: TermTag,
        exampleDe: String,
        exampleRu: String,
        workshopTerm: String,
        breakdown: String,
        imageSearchQuery: String,
        localPhotoPath: String?,
        remotePhotoUrl: String?,
        onSaved: (WordEntity) -> Unit
    ) {
        viewModelScope.launch {
            val created = repository.addCustomWord(
                germanWord = germanWord,
                wordType = wordType,
                grammarForm = grammarForm,
                russianTranslation = russianTranslation,
                processStage = processStage,
                termTag = termTag,
                exampleDe = exampleDe,
                exampleRu = exampleRu,
                workshopTerm = workshopTerm,
                breakdown = breakdown,
                imageSearchQuery = imageSearchQuery,
                customImagePath = localPhotoPath,
                remoteImageUrl = remotePhotoUrl
            )
            onSaved(created)
        }
    }

    fun updateWordDetails(
        wordId: Long,
        germanWord: String,
        wordType: WordType,
        grammarForm: String,
        russianTranslation: String,
        processStage: ProcessStage,
        termTag: TermTag,
        exampleDe: String,
        exampleRu: String,
        workshopTerm: String,
        breakdown: String,
        imageSearchQuery: String,
        disableAutoImage: Boolean,
        onSaved: (WordEntity) -> Unit = {}
    ) {
        viewModelScope.launch {
            val updated = repository.updateWordDetails(
                wordId = wordId,
                germanWord = germanWord,
                wordType = wordType,
                grammarForm = grammarForm,
                russianTranslation = russianTranslation,
                processStage = processStage,
                termTag = termTag,
                exampleDe = exampleDe,
                exampleRu = exampleRu,
                workshopTerm = workshopTerm,
                breakdown = breakdown,
                imageSearchQuery = imageSearchQuery,
                disableAutoImage = disableAutoImage
            )
            if (updated != null) {
                onSaved(updated)
            }
        }
    }

    fun deleteCustomWord(wordId: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteCustomWord(wordId)
            onDeleted()
        }
    }

    fun exportBackup(uri: Uri, onComplete: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            val result = repository.exportBackupJson(uri)
            onComplete(result)
        }
    }

    fun exportZipBackup(uri: Uri, onComplete: (Result<ZipExportSummary>) -> Unit) {
        viewModelScope.launch {
            val result = repository.exportBackupZip(uri)
            onComplete(result)
        }
    }

    fun importZipBackup(
        uri: Uri,
        updateExisting: Boolean,
        onComplete: (Result<JsonImportSummary>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.importWordsFromZipUri(uri, updateExisting)
            onComplete(result)
        }
    }

    fun importBackupFromFile(
        uri: Uri,
        updateExisting: Boolean,
        onComplete: (Result<JsonImportSummary>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.importWordsFromJsonUri(uri, updateExisting)
            onComplete(result)
        }
    }

    fun importBackupFromText(
        rawJson: String,
        updateExisting: Boolean,
        onComplete: (Result<JsonImportSummary>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.importWordsFromJsonText(rawJson, updateExisting)
            onComplete(result)
        }
    }

    // ==================== AI Workshop: Dynamic Sections, Web Discovery & Audit ====================

    fun syncOfflineVerbsSection(onDone: (SectionSaveResult) -> Unit) {
        viewModelScope.launch {
            val res = repository.syncOfflineVerbsSection()
            onDone(res)
        }
    }

    fun generateWorkshopSectionDraft(
        mode: WorkshopDeckMode,
        topic: String,
        targetExistingSectionId: Long? = null,
        targetCount: Int = 9,
        forceOnDeviceNano: Boolean = false
    ) {
        workshopJob?.cancel()
        val startedAt = System.currentTimeMillis()
        workshopJob = viewModelScope.launch {
            val aiModeVal = if (forceOnDeviceNano) AiMode.ON_DEVICE_ONLY else prefsStore.getAiModeOnce()
            val key = prefsStore.getGeminiApiKeyOnce()
            val model = prefsStore.getGeminiModelIdOnce()
            val initialStep = when {
                aiModeVal == AiMode.ON_DEVICE_ONLY -> "Запрос к локальному Gemini Nano"
                key.isNotBlank() && mode == WorkshopDeckMode.WEB_DISCOVERY -> "Веб-поиск через $model"
                key.isNotBlank() -> "Запрос к $model"
                else -> "Запрос к локальному Gemini Nano"
            }

            _workshopDraftState.value = WorkshopDraftUiState(
                isLoading = true,
                loadingMessage = initialStep,
                startedAtMillis = startedAt,
                mode = mode,
                sourceTopic = topic.trim(),
                targetExistingSectionId = targetExistingSectionId
            )

            val existingGerman = allWords.value.map { it.germanWord }

            try {
                when (
                    val res = aiRouter.generateSectionDeck(
                        mode = aiModeVal,
                        apiKey = key,
                        modelId = model,
                        deckMode = mode,
                        topic = topic,
                        existingGermanWords = existingGerman,
                        targetCount = targetCount,
                        onStatusUpdate = { step ->
                            _workshopDraftState.update { state ->
                                if (state.isLoading) state.copy(loadingMessage = step) else state
                            }
                        }
                    )
                ) {
                    is AiResult.Success -> {
                        persistResolvedModelIfChanged(model, res.resolvedModelId)
                        _workshopDraftState.value = WorkshopDraftUiState(
                            isLoading = false,
                            mode = mode,
                            sourceTopic = topic.trim(),
                            targetExistingSectionId = targetExistingSectionId,
                            draft = res.data,
                            source = res.source,
                            latencyMs = res.latencyMs,
                            fallbackNoticeRu = res.fallbackNoticeRu
                        )
                    }
                    is AiResult.Error -> {
                        _workshopDraftState.value = WorkshopDraftUiState(
                            isLoading = false,
                            mode = mode,
                            sourceTopic = topic.trim(),
                            targetExistingSectionId = targetExistingSectionId,
                            error = res
                        )
                    }
                }
            } catch (e: CancellationException) {
                _workshopDraftState.update { state ->
                    if (state.isLoading && state.startedAtMillis == startedAt) {
                        state.copy(isLoading = false, loadingMessage = "")
                    } else state
                }
                throw e
            } catch (e: Exception) {
                _workshopDraftState.value = WorkshopDraftUiState(
                    isLoading = false,
                    mode = mode,
                    sourceTopic = topic.trim(),
                    targetExistingSectionId = targetExistingSectionId,
                    error = AiResult.Error(
                        kind = GeminiErrorKind.UNKNOWN,
                        userMessage = "Неожиданная ошибка генерации: ${e.localizedMessage ?: "попробуйте снова"}",
                        detail = e.toString()
                    )
                )
            }
        }
    }

    fun retryWorkshopDraftWithNanoOffline() {
        val current = _workshopDraftState.value
        generateWorkshopSectionDraft(
            mode = current.mode,
            topic = current.sourceTopic,
            targetExistingSectionId = current.targetExistingSectionId,
            targetCount = 9,
            forceOnDeviceNano = true
        )
    }

    fun cancelWorkshopGeneration() {
        workshopJob?.cancel()
        workshopJob = null
        _workshopDraftState.value = WorkshopDraftUiState()
    }

    fun clearWorkshopDraft() {
        workshopJob?.cancel()
        workshopJob = null
        _workshopDraftState.value = WorkshopDraftUiState()
    }

    fun approveAndSaveWorkshopDraft(
        customSectionTitleRu: String,
        selectedCards: List<AiGeneratedCard>,
        includeExistingVerbs: Boolean = false,
        onSaved: (SectionSaveResult) -> Unit
    ) {
        val currentState = _workshopDraftState.value
        val draft = currentState.draft ?: return
        if (selectedCards.isEmpty() && !includeExistingVerbs) return

        viewModelScope.launch {
            val extraVerbIds = if (includeExistingVerbs) {
                allWords.value
                    .filter { it.parsedType == WordType.VERB || it.parsedTermTag == TermTag.ACTION }
                    .map { it.id }
            } else emptyList()

            val result = repository.saveApprovedSectionCards(
                existingSectionId = currentState.targetExistingSectionId,
                sectionTitleRu = customSectionTitleRu.trim().ifBlank { draft.titleRu },
                sectionSubtitleDe = draft.subtitleDe,
                sectionDescriptionRu = draft.descriptionRu,
                iconKey = draft.iconKey,
                accentHex = draft.accentHex,
                sourceTopic = currentState.sourceTopic.ifBlank { draft.titleRu },
                isAiGenerated = true,
                approvedCards = selectedCards,
                extraExistingWordIdsToLink = extraVerbIds
            )
            _workshopDraftState.value = WorkshopDraftUiState()
            onSaved(result)
        }
    }

    fun deleteCustomSection(sectionId: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            if (_selectedCustomSectionId.value == sectionId) {
                _selectedCustomSectionId.value = null
            }
            repository.deleteCustomSection(sectionId)
            onDeleted()
        }
    }

    fun unlinkWordFromSection(sectionId: Long, wordId: Long) {
        viewModelScope.launch {
            repository.unlinkWordFromSection(sectionId, wordId)
        }
    }

    fun runDictionaryAuditBatch(
        scopeOption: AuditScopeOption,
        batchSize: Int = 12
    ) {
        auditJob?.cancel()
        val startedAt = System.currentTimeMillis()
        auditJob = viewModelScope.launch {
            val pool = when (scopeOption) {
                AuditScopeOption.ALL_ROTATING -> allWords.value
                AuditScopeOption.VERBS_ONLY -> allWords.value.filter {
                    it.parsedType == WordType.VERB || it.parsedTermTag == TermTag.ACTION
                }
                AuditScopeOption.CUSTOM_ADDED -> allWords.value.filter { !it.isBuiltIn }
                AuditScopeOption.DIFFICULT_FAVORITES -> allWords.value.filter { it.isDifficultOrFavorite }
            }

            if (pool.isEmpty()) {
                _dictionaryAuditState.value = DictionaryAuditUiState(
                    isRunning = false,
                    statusMessage = "В выбранной группе пока нет карточек для проверки."
                )
                return@launch
            }

            val uncheckedPool = pool.filter { it.id !in auditedWordIdsInSession }
            val effectivePool = if (uncheckedPool.isNotEmpty()) {
                uncheckedPool
            } else {
                // Completed a full pass — reset rotation cleanly
                auditedWordIdsInSession.removeAll(pool.map { it.id }.toSet())
                pool
            }
            val batch = effectivePool.take(batchSize)

            val aiModeVal = prefsStore.getAiModeOnce()
            val key = prefsStore.getGeminiApiKeyOnce()
            val model = prefsStore.getGeminiModelIdOnce()
            val initialStep = if (aiModeVal == AiMode.ON_DEVICE_ONLY || key.isBlank()) {
                "Запрос к локальному Gemini Nano"
            } else {
                "Запрос к $model"
            }

            _dictionaryAuditState.update {
                it.copy(
                    isRunning = true,
                    loadingMessage = initialStep,
                    startedAtMillis = startedAt,
                    error = null,
                    statusMessage = null
                )
            }

            try {
                when (
                    val res = aiRouter.auditWordsBatch(
                        mode = aiModeVal,
                        apiKey = key,
                        modelId = model,
                        words = batch,
                        onStatusUpdate = { step ->
                            _dictionaryAuditState.update { state ->
                                if (state.isRunning) state.copy(loadingMessage = step) else state
                            }
                        }
                    )
                ) {
                    is AiResult.Success -> {
                        persistResolvedModelIfChanged(model, res.resolvedModelId)
                        val actuallyAudited = if (res.source == AiSource.ON_DEVICE) batch.take(6) else batch
                        auditedWordIdsInSession.addAll(actuallyAudited.map { it.id })
                        val issues = res.data
                        _dictionaryAuditState.value = DictionaryAuditUiState(
                            isRunning = false,
                            checkedInLastBatch = actuallyAudited.size,
                            totalAuditedInSession = auditedWordIdsInSession.size,
                            suggestions = issues,
                            source = res.source,
                            latencyMs = res.latencyMs,
                            fallbackNoticeRu = res.fallbackNoticeRu,
                            statusMessage = if (issues.isEmpty()) {
                                "Проверено ${actuallyAudited.size} карточек — ошибок не найдено! Можно проверить следующий пакет."
                            } else {
                                "Проверено ${actuallyAudited.size} карточек · найдено предложений: ${issues.size}. Проверьте изменения и подтвердите."
                            }
                        )
                    }
                    is AiResult.Error -> {
                        _dictionaryAuditState.update {
                            it.copy(
                                isRunning = false,
                                loadingMessage = "",
                                error = res
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                _dictionaryAuditState.update { state ->
                    if (state.isRunning && state.startedAtMillis == startedAt) {
                        state.copy(isRunning = false, loadingMessage = "")
                    } else state
                }
                throw e
            } catch (e: Exception) {
                _dictionaryAuditState.update {
                    it.copy(
                        isRunning = false,
                        loadingMessage = "",
                        error = AiResult.Error(
                            kind = GeminiErrorKind.UNKNOWN,
                            userMessage = "Неожиданная ошибка аудита: ${e.localizedMessage ?: "попробуйте снова"}",
                            detail = e.toString()
                        )
                    )
                }
            }
        }
    }

    fun cancelDictionaryAudit() {
        auditJob?.cancel()
        auditJob = null
        _dictionaryAuditState.update {
            it.copy(
                isRunning = false,
                loadingMessage = "",
                statusMessage = "Проверка остановлена"
            )
        }
    }

    fun applyApprovedAuditSuggestions(
        selected: List<AiWordAuditSuggestion>,
        onApplied: (Int) -> Unit
    ) {
        if (selected.isEmpty()) return
        viewModelScope.launch {
            val appliedCount = repository.applyAuditSuggestions(selected)
            val appliedIds = selected.map { it.wordId }.toSet()
            _dictionaryAuditState.update { state ->
                val remaining = state.suggestions.filterNot { it.wordId in appliedIds }
                state.copy(
                    suggestions = remaining,
                    statusMessage = "Применено исправлений: $appliedCount (прогресс и фото сохранены)"
                )
            }
            onApplied(appliedCount)
        }
    }

    fun clearAuditSuggestions() {
        _dictionaryAuditState.update {
            it.copy(suggestions = emptyList(), error = null, statusMessage = null)
        }
    }

    // ==================== Tester Feedback Journal & Share Report ====================

    fun addTesterFeedback(
        rating: Int,
        category: TesterFeedbackCategory,
        screenContext: String,
        wordContext: String,
        comment: String,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            testerFeedbackStore.addEntry(
                rating = rating,
                category = category,
                screenContext = screenContext,
                wordContext = wordContext,
                comment = comment
            )
            onSaved()
        }
    }

    fun deleteTesterFeedback(entryId: String) {
        viewModelScope.launch {
            testerFeedbackStore.deleteEntry(entryId)
        }
    }

    fun clearAllTesterFeedback() {
        viewModelScope.launch {
            testerFeedbackStore.clearAll()
        }
    }

    fun buildFeedbackShareText(entriesToShare: List<TesterFeedbackEntry>): String {
        return testerFeedbackStore.buildShareReport(
            entriesToShare = entriesToShare,
            totalWordsCount = allWords.value.size,
            customSectionsCount = customSections.value.size
        )
    }
}
