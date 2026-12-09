package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DifficultyLevel
import com.example.data.model.ProcessStage
import com.example.data.model.TermTag
import com.example.data.model.WordEntity
import com.example.data.model.WordKind
import com.example.ui.components.ArticleBadge
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.FavoriteStarButton
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.SpeakIconButton
import com.example.ui.components.SrsLevelDots
import com.example.ui.components.StudioCanvasBackground
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DChip
import com.example.ui.components.Tactile3DIconButton
import com.example.ui.components.TermTagBadge
import com.example.ui.components.WordVisual
import com.example.ui.components.WorkshopTermBadge
import com.example.ui.components.accentColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.WordAdjTeal
import com.example.ui.theme.accentColor
import com.example.ui.theme.readableAccentColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StageDetailScreen(
    stage: ProcessStage,
    stageWords: List<WordEntity>,
    fetchingWordIds: Set<Long>,
    canLaunchQuiz: Boolean,
    onBack: () -> Unit,
    onStudyStageFlashcards: (List<WordEntity>, String) -> Unit,
    onQuizStage: (List<WordEntity>, String) -> Unit,
    onSprintStage: (List<WordEntity>) -> Unit,
    onHandsFreeStage: (List<WordEntity>, String) -> Unit,
    onWordClick: (WordEntity) -> Unit,
    onToggleFavorite: (WordEntity) -> Unit,
    onSpeakText: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTag by remember { mutableStateOf<TermTag?>(null) }
    var selectedDifficulty by remember { mutableStateOf<DifficultyLevel?>(null) }

    val difficultyScopedWords = remember(stageWords, selectedDifficulty) {
        if (selectedDifficulty == null) stageWords
        else stageWords.filter { it.parsedDifficulty == selectedDifficulty }
    }
    val filteredWords = remember(difficultyScopedWords, selectedTag) {
        if (selectedTag == null) difficultyScopedWords
        else difficultyScopedWords.filter { it.parsedTermTag == selectedTag }
    }
    val adjAndPhraseWords = remember(difficultyScopedWords) {
        difficultyScopedWords.filter {
            it.parsedKind == WordKind.ADJECTIVE || it.parsedKind == WordKind.PHRASE
        }
    }
    val sprintEligibleNouns = remember(difficultyScopedWords) {
        difficultyScopedWords.filter { it.isEligibleForArticleSprint }
    }
    val difficultySuffix = selectedDifficulty?.let { " · ${it.labelRu}" } ?: ""
    val stageAccent = stage.accentColor()

    StudioCanvasBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    title = {
                        Column(modifier = Modifier.padding(start = 6.dp)) {
                            Text(
                                text = stage.titleRu,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stage.subtitleDe,
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = stageAccent
                            )
                        }
                    },
                    navigationIcon = {
                        Box(modifier = Modifier.padding(start = 12.dp)) {
                            Tactile3DIconButton(
                                onClick = onBack,
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.detail_back_cd),
                                size = 44.dp,
                                modifier = Modifier.testTag("stage_detail_back_button")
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
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1) Process Chain Card
                    item {
                        Sculpted3DCard(
                            cornerRadius = 22.dp,
                            contentPadding = PaddingValues(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Route,
                                        contentDescription = null,
                                        tint = stageAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Цепочка процесса",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = stageAccent
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    stage.workflowSteps.forEach { step ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onSpeakText(step.german) }
                                                .padding(vertical = 5.dp, horizontal = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(26.dp)
                                                    .clip(CircleShape)
                                                    .background(stageAccent.copy(alpha = 0.14f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = step.number.toString(),
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 11.sp,
                                                    color = stageAccent
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = step.german,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = step.russian,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Rounded.VolumeUp,
                                                contentDescription = "Озвучить шаг",
                                                tint = stageAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2) Difficulty Filter + Tactile 3D Actions (Flashcards, Quiz, Article Sprint, Audio, Adj & Phrases)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                item {
                                    Tactile3DChip(
                                        label = "Все уровни (${stageWords.size})",
                                        selected = selectedDifficulty == null,
                                        accentColor = stageAccent,
                                        onClick = { selectedDifficulty = null },
                                        modifier = Modifier.testTag("stage_diff_all")
                                    )
                                }
                                items(DifficultyLevel.entries, key = { it.name }) { diff ->
                                    val count = stageWords.count { it.parsedDifficulty == diff }
                                    if (count > 0) {
                                        Tactile3DChip(
                                            label = "${diff.labelRu} ($count)",
                                            selected = selectedDifficulty == diff,
                                            accentColor = diff.accentColor(),
                                            onClick = {
                                                selectedDifficulty = if (selectedDifficulty == diff) null else diff
                                            },
                                            modifier = Modifier.testTag("stage_diff_${diff.name.lowercase()}")
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Tactile3DButton(
                                    onClick = {
                                        onStudyStageFlashcards(
                                            difficultyScopedWords,
                                            "${stage.titleRu}$difficultySuffix"
                                        )
                                    },
                                    containerColor = stageAccent,
                                    enabled = difficultyScopedWords.isNotEmpty(),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 13.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("stage_study_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Style,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Учить (${difficultyScopedWords.size})",
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Tactile3DButton(
                                    onClick = {
                                        onQuizStage(
                                            difficultyScopedWords,
                                            "Тест · ${stage.shortChipRu}$difficultySuffix"
                                        )
                                    },
                                    variant = Tactile3DButtonVariant.Secondary,
                                    enabled = difficultyScopedWords.isNotEmpty() && canLaunchQuiz,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 13.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("stage_quiz_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Quiz,
                                        contentDescription = null,
                                        tint = stageAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Тест этапа",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Tactile3DButton(
                                    onClick = { onSprintStage(sprintEligibleNouns) },
                                    variant = Tactile3DButtonVariant.Secondary,
                                    enabled = sprintEligibleNouns.isNotEmpty(),
                                    lipDepth = 3.5.dp,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("stage_sprint_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = stageAccent,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Артикли (${sprintEligibleNouns.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Tactile3DButton(
                                    onClick = {
                                        onHandsFreeStage(
                                            difficultyScopedWords,
                                            "${stage.shortChipRu}$difficultySuffix"
                                        )
                                    },
                                    variant = Tactile3DButtonVariant.Secondary,
                                    enabled = difficultyScopedWords.isNotEmpty(),
                                    lipDepth = 3.5.dp,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("stage_handsfree_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Headphones,
                                        contentDescription = null,
                                        tint = stageAccent,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Аудио",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (adjAndPhraseWords.isNotEmpty()) {
                                Tactile3DButton(
                                    onClick = {
                                        onStudyStageFlashcards(
                                            adjAndPhraseWords,
                                            "Прил. и фразы · ${stage.shortChipRu}$difficultySuffix"
                                        )
                                    },
                                    variant = Tactile3DButtonVariant.Secondary,
                                    lipDepth = 3.5.dp,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("stage_adj_phrases_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = WordAdjTeal,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(7.dp))
                                    Text(
                                        text = "Прилагательные и фразы цеха (${adjAndPhraseWords.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // 3) Tag Filter Chips
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Слова этапа (${filteredWords.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    Tactile3DChip(
                                        label = "Все (${difficultyScopedWords.size})",
                                        selected = selectedTag == null,
                                        accentColor = stageAccent,
                                        onClick = { selectedTag = null }
                                    )
                                }
                                items(TermTag.entries.sortedBy { it.order }, key = { it.name }) { tag ->
                                    val count = difficultyScopedWords.count { it.parsedTermTag == tag }
                                    if (count > 0) {
                                        Tactile3DChip(
                                            label = "${tag.shortTitleRu} ($count)",
                                            selected = selectedTag == tag,
                                            accentColor = stageAccent,
                                            onClick = {
                                                selectedTag = if (selectedTag == tag) null else tag
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4) Word list
                    items(filteredWords, key = { it.id }) { word ->
                        StageWordCard(
                            word = word,
                            isAutoFetching = word.id in fetchingWordIds,
                            onClick = { onWordClick(word) },
                            onToggleFavorite = { onToggleFavorite(word) },
                            onSpeak = { onSpeakText(word.spokenGermanText) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StageWordCard(
    word: WordEntity,
    isAutoFetching: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSpeak: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val rawAccent = word.parsedType.accentColor()
    val accent = word.parsedType.readableAccentColor(isDark)
    val wordFontSize = when {
        word.germanWord.length > 22 -> 13.5.sp
        word.germanWord.length > 16 -> 14.5.sp
        else -> 16.sp
    }
    val wordLineHeight = when {
        word.germanWord.length > 22 -> 17.5.sp
        word.germanWord.length > 16 -> 19.sp
        else -> 21.sp
    }

    Sculpted3DCard(
        cornerRadius = 20.dp,
        lipDepth = 4.dp,
        onClick = onClick,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stage_word_card_${word.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(rawAccent)
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                WordVisual(
                    word = word,
                    isAutoFetching = isAutoFetching,
                    cornerRadius = 14.dp,
                    modifier = Modifier.size(68.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ArticleBadge(
                            wordType = word.parsedType,
                            filled = true,
                            modifier = Modifier.padding(top = 1.dp)
                        )
                        Text(
                            text = word.germanWord,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = wordFontSize,
                                lineHeight = wordLineHeight
                            ),
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            softWrap = true,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (word.grammarForm.isNotBlank()) {
                        Text(
                            text = word.grammarForm,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accent
                        )
                    }

                    Text(
                        text = word.russianTranslation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DifficultyBadge(difficulty = word.parsedDifficulty)
                        TermTagBadge(termTag = word.parsedTermTag)
                    }

                    if (word.workshopTerm.isNotBlank()) {
                        WorkshopTermBadge(workshopTerm = word.workshopTerm)
                    }

                    SrsLevelDots(
                        srsLevel = word.srsLevel,
                        accentColor = accent,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FavoriteStarButton(
                        isFavorite = word.isFavorite,
                        onClick = onToggleFavorite,
                        testTagName = "stage_star_${word.id}"
                    )
                    SpeakIconButton(
                        onClick = onSpeak,
                        accentColor = rawAccent,
                        testTagName = "stage_speak_${word.id}"
                    )
                }
            }
        }
    }
}
