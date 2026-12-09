package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.WordEntity
import com.example.ui.components.ArticleBadge
import com.example.ui.components.Recessed3DSegmentedControl
import com.example.ui.components.Recessed3DTray
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.SpeakIconButton
import com.example.ui.components.StudioCanvasBackground
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DChip
import com.example.ui.components.Tactile3DIconBadge
import com.example.ui.components.Tactile3DIconButton
import com.example.ui.components.ThreeDProgressBar
import com.example.ui.components.WordBreakdownPill
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalStudio3D
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioIndigo
import kotlin.random.Random

private enum class SpellingInputMode(val labelRu: String) {
    ASSEMBLE("Сборка"),
    TYPE("Ввод B1")
}

private enum class SpellingAnswerState {
    IDLE,
    CORRECT,
    WRONG
}

private val GERMAN_UMLAUT_KEYS = listOf("ä", "ö", "ü", "ß")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpellingTrainingScreen(
    cards: List<WordEntity>,
    title: String,
    onMarkMistake: (Long, Boolean) -> Unit,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var restartSeed by remember { mutableIntStateOf(0) }
    val sessionCards = remember(cards, restartSeed) {
        if (restartSeed == 0) cards else cards.shuffled()
    }

    var currentIndex by remember(sessionCards) { mutableIntStateOf(0) }
    var correctCount by remember(sessionCards) { mutableIntStateOf(0) }
    var inputMode by remember { mutableStateOf(SpellingInputMode.ASSEMBLE) }

    var typedInput by remember(currentIndex, sessionCards) { mutableStateOf("") }
    var selectedChunkIndices by remember(currentIndex, sessionCards) { mutableStateOf<List<Int>>(emptyList()) }
    var answerState by remember(currentIndex, sessionCards) { mutableStateOf(SpellingAnswerState.IDLE) }
    var usedHint by remember(currentIndex, sessionCards) { mutableStateOf(false) }

    val currentWord = sessionCards.getOrNull(currentIndex)
    val orderedChunks = remember(currentWord) {
        if (currentWord == null) emptyList() else buildSpellingChunks(currentWord)
    }
    val shuffledChunkOrder = remember(currentWord, restartSeed) {
        if (orderedChunks.size <= 1) {
            orderedChunks.indices.toList()
        } else {
            val rnd = Random((currentWord?.id ?: 0L) * 31L + restartSeed * 97L + 13L)
            var indices = orderedChunks.indices.toList().shuffled(rnd)
            if (indices == orderedChunks.indices.toList()) {
                indices = indices.reversed()
            }
            indices
        }
    }

    val assembledWord = remember(selectedChunkIndices, orderedChunks) {
        selectedChunkIndices.mapNotNull { orderedChunks.getOrNull(it) }.joinToString("")
    }

    fun checkCurrentAnswer() {
        val word = currentWord ?: return
        if (answerState != SpellingAnswerState.IDLE) return

        val candidate = when (inputMode) {
            SpellingInputMode.ASSEMBLE -> assembledWord
            SpellingInputMode.TYPE -> typedInput
        }
        if (candidate.isBlank()) return

        val isRight = isSpellingAnswerCorrect(candidate, word)
        if (isRight) {
            answerState = SpellingAnswerState.CORRECT
            if (!usedHint) {
                correctCount += 1
            }
            onMarkMistake(word.id, usedHint)
            onSpeak(word.spokenGermanText)
        } else {
            answerState = SpellingAnswerState.WRONG
            onMarkMistake(word.id, true)
        }
    }

    fun applyHint() {
        val word = currentWord ?: return
        if (answerState != SpellingAnswerState.IDLE) return
        usedHint = true

        when (inputMode) {
            SpellingInputMode.ASSEMBLE -> {
                // Keep valid prefix of selectedChunkIndices, then append next exact chunk
                var matchingPrefixLen = 0
                while (
                    matchingPrefixLen < selectedChunkIndices.size &&
                    matchingPrefixLen < orderedChunks.size &&
                    orderedChunks[selectedChunkIndices[matchingPrefixLen]] == orderedChunks[matchingPrefixLen]
                ) {
                    matchingPrefixLen++
                }
                val basePrefix = selectedChunkIndices.take(matchingPrefixLen)
                if (matchingPrefixLen < orderedChunks.size) {
                    val targetChunkText = orderedChunks[matchingPrefixLen]
                    val nextAvailableIdx = orderedChunks.indices.firstOrNull { idx ->
                        idx !in basePrefix && orderedChunks[idx] == targetChunkText
                    } ?: matchingPrefixLen
                    selectedChunkIndices = basePrefix + nextAvailableIdx
                }
            }
            SpellingInputMode.TYPE -> {
                val target = word.germanWord.trim()
                val current = typedInput.trimStart()
                var matchLen = 0
                while (
                    matchLen < current.length &&
                    matchLen < target.length &&
                    current[matchLen].equals(target[matchLen], ignoreCase = true)
                ) {
                    matchLen++
                }
                val revealLen = (matchLen + 2).coerceAtMost(target.length)
                typedInput = target.substring(0, revealLen)
            }
        }
    }

    fun goNext() {
        currentIndex += 1
    }

    StudioCanvasBackground(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Tactile3DIconButton(
                        onClick = onBack,
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Назад",
                        modifier = Modifier.testTag("spelling_back_button")
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (sessionCards.isNotEmpty()) {
                            val shownIdx = (currentIndex + 1).coerceAtMost(sessionCards.size)
                            Text(
                                text = "Слово $shownIdx из ${sessionCards.size} · Верно: $correctCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ArticleDasGreen.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ArticleDasGreen.copy(alpha = 0.28f))
                    ) {
                        Text(
                            text = "$correctCount/${sessionCards.size}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = ArticleDasGreen,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }

                if (sessionCards.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Sculpted3DCard(
                            contentPadding = PaddingValues(22.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Нет слов для тренировки письма",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Tactile3DButton(
                                    onClick = onBack,
                                    variant = Tactile3DButtonVariant.Primary
                                ) {
                                    Text("Вернуться", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else if (currentWord == null) {
                    // Completion summary
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Sculpted3DCard(
                            cornerRadius = 24.dp,
                            contentPadding = PaddingValues(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("spelling_summary_card")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Tactile3DIconBadge(
                                    icon = Icons.Rounded.EmojiEvents,
                                    containerColor = StudioGold,
                                    size = 64.dp,
                                    iconSize = 34.dp,
                                    cornerRadius = 18.dp
                                )
                                Text(
                                    text = "Тренировка письма завершена!",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                val accuracy = if (sessionCards.isNotEmpty()) {
                                    (correctCount * 100) / sessionCards.size
                                } else {
                                    0
                                }
                                Text(
                                    text = "Без подсказки верно: $correctCount из ${sessionCards.size} ($accuracy%)",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Tactile3DButton(
                                        onClick = {
                                            restartSeed += 1
                                            currentIndex = 0
                                            correctCount = 0
                                        },
                                        variant = Tactile3DButtonVariant.Secondary,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("spelling_restart_button")
                                    ) {
                                        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Ещё раз", fontWeight = FontWeight.Bold)
                                    }
                                    Tactile3DButton(
                                        onClick = onBack,
                                        variant = Tactile3DButtonVariant.Primary,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("spelling_done_button")
                                    ) {
                                        Text("Готово", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val progress = currentIndex.toFloat() / sessionCards.size.toFloat()
                    ThreeDProgressBar(
                        progress = progress,
                        fillColor = ArticleDasGreen,
                        height = 12.dp
                    )

                    Recessed3DSegmentedControl(
                        options = SpellingInputMode.entries,
                        selectedOption = inputMode,
                        labelProvider = { it.labelRu },
                        iconProvider = {
                            when (it) {
                                SpellingInputMode.ASSEMBLE -> Icons.Rounded.Extension
                                SpellingInputMode.TYPE -> Icons.Rounded.Keyboard
                            }
                        },
                        activeColor = ArticleDerBlue,
                        onSelect = { mode ->
                            if (answerState == SpellingAnswerState.IDLE) {
                                inputMode = mode
                            }
                        },
                        testTagPrefix = "spelling_mode"
                    )

                    // Scrollable main exercise area
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Prompt Card
                        Sculpted3DCard(
                            cornerRadius = 22.dp,
                            contentPadding = PaddingValues(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ArticleBadge(wordType = currentWord.parsedType)
                                    SpeakIconButton(
                                        onClick = { onSpeak(currentWord.spokenGermanText) },
                                        accentColor = ArticleDerBlue,
                                        contentDescription = "Прослушать подсказку",
                                        testTagName = "spelling_speak_button"
                                    )
                                }

                                Text(
                                    text = currentWord.russianTranslation,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                if (currentWord.workshopTerm.isNotBlank()) {
                                    Text(
                                        text = "В цеху: ${currentWord.workshopTerm}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (currentWord.exampleRu.isNotBlank()) {
                                    Text(
                                        text = "Контекст: ${currentWord.exampleRu}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Input Area: Assemble Komposita vs Manual B1 Typing
                        if (inputMode == SpellingInputMode.ASSEMBLE) {
                            val studio = LocalStudio3D.current
                            Recessed3DTray(
                                cornerRadius = 18.dp,
                                contentPadding = PaddingValues(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 76.dp)
                            ) {
                                if (selectedChunkIndices.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 52.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Соберите немецкое слово из блоков ниже",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = assembledWord,
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = when (answerState) {
                                                    SpellingAnswerState.CORRECT -> ArticleDasGreen
                                                    SpellingAnswerState.WRONG -> ArticleDieRed
                                                    SpellingAnswerState.IDLE -> MaterialTheme.colorScheme.onSurface
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (answerState == SpellingAnswerState.IDLE) {
                                                Tactile3DIconButton(
                                                    onClick = {
                                                        if (selectedChunkIndices.isNotEmpty()) {
                                                            selectedChunkIndices = selectedChunkIndices.dropLast(1)
                                                        }
                                                    },
                                                    icon = Icons.AutoMirrored.Rounded.Backspace,
                                                    contentDescription = "Удалить последний блок",
                                                    size = 44.dp,
                                                    iconSize = 18.dp,
                                                    containerColor = studio.cardSurface,
                                                    modifier = Modifier.testTag("spelling_backspace_chunk")
                                                )
                                            }
                                        }

                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            selectedChunkIndices.forEachIndexed { pos, chunkIdx ->
                                                val piece = orderedChunks.getOrNull(chunkIdx).orEmpty()
                                                Tactile3DChip(
                                                    label = piece,
                                                    selected = true,
                                                    accentColor = when (answerState) {
                                                        SpellingAnswerState.CORRECT -> ArticleDasGreen
                                                        SpellingAnswerState.WRONG -> ArticleDieRed
                                                        SpellingAnswerState.IDLE -> ArticleDerBlue
                                                    },
                                                    onClick = {
                                                        if (answerState == SpellingAnswerState.IDLE) {
                                                            selectedChunkIndices = selectedChunkIndices.filterIndexed { i, _ -> i != pos }
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Available Komposita / syllable tiles
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                shuffledChunkOrder.forEach { chunkIdx ->
                                    val isUsed = chunkIdx in selectedChunkIndices
                                    if (!isUsed) {
                                        val piece = orderedChunks[chunkIdx]
                                        Tactile3DChip(
                                            label = piece,
                                            selected = false,
                                            accentColor = StudioIndigo,
                                            onClick = {
                                                if (answerState == SpellingAnswerState.IDLE) {
                                                    selectedChunkIndices = selectedChunkIndices + chunkIdx
                                                }
                                            },
                                            modifier = Modifier.testTag("spelling_tile_$chunkIdx")
                                        )
                                    }
                                }
                            }
                        } else {
                            // Manual B1 keyboard input + German umlaut quick keys
                            val studio = LocalStudio3D.current
                            OutlinedTextField(
                                value = typedInput,
                                onValueChange = {
                                    if (answerState == SpellingAnswerState.IDLE) {
                                        typedInput = it
                                    }
                                },
                                enabled = answerState == SpellingAnswerState.IDLE,
                                singleLine = true,
                                label = { Text("Введите немецкое слово (без артикля или с ним)") },
                                placeholder = { Text("Например: Leuchtkasten") },
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = studio.cardSurface,
                                    unfocusedContainerColor = studio.cardSurface,
                                    focusedBorderColor = ArticleDerBlue,
                                    unfocusedBorderColor = studio.cardBorder
                                ),
                                keyboardOptions = KeyboardOptions(
                                    capitalization = if (currentWord.parsedType.hasArticle) {
                                        KeyboardCapitalization.Words
                                    } else {
                                        KeyboardCapitalization.None
                                    },
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { checkCurrentAnswer() }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("spelling_text_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GERMAN_UMLAUT_KEYS.forEach { umlaut ->
                                    Tactile3DButton(
                                        onClick = {
                                            if (answerState == SpellingAnswerState.IDLE) {
                                                typedInput += umlaut
                                            }
                                        },
                                        variant = Tactile3DButtonVariant.Secondary,
                                        enabled = answerState == SpellingAnswerState.IDLE,
                                        cornerRadius = 14.dp,
                                        lipDepth = 3.5.dp,
                                        contentPadding = PaddingValues(vertical = 10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("spelling_umlaut_$umlaut")
                                    ) {
                                        Text(
                                            text = umlaut,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 17.sp
                                        )
                                    }
                                }
                            }
                        }

                        // Result feedback card
                        if (answerState != SpellingAnswerState.IDLE) {
                            val isCorrect = answerState == SpellingAnswerState.CORRECT
                            val bannerAccent = if (isCorrect) ArticleDasGreen else ArticleDieRed
                            Sculpted3DCard(
                                cornerRadius = 20.dp,
                                borderColor = bannerAccent.copy(alpha = 0.45f),
                                contentPadding = PaddingValues(15.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("spelling_feedback_card")
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                                            contentDescription = null,
                                            tint = bannerAccent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = if (isCorrect) {
                                                if (usedHint) "Верно (с подсказкой)" else "Точно! Отлично!"
                                            } else {
                                                "Есть ошибка — запомните написание"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = bannerAccent
                                        )
                                    }
                                    Text(
                                        text = currentWord.fullGermanDisplay,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (currentWord.grammarForm.isNotBlank()) {
                                        Text(
                                            text = currentWord.grammarForm,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (currentWord.breakdown.isNotBlank()) {
                                        WordBreakdownPill(
                                            breakdown = currentWord.breakdown,
                                            accentColor = bannerAccent
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    // Bottom Action Bar
                    if (answerState == SpellingAnswerState.IDLE) {
                        val hasInput = when (inputMode) {
                            SpellingInputMode.ASSEMBLE -> selectedChunkIndices.isNotEmpty()
                            SpellingInputMode.TYPE -> typedInput.isNotBlank()
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Tactile3DButton(
                                onClick = { applyHint() },
                                variant = Tactile3DButtonVariant.Secondary,
                                modifier = Modifier
                                    .weight(0.42f)
                                    .testTag("spelling_hint_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = StudioGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Подсказка", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            Tactile3DButton(
                                onClick = { checkCurrentAnswer() },
                                variant = Tactile3DButtonVariant.Green,
                                enabled = hasInput,
                                modifier = Modifier
                                    .weight(0.58f)
                                    .testTag("spelling_check_button")
                            ) {
                                Text("Проверить", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    } else {
                        val isLast = currentIndex >= sessionCards.lastIndex
                        Tactile3DButton(
                            onClick = { goNext() },
                            variant = Tactile3DButtonVariant.Primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("spelling_next_button")
                        ) {
                            Text(
                                text = if (isLast) "Показать итоги" else "Следующее слово",
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun isSpellingAnswerCorrect(candidate: String, word: WordEntity): Boolean {
    val cleanCandidate = candidate.trim().replace(Regex("\\s+"), " ")
    val cleanTarget = word.germanWord.trim().replace(Regex("\\s+"), " ")
    val cleanFull = word.fullGermanDisplay.trim().replace(Regex("\\s+"), " ")
    return cleanCandidate.equals(cleanTarget, ignoreCase = true) ||
        cleanCandidate.equals(cleanFull, ignoreCase = true)
}

/**
 * Splits a German term into tactile Komposita / syllable chunks whose concatenation
 * reconstructs word.germanWord cleanly.
 */
private fun buildSpellingChunks(word: WordEntity): List<String> {
    val target = word.germanWord.trim()
    if (target.length <= 4) return listOf(target)

    // 1. Try reconstructing from explicit Komposita breakdown ("Leucht + der Kasten")
    if (word.breakdown.contains("+")) {
        val rawParts = word.breakdown
            .split("+")
            .map { part ->
                part.trim()
                    .replace(Regex("^(der|die|das|den|dem|ein|eine)\\s+", RegexOption.IGNORE_CASE), "")
                    .replace(Regex("\\s*\\(.*?\\)"), "")
                    .trim()
            }
            .filter { it.isNotEmpty() }

        if (rawParts.size >= 2) {
            val matchedChunks = mutableListOf<String>()
            var cursor = 0
            var allMatched = true
            for (part in rawParts) {
                if (cursor + part.length <= target.length &&
                    target.substring(cursor, cursor + part.length).equals(part, ignoreCase = true)
                ) {
                    matchedChunks += target.substring(cursor, cursor + part.length)
                    cursor += part.length
                } else {
                    allMatched = false
                    break
                }
            }
            if (allMatched && cursor == target.length) {
                return matchedChunks
            }
        }
    }

    // 2. If multi-word phrase, split preserving spaces on subsequent words
    if (target.contains(" ")) {
        val words = target.split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.size >= 2) {
            return words.mapIndexed { idx, w -> if (idx == 0) w else " $w" }
        }
    }

    // 3. Fallback: split single word into balanced 3–5 character chunks
    val targetChunkCount = when {
        target.length <= 7 -> 2
        target.length <= 12 -> 3
        target.length <= 17 -> 4
        else -> 5
    }
    val chunks = mutableListOf<String>()
    var start = 0
    for (i in 0 until targetChunkCount) {
        val remainingChars = target.length - start
        val remainingParts = targetChunkCount - i
        val len = if (i == targetChunkCount - 1) {
            remainingChars
        } else {
            (remainingChars + remainingParts - 1) / remainingParts
        }
        if (len > 0) {
            chunks += target.substring(start, start + len)
            start += len
        }
    }
    return chunks.ifEmpty { listOf(target) }
}
