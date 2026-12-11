package com.example.ui.screens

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.R
import com.example.data.model.CustomSectionSummary
import com.example.data.model.ProcessStage
import com.example.data.model.SessionLimit
import com.example.ui.components.NoriMascotDashboardCard
import com.example.ui.components.NoriStreakFlamePill
import com.example.ui.components.Recessed3DTray
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DChip
import com.example.ui.components.Tactile3DIconBadge
import com.example.ui.components.Tactile3DIconButton
import com.example.ui.components.ThreeDProgressBar
import com.example.ui.components.accentColor
import com.example.ui.components.iconVector
import com.example.ui.components.lightenFor3DSheen
import com.example.ui.components.parseSectionAccentColor
import com.example.ui.components.pluralizeWordsRu
import com.example.ui.components.sectionIconVector
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDerBlueLip
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalStudio3D
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldLip
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.StudioIndigoLip
import com.example.ui.theme.semantic3DLipFor
import com.example.ui.viewmodel.DashboardStats
import com.example.ui.viewmodel.StageProgressItem
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun DashboardScreen(
    stats: DashboardStats,
    customSections: List<CustomSectionSummary>,
    sessionLimit: SessionLimit,
    onQuickSearch: (String) -> Unit,
    onStartReviewToday: () -> Unit,
    onStartAllFlashcards: () -> Unit,
    onCycleSessionLimit: () -> Unit,
    onPracticeMistakesAndFavorites: () -> Unit,
    onOpenInteractiveSchematics: () -> Unit,
    onOpenAiWorkshop: () -> Unit,
    onOpenPhrasebook: () -> Unit,
    onOpenVerbTrainer: () -> Unit,
    onOpenLexiconAnalysis: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onCustomSectionClick: (CustomSectionSummary) -> Unit,
    onOpenSettings: () -> Unit,
    onStageClick: (ProcessStage) -> Unit,
    onOpenTrainingHub: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                DashboardStudioTopBar(
                    streakDays = stats.dailyStreakDays,
                    streakStatus = stats.streakSnapshot.status,
                    onStreakClick = onOpenTrainingHub,
                    onOpenAnalytics = onOpenAnalytics,
                    onOpenSettings = onOpenSettings,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                DashboardQuickSearchBar(
                    onSearchSubmit = onQuickSearch,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                NoriMascotDashboardCard(
                    streakSnapshot = stats.streakSnapshot,
                    reviewedTodayCount = stats.reviewedTodayCount,
                    dailyGoalWords = stats.dailyGoalWords,
                    onStartTrainingClick = if (stats.dueTodayCount > 0) onStartReviewToday else onOpenTrainingHub,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                UnifiedTrainingHeroCard(
                    stats = stats,
                    sessionLimit = sessionLimit,
                    onStartReviewToday = onStartReviewToday,
                    onStartAllFlashcards = onStartAllFlashcards,
                    onCycleSessionLimit = onCycleSessionLimit,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                StudioToolsBentoRow(
                    sectionsCount = customSections.size,
                    onOpenInteractiveSchematics = onOpenInteractiveSchematics,
                    onOpenAiWorkshop = onOpenAiWorkshop,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                VerbsAndAnalysisQuickRow(
                    totalWords = stats.totalWords,
                    onOpenVerbTrainer = onOpenVerbTrainer,
                    onOpenLexiconAnalysis = onOpenLexiconAnalysis,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                CompactPhrasebookQuickCard(
                    onClick = onOpenPhrasebook,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                CompactMistakesAndFavoritesCard(
                    count = stats.difficultOrFavoriteCount,
                    onClick = onPracticeMistakesAndFavorites,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (customSections.isNotEmpty()) {
                item {
                    DashboardCustomSectionsStrip(
                        sections = customSections,
                        onSectionClick = onCustomSectionClick
                    )
                }
            }

            item {
                StageCarouselSection(
                    stages = stats.stageStats,
                    onStageClick = onStageClick
                )
            }
        }
    }
}

@Composable
private fun DashboardStudioTopBar(
    streakDays: Int,
    streakStatus: com.example.data.local.StreakStatus,
    onStreakClick: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "WerbeDeutsch",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                // Physical extruded 3D blue B1 badge
                val badgeShape = RoundedCornerShape(9.dp)
                Box {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(top = 2.5.dp)
                            .clip(badgeShape)
                            .background(ArticleDerBlueLip)
                    )
                    Box(
                        modifier = Modifier
                            .padding(bottom = 2.5.dp)
                            .clip(badgeShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(ArticleDerBlue.lightenFor3DSheen(0.10f), ArticleDerBlue)
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.30f), badgeShape)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "B1",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }
                }
            }
            Text(
                text = "Werbetechnik",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NoriStreakFlamePill(
                streakDays = streakDays,
                status = streakStatus,
                onClick = onStreakClick
            )
            Tactile3DIconButton(
                onClick = onOpenAnalytics,
                icon = Icons.Rounded.BarChart,
                contentDescription = "Статистика и слабые места",
                modifier = Modifier.testTag("dashboard_analytics_button")
            )
            Tactile3DIconButton(
                onClick = onOpenSettings,
                icon = Icons.Rounded.Settings,
                contentDescription = "Настройки",
                modifier = Modifier.testTag("dashboard_settings_button")
            )
        }
    }
}

@Composable
private fun DashboardQuickSearchBar(
    onSearchSubmit: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var quickQuery by remember { mutableStateOf("") }

    Recessed3DTray(
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 5.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = ArticleDerBlue,
                modifier = Modifier.size(20.dp)
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (quickQuery.isEmpty()) {
                    Text(
                        text = "Быстрый поиск слова в цеху…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = quickQuery,
                    onValueChange = { quickQuery = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(ArticleDerBlue),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            onSearchSubmit(quickQuery.trim())
                            quickQuery = ""
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_quick_search_input")
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ArticleDerBlue,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        onSearchSubmit(quickQuery.trim())
                        quickQuery = ""
                    }
                    .testTag("dashboard_quick_search_button")
            ) {
                Text(
                    text = "Найти",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun UnifiedTrainingHeroCard(
    stats: DashboardStats,
    sessionLimit: SessionLimit,
    onStartReviewToday: () -> Unit,
    onStartAllFlashcards: () -> Unit,
    onCycleSessionLimit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val percent = (stats.overallProgress * 100).toInt()
    val dueCount = stats.dueTodayCount
    val batchSize = sessionLimit.maxCards?.let { minOf(dueCount, it) } ?: dueCount
    val actionLabel = if (dueCount > 0) {
        "Повторить $batchSize ${pluralizeWordsRu(batchSize)}"
    } else {
        "Повторить ${sessionLimit.chipLabelRu}"
    }

    Sculpted3DCard(
        cornerRadius = 24.dp,
        lipDepth = 4.5.dp,
        contentPadding = PaddingValues(18.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Твоя тренировка",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (dueCount > 0) {
                            "Ждут сегодня: $dueCount ${pluralizeWordsRu(dueCount)}"
                        } else {
                            "План на сегодня выполнен"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "$percent%",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    color = ArticleDerBlue
                )
            }

            ThreeDProgressBar(
                progress = stats.overallProgress,
                height = 14.dp,
                fillColor = if (percent >= 80) ArticleDasGreen else ArticleDerBlue
            )

            // 4 compact recessed inline stats (Streak, Today, Learned, Best Sprint)
            Recessed3DTray(
                cornerRadius = 15.dp,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeroInlineStat(
                        label = "Серия",
                        value = "${stats.dailyStreakDays}д",
                        accent = StudioGold,
                        leadingIcon = Icons.Rounded.LocalFireDepartment,
                        modifier = Modifier.weight(1f)
                    )
                    HeroInlineStat(
                        label = "Цель дня",
                        value = "${stats.reviewedTodayCount}/${stats.dailyGoalWords}",
                        accent = if (stats.reviewedTodayCount >= stats.dailyGoalWords) ArticleDasGreen else ArticleDerBlue,
                        modifier = Modifier.weight(1f)
                    )
                    HeroInlineStat(
                        label = "Выучено",
                        value = "${stats.learnedWords}/${stats.totalWords}",
                        accent = ArticleDasGreen,
                        modifier = Modifier.weight(1f)
                    )
                    HeroInlineStat(
                        label = "Рекорд",
                        value = stats.bestSprintStreak.toString(),
                        accent = StudioGold,
                        leadingIcon = Icons.Rounded.Bolt,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Primary tactile 3D play key + compact session-size 3D key
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Tactile3DButton(
                    onClick = if (dueCount > 0) onStartReviewToday else onStartAllFlashcards,
                    variant = if (dueCount > 0) Tactile3DButtonVariant.Primary else Tactile3DButtonVariant.Green,
                    cornerRadius = 18.dp,
                    lipDepth = 5.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("review_today_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Tactile3DButton(
                    onClick = onCycleSessionLimit,
                    variant = Tactile3DButtonVariant.Secondary,
                    cornerRadius = 16.dp,
                    lipDepth = 4.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 13.dp),
                    modifier = Modifier.testTag("dashboard_session_limit_chip")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Размер сессии",
                        tint = ArticleDerBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = sessionLimit.chipLabelRu,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroInlineStat(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StudioToolsBentoRow(
    sectionsCount: Int,
    onOpenInteractiveSchematics: () -> Unit,
    onOpenAiWorkshop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val studio = LocalStudio3D.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left: 3D Exploded Schematics
        Sculpted3DCard(
            cornerRadius = 22.dp,
            lipDepth = 4.dp,
            onClick = onOpenInteractiveSchematics,
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("dashboard_schematics_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 152.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(studio.recessedTray)
                        .border(1.dp, studio.cardBorder, RoundedCornerShape(14.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_schematic_leuchtkasten_1796722099485),
                        contentDescription = "3D Взрыв-схема",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ArticleDerBlue,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = "4 схемы",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = null,
                            tint = ArticleDerBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "3D Схемы",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Детали по точкам",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Right: AI Workshop
        Sculpted3DCard(
            cornerRadius = 22.dp,
            lipDepth = 4.dp,
            onClick = onOpenAiWorkshop,
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("dashboard_ai_workshop_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 152.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Tactile3DIconBadge(
                        icon = Icons.Rounded.AutoAwesome,
                        containerColor = StudioIndigo,
                        lipColor = StudioIndigoLip,
                        size = 50.dp,
                        iconSize = 25.dp,
                        cornerRadius = 15.dp
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = StudioIndigo.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, StudioIndigo.copy(alpha = 0.28f))
                    ) {
                        Text(
                            text = if (sectionsCount > 0) "$sectionsCount разд." else "ИИ",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = StudioIndigo,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "ИИ-мастерская",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Разделы и аудит",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun VerbsAndAnalysisQuickRow(
    totalWords: Int,
    onOpenVerbTrainer: () -> Unit,
    onOpenLexiconAnalysis: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Sculpted3DCard(
            cornerRadius = 20.dp,
            lipDepth = 4.dp,
            onClick = onOpenVerbTrainer,
            contentPadding = PaddingValues(13.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("dashboard_verb_trainer_card")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Tactile3DIconBadge(
                    icon = Icons.Rounded.AutoStories,
                    containerColor = com.example.ui.theme.ArticleDieRed,
                    size = 40.dp,
                    iconSize = 20.dp,
                    cornerRadius = 12.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Все глаголы",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Цех · Perfekt",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Sculpted3DCard(
            cornerRadius = 20.dp,
            lipDepth = 4.dp,
            onClick = onOpenLexiconAnalysis,
            contentPadding = PaddingValues(13.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("dashboard_lexicon_analysis_card")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Tactile3DIconBadge(
                    icon = Icons.Rounded.AccountTree,
                    containerColor = StudioIndigo,
                    size = 40.dp,
                    iconSize = 20.dp,
                    cornerRadius = 12.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Анализ слов",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$totalWords · морфология",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactPhrasebookQuickCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Sculpted3DCard(
        cornerRadius = 20.dp,
        lipDepth = 4.dp,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("dashboard_phrasebook_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Tactile3DIconBadge(
                icon = Icons.Rounded.RecordVoiceOver,
                containerColor = ArticleDasGreen,
                size = 42.dp,
                iconSize = 21.dp,
                cornerRadius = 13.dp
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Разговорник на объекте",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Офлайн фразы для цеха, замера и монтажа",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ArticleDasGreen.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, ArticleDasGreen.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Офлайн",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = ArticleDasGreen
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = ArticleDasGreen,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactMistakesAndFavoritesCard(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Sculpted3DCard(
        cornerRadius = 20.dp,
        lipDepth = 4.dp,
        onClick = if (count > 0) onClick else null,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("practice_mistakes_favorites_button")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Tactile3DIconBadge(
                icon = Icons.Rounded.Star,
                containerColor = StudioGold,
                lipColor = StudioGoldLip,
                size = 42.dp,
                iconSize = 21.dp,
                cornerRadius = 13.dp
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ошибки и избранное",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (count > 0) {
                        "Отработать $count ${pluralizeWordsRu(count)} в тесте"
                    } else {
                        "Отметьте слова ★ — появятся здесь"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (count > 0) StudioGold.copy(alpha = 0.16f) else LocalStudio3D.current.recessedTray,
                border = BorderStroke(
                    1.dp,
                    if (count > 0) StudioGold.copy(alpha = 0.35f) else LocalStudio3D.current.cardBorder
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "$count",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = if (count > 0) StudioGoldLip else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (count > 0) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = StudioGoldLip,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardCustomSectionsStrip(
    sections: List<CustomSectionSummary>,
    onSectionClick: (CustomSectionSummary) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Мои разделы (${sections.size})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sections, key = { it.section.id }) { summary ->
                val accent = parseSectionAccentColor(summary.section.accentHex)
                Tactile3DChip(
                    label = summary.section.titleRu,
                    sublabel = "${summary.wordCount} ${pluralizeWordsRu(summary.wordCount)}",
                    selected = false,
                    accentColor = accent,
                    leadingIcon = sectionIconVector(summary.section.iconKey),
                    onClick = { onSectionClick(summary) },
                    modifier = Modifier.testTag("dashboard_custom_section_${summary.section.id}")
                )
            }
        }
    }
}

@Composable
private fun StageCarouselSection(
    stages: List<StageProgressItem>,
    onStageClick: (ProcessStage) -> Unit
) {
    if (stages.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { stages.size })
    val scope = rememberCoroutineScope()
    val activeItem = stages.getOrNull(pagerState.currentPage) ?: stages.first()
    val activeAccent = activeItem.stage.accentColor()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Карта заказа (От А до Я)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "7 этапов производства Werbetechnik",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = activeAccent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.32f))
            ) {
                Text(
                    text = "0${activeItem.stage.stageNumber} / 0${stages.size}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = activeAccent,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 32.dp),
            pageSpacing = 10.dp,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("stages_3d_carousel")
        ) { page ->
            val item = stages[page]
            val rawOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            val clampedOffset = rawOffset.coerceIn(-1f, 1f)
            val absOffset = abs(clampedOffset)
            val focusFactor = (1f - absOffset).coerceIn(0f, 1f)

            Stage3DCarouselCard(
                item = item,
                onClick = { onStageClick(item.stage) },
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        rotationY = -clampedOffset * 18f
                        val scale = lerp(0.88f, 1.0f, focusFactor)
                        scaleX = scale
                        scaleY = scale
                        alpha = lerp(0.82f, 1.0f, focusFactor)
                        cameraDistance = 14f * density
                    }
            )
        }

        // Tactile 1..7 Quick-Jump Indicator Bar
        Recessed3DTray(
            cornerRadius = 15.dp,
            contentPadding = PaddingValues(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                stages.forEachIndexed { idx, item ->
                    val selected = idx == pagerState.currentPage
                    val accent = item.stage.accentColor()
                    val keyShape = RoundedCornerShape(10.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(keyShape)
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            }
                            .testTag("stage_jump_${item.stage.stageNumber}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .padding(top = 2.5.dp)
                                    .clip(keyShape)
                                    .background(semantic3DLipFor(accent))
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .padding(bottom = 2.5.dp)
                                    .clip(keyShape)
                                    .background(accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${item.stage.stageNumber}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = Color.White
                                )
                            }
                        } else {
                            Text(
                                text = "${item.stage.stageNumber}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Stage3DCarouselCard(
    item: StageProgressItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = item.stage.accentColor()
    val numberText = "0${item.stage.stageNumber}"
    val cleanTitle = item.stage.titleRu.substringAfter(". ")

    Sculpted3DCard(
        cornerRadius = 24.dp,
        lipDepth = 4.5.dp,
        onClick = onClick,
        contentPadding = PaddingValues(18.dp),
        modifier = modifier.testTag("stage_card_${item.stage.stageNumber}")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = numberText,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 34.sp,
                        color = accent
                    )
                    Column {
                        Text(
                            text = "ЭТАП ${item.stage.stageNumber} ИЗ 7",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = item.stage.subtitleDe,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Tactile3DIconBadge(
                    icon = item.stage.iconVector(),
                    containerColor = accent,
                    size = 46.dp,
                    iconSize = 23.dp,
                    cornerRadius = 14.dp
                )
            }

            Text(
                text = cleanTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Выучено ${item.learnedCount} из ${item.totalCount}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${(item.progressFraction * 100).toInt()}%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = accent
                    )
                }
                ThreeDProgressBar(
                    progress = item.progressFraction,
                    height = 12.dp,
                    fillColor = accent
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (item.dueCount > 0) {
                        "К повторению: ${item.dueCount}"
                    } else {
                        "Все слова повторены"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Открыть",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
