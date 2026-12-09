package com.example.data.repository

import android.net.Uri
import com.example.data.ai.AiGeneratedCard
import com.example.data.ai.AiWordAuditSuggestion
import com.example.data.local.CustomSectionDao
import com.example.data.local.JsonImportSummary
import com.example.data.local.PhotoStorageManager
import com.example.data.local.SeedData
import com.example.data.local.UserPrefsStore
import com.example.data.local.WordBackupManager
import com.example.data.local.WordDao
import com.example.data.model.CustomSectionEntity
import com.example.data.model.CustomSectionSummary
import com.example.data.model.ProcessStage
import com.example.data.model.ReviewRating
import com.example.data.model.SectionWordCrossRef
import com.example.data.model.SessionLimit
import com.example.data.model.TermTag
import com.example.data.model.ThemeMode
import com.example.data.model.WordCategory
import com.example.data.model.WordEntity
import com.example.data.model.WordType
import com.example.data.remote.WebPhotoCandidate
import com.example.data.remote.WebPhotoSearchResult
import com.example.data.remote.WikimediaImageService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class SectionSaveResult(
    val sectionId: Long,
    val sectionTitleRu: String,
    val addedNewWordsCount: Int,
    val linkedExistingWordsCount: Int,
    val newWords: List<WordEntity>
)

class WordRepository(
    private val wordDao: WordDao,
    private val customSectionDao: CustomSectionDao,
    private val prefsStore: UserPrefsStore,
    private val photoStorageManager: PhotoStorageManager,
    private val backupManager: WordBackupManager,
    private val wikimediaService: WikimediaImageService = WikimediaImageService()
) {
    private val seedMutex = Mutex()
    private val attemptedInSession = mutableSetOf<Long>()

    private val _fetchingWordIds = MutableStateFlow<Set<Long>>(emptySet())
    val fetchingWordIds: StateFlow<Set<Long>> = _fetchingWordIds.asStateFlow()

    val allWords: Flow<List<WordEntity>> = wordDao.observeAllWords()
    val customSections: Flow<List<CustomSectionSummary>> = combine(
        customSectionDao.observeAllSections(),
        customSectionDao.observeAllCrossRefs()
    ) { sections, refs ->
        val grouped = refs.groupBy({ it.sectionId }, { it.wordId })
        sections.map { section ->
            CustomSectionSummary(
                section = section,
                wordIds = grouped[section.id]?.toSet().orEmpty()
            )
        }
    }
    val bestSprintStreak: Flow<Int> = prefsStore.bestSprintStreak
    val flashcardGermanFirst: Flow<Boolean> = prefsStore.flashcardGermanFirst
    val themeMode: Flow<ThemeMode> = prefsStore.themeMode
    val sessionLimit: Flow<SessionLimit> = prefsStore.sessionLimit

    fun observeWord(id: Long): Flow<WordEntity?> = wordDao.observeWordById(id)

    /**
     * Seeds all 7 stages on fresh launch, or safely tops up missing built-in words by normalized
     * (germanWord, WordKind) key — NEVER deleting existing words, resetting SRS progress, or
     * overwriting user photos/edits. Also backfills difficultyLevel & refined offline schematicKey
     * on existing built-in cards after the v5 -> v6 migration.
     */
    suspend fun ensureSeeded() {
        seedMutex.withLock {
            val existing = wordDao.getAllWordsOnce()
            val seedWords = SeedData.initialWords()
            if (existing.isEmpty()) {
                wordDao.insertAll(seedWords)
            } else {
                fun normKey(german: String, kind: com.example.data.model.WordKind): String =
                    "${german.trim().lowercase()}|${kind.name}"

                val existingByComposite = existing.associateBy { normKey(it.germanWord, it.parsedKind) }
                val existingLowerAll = existing.map { it.germanWord.trim().lowercase() }.toSet()

                val missingStarter = seedWords.filter { candidate ->
                    val compKey = normKey(candidate.germanWord, candidate.parsedKind)
                    val lower = candidate.germanWord.trim().lowercase()
                    compKey !in existingByComposite && lower !in existingLowerAll
                }
                if (missingStarter.isNotEmpty()) {
                    wordDao.insertAll(missingStarter)
                }

                // Gently sync difficultyLevel and upgraded offline schematicKey for existing built-in words
                // without touching user progress, custom photos, favorites, mistakes, or custom wording.
                val seedByComposite = seedWords.associateBy { normKey(it.germanWord, it.parsedKind) }
                for (current in existing) {
                    if (!current.isBuiltIn) continue
                    val target = seedByComposite[normKey(current.germanWord, current.parsedKind)] ?: continue
                    val needsDifficultySync = current.difficultyLevel != target.difficultyLevel
                    val needsSchematicSync = current.schematicKey != target.schematicKey
                    val needsDisableAuto = current.customImagePath.isNullOrBlank() &&
                        !current.disableAutoImage &&
                        target.disableAutoImage
                    if (needsDifficultySync || needsSchematicSync || needsDisableAuto) {
                        wordDao.update(
                            current.copy(
                                difficultyLevel = target.difficultyLevel,
                                schematicKey = target.schematicKey,
                                disableAutoImage = if (current.customImagePath.isNullOrBlank()) {
                                    target.disableAutoImage
                                } else {
                                    current.disableAutoImage
                                },
                                remoteImageUrl = if (needsDisableAuto) null else current.remoteImageUrl
                            )
                        )
                    }
                }
            }
        }
    }

    /**
     * One-time non-destructive cleanup for problematic photo queries and auto-fetched verb/phrase photos.
     * Preserves all user words, progress, and any user-picked local photos (customImagePath).
     */
    suspend fun applyOneTimePhotoHotfixIfNeeded() {
        seedMutex.withLock {
            if (prefsStore.isPhotoHotfixV1Applied()) return

            val disableAutoWords = setOf(
                "kantenversiegelung",
                "beschnitt",
                "vektorgrafik"
            )
            val queryOverrides = mapOf(
                "lasermessgerät" to "Bosch laser distance meter",
                "entgrater" to "deburring tool",
                "untergrund" to "concrete plaster wall texture"
            )

            val all = wordDao.getAllWordsOnce()
            for (word in all) {
                // Never touch cards where the user already attached their own local photo
                if (!word.customImagePath.isNullOrBlank()) continue

                val key = word.germanWord.trim().lowercase()
                when {
                    key in disableAutoWords -> {
                        wordDao.update(
                            word.copy(
                                disableAutoImage = true,
                                remoteImageUrl = ""
                            )
                        )
                    }

                    key in queryOverrides -> {
                        val newQuery = queryOverrides.getValue(key)
                        synchronized(attemptedInSession) {
                            attemptedInSession.remove(word.id)
                        }
                        wordDao.update(
                            word.copy(
                                imageSearchQuery = newQuery,
                                remoteImageUrl = null,
                                disableAutoImage = false
                            )
                        )
                    }

                    // Clear previously auto-fetched web photos on actions/verbs & phrases/documents
                    !word.allowsAutoImageFetch && !word.remoteImageUrl.isNullOrBlank() -> {
                        wordDao.update(
                            word.copy(remoteImageUrl = null)
                        )
                    }
                }
            }

            prefsStore.markPhotoHotfixV1Applied()
        }
    }

    suspend fun autoFetchPhotoForWordIfNeeded(word: WordEntity) {
        if (!word.allowsAutoImageFetch) return
        if (!word.customImagePath.isNullOrBlank()) return
        if (word.remoteImageUrl != null) return
        synchronized(attemptedInSession) {
            if (!attemptedInSession.add(word.id)) return
        }

        _fetchingWordIds.update { it + word.id }
        try {
            val query = word.effectivePhotoQuery
            val discoveredUrl = wikimediaService.fetchBestImageUrl(query)
                ?: if (query != word.germanWord) wikimediaService.fetchBestImageUrl(word.germanWord) else null
            if (!discoveredUrl.isNullOrBlank()) {
                val latest = wordDao.getWordById(word.id)
                if (latest != null &&
                    latest.allowsAutoImageFetch &&
                    latest.customImagePath.isNullOrBlank() &&
                    latest.remoteImageUrl == null
                ) {
                    wordDao.updateRemoteImageUrl(word.id, discoveredUrl)
                }
            }
        } finally {
            _fetchingWordIds.update { it - word.id }
        }
    }

    suspend fun getWordById(id: Long): WordEntity? = wordDao.getWordById(id)

    suspend fun searchWebPhotos(query: String, limit: Int = 8): WebPhotoSearchResult {
        return wikimediaService.searchWikimediaCommons(query = query, limit = limit)
    }

    /**
     * Collects up to [limit] distinct raster photo candidates for AI collage reranking
     * from German Wikipedia (when using the primary term) + Wikimedia Commons search.
     */
    suspend fun fetchPhotoCandidatesForAi(
        word: WordEntity,
        queryOverride: String? = null,
        limit: Int = 6
    ): List<WebPhotoCandidate> {
        val query = (queryOverride ?: word.effectivePhotoQuery).trim()
        if (query.isEmpty()) return emptyList()

        val collected = mutableListOf<WebPhotoCandidate>()

        // On primary query, include German Wikipedia lead image first if valid
        if (queryOverride == null) {
            val wikiUrl = wikimediaService.fetchWikipediaLeadImage(word.germanWord)
            if (!wikiUrl.isNullOrBlank()) {
                collected.add(
                    WebPhotoCandidate(
                        title = "${word.germanWord} (Wikipedia)",
                        thumbnailUrl = wikiUrl,
                        fullUrl = wikiUrl
                    )
                )
            }
        }

        val commons = wikimediaService.searchWikimediaCommons(query = query, limit = limit)
        if (commons is WebPhotoSearchResult.Success) {
            collected.addAll(commons.items)
        }

        // Fallback to raw germanWord if custom query yielded very few candidates
        if (queryOverride == null && collected.size < 3 && query != word.germanWord) {
            val fallback = wikimediaService.searchWikimediaCommons(query = word.germanWord, limit = limit)
            if (fallback is WebPhotoSearchResult.Success) {
                collected.addAll(fallback.items)
            }
        }

        return collected
            .distinctBy { it.thumbnailUrl }
            .take(limit)
    }

    /**
     * Persists the outcome of AI Image Reranking while never overwriting a user's local photo.
     */
    suspend fun applyAiImageSelection(
        wordId: Long,
        selectedRemoteUrl: String?,
        disableAutoImage: Boolean,
        suggestedQuery: String? = null
    ) {
        val latest = wordDao.getWordById(wordId) ?: return
        if (!latest.customImagePath.isNullOrBlank()) return

        val nextQuery = if (!suggestedQuery.isNullOrBlank() && !disableAutoImage) {
            suggestedQuery.trim()
        } else {
            latest.imageSearchQuery
        }

        if (nextQuery != latest.imageSearchQuery) {
            wordDao.update(
                latest.copy(
                    remoteImageUrl = if (disableAutoImage) "" else selectedRemoteUrl,
                    disableAutoImage = disableAutoImage,
                    aiImageChecked = true,
                    imageSearchQuery = nextQuery
                )
            )
        } else {
            wordDao.updateAiImageOutcome(
                id = wordId,
                remoteUrl = if (disableAutoImage) "" else selectedRemoteUrl,
                disableAutoImage = disableAutoImage,
                aiImageChecked = true
            )
        }
    }

    suspend fun applySpacedRepetition(
        wordId: Long,
        rating: ReviewRating,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val current = wordDao.getWordById(wordId) ?: return
        val dayMs = 24L * 60L * 60L * 1000L

        val (newLevel, nextReviewAt, hasMistake) = when (rating) {
            ReviewRating.DONT_KNOW -> Triple(1, nowMillis, true)
            ReviewRating.HARD -> Triple(2, nowMillis + 2L * dayMs, current.hasMistake)
            ReviewRating.KNOW -> {
                if (current.srsLevel < 3) {
                    Triple(3, nowMillis + 7L * dayMs, false)
                } else {
                    Triple(4, nowMillis + 30L * dayMs, false)
                }
            }
        }

        wordDao.update(
            current.copy(
                srsLevel = newLevel,
                nextReviewAt = nextReviewAt,
                lastReviewedAt = nowMillis,
                reviewCount = current.reviewCount + 1,
                hasMistake = hasMistake
            )
        )
    }

    suspend fun toggleFavorite(wordId: Long) {
        val existing = wordDao.getWordById(wordId) ?: return
        wordDao.updateFavorite(wordId, !existing.isFavorite)
    }

    suspend fun setWordMistake(wordId: Long, hasMistake: Boolean) {
        wordDao.updateMistake(wordId, hasMistake)
    }

    suspend fun addCustomWord(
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
        customImagePath: String?,
        remoteImageUrl: String?
    ): WordEntity {
        val cleanedGerman = stripRedundantArticle(germanWord.trim(), wordType)
        val legacyCat = WordCategory.fromTermTag(termTag)
        val entity = WordEntity(
            germanWord = cleanedGerman,
            wordType = wordType.name,
            grammarForm = grammarForm.trim(),
            russianTranslation = russianTranslation.trim(),
            category = legacyCat.name,
            processStage = processStage.stageNumber,
            termTag = termTag.name,
            exampleDe = exampleDe.trim(),
            exampleRu = exampleRu.trim(),
            workshopTerm = workshopTerm.trim(),
            breakdown = breakdown.trim(),
            imageSearchQuery = imageSearchQuery.trim(),
            schematicKey = "custom_${legacyCat.name.lowercase()}",
            customImagePath = customImagePath,
            remoteImageUrl = remoteImageUrl,
            disableAutoImage = false,
            isBuiltIn = false,
            srsLevel = 0,
            nextReviewAt = 0L,
            createdAt = System.currentTimeMillis()
        )
        val insertedId = wordDao.insert(entity)
        return entity.copy(id = insertedId)
    }

    /**
     * Edits any content fields of an existing card while preserving all SRS progress,
     * favorites, mistakes, and local custom photos.
     */
    suspend fun updateWordDetails(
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
        disableAutoImage: Boolean
    ): WordEntity? {
        val existing = wordDao.getWordById(wordId) ?: return null
        val cleanedGerman = stripRedundantArticle(germanWord.trim(), wordType)
        val trimmedQuery = imageSearchQuery.trim()
        val legacyCat = WordCategory.fromTermTag(termTag)

        val queryChanged = trimmedQuery != existing.imageSearchQuery.trim()
        val hasLocalPhoto = !existing.customImagePath.isNullOrBlank()

        val updatedRemoteUrl = when {
            disableAutoImage && !hasLocalPhoto -> ""
            !disableAutoImage && queryChanged && !hasLocalPhoto -> null
            !disableAutoImage && existing.disableAutoImage && existing.remoteImageUrl == "" -> null
            else -> existing.remoteImageUrl
        }

        val updated = existing.copy(
            germanWord = cleanedGerman,
            wordType = wordType.name,
            grammarForm = grammarForm.trim(),
            russianTranslation = russianTranslation.trim(),
            category = legacyCat.name,
            processStage = processStage.stageNumber,
            termTag = termTag.name,
            exampleDe = exampleDe.trim(),
            exampleRu = exampleRu.trim(),
            workshopTerm = workshopTerm.trim(),
            breakdown = breakdown.trim(),
            imageSearchQuery = trimmedQuery,
            remoteImageUrl = updatedRemoteUrl,
            disableAutoImage = disableAutoImage,
            aiImageChecked = if (queryChanged && !disableAutoImage && !hasLocalPhoto) false else existing.aiImageChecked
        )
        wordDao.update(updated)

        if (updatedRemoteUrl == null) {
            synchronized(attemptedInSession) {
                attemptedInSession.remove(wordId)
            }
        }
        return updated
    }

    suspend fun updateWordLocalPhoto(wordId: Long, newPhotoPath: String) {
        val existing = wordDao.getWordById(wordId)
        val oldPath = existing?.customImagePath
        wordDao.updateImagesAndAutoFlag(
            id = wordId,
            localPath = newPhotoPath,
            remoteUrl = existing?.remoteImageUrl,
            disableAutoImage = false
        )
        if (oldPath != null && oldPath != newPhotoPath) {
            photoStorageManager.deletePhotoFile(oldPath)
        }
    }

    suspend fun updateWordRemotePhoto(wordId: Long, remoteUrl: String) {
        val existing = wordDao.getWordById(wordId)
        val oldPath = existing?.customImagePath
        wordDao.updateImagesAndAutoFlag(
            id = wordId,
            localPath = null,
            remoteUrl = remoteUrl,
            disableAutoImage = false
        )
        if (oldPath != null) {
            photoStorageManager.deletePhotoFile(oldPath)
        }
    }

    /**
     * Removes any attached photo and permanently disables automatic web photo fetching
     * for this card so it reliably displays the vector icon instead.
     */
    suspend fun removePhotoAndDisableAutoFetch(wordId: Long) {
        val existing = wordDao.getWordById(wordId)
        val oldPath = existing?.customImagePath
        wordDao.updateImagesAndAutoFlag(
            id = wordId,
            localPath = null,
            remoteUrl = "",
            disableAutoImage = true
        )
        if (oldPath != null) {
            photoStorageManager.deletePhotoFile(oldPath)
        }
    }

    suspend fun deleteCustomWord(wordId: Long) {
        val existing = wordDao.getWordById(wordId) ?: return
        if (!existing.isBuiltIn) {
            wordDao.deleteById(wordId)
            photoStorageManager.deletePhotoFile(existing.customImagePath)
        }
    }

    suspend fun exportBackupJson(uri: Uri): Result<Int> {
        val all = wordDao.getAllWordsOnce()
        return backupManager.exportWordsToUri(uri, all)
    }

    suspend fun exportBackupZip(uri: Uri): Result<com.example.data.local.ZipExportSummary> {
        val all = wordDao.getAllWordsOnce()
        return backupManager.exportZipBackupToUri(uri, all)
    }

    suspend fun importWordsFromZipUri(
        uri: Uri,
        updateExisting: Boolean = false
    ): Result<JsonImportSummary> {
        return backupManager.importZipBackupFromUri(uri, photoStorageManager).mapCatching { parsed ->
            upsertImportedCandidates(
                candidates = parsed.words,
                updateExisting = updateExisting,
                restoredPhotosCount = parsed.restoredPhotosCount
            )
        }
    }

    suspend fun importWordsFromJsonUri(
        uri: Uri,
        updateExisting: Boolean = false
    ): Result<JsonImportSummary> {
        return backupManager.parseWordsFromUri(uri).mapCatching { candidates ->
            upsertImportedCandidates(candidates, updateExisting)
        }
    }

    suspend fun importWordsFromJsonText(
        rawJson: String,
        updateExisting: Boolean = false
    ): Result<JsonImportSummary> {
        return backupManager.parseWordsFromText(rawJson).mapCatching { candidates ->
            upsertImportedCandidates(candidates, updateExisting)
        }
    }

    private suspend fun upsertImportedCandidates(
        candidates: List<WordEntity>,
        updateExisting: Boolean,
        restoredPhotosCount: Int = 0
    ): JsonImportSummary {
        val existingByKey = wordDao.getAllWordsOnce()
            .associateBy { it.germanWord.trim().lowercase() }
            .toMutableMap()

        val inserted = mutableListOf<WordEntity>()
        var updatedCount = 0
        var skipped = 0

        for (candidate in candidates) {
            val key = candidate.germanWord.trim().lowercase()
            if (key.isEmpty()) {
                skipped++
                continue
            }

            val existing = existingByKey[key]
            if (existing == null) {
                val id = wordDao.insert(candidate)
                val saved = candidate.copy(id = id)
                existingByKey[key] = saved
                inserted.add(saved)
            } else if (updateExisting) {
                val queryChanged = candidate.imageSearchQuery.trim() != existing.imageSearchQuery.trim()
                val hasLocalPhoto = !existing.customImagePath.isNullOrBlank()
                val restoredLocalPhoto = if (!hasLocalPhoto && !candidate.customImagePath.isNullOrBlank()) {
                    candidate.customImagePath
                } else {
                    existing.customImagePath
                }
                val hasAnyLocalPhoto = !restoredLocalPhoto.isNullOrBlank()
                val nextDisableAuto = candidate.disableAutoImage || existing.disableAutoImage
                val nextRemoteUrl = when {
                    hasAnyLocalPhoto -> existing.remoteImageUrl
                    candidate.disableAutoImage -> ""
                    !candidate.remoteImageUrl.isNullOrBlank() -> candidate.remoteImageUrl
                    queryChanged && !nextDisableAuto -> null
                    else -> existing.remoteImageUrl
                }

                // Merge card content and restore SRS progress / favorites if the backup has more progress
                val takeBackupProgress = candidate.reviewCount > existing.reviewCount ||
                    candidate.srsLevel > existing.srsLevel
                if (hasLocalPhoto && !candidate.customImagePath.isNullOrBlank() && candidate.customImagePath != existing.customImagePath) {
                    photoStorageManager.deletePhotoFile(candidate.customImagePath)
                }
                val merged = existing.copy(
                    wordType = candidate.wordType,
                    grammarForm = candidate.grammarForm.ifBlank { existing.grammarForm },
                    russianTranslation = candidate.russianTranslation.ifBlank { existing.russianTranslation },
                    category = candidate.category,
                    processStage = candidate.processStage,
                    termTag = candidate.termTag,
                    difficultyLevel = candidate.difficultyLevel.ifBlank { existing.difficultyLevel },
                    exampleDe = candidate.exampleDe.ifBlank { existing.exampleDe },
                    exampleRu = candidate.exampleRu.ifBlank { existing.exampleRu },
                    workshopTerm = candidate.workshopTerm.ifBlank { existing.workshopTerm },
                    breakdown = candidate.breakdown.ifBlank { existing.breakdown },
                    imageSearchQuery = candidate.imageSearchQuery.ifBlank { existing.imageSearchQuery },
                    customImagePath = restoredLocalPhoto,
                    remoteImageUrl = nextRemoteUrl,
                    disableAutoImage = nextDisableAuto,
                    srsLevel = if (takeBackupProgress) candidate.srsLevel else existing.srsLevel,
                    nextReviewAt = if (takeBackupProgress) candidate.nextReviewAt else existing.nextReviewAt,
                    lastReviewedAt = if (takeBackupProgress) candidate.lastReviewedAt else existing.lastReviewedAt,
                    reviewCount = if (takeBackupProgress) candidate.reviewCount else existing.reviewCount,
                    isFavorite = existing.isFavorite || candidate.isFavorite,
                    hasMistake = if (takeBackupProgress) candidate.hasMistake else existing.hasMistake
                )
                wordDao.update(merged)
                existingByKey[key] = merged
                if (nextRemoteUrl == null) {
                    synchronized(attemptedInSession) {
                        attemptedInSession.remove(existing.id)
                    }
                }
                updatedCount++
            } else {
                // Clean up any photo extracted for a skipped duplicate so it is not orphaned on disk
                if (!candidate.customImagePath.isNullOrBlank() && candidate.customImagePath != existing.customImagePath) {
                    photoStorageManager.deletePhotoFile(candidate.customImagePath)
                }
                skipped++
            }
        }

        return JsonImportSummary(
            importedCount = inserted.size,
            updatedCount = updatedCount,
            skippedDuplicates = skipped,
            importedWords = inserted,
            restoredPhotosCount = restoredPhotosCount
        )
    }

    suspend fun recordSprintStreak(streak: Int) {
        prefsStore.recordSprintStreak(streak)
    }

    suspend fun setFlashcardGermanFirst(germanFirst: Boolean) {
        prefsStore.setFlashcardGermanFirst(germanFirst)
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        prefsStore.setThemeMode(mode)
    }

    suspend fun setSessionLimit(limit: SessionLimit) {
        prefsStore.setSessionLimit(limit)
    }

    /**
     * Collects all existing verb / action cards from the local dictionary offline into a dedicated
     * dynamic section ("Все глаголы для наружной рекламы"), creating it if needed or updating links.
     */
    suspend fun syncOfflineVerbsSection(): SectionSaveResult {
        val all = wordDao.getAllWordsOnce()
        val verbWords = all.filter {
            it.parsedType == WordType.VERB || it.parsedTermTag == TermTag.ACTION
        }
        val existingSections = customSectionDao.getAllSectionsOnce()
        val existingVerbsSection = existingSections.firstOrNull {
            it.iconKey == "verbs" || it.titleRu.contains("глагол", ignoreCase = true)
        }
        val sectionId = existingVerbsSection?.id ?: customSectionDao.insertSection(
            CustomSectionEntity(
                titleRu = "Все глаголы для наружной рекламы",
                subtitleDe = "Alle Verben der Werbetechnik",
                descriptionRu = "Производственные глаголы и действия от замера фасада до монтажа и сдачи объекта.",
                iconKey = "verbs",
                accentHex = "#00897B",
                sourceTopic = "Все глаголы для наружной рекламы",
                isAiGenerated = false
            )
        )
        val sectionTitle = existingVerbsSection?.titleRu ?: "Все глаголы для наружной рекламы"
        if (verbWords.isNotEmpty()) {
            customSectionDao.insertCrossRefs(
                verbWords.map { SectionWordCrossRef(sectionId = sectionId, wordId = it.id) }
            )
        }
        return SectionSaveResult(
            sectionId = sectionId,
            sectionTitleRu = sectionTitle,
            addedNewWordsCount = 0,
            linkedExistingWordsCount = verbWords.size,
            newWords = emptyList()
        )
    }

    /**
     * Saves user-approved AI-generated cards into a new or existing dynamic section.
     * Deduplicates by German term so existing cards & SRS progress are never overwritten.
     */
    suspend fun saveApprovedSectionCards(
        existingSectionId: Long?,
        sectionTitleRu: String,
        sectionSubtitleDe: String,
        sectionDescriptionRu: String,
        iconKey: String,
        accentHex: String,
        sourceTopic: String,
        isAiGenerated: Boolean,
        approvedCards: List<AiGeneratedCard>,
        extraExistingWordIdsToLink: Collection<Long> = emptyList()
    ): SectionSaveResult {
        val existingWordsByKey = wordDao.getAllWordsOnce()
            .associateBy { it.germanWord.trim().lowercase() }
            .toMutableMap()

        val targetSection = existingSectionId?.let { customSectionDao.getSectionById(it) }
        val resolvedSectionId = targetSection?.id ?: customSectionDao.insertSection(
            CustomSectionEntity(
                titleRu = sectionTitleRu.trim().ifBlank { "Новый раздел ИИ" },
                subtitleDe = sectionSubtitleDe.trim(),
                descriptionRu = sectionDescriptionRu.trim(),
                iconKey = iconKey.trim().ifBlank { "spark" },
                accentHex = accentHex.trim().ifBlank { "#1E88E5" },
                sourceTopic = sourceTopic.trim(),
                isAiGenerated = isAiGenerated
            )
        )
        val resolvedTitle = targetSection?.titleRu ?: sectionTitleRu.trim().ifBlank { "Новый раздел ИИ" }

        val newlyInserted = mutableListOf<WordEntity>()
        val linkedExistingIds = mutableSetOf<Long>()
        linkedExistingIds.addAll(extraExistingWordIdsToLink)

        for (card in approvedCards) {
            val cleanedGerman = stripRedundantArticle(card.word.trim(), card.wordType)
            val key = cleanedGerman.lowercase()
            if (key.isEmpty()) continue

            val existing = existingWordsByKey[key]
            if (existing != null) {
                linkedExistingIds.add(existing.id)
            } else {
                val saved = addCustomWord(
                    germanWord = cleanedGerman,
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
                    customImagePath = null,
                    remoteImageUrl = null
                )
                existingWordsByKey[key] = saved
                newlyInserted.add(saved)
            }
        }

        val allIdsToLink = (newlyInserted.map { it.id } + linkedExistingIds).distinct()
        if (allIdsToLink.isNotEmpty()) {
            customSectionDao.insertCrossRefs(
                allIdsToLink.map { wordId ->
                    SectionWordCrossRef(sectionId = resolvedSectionId, wordId = wordId)
                }
            )
        }

        return SectionSaveResult(
            sectionId = resolvedSectionId,
            sectionTitleRu = resolvedTitle,
            addedNewWordsCount = newlyInserted.size,
            linkedExistingWordsCount = linkedExistingIds.size,
            newWords = newlyInserted
        )
    }

    suspend fun deleteCustomSection(sectionId: Long) {
        customSectionDao.deleteSectionById(sectionId)
    }

    suspend fun unlinkWordFromSection(sectionId: Long, wordId: Long) {
        customSectionDao.deleteCrossRef(sectionId, wordId)
    }

    /**
     * Applies user-approved AI dictionary audit suggestions to existing cards while strictly
     * preserving all SRS progress, review counts, favorites, mistakes, and attached photos.
     */
    suspend fun applyAuditSuggestions(suggestions: List<AiWordAuditSuggestion>): Int {
        var applied = 0
        for (item in suggestions) {
            if (!item.hasAnyChange) continue
            val current = wordDao.getWordById(item.wordId) ?: continue
            val nextType = item.suggestedWordType ?: current.parsedType
            val nextGerman = item.suggestedGermanWord?.let {
                stripRedundantArticle(it.trim(), nextType)
            }?.ifBlank { current.germanWord } ?: current.germanWord

            val updated = current.copy(
                wordType = nextType.name,
                germanWord = nextGerman,
                grammarForm = item.suggestedGrammarForm?.trim() ?: current.grammarForm,
                russianTranslation = item.suggestedTranslationRu?.trim() ?: current.russianTranslation,
                workshopTerm = item.suggestedWorkshopTerm?.trim() ?: current.workshopTerm,
                exampleDe = item.suggestedExampleDe?.trim() ?: current.exampleDe,
                exampleRu = item.suggestedExampleRu?.trim() ?: current.exampleRu
            )
            if (updated != current) {
                wordDao.update(updated)
                applied++
            }
        }
        return applied
    }

    private fun stripRedundantArticle(rawWord: String, wordType: WordType): String {
        if (!wordType.hasArticle) return rawWord
        val prefix = "${wordType.article} "
        return if (rawWord.startsWith(prefix, ignoreCase = true)) {
            rawWord.drop(prefix.length).trim()
        } else {
            rawWord
        }
    }
}
