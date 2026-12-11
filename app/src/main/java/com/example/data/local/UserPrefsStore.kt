package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.ai.AiMode
import com.example.data.model.SessionLimit
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class DailyActivityPoint(
    val dayEpoch: Long,
    val shortDayLabelRu: String,
    val count: Int,
    val isToday: Boolean
)

data class DailyStudyProgress(
    val streakDays: Int = 0,
    val reviewedToday: Int = 0,
    val dailyGoal: Int = 15,
    val last7Days: List<DailyActivityPoint> = emptyList()
)

data class ReminderSettings(
    val enabled: Boolean = false,
    val hour: Int = DEFAULT_REMINDER_HOUR,
    val minute: Int = DEFAULT_REMINDER_MINUTE
) {
    val formattedTime: String
        get() = "%02d:%02d".format(hour.coerceIn(0, 23), minute.coerceIn(0, 59))

    companion object {
        const val DEFAULT_REMINDER_HOUR = 19
        const val DEFAULT_REMINDER_MINUTE = 0
    }
}

enum class StreakStatus {
    NO_STREAK,
    ACTIVE_TODAY,
    AT_RISK_TODAY,
    BROKEN
}

data class StreakSnapshot(
    val currentStreak: Int,
    val previousBrokenStreak: Int,
    val lastStudyDay: Long,
    val todayEpochDay: Long,
    val status: StreakStatus,
    val comebackAlreadySent: Boolean
)

private val Context.werbePrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "werbedeutsch_prefs"
)

class UserPrefsStore(private val context: Context) {
    private val keyBestSprintStreak = intPreferencesKey("best_sprint_streak")
    private val keyFlashcardGermanFirst = booleanPreferencesKey("flashcard_german_first")
    private val keyThemeMode = stringPreferencesKey("theme_mode")
    private val keySessionLimit = stringPreferencesKey("session_limit")
    private val keyPhotoHotfixV1Applied = booleanPreferencesKey("photo_hotfix_v1_applied")
    private val keyGeminiApiKey = stringPreferencesKey("gemini_api_key")
    private val keyGeminiModelId = stringPreferencesKey("gemini_model_id")
    private val keyBlockedModels = stringSetPreferencesKey("blocked_gemini_models")
    private val keyAiAutoSpeak = booleanPreferencesKey("ai_auto_speak")
    private val keyAiMode = stringPreferencesKey("ai_mode")
    private val keyDailyStreakDays = intPreferencesKey("daily_streak_days")
    private val keyLastStudyDay = longPreferencesKey("last_study_day")
    private val keyReviewedTodayCount = intPreferencesKey("reviewed_today_count")
    private val keyReviewedTodayDay = longPreferencesKey("reviewed_today_day")
    private val keyDailyGoalWords = intPreferencesKey("daily_goal_words")
    private val keyDailyActivityHistory = stringPreferencesKey("daily_activity_history")
    private val keyReminderEnabled = booleanPreferencesKey("study_reminder_enabled")
    private val keyReminderHour = intPreferencesKey("study_reminder_hour")
    private val keyReminderMinute = intPreferencesKey("study_reminder_minute")
    private val keyNotificationPromptShown = booleanPreferencesKey("notification_prompt_shown_v1")
    private val keyDailyNotifRotationIndex = intPreferencesKey("daily_notif_rotation_index")
    private val keyRiskNotifRotationIndex = intPreferencesKey("risk_notif_rotation_index")
    private val keyComebackNotifRotationIndex = intPreferencesKey("comeback_notif_rotation_index")
    private val keyLastStreakRiskAlertDay = longPreferencesKey("last_streak_risk_alert_day")
    private val keyComebackSentForLastStudyDay = longPreferencesKey("comeback_sent_for_last_study_day")
    private val keyLastComebackCalendarDay = longPreferencesKey("last_comeback_calendar_day")
    private val keyTtsVoiceName = stringPreferencesKey("tts_voice_name")
    private val keyTtsSpeechRate = floatPreferencesKey("tts_speech_rate")

    private fun currentLocalDay(): Long {
        val now = System.currentTimeMillis()
        val offset = TimeZone.getDefault().getOffset(now)
        return TimeUnit.MILLISECONDS.toDays(now + offset)
    }

    val bestSprintStreak: Flow<Int> = context.werbePrefsDataStore.data.map { prefs ->
        prefs[keyBestSprintStreak] ?: 0
    }

    val flashcardGermanFirst: Flow<Boolean> = context.werbePrefsDataStore.data.map { prefs ->
        prefs[keyFlashcardGermanFirst] ?: false
    }

    val themeMode: Flow<ThemeMode> = context.werbePrefsDataStore.data.map { prefs ->
        val stored = prefs[keyThemeMode]
        if (stored == null) ThemeMode.LIGHT else ThemeMode.fromStorage(stored)
    }

    val sessionLimit: Flow<SessionLimit> = context.werbePrefsDataStore.data.map { prefs ->
        SessionLimit.fromStorage(prefs[keySessionLimit])
    }

    val geminiApiKey: Flow<String> = context.werbePrefsDataStore.data.map { prefs ->
        sanitizeApiKey(prefs[keyGeminiApiKey])
    }

    val geminiModelId: Flow<String> = context.werbePrefsDataStore.data.map { prefs ->
        sanitizeModelId(prefs[keyGeminiModelId])
    }

    val blockedModels: Flow<Set<String>> = context.werbePrefsDataStore.data.map { prefs ->
        prefs[keyBlockedModels]
            ?.map { it.trim().removePrefix("models/").lowercase() }
            ?.filter { it.isNotBlank() }
            ?.toSet()
            ?: emptySet()
    }

    val aiAutoSpeak: Flow<Boolean> = context.werbePrefsDataStore.data.map { prefs ->
        prefs[keyAiAutoSpeak] ?: true
    }

    val aiMode: Flow<AiMode> = context.werbePrefsDataStore.data.map { prefs ->
        AiMode.fromStorage(prefs[keyAiMode])
    }

    val dailyStudyProgress: Flow<DailyStudyProgress> = context.werbePrefsDataStore.data.map { prefs ->
        val today = currentLocalDay()
        val lastDay = prefs[keyLastStudyDay] ?: -1L
        val storedStreak = prefs[keyDailyStreakDays] ?: 0
        val effectiveStreak = if (lastDay >= 0L && today - lastDay <= 1L) storedStreak else 0
        val reviewedDay = prefs[keyReviewedTodayDay] ?: -1L
        val effectiveToday = if (reviewedDay == today) (prefs[keyReviewedTodayCount] ?: 0) else 0
        val dailyGoal = (prefs[keyDailyGoalWords] ?: DEFAULT_DAILY_GOAL_WORDS).coerceIn(5, 100)

        val historyMap = parseActivityHistory(prefs[keyDailyActivityHistory]).toMutableMap()
        if (effectiveToday > 0 && (historyMap[today] ?: 0) < effectiveToday) {
            historyMap[today] = effectiveToday
        }
        val last7 = buildLast7Days(today, historyMap)

        DailyStudyProgress(
            streakDays = effectiveStreak,
            reviewedToday = effectiveToday,
            dailyGoal = dailyGoal,
            last7Days = last7
        )
    }

    val reminderSettings: Flow<ReminderSettings> = context.werbePrefsDataStore.data.map { prefs ->
        ReminderSettings(
            enabled = prefs[keyReminderEnabled] ?: false,
            hour = (prefs[keyReminderHour] ?: ReminderSettings.DEFAULT_REMINDER_HOUR).coerceIn(0, 23),
            minute = (prefs[keyReminderMinute] ?: ReminderSettings.DEFAULT_REMINDER_MINUTE).coerceIn(0, 59)
        )
    }

    val notificationPromptShown: Flow<Boolean> = context.werbePrefsDataStore.data.map { prefs ->
        prefs[keyNotificationPromptShown] ?: false
    }

    val streakSnapshot: Flow<StreakSnapshot> = context.werbePrefsDataStore.data.map { prefs ->
        buildStreakSnapshot(prefs)
    }

    private fun buildStreakSnapshot(prefs: Preferences): StreakSnapshot {
        val today = currentLocalDay()
        val lastDay = prefs[keyLastStudyDay] ?: -1L
        val storedStreak = prefs[keyDailyStreakDays] ?: 0
        val comebackForDay = prefs[keyComebackSentForLastStudyDay] ?: -2L
        val status = when {
            lastDay < 0L || storedStreak <= 0 -> StreakStatus.NO_STREAK
            lastDay >= today -> StreakStatus.ACTIVE_TODAY
            lastDay == today - 1L -> StreakStatus.AT_RISK_TODAY
            else -> StreakStatus.BROKEN
        }
        val effectiveStreak = when (status) {
            StreakStatus.ACTIVE_TODAY, StreakStatus.AT_RISK_TODAY -> storedStreak
            StreakStatus.NO_STREAK, StreakStatus.BROKEN -> 0
        }
        val brokenStreak = if (status == StreakStatus.BROKEN) storedStreak else 0
        return StreakSnapshot(
            currentStreak = effectiveStreak,
            previousBrokenStreak = brokenStreak,
            lastStudyDay = lastDay,
            todayEpochDay = today,
            status = status,
            comebackAlreadySent = lastDay >= 0L && comebackForDay == lastDay
        )
    }

    private fun parseActivityHistory(raw: String?): Map<Long, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        val result = mutableMapOf<Long, Int>()
        raw.split(",").forEach { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val day = parts[0].trim().toLongOrNull()
                val count = parts[1].trim().toIntOrNull()
                if (day != null && count != null && count > 0) {
                    result[day] = count
                }
            }
        }
        return result
    }

    private fun serializeActivityHistory(map: Map<Long, Int>, today: Long): String {
        val minDay = today - 13L
        return map.entries
            .filter { it.key >= minDay && it.value > 0 }
            .sortedBy { it.key }
            .joinToString(",") { "${it.key}:${it.value}" }
    }

    private fun buildLast7Days(today: Long, history: Map<Long, Int>): List<DailyActivityPoint> {
        return (6 downTo 0).map { offset ->
            val dayEpoch = today - offset.toLong()
            val cal = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -offset)
            }
            val shortLabel = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> "Пн"
                Calendar.TUESDAY -> "Вт"
                Calendar.WEDNESDAY -> "Ср"
                Calendar.THURSDAY -> "Чт"
                Calendar.FRIDAY -> "Пт"
                Calendar.SATURDAY -> "Сб"
                else -> "Вс"
            }
            DailyActivityPoint(
                dayEpoch = dayEpoch,
                shortDayLabelRu = shortLabel,
                count = history[dayEpoch] ?: 0,
                isToday = offset == 0
            )
        }
    }

    /** Empty string means Auto-select best HD/Neural German voice. */
    val ttsVoiceName: Flow<String> = context.werbePrefsDataStore.data.map { prefs ->
        prefs[keyTtsVoiceName].orEmpty()
    }

    val ttsSpeechRate: Flow<Float> = context.werbePrefsDataStore.data.map { prefs ->
        (prefs[keyTtsSpeechRate] ?: DEFAULT_TTS_SPEECH_RATE).coerceIn(0.65f, 1.25f)
    }

    suspend fun getGeminiApiKeyOnce(): String = geminiApiKey.first()

    suspend fun getGeminiModelIdOnce(): String = geminiModelId.first()

    suspend fun getBlockedModelsOnce(): Set<String> = blockedModels.first()

    suspend fun getAiModeOnce(): AiMode = aiMode.first()

    suspend fun recordSprintStreak(streak: Int) {
        context.werbePrefsDataStore.edit { prefs ->
            val current = prefs[keyBestSprintStreak] ?: 0
            if (streak > current) {
                prefs[keyBestSprintStreak] = streak
            }
        }
    }

    suspend fun recordStudyActivity(countIncrement: Int = 1) {
        val today = currentLocalDay()
        context.werbePrefsDataStore.edit { prefs ->
            val lastDay = prefs[keyLastStudyDay] ?: -1L
            val currentStreak = prefs[keyDailyStreakDays] ?: 0
            val newStreak = when {
                lastDay == today -> currentStreak.coerceAtLeast(1)
                lastDay == today - 1L -> currentStreak + 1
                else -> 1
            }
            prefs[keyDailyStreakDays] = newStreak
            prefs[keyLastStudyDay] = today

            val reviewedDay = prefs[keyReviewedTodayDay] ?: -1L
            val prevCount = if (reviewedDay == today) (prefs[keyReviewedTodayCount] ?: 0) else 0
            val newTodayCount = prevCount + countIncrement.coerceAtLeast(1)
            prefs[keyReviewedTodayCount] = newTodayCount
            prefs[keyReviewedTodayDay] = today

            val historyMap = parseActivityHistory(prefs[keyDailyActivityHistory]).toMutableMap()
            historyMap[today] = newTodayCount
            prefs[keyDailyActivityHistory] = serializeActivityHistory(historyMap, today)
        }
    }

    suspend fun setDailyGoalWords(goal: Int) {
        context.werbePrefsDataStore.edit { prefs ->
            prefs[keyDailyGoalWords] = goal.coerceIn(5, 100)
        }
    }

    suspend fun setReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
        context.werbePrefsDataStore.edit { prefs ->
            prefs[keyReminderEnabled] = enabled
            prefs[keyReminderHour] = hour.coerceIn(0, 23)
            prefs[keyReminderMinute] = minute.coerceIn(0, 59)
        }
    }

    suspend fun markNotificationPromptShown() {
        context.werbePrefsDataStore.edit { prefs ->
            prefs[keyNotificationPromptShown] = true
        }
    }

    suspend fun ensureDefaultReminderEnabledIfUnset(hasPermission: Boolean): ReminderSettings {
        var resolved = ReminderSettings()
        context.werbePrefsDataStore.edit { prefs ->
            if (prefs[keyReminderEnabled] == null && hasPermission) {
                prefs[keyReminderEnabled] = true
                if (prefs[keyReminderHour] == null) {
                    prefs[keyReminderHour] = ReminderSettings.DEFAULT_REMINDER_HOUR
                }
                if (prefs[keyReminderMinute] == null) {
                    prefs[keyReminderMinute] = ReminderSettings.DEFAULT_REMINDER_MINUTE
                }
            }
            resolved = ReminderSettings(
                enabled = prefs[keyReminderEnabled] ?: false,
                hour = (prefs[keyReminderHour] ?: ReminderSettings.DEFAULT_REMINDER_HOUR).coerceIn(0, 23),
                minute = (prefs[keyReminderMinute] ?: ReminderSettings.DEFAULT_REMINDER_MINUTE).coerceIn(0, 59)
            )
        }
        return resolved
    }

    suspend fun getStreakSnapshotOnce(): StreakSnapshot = streakSnapshot.first()

    suspend fun nextDailyNotificationIndex(poolSize: Int): Int {
        if (poolSize <= 1) return 0
        var nextIdx = 0
        context.werbePrefsDataStore.edit { prefs ->
            val prev = prefs[keyDailyNotifRotationIndex] ?: -1
            nextIdx = (prev + 1).mod(poolSize)
            prefs[keyDailyNotifRotationIndex] = nextIdx
        }
        return nextIdx
    }

    suspend fun nextRiskNotificationIndex(poolSize: Int): Int {
        if (poolSize <= 1) return 0
        var nextIdx = 0
        context.werbePrefsDataStore.edit { prefs ->
            val prev = prefs[keyRiskNotifRotationIndex] ?: -1
            nextIdx = (prev + 1).mod(poolSize)
            prefs[keyRiskNotifRotationIndex] = nextIdx
        }
        return nextIdx
    }

    suspend fun nextComebackNotificationIndex(poolSize: Int): Int {
        if (poolSize <= 1) return 0
        var nextIdx = 0
        context.werbePrefsDataStore.edit { prefs ->
            val prev = prefs[keyComebackNotifRotationIndex] ?: -1
            nextIdx = (prev + 1).mod(poolSize)
            prefs[keyComebackNotifRotationIndex] = nextIdx
        }
        return nextIdx
    }

    suspend fun tryClaimStreakRiskAlertForToday(todayEpochDay: Long): Boolean {
        var claimed = false
        context.werbePrefsDataStore.edit { prefs ->
            val lastAlertDay = prefs[keyLastStreakRiskAlertDay] ?: -1L
            if (lastAlertDay != todayEpochDay) {
                prefs[keyLastStreakRiskAlertDay] = todayEpochDay
                claimed = true
            }
        }
        return claimed
    }

    suspend fun tryClaimComebackAlertForBrokenStreak(lastStudyDay: Long, todayEpochDay: Long): Boolean {
        if (lastStudyDay < 0L) return false
        var claimed = false
        context.werbePrefsDataStore.edit { prefs ->
            val alreadyFor = prefs[keyComebackSentForLastStudyDay] ?: -2L
            if (alreadyFor != lastStudyDay) {
                prefs[keyComebackSentForLastStudyDay] = lastStudyDay
                prefs[keyLastComebackCalendarDay] = todayEpochDay
                claimed = true
            }
        }
        return claimed
    }

    suspend fun wasComebackSentToday(todayEpochDay: Long): Boolean {
        return context.werbePrefsDataStore.data.map { prefs ->
            (prefs[keyLastComebackCalendarDay] ?: -1L) == todayEpochDay
        }.first()
    }

    suspend fun setFlashcardGermanFirst(germanFirst: Boolean) {
        context.werbePrefsDataStore.edit { prefs ->
            prefs[keyFlashcardGermanFirst] = germanFirst
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.werbePrefsDataStore.edit { prefs ->
            prefs[keyThemeMode] = mode.name
        }
    }

    suspend fun setSessionLimit(limit: SessionLimit) {
        context.werbePrefsDataStore.edit { prefs ->
            prefs[keySessionLimit] = limit.name
        }
    }

    suspend fun setGeminiApiKey(apiKey: String) {
        val cleaned = sanitizeApiKey(apiKey)
        context.werbePrefsDataStore.edit { prefs ->
            val previous = sanitizeApiKey(prefs[keyGeminiApiKey])
            prefs[keyGeminiApiKey] = cleaned
            // Clear stale 404 model blacklist whenever the API key changes
            if (cleaned != previous) {
                prefs.remove(keyBlockedModels)
            }
        }
    }

    suspend fun setGeminiModelId(modelId: String) {
        val cleaned = sanitizeModelId(modelId)
        context.werbePrefsDataStore.edit { prefs ->
            prefs[keyGeminiModelId] = cleaned
        }
    }

    suspend fun addBlockedModel(modelId: String) {
        val normalized = modelId.trim().removePrefix("models/").lowercase()
        if (normalized.isBlank()) return
        context.werbePrefsDataStore.edit { prefs ->
            val current = prefs[keyBlockedModels]?.toMutableSet() ?: mutableSetOf()
            if (current.add(normalized)) {
                prefs[keyBlockedModels] = current
            }
        }
    }

    suspend fun setAiAutoSpeak(enabled: Boolean) {
        context.werbePrefsDataStore.edit { prefs ->
            prefs[keyAiAutoSpeak] = enabled
        }
    }

    suspend fun setAiMode(mode: AiMode) {
        context.werbePrefsDataStore.edit { prefs ->
            prefs[keyAiMode] = mode.name
        }
    }

    suspend fun setTtsVoiceName(voiceName: String) {
        context.werbePrefsDataStore.edit { prefs ->
            prefs[keyTtsVoiceName] = voiceName.trim()
        }
    }

    suspend fun setTtsSpeechRate(rate: Float) {
        context.werbePrefsDataStore.edit { prefs ->
            prefs[keyTtsSpeechRate] = rate.coerceIn(0.65f, 1.25f)
        }
    }

    suspend fun isPhotoHotfixV1Applied(): Boolean {
        return context.werbePrefsDataStore.data.map { prefs ->
            prefs[keyPhotoHotfixV1Applied] ?: false
        }.first()
    }

    suspend fun markPhotoHotfixV1Applied() {
        context.werbePrefsDataStore.edit { prefs ->
            prefs[keyPhotoHotfixV1Applied] = true
        }
    }

    companion object {
        const val DEFAULT_DAILY_GOAL_WORDS = 15
        const val DEFAULT_TTS_SPEECH_RATE = 0.94f
        const val DEFAULT_GEMINI_MODEL_ID = "gemini-2.5-flash"
        const val PRO_GEMINI_MODEL_ID = "gemini-2.5-pro"
        const val FAST_LITE_GEMINI_MODEL_ID = "gemini-2.5-flash-lite"
        const val STANDARD_FLASH_GEMINI_MODEL_ID = DEFAULT_GEMINI_MODEL_ID
        const val LATEST_FLASH_GEMINI_MODEL_ID = PRO_GEMINI_MODEL_ID

        val PRIORITY_MODEL_IDS: List<String> = listOf(
            DEFAULT_GEMINI_MODEL_ID,
            FAST_LITE_GEMINI_MODEL_ID,
            PRO_GEMINI_MODEL_ID
        )

        private val GEMINI_VERSION_REGEX = Regex("""^gemini-(\d+)(?:\.(\d+))?(?:$|-|\.)""")

        /**
         * Parses the numeric (major, minor) version of a Gemini model ID (e.g.
         * "gemini-2.5-flash" -> (2, 5), "gemini-2.5-pro" -> (2, 5), "gemini-3.8-flash" -> (3, 8)).
         */
        fun extractGeminiVersion(modelId: String): Pair<Int, Int>? {
            val lower = modelId.trim().removePrefix("models/").lowercase()
            val match = GEMINI_VERSION_REGEX.find(lower) ?: return null
            val major = match.groupValues[1].toIntOrNull() ?: return null
            val minor = match.groupValues.getOrNull(2)?.toIntOrNull() ?: 0
            return major to minor
        }

        /**
         * Returns true for retired Gemini 1.0 / 1.5 / 2.0 models or unversioned legacy aliases
         * (e.g. gemini-pro). Accepts Gemini 2.5+ (including gemini-2.5-flash and gemini-2.5-pro) and 3.x+.
         */
        fun isLegacyGeminiModel(modelId: String): Boolean {
            val lower = modelId.trim().removePrefix("models/").lowercase()
            if (lower.isBlank()) return true
            if (!lower.startsWith("gemini-")) return false
            val version = extractGeminiVersion(lower)
            if (version != null) {
                return version.first < 2 || (version.first == 2 && version.second < 5)
            }
            // Unversioned aliases like gemini-pro, gemini-flash-latest, gemini-flash-lite-latest
            return true
        }

        fun isVersionAtLeast(modelId: String, minMajor: Int, minMinor: Int): Boolean {
            val version = extractGeminiVersion(modelId) ?: return false
            return version.first > minMajor || (version.first == minMajor && version.second >= minMinor)
        }

        /**
         * Removes surrounding quotes, spaces, newlines, BOM, zero-width chars, and any non-ASCII
         * characters that would cause OkHttp header validation to fail.
         */
        fun sanitizeApiKey(raw: String?): String {
            if (raw.isNullOrBlank()) return ""
            return raw.trim()
                .trim('"', '\'', '`', '«', '»')
                .filter { ch -> ch in '\u0021'..'\u007E' && ch != '"' && ch != '\'' }
        }

        fun sanitizeModelId(raw: String?): String {
            val trimmed = raw?.trim()
                ?.removePrefix("models/")
                ?.filter { ch -> ch in '\u0021'..'\u007E' }
                .orEmpty()
            if (trimmed.isBlank() || isLegacyGeminiModel(trimmed)) {
                return DEFAULT_GEMINI_MODEL_ID
            }
            return trimmed
        }
    }
}
