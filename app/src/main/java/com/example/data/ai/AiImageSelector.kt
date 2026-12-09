package com.example.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.model.ProcessStage
import com.example.data.model.WordEntity
import com.example.data.remote.WebPhotoCandidate
import com.example.data.remote.WerbeImageLoaderFactory
import com.example.data.repository.WordRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.Request
import kotlin.math.min
import kotlin.math.roundToInt

data class AiPhotoTermDescriptor(
    val article: String,
    val word: String,
    val translationRu: String,
    val workshopTerm: String,
    val processStage: ProcessStage
) {
    val displayTerm: String
        get() = if (article.isNotBlank()) "$article $word" else word

    companion object {
        fun fromWordEntity(entity: WordEntity): AiPhotoTermDescriptor = AiPhotoTermDescriptor(
            article = if (entity.parsedType.hasArticle) entity.parsedType.article else "",
            word = entity.germanWord,
            translationRu = entity.russianTranslation,
            workshopTerm = entity.workshopTerm,
            processStage = entity.parsedStage
        )
    }
}

data class AiImagePickerRerankResult(
    val bestCandidateIndex: Int?, // 0-based index into passed candidates list, or null if -1
    val bestUrl: String?,
    val reasonRu: String,
    val suggestedQuery: String,
    val source: AiSource,
    val fallbackNoticeRu: String? = null
)

sealed interface AiWordPhotoOutcome {
    data class Selected(
        val selectedUrl: String,
        val reasonRu: String,
        val source: AiSource,
        val usedRetryQuery: String? = null
    ) : AiWordPhotoOutcome

    data class DisabledToIcon(
        val reasonRu: String,
        val source: AiSource
    ) : AiWordPhotoOutcome

    data class Skipped(val reason: String) : AiWordPhotoOutcome

    data class Failed(val error: AiResult.Error) : AiWordPhotoOutcome
}

/**
 * Visual AI Image Reranking service:
 * Downloads up to 6 Wikimedia candidate thumbnails, stitches them into a single numbered
 * 3x2 (768x512 px) collage on Canvas, and asks the Hybrid AiRouter to pick the single most
 * accurate Werbetechnik photo — or reject all and suggest a sharper query.
 */
class AiImageSelector(
    private val context: Context,
    private val aiRouter: AiRouter,
    private val repository: WordRepository
) {
    private val httpClient = WerbeImageLoaderFactory.getOkHttpClient()
    private val imageLoader = WerbeImageLoaderFactory.getImageLoader(context)

    private data class CollageBuildResult(
        val bitmap: Bitmap,
        val slotToCandidateIndex: Map<Int, Int> // 1..6 -> index in candidates list
    )

    /**
     * Single-pass reranking used interactively inside WebPhotoPickerDialog.
     */
    suspend fun rerankCandidatesForPicker(
        term: AiPhotoTermDescriptor,
        candidates: List<WebPhotoCandidate>,
        mode: AiMode,
        apiKey: String,
        modelId: String
    ): AiResult<AiImagePickerRerankResult> = withContext(Dispatchers.IO) {
        val limited = candidates.take(6)
        if (limited.isEmpty()) {
            return@withContext AiResult.Error(
                kind = GeminiErrorKind.PARSE_ERROR,
                userMessage = "Нет загруженных фото-кандидатов для оценки ИИ."
            )
        }

        val collage = buildNumberedCollageBitmap(limited.map { it.thumbnailUrl })
            ?: return@withContext AiResult.Error(
                kind = GeminiErrorKind.NO_INTERNET,
                userMessage = "Не удалось загрузить миниатюры для коллажа. Проверьте подключение к сети."
            )

        try {
            val prompt = buildRerankPrompt(term, collage.slotToCandidateIndex.size)
            when (
                val res = aiRouter.selectBestImageFromCollage(
                    mode = mode,
                    apiKey = apiKey,
                    modelId = modelId,
                    collageBitmap = collage.bitmap,
                    prompt = prompt
                )
            ) {
                is AiResult.Error -> res
                is AiResult.Success -> {
                    val choice = res.data
                    val mappedIdx = if (choice.bestIndex in 1..6) {
                        collage.slotToCandidateIndex[choice.bestIndex]
                    } else null
                    val winnerUrl = mappedIdx?.let { limited.getOrNull(it)?.thumbnailUrl }
                    AiResult.Success(
                        data = AiImagePickerRerankResult(
                            bestCandidateIndex = mappedIdx,
                            bestUrl = winnerUrl,
                            reasonRu = choice.reasonRu.ifBlank {
                                if (mappedIdx != null) "Точное совпадение по теме" else "Подходящего фото нет"
                            },
                            suggestedQuery = choice.suggestedQuery,
                            source = res.source,
                            fallbackNoticeRu = res.fallbackNoticeRu
                        ),
                        source = res.source,
                        latencyMs = res.latencyMs,
                        fallbackNoticeRu = res.fallbackNoticeRu,
                        resolvedModelId = res.resolvedModelId
                    )
                }
            }
        } finally {
            collage.bitmap.recycle()
        }
    }

    /**
     * Full automatic 2-pass reranking for a saved WordEntity (used on WordDetailScreen
     * and in Settings batch processing):
     * - Pass 1: Wikimedia candidates for word's query -> 3x2 collage -> AI choice
     * - Pass 2 (only if bestIndex == -1 and suggestedQuery != ""): 1 retry search + AI choice
     * - Persists winner URL (and preloads into Coil disk cache) + aiImageChecked = true,
     *   or sets disableAutoImage = true + aiImageChecked = true so clean vector icon shows.
     */
    suspend fun selectAndSaveBestPhotoForWord(
        word: WordEntity,
        mode: AiMode,
        apiKey: String,
        modelId: String
    ): AiWordPhotoOutcome = withContext(Dispatchers.IO) {
        val freshWord = repository.getWordById(word.id) ?: word
        if (!freshWord.customImagePath.isNullOrBlank()) {
            return@withContext AiWordPhotoOutcome.Skipped("У карточки уже есть фото пользователя")
        }
        if (freshWord.disableAutoImage) {
            return@withContext AiWordPhotoOutcome.Skipped("Автоподбор фото отключён для этой карточки")
        }

        val descriptor = AiPhotoTermDescriptor.fromWordEntity(freshWord)

        // PASS 1
        val pass1Candidates = repository.fetchPhotoCandidatesForAi(freshWord, queryOverride = null, limit = 6)
        if (pass1Candidates.isEmpty()) {
            // No network or nothing found; do not permanently disable if offline — check cleanly
            return@withContext AiWordPhotoOutcome.Failed(
                AiResult.Error(
                    kind = GeminiErrorKind.NO_INTERNET,
                    userMessage = "Не удалось получить кандидатов из Wikimedia. Проверьте сеть."
                )
            )
        }

        val pass1Result = evaluateCandidates(descriptor, pass1Candidates, mode, apiKey, modelId)
        val pass1Success = when (pass1Result) {
            is AiResult.Error -> return@withContext AiWordPhotoOutcome.Failed(pass1Result)
            is AiResult.Success -> pass1Result
        }

        val pass1WinnerUrl = pass1Success.data.bestUrl
        if (!pass1WinnerUrl.isNullOrBlank()) {
            warmCoilDiskCache(pass1WinnerUrl)
            repository.applyAiImageSelection(
                wordId = freshWord.id,
                selectedRemoteUrl = pass1WinnerUrl,
                disableAutoImage = false
            )
            return@withContext AiWordPhotoOutcome.Selected(
                selectedUrl = pass1WinnerUrl,
                reasonRu = pass1Success.data.reasonRu,
                source = pass1Success.source,
                usedRetryQuery = null
            )
        }

        // PASS 2: Exactly ONE retry search using AI's suggestedQuery
        val retryQuery = pass1Success.data.suggestedQuery.trim()
        if (retryQuery.isNotBlank() && !retryQuery.equals(freshWord.effectivePhotoQuery, ignoreCase = true)) {
            val pass2Candidates = repository.fetchPhotoCandidatesForAi(
                word = freshWord,
                queryOverride = retryQuery,
                limit = 6
            )
            if (pass2Candidates.isNotEmpty()) {
                val pass2Result = evaluateCandidates(descriptor, pass2Candidates, mode, apiKey, modelId)
                when (pass2Result) {
                    is AiResult.Error -> return@withContext AiWordPhotoOutcome.Failed(pass2Result)
                    is AiResult.Success -> {
                        val pass2WinnerUrl = pass2Result.data.bestUrl
                        if (!pass2WinnerUrl.isNullOrBlank()) {
                            warmCoilDiskCache(pass2WinnerUrl)
                            repository.applyAiImageSelection(
                                wordId = freshWord.id,
                                selectedRemoteUrl = pass2WinnerUrl,
                                disableAutoImage = false,
                                suggestedQuery = retryQuery
                            )
                            return@withContext AiWordPhotoOutcome.Selected(
                                selectedUrl = pass2WinnerUrl,
                                reasonRu = pass2Result.data.reasonRu,
                                source = pass2Result.source,
                                usedRetryQuery = retryQuery
                            )
                        } else {
                            repository.applyAiImageSelection(
                                wordId = freshWord.id,
                                selectedRemoteUrl = "",
                                disableAutoImage = true
                            )
                            return@withContext AiWordPhotoOutcome.DisabledToIcon(
                                reasonRu = pass2Result.data.reasonRu.ifBlank { "Точных фото в Wikimedia не найдено" },
                                source = pass2Result.source
                            )
                        }
                    }
                }
            }
        }

        // No matching image found -> cleanly disable auto-image so vector icon is displayed
        repository.applyAiImageSelection(
            wordId = freshWord.id,
            selectedRemoteUrl = "",
            disableAutoImage = true
        )
        AiWordPhotoOutcome.DisabledToIcon(
            reasonRu = pass1Success.data.reasonRu.ifBlank { "Подходящего фото в Wikimedia не найдено" },
            source = pass1Success.source
        )
    }

    private suspend fun evaluateCandidates(
        term: AiPhotoTermDescriptor,
        candidates: List<WebPhotoCandidate>,
        mode: AiMode,
        apiKey: String,
        modelId: String
    ): AiResult<AiImagePickerRerankResult> {
        return rerankCandidatesForPicker(
            term = term,
            candidates = candidates,
            mode = mode,
            apiKey = apiKey,
            modelId = modelId
        )
    }

    private fun buildRerankPrompt(term: AiPhotoTermDescriptor, slotCount: Int): String {
        val workshopPart = if (term.workshopTerm.isNotBlank()) {
            ", в цеху: \"${term.workshopTerm}\""
        } else {
            ""
        }
        return buildString {
            append("Ты эксперт по немецкой наружной рекламе (Werbetechnik / Schilder- und Lichtreklamehersteller). ")
            append("На коллаже 1..$slotCount показаны фото-кандидаты для термина \"${term.displayTerm}\" ")
            append("(перевод: \"${term.translationRu}\"$workshopPart, этап: \"${term.processStage.titleRu} / ${term.processStage.subtitleDe}\"). ")
            append("Выбери номер ОДНОГО фото (от 1 до $slotCount), которое максимально точно и буквально показывает этот предмет, материал или конструкцию в наружной рекламе/мастерской. ")
            append("Жёстко отклоняй исторические гравюры, картины, военную технику, садоводство, случайные здания и абстрактные картинки. ")
            append("Если ни одно фото не подходит точно — верни bestIndex = -1 и предложи более точный короткий поисковый запрос на английском или немецком (suggestedQuery) для Wikimedia Commons. ")
            append("Формат JSON: {\"bestIndex\": 1..$slotCount или -1, \"reasonRu\": \"коротко 3-6 слов\", \"suggestedQuery\": \"опционально, если -1\"}.")
        }
    }

    /**
     * Downloads up to 6 candidate thumbnails (~256px) in parallel and stitches them onto a
     * 768x512 px 3x2 Canvas collage with crisp numbered badges 1..6 in the top-left of each cell.
     */
    private suspend fun buildNumberedCollageBitmap(urls: List<String>): CollageBuildResult? =
        withContext(Dispatchers.IO) {
            val downloaded: List<Pair<Int, Bitmap?>> = coroutineScope {
                urls.take(6).mapIndexed { originalIndex, url ->
                    async(Dispatchers.IO) {
                        originalIndex to downloadAndCropTile(url, TILE_SIZE_PX)
                    }
                }.awaitAll()
            }

            val validTiles = downloaded.mapNotNull { (origIdx, bmp) ->
                if (bmp != null) origIdx to bmp else null
            }
            if (validTiles.isEmpty()) return@withContext null

            val collage = Bitmap.createBitmap(COLLAGE_WIDTH_PX, COLLAGE_HEIGHT_PX, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(collage)
            canvas.drawColor(Color.rgb(24, 27, 34))

            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(46, 51, 62)
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(235, 14, 16, 20)
                style = Paint.Style.FILL
            }
            val badgeStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 28f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }

            val slotMap = mutableMapOf<Int, Int>()
            try {
                validTiles.forEachIndexed { slotIdx, (origCandidateIdx, tileBitmap) ->
                    val slotNumber = slotIdx + 1
                    slotMap[slotNumber] = origCandidateIdx

                    val col = slotIdx % GRID_COLS
                    val row = slotIdx / GRID_COLS
                    val left = col * TILE_SIZE_PX
                    val top = row * TILE_SIZE_PX
                    val destRect = Rect(left, top, left + TILE_SIZE_PX, top + TILE_SIZE_PX)

                    canvas.drawBitmap(tileBitmap, null, destRect, null)
                    canvas.drawRect(destRect, borderPaint)

                    // Crisp numbered badge in top-left corner of cell
                    val cx = left + 30f
                    val cy = top + 30f
                    val radius = 21f
                    canvas.drawCircle(cx, cy, radius, badgeBgPaint)
                    canvas.drawCircle(cx, cy, radius, badgeStrokePaint)

                    val textY = cy - (badgeTextPaint.descent() + badgeTextPaint.ascent()) / 2f
                    canvas.drawText(slotNumber.toString(), cx, textY, badgeTextPaint)
                }
            } finally {
                validTiles.forEach { (_, bmp) -> bmp.recycle() }
            }

            CollageBuildResult(bitmap = collage, slotToCandidateIndex = slotMap)
        }

    private fun downloadAndCropTile(url: String, targetSizePx: Int): Bitmap? {
        return runCatching {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", WerbeImageLoaderFactory.USER_AGENT)
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@runCatching null
                val bytes = response.body?.bytes() ?: return@runCatching null
                if (bytes.isEmpty()) return@runCatching null

                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null

                var sample = 1
                val minSide = min(bounds.outWidth, bounds.outHeight)
                while (minSide / (sample * 2) >= targetSizePx) {
                    sample *= 2
                }

                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
                    ?: return@runCatching null

                // Center-crop square and scale to targetSizePx x targetSizePx
                val side = min(decoded.width, decoded.height)
                val cropX = ((decoded.width - side) / 2f).roundToInt().coerceAtLeast(0)
                val cropY = ((decoded.height - side) / 2f).roundToInt().coerceAtLeast(0)
                val squared = Bitmap.createBitmap(decoded, cropX, cropY, side, side)
                if (squared !== decoded) decoded.recycle()

                if (squared.width == targetSizePx && squared.height == targetSizePx) {
                    squared
                } else {
                    Bitmap.createScaledBitmap(squared, targetSizePx, targetSizePx, true).also {
                        if (it !== squared) squared.recycle()
                    }
                }
            }
        }.getOrNull()
    }

    /**
     * Warms Coil's persistent offline disk cache immediately after AI picks a winning URL.
     */
    private suspend fun warmCoilDiskCache(url: String) {
        runCatching {
            val req = ImageRequest.Builder(context)
                .data(url)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build()
            imageLoader.execute(req)
        }
    }

    companion object {
        private const val GRID_COLS = 3
        private const val GRID_ROWS = 2
        private const val TILE_SIZE_PX = 256
        private const val COLLAGE_WIDTH_PX = GRID_COLS * TILE_SIZE_PX // 768 px
        private const val COLLAGE_HEIGHT_PX = GRID_ROWS * TILE_SIZE_PX // 512 px
    }
}
