package com.example.data.local

import android.content.Context
import android.net.Uri
import com.example.data.model.DifficultyLevel
import com.example.data.model.ProcessStage
import com.example.data.model.TermTag
import com.example.data.model.WordCategory
import com.example.data.model.WordEntity
import com.example.data.model.WordType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class JsonImportSummary(
    val importedCount: Int,
    val updatedCount: Int = 0,
    val skippedDuplicates: Int,
    val importedWords: List<WordEntity>,
    val restoredPhotosCount: Int = 0
)

data class ZipExportSummary(
    val wordsCount: Int,
    val photosCount: Int
)

data class ZipImportParsed(
    val words: List<WordEntity>,
    val restoredPhotosCount: Int
)

class WordBackupManager(private val context: Context) {

    suspend fun exportWordsToUri(uri: Uri, words: List<WordEntity>): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject().apply {
                put("app", "WerbeDeutsch B1")
                put("schemaVersion", 2)
                put("exportedAt", System.currentTimeMillis())
                val array = JSONArray()
                words.forEach { w ->
                    array.put(
                        JSONObject().apply {
                            put("processStage", w.processStage)
                            put("wordType", w.parsedTermTag.titleRu)
                            put("termTag", w.termTag)
                            put("difficultyLevel", w.difficultyLevel)
                            put("article", if (w.parsedType.hasArticle) w.parsedType.article else w.parsedType.name.lowercase())
                            put("word", w.germanWord)
                            put("pluralOrPerfekt", w.grammarForm)
                            put("translationRu", w.russianTranslation)
                            put("workshopTerm", w.workshopTerm)
                            put("breakdown", w.breakdown)
                            put("exampleDe", w.exampleDe)
                            put("exampleRu", w.exampleRu)
                            put("imageSearchQuery", w.imageSearchQuery)
                            put("schematicKey", w.schematicKey)
                            put("remoteImageUrl", w.remoteImageUrl ?: JSONObject.NULL)
                            put("disableAutoImage", w.disableAutoImage)
                            put("isFavorite", w.isFavorite)
                            put("hasMistake", w.hasMistake)
                            put("level", w.srsLevel)
                            put("nextReviewDate", w.nextReviewAt)
                            put("lastReviewedAt", w.lastReviewedAt)
                            put("reviewCount", w.reviewCount)
                        }
                    )
                }
                put("words", array)
            }

            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(root.toString(2).toByteArray(Charsets.UTF_8))
            } ?: error("Не удалось открыть файл для записи")

            words.size
        }
    }

    /**
     * Exports the full dictionary JSON AND all custom offline workshop photos into a single .zip archive.
     */
    suspend fun exportZipBackupToUri(uri: Uri, words: List<WordEntity>): Result<ZipExportSummary> =
        withContext(Dispatchers.IO) {
            runCatching {
                val photoEntries = mutableListOf<Pair<String, File>>()
                val root = JSONObject().apply {
                    put("app", "WerbeDeutsch B1")
                    put("schemaVersion", 3)
                    put("exportedAt", System.currentTimeMillis())
                    val array = JSONArray()
                    words.forEachIndexed { idx, w ->
                        var archivePhotoName: String? = null
                        val localPath = w.customImagePath
                        if (!localPath.isNullOrBlank()) {
                            val file = File(localPath)
                            if (file.exists() && file.isFile && file.length() in 1L..15_000_000L) {
                                val ext = file.extension.lowercase()
                                    .takeIf { it in setOf("jpg", "jpeg", "png", "webp") }
                                    ?: "jpg"
                                val entryName = "photo_${idx + 1}_${w.id}.$ext"
                                photoEntries.add(entryName to file)
                                archivePhotoName = entryName
                            }
                        }

                        array.put(
                            JSONObject().apply {
                                put("processStage", w.processStage)
                                put("wordType", w.parsedTermTag.titleRu)
                                put("termTag", w.termTag)
                                put("difficultyLevel", w.difficultyLevel)
                                put("article", if (w.parsedType.hasArticle) w.parsedType.article else w.parsedType.name.lowercase())
                                put("word", w.germanWord)
                                put("pluralOrPerfekt", w.grammarForm)
                                put("translationRu", w.russianTranslation)
                                put("workshopTerm", w.workshopTerm)
                                put("breakdown", w.breakdown)
                                put("exampleDe", w.exampleDe)
                                put("exampleRu", w.exampleRu)
                                put("imageSearchQuery", w.imageSearchQuery)
                                put("schematicKey", w.schematicKey)
                                put("customImageFileName", archivePhotoName ?: JSONObject.NULL)
                                put("remoteImageUrl", w.remoteImageUrl ?: JSONObject.NULL)
                                put("disableAutoImage", w.disableAutoImage)
                                put("isFavorite", w.isFavorite)
                                put("hasMistake", w.hasMistake)
                                put("level", w.srsLevel)
                                put("nextReviewDate", w.nextReviewAt)
                                put("lastReviewedAt", w.lastReviewedAt)
                                put("reviewCount", w.reviewCount)
                            }
                        )
                    }
                    put("words", array)
                }

                val outStream = context.contentResolver.openOutputStream(uri)
                    ?: error("Не удалось открыть ZIP-файл для записи")
                ZipOutputStream(outStream).use { zos ->
                    zos.putNextEntry(ZipEntry("words.json"))
                    zos.write(root.toString(2).toByteArray(Charsets.UTF_8))
                    zos.closeEntry()

                    photoEntries.forEach { (entryName, file) ->
                        zos.putNextEntry(ZipEntry("photos/$entryName"))
                        file.inputStream().use { input ->
                            input.copyTo(zos)
                        }
                        zos.closeEntry()
                    }
                }

                ZipExportSummary(
                    wordsCount = words.size,
                    photosCount = photoEntries.size
                )
            }
        }

    /**
     * Imports a .zip backup containing words.json and optional photos/ entries.
     * Enforces strict entry-name sanitization and size limits to prevent Zip Slip / memory exhaustion.
     */
    suspend fun importZipBackupFromUri(
        uri: Uri,
        photoStorageManager: PhotoStorageManager
    ): Result<ZipImportParsed> = withContext(Dispatchers.IO) {
        val restoredPathByFileName = mutableMapOf<String, String>()
        val result = runCatching {
            var jsonText: String? = null
            var entryCount = 0
            var cumulativeBytes = 0L
            val maxEntries = 2_000
            val maxCumulativeBytes = 200_000_000L

            val inStream = context.contentResolver.openInputStream(uri)
                ?: error("Не удалось открыть ZIP-файл")
            ZipInputStream(inStream).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    entryCount++
                    if (entryCount > maxEntries) error("В архиве слишком много файлов")
                    val rawName = entry.name.replace('\\', '/')
                    if (!entry.isDirectory && !rawName.contains("..")) {
                        when {
                            rawName.equals("words.json", ignoreCase = true) ||
                                rawName.endsWith("/words.json", ignoreCase = true) -> {
                                val bytes = readBoundedBytes(zis, maxBytes = 12_000_000)
                                cumulativeBytes += bytes.size
                                if (cumulativeBytes > maxCumulativeBytes) error("Общий размер архива превышает лимит")
                                jsonText = bytes.toString(Charsets.UTF_8)
                            }
                            rawName.startsWith("photos/") -> {
                                val simpleName = rawName.substringAfterLast('/')
                                if (simpleName.isNotBlank() && simpleName.length <= 120) {
                                    val bytes = readBoundedBytes(zis, maxBytes = 10_000_000)
                                    cumulativeBytes += bytes.size
                                    if (cumulativeBytes > maxCumulativeBytes) error("Общий размер архива превышает лимит")
                                    val ext = simpleName.substringAfterLast('.', "jpg")
                                    val savedPath = photoStorageManager.persistImageFromBytes(bytes, ext)
                                    if (savedPath != null) {
                                        restoredPathByFileName[simpleName] = savedPath
                                    }
                                }
                            }
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }

            val rawJson = jsonText ?: error("В ZIP-архиве не найден файл words.json")
            val words = parseWordsFromJsonStringSync(rawJson, restoredPathByFileName)
            val usedPaths = words.mapNotNull { it.customImagePath }.toSet()
            // Clean up any extracted photos that were not referenced by words.json
            restoredPathByFileName.values.forEach { path ->
                if (path !in usedPaths) {
                    photoStorageManager.deletePhotoFile(path)
                }
            }
            ZipImportParsed(
                words = words,
                restoredPhotosCount = usedPaths.size
            )
        }
        if (result.isFailure) {
            restoredPathByFileName.values.forEach { path ->
                photoStorageManager.deletePhotoFile(path)
            }
        }
        result
    }

    private fun readBoundedBytes(input: java.io.InputStream, maxBytes: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0
        while (true) {
            val read = input.read(buf)
            if (read <= 0) break
            total += read
            if (total > maxBytes) error("Файл в архиве слишком большой")
            out.write(buf, 0, read)
        }
        return out.toByteArray()
    }

    suspend fun parseWordsFromUri(uri: Uri): Result<List<WordEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            val text = context.contentResolver.openInputStream(uri)?.use { input ->
                readBoundedBytes(input, maxBytes = 20_000_000).toString(Charsets.UTF_8)
            } ?: error("Не удалось прочитать файл")
            parseWordsFromJsonStringSync(text)
        }
    }

    suspend fun parseWordsFromText(rawJson: String): Result<List<WordEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            parseWordsFromJsonStringSync(rawJson)
        }
    }

    private fun parseWordsFromJsonStringSync(
        rawText: String,
        restoredPhotosByFileName: Map<String, String> = emptyMap()
    ): List<WordEntity> {
        val cleaned = rawText
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        if (cleaned.isEmpty()) {
            error("Пустой JSON")
        }

        val array = if (cleaned.startsWith("[")) {
            JSONArray(cleaned)
        } else {
            val obj = JSONObject(cleaned)
            obj.optJSONArray("words") ?: error("В JSON не найден массив слов")
        }

        val parsed = mutableListOf<WordEntity>()
        val now = System.currentTimeMillis()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue

            // Support BOTH new schema ("word", "translationRu", "pluralOrPerfekt", "article", "wordType"=tag)
            // AND legacy v1 schema ("germanWord", "russianTranslation", "grammarForm", "wordType"=article)
            val rawWord = item.optString("word", "").ifBlank { item.optString("germanWord", "") }.trim()
            val russian = item.optString("translationRu", "").ifBlank { item.optString("russianTranslation", "") }.trim()
            if (rawWord.isEmpty() || russian.isEmpty()) continue

            val hasArticleField = item.has("article") && !item.isNull("article")
            val grammarArticle = if (hasArticleField) {
                WordType.fromStorage(item.optString("article", "verb"))
            } else {
                WordType.fromStorage(item.optString("wordType", "verb"))
            }

            // Strip accidental leading article if user pasted "die Folie" in "word"
            val cleanedWord = if (grammarArticle.hasArticle &&
                rawWord.startsWith("${grammarArticle.article} ", ignoreCase = true)
            ) {
                rawWord.drop(grammarArticle.article.length + 1).trim()
            } else {
                rawWord
            }

            val stage = ProcessStage.fromFlexible(
                if (item.has("processStage")) item.opt("processStage") else null
            )

            val termTag = when {
                item.has("termTag") && !item.isNull("termTag") ->
                    TermTag.fromStorage(item.optString("termTag"))
                hasArticleField && item.has("wordType") ->
                    TermTag.fromStorage(item.optString("wordType"))
                item.has("category") ->
                    TermTag.fromStorage(item.optString("category"))
                grammarArticle == WordType.VERB -> TermTag.ACTION
                grammarArticle == WordType.PHRASE -> TermTag.PRACTICE
                else -> TermTag.MATERIAL
            }

            val pluralOrPerfekt = item.optString("pluralOrPerfekt", "")
                .ifBlank { item.optString("grammarForm", "") }
                .trim()

            val imageSearchQuery = item.optString("imageSearchQuery", "").trim()
            val rawRemote = if (item.isNull("remoteImageUrl")) null else item.optString("remoteImageUrl", "").takeIf { it.isNotBlank() }
            val archivePhotoFileName = if (item.isNull("customImageFileName")) {
                null
            } else {
                item.optString("customImageFileName", "").trim().takeIf { it.isNotBlank() }
            }
            val restoredLocalPath = archivePhotoFileName?.let { restoredPhotosByFileName[it] }

            val srsLevel = when {
                item.has("level") -> item.optInt("level", 0)
                else -> item.optInt("srsLevel", 0)
            }.coerceIn(0, 4)

            val nextReviewAt = when {
                item.has("nextReviewDate") -> item.optLong("nextReviewDate", 0L)
                else -> item.optLong("nextReviewAt", 0L)
            }

            val legacyCategory = WordCategory.fromTermTag(termTag)
            val schematic = item.optString("schematicKey", "")
                .ifBlank { "custom_${legacyCategory.name.lowercase()}" }

            parsed.add(
                WordEntity(
                    germanWord = cleanedWord,
                    wordType = grammarArticle.name,
                    grammarForm = pluralOrPerfekt,
                    russianTranslation = russian,
                    category = legacyCategory.name,
                    processStage = stage.stageNumber,
                    termTag = termTag.name,
                    difficultyLevel = DifficultyLevel.fromStorage(item.optString("difficultyLevel", "")).name,
                    exampleDe = item.optString("exampleDe", "").trim(),
                    exampleRu = item.optString("exampleRu", "").trim(),
                    workshopTerm = item.optString("workshopTerm", "").trim(),
                    breakdown = item.optString("breakdown", "").trim(),
                    imageSearchQuery = imageSearchQuery,
                    schematicKey = schematic,
                    customImagePath = restoredLocalPath,
                    remoteImageUrl = rawRemote,
                    disableAutoImage = item.optBoolean("disableAutoImage", false),
                    isFavorite = item.optBoolean("isFavorite", false),
                    hasMistake = item.optBoolean("hasMistake", false),
                    isBuiltIn = false,
                    srsLevel = srsLevel,
                    nextReviewAt = nextReviewAt,
                    lastReviewedAt = item.optLong("lastReviewedAt", 0L),
                    reviewCount = item.optInt("reviewCount", 0).coerceAtLeast(0),
                    createdAt = now
                )
            )
        }
        return parsed
    }
}
