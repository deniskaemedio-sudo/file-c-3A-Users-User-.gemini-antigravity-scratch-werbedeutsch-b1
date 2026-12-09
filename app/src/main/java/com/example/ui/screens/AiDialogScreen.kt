package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.audio.GermanSpeechRecognizerHelper
import com.example.data.ai.AiDialogFeedback
import com.example.data.ai.AiDialogHistoryItem
import com.example.data.ai.AiDialogLevel
import com.example.data.ai.AiDialogScenario
import com.example.data.ai.AiDialogTurnResponse
import com.example.data.ai.AiGeneratedCard
import com.example.data.ai.AiResult
import com.example.data.ai.AiSource
import com.example.data.model.WordEntity
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiSourceBadge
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
import com.example.ui.components.accentColor
import com.example.ui.components.iconVector
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDerBlueLip
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalStudio3D
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.accentColor
import com.example.ui.theme.readableAccentColor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private sealed interface ChatBubble {
    val id: String

    data class User(
        override val id: String,
        val textDe: String
    ) : ChatBubble

    data class Ai(
        override val id: String,
        val replyDe: String,
        val replyRu: String,
        val feedback: AiDialogFeedback?,
        val usefulTerms: List<AiGeneratedCard>,
        val source: AiSource
    ) : ChatBubble
}

@Composable
fun AiDialogScreen(
    allWords: List<WordEntity>,
    autoSpeakEnabled: Boolean,
    initialScenario: AiDialogScenario? = null,
    onToggleAutoSpeak: (Boolean) -> Unit,
    onBuildFocusWords: (AiDialogScenario) -> List<WordEntity>,
    onSendDialogTurn: suspend (
        scenario: AiDialogScenario,
        level: AiDialogLevel,
        focusWords: List<WordEntity>,
        history: List<AiDialogHistoryItem>,
        userMessageDe: String?
    ) -> AiResult<AiDialogTurnResponse>,
    onAddTermToDictionary: (AiGeneratedCard) -> Unit,
    onSpeak: (String) -> Unit,
    onOpenAiSettings: () -> Unit,
    onSwitchToFastLiteModel: () -> Unit,
    onDownloadNano: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val studio = LocalStudio3D.current

    var selectedScenario by remember(initialScenario) {
        mutableStateOf(initialScenario ?: AiDialogScenario.AUFMASS)
    }
    var selectedLevel by remember { mutableStateOf(AiDialogLevel.B1) }
    var activeScenario by remember { mutableStateOf<AiDialogScenario?>(null) }

    var focusWords by remember { mutableStateOf<List<WordEntity>>(emptyList()) }
    var messages by remember { mutableStateOf<List<ChatBubble>>(emptyList()) }
    var currentHints by remember { mutableStateOf<List<String>>(emptyList()) }
    var showHints by remember { mutableStateOf(true) }
    var draftInput by remember { mutableStateOf("") }
    var isThinking by remember { mutableStateOf(false) }
    var activeRequestJob by remember { mutableStateOf<Job?>(null) }
    var showExitConfirmDialog by remember { mutableStateOf(false) }
    var dialogError by remember { mutableStateOf<AiResult.Error?>(null) }
    var activeSource by remember { mutableStateOf<AiSource?>(null) }

    val previewFocusWords = remember(selectedScenario, allWords) {
        onBuildFocusWords(selectedScenario)
    }

    val existingLowerWords = remember(allWords) {
        allWords.map { it.germanWord.trim().lowercase() }.toSet()
    }

    var nextBubbleSeq by remember { mutableLongStateOf(0L) }
    fun nextBubbleId(prefix: String): String {
        nextBubbleSeq += 1L
        return "${prefix}_${nextBubbleSeq}"
    }

    val speechHelper = remember(context) {
        GermanSpeechRecognizerHelper(
            context = context,
            onPartialText = { partial -> draftInput = partial },
            onFinalText = { finalText -> draftInput = finalText },
            onErrorMessage = { msg -> onShowMessage(msg) }
        )
    }
    val isListening by speechHelper.isListening.collectAsStateWithLifecycle()

    DisposableEffect(speechHelper) {
        onDispose {
            activeRequestJob?.cancel()
            speechHelper.destroy()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            speechHelper.startListening()
        } else {
            onShowMessage("Для голосового ввода нужно разрешение на микрофон")
        }
    }

    fun toggleMicrophone() {
        if (isListening) {
            speechHelper.stopListening()
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            speechHelper.startListening()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun buildHistorySnapshot(bubbles: List<ChatBubble>): List<AiDialogHistoryItem> {
        return bubbles.map { b ->
            when (b) {
                is ChatBubble.User -> AiDialogHistoryItem(isUser = true, textDe = b.textDe)
                is ChatBubble.Ai -> AiDialogHistoryItem(isUser = false, textDe = b.replyDe)
            }
        }
    }

    fun cancelActiveRequest(notifyUser: Boolean = true) {
        activeRequestJob?.cancel()
        activeRequestJob = null
        if (isThinking) {
            isThinking = false
            if (notifyUser) {
                onShowMessage("Запрос отменён")
            }
        }
    }

    fun exitActiveScenario() {
        cancelActiveRequest(notifyUser = false)
        speechHelper.stopListening()
        activeScenario = null
        dialogError = null
        showExitConfirmDialog = false
    }

    fun handleBackAction() {
        if (activeScenario != null) {
            if (messages.size >= 2) {
                showExitConfirmDialog = true
            } else {
                exitActiveScenario()
            }
        } else {
            onBack()
        }
    }

    fun startScenario(scenario: AiDialogScenario) {
        cancelActiveRequest(notifyUser = false)
        val wordsForRun = onBuildFocusWords(scenario)
        activeScenario = scenario
        focusWords = wordsForRun
        messages = emptyList()
        currentHints = emptyList()
        dialogError = null
        activeSource = null
        draftInput = ""

        activeRequestJob = scope.launch {
            isThinking = true
            try {
                when (
                    val res = onSendDialogTurn(
                        scenario,
                        selectedLevel,
                        wordsForRun,
                        emptyList(),
                        null
                    )
                ) {
                    is AiResult.Success -> {
                        val turn = res.data
                        activeSource = res.source
                        res.fallbackNoticeRu?.let { onShowMessage(it) }
                        messages = listOf(
                            ChatBubble.Ai(
                                id = nextBubbleId("ai"),
                                replyDe = turn.replyDe,
                                replyRu = turn.replyRu,
                                feedback = null,
                                usefulTerms = turn.usefulTerms,
                                source = res.source
                            )
                        )
                        currentHints = turn.quickHintsDe
                        if (autoSpeakEnabled) {
                            onSpeak(turn.replyDe)
                        }
                    }
                    is AiResult.Error -> {
                        dialogError = res
                    }
                }
            } catch (_: CancellationException) {
                // Cancelled by user
            } finally {
                isThinking = false
                activeRequestJob = null
            }
        }
    }

    fun sendUserMessage(text: String) {
        val scenario = activeScenario ?: return
        val cleaned = text.trim()
        if (cleaned.isEmpty() || isThinking) return

        speechHelper.stopListening()
        val prevHistory = buildHistorySnapshot(messages)
        val userBubble = ChatBubble.User(
            id = nextBubbleId("usr"),
            textDe = cleaned
        )
        messages = messages + userBubble
        draftInput = ""
        dialogError = null

        activeRequestJob = scope.launch {
            isThinking = true
            try {
                when (
                    val res = onSendDialogTurn(
                        scenario,
                        selectedLevel,
                        focusWords,
                        prevHistory,
                        cleaned
                    )
                ) {
                    is AiResult.Success -> {
                        val turn = res.data
                        activeSource = res.source
                        res.fallbackNoticeRu?.let { onShowMessage(it) }
                        messages = messages + ChatBubble.Ai(
                            id = nextBubbleId("ai"),
                            replyDe = turn.replyDe,
                            replyRu = turn.replyRu,
                            feedback = turn.feedback,
                            usefulTerms = turn.usefulTerms,
                            source = res.source
                        )
                        currentHints = turn.quickHintsDe
                        if (autoSpeakEnabled) {
                            onSpeak(turn.replyDe)
                        }
                    }
                    is AiResult.Error -> {
                        dialogError = res
                    }
                }
            } catch (_: CancellationException) {
                // Cancelled by user
            } finally {
                isThinking = false
                activeRequestJob = null
            }
        }
    }

    BackHandler {
        handleBackAction()
    }

    StudioCanvasBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Studio 3D Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Tactile3DIconButton(
                    onClick = { handleBackAction() },
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.detail_back_cd),
                    modifier = Modifier.testTag("ai_dialog_back_button")
                )

                val running = activeScenario
                if (running == null) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ИИ-диалоги",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Живая практика в мастерской",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = running.titleRu,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${running.subtitleDe} · ${selectedLevel.code}",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioIndigo,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            activeSource?.let { src ->
                                AiSourceBadge(source = src, compactChatStyle = true)
                            }
                        }
                    }

                    Tactile3DIconButton(
                        onClick = { showHints = !showHints },
                        icon = Icons.Rounded.Lightbulb,
                        contentDescription = if (showHints) "Скрыть подсказки" else "Показать подсказки",
                        containerColor = if (showHints) StudioGold else studio.cardSurface,
                        contentColor = if (showHints) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        size = 42.dp,
                        iconSize = 19.dp,
                        modifier = Modifier.testTag("ai_dialog_toggle_hints")
                    )
                    Tactile3DIconButton(
                        onClick = { onToggleAutoSpeak(!autoSpeakEnabled) },
                        icon = if (autoSpeakEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = if (autoSpeakEnabled) "Автоозвучка включена" else "Автоозвучка выключена",
                        containerColor = if (autoSpeakEnabled) ArticleDerBlue else studio.cardSurface,
                        contentColor = if (autoSpeakEnabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        size = 42.dp,
                        iconSize = 19.dp,
                        modifier = Modifier.testTag("ai_dialog_toggle_autospeak")
                    )
                }
            }

            val runningScenario = activeScenario
            if (runningScenario == null) {
                // =============================================================
                // SCENARIO & LEVEL SELECTION VIEW
                // =============================================================
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 700.dp)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Level Toggle Card (B1 vs B2)
                    item {
                        Sculpted3DCard(
                            cornerRadius = 22.dp,
                            lipDepth = 4.dp,
                            contentPadding = PaddingValues(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "Уровень диалога",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Recessed3DSegmentedControl(
                                    options = AiDialogLevel.entries,
                                    selectedOption = selectedLevel,
                                    labelProvider = { it.labelRu },
                                    onSelect = { selectedLevel = it },
                                    activeColor = StudioIndigo,
                                    testTagPrefix = "ai_dialog_level"
                                )
                                Text(
                                    text = selectedLevel.descriptionRu,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Focus words preview
                    item {
                        Sculpted3DCard(
                            cornerRadius = 20.dp,
                            lipDepth = 3.5.dp,
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Слова для тренировки (${previewFocusWords.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    items(previewFocusWords, key = { it.id }) { word ->
                                        Tactile3DChip(
                                            label = word.fullGermanDisplay,
                                            selected = false,
                                            onClick = { onSpeak(word.fullGermanDisplay) },
                                            accentColor = word.parsedType.accentColor()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Выберите ситуацию (6 сценариев)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    items(AiDialogScenario.entries, key = { it.id }) { scenario ->
                        val isSelected = selectedScenario == scenario
                        val stageAccent = scenario.stages.first().accentColor()
                        Sculpted3DCard(
                            cornerRadius = 20.dp,
                            lipDepth = 4.dp,
                            borderColor = if (isSelected) stageAccent else studio.cardBorder,
                            onClick = { selectedScenario = scenario },
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_scenario_${scenario.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Tactile3DIconBadge(
                                    icon = scenario.stages.first().iconVector(),
                                    containerColor = stageAccent,
                                    size = 44.dp,
                                    iconSize = 22.dp
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "${scenario.number}. ${scenario.titleRu}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = scenario.subtitleDe,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        color = stageAccent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Собеседник: ${scenario.rolePartnerDe}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(stageAccent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Tactile3DButton(
                            onClick = { startScenario(selectedScenario) },
                            variant = Tactile3DButtonVariant.Indigo,
                            cornerRadius = 18.dp,
                            lipDepth = 5.dp,
                            contentPadding = PaddingValues(vertical = 15.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_dialog_start_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forum,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Начать диалог (${selectedLevel.code})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            } else {
                // =============================================================
                // ACTIVE ROLEPLAY CHAT VIEW
                // =============================================================
                val listState = rememberLazyListState()
                LaunchedEffect(messages.size, isThinking) {
                    if (messages.isNotEmpty()) {
                        listState.animateScrollToItem(messages.size)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .imePadding()
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .widthIn(max = 720.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(messages, key = { it.id }) { bubble ->
                            when (bubble) {
                                is ChatBubble.User -> {
                                    UserMessageBubble(textDe = bubble.textDe)
                                }
                                is ChatBubble.Ai -> {
                                    AiMessageBubble(
                                        bubble = bubble,
                                        existingLowerWords = existingLowerWords,
                                        onSpeak = onSpeak,
                                        onAddTerm = onAddTermToDictionary
                                    )
                                }
                            }
                        }

                        if (isThinking) {
                            item(key = "ai_typing") {
                                Sculpted3DCard(
                                    cornerRadius = 18.dp,
                                    lipDepth = 3.dp,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                color = StudioIndigo,
                                                strokeWidth = 2.4.dp,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "Коллега отвечает...",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        TextButton(
                                            onClick = { cancelActiveRequest(notifyUser = true) },
                                            modifier = Modifier.testTag("ai_dialog_cancel_button")
                                        ) {
                                            Text(
                                                text = "Отмена",
                                                color = ArticleDieRed,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        dialogError?.let { err ->
                            item(key = "ai_error") {
                                AiErrorBanner(
                                    error = err,
                                    onOpenAiSettings = onOpenAiSettings,
                                    onSwitchToFastLiteModel = {
                                        onSwitchToFastLiteModel()
                                        dialogError = null
                                        onShowMessage("Переключено на быструю Lite-модель — попробуйте снова")
                                    },
                                    onDownloadNano = {
                                        onDownloadNano()
                                        dialogError = null
                                    }
                                )
                            }
                        }
                    }

                    // Quick Reply Hints Strip
                    AnimatedVisibility(visible = showHints && currentHints.isNotEmpty() && !isThinking) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 720.dp)
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "Подсказки для ответа:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(currentHints) { hint ->
                                    Tactile3DChip(
                                        label = hint,
                                        selected = false,
                                        onClick = { draftInput = hint },
                                        accentColor = StudioIndigo,
                                        modifier = Modifier.testTag("ai_dialog_hint_chip")
                                    )
                                }
                            }
                        }
                    }

                    // Studio 3D Bottom Composer Bar
                    Surface(
                        color = studio.cardSurface,
                        shadowElevation = 8.dp,
                        border = BorderStroke(1.dp, studio.cardBorder),
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isListening) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(ArticleDieRed)
                                    )
                                    Text(
                                        text = "Слушаю немецкую речь (de-DE)...",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ArticleDieRed
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Tactile3DIconButton(
                                    onClick = { toggleMicrophone() },
                                    icon = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    contentDescription = if (isListening) "Остановить запись" else "Голосовой ввод на немецком",
                                    containerColor = if (isListening) ArticleDieRed else studio.cardSurface,
                                    contentColor = if (isListening) Color.White else MaterialTheme.colorScheme.onSurface,
                                    size = 48.dp,
                                    modifier = Modifier.testTag("ai_dialog_mic_button")
                                )

                                OutlinedTextField(
                                    value = draftInput,
                                    onValueChange = { draftInput = it },
                                    placeholder = { Text("Ответьте по-немецки...") },
                                    maxLines = 3,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("ai_dialog_input")
                                )

                                Tactile3DIconButton(
                                    onClick = { sendUserMessage(draftInput) },
                                    enabled = draftInput.isNotBlank() && !isThinking,
                                    icon = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Отправить",
                                    containerColor = StudioIndigo,
                                    contentColor = Color.White,
                                    size = 48.dp,
                                    modifier = Modifier.testTag("ai_dialog_send_button")
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showExitConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showExitConfirmDialog = false },
                title = { Text("Выйти из диалога?", fontWeight = FontWeight.Bold) },
                text = { Text("Текущая переписка будет закрыта. Вернуться к выбору сценариев?") },
                confirmButton = {
                    TextButton(
                        onClick = { exitActiveScenario() },
                        modifier = Modifier.testTag("ai_dialog_confirm_exit_button")
                    ) {
                        Text("Выйти", color = ArticleDieRed, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExitConfirmDialog = false }) {
                        Text("Остаться")
                    }
                }
            )
        }
    }
}

@Composable
private fun UserMessageBubble(textDe: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Sculpted3DCard(
            cornerRadius = 18.dp,
            lipDepth = 3.5.dp,
            surfaceColor = ArticleDerBlue,
            lipColor = ArticleDerBlueLip,
            borderColor = Color.White.copy(alpha = 0.25f),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Text(
                text = textDe,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }
    }
}

@Composable
private fun AiMessageBubble(
    bubble: ChatBubble.Ai,
    existingLowerWords: Set<String>,
    onSpeak: (String) -> Unit,
    onAddTerm: (AiGeneratedCard) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    var showTranslation by remember(bubble.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Optional Gentle Feedback Card
        bubble.feedback?.let { fb ->
            Sculpted3DCard(
                cornerRadius = 18.dp,
                lipDepth = 3.dp,
                borderColor = StudioGold.copy(alpha = 0.5f),
                contentPadding = PaddingValues(13.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Разбор вашей реплики",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = StudioGold
                        )
                        if (fb.correctedDe.isNotBlank()) {
                            SpeakIconButton(
                                onClick = { onSpeak(fb.correctedDe) },
                                accentColor = StudioGold,
                                contentDescription = "Озвучить правильный вариант"
                            )
                        }
                    }
                    if (fb.correctedDe.isNotBlank()) {
                        Text(
                            text = "«${fb.correctedDe}»",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (fb.explanationRu.isNotBlank()) {
                        Text(
                            text = fb.explanationRu,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Main AI Reply Card
        Sculpted3DCard(
            cornerRadius = 20.dp,
            lipDepth = 4.dp,
            contentPadding = PaddingValues(15.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = StudioIndigo,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Собеседник (DE)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = StudioIndigo
                        )
                        AiSourceBadge(source = bubble.source, compactChatStyle = true)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (bubble.replyRu.isNotBlank()) {
                            IconButton(
                                onClick = { showTranslation = !showTranslation },
                                modifier = Modifier.testTag("ai_msg_translate_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = "Показать перевод",
                                    tint = if (showTranslation) ArticleDerBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        SpeakIconButton(
                            onClick = { onSpeak(bubble.replyDe) },
                            accentColor = StudioIndigo,
                            contentDescription = "Озвучить реплику",
                            testTagName = "ai_msg_speak_button"
                        )
                    }
                }

                Text(
                    text = bubble.replyDe,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                AnimatedVisibility(visible = showTranslation && bubble.replyRu.isNotBlank()) {
                    Recessed3DTray(
                        cornerRadius = 12.dp,
                        contentPadding = PaddingValues(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = bubble.replyRu,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (bubble.usefulTerms.isNotEmpty()) {
                    Column(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Полезные термины из реплики:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        bubble.usefulTerms.forEach { term ->
                            val alreadyInDict = term.word.trim().lowercase() in existingLowerWords
                            val termAccent = term.wordType.readableAccentColor(isDark)
                            Recessed3DTray(
                                cornerRadius = 14.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ArticleBadge(wordType = term.wordType, filled = true)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = term.word,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2
                                        )
                                        Text(
                                            text = term.translationRu +
                                                if (term.workshopTerm.isNotBlank()) " · в цеху: ${term.workshopTerm}" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2
                                        )
                                    }
                                    Tactile3DChip(
                                        label = if (alreadyInDict) "В словаре" else "В словарь",
                                        selected = alreadyInDict,
                                        onClick = {
                                            if (!alreadyInDict) {
                                                onAddTerm(term)
                                            }
                                        },
                                        accentColor = if (alreadyInDict) ArticleDasGreen else termAccent,
                                        leadingIcon = if (alreadyInDict) Icons.Rounded.Check else Icons.Rounded.Add,
                                        modifier = Modifier.testTag("ai_term_add_${term.word.lowercase()}")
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
