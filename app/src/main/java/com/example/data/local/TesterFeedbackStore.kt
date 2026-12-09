package com.example.data.local

import android.content.Context
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class TesterFeedbackCategory(
    val labelRu: String,
    val shortChipRu: String
) {
    DESIGN_UX("Дизайн и удобство (UX)", "Дизайн / UX"),
    WORD_ERROR("Ошибка в слове / переводе", "Ошибка слова"),
    AI_MODULE("Работа ИИ-модуля", "ИИ-модуль"),
    NEW_IDEA("Идея раздела / функции", "Идея"),
    GENERAL("Общее впечатление", "Общее");

    companion object {
        fun fromStorage(raw: String?): TesterFeedbackCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: DESIGN_UX
    }
}

data class TesterFeedbackEntry(
    val id: String,
    val createdAtMillis: Long,
    val rating: Int,
    val category: TesterFeedbackCategory,
    val screenContext: String,
    val wordContext: String,
    val comment: String,
    val deviceInfo: String
)

/**
 * Offline-first local JSON journal for early testers and client feedback.
 * Supports quick saving with automatic screen/word context and 1-tap Share report formatting.
 */
class TesterFeedbackStore(context: Context) {
    private val appContext = context.applicationContext
    private val journalFile = File(appContext.filesDir, "tester_feedback_journal.json")
    private val ioMutex = Mutex()

    private val _entries = MutableStateFlow<List<TesterFeedbackEntry>>(emptyList())
    val entries: StateFlow<List<TesterFeedbackEntry>> = _entries.asStateFlow()

    suspend fun loadFromDisk() = withContext(Dispatchers.IO) {
        ioMutex.withLock {
            if (!journalFile.exists()) return@withLock
            val parsed = runCatching {
                val arr = JSONArray(journalFile.readText(Charsets.UTF_8))
                val list = mutableListOf<TesterFeedbackEntry>()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").trim().ifBlank { UUID.randomUUID().toString() }
                    val comment = obj.optString("comment").trim()
                    val rating = obj.optInt("rating", 5).coerceIn(1, 5)
                    list.add(
                        TesterFeedbackEntry(
                            id = id,
                            createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
                            rating = rating,
                            category = TesterFeedbackCategory.fromStorage(obj.optString("category")),
                            screenContext = obj.optString("screenContext").trim(),
                            wordContext = obj.optString("wordContext").trim(),
                            comment = comment,
                            deviceInfo = obj.optString("deviceInfo").trim()
                        )
                    )
                }
                list.sortedByDescending { it.createdAtMillis }
            }.getOrNull()

            if (parsed != null) {
                val existingIds = _entries.value.map { it.id }.toSet()
                val merged = (_entries.value + parsed.filter { it.id !in existingIds })
                    .sortedByDescending { it.createdAtMillis }
                _entries.value = merged
            }
        }
    }

    suspend fun addEntry(
        rating: Int,
        category: TesterFeedbackCategory,
        screenContext: String,
        wordContext: String,
        comment: String
    ): TesterFeedbackEntry = withContext(Dispatchers.IO) {
        ioMutex.withLock {
            val entry = TesterFeedbackEntry(
                id = UUID.randomUUID().toString().take(12),
                createdAtMillis = System.currentTimeMillis(),
                rating = rating.coerceIn(1, 5),
                category = category,
                screenContext = screenContext.trim().ifBlank { "Общий экран" },
                wordContext = wordContext.trim(),
                comment = comment.trim(),
                deviceInfo = buildDeviceInfo()
            )
            val updated = listOf(entry) + _entries.value
            _entries.value = updated
            persist(updated)
            entry
        }
    }

    suspend fun deleteEntry(entryId: String) = withContext(Dispatchers.IO) {
        ioMutex.withLock {
            val updated = _entries.value.filterNot { it.id == entryId }
            _entries.value = updated
            persist(updated)
        }
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        ioMutex.withLock {
            _entries.value = emptyList()
            persist(emptyList())
        }
    }

    fun buildShareReport(
        entriesToShare: List<TesterFeedbackEntry>,
        totalWordsCount: Int,
        customSectionsCount: Int
    ): String {
        val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        val appVersion = runCatching {
            val pkgInfo = appContext.packageManager.getPackageInfo(appContext.packageName, 0)
            pkgInfo.versionName ?: "1.0"
        }.getOrDefault("1.0")

        return buildString {
            appendLine("=== Отчёт тестировщика WerbeDeutsch B1 ===")
            appendLine("Версия: $appVersion | Устройство: ${buildDeviceInfo()}")
            appendLine("Словарь: $totalWordsCount слов | Моих разделов: $customSectionsCount")
            appendLine("Записей в отчёте: ${entriesToShare.size}")
            appendLine()
            entriesToShare.forEachIndexed { idx, item ->
                val safeRating = item.rating.coerceIn(0, 5)
                val stars = "★".repeat(safeRating) + "☆".repeat(5 - safeRating)
                appendLine("${idx + 1}. [$stars] ${item.category.labelRu}")
                appendLine("   Дата: ${dateFormat.format(Date(item.createdAtMillis))}")
                appendLine("   Экран: ${item.screenContext}")
                if (item.wordContext.isNotBlank()) {
                    appendLine("   Слово: ${item.wordContext}")
                }
                if (item.comment.isNotBlank()) {
                    appendLine("   Комментарий: ${item.comment}")
                }
                appendLine()
            }
        }.trim()
    }

    private fun buildDeviceInfo(): String {
        val manufacturer = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() }
        val model = Build.MODEL.orEmpty()
        val sdk = Build.VERSION.SDK_INT
        return "$manufacturer $model (Android API $sdk)".trim()
    }

    private fun persist(list: List<TesterFeedbackEntry>) {
        runCatching {
            val arr = JSONArray()
            list.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("createdAtMillis", item.createdAtMillis)
                        put("rating", item.rating)
                        put("category", item.category.name)
                        put("screenContext", item.screenContext)
                        put("wordContext", item.wordContext)
                        put("comment", item.comment)
                        put("deviceInfo", item.deviceInfo)
                    }
                )
            }
            val tmp = File(journalFile.parentFile, "${journalFile.name}.tmp")
            val payload = arr.toString(2)
            tmp.writeText(payload, Charsets.UTF_8)
            if (!tmp.renameTo(journalFile)) {
                journalFile.writeText(payload, Charsets.UTF_8)
                tmp.delete()
            }
        }
    }
}
