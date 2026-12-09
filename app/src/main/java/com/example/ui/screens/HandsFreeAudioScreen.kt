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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.GermanTtsManager
import com.example.data.model.WordEntity
import com.example.ui.components.ArticleBadge
import com.example.ui.components.FavoriteStarButton
import com.example.ui.components.Recessed3DTray
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.StudioCanvasBackground
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DChip
import com.example.ui.components.Tactile3DIconButton
import com.example.ui.components.WordBreakdownPill
import com.example.ui.components.WordVisual
import com.example.ui.components.WorkshopTermBadge
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.readableAccentColor
import kotlinx.coroutines.delay

private enum class HandsFreePhase(val labelRu: String) {
    PAUSED("На паузе"),
    SPEAKING_DE("Озвучка: немецкий (de-DE)"),
    PAUSE_AFTER_DE("Пауза 2,5 сек — вспомните перевод"),
    SPEAKING_RU("Озвучка: перевод (ru-RU)"),
    PAUSE_AFTER_RU("Пауза 1 сек"),
    SPEAKING_EXAMPLE("Озвучка: пример B1 (de-DE)")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HandsFreeAudioScreen(
    initialWords: List<WordEntity>,
    allWordsMap: Map<Long, WordEntity>,
    scopeLabel: String,
    ttsManager: GermanTtsManager,
    onToggleFavorite: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler {
        ttsManager.stop()
        onBack()
    }

    val view = LocalView.current
    DisposableEffect(view) {
        val previous = view.keepScreenOn
        view.keepScreenOn = true
        onDispose {
            view.keepScreenOn = previous
            ttsManager.stop()
        }
    }

    val playlist = remember(initialWords) { initialWords }
    var currentIndex by remember(initialWords) { mutableIntStateOf(0) }
    var cycleSeed by remember(initialWords) { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }
    var speechSpeed by remember { mutableFloatStateOf(1.0f) }
    var pauseAfterDeMs by remember { mutableStateOf(2500L) }
    var speakExample by remember { mutableStateOf(true) }
    var phase by remember { mutableStateOf(HandsFreePhase.SPEAKING_DE) }

    val currentWord = playlist.getOrNull(currentIndex)?.let { allWordsMap[it.id] ?: it }

    LaunchedEffect(isPlaying, currentIndex, cycleSeed, speechSpeed, pauseAfterDeMs, speakExample, playlist) {
        if (!isPlaying || currentWord == null) {
            phase = HandsFreePhase.PAUSED
            ttsManager.stop()
            return@LaunchedEffect
        }

        phase = HandsFreePhase.SPEAKING_DE
        ttsManager.speakGermanAndAwait(currentWord.spokenGermanText, speechSpeed)

        phase = HandsFreePhase.PAUSE_AFTER_DE
        delay(pauseAfterDeMs)

        phase = HandsFreePhase.SPEAKING_RU
        ttsManager.speakRussianAndAwait(currentWord.russianTranslation, speechSpeed)

        phase = HandsFreePhase.PAUSE_AFTER_RU
        delay(1000L)

        if (speakExample && currentWord.exampleDe.isNotBlank()) {
            phase = HandsFreePhase.SPEAKING_EXAMPLE
            ttsManager.speakGermanAndAwait(currentWord.exampleDe, speechSpeed)
            delay(1300L)
        }

        if (currentIndex + 1 < playlist.size) {
            currentIndex += 1
        } else {
            currentIndex = 0
            cycleSeed += 1
        }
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
                                text = "Режим «Без рук»",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "$scopeLabel · ${currentIndex + 1}/${playlist.size.coerceAtLeast(1)}",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        Box(modifier = Modifier.padding(start = 12.dp)) {
                            Tactile3DIconButton(
                                onClick = {
                                    ttsManager.stop()
                                    onBack()
                                },
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.detail_back_cd),
                                size = 44.dp,
                                modifier = Modifier.testTag("handsfree_back_button")
                            )
                        }
                    },
                    actions = {
                        Tactile3DChip(
                            label = if (speechSpeed == 0.8f) "0.8x" else "1.0x",
                            selected = speechSpeed == 0.8f,
                            accentColor = ArticleDerBlue,
                            leadingIcon = Icons.Rounded.Speed,
                            onClick = {
                                speechSpeed = if (speechSpeed == 1.0f) 0.8f else 1.0f
                            },
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .testTag("handsfree_speed_toggle")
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
                if (currentWord == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Нет карточек для озвучки", color = MaterialTheme.colorScheme.onBackground)
                    }
                } else {
                    val isDark = LocalIsDarkTheme.current
                    val readableAccent = currentWord.parsedType.readableAccentColor(isDark)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Recessed3DTray(
                            cornerRadius = 15.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Headphones,
                                    contentDescription = null,
                                    tint = if (isPlaying) ArticleDasGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                val dynamicPhaseLabel = if (phase == HandsFreePhase.PAUSE_AFTER_DE) {
                                    val secText = if (pauseAfterDeMs == 4500L) "4,5 сек" else "2,5 сек"
                                    "Пауза $secText — вспомните перевод"
                                } else {
                                    phase.labelRu
                                }
                                Text(
                                    text = dynamicPhaseLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPlaying) ArticleDasGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Tactile3DChip(
                                label = if (pauseAfterDeMs == 4500L) "Пауза 4,5с" else "Пауза 2,5с",
                                selected = pauseAfterDeMs == 4500L,
                                accentColor = ArticleDerBlue,
                                leadingIcon = Icons.Rounded.Timer,
                                onClick = {
                                    pauseAfterDeMs = if (pauseAfterDeMs == 2500L) 4500L else 2500L
                                },
                                modifier = Modifier.testTag("handsfree_pause_toggle")
                            )
                            Tactile3DChip(
                                label = if (speakExample) "Пример B1: вкл" else "Пример B1: выкл",
                                selected = speakExample,
                                accentColor = ArticleDasGreen,
                                leadingIcon = Icons.Rounded.RecordVoiceOver,
                                onClick = { speakExample = !speakExample },
                                modifier = Modifier.testTag("handsfree_example_toggle")
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Sculpted3DCard(
                            cornerRadius = 26.dp,
                            lipDepth = 5.dp,
                            contentPadding = PaddingValues(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally,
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
                                        ArticleBadge(wordType = currentWord.parsedType, filled = true)
                                        if (currentWord.grammarForm.isNotBlank()) {
                                            Text(
                                                text = currentWord.grammarForm,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = readableAccent
                                            )
                                        }
                                    }
                                    FavoriteStarButton(
                                        isFavorite = currentWord.isFavorite,
                                        onClick = { onToggleFavorite(currentWord.id) },
                                        testTagName = "handsfree_star_button"
                                    )
                                }

                                WordVisual(
                                    word = currentWord,
                                    cornerRadius = 18.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(175.dp)
                                )

                                Text(
                                    text = currentWord.germanWord,
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    text = currentWord.russianTranslation,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )

                                if (currentWord.workshopTerm.isNotBlank()) {
                                    WorkshopTermBadge(workshopTerm = currentWord.workshopTerm)
                                }

                                if (currentWord.breakdown.isNotBlank()) {
                                    WordBreakdownPill(
                                        breakdown = currentWord.breakdown,
                                        accentColor = readableAccent
                                    )
                                }

                                if (currentWord.exampleDe.isNotBlank()) {
                                    Recessed3DTray(
                                        cornerRadius = 14.dp,
                                        contentPadding = PaddingValues(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = currentWord.exampleDe,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (currentWord.exampleRu.isNotBlank()) {
                                                Text(
                                                    text = currentWord.exampleRu,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Tactile3DButton(
                                onClick = {
                                    ttsManager.stop()
                                    currentIndex = if (currentIndex > 0) currentIndex - 1 else (playlist.size - 1).coerceAtLeast(0)
                                },
                                variant = Tactile3DButtonVariant.Secondary,
                                cornerRadius = 18.dp,
                                lipDepth = 5.dp,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 16.dp),
                                modifier = Modifier.testTag("handsfree_prev_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipPrevious,
                                    contentDescription = "Предыдущее слово",
                                    tint = ArticleDerBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Tactile3DButton(
                                onClick = { isPlaying = !isPlaying },
                                variant = if (isPlaying) Tactile3DButtonVariant.Primary else Tactile3DButtonVariant.Green,
                                cornerRadius = 18.dp,
                                lipDepth = 5.dp,
                                contentPadding = PaddingValues(vertical = 16.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("handsfree_play_pause_button")
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isPlaying) "Пауза" else "Старт",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Tactile3DButton(
                                onClick = {
                                    ttsManager.stop()
                                    if (currentIndex + 1 < playlist.size) {
            currentIndex += 1
        } else {
            currentIndex = 0
            cycleSeed += 1
        }
                                },
                                variant = Tactile3DButtonVariant.Secondary,
                                cornerRadius = 18.dp,
                                lipDepth = 5.dp,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 16.dp),
                                modifier = Modifier.testTag("handsfree_next_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = "Следующее слово",
                                    tint = ArticleDerBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
