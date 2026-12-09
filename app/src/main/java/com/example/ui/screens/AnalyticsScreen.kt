package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DailyActivityPoint
import com.example.data.model.WordEntity
import com.example.data.model.WordType
import com.example.ui.components.ArticleBadge
import com.example.ui.components.Recessed3DTray
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.SrsLevelDots
import com.example.ui.components.StudioCanvasBackground
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DIconButton
import com.example.ui.components.ThreeDProgressBar
import com.example.ui.components.accentColor
import com.example.ui.components.lightenFor3DSheen
import com.example.ui.components.pluralizeWordsRu
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalStudio3D
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioIndigo
import com.example.ui.viewmodel.DashboardStats

private data class TypeMasterySummary(
    val titleRu: String,
    val badgeType: WordType?,
    val accent: Color,
    val total: Int,
    val learned: Int,
    val mistakes: Int
) {
    val fraction: Float get() = if (total == 0) 0f else learned.toFloat() / total.toFloat()
}

@Composable
fun AnalyticsScreen(
    stats: DashboardStats,
    allWords: List<WordEntity>,
    onWordClick: (WordEntity) -> Unit,
    onPracticeHardestWords: (List<WordEntity>) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val typeBreakdowns = remember(allWords) {
        val derWords = allWords.filter { it.parsedType == WordType.DER }
        val dieWords = allWords.filter { it.parsedType == WordType.DIE }
        val dasWords = allWords.filter { it.parsedType == WordType.DAS }
        val otherWords = allWords.filter { !it.parsedType.hasArticle }
        listOf(
            TypeMasterySummary(
                titleRu = "der (мужской)",
                badgeType = WordType.DER,
                accent = ArticleDerBlue,
                total = derWords.size,
                learned = derWords.count { it.isLearned },
                mistakes = derWords.count { it.hasMistake }
            ),
            TypeMasterySummary(
                titleRu = "die (женский)",
                badgeType = WordType.DIE,
                accent = ArticleDieRed,
                total = dieWords.size,
                learned = dieWords.count { it.isLearned },
                mistakes = dieWords.count { it.hasMistake }
            ),
            TypeMasterySummary(
                titleRu = "das (средний)",
                badgeType = WordType.DAS,
                accent = ArticleDasGreen,
                total = dasWords.size,
                learned = dasWords.count { it.isLearned },
                mistakes = dasWords.count { it.hasMistake }
            ),
            TypeMasterySummary(
                titleRu = "Глаголы и фразы",
                badgeType = WordType.VERB,
                accent = StudioIndigo,
                total = otherWords.size,
                learned = otherWords.count { it.isLearned },
                mistakes = otherWords.count { it.hasMistake }
            )
        )
    }

    val weakestType = remember(typeBreakdowns) {
        typeBreakdowns
            .filter { it.total > 0 }
            .maxWithOrNull(
                compareBy<TypeMasterySummary> { it.mistakes }
                    .thenByDescending { 1f - it.fraction }
            )
    }

    val topHardestWords = remember(allWords) {
        allWords.sortedWith(
            compareByDescending<WordEntity> { it.hasMistake }
                .thenBy { it.srsLevel }
                .thenByDescending { it.isFavorite }
                .thenBy { it.reviewCount }
        ).take(10)
    }

    val totalLast7Days = remember(stats.last7DaysActivity) {
        stats.last7DaysActivity.sumOf { it.count }
    }
    val goalReachedToday = stats.reviewedTodayCount >= stats.dailyGoalWords && stats.dailyGoalWords > 0

    StudioCanvasBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Bar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Tactile3DIconButton(
                            onClick = onBack,
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Назад",
                            size = 44.dp,
                            modifier = Modifier.testTag("analytics_back_button")
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Статистика и слабые места",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Прогресс B1, активность за 7 дней и трудные термины",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 1. 7-Day Activity Bar Chart + Daily Goal
                item {
                    Sculpted3DCard(
                        cornerRadius = 22.dp,
                        lipDepth = 4.5.dp,
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("analytics_7day_card")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.BarChart,
                                        contentDescription = null,
                                        tint = ArticleDerBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Активность за 7 дней",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Всего за неделю: $totalLast7Days ${pluralizeWordsRu(totalLast7Days)} · Цель: ${stats.dailyGoalWords}/день",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (goalReachedToday) {
                                        ArticleDasGreen.copy(alpha = 0.16f)
                                    } else {
                                        StudioGold.copy(alpha = 0.16f)
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (goalReachedToday) ArticleDasGreen.copy(alpha = 0.35f) else StudioGold.copy(alpha = 0.35f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = if (goalReachedToday) ArticleDasGreen else StudioGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "${stats.dailyStreakDays}д",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = if (goalReachedToday) ArticleDasGreen else StudioGold
                                        )
                                    }
                                }
                            }

                            SevenDayActivityBars(
                                points = stats.last7DaysActivity,
                                dailyGoal = stats.dailyGoalWords
                            )

                            val todayFraction = if (stats.dailyGoalWords <= 0) 1f else {
                                (stats.reviewedTodayCount.toFloat() / stats.dailyGoalWords.toFloat()).coerceIn(0f, 1f)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (goalReachedToday) "Цель дня выполнена!" else "Прогресс на сегодня",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (goalReachedToday) ArticleDasGreen else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${stats.reviewedTodayCount} / ${stats.dailyGoalWords}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = if (goalReachedToday) ArticleDasGreen else ArticleDerBlue
                                    )
                                }
                                ThreeDProgressBar(
                                    progress = todayFraction,
                                    height = 11.dp,
                                    fillColor = if (goalReachedToday) ArticleDasGreen else ArticleDerBlue
                                )
                            }
                        }
                    }
                }

                // 2. Article Mastery Breakdown (der / die / das / verbs)
                item {
                    Sculpted3DCard(
                        cornerRadius = 22.dp,
                        lipDepth = 4.dp,
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("analytics_articles_card")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Точность по артиклям и типам",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            weakestType?.let { weak ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = weak.accent.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, weak.accent.copy(alpha = 0.28f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.WarningAmber,
                                            contentDescription = null,
                                            tint = weak.accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (weak.mistakes > 0) {
                                                "Фокус внимания: ${weak.titleRu} — ошибок: ${weak.mistakes}"
                                            } else {
                                                "Больше всего новых слов в группе: ${weak.titleRu}"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            typeBreakdowns.forEach { item ->
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            item.badgeType?.let {
                                                ArticleBadge(wordType = it, filled = true)
                                            }
                                            Text(
                                                text = item.titleRu,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (item.mistakes > 0) {
                                                Text(
                                                    text = "ошибок: ${item.mistakes}",
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ArticleDieRed
                                                )
                                            }
                                            Text(
                                                text = "${item.learned}/${item.total}",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = item.accent
                                            )
                                        }
                                    }
                                    ThreeDProgressBar(
                                        progress = item.fraction,
                                        height = 10.dp,
                                        fillColor = item.accent
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Readiness Across Stages 1-7
                item {
                    Sculpted3DCard(
                        cornerRadius = 22.dp,
                        lipDepth = 4.dp,
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("analytics_stages_card")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Готовность по этапам (1–7)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            stats.stageStats.forEach { st ->
                                val accent = st.stage.accentColor()
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = st.stage.titleRu,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${(st.progressFraction * 100).toInt()}% (${st.learnedCount}/${st.totalCount})",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = accent
                                        )
                                    }
                                    ThreeDProgressBar(
                                        progress = st.progressFraction,
                                        height = 9.dp,
                                        fillColor = accent
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Top 10 Hardest Words + 1-Tap Drill Button
                item {
                    Sculpted3DCard(
                        cornerRadius = 22.dp,
                        lipDepth = 4.5.dp,
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("analytics_hardest_header")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Топ-10 сложных слов",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Слова с ошибками и минимальным уровнем запоминания (SRS)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Tactile3DButton(
                                onClick = {
                                    if (topHardestWords.isNotEmpty()) {
                                        onPracticeHardestWords(topHardestWords)
                                    }
                                },
                                enabled = topHardestWords.isNotEmpty(),
                                variant = Tactile3DButtonVariant.Primary,
                                cornerRadius = 16.dp,
                                lipDepth = 4.5.dp,
                                contentPadding = PaddingValues(vertical = 13.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("analytics_practice_hardest_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Проработать ${topHardestWords.size} сложных слов",
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                items(topHardestWords, key = { it.id }) { word ->
                    Sculpted3DCard(
                        cornerRadius = 18.dp,
                        lipDepth = 3.5.dp,
                        onClick = { onWordClick(word) },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("analytics_hard_word_${word.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ArticleBadge(wordType = word.parsedType, filled = true)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = word.germanWord,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = word.russianTranslation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                if (word.hasMistake) {
                                    Surface(
                                        shape = RoundedCornerShape(7.dp),
                                        color = ArticleDieRed.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "Ошибка",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ArticleDieRed,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                SrsLevelDots(
                                    srsLevel = word.srsLevel,
                                    accentColor = if (word.hasMistake) ArticleDieRed else ArticleDerBlue
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SevenDayActivityBars(
    points: List<DailyActivityPoint>,
    dailyGoal: Int
) {
    val studio = LocalStudio3D.current
    val safePoints = if (points.isNotEmpty()) {
        points
    } else {
        listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс").mapIndexed { i, label ->
            DailyActivityPoint(dayEpoch = i.toLong(), shortDayLabelRu = label, count = 0, isToday = i == 6)
        }
    }
    val maxVal = maxOf(
        dailyGoal.coerceAtLeast(5),
        safePoints.maxOfOrNull { it.count } ?: 5
    )

    Recessed3DTray(
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            safePoints.forEach { pt ->
                val ratio = (pt.count.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val metGoal = pt.count >= dailyGoal && dailyGoal > 0
                val barColor = when {
                    metGoal -> ArticleDasGreen
                    pt.isToday -> ArticleDerBlue
                    pt.count > 0 -> StudioIndigo
                    else -> studio.cardBorder
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = if (pt.count > 0) "${pt.count}" else "·",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = if (pt.isToday) FontWeight.ExtraBold else FontWeight.Bold,
                        color = if (pt.count > 0) barColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(84.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(studio.cardSurface.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        val barFraction = if (pt.count == 0) 0.06f else ratio.coerceAtLeast(0.14f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(barFraction)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(barColor.lightenFor3DSheen(0.14f), barColor)
                                    )
                                )
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = pt.shortDayLabelRu,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = if (pt.isToday) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (pt.isToday) ArticleDerBlue else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
