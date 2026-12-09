package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.data.ai.AiImagePickerRerankResult
import com.example.data.ai.AiMasterTip
import com.example.data.ai.AiPhotoTermDescriptor
import com.example.data.ai.AiResult
import com.example.data.ai.WordMiniDialogue
import com.example.data.local.PhotoStorageManager
import com.example.data.local.WorkshopDialogueProvider
import com.example.data.model.ProcessStage
import com.example.data.model.TermTag
import com.example.data.model.WordEntity
import com.example.data.model.WordType
import com.example.data.remote.WebPhotoCandidate
import com.example.data.remote.WebPhotoSearchResult
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiSourceBadge
import com.example.ui.components.ArticleBadge
import com.example.ui.components.DeepWordAnalysisCard
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.EditWordDialog
import com.example.ui.components.FavoriteStarButton
import com.example.ui.components.Recessed3DTray
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.SpeakIconButton
import com.example.ui.components.SrsLevelDots
import com.example.ui.components.StageMiniBadge
import com.example.ui.components.StudioCanvasBackground
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DIconButton
import com.example.ui.components.TermTagBadge
import com.example.ui.components.WordBreakdownPill
import com.example.ui.components.WordVisual
import com.example.ui.components.WorkshopDialogueCard
import com.example.ui.components.WorkshopTermBadge
import com.example.ui.components.srsLevelLabelRu
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.accentColor
import com.example.ui.theme.readableAccentColor
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WordDetailScreen(
    word: WordEntity,
    isAutoFetching: Boolean,
    isAiCheckingPhoto: Boolean,
    cachedMasterTip: AiMasterTip?,
    cachedWordDialogue: WordMiniDialogue?,
    photoStorageManager: PhotoStorageManager,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSpeak: (text: String, slow: Boolean) -> Unit,
    onSpeakDialogueLine: suspend (textDe: String, speakerIndex: Int) -> Unit,
    onStopSpeaking: () -> Unit,
    onLocalPhotoSelected: (Uri) -> Unit,
    onRemotePhotoSelected: (String) -> Unit,
    onRemovePhotoAndDisableAuto: () -> Unit,
    onAutoCheckPhotoWithAi: (WordEntity) -> Unit,
    onAiRerankWebPhotos: suspend (AiPhotoTermDescriptor, List<WebPhotoCandidate>) -> AiResult<AiImagePickerRerankResult>,
    onFetchMasterTip: suspend (WordEntity) -> AiResult<AiMasterTip>,
    onGenerateWordDialogue: suspend (WordEntity) -> AiResult<WordMiniDialogue>,
    onPracticeInAiDialog: (WordEntity) -> Unit,
    onOpenAiSettings: () -> Unit,
    onSwitchToFastLiteModel: () -> Unit,
    onDownloadNano: () -> Unit,
    onEditWord: (
        germanWord: String,
        wordType: WordType,
        grammarForm: String,
        russianTranslation: String,
        processStage: ProcessStage,
        termTag: TermTag,
        exampleDe: String,
        exampleRu: String,
        workshopTerm: String,
        breakdown: String,
        imageSearchQuery: String,
        disableAutoImage: Boolean
    ) -> Unit,
    onSearchWebPhotos: suspend (String) -> WebPhotoSearchResult,
    onDeleteCustomWord: () -> Unit,
    onOpenWordFeedback: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDark = LocalIsDarkTheme.current
    val accent = word.parsedType.accentColor()
    val readableAccent = word.parsedType.readableAccentColor(isDark)

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var pendingCameraUriString by rememberSaveable { mutableStateOf<String?>(null) }

    var isLoadingMasterTip by remember(word.id) { mutableStateOf(false) }
    var masterTipError by remember(word.id) { mutableStateOf<AiResult.Error?>(null) }

    // Inline pronunciation microphone check (German SpeechRecognizer)
    var micPartialText by remember(word.id) { mutableStateOf("") }
    var micEvaluation by remember(word.id) { mutableStateOf<PronunciationEvaluation?>(null) }
    val speechHelper = remember(context, word.id, word.spokenGermanText) {
        GermanSpeechRecognizerHelper(
            context = context,
            onPartialText = { partial -> micPartialText = partial },
            onFinalText = { spoken ->
                micPartialText = ""
                micEvaluation = evaluateGermanPronunciation(word.spokenGermanText, spoken)
            },
            onErrorMessage = { err ->
                micPartialText = ""
                onShowMessage(err)
            }
        )
    }
    val isListeningSpeech by speechHelper.isListening.collectAsStateWithLifecycle()

    DisposableEffect(speechHelper) {
        onDispose { speechHelper.destroy() }
    }

    fun startPronunciationCheck() {
        onStopSpeaking()
        micPartialText = ""
        speechHelper.startListening()
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startPronunciationCheck()
        } else {
            onShowMessage("Разрешите доступ к микрофону для проверки произношения")
        }
    }

    fun togglePronunciationMic() {
        if (isListeningSpeech) {
            speechHelper.stopListening()
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            startPronunciationCheck()
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onLocalPhotoSelected(uri)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUriString?.let { runCatching { Uri.parse(it) }.getOrNull() }
        if (success && uri != null) {
            onLocalPhotoSelected(uri)
        }
        pendingCameraUriString = null
    }

    val cameraPermissionDeniedMsg = stringResource(R.string.camera_permission_denied)
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            runCatching {
                val (uri, _) = photoStorageManager.createCameraCaptureUri()
                pendingCameraUriString = uri.toString()
                cameraLauncher.launch(uri)
            }.onFailure {
                pendingCameraUriString = null
                onShowMessage("Камера недоступна на этом устройстве")
            }
        } else {
            onShowMessage(cameraPermissionDeniedMsg)
        }
    }

    fun launchCamera() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            runCatching {
                val (uri, _) = photoStorageManager.createCameraCaptureUri()
                pendingCameraUriString = uri.toString()
                cameraLauncher.launch(uri)
            }.onFailure {
                pendingCameraUriString = null
                onShowMessage("Камера недоступна на этом устройстве")
            }
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val hasLocalPhoto = !word.customImagePath.isNullOrBlank()

    StudioCanvasBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    title = {
                        Column(modifier = Modifier.padding(start = 6.dp)) {
                            Text(
                                text = word.parsedStage.titleRu,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = word.parsedTermTag.titleRu,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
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
                                modifier = Modifier.testTag("detail_back_button")
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onOpenWordFeedback,
                            modifier = Modifier.testTag("detail_feedback_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RateReview,
                                contentDescription = "Оставить отзыв о карточке",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier.testTag("detail_edit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Редактировать карточку",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        FavoriteStarButton(
                            isFavorite = word.isFavorite,
                            onClick = onToggleFavorite,
                            testTagName = "detail_star_button"
                        )
                        if (!word.isBuiltIn) {
                            IconButton(
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier.testTag("detail_delete_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.detail_delete_card),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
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
                        .widthIn(max = 700.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Studio 3D Photo Frame
                    Sculpted3DCard(
                        cornerRadius = 24.dp,
                        lipDepth = 4.5.dp,
                        contentPadding = PaddingValues(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        WordVisual(
                            word = word,
                            isAutoFetching = isAutoFetching,
                            cornerRadius = 18.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(224.dp)
                        )
                    }

                    // Tactile 3D Photo Controls (Custom workshop photo or built-in Studio 3D illustration)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Tactile3DButton(
                                onClick = {
                                    runCatching {
                                        galleryLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }.onFailure {
                                        onShowMessage("Не удалось открыть галерею на этом устройстве")
                                    }
                                },
                                variant = Tactile3DButtonVariant.Secondary,
                                lipDepth = 4.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("detail_gallery_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoLibrary,
                                    contentDescription = null,
                                    tint = ArticleDerBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Галерея",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }

                            Tactile3DButton(
                                onClick = { launchCamera() },
                                variant = Tactile3DButtonVariant.Secondary,
                                lipDepth = 4.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("detail_camera_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CameraAlt,
                                    contentDescription = null,
                                    tint = ArticleDerBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Камера",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }

                        if (hasLocalPhoto) {
                            Tactile3DButton(
                                onClick = onRemovePhotoAndDisableAuto,
                                variant = Tactile3DButtonVariant.Secondary,
                                lipDepth = 3.5.dp,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("detail_reset_photo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Вернуть 3D-иллюстрацию",
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Word Header & Big Tactile 3D Pronunciation Keys
                    Sculpted3DCard(
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ArticleBadge(wordType = word.parsedType, filled = true)
                                DifficultyBadge(difficulty = word.parsedDifficulty, showCefr = true)
                                if (word.grammarForm.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = readableAccent.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = word.grammarForm,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = readableAccent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = word.germanWord,
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = word.russianTranslation,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StageMiniBadge(stage = word.parsedStage)
                                TermTagBadge(termTag = word.parsedTermTag)
                            }

                            if (word.workshopTerm.isNotBlank()) {
                                WorkshopTermBadge(workshopTerm = word.workshopTerm)
                            }

                            if (word.breakdown.isNotBlank()) {
                                WordBreakdownPill(
                                    breakdown = word.breakdown,
                                    accentColor = readableAccent
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Tactile3DButton(
                                    onClick = { onSpeak(word.spokenGermanText, false) },
                                    containerColor = accent,
                                    contentColor = Color.White,
                                    cornerRadius = 16.dp,
                                    lipDepth = 5.dp,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
                                    modifier = Modifier
                                        .weight(1.15f)
                                        .testTag("detail_speak_normal_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VolumeUp,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Озвучить",
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }

                                Tactile3DButton(
                                    onClick = { onSpeak(word.spokenGermanText, true) },
                                    variant = Tactile3DButtonVariant.Secondary,
                                    cornerRadius = 16.dp,
                                    lipDepth = 4.dp,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 13.dp),
                                    modifier = Modifier
                                        .weight(0.85f)
                                        .testTag("detail_speak_slow_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SlowMotionVideo,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.detail_listen_slow),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            // Inline Pronunciation Check via Microphone
                            Tactile3DButton(
                                onClick = { togglePronunciationMic() },
                                variant = if (isListeningSpeech) Tactile3DButtonVariant.Red else Tactile3DButtonVariant.Secondary,
                                cornerRadius = 15.dp,
                                lipDepth = 3.5.dp,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("detail_pronunciation_mic_button")
                            ) {
                                Icon(
                                    imageVector = if (isListeningSpeech) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    contentDescription = null,
                                    tint = if (isListeningSpeech) Color.White else StudioIndigo,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = if (isListeningSpeech) {
                                        "Слушаю… нажмите, чтобы остановить"
                                    } else {
                                        "Проверить произношение вслух"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    color = if (isListeningSpeech) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (isListeningSpeech && micPartialText.isNotBlank()) {
                                Recessed3DTray(
                                    cornerRadius = 12.dp,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.GraphicEq,
                                            contentDescription = null,
                                            tint = StudioIndigo,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = micPartialText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            micEvaluation?.let { eval ->
                                val scoreColor = when {
                                    eval.scorePercent >= 75 -> ArticleDasGreen
                                    eval.scorePercent >= 45 -> StudioGold
                                    else -> ArticleDieRed
                                }
                                Recessed3DTray(
                                    cornerRadius = 14.dp,
                                    contentPadding = PaddingValues(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("detail_pronunciation_result")
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (eval.isGood) "Отличное произношение!" else "Попробуйте ещё раз",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = scoreColor
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = scoreColor.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = "${eval.scorePercent}%",
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = scoreColor,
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
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = chipColor.copy(alpha = 0.14f),
                                                    border = BorderStroke(1.dp, chipColor.copy(alpha = 0.35f))
                                                ) {
                                                    Text(
                                                        text = check.token,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = chipColor,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "Распознано: «${eval.spokenText}»",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Master's Tip (AI) Card — Clean Studio 3D with Indigo icon accent
                    Sculpted3DCard(
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(16.dp),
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
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = StudioIndigo,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Совет мастера (ИИ)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                if (cachedMasterTip != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        AiSourceBadge(source = cachedMasterTip.source)
                                        IconButton(
                                            onClick = {
                                                if (!isLoadingMasterTip) {
                                                    scope.launch {
                                                        isLoadingMasterTip = true
                                                        masterTipError = null
                                                        when (val res = onFetchMasterTip(word)) {
                                                            is AiResult.Success -> {
                                                                res.fallbackNoticeRu?.let { onShowMessage(it) }
                                                            }
                                                            is AiResult.Error -> {
                                                                masterTipError = res
                                                            }
                                                        }
                                                        isLoadingMasterTip = false
                                                    }
                                                }
                                            },
                                            modifier = Modifier.testTag("detail_refresh_master_tip_button")
                                        ) {
                                            if (isLoadingMasterTip) {
                                                CircularProgressIndicator(
                                                    strokeWidth = 2.dp,
                                                    color = StudioIndigo,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.Refresh,
                                                    contentDescription = "Обновить совет мастера",
                                                    tint = StudioIndigo,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (cachedMasterTip == null) {
                                Text(
                                    text = "Практическая шпаргалка: где применяют в немецком цеху, с чем путают и дополнительная рабочая фраза.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Tactile3DButton(
                                    onClick = {
                                        scope.launch {
                                            isLoadingMasterTip = true
                                            masterTipError = null
                                            when (val res = onFetchMasterTip(word)) {
                                                is AiResult.Success -> {
                                                    res.fallbackNoticeRu?.let { onShowMessage(it) }
                                                }
                                                is AiResult.Error -> {
                                                    masterTipError = res
                                                }
                                            }
                                            isLoadingMasterTip = false
                                        }
                                    },
                                    variant = Tactile3DButtonVariant.Indigo,
                                    enabled = !isLoadingMasterTip,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("detail_master_tip_button")
                                ) {
                                    if (isLoadingMasterTip) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.2.dp,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Спрашиваем мастера…",
                                            fontWeight = FontWeight.Bold
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Совет мастера / В чём разница?",
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = "1. Применение в немецком цеху",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = StudioIndigo
                                        )
                                        Text(
                                            text = cachedMasterTip.whereUsedRu,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    if (cachedMasterTip.differenceRu.isNotBlank()) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(
                                                text = "2. С чем путают и в чём отличие",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = StudioIndigo
                                            )
                                            Text(
                                                text = cachedMasterTip.differenceRu,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }

                                    if (cachedMasterTip.extraPhraseDe.isNotBlank()) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        Recessed3DTray(
                                            cornerRadius = 14.dp,
                                            contentPadding = PaddingValues(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "3. Живая рабочая фраза",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = StudioIndigo
                                                    )
                                                    SpeakIconButton(
                                                        onClick = { onSpeak(cachedMasterTip.extraPhraseDe, false) },
                                                        accentColor = StudioIndigo,
                                                        contentDescription = "Озвучить фразу мастера",
                                                        testTagName = "detail_master_tip_speak"
                                                    )
                                                }
                                                Text(
                                                    text = cachedMasterTip.extraPhraseDe,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                if (cachedMasterTip.extraPhraseRu.isNotBlank()) {
                                                    Text(
                                                        text = cachedMasterTip.extraPhraseRu,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            masterTipError?.let { err ->
                                AiErrorBanner(
                                    error = err,
                                    onOpenAiSettings = onOpenAiSettings,
                                    onSwitchToFastLiteModel = {
                                        onSwitchToFastLiteModel()
                                        masterTipError = null
                                        onShowMessage("Переключено на быструю Lite-модель — попробуйте снова")
                                    },
                                    onDownloadNano = {
                                        onDownloadNano()
                                        masterTipError = null
                                    }
                                )
                            }
                        }
                    }

                    // B1 Workplace Example Card with Left Semantic Article Bar
                    if (word.exampleDe.isNotBlank() || word.exampleRu.isNotBlank()) {
                        Sculpted3DCard(
                            cornerRadius = 22.dp,
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(6.dp)
                                        .fillMaxHeight()
                                        .background(accent)
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(R.string.detail_example_title),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = readableAccent
                                        )
                                        if (word.exampleDe.isNotBlank()) {
                                            SpeakIconButton(
                                                onClick = { onSpeak(word.exampleDe, false) },
                                                accentColor = accent,
                                                contentDescription = stringResource(R.string.detail_speak_example_cd),
                                                testTagName = "detail_speak_example_button"
                                            )
                                        }
                                    }
                                    if (word.exampleDe.isNotBlank()) {
                                        Text(
                                            text = word.exampleDe,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    if (word.exampleRu.isNotBlank()) {
                                        Text(
                                            text = word.exampleRu,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Deep Offline Linguistic & Werbetechnik Word Analysis Card
                    DeepWordAnalysisCard(
                        word = word,
                        onSpeak = onSpeak,
                        initiallyExpanded = true
                    )

                    // Real-World Workshop Dialogue Card (Instant Offline + AI Generation + Two-Speaker Audio)
                    val activeDialogue = remember(word.id, word.germanWord, word.russianTranslation, cachedWordDialogue) {
                        cachedWordDialogue ?: WorkshopDialogueProvider.getBuiltInDialogue(word)
                    }
                    WorkshopDialogueCard(
                        word = word,
                        dialogue = activeDialogue,
                        onSpeakDialogueLine = onSpeakDialogueLine,
                        onStopSpeaking = onStopSpeaking,
                        onGenerateAiDialogue = onGenerateWordDialogue,
                        onPracticeInAiDialog = { onPracticeInAiDialog(word) },
                        onOpenAiSettings = onOpenAiSettings,
                        onSwitchToFastLiteModel = onSwitchToFastLiteModel,
                        onDownloadNano = onDownloadNano,
                        onShowMessage = onShowMessage
                    )

                    // Spaced Repetition Status Card
                    Sculpted3DCard(
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = stringResource(R.string.detail_srs_title),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = srsLevelLabelRu(word.srsLevel),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Повторений: ${word.reviewCount}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            SrsLevelDots(srsLevel = word.srsLevel, accentColor = accent)
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        EditWordDialog(
            word = word,
            onDismiss = { showEditDialog = false },
            onSave = { german, type, grammar, ru, stage, tag, exDe, exRu, workshop, breakdown, imageQuery, disableAuto ->
                showEditDialog = false
                onEditWord(
                    german,
                    type,
                    grammar,
                    ru,
                    stage,
                    tag,
                    exDe,
                    exRu,
                    workshop,
                    breakdown,
                    imageQuery,
                    disableAuto
                )
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.detail_delete_confirm_title)) },
            text = { Text(stringResource(R.string.detail_delete_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteCustomWord()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}
