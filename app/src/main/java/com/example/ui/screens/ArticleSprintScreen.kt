package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.WordEntity
import com.example.data.model.WordType
import com.example.ui.components.ArticleBadge
import com.example.ui.components.Recessed3DTray
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.StudioCanvasBackground
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DIconButton
import com.example.ui.components.ThreeDProgressBar
import com.example.ui.components.WordBreakdownPill
import com.example.ui.components.WordVisual
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.StudioGold
import com.example.ui.theme.accentColor
import com.example.ui.theme.readableAccentColor
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleSprintScreen(
    nouns: List<WordEntity>,
    bestStreak: Int,
    onStreakUpdated: (Int) -> Unit,
    onMarkMistake: (Long, Boolean) -> Unit,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val eligibleNouns = remember(nouns) {
        nouns.filter { it.isEligibleForArticleSprint }
    }
    var queue by remember(eligibleNouns) { mutableStateOf(eligibleNouns.shuffled()) }
    var index by remember(eligibleNouns) { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var sessionBest by remember(bestStreak) { mutableIntStateOf(bestStreak) }
    var selectedAnswer by remember { mutableStateOf<WordType?>(null) }

    val currentWord = queue.getOrNull(index)

    fun advanceToNext() {
        selectedAnswer = null
        if (index + 1 < queue.size) {
            index++
        } else {
            queue = eligibleNouns.shuffled()
            index = 0
        }
    }

    LaunchedEffect(selectedAnswer, currentWord?.id) {
        if (selectedAnswer != null && currentWord != null && selectedAnswer == currentWord.parsedType) {
            delay(850L)
            advanceToNext()
        }
    }

    StudioCanvasBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    title = {
                        Text(
                            text = stringResource(R.string.training_mode_sprint),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    },
                    navigationIcon = {
                        Box(modifier = Modifier.padding(start = 12.dp)) {
                            Tactile3DIconButton(
                                onClick = onBack,
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.detail_back_cd),
                                size = 44.dp,
                                modifier = Modifier.testTag("sprint_back_button")
                            )
                        }
                    },
                    actions = {
                        Row(
                            modifier = Modifier.padding(end = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ArticleDerBlue.copy(alpha = 0.14f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = StudioGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.sprint_streak, streak),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = ArticleDerBlue,
                                        modifier = Modifier.testTag("sprint_streak_text")
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = stringResource(R.string.sprint_best, sessionBest),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                if (currentWord == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Нет существительных с артиклями в этой категории",
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                } else {
                    val isDark = LocalIsDarkTheme.current
                    val isAnswered = selectedAnswer != null
                    val isCorrect = selectedAnswer == currentWord.parsedType
                    val correctAccent = currentWord.parsedType.readableAccentColor(isDark)
                    val progress = if (queue.isEmpty()) 0f else (index + 1).toFloat() / queue.size.toFloat()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            ThreeDProgressBar(
                                progress = progress,
                                height = 12.dp,
                                fillColor = when {
                                    !isAnswered -> ArticleDerBlue
                                    isCorrect -> ArticleDasGreen
                                    else -> ArticleDieRed
                                }
                            )

                            Sculpted3DCard(
                                cornerRadius = 26.dp,
                                lipDepth = 5.dp,
                                borderColor = when {
                                    !isAnswered -> MaterialTheme.colorScheme.outlineVariant
                                    isCorrect -> ArticleDasGreen
                                    else -> ArticleDieRed
                                },
                                contentPadding = PaddingValues(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    WordVisual(
                                        word = currentWord,
                                        cornerRadius = 18.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(190.dp)
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (isAnswered) {
                                            ArticleBadge(wordType = currentWord.parsedType, filled = true)
                                        } else {
                                            Recessed3DTray(
                                                cornerRadius = 9.dp,
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "___",
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 14.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Text(
                                            text = currentWord.germanWord,
                                            style = if (currentWord.germanWord.length > 16) {
                                                MaterialTheme.typography.headlineSmall
                                            } else {
                                                MaterialTheme.typography.headlineMedium
                                            },
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2
                                        )
                                    }

                                    Text(
                                        text = currentWord.russianTranslation +
                                            if (currentWord.grammarForm.isNotBlank()) " · ${currentWord.grammarForm}" else "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )

                                    if (isAnswered) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                                contentDescription = null,
                                                tint = if (isCorrect) ArticleDasGreen else ArticleDieRed,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = if (isCorrect) "Верно! ${currentWord.fullGermanDisplay}"
                                                else "Правильно: ${currentWord.fullGermanDisplay}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isCorrect) ArticleDasGreen else ArticleDieRed
                                            )
                                        }

                                        if (currentWord.breakdown.isNotBlank()) {
                                            WordBreakdownPill(
                                                breakdown = currentWord.breakdown,
                                                accentColor = correctAccent
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = stringResource(R.string.sprint_question_hint),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // 3 Large Arcade Tactile 3D Keys (der / die / das)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (isAnswered && !isCorrect) {
                                Tactile3DButton(
                                    onClick = { advanceToNext() },
                                    variant = Tactile3DButtonVariant.Primary,
                                    cornerRadius = 18.dp,
                                    lipDepth = 6.dp,
                                    contentPadding = PaddingValues(vertical = 15.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("sprint_next_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.sprint_next),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    listOf(WordType.DER, WordType.DIE, WordType.DAS).forEach { choice ->
                                        val btnColor = choice.accentColor()
                                        val isChoiceActive = selectedAnswer == null || selectedAnswer == choice
                                        Tactile3DButton(
                                            onClick = {
                                                if (selectedAnswer == null) {
                                                    selectedAnswer = choice
                                                    onSpeak(currentWord.spokenGermanText)
                                                    if (choice == currentWord.parsedType) {
                                                        streak++
                                                        if (streak > sessionBest) {
                                                            sessionBest = streak
                                                        }
                                                        onStreakUpdated(streak)
                                                        onMarkMistake(currentWord.id, false)
                                                    } else {
                                                        streak = 0
                                                        onMarkMistake(currentWord.id, true)
                                                    }
                                                }
                                            },
                                            containerColor = btnColor,
                                            contentColor = Color.White,
                                            enabled = isChoiceActive,
                                            cornerRadius = 20.dp,
                                            lipDepth = 6.dp,
                                            contentPadding = PaddingValues(vertical = 20.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("sprint_btn_${choice.article}")
                                        ) {
                                            Text(
                                                text = choice.article,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 23.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
