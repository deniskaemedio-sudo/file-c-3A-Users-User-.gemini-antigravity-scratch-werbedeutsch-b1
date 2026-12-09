package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DeepWordAnalysis
import com.example.data.local.DeepWordAnalysisProvider
import com.example.data.local.VerbPrefixType
import com.example.data.model.ProcessStage
import com.example.data.model.WordEntity
import com.example.data.model.WordType
import com.example.ui.components.DeepWordAnalysisContentCard
import com.example.ui.components.Recessed3DSegmentedControl
import com.example.ui.components.Recessed3DTray
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.SpeakIconButton
import com.example.ui.components.StageMiniBadge
import com.example.ui.components.StudioCanvasBackground
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DChip
import com.example.ui.components.Tactile3DIconButton
import com.example.ui.components.ThreeDProgressBar
import com.example.ui.components.accentColor
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalStudio3D
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldLip
import com.example.ui.theme.StudioIndigo

private enum class VerbTrainerTab(val labelRu: String) {
    REFERENCE("Все глаголы"),
    QUIZ("Тренажёр B1")
}

@Composable
fun VerbTrainerScreen(
    allWords: List<WordEntity>,
    onSpeak: (String, Boolean) -> Unit,
    onMarkMistake: (Long, Boolean) -> Unit,
    onOpenWordDetail: (Long) -> Unit,
    onLaunchVerbFlashcards: (List<WordEntity>) -> Unit,
    onLaunchVerbShadowing: (List<WordEntity>) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val allVerbs = remember(allWords) {
        allWords.filter { it.parsedType == WordType.VERB }
            .sortedWith(compareBy<WordEntity> { it.processStage }.thenBy { it.germanWord.lowercase() })
    }
    val analyzedVerbs = remember(allVerbs) {
        allVerbs.map { DeepWordAnalysisProvider.analyze(it) }
    }

    var activeTab by remember { mutableStateOf(VerbTrainerTab.REFERENCE) }
    var selectedStage by remember { mutableStateOf<ProcessStage?>(null) }
    var selectedPrefix by remember { mutableStateOf<VerbPrefixType?>(null) }
    var expandedVerbId by remember { mutableStateOf<Long?>(null) }

    val filteredVerbs = remember(analyzedVerbs, selectedStage, selectedPrefix) {
        analyzedVerbs.filter { item ->
            val stageOk = selectedStage == null || item.word.parsedStage == selectedStage
            val prefixOk = selectedPrefix == null || item.verbProfile?.prefixType == selectedPrefix
            stageOk && prefixOk
        }
    }

    // Quiz state — key by stable verb IDs so marking a mistake in Room does not reset the active quiz
    var quizSeed by remember { mutableIntStateOf(0) }
    val filteredVerbIds = remember(filteredVerbs) { filteredVerbs.map { it.word.id } }
    val quizQuestions = remember(filteredVerbIds, quizSeed) {
        val pool = if (filteredVerbs.size >= 4) filteredVerbs.map { it.word } else allVerbs
        DeepWordAnalysisProvider.buildVerbQuiz(pool, maxQuestions = 12)
    }
    var quizIndex by remember(quizQuestions) { mutableIntStateOf(0) }
    var selectedOption by remember(quizQuestions, quizIndex) { mutableStateOf<String?>(null) }
    var correctCount by remember(quizQuestions) { mutableIntStateOf(0) }
    var quizFinished by remember(quizQuestions) { mutableStateOf(false) }

    StudioCanvasBackground(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Tactile3DIconButton(
                        onClick = onBack,
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Назад",
                        modifier = Modifier.testTag("verb_trainer_back_button")
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Все глаголы цеха",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${allVerbs.size} глаголов Werbetechnik · 7 этапов",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StudioGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, StudioGold.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = "${filteredVerbs.size}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = StudioGoldLip,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Segmented Mode Toggle
                Recessed3DSegmentedControl(
                    options = VerbTrainerTab.entries,
                    selectedOption = activeTab,
                    labelProvider = { it.labelRu },
                    iconProvider = {
                        when (it) {
                            VerbTrainerTab.REFERENCE -> Icons.Rounded.AutoStories
                            VerbTrainerTab.QUIZ -> Icons.Rounded.Quiz
                        }
                    },
                    activeColor = StudioIndigo,
                    onSelect = { activeTab = it },
                    testTagPrefix = "verb_trainer_tab",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                when (activeTab) {
                    VerbTrainerTab.REFERENCE -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Quick-launch training bar scoped strictly to selected verbs
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Tactile3DButton(
                                        onClick = {
                                            val target = filteredVerbs.map { it.word }.ifEmpty { allVerbs }
                                            if (target.isNotEmpty()) onLaunchVerbFlashcards(target)
                                        },
                                        variant = Tactile3DButtonVariant.Primary,
                                        enabled = allVerbs.isNotEmpty(),
                                        cornerRadius = 15.dp,
                                        lipDepth = 4.dp,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("verb_launch_flashcards")
                                    ) {
                                        Icon(Icons.Rounded.Style, null, Modifier.size(17.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = "Карточки (${filteredVerbs.size})",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                    }
                                    Tactile3DButton(
                                        onClick = {
                                            val target = filteredVerbs.map { it.word }.ifEmpty { allVerbs }
                                            if (target.isNotEmpty()) onLaunchVerbShadowing(target)
                                        },
                                        variant = Tactile3DButtonVariant.Indigo,
                                        enabled = allVerbs.isNotEmpty(),
                                        cornerRadius = 15.dp,
                                        lipDepth = 4.dp,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("verb_launch_shadowing")
                                    ) {
                                        Icon(Icons.Rounded.Mic, null, Modifier.size(17.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = "Речь (${filteredVerbs.size})",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            // Prefix Type Filter Row
                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    item {
                                        Tactile3DChip(
                                            label = "Все типы (${allVerbs.size})",
                                            selected = selectedPrefix == null,
                                            accentColor = StudioIndigo,
                                            onClick = { selectedPrefix = null },
                                            modifier = Modifier.testTag("verb_prefix_all")
                                        )
                                    }
                                    items(VerbPrefixType.entries, key = { it.name }) { prefix ->
                                        val count = analyzedVerbs.count { it.verbProfile?.prefixType == prefix }
                                        val chipColor = when (prefix) {
                                            VerbPrefixType.SEPARABLE -> ArticleDieRed
                                            VerbPrefixType.INSEPARABLE -> StudioIndigo
                                            VerbPrefixType.IEREN -> ArticleDasGreen
                                            VerbPrefixType.SIMPLE -> ArticleDerBlue
                                        }
                                        Tactile3DChip(
                                            label = "${prefix.badgeRu} ($count)",
                                            selected = selectedPrefix == prefix,
                                            accentColor = chipColor,
                                            onClick = {
                                                selectedPrefix = if (selectedPrefix == prefix) null else prefix
                                            },
                                            modifier = Modifier.testTag("verb_prefix_${prefix.name.lowercase()}")
                                        )
                                    }
                                }
                            }

                            // Stage 1-7 Filter Row
                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    item {
                                        Tactile3DChip(
                                            label = "Все этапы",
                                            selected = selectedStage == null,
                                            accentColor = ArticleDerBlue,
                                            onClick = { selectedStage = null },
                                            modifier = Modifier.testTag("verb_stage_all")
                                        )
                                    }
                                    items(ProcessStage.entries.sortedBy { it.stageNumber }, key = { it.name }) { stage ->
                                        val count = allVerbs.count { it.parsedStage == stage }
                                        Tactile3DChip(
                                            label = "${stage.stageNumber}. ${stage.shortChipRu} ($count)",
                                            selected = selectedStage == stage,
                                            accentColor = stage.accentColor(),
                                            onClick = {
                                                selectedStage = if (selectedStage == stage) null else stage
                                            },
                                            modifier = Modifier.testTag("verb_stage_${stage.stageNumber}")
                                        )
                                    }
                                }
                            }

                            // Verb Cards List
                            items(filteredVerbs, key = { it.word.id }) { analysis ->
                                val isExpanded = expandedVerbId == analysis.word.id
                                VerbReferenceItemCard(
                                    analysis = analysis,
                                    expanded = isExpanded,
                                    onToggleExpand = {
                                        expandedVerbId = if (isExpanded) null else analysis.word.id
                                    },
                                    onSpeak = onSpeak,
                                    onOpenWordDetail = { onOpenWordDetail(analysis.word.id) }
                                )
                            }
                        }
                    }

                    VerbTrainerTab.QUIZ -> {
                        if (quizQuestions.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Добавьте глаголы в словарь, чтобы запустить тренажёр.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else if (quizFinished) {
                            VerbQuizSummaryView(
                                correct = correctCount,
                                total = quizQuestions.size,
                                onRestart = {
                                    quizSeed++
                                    quizIndex = 0
                                    correctCount = 0
                                    quizFinished = false
                                    selectedOption = null
                                },
                                onOpenReference = { activeTab = VerbTrainerTab.REFERENCE }
                            )
                        } else {
                            val current = quizQuestions[quizIndex]
                            VerbQuizQuestionView(
                                question = current,
                                index = quizIndex,
                                total = quizQuestions.size,
                                selectedOption = selectedOption,
                                onSelectOption = { choice ->
                                    if (selectedOption == null) {
                                        selectedOption = choice
                                        val isRight = choice == current.correctAnswer
                                        if (isRight) {
                                            correctCount++
                                        }
                                        onMarkMistake(current.verb.id, !isRight)
                                        onSpeak(current.fullSpokenDe, false)
                                    }
                                },
                                onSpeak = onSpeak,
                                onNext = {
                                    if (quizIndex + 1 < quizQuestions.size) {
                                        quizIndex++
                                        selectedOption = null
                                    } else {
                                        quizFinished = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerbReferenceItemCard(
    analysis: DeepWordAnalysis,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onOpenWordDetail: () -> Unit
) {
    val word = analysis.word
    val profile = analysis.verbProfile
    val prefixColor = when (profile?.prefixType) {
        VerbPrefixType.SEPARABLE -> ArticleDieRed
        VerbPrefixType.INSEPARABLE -> StudioIndigo
        VerbPrefixType.IEREN -> ArticleDasGreen
        else -> ArticleDerBlue
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Sculpted3DCard(
            cornerRadius = 20.dp,
            lipDepth = 3.5.dp,
            onClick = onToggleExpand,
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("verb_card_${word.id}")
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = word.germanWord,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (profile != null) {
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = prefixColor.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, prefixColor.copy(alpha = 0.30f))
                                ) {
                                    Text(
                                        text = profile.prefixType.badgeRu,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = prefixColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = word.russianTranslation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    SpeakIconButton(
                        onClick = { onSpeak("${word.germanWord}. ${profile?.perfekt ?: word.grammarForm}", false) },
                        accentColor = prefixColor,
                        contentDescription = "Озвучить ${word.germanWord}",
                        testTagName = "verb_speak_${word.id}"
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Свернуть" else "Развернуть",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Compact 3-pill grammar preview row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StageMiniBadge(stage = word.parsedStage)
                    if (profile != null) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = LocalStudio3D.current.recessedTray
                        ) {
                            Text(
                                text = profile.perfekt,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArticleDasGreen,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = LocalStudio3D.current.recessedTray,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Text(
                                text = profile.praesensErSieEs,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DeepWordAnalysisContentCard(
                    analysis = analysis,
                    onSpeak = onSpeak,
                    initiallyExpanded = true
                )
                Tactile3DButton(
                    onClick = onOpenWordDetail,
                    variant = Tactile3DButtonVariant.Secondary,
                    cornerRadius = 14.dp,
                    lipDepth = 3.5.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("verb_open_detail_${word.id}")
                ) {
                    Icon(Icons.Rounded.OpenInNew, null, Modifier.size(16.dp), tint = ArticleDerBlue)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Открыть полную карточку и диалог цеха",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = ArticleDerBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun VerbQuizQuestionView(
    question: DeepWordAnalysisProvider.VerbQuizQuestion,
    index: Int,
    total: Int,
    selectedOption: String?,
    onSelectOption: (String) -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onNext: () -> Unit
) {
    val answered = selectedOption != null
    val isCorrect = selectedOption == question.correctAnswer

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = question.promptTypeRu,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = StudioIndigo
                    )
                    Text(
                        text = "${index + 1} / $total",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = ArticleDerBlue
                    )
                }
                ThreeDProgressBar(
                    progress = (index + 1).toFloat() / total.coerceAtLeast(1),
                    height = 10.dp,
                    fillColor = StudioIndigo
                )
            }
        }

        item {
            Sculpted3DCard(
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StageMiniBadge(stage = question.verb.parsedStage)
                        SpeakIconButton(
                            onClick = { onSpeak(question.verb.germanWord, false) },
                            accentColor = StudioIndigo,
                            contentDescription = "Озвучить глагол",
                            testTagName = "verb_quiz_speak_prompt"
                        )
                    }
                    Text(
                        text = question.sentenceWithGapDe,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = question.translationRu,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(question.options, key = { it }) { option ->
            val chosen = selectedOption == option
            val rightOption = option == question.correctAnswer
            val variant = when {
                !answered -> Tactile3DButtonVariant.Secondary
                rightOption -> Tactile3DButtonVariant.Green
                chosen -> Tactile3DButtonVariant.Red
                else -> Tactile3DButtonVariant.Secondary
            }
            Tactile3DButton(
                onClick = { onSelectOption(option) },
                variant = variant,
                enabled = !answered || rightOption || chosen,
                cornerRadius = 16.dp,
                lipDepth = 4.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("verb_quiz_option_${option.hashCode()}")
            ) {
                if (answered && rightOption) {
                    Icon(Icons.Rounded.CheckCircle, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                } else if (answered && chosen && !rightOption) {
                    Icon(Icons.Rounded.Close, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = option,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        if (answered) {
            item {
                val feedbackColor = if (isCorrect) ArticleDasGreen else ArticleDieRed
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = feedbackColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, feedbackColor.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isCorrect) "Отлично! Верно" else "Правильно: ${question.correctAnswer}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = feedbackColor
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Озвучить правильную фразу",
                                tint = feedbackColor,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clickable { onSpeak(question.fullSpokenDe, false) }
                            )
                        }
                        Text(
                            text = question.explanationRu,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item {
                Tactile3DButton(
                    onClick = onNext,
                    variant = Tactile3DButtonVariant.Primary,
                    cornerRadius = 18.dp,
                    lipDepth = 5.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("verb_quiz_next_button")
                ) {
                    Text(
                        text = if (index + 1 < total) "Следующий глагол" else "Показать результат",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun VerbQuizSummaryView(
    correct: Int,
    total: Int,
    onRestart: () -> Unit,
    onOpenReference: () -> Unit
) {
    val pct = if (total > 0) (correct * 100) / total else 0
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Sculpted3DCard(
            cornerRadius = 24.dp,
            contentPadding = PaddingValues(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "$pct%",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    color = if (pct >= 75) ArticleDasGreen else ArticleDerBlue
                )
                Text(
                    text = "Тренировка глаголов завершена",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Верных ответов: $correct из $total",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Tactile3DButton(
                        onClick = onRestart,
                        variant = Tactile3DButtonVariant.Primary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("verb_quiz_restart_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Ещё раз", fontWeight = FontWeight.ExtraBold)
                    }
                    Tactile3DButton(
                        onClick = onOpenReference,
                        variant = Tactile3DButtonVariant.Secondary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("verb_quiz_to_reference_button")
                    ) {
                        Text("Справочник", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
