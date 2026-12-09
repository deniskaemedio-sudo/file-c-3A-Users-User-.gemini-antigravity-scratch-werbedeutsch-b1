package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.GermanSpeechRecognizerHelper
import com.example.data.model.WordEntity
import com.example.ui.components.ArticleBadge
import com.example.ui.components.Recessed3DSegmentedControl
import com.example.ui.components.Recessed3DTray
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.StudioCanvasBackground
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DIconBadge
import com.example.ui.components.Tactile3DIconButton
import com.example.ui.components.ThreeDProgressBar
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioIndigo

private enum class ShadowingTargetMode(val labelRu: String) {
    TERM("Термин"),
    SENTENCE("Фраза B1")
}

data class PronunciationWordCheck(
    val token: String,
    val matched: Boolean
)

data class PronunciationEvaluation(
    val scorePercent: Int,
    val spokenText: String,
    val tokens: List<PronunciationWordCheck>
) {
    val isGood: Boolean get() = scorePercent >= 75
}

fun evaluateGermanPronunciation(targetDe: String, spokenDe: String): PronunciationEvaluation {
    val targetRawTokens = targetDe
        .trim()
        .split(Regex("\\s+"))
        .map { it.trim(',', '.', '!', '?', ':', ';', '«', '»', '"', '(', ')') }
        .filter { it.isNotBlank() }

    val spokenNormTokens = spokenDe
        .trim()
        .split(Regex("\\s+"))
        .map { normalizeGermanForSpeech(it) }
        .filter { it.isNotBlank() }

    val spokenFlat = normalizeGermanForSpeech(spokenDe)

    if (targetRawTokens.isEmpty()) {
        return PronunciationEvaluation(0, spokenDe, emptyList())
    }

    val checks = targetRawTokens.map { raw ->
        val normTarget = normalizeGermanForSpeech(raw)
        val matched = normTarget.isNotEmpty() && (
            spokenNormTokens.any { sp ->
                sp == normTarget ||
                    (normTarget.length >= 5 && (sp.contains(normTarget) || normTarget.contains(sp))) ||
                    levenshteinDistance(sp, normTarget) <= if (normTarget.length >= 7) 2 else if (normTarget.length >= 4) 1 else 0
            } || (normTarget.length >= 5 && spokenFlat.contains(normTarget))
            )
        PronunciationWordCheck(token = raw, matched = matched)
    }

    val matchedCount = checks.count { it.matched }
    val percent = ((matchedCount * 100f) / checks.size.toFloat()).toInt().coerceIn(0, 100)
    return PronunciationEvaluation(
        scorePercent = percent,
        spokenText = spokenDe,
        tokens = checks
    )
}

private fun normalizeGermanForSpeech(raw: String): String {
    return raw.lowercase()
        .replace("ä", "ae")
        .replace("ö", "oe")
        .replace("ü", "ue")
        .replace("ß", "ss")
        .filter { it.isLetterOrDigit() }
}

private fun levenshteinDistance(a: String, b: String): Int {
    if (a == b) return 0
    if (a.isEmpty()) return b.length
    if (b.isEmpty()) return a.length
    val prev = IntArray(b.length + 1) { it }
    val curr = IntArray(b.length + 1)
    for (i in a.indices) {
        curr[0] = i + 1
        for (j in b.indices) {
            val cost = if (a[i] == b[j]) 0 else 1
            curr[j + 1] = minOf(curr[j] + 1, prev[j + 1] + 1, prev[j] + cost)
        }
        System.arraycopy(curr, 0, prev, 0, b.length + 1)
    }
    return prev[b.length]
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShadowingTrainingScreen(
    cards: List<WordEntity>,
    title: String,
    onMarkMistake: (Long, Boolean) -> Unit,
    onSpeak: (text: String, slow: Boolean) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var restartSeed by remember { mutableIntStateOf(0) }
    val sessionCards = remember(cards, restartSeed) {
        if (restartSeed == 0) cards else cards.shuffled()
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var passedCount by remember { mutableIntStateOf(0) }
    var recordedCurrent by remember { mutableStateOf(false) }
    var targetMode by remember { mutableStateOf(ShadowingTargetMode.TERM) }
    var partialTranscript by remember { mutableStateOf("") }
    var evaluation by remember { mutableStateOf<PronunciationEvaluation?>(null) }

    LaunchedEffect(sessionCards) {
        currentIndex = 0
        passedCount = 0
        recordedCurrent = false
        partialTranscript = ""
        evaluation = null
    }
    LaunchedEffect(currentIndex, targetMode) {
        recordedCurrent = false
        partialTranscript = ""
        evaluation = null
    }

    val currentWord = sessionCards.getOrNull(currentIndex)
    val effectiveTargetDe = remember(currentWord, targetMode) {
        if (currentWord == null) {
            ""
        } else if (targetMode == ShadowingTargetMode.SENTENCE && currentWord.exampleDe.isNotBlank()) {
            currentWord.exampleDe
        } else {
            currentWord.spokenGermanText
        }
    }
    val effectiveTranslationRu = remember(currentWord, targetMode) {
        if (currentWord == null) {
            ""
        } else if (targetMode == ShadowingTargetMode.SENTENCE && currentWord.exampleRu.isNotBlank()) {
            currentWord.exampleRu
        } else {
            currentWord.russianTranslation
        }
    }

    val latestSessionCards by rememberUpdatedState(sessionCards)
    val latestCurrentIndex by rememberUpdatedState(currentIndex)
    val latestTargetMode by rememberUpdatedState(targetMode)
    val latestOnMarkMistake by rememberUpdatedState(onMarkMistake)
    val latestOnShowMessage by rememberUpdatedState(onShowMessage)

    val speechHelper = remember(context) {
        GermanSpeechRecognizerHelper(
            context = context,
            onPartialText = { partial -> partialTranscript = partial },
            onFinalText = { spoken ->
                partialTranscript = spoken
                val word = latestSessionCards.getOrNull(latestCurrentIndex)
                val target = if (word == null) {
                    ""
                } else if (latestTargetMode == ShadowingTargetMode.SENTENCE && word.exampleDe.isNotBlank()) {
                    word.exampleDe
                } else {
                    word.spokenGermanText
                }
                if (word != null && target.isNotBlank()) {
                    val eval = evaluateGermanPronunciation(target, spoken)
                    evaluation = eval
                    if (!recordedCurrent) {
                        recordedCurrent = true
                        if (eval.isGood) passedCount += 1
                        latestOnMarkMistake(word.id, !eval.isGood)
                    }
                }
            },
            onErrorMessage = { msg -> latestOnShowMessage(msg) }
        )
    }
    val isListening by speechHelper.isListening.collectAsStateWithLifecycle()

    DisposableEffect(speechHelper) {
        onDispose { speechHelper.destroy() }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            speechHelper.startListening()
        } else {
            onShowMessage("Для тренировки произношения нужно разрешение на микрофон")
        }
    }

    fun toggleMic() {
        if (isListening) {
            speechHelper.stopListening()
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            partialTranscript = ""
            speechHelper.startListening()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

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
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Tactile3DIconButton(
                        onClick = {
                            speechHelper.stopListening()
                            onBack()
                        },
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Назад",
                        modifier = Modifier.testTag("shadowing_back_button")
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
                            val shown = (currentIndex + 1).coerceAtMost(sessionCards.size)
                            Text(
                                text = "Фраза $shown из ${sessionCards.size} · Точно: $passedCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StudioIndigo.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, StudioIndigo.copy(alpha = 0.28f))
                    ) {
                        Text(
                            text = "DE-DE",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = StudioIndigo,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (currentWord == null) {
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
                                .testTag("shadowing_summary_card")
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
                                    text = "Тренировка речи завершена!",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Уверенно произнесено: $passedCount из ${sessionCards.size}",
                                    style = MaterialTheme.typography.bodyLarge,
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
                                            passedCount = 0
                                        },
                                        variant = Tactile3DButtonVariant.Secondary,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Ещё раз", fontWeight = FontWeight.Bold)
                                    }
                                    Tactile3DButton(
                                        onClick = onBack,
                                        variant = Tactile3DButtonVariant.Primary,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Готово", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    ThreeDProgressBar(
                        progress = currentIndex.toFloat() / sessionCards.size.toFloat(),
                        fillColor = StudioIndigo,
                        height = 12.dp
                    )

                    Recessed3DSegmentedControl(
                        options = ShadowingTargetMode.entries,
                        selectedOption = targetMode,
                        labelProvider = { it.labelRu },
                        onSelect = {
                            speechHelper.stopListening()
                            targetMode = it
                        },
                        activeColor = StudioIndigo,
                        testTagPrefix = "shadowing_mode"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Target Card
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
                                    ArticleBadge(wordType = currentWord.parsedType, filled = true)
                                    Text(
                                        text = "1. Послушайте · 2. Повторите",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Text(
                                    text = effectiveTargetDe,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Text(
                                    text = effectiveTranslationRu,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Tactile3DButton(
                                        onClick = { onSpeak(effectiveTargetDe, false) },
                                        variant = Tactile3DButtonVariant.Primary,
                                        cornerRadius = 15.dp,
                                        lipDepth = 4.dp,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp),
                                        modifier = Modifier
                                            .weight(1.1f)
                                            .testTag("shadowing_listen_normal")
                                    ) {
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(19.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Слушать", fontWeight = FontWeight.ExtraBold, maxLines = 1)
                                    }
                                    Tactile3DButton(
                                        onClick = { onSpeak(effectiveTargetDe, true) },
                                        variant = Tactile3DButtonVariant.Secondary,
                                        cornerRadius = 15.dp,
                                        lipDepth = 4.dp,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp),
                                        modifier = Modifier
                                            .weight(0.9f)
                                            .testTag("shadowing_listen_slow")
                                    ) {
                                        Icon(
                                            Icons.Rounded.SlowMotionVideo,
                                            contentDescription = null,
                                            tint = ArticleDerBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "Медленно",
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Live Mic & Pronunciation Match Result
                        Sculpted3DCard(
                            cornerRadius = 22.dp,
                            contentPadding = PaddingValues(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Tactile3DButton(
                                    onClick = { toggleMic() },
                                    variant = if (isListening) Tactile3DButtonVariant.Red else Tactile3DButtonVariant.Indigo,
                                    cornerRadius = 18.dp,
                                    lipDepth = 5.dp,
                                    contentPadding = PaddingValues(vertical = 15.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("shadowing_mic_button")
                                ) {
                                    Icon(
                                        imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                        contentDescription = null,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isListening) "Слушаю по-немецки… (Стоп)" else "Нажать и произнести вслух",
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                if (isListening || partialTranscript.isNotBlank()) {
                                    Recessed3DTray(
                                        cornerRadius = 14.dp,
                                        contentPadding = PaddingValues(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.GraphicEq,
                                                contentDescription = null,
                                                tint = if (isListening) ArticleDieRed else StudioIndigo,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = partialTranscript.ifBlank { "Говорите чётко по-немецки..." },
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }

                                evaluation?.let { eval ->
                                    val accent = when {
                                        eval.scorePercent >= 80 -> ArticleDasGreen
                                        eval.scorePercent >= 55 -> StudioGold
                                        else -> ArticleDieRed
                                    }
                                    val verdict = when {
                                        eval.scorePercent >= 85 -> "Отличное произношение!"
                                        eval.scorePercent >= 65 -> "Хорошо! Почти идеально"
                                        else -> "Попробуйте чуть медленнее и чётче"
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = accent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = verdict,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = accent
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(9.dp),
                                                color = accent.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = "${eval.scorePercent}%",
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = accent,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }

                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            eval.tokens.forEach { check ->
                                                val chipColor = if (check.matched) ArticleDasGreen else ArticleDieRed
                                                Surface(
                                                    shape = RoundedCornerShape(9.dp),
                                                    color = chipColor.copy(alpha = 0.14f),
                                                    border = BorderStroke(1.dp, chipColor.copy(alpha = 0.35f))
                                                ) {
                                                    Text(
                                                        text = check.token,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = chipColor,
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Next CTA
                    Tactile3DButton(
                        onClick = {
                            speechHelper.stopListening()
                            currentIndex += 1
                        },
                        variant = Tactile3DButtonVariant.Primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shadowing_next_button")
                    ) {
                        Text(
                            text = if (currentIndex >= sessionCards.lastIndex) "Итоги" else "Следующее слово",
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
