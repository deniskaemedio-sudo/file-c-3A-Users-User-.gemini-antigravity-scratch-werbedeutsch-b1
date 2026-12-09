package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.data.ai.AiResult
import com.example.data.ai.WordDialogueLine
import com.example.data.ai.WordMiniDialogue
import com.example.data.model.WordEntity
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalStudio3D
import com.example.ui.theme.StudioIndigo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun WorkshopDialogueCard(
    word: WordEntity,
    dialogue: WordMiniDialogue,
    onSpeakDialogueLine: suspend (textDe: String, speakerIndex: Int) -> Unit,
    onStopSpeaking: () -> Unit,
    onGenerateAiDialogue: suspend (WordEntity) -> AiResult<WordMiniDialogue>,
    onPracticeInAiDialog: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onSwitchToFastLiteModel: () -> Unit,
    onDownloadNano: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val studio = LocalStudio3D.current
    val isDark = LocalIsDarkTheme.current

    var showTranslations by remember(word.id) { mutableStateOf(true) }
    var activeLineIndex by remember(word.id, dialogue) { mutableIntStateOf(-1) }
    var playbackJob by remember(word.id) { mutableStateOf<Job?>(null) }
    var isGeneratingAi by remember(word.id) { mutableStateOf(false) }
    var aiError by remember(word.id) { mutableStateOf<AiResult.Error?>(null) }

    val isPlayingFull = activeLineIndex >= 0 && playbackJob?.isActive == true

    fun stopDialoguePlayback() {
        playbackJob?.cancel()
        playbackJob = null
        activeLineIndex = -1
        onStopSpeaking()
    }

    fun playFullDialogue() {
        stopDialoguePlayback()
        playbackJob = scope.launch {
            try {
                dialogue.lines.forEachIndexed { idx, line ->
                    activeLineIndex = idx
                    onSpeakDialogueLine(line.textDe, line.speakerIndex)
                    if (idx < dialogue.lines.lastIndex) {
                        delay(420L)
                    }
                }
            } catch (_: CancellationException) {
                // Cancelled cleanly
            } finally {
                activeLineIndex = -1
            }
        }
    }

    fun playSingleLine(idx: Int, line: WordDialogueLine) {
        stopDialoguePlayback()
        playbackJob = scope.launch {
            try {
                activeLineIndex = idx
                onSpeakDialogueLine(line.textDe, line.speakerIndex)
            } catch (_: CancellationException) {
                // Cancelled cleanly
            } finally {
                activeLineIndex = -1
            }
        }
    }

    DisposableEffect(word.id) {
        onDispose {
            stopDialoguePlayback()
        }
    }

    Sculpted3DCard(
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("detail_workshop_dialogue_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Tactile3DIconBadge(
                        icon = Icons.Rounded.Forum,
                        containerColor = ArticleDerBlue,
                        size = 40.dp,
                        iconSize = 20.dp,
                        cornerRadius = 12.dp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Реальный диалог в цеху",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = dialogue.situationRu,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                dialogue.source?.let { src ->
                    Spacer(modifier = Modifier.width(6.dp))
                    AiSourceBadge(source = src)
                }
            }

            // Playback + Translation Toggle Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Tactile3DButton(
                    onClick = {
                        if (isPlayingFull) stopDialoguePlayback() else playFullDialogue()
                    },
                    variant = if (isPlayingFull) Tactile3DButtonVariant.Red else Tactile3DButtonVariant.Green,
                    cornerRadius = 14.dp,
                    lipDepth = 4.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("detail_dialogue_play_all_button")
                ) {
                    Icon(
                        imageVector = if (isPlayingFull) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPlayingFull) "Остановить" else "Слушать диалог",
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Tactile3DChip(
                    label = if (showTranslations) "Перевод" else "Без RU",
                    selected = showTranslations,
                    leadingIcon = Icons.Rounded.Translate,
                    accentColor = ArticleDerBlue,
                    onClick = { showTranslations = !showTranslations },
                    modifier = Modifier.testTag("detail_dialogue_toggle_ru")
                )
            }

            // Dialogue Bubbles (2 distinct speakers)
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                dialogue.lines.forEachIndexed { idx, line ->
                    val isRightSpeaker = line.speakerIndex % 2 == 1
                    val isSpeakingThis = activeLineIndex == idx
                    val speakerAccent = if (isRightSpeaker) ArticleDasGreen else ArticleDerBlue
                    val bubbleShape = RoundedCornerShape(
                        topStart = if (isRightSpeaker) 16.dp else 6.dp,
                        topEnd = if (isRightSpeaker) 6.dp else 16.dp,
                        bottomStart = 16.dp,
                        bottomEnd = 16.dp
                    )
                    val bubbleBg = when {
                        isSpeakingThis -> speakerAccent.copy(alpha = if (isDark) 0.22f else 0.12f)
                        isRightSpeaker -> studio.recessedTray
                        else -> if (isDark) studio.recessedTray.copy(alpha = 0.72f) else studio.canvasBackground
                    }
                    val bubbleBorder = if (isSpeakingThis) {
                        BorderStroke(1.6.dp, speakerAccent)
                    } else {
                        BorderStroke(1.dp, studio.cardBorder)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = if (isRightSpeaker) 18.dp else 0.dp,
                                end = if (isRightSpeaker) 0.dp else 18.dp
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(bubbleShape)
                                .background(bubbleBg)
                                .border(bubbleBorder, bubbleShape)
                                .clickable { playSingleLine(idx, line) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("detail_dialogue_line_$idx"),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = speakerAccent.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = line.speakerDe,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = speakerAccent,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = "Озвучить реплику",
                                    tint = if (isSpeakingThis) speakerAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp)
                                )
                            }

                            Text(
                                text = line.textDe,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            AnimatedVisibility(visible = showTranslations && line.textRu.isNotBlank()) {
                                Text(
                                    text = line.textRu,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Actions: Generate Fresh AI Dialogue + Jump to Roleplay Chat
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Tactile3DButton(
                    onClick = {
                        if (!isGeneratingAi) {
                            stopDialoguePlayback()
                            scope.launch {
                                isGeneratingAi = true
                                aiError = null
                                when (val res = onGenerateAiDialogue(word)) {
                                    is AiResult.Success -> {
                                        res.fallbackNoticeRu?.let { onShowMessage(it) }
                                    }
                                    is AiResult.Error -> {
                                        aiError = res
                                    }
                                }
                                isGeneratingAi = false
                            }
                        }
                    },
                    variant = Tactile3DButtonVariant.Secondary,
                    enabled = !isGeneratingAi,
                    cornerRadius = 14.dp,
                    lipDepth = 3.5.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("detail_generate_ai_dialogue_button")
                ) {
                    if (isGeneratingAi) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = StudioIndigo,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Пишем...",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = StudioIndigo,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Другой (ИИ)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Tactile3DButton(
                    onClick = {
                        stopDialoguePlayback()
                        onPracticeInAiDialog()
                    },
                    variant = Tactile3DButtonVariant.Indigo,
                    cornerRadius = 14.dp,
                    lipDepth = 3.5.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("detail_practice_dialog_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Forum,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "В чат-практику",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            aiError?.let { err ->
                AiErrorBanner(
                    error = err,
                    onOpenAiSettings = onOpenAiSettings,
                    onSwitchToFastLiteModel = {
                        onSwitchToFastLiteModel()
                        aiError = null
                        onShowMessage("Переключено на быструю Lite-модель — попробуйте снова")
                    },
                    onDownloadNano = {
                        onDownloadNano()
                        aiError = null
                    }
                )
            }
        }
    }
}
