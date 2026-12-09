package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ReviewRating
import com.example.data.model.WordEntity
import com.example.ui.components.ArticleBadge
import com.example.ui.components.FavoriteStarButton
import com.example.ui.components.Recessed3DTray
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.SpeakIconButton
import com.example.ui.components.StudioCanvasBackground
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DChip
import com.example.ui.components.Tactile3DIconButton
import com.example.ui.components.ThreeDProgressBar
import com.example.ui.components.WordBreakdownPill
import com.example.ui.components.WordVisual
import com.example.ui.components.WorkshopTermBadge
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalStudio3D
import com.example.ui.theme.StudioGold
import com.example.ui.theme.accentColor
import com.example.ui.theme.readableAccentColor
import kotlin.math.PI
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardsSessionScreen(
    initialCards: List<WordEntity>,
    allWordsMap: Map<Long, WordEntity>,
    germanFirst: Boolean,
    title: String,
    onToggleGermanFirst: (Boolean) -> Unit,
    onRateWord: (Long, ReviewRating) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var deck by remember(initialCards) { mutableStateOf(initialCards.shuffled()) }
    var index by remember(initialCards) { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }
    var reviewedCount by remember { mutableIntStateOf(0) }
    var knownCount by remember { mutableIntStateOf(0) }
    var requeuedIds by remember(initialCards) { mutableStateOf<Set<Long>>(emptySet()) }
    var requeueCountById by remember(initialCards) { mutableStateOf<Map<Long, Int>>(emptyMap()) }

    val isDone = deck.isEmpty() || index >= deck.size
    val currentCard = if (!isDone) {
        val base = deck[index]
        allWordsMap[base.id] ?: base
    } else null
    val isRequeuedCard = currentCard != null && currentCard.id in requeuedIds

    // Genuine 3D spring flip physics
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = 220f
        ),
        label = "flashcard_flip"
    )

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
                            if (!isDone) {
                                Text(
                                    text = "Карточка ${index + 1} из ${deck.size}",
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
                                modifier = Modifier.testTag("flashcards_back_button")
                            )
                        }
                    },
                    actions = {
                        Tactile3DChip(
                            label = if (germanFirst) "DE → RU" else "RU → DE",
                            selected = germanFirst,
                            accentColor = ArticleDerBlue,
                            leadingIcon = Icons.Rounded.SwapHoriz,
                            onClick = { onToggleGermanFirst(!germanFirst) },
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .testTag("flashcards_direction_toggle")
                        )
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
                if (isDone || currentCard == null) {
                    FlashcardSessionSummary(
                        reviewedCount = reviewedCount,
                        knownCount = knownCount,
                        onRestart = {
                            deck = initialCards.shuffled()
                            index = 0
                            isFlipped = false
                            reviewedCount = 0
                            knownCount = 0
                            requeuedIds = emptySet()
                            requeueCountById = emptyMap()
                        },
                        onBack = onBack
                    )
                } else {
                    val studio = LocalStudio3D.current
                    val isDark = LocalIsDarkTheme.current
                    val accent = currentCard.parsedType.accentColor()
                    val readableAccent = currentCard.parsedType.readableAccentColor(isDark)
                    val isBackVisible = rotation > 90f
                    val cardShape = RoundedCornerShape(26.dp)
                    val glareIntensity = sin((rotation.coerceIn(0f, 180f) * PI / 180.0)).toFloat().coerceIn(0f, 1f)
                    val lipDepth = 5.dp

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ThreeDProgressBar(
                            progress = (index + 1).toFloat() / deck.size.toFloat(),
                            height = 12.dp,
                            fillColor = if (isBackVisible) accent else ArticleDerBlue
                        )

                        // Genuine 3D Flippable Studio Acrylic Flashcard with thickness lip + sheen
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .graphicsLayer {
                                    rotationY = rotation
                                    cameraDistance = 14f * density
                                }
                                .clickable {
                                    val nextFlipped = !isFlipped
                                    isFlipped = nextFlipped
                                    if (nextFlipped) {
                                        onSpeak(currentCard.spokenGermanText)
                                    }
                                }
                                .testTag("flashcard_surface")
                        ) {
                            // Bottom 3D lip simulating physical card thickness
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .padding(top = lipDepth)
                                    .shadow(
                                        elevation = 10.dp,
                                        shape = cardShape,
                                        ambientColor = studio.shadowAmbient,
                                        spotColor = studio.shadowSpot
                                    )
                                    .clip(cardShape)
                                    .background(if (isBackVisible) accent.copy(alpha = 0.55f) else studio.cardLip)
                            )

                            // Elevated card surface
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .padding(bottom = lipDepth)
                                    .clip(cardShape)
                                    .background(studio.cardSurface)
                                    .border(
                                        border = BorderStroke(
                                            width = if (isBackVisible) 2.dp else 1.dp,
                                            color = if (isBackVisible) accent.copy(alpha = 0.55f) else studio.cardBorder
                                        ),
                                        shape = cardShape
                                    )
                            ) {
                                if (!isBackVisible) {
                                    // FRONT SIDE
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = "${currentCard.parsedStage.shortChipRu} · ${currentCard.parsedTermTag.shortTitleRu}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (isRequeuedCard) {
                                                    Text(
                                                        text = "Повтор в сессии",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = StudioGold
                                                    )
                                                }
                                            }
                                            FavoriteStarButton(
                                                isFavorite = currentCard.isFavorite,
                                                onClick = { onToggleFavorite(currentCard.id) },
                                                testTagName = "flashcard_star_front"
                                            )
                                        }

                                        WordVisual(
                                            word = currentCard,
                                            cornerRadius = 18.dp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(200.dp)
                                        )

                                        val frontText = if (germanFirst) currentCard.germanWord else currentCard.russianTranslation
                                        Text(
                                            text = frontText,
                                            style = if (frontText.length > 18) {
                                                MaterialTheme.typography.headlineSmall
                                            } else {
                                                MaterialTheme.typography.headlineMedium
                                            },
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            maxLines = 3
                                        )

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Flip,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = stringResource(R.string.flash_tap_to_flip),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                } else {
                                    // BACK SIDE (counter-rotated 180deg)
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer { rotationY = 180f }
                                            .verticalScroll(rememberScrollState())
                                            .padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                ArticleBadge(wordType = currentCard.parsedType, filled = true)
                                                if (currentCard.grammarForm.isNotBlank()) {
                                                    Text(
                                                        text = currentCard.grammarForm,
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = readableAccent
                                                    )
                                                }
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                FavoriteStarButton(
                                                    isFavorite = currentCard.isFavorite,
                                                    onClick = { onToggleFavorite(currentCard.id) },
                                                    testTagName = "flashcard_star_back"
                                                )
                                                SpeakIconButton(
                                                    onClick = { onSpeak(currentCard.spokenGermanText) },
                                                    accentColor = accent,
                                                    testTagName = "flashcard_speak_button"
                                                )
                                            }
                                        }

                                        Text(
                                            text = currentCard.germanWord,
                                            style = if (currentCard.germanWord.length > 18) {
                                                MaterialTheme.typography.headlineMedium
                                            } else {
                                                MaterialTheme.typography.headlineLarge
                                            },
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 3
                                        )

                                        Text(
                                            text = currentCard.russianTranslation,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        if (currentCard.workshopTerm.isNotBlank()) {
                                            WorkshopTermBadge(workshopTerm = currentCard.workshopTerm)
                                        }

                                        if (currentCard.breakdown.isNotBlank()) {
                                            WordBreakdownPill(
                                                breakdown = currentCard.breakdown,
                                                accentColor = readableAccent
                                            )
                                        }

                                        if (currentCard.exampleDe.isNotBlank()) {
                                            Recessed3DTray(
                                                cornerRadius = 15.dp,
                                                contentPadding = PaddingValues(14.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "Пример B1",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = readableAccent
                                                        )
                                                        SpeakIconButton(
                                                            onClick = { onSpeak(currentCard.exampleDe) },
                                                            accentColor = accent,
                                                            testTagName = "flashcard_speak_example"
                                                        )
                                                    }
                                                    Text(
                                                        text = currentCard.exampleDe,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    if (currentCard.exampleRu.isNotBlank()) {
                                                        Text(
                                                            text = currentCard.exampleRu,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Specular studio light sweep during 3D flip
                                if (glareIntensity > 0.02f) {
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        Color.Transparent,
                                                        Color.White.copy(alpha = glareIntensity * 0.28f),
                                                        Color.Transparent
                                                    ),
                                                    start = Offset(0f, 0f),
                                                    end = Offset(900f, 1100f)
                                                )
                                            )
                                    )
                                }
                            }
                        }

                        // Bottom 3 Tactile 3D Rating Keys
                        AnimatedVisibility(visible = isFlipped) {
                            val knowSubtitle = if (currentCard.srsLevel < 3) {
                                stringResource(R.string.flash_know_sub_7)
                            } else {
                                stringResource(R.string.flash_know_sub_30)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                SrsRatingButton(
                                    title = stringResource(R.string.flash_dont_know),
                                    subtitle = stringResource(R.string.flash_dont_know_sub),
                                    containerColor = ArticleDieRed,
                                    onClick = {
                                        onRateWord(currentCard.id, ReviewRating.DONT_KNOW)
                                        reviewedCount++
                                        val retries = requeueCountById[currentCard.id] ?: 0
                                        if (retries < 2) {
                                            val updatedDeck = deck.toMutableList()
                                            val insertPos = (index + 3).coerceAtMost(updatedDeck.size)
                                            updatedDeck.add(insertPos, currentCard)
                                            deck = updatedDeck
                                            requeuedIds = requeuedIds + currentCard.id
                                            requeueCountById = requeueCountById + (currentCard.id to (retries + 1))
                                        }
                                        isFlipped = false
                                        index++
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("rate_dont_know_button")
                                )
                                SrsRatingButton(
                                    title = stringResource(R.string.flash_hard),
                                    subtitle = stringResource(R.string.flash_hard_sub),
                                    containerColor = StudioGold,
                                    contentColor = Color.White,
                                    onClick = {
                                        onRateWord(currentCard.id, ReviewRating.HARD)
                                        reviewedCount++
                                        isFlipped = false
                                        index++
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("rate_hard_button")
                                )
                                SrsRatingButton(
                                    title = stringResource(R.string.flash_know),
                                    subtitle = knowSubtitle,
                                    containerColor = ArticleDasGreen,
                                    onClick = {
                                        onRateWord(currentCard.id, ReviewRating.KNOW)
                                        reviewedCount++
                                        knownCount++
                                        isFlipped = false
                                        index++
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("rate_know_button")
                                )
                            }
                        }

                        if (!isFlipped) {
                            Tactile3DButton(
                                onClick = {
                                    isFlipped = true
                                    onSpeak(currentCard.spokenGermanText)
                                },
                                // Neutral indigo color so the front side never spoils der/die/das gender
                                containerColor = Color(0xFF4F46E5),
                                contentColor = Color.White,
                                cornerRadius = 18.dp,
                                lipDepth = 5.dp,
                                contentPadding = PaddingValues(vertical = 15.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                                    .testTag("flashcard_reveal_button")
                            ) {
                                Text(
                                    text = "Показать ответ",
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

@Composable
private fun SrsRatingButton(
    title: String,
    subtitle: String,
    containerColor: Color,
    contentColor: Color = Color.White,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Tactile3DButton(
        onClick = onClick,
        containerColor = containerColor,
        contentColor = contentColor,
        cornerRadius = 16.dp,
        lipDepth = 5.dp,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
        modifier = modifier
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                text = subtitle,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = contentColor.copy(alpha = 0.90f)
            )
        }
    }
}

@Composable
private fun FlashcardSessionSummary(
    reviewedCount: Int,
    knownCount: Int,
    onRestart: () -> Unit,
    onBack: () -> Unit
) {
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
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = ArticleDasGreen,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.flash_session_done),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Пройдено карточек: $reviewedCount · Уверенно «Знаю»: $knownCount",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Tactile3DButton(
                    onClick = onRestart,
                    variant = Tactile3DButtonVariant.Primary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.flash_session_again),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Tactile3DButton(
                    onClick = onBack,
                    variant = Tactile3DButtonVariant.Secondary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.flash_back_to_modes),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
