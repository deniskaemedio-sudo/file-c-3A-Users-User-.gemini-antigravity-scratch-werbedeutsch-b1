package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import com.example.R
import com.example.data.model.WordEntity
import com.example.ui.components.ArticleBadge
import com.example.ui.components.Recessed3DTray
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.SpeakIconButton
import com.example.ui.components.StudioCanvasBackground
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DIconButton
import com.example.ui.components.ThreeDProgressBar
import com.example.ui.components.WordVisual
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalStudio3D
import com.example.ui.theme.accentColor

private data class QuizQuestion(
    val target: WordEntity,
    val options: List<WordEntity>
)

private fun buildQuizQuestions(
    targetWords: List<WordEntity>,
    distractorPool: List<WordEntity>
): List<QuizQuestion> {
    val shuffledTargets = targetWords.shuffled()
    return shuffledTargets.map { target ->
        val others = distractorPool.filter { it.id != target.id }
        val sameKindAndStage = others
            .filter { it.parsedKind == target.parsedKind && it.parsedStage == target.parsedStage }
            .shuffled()
        val sameKindOtherStage = others
            .filter { it.parsedKind == target.parsedKind && it.parsedStage != target.parsedStage }
            .shuffled()
        val fallbackOthers = others
            .filter { it.parsedKind != target.parsedKind }
            .shuffled()
        val distractors = (sameKindAndStage + sameKindOtherStage + fallbackOthers).take(3)
        val options = (distractors + target).shuffled()
        QuizQuestion(target = target, options = options)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PictureQuizScreen(
    targetWords: List<WordEntity>,
    allWordsPool: List<WordEntity>,
    title: String,
    onMarkMistake: (Long, Boolean) -> Unit,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var questions by remember(targetWords) {
        mutableStateOf(buildQuizQuestions(targetWords, allWordsPool))
    }
    var currentIndex by remember(targetWords) { mutableIntStateOf(0) }
    var selectedOptionId by remember { mutableStateOf<Long?>(null) }
    var correctScore by remember { mutableIntStateOf(0) }

    val isFinished = questions.isEmpty() || currentIndex >= questions.size
    val currentQuestion = questions.getOrNull(currentIndex)

    StudioCanvasBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    title = {
                        Column(modifier = Modifier.padding(start = 6.dp)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (!isFinished) {
                                Text(
                                    text = stringResource(R.string.quiz_progress, currentIndex + 1, questions.size),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        Box(modifier = Modifier.padding(start = 12.dp)) {
                            Tactile3DIconButton(
                                onClick = onBack,
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.detail_back_cd),
                                size = 44.dp,
                                modifier = Modifier.testTag("quiz_back_button")
                            )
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
                if (isFinished || currentQuestion == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Sculpted3DCard(
                            cornerRadius = 26.dp,
                            contentPadding = PaddingValues(26.dp),
                            modifier = Modifier.widthIn(max = 460.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = ArticleDasGreen,
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = stringResource(R.string.quiz_score, correctScore, questions.size),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(22.dp))
                                Tactile3DButton(
                                    onClick = {
                                        questions = buildQuizQuestions(targetWords, allWordsPool)
                                        currentIndex = 0
                                        selectedOptionId = null
                                        correctScore = 0
                                    },
                                    variant = Tactile3DButtonVariant.Primary,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(stringResource(R.string.quiz_restart), fontWeight = FontWeight.ExtraBold)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Tactile3DButton(
                                    onClick = onBack,
                                    variant = Tactile3DButtonVariant.Secondary,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        stringResource(R.string.flash_back_to_modes),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                } else {
                    val studio = LocalStudio3D.current
                    val target = currentQuestion.target
                    val isAnswered = selectedOptionId != null
                    val accent = target.parsedType.accentColor()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ThreeDProgressBar(
                            progress = (currentIndex + 1).toFloat() / questions.size.toFloat(),
                            height = 12.dp,
                            fillColor = ArticleDasGreen
                        )

                        Sculpted3DCard(
                            cornerRadius = 24.dp,
                            contentPadding = PaddingValues(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                WordVisual(
                                    word = target,
                                    cornerRadius = 16.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(175.dp)
                                )
                                Text(
                                    text = target.russianTranslation,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = stringResource(R.string.quiz_prompt),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // 4 Tactile 3D German Answer Cards
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            currentQuestion.options.forEachIndexed { optIdx, option ->
                                val isSelected = selectedOptionId == option.id
                                val isTarget = option.id == target.id
                                val borderColor = when {
                                    !isAnswered -> studio.cardBorder
                                    isTarget -> ArticleDasGreen
                                    isSelected -> ArticleDieRed
                                    else -> studio.cardBorder.copy(alpha = 0.5f)
                                }
                                val lipColor = when {
                                    !isAnswered -> studio.cardLip
                                    isTarget -> ArticleDasGreen.copy(alpha = 0.7f)
                                    isSelected -> ArticleDieRed.copy(alpha = 0.7f)
                                    else -> studio.cardLip
                                }

                                Sculpted3DCard(
                                    cornerRadius = 18.dp,
                                    lipDepth = 4.dp,
                                    borderColor = borderColor,
                                    lipColor = lipColor,
                                    enabled = !isAnswered,
                                    onClick = {
                                        selectedOptionId = option.id
                                        onSpeak(target.spokenGermanText)
                                        if (isTarget) {
                                            correctScore++
                                            onMarkMistake(target.id, false)
                                        } else {
                                            onMarkMistake(target.id, true)
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quiz_option_$optIdx")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            ArticleBadge(wordType = option.parsedType, filled = true)
                                            Text(
                                                text = option.germanWord,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        if (isAnswered && isTarget) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = ArticleDasGreen
                                            )
                                        } else if (isAnswered && isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = null,
                                                tint = ArticleDieRed
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (isAnswered) {
                            if (target.exampleDe.isNotBlank()) {
                                Recessed3DTray(
                                    cornerRadius = 16.dp,
                                    contentPadding = PaddingValues(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = target.exampleDe,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (target.exampleRu.isNotBlank()) {
                                                Text(
                                                    text = target.exampleRu,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        SpeakIconButton(
                                            onClick = { onSpeak(target.exampleDe) },
                                            accentColor = accent,
                                            testTagName = "quiz_speak_example"
                                        )
                                    }
                                }
                            }

                            Tactile3DButton(
                                onClick = {
                                    selectedOptionId = null
                                    currentIndex++
                                },
                                variant = Tactile3DButtonVariant.Primary,
                                contentPadding = PaddingValues(vertical = 15.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_next_button")
                            ) {
                                Text(
                                    text = if (currentIndex + 1 < questions.size) "Следующий вопрос" else "Завершить тест",
                                    style = MaterialTheme.typography.titleSmall,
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
