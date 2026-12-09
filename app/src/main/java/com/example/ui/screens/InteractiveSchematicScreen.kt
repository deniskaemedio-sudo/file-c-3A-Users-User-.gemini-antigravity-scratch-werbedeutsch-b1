package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.SchematicHotspot
import com.example.data.model.WerbeSchematicsCatalog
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
import com.example.ui.components.Tactile3DIconButton
import com.example.ui.components.WordBreakdownPill
import com.example.ui.components.WorkshopTermBadge
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalStudio3D
import com.example.ui.theme.accentColor
import com.example.ui.theme.readableAccentColor

private enum class SchematicInteractionMode(val labelRu: String) {
    EXPLORE("Изучение"),
    QUIZ("Тест на схеме")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InteractiveSchematicScreen(
    allWords: List<WordEntity>,
    initialSchematicId: String? = null,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onOpenWordInDictionary: (wordId: Long, schematicId: String) -> Unit,
    onAddHotspotToDictionary: (SchematicHotspot) -> Unit
) {
    BackHandler(onBack = onBack)

    val schematics = WerbeSchematicsCatalog.allSchematics
    var activeSchematicIndex by remember(initialSchematicId) {
        val found = schematics.indexOfFirst { it.id == initialSchematicId }
        mutableIntStateOf(if (found >= 0) found else 0)
    }
    val schematic = schematics[activeSchematicIndex]

    var mode by remember { mutableStateOf(SchematicInteractionMode.EXPLORE) }
    var selectedHotspotId by remember(schematic.id) {
        mutableStateOf(schematic.hotspots.firstOrNull()?.id)
    }

    var quizQueue by remember(schematic.id, mode) {
        mutableStateOf(schematic.hotspots.shuffled())
    }
    var quizIndex by remember(schematic.id, mode) { mutableIntStateOf(0) }
    var solvedIds by remember(schematic.id, mode) { mutableStateOf<Set<String>>(emptySet()) }
    var wrongTapMessage by remember(schematic.id, mode) { mutableStateOf<String?>(null) }
    var wrongPinId by remember(schematic.id, mode) { mutableStateOf<String?>(null) }
    var mistakesCount by remember(schematic.id, mode) { mutableIntStateOf(0) }
    var quizPromptInGerman by remember { mutableStateOf(true) }

    val wordsByGermanLower = remember(allWords) {
        allWords.associateBy { it.germanWord.trim().lowercase() }
    }

    val selectedHotspot = remember(schematic, selectedHotspotId) {
        schematic.hotspots.firstOrNull { it.id == selectedHotspotId }
            ?: schematic.hotspots.firstOrNull()
    }
    val currentQuizTarget = quizQueue.getOrNull(quizIndex)
    val isQuizFinished = mode == SchematicInteractionMode.QUIZ && quizIndex >= quizQueue.size

    fun restartQuiz() {
        quizQueue = schematic.hotspots.shuffled()
        quizIndex = 0
        solvedIds = emptySet()
        wrongTapMessage = null
        wrongPinId = null
        mistakesCount = 0
    }

    StudioCanvasBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    title = {
                        Column(modifier = Modifier.padding(start = 6.dp)) {
                            Text(
                                text = "3D Взрыв-схемы",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Explosionszeichnungen · Werbetechnik",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                modifier = Modifier.testTag("schematic_back_button")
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
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1) Tactile 3D Construction selector chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(schematics.indices.toList(), key = { schematics[it].id }) { idx ->
                            val item = schematics[idx]
                            Tactile3DChip(
                                label = item.shortChipRu,
                                selected = idx == activeSchematicIndex,
                                accentColor = ArticleDerBlue,
                                leadingIcon = Icons.Rounded.Layers,
                                onClick = { activeSchematicIndex = idx },
                                modifier = Modifier.testTag("schematic_tab_${item.id}")
                            )
                        }
                    }

                    // 2) Recessed 3D Segmented Mode Switcher
                    Recessed3DSegmentedControl(
                        options = SchematicInteractionMode.entries,
                        selectedOption = mode,
                        labelProvider = { it.labelRu },
                        iconProvider = {
                            if (it == SchematicInteractionMode.EXPLORE) Icons.Rounded.TouchApp
                            else Icons.Rounded.Quiz
                        },
                        onSelect = { tabMode ->
                            mode = tabMode
                            if (tabMode == SchematicInteractionMode.QUIZ) restartQuiz()
                        },
                        testTagPrefix = "schematic_mode"
                    )

                    // 3) Quiz Prompt Banner
                    if (mode == SchematicInteractionMode.QUIZ) {
                        if (isQuizFinished) {
                            SchematicQuizSummaryCard(
                                total = quizQueue.size,
                                mistakes = mistakesCount,
                                hasNextSchematic = activeSchematicIndex < schematics.lastIndex,
                                onRestart = { restartQuiz() },
                                onNextSchematic = {
                                    activeSchematicIndex = (activeSchematicIndex + 1) % schematics.size
                                    restartQuiz()
                                }
                            )
                        } else if (currentQuizTarget != null) {
                            SchematicQuizPromptCard(
                                target = currentQuizTarget,
                                stepIndex = quizIndex + 1,
                                total = quizQueue.size,
                                promptInGerman = quizPromptInGerman,
                                wrongTapMessage = wrongTapMessage,
                                onTogglePromptLang = { quizPromptInGerman = !quizPromptInGerman },
                                onSpeak = { onSpeak(currentQuizTarget.fullGermanDisplay) }
                            )
                        }
                    }

                    // 4) Studio 3D Frame for Interactive 16:9 Exploded View Blueprint
                    Sculpted3DCard(
                        cornerRadius = 24.dp,
                        lipDepth = 4.5.dp,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .background(Color(0xFFEDEDED))
                            ) {
                                val boxW = maxWidth
                                val boxH = maxHeight
                                val touchSize = 48.dp

                                Image(
                                    painter = painterResource(id = schematic.drawableRes),
                                    contentDescription = "${schematic.titleRu} — ${schematic.titleDe}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )

                                schematic.hotspots.forEach { hotspot ->
                                    val isSelected = mode == SchematicInteractionMode.EXPLORE &&
                                        hotspot.id == selectedHotspot?.id
                                    val isSolved = mode == SchematicInteractionMode.QUIZ &&
                                        hotspot.id in solvedIds
                                    val isWrong = mode == SchematicInteractionMode.QUIZ &&
                                        hotspot.id == wrongPinId

                                    val pinColor = when {
                                        mode == SchematicInteractionMode.EXPLORE -> hotspot.wordType.accentColor()
                                        isSolved -> ArticleDasGreen
                                        isWrong -> ArticleDieRed
                                        else -> Color(0xFF1F2937)
                                    }

                                    val pinX = (boxW * hotspot.xPercent) - (touchSize / 2)
                                    val pinY = (boxH * hotspot.yPercent) - (touchSize / 2)

                                    Box(
                                        modifier = Modifier
                                            .offset(x = pinX, y = pinY)
                                            .size(touchSize)
                                            .clip(CircleShape)
                                            .clickable {
                                                if (mode == SchematicInteractionMode.EXPLORE) {
                                                    selectedHotspotId = hotspot.id
                                                    onSpeak(hotspot.fullGermanDisplay)
                                                } else if (!isQuizFinished && currentQuizTarget != null && !isSolved) {
                                                    if (hotspot.id == currentQuizTarget.id) {
                                                        solvedIds = solvedIds + hotspot.id
                                                        wrongTapMessage = null
                                                        wrongPinId = null
                                                        onSpeak(hotspot.fullGermanDisplay)
                                                        quizIndex += 1
                                                    } else {
                                                        mistakesCount += 1
                                                        wrongPinId = hotspot.id
                                                        wrongTapMessage = "Это «${hotspot.fullGermanDisplay}» (${hotspot.russianTranslation}). Попробуй другую деталь!"
                                                    }
                                                }
                                            }
                                            .testTag("hotspot_pin_${hotspot.id}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        HotspotPin(
                                            number = hotspot.layerNumber,
                                            color = pinColor,
                                            isSelected = isSelected,
                                            isSolved = isSolved
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${schematic.titleRu} · ${schematic.titleDe}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = schematic.subtitleRu,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                                SpeakIconButton(
                                    onClick = { onSpeak(schematic.titleDe) },
                                    accentColor = ArticleDerBlue,
                                    testTagName = "schematic_speak_title"
                                )
                            }
                        }
                    }

                    // 5) Selected Part Inspector Card + Sequential Layer List
                    if (mode == SchematicInteractionMode.EXPLORE && selectedHotspot != null) {
                        val matchingWord = wordsByGermanLower[selectedHotspot.germanWord.trim().lowercase()]
                        AnimatedContent(
                            targetState = selectedHotspot,
                            label = "hotspot_inspector"
                        ) { activePart ->
                            HotspotDetailCard(
                                hotspot = activePart,
                                matchedWord = matchingWord,
                                onSpeak = onSpeak,
                                onOpenInDictionary = { wordId ->
                                    onOpenWordInDictionary(wordId, schematic.id)
                                },
                                onAddToDictionary = {
                                    onAddHotspotToDictionary(activePart)
                                }
                            )
                        }

                        Sculpted3DCard(
                            cornerRadius = 22.dp,
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Слои конструкции (${schematic.hotspots.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                                schematic.hotspots.forEach { part ->
                                    val isCurrent = part.id == selectedHotspot.id
                                    val isDark = LocalIsDarkTheme.current
                                    val partAccent = part.wordType.readableAccentColor(isDark)
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isCurrent) partAccent.copy(alpha = 0.12f)
                                        else Color.Transparent,
                                        border = if (isCurrent) BorderStroke(1.dp, partAccent.copy(alpha = 0.35f)) else null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable {
                                                selectedHotspotId = part.id
                                                onSpeak(part.fullGermanDisplay)
                                            }
                                            .testTag("schematic_layer_row_${part.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(part.wordType.accentColor()),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = part.layerNumber.toString(),
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 12.sp,
                                                    color = Color.White
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = part.fullGermanDisplay,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = part.russianTranslation,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Rounded.VolumeUp,
                                                contentDescription = "Озвучить деталь",
                                                tint = partAccent,
                                                modifier = Modifier.size(18.dp)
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

@Composable
private fun HotspotPin(
    number: Int,
    color: Color,
    isSelected: Boolean,
    isSolved: Boolean
) {
    val studio = LocalStudio3D.current
    val infiniteTransition = rememberInfiniteTransition(label = "pin_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isSelected) 1.55f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(contentAlignment = Alignment.Center) {
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.28f))
            )
        }
        Box(
            modifier = Modifier
                .size(if (isSelected) 32.dp else 28.dp)
                .shadow(
                    elevation = if (isSelected) 8.dp else 4.dp,
                    shape = CircleShape,
                    ambientColor = studio.shadowAmbient,
                    spotColor = studio.shadowSpot
                )
                .clip(CircleShape)
                .background(color)
                .border(
                    width = 2.5.dp,
                    color = Color.White,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSolved) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Угадано",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Text(
                    text = number.toString(),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (isSelected) 12.sp else 11.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun HotspotDetailCard(
    hotspot: SchematicHotspot,
    matchedWord: WordEntity?,
    onSpeak: (String) -> Unit,
    onOpenInDictionary: (Long) -> Unit,
    onAddToDictionary: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val accent = hotspot.wordType.accentColor()
    val readableAccent = hotspot.wordType.readableAccentColor(isDark)

    Sculpted3DCard(
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accent
                    ) {
                        Text(
                            text = "Слой ${hotspot.layerNumber}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    ArticleBadge(wordType = hotspot.wordType, filled = true)
                    if (hotspot.grammarForm.isNotBlank()) {
                        Text(
                            text = hotspot.grammarForm,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = readableAccent
                        )
                    }
                }
                SpeakIconButton(
                    onClick = { onSpeak(hotspot.fullGermanDisplay) },
                    accentColor = accent,
                    testTagName = "hotspot_detail_speak"
                )
            }

            Text(
                text = hotspot.germanWord,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = hotspot.russianTranslation,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (hotspot.workshopTerm.isNotBlank()) {
                WorkshopTermBadge(workshopTerm = hotspot.workshopTerm)
            }

            if (hotspot.breakdown.isNotBlank()) {
                WordBreakdownPill(
                    breakdown = hotspot.breakdown,
                    accentColor = readableAccent
                )
            }

            if (hotspot.exampleDe.isNotBlank()) {
                Recessed3DTray(
                    cornerRadius = 14.dp,
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = hotspot.exampleDe,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (hotspot.exampleRu.isNotBlank()) {
                            Text(
                                text = hotspot.exampleRu,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Tactile3DButton(
                    onClick = { onSpeak(hotspot.fullGermanDisplay) },
                    containerColor = accent,
                    contentColor = Color.White,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Озвучить", fontWeight = FontWeight.ExtraBold, maxLines = 1)
                }

                if (matchedWord != null) {
                    Tactile3DButton(
                        onClick = { onOpenInDictionary(matchedWord.id) },
                        variant = Tactile3DButtonVariant.Secondary,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hotspot_open_dict_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = ArticleDerBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "В словаре",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                } else {
                    Tactile3DButton(
                        onClick = onAddToDictionary,
                        variant = Tactile3DButtonVariant.Secondary,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hotspot_add_dict_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = ArticleDerBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "В словарь",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SchematicQuizPromptCard(
    target: SchematicHotspot,
    stepIndex: Int,
    total: Int,
    promptInGerman: Boolean,
    wrongTapMessage: String?,
    onTogglePromptLang: () -> Unit,
    onSpeak: () -> Unit
) {
    Sculpted3DCard(
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Найди деталь на 3D-схеме ($stepIndex / $total)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = ArticleDerBlue
                )
                Tactile3DChip(
                    label = if (promptInGerman) "DE" else "RU",
                    selected = true,
                    accentColor = ArticleDerBlue,
                    onClick = onTogglePromptLang
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (promptInGerman) target.fullGermanDisplay else target.russianTranslation,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (promptInGerman) {
                    SpeakIconButton(
                        onClick = onSpeak,
                        accentColor = ArticleDerBlue,
                        testTagName = "schematic_quiz_speak"
                    )
                }
            }

            if (wrongTapMessage != null) {
                Text(
                    text = wrongTapMessage,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ArticleDieRed
                )
            }
        }
    }
}

@Composable
private fun SchematicQuizSummaryCard(
    total: Int,
    mistakes: Int,
    hasNextSchematic: Boolean,
    onRestart: () -> Unit,
    onNextSchematic: () -> Unit
) {
    Sculpted3DCard(
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = ArticleDasGreen,
                    modifier = Modifier.size(30.dp)
                )
                Column {
                    Text(
                        text = "Все $total деталей найдены!",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (mistakes == 0) "Идеально — без единой ошибки!" else "Ошибок: $mistakes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Tactile3DButton(
                    onClick = onRestart,
                    variant = Tactile3DButtonVariant.Secondary,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ещё раз", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
                Tactile3DButton(
                    onClick = onNextSchematic,
                    variant = Tactile3DButtonVariant.Green,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        if (hasNextSchematic) "Следующая" else "Сначала",
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
