package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.ReminderSettings
import com.example.data.local.StreakStatus
import com.example.data.local.UserPrefsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

data class NoriNotificationTemplate(
    val title: String,
    val body: String
)

object NoriNotificationCatalog {
    /**
     * 12 distinct rotating daily study reminders featuring Nori the clever orange cat,
     * friendly Russian copy, and a German word/phrase inside each message.
     */
    val dailyMessages: List<NoriNotificationTemplate> = listOf(
        NoriNotificationTemplate(
            title = "Nori wartet auf dich! 🐱",
            body = "5 минут немецкого — и серия не сгорит. Los geht's!"
        ),
        NoriNotificationTemplate(
            title = "Кот Нори зовёт на тренировку! 🐾",
            body = "Повторим пару рабочих терминов без спешки. Schritt für Schritt!"
        ),
        NoriNotificationTemplate(
            title = "Hallo! Нори приготовил карточки",
            body = "Быстрый повтор укрепит артикли der, die, das. Fang jetzt an!"
        ),
        NoriNotificationTemplate(
            title = "Мяу от Нори! Время прокачать Deutsch 🧡",
            body = "Даже 5 слов сегодня — уже отличный вклад. Übung macht den Meister!"
        ),
        NoriNotificationTemplate(
            title = "Nori напоминает: Zeit für Deutsch!",
            body = "Закрепи полезную лексику, пока есть свободная минутка. Auf geht's!"
        ),
        NoriNotificationTemplate(
            title = "Нори бережёт твой огонёк 🔥",
            body = "Загляни в тренажёр слов на пару минут — Alles klar?"
        ),
        NoriNotificationTemplate(
            title = "Guten Abend от кота Нори! 🐱",
            body = "Короткая сессия сейчас даст уверенность в разговоре. Dranbleiben!"
        ),
        NoriNotificationTemplate(
            title = "Нори открыл словарь — твоя очередь!",
            body = "Освежим немецкие глаголы и карточки. Du schaffst das!"
        ),
        NoriNotificationTemplate(
            title = "Пять минут с Нори — Kein Stress! 🐾",
            body = "Лёгкая тренировка перед отдыхом поддержит твой ритм. Weiter so!"
        ),
        NoriNotificationTemplate(
            title = "Nori sagt: Bleib am Ball! 🧡",
            body = "Регулярность важнее зубрёжки — открой тренажёр на 3 минуты."
        ),
        NoriNotificationTemplate(
            title = "Нори уже в мастерской слов ✨",
            body = "Повтори карточки сегодня, чтобы завтра говорить свободно. Spitze!"
        ),
        NoriNotificationTemplate(
            title = "Шаг к B1 вместе с котом Нори 🐱",
            body = "Открой тренажёр и заработай ещё один день в серию. Mach mit!"
        )
    )

    val streakAtRiskTemplates: List<(Int) -> NoriNotificationTemplate> = listOf(
        { days ->
            NoriNotificationTemplate(
                title = "Nori волнуется: серия $days дн. горит! 🔥",
                body = "Ты занимался вчера, но ещё не сегодня. 5 минут до полуночи — Jetzt oder nie!"
            )
        },
        { days ->
            NoriNotificationTemplate(
                title = "Achtung! Огонёк ($days дн.) под угрозой 🐱",
                body = "Нори караулит твою серию — спаси её одной короткой тренировкой. Los geht's!"
            )
        },
        { days ->
            NoriNotificationTemplate(
                title = "Не дай серии в $days дн. погаснуть! 🔥",
                body = "Кот Нори верит в тебя: повтори пару карточек прямо сейчас. Bleib dran!"
            )
        },
        { days ->
            NoriNotificationTemplate(
                title = "Нори бьёт лапкой в колокол: $days дн. подряд! 🐾",
                body = "Успей заглянуть в тренажёр до конца дня — Retten wir die Serie!"
            )
        }
    )

    val gentleComebackTemplates: List<NoriNotificationTemplate> = listOf(
        NoriNotificationTemplate(
            title = "Нори скучал! Начнём заново без стресса 🧡",
            body = "Серия прервалась, но знания остались с тобой. Neuer Tag, neues Glück!"
        ),
        NoriNotificationTemplate(
            title = "Кот Нори рядом: загляни на 3 минуты 🐾",
            body = "Пауза — это нормально. Давай зажжём новый огонёк сегодня! Komm zurück!"
        ),
        NoriNotificationTemplate(
            title = "Kopf hoch! Нори ждёт тебя в тренажёре 🐱",
            body = "Одна лёгкая тренировка — и ты снова в отличном ритме. Schritt für Schritt!"
        ),
        NoriNotificationTemplate(
            title = "Мягкий старт с Нори — Kein Problem! ✨",
            body = "Повторим пару знакомых слов, когда будет минутка. Fangen wir neu an!"
        )
    )
}

object StudyReminderManager {
    private const val CHANNEL_ID = "werbedeutsch_daily_reminder"

    const val EXTRA_OPEN_TRAINER = "com.example.extra.OPEN_VOCAB_TRAINER"
    const val EXTRA_REMINDER_KIND = "com.example.extra.REMINDER_KIND"

    const val KIND_DAILY = "DAILY"
    const val KIND_STREAK_RISK = "STREAK_RISK"
    const val KIND_COMEBACK = "COMEBACK"

    private const val NOTIFICATION_ID_DAILY = 4107
    private const val NOTIFICATION_ID_STREAK_RISK = 4108
    private const val NOTIFICATION_ID_COMEBACK = 4109

    private const val REQUEST_CODE_DAILY = 4107
    private const val REQUEST_CODE_STREAK_RISK = 4108
    private const val REQUEST_CODE_COMEBACK = 4109
    private const val REQUEST_CODE_OPEN_TRAINER = 4120

    const val STREAK_RISK_HOUR = 20
    const val STREAK_RISK_MINUTE = 0
    private const val COMEBACK_HOUR = 12
    private const val COMEBACK_MINUTE = 0

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Напоминания кота Нори · WerbeDeutsch",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Ежедневные напоминания о немецком и защита серии дней с котом Нори"
        }
        manager.createNotificationChannel(channel)
    }

    fun isRuntimeNotificationPermissionGranted(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return false
        }
        return isRuntimeNotificationPermissionGranted(context)
    }

    /**
     * Schedules the user's daily study reminder (default 19:00), the 20:00 "streak at risk" check,
     * and the next-day gentle comeback check.
     */
    fun scheduleDailyReminder(
        context: Context,
        hour: Int = ReminderSettings.DEFAULT_REMINDER_HOUR,
        minute: Int = ReminderSettings.DEFAULT_REMINDER_MINUTE
    ) {
        ensureChannel(context)
        scheduleSingleNextAlarm(
            context = context,
            kind = KIND_DAILY,
            requestCode = REQUEST_CODE_DAILY,
            hour = hour.coerceIn(0, 23),
            minute = minute.coerceIn(0, 59),
            forceTomorrow = false
        )
        scheduleSingleNextAlarm(
            context = context,
            kind = KIND_STREAK_RISK,
            requestCode = REQUEST_CODE_STREAK_RISK,
            hour = STREAK_RISK_HOUR,
            minute = STREAK_RISK_MINUTE,
            forceTomorrow = false
        )
        scheduleSingleNextAlarm(
            context = context,
            kind = KIND_COMEBACK,
            requestCode = REQUEST_CODE_COMEBACK,
            hour = COMEBACK_HOUR,
            minute = COMEBACK_MINUTE,
            forceTomorrow = false
        )
    }

    internal fun scheduleNextOccurrenceAfterTrigger(
        context: Context,
        kind: String,
        hour: Int,
        minute: Int
    ) {
        val reqCode = when (kind) {
            KIND_STREAK_RISK -> REQUEST_CODE_STREAK_RISK
            KIND_COMEBACK -> REQUEST_CODE_COMEBACK
            else -> REQUEST_CODE_DAILY
        }
        scheduleSingleNextAlarm(
            context = context,
            kind = kind,
            requestCode = reqCode,
            hour = hour,
            minute = minute,
            forceTomorrow = true
        )
    }

    private fun scheduleSingleNextAlarm(
        context: Context,
        kind: String,
        requestCode: Int,
        hour: Int,
        minute: Int,
        forceTomorrow: Boolean
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildReceiverPendingIntent(context, kind, requestCode)

        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (forceTomorrow || timeInMillis <= now) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        // Play-Policy compliant idle-aware alarm (requires zero SCHEDULE_EXACT_ALARM permission)
        runCatching {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                cal.timeInMillis,
                pendingIntent
            )
        }.onFailure {
            runCatching {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    cal.timeInMillis,
                    pendingIntent
                )
            }
        }
    }

    fun cancelDailyReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        listOf(
            KIND_DAILY to REQUEST_CODE_DAILY,
            KIND_STREAK_RISK to REQUEST_CODE_STREAK_RISK,
            KIND_COMEBACK to REQUEST_CODE_COMEBACK
        ).forEach { (kind, reqCode) ->
            val pi = buildReceiverPendingIntent(context, kind, reqCode)
            runCatching { alarmManager.cancel(pi) }
            runCatching { pi.cancel() }
        }
    }

    suspend fun sendRotatedDailyNotification(context: Context): Boolean {
        val prefs = UserPrefsStore(context.applicationContext)
        val idx = prefs.nextDailyNotificationIndex(NoriNotificationCatalog.dailyMessages.size)
        val template = NoriNotificationCatalog.dailyMessages[idx]
        return showReminderNotification(
            context = context,
            title = template.title,
            body = template.body,
            notificationId = NOTIFICATION_ID_DAILY
        )
    }

    suspend fun evaluateAndSendStreakRiskNotification(context: Context): Boolean {
        val prefs = UserPrefsStore(context.applicationContext)
        val snapshot = prefs.getStreakSnapshotOnce()
        if (snapshot.status != StreakStatus.AT_RISK_TODAY || snapshot.currentStreak < 1) {
            return false
        }
        if (!prefs.tryClaimStreakRiskAlertForToday(snapshot.todayEpochDay)) {
            return false
        }
        val idx = prefs.nextRiskNotificationIndex(NoriNotificationCatalog.streakAtRiskTemplates.size)
        val template = NoriNotificationCatalog.streakAtRiskTemplates[idx](snapshot.currentStreak)
        return showReminderNotification(
            context = context,
            title = template.title,
            body = template.body,
            notificationId = NOTIFICATION_ID_STREAK_RISK
        )
    }

    suspend fun evaluateAndSendComebackNotification(context: Context): Boolean {
        val prefs = UserPrefsStore(context.applicationContext)
        val snapshot = prefs.getStreakSnapshotOnce()
        if (snapshot.status != StreakStatus.BROKEN || snapshot.previousBrokenStreak < 1 || snapshot.comebackAlreadySent) {
            return false
        }
        if (!prefs.tryClaimComebackAlertForBrokenStreak(snapshot.lastStudyDay, snapshot.todayEpochDay)) {
            return false
        }
        val idx = prefs.nextComebackNotificationIndex(NoriNotificationCatalog.gentleComebackTemplates.size)
        val template = NoriNotificationCatalog.gentleComebackTemplates[idx]
        return showReminderNotification(
            context = context,
            title = template.title,
            body = template.body,
            notificationId = NOTIFICATION_ID_COMEBACK
        )
    }

    fun showReminderNotification(
        context: Context,
        title: String = NoriNotificationCatalog.dailyMessages.first().title,
        body: String = NoriNotificationCatalog.dailyMessages.first().body,
        notificationId: Int = NOTIFICATION_ID_DAILY
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_TRAINER, true)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_OPEN_TRAINER + (notificationId - NOTIFICATION_ID_DAILY),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val noriLargeBitmap = renderNoriAvatarBitmap(context)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_werbedeutsch)
            .setColor(0xFFF97316.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)

        if (noriLargeBitmap != null) {
            builder.setLargeIcon(noriLargeBitmap)
        }

        return runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
            true
        }.getOrDefault(false)
    }

    private fun renderNoriAvatarBitmap(context: Context): Bitmap? {
        return runCatching {
            val drawable = ContextCompat.getDrawable(context, R.drawable.ic_mascot_nori) ?: return null
            val sizePx = 128
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, sizePx, sizePx)
            drawable.draw(canvas)
            bitmap
        }.getOrNull()
    }

    private fun buildReceiverPendingIntent(
        context: Context,
        kind: String,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, StudyReminderReceiver::class.java).apply {
            action = "com.example.action.STUDY_REMINDER_$kind"
            putExtra(EXTRA_REMINDER_KIND, kind)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class StudyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val kind = intent?.getStringExtra(StudyReminderManager.EXTRA_REMINDER_KIND)
            ?: StudyReminderManager.KIND_DAILY

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPrefsStore(appContext)
                val settings = prefs.reminderSettings.first()
                if (!settings.enabled) return@launch

                when (kind) {
                    StudyReminderManager.KIND_STREAK_RISK -> {
                        StudyReminderManager.scheduleNextOccurrenceAfterTrigger(
                            context = appContext,
                            kind = StudyReminderManager.KIND_STREAK_RISK,
                            hour = StudyReminderManager.STREAK_RISK_HOUR,
                            minute = StudyReminderManager.STREAK_RISK_MINUTE
                        )
                        StudyReminderManager.evaluateAndSendStreakRiskNotification(appContext)
                    }
                    StudyReminderManager.KIND_COMEBACK -> {
                        StudyReminderManager.scheduleNextOccurrenceAfterTrigger(
                            context = appContext,
                            kind = StudyReminderManager.KIND_COMEBACK,
                            hour = 12,
                            minute = 0
                        )
                        StudyReminderManager.evaluateAndSendComebackNotification(appContext)
                    }
                    else -> {
                        StudyReminderManager.scheduleNextOccurrenceAfterTrigger(
                            context = appContext,
                            kind = StudyReminderManager.KIND_DAILY,
                            hour = settings.hour,
                            minute = settings.minute
                        )
                        val snapshot = prefs.getStreakSnapshotOnce()
                        if (snapshot.status == StreakStatus.BROKEN && !snapshot.comebackAlreadySent && snapshot.previousBrokenStreak >= 1) {
                            StudyReminderManager.evaluateAndSendComebackNotification(appContext)
                        } else if (!prefs.wasComebackSentToday(snapshot.todayEpochDay)) {
                            val progress = prefs.dailyStudyProgress.first()
                            if (progress.reviewedToday < progress.dailyGoal) {
                                StudyReminderManager.sendRotatedDailyNotification(appContext)
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // Best-effort background alarm handling
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class StudyReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (
            action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED &&
            action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_TIMEZONE_CHANGED
        ) {
            return
        }
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPrefsStore(appContext)
                val hasPerm = StudyReminderManager.hasNotificationPermission(appContext)
                val settings = prefs.ensureDefaultReminderEnabledIfUnset(hasPerm)
                if (settings.enabled && hasPerm) {
                    StudyReminderManager.scheduleDailyReminder(
                        context = appContext,
                        hour = settings.hour,
                        minute = settings.minute
                    )
                }
            } catch (_: Exception) {
                // Ignore best-effort reschedule failures
            } finally {
                pendingResult.finish()
            }
        }
    }
}
