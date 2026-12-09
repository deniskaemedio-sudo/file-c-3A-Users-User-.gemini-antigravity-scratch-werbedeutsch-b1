package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Rule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CustomSectionSummary
import com.example.data.model.DifficultyLevel
import com.example.data.model.ProcessStage
import com.example.data.model.SessionLimit
import com.example.data.model.TermTag
import com.example.data.model.WordEntity
import com.example.data.model.WordKind
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.Tactile3DChip
import com.example.ui.components.Tactile3DIconBadge
import com.example.ui.components.accentColor
import com.example.ui.components.parseSectionAccentColor
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.WordAdjTeal

sealed interface TrainingScope {
    data object All : TrainingScope
    data object AdjectivesAndPhrases : TrainingScope
    data object DifficultAndFavorites : TrainingScope
    data class Stage(val stage: ProcessStage) : TrainingScope
    data class Tag(val tag: TermTag) : TrainingScope
    data class CustomSection(
        val sectionId: Long,
        val titleRu: String,
        val wordIds: Set<Long>
    ) : TrainingScope
    data class Filtered(
        val base: TrainingScope,
        val difficulty: DifficultyLevel?
    ) : TrainingScope

    fun filterWords(words: List<WordEntity>): List<WordEntity> = when (this) {
        All -> words
        AdjectivesAndPhrases -> words.filter {
            it.parsedKind == WordKind.ADJECTIVE || it.parsedKind == WordKind.PHRASE
        }
        DifficultAndFavorites -> words.filter { it.isDifficultOrFavorite }
        is Stage -> words.filter { it.parsedStage == stage }
        is Tag -> words.filter { it.parsedTermTag == tag }
        is CustomSection -> words.filter { it.id in wordIds }
        is Filtered -> {
            val baseList = base.filterWords(words)
            if (difficulty == null) baseList
            else baseList.filter { it.parsedDifficulty == difficulty }
        }
    }

    val labelRu: String
        get() = when (this) {
            All -> "Все слова"
            AdjectivesAndPhrases -> "Прил. и фразы"
            DifficultAndFavorites -> "Избранное и сложные"
            is Stage -> stage.shortChipRu
            is Tag -> "Только: ${tag.shortTitleRu}"
            is CustomSection -> titleRu
            is Filtered -> if (difficulty == null) base.labelRu else "${base.labelRu} · ${difficulty.labelRu}"
        }
}

private enum class SourceGroup(val labelRu: String) {
    ALL("Все слова"),
    ADJ_PHRASE("Прил. и фразы"),
    STAGE("Этап (1–7)"),
    TAG("Тип термина"),
    SECTION("Мои разделы"),
    FAVORITES("Избранное")
}

@Composable
fun TrainingHubScreen(
    allWords: List<WordEntity>,
    customSections: List<CustomSectionSummary>,
    bestSprintStreak: Int,
    sessionLimit: SessionLimit,
    onLaunchFlashcards: (TrainingScope) -> Unit,
    onLaunchArticleSprint: (TrainingScope) -> Unit,
    onLaunchPictureQuiz: (TrainingScope) -> Unit,
    onLaunchHandsFreeAudio: (TrainingScope) -> Unit,
    onLaunchSpelling: (TrainingScope) -> Unit,
    onLaunchShadowing: (TrainingScope) -> Unit,
    onLaunchCaseGrammar: (TrainingScope) -> Unit,
    onOpenInteractiveSchematics: () -> Unit,
    onOpenAiDialog: () -> Unit,
    onOpenAiWorkshop: () -> Unit,
    onOpenVerbTrainer: () -> Unit,
    onOpenLexiconAnalysis: () -> Unit,
    modifier: Modifier = Modifier
) {
    var sourceGroup by remember { mutableStateOf(SourceGroup.ALL) }
    var chosenStage by remember { mutableStateOf(ProcessStage.STAGE_1) }
    var chosenTag by remember { mutableStateOf(TermTag.MATERIAL) }
    var chosenDifficulty by remember { mutableStateOf<DifficultyLevel?>(null) }
    var chosenSectionId by remember(customSections) {
        mutableStateOf(customSections.firstOrNull()?.section?.id)
    }

    val resolvedSection = remember(customSections, chosenSectionId) {
        customSections.firstOrNull { it.section.id == chosenSectionId } ?: customSections.firstOrNull()
    }

    val baseScope: TrainingScope = when (sourceGroup) {
        SourceGroup.ALL -> TrainingScope.All
        SourceGroup.ADJ_PHRASE -> TrainingScope.AdjectivesAndPhrases
        SourceGroup.STAGE -> TrainingScope.Stage(chosenStage)
        SourceGroup.TAG -> TrainingScope.Tag(chosenTag)
        SourceGroup.SECTION -> if (resolvedSection != null) {
            TrainingScope.CustomSection(
                sectionId = resolvedSection.section.id,
                titleRu = resolvedSection.section.titleRu,
                wordIds = resolvedSection.wordIds
            )
        } else {
            TrainingScope.All
        }
        SourceGroup.FAVORITES -> TrainingScope.DifficultAndFavorites
    }
    val activeScope: TrainingScope = remember(baseScope, chosenDifficulty) {
        if (chosenDifficulty == null) baseScope
        else TrainingScope.Filtered(baseScope, chosenDifficulty)
    }

    val baseScopedWords = remember(allWords, baseScope) { baseScope.filterWords(allWords) }
    val scopedWords = remember(allWords, activeScope) { activeScope.filterWords(allWords) }
    val nounCount = remember(scopedWords) { scopedWords.count { it.isEligibleForArticleSprint } }
    val adjPhraseCount = remember(allWords) {
        allWords.count { it.parsedKind == WordKind.ADJECTIVE || it.parsedKind == WordKind.PHRASE }
    }
    val verbCount = remember(allWords) { allWords.count { it.parsedType == com.example.data.model.WordType.VERB } }
    val difficultCount = remember(allWords) { allWords.count { it.isDifficultOrFavorite } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = stringResource(R.string.training_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.training_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Studio 3D Source Picker Card
            item {
                Sculpted3DCard(
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(15.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Источник слов",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val effectiveBatch = sessionLimit.maxCards?.let { minOf(scopedWords.size, it) } ?: scopedWords.size
                                Text(
                                    text = "Лимит сессии: $effectiveBatch из ${scopedWords.size} (${sessionLimit.labelRu})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = ArticleDerBlue.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, ArticleDerBlue.copy(alpha = 0.28f))
                            ) {
                                Text(
                                    text = "${activeScope.labelRu} (${scopedWords.size})",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = ArticleDerBlue,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        val visibleGroups = remember(customSections.isNotEmpty()) {
                            SourceGroup.entries.filter {
                                it != SourceGroup.SECTION || customSections.isNotEmpty()
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            items(visibleGroups, key = { it.name }) { group ->
                                val label = when (group) {
                                    SourceGroup.ALL -> "Все (${allWords.size})"
                                    SourceGroup.ADJ_PHRASE -> "Прил. и фразы ($adjPhraseCount)"
                                    SourceGroup.SECTION -> "Разделы (${customSections.size})"
                                    SourceGroup.FAVORITES -> "Избранное ($difficultCount)"
                                    else -> group.labelRu
                                }
                                val chipAccent = when (group) {
                                    SourceGroup.FAVORITES -> StudioGold
                                    SourceGroup.ADJ_PHRASE -> WordAdjTeal
                                    else -> ArticleDerBlue
                                }
                                Tactile3DChip(
                                    label = label,
                                    selected = sourceGroup == group,
                                    accentColor = chipAccent,
                                    leadingIcon = if (group == SourceGroup.FAVORITES) Icons.Rounded.Star else null,
                                    onClick = { sourceGroup = group },
                                    modifier = Modifier.testTag("training_source_${group.name.lowercase()}")
                                )
                            }
                        }

                        if (sourceGroup == SourceGroup.STAGE) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                items(ProcessStage.entries.sortedBy { it.stageNumber }, key = { it.name }) { stage ->
                                    val count = allWords.count { it.parsedStage == stage }
                                    Tactile3DChip(
                                        label = "${stage.shortChipRu} ($count)",
                                        selected = chosenStage == stage,
                                        accentColor = stage.accentColor(),
                                        onClick = { chosenStage = stage },
                                        modifier = Modifier.testTag("training_stage_${stage.stageNumber}")
                                    )
                                }
                            }
                        } else if (sourceGroup == SourceGroup.TAG) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                items(TermTag.entries.sortedBy { it.order }, key = { it.name }) { tag ->
                                    val count = allWords.count { it.parsedTermTag == tag }
                                    Tactile3DChip(
                                        label = "${tag.shortTitleRu} ($count)",
                                        selected = chosenTag == tag,
                                        accentColor = StudioIndigo,
                                        onClick = { chosenTag = tag },
                                        modifier = Modifier.testTag("training_tag_${tag.name.lowercase()}")
                                    )
                                }
                            }
                        } else if (sourceGroup == SourceGroup.SECTION && customSections.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                items(customSections, key = { it.section.id }) { summary ->
                                    Tactile3DChip(
                                        label = "${summary.section.titleRu} (${summary.wordCount})",
                                        selected = resolvedSection?.section?.id == summary.section.id,
                                        accentColor = parseSectionAccentColor(summary.section.accentHex),
                                        onClick = { chosenSectionId = summary.section.id },
                                        modifier = Modifier.testTag("training_section_${summary.section.id}")
                                    )
                                }
                            }
                        }

                        // Compact Difficulty Filter Row (База / Цех / Мастер)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            item {
                                Tactile3DChip(
                                    label = "Все уровни (${baseScopedWords.size})",
                                    selected = chosenDifficulty == null,
                                    accentColor = ArticleDerBlue,
                                    onClick = { chosenDifficulty = null },
                                    modifier = Modifier.testTag("training_diff_all")
                                )
                            }
                            items(DifficultyLevel.entries, key = { it.name }) { diff ->
                                val count = baseScopedWords.count { it.parsedDifficulty == diff }
                                Tactile3DChip(
                                    label = "${diff.labelRu} ($count)",
                                    selected = chosenDifficulty == diff,
                                    accentColor = diff.accentColor(),
                                    onClick = {
                                        chosenDifficulty = if (chosenDifficulty == diff) null else diff
                                    },
                                    modifier = Modifier.testTag("training_diff_${diff.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            // 2-Column 3D Bento Grid: Row 1 (Flashcards | Article Sprint)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BentoTrainingCard(
                        title = stringResource(R.string.training_mode_flashcards),
                        subtitle = "3D-переворот и SRS",
                        badgeText = "${scopedWords.size} карт.",
                        accent = ArticleDerBlue,
                        icon = Icons.Rounded.Style,
                        enabled = scopedWords.isNotEmpty(),
                        onClick = { onLaunchFlashcards(activeScope) },
                        testTagName = "mode_flashcards_card",
                        modifier = Modifier.weight(1f)
                    )
                    BentoTrainingCard(
                        title = stringResource(R.string.training_mode_sprint),
                        subtitle = "der / die / das",
                        badgeText = "Рекорд: $bestSprintStreak",
                        accent = ArticleDieRed,
                        icon = Icons.Rounded.Bolt,
                        enabled = nounCount > 0,
                        onClick = { onLaunchArticleSprint(activeScope) },
                        testTagName = "mode_sprint_card",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 2-Column 3D Bento Grid: Row 2 (Picture Quiz | Hands-Free Audio)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BentoTrainingCard(
                        title = stringResource(R.string.training_mode_quiz),
                        subtitle = "Выбор из 4 слов",
                        badgeText = "${scopedWords.size} слов",
                        accent = ArticleDasGreen,
                        icon = Icons.Rounded.Quiz,
                        enabled = scopedWords.isNotEmpty() && allWords.size >= 4,
                        onClick = { onLaunchPictureQuiz(activeScope) },
                        testTagName = "mode_quiz_card",
                        modifier = Modifier.weight(1f)
                    )
                    BentoTrainingCard(
                        title = "Аудио «Без рук»",
                        subtitle = "DE → пауза → RU",
                        badgeText = "TTS · ${scopedWords.size}",
                        accent = StudioGold,
                        icon = Icons.Rounded.Headphones,
                        enabled = scopedWords.isNotEmpty(),
                        onClick = { onLaunchHandsFreeAudio(activeScope) },
                        testTagName = "mode_hands_free_card",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 2-Column 3D Bento Grid: Row 3 (3D Schematics | AI Dialogs)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BentoTrainingCard(
                        title = "3D Схемы",
                        subtitle = "Детали по слоям",
                        badgeText = "4 схемы",
                        accent = ArticleDerBlue,
                        icon = Icons.Rounded.Layers,
                        enabled = true,
                        onClick = onOpenInteractiveSchematics,
                        testTagName = "mode_schematics_card",
                        modifier = Modifier.weight(1f)
                    )
                    BentoTrainingCard(
                        title = "ИИ-диалоги",
                        subtitle = "Цех и клиенты B1",
                        badgeText = "6 сценариев",
                        accent = StudioIndigo,
                        icon = Icons.Rounded.Forum,
                        enabled = true,
                        onClick = onOpenAiDialog,
                        testTagName = "mode_ai_dialog_card",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 2-Column 3D Bento Grid: Row 4 (Spelling & Komposita | AI Workshop)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BentoTrainingCard(
                        title = "Письмо · Komposita",
                        subtitle = "Сборка и ввод B1",
                        badgeText = "${scopedWords.size} слов",
                        accent = ArticleDasGreen,
                        icon = Icons.Rounded.EditNote,
                        enabled = scopedWords.isNotEmpty(),
                        onClick = { onLaunchSpelling(activeScope) },
                        testTagName = "mode_spelling_card",
                        modifier = Modifier.weight(1f)
                    )
                    BentoTrainingCard(
                        title = "ИИ-мастерская",
                        subtitle = "Разделы и аудит",
                        badgeText = "Gemini",
                        accent = StudioIndigo,
                        icon = Icons.Rounded.AutoAwesome,
                        enabled = true,
                        onClick = onOpenAiWorkshop,
                        testTagName = "mode_ai_workshop_card",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 2-Column 3D Bento Grid: Row 5 (Shadowing Pronunciation | Dativ/Akkusativ Cases)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BentoTrainingCard(
                        title = "Произношение",
                        subtitle = "Shadowing · Микрофон",
                        badgeText = "DE речь",
                        accent = StudioIndigo,
                        icon = Icons.Rounded.Mic,
                        enabled = scopedWords.isNotEmpty(),
                        onClick = { onLaunchShadowing(activeScope) },
                        testTagName = "mode_shadowing_card",
                        modifier = Modifier.weight(1f)
                    )
                    BentoTrainingCard(
                        title = "Падежи (Dat/Akk)",
                        subtitle = "Предлоги в цеху",
                        badgeText = "Cloze B1",
                        accent = StudioGold,
                        icon = Icons.Rounded.Rule,
                        enabled = true,
                        onClick = { onLaunchCaseGrammar(activeScope) },
                        testTagName = "mode_case_grammar_card",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 2-Column 3D Bento Grid: Row 6 (All Werbetechnik Verbs | Deep Word Analysis)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BentoTrainingCard(
                        title = "Все глаголы",
                        subtitle = "7 этапов · Perfekt · Команды",
                        badgeText = "$verbCount гл.",
                        accent = ArticleDieRed,
                        icon = Icons.Rounded.AutoStories,
                        enabled = true,
                        onClick = onOpenVerbTrainer,
                        testTagName = "mode_verb_trainer_card",
                        modifier = Modifier.weight(1f)
                    )
                    BentoTrainingCard(
                        title = "Анализ слов",
                        subtitle = "Корни · Род · Падежи",
                        badgeText = "${allWords.size} слов",
                        accent = StudioIndigo,
                        icon = Icons.Rounded.AccountTree,
                        enabled = true,
                        onClick = onOpenLexiconAnalysis,
                        testTagName = "mode_lexicon_analysis_card",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BentoTrainingCard(
    title: String,
    subtitle: String,
    badgeText: String,
    accent: Color,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier
) {
    Sculpted3DCard(
        cornerRadius = 22.dp,
        lipDepth = 4.dp,
        enabled = enabled,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp),
        modifier = modifier.testTag(testTagName)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 142.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Tactile3DIconBadge(
                    icon = icon,
                    containerColor = if (enabled) accent else accent.copy(alpha = 0.35f),
                    size = 46.dp,
                    iconSize = 23.dp,
                    cornerRadius = 14.dp
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = badgeText,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
