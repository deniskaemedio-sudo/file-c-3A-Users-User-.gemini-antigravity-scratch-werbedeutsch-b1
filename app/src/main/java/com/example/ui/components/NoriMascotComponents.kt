package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.StreakSnapshot
import com.example.data.local.StreakStatus
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioGold

val NoriOrange = Color(0xFFF97316)
val NoriOrangeDeep = Color(0xFFC2410C)
val NoriCream = Color(0xFFFFF7ED)

@Composable
fun NoriMascotAvatar(
    size: Dp = 54.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFEDD5), Color(0xFFFED7AA))
                )
            )
            .border(2.dp, NoriOrange.copy(alpha = 0.55f), CircleShape)
            .padding(3.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_mascot_nori),
            contentDescription = "Кот Нори — талисман WerbeDeutsch",
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun NoriStreakFlamePill(
    streakDays: Int,
    status: StreakStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val flameColor = when (status) {
        StreakStatus.ACTIVE_TODAY -> NoriOrange
        StreakStatus.AT_RISK_TODAY -> StudioGold
        StreakStatus.BROKEN, StreakStatus.NO_STREAK -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val bgTint = when (status) {
        StreakStatus.ACTIVE_TODAY -> NoriOrange.copy(alpha = 0.15f)
        StreakStatus.AT_RISK_TODAY -> StudioGold.copy(alpha = 0.18f)
        StreakStatus.BROKEN, StreakStatus.NO_STREAK -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    }
    val borderTint = when (status) {
        StreakStatus.ACTIVE_TODAY -> NoriOrange.copy(alpha = 0.45f)
        StreakStatus.AT_RISK_TODAY -> StudioGold.copy(alpha = 0.55f)
        StreakStatus.BROKEN, StreakStatus.NO_STREAK -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgTint,
        border = BorderStroke(1.5.dp, borderTint),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("dashboard_streak_flame_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = "Серия дней",
                tint = flameColor,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = streakDays.toString(),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = flameColor
            )
        }
    }
}

@Composable
fun NoriMascotDashboardCard(
    streakSnapshot: StreakSnapshot,
    reviewedTodayCount: Int,
    dailyGoalWords: Int,
    onStartTrainingClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val days = streakSnapshot.currentStreak
    val (headline, message, badgeText, badgeColor) = when (streakSnapshot.status) {
        StreakStatus.ACTIVE_TODAY -> {
            val goalReached = reviewedTodayCount >= dailyGoalWords
            if (goalReached) {
                NoriCardCopy(
                    headline = "Nori мурчит от гордости!",
                    message = "Цель дня выполнена, огонёк горит уже $days ${pluralizeDaysRu(days)}. Gut gemacht!",
                    badgeText = "🔥 $days ${pluralizeDaysRu(days)}",
                    badgeColor = ArticleDasGreen
                )
            } else {
                NoriCardCopy(
                    headline = "Серия защищена — Weiter so!",
                    message = "Кот Нори отметил сегодняшний день ($days ${pluralizeDaysRu(days)}). До цели осталось совсем чуть-чуть!",
                    badgeText = "🔥 $days ${pluralizeDaysRu(days)}",
                    badgeColor = NoriOrange
                )
            }
        }
        StreakStatus.AT_RISK_TODAY -> NoriCardCopy(
            headline = "Nori wartet: спаси серию $days ${pluralizeDaysRu(days)}!",
            message = "Ты занимался вчера, но сегодня ещё нет. 5 минут немецкого — и серия не сгорит. Los geht's!",
            badgeText = "⚠️ Риск · $days дн.",
            badgeColor = ArticleDieRed
        )
        StreakStatus.BROKEN -> NoriCardCopy(
            headline = "Нори скучал! Начнём без стресса",
            message = "Прошлая серия (${streakSnapshot.previousBrokenStreak} дн.) прервалась, но знания с тобой. Neuer Tag, neues Glück!",
            badgeText = "Новый старт",
            badgeColor = StudioGold
        )
        StreakStatus.NO_STREAK -> NoriCardCopy(
            headline = "Привет! Я кот Нори — твой B1-наставник",
            message = "Пройди первую короткую тренировку сегодня, чтобы зажечь огонёк серии. Fangen wir an!",
            badgeText = "🔥 0 дней",
            badgeColor = NoriOrange
        )
    }

    Sculpted3DCard(
        cornerRadius = 22.dp,
        lipDepth = 4.dp,
        onClick = onStartTrainingClick,
        contentPadding = PaddingValues(15.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("dashboard_nori_mascot_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            NoriMascotAvatar(size = 58.dp)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = headline,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = badgeColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.40f))
                    ) {
                        Text(
                            text = badgeText,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private data class NoriCardCopy(
    val headline: String,
    val message: String,
    val badgeText: String,
    val badgeColor: Color
)

@Composable
fun NoriNotificationRationaleDialog(
    onConfirmAllow: () -> Unit,
    onDismissLater: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissLater,
        icon = {
            NoriMascotAvatar(size = 64.dp)
        },
        title = {
            Text(
                text = "Нори сохранит твою серию! 🐱",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Text(
                text = "Разреши уведомления, чтобы рыжий кот Нори мягко напоминал о 5 минутах немецкого в выбранное время и предупреждал в 20:00, если серия дней под угрозой. Kein Spam — versprochen!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Tactile3DButton(
                onClick = onConfirmAllow,
                containerColor = NoriOrange,
                contentColor = Color.White,
                cornerRadius = 14.dp,
                lipDepth = 3.5.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                modifier = Modifier.testTag("nori_notif_rationale_allow")
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Разрешить",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissLater,
                modifier = Modifier.testTag("nori_notif_rationale_later")
            ) {
                Text("Не сейчас")
            }
        }
    )
}

fun pluralizeDaysRu(days: Int): String {
    val absDays = kotlin.math.abs(days)
    val mod100 = absDays % 100
    val mod10 = absDays % 10
    return when {
        mod100 in 11..19 -> "дней"
        mod10 == 1 -> "день"
        mod10 in 2..4 -> "дня"
        else -> "дней"
    }
}
