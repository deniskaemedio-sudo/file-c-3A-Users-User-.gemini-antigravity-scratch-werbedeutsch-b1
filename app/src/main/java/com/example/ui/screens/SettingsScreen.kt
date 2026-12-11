package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.audio.GermanTtsManager
import com.example.audio.GermanVoiceOption
import com.example.audio.TtsSpeedPreset
import com.example.data.ai.AiMode
import com.example.data.ai.AiResult
import com.example.data.ai.BatchPhotoCheckProgress
import com.example.data.ai.CloudGeminiModel
import com.example.data.ai.HybridConnectionTestResult
import com.example.data.ai.NanoStatusState
import com.example.data.local.ReminderSettings
import com.example.data.local.UserPrefsStore
import com.example.data.model.SessionLimit
import com.example.data.model.ThemeMode
import com.example.data.model.WordType
import com.example.notifications.StudyReminderManager
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.ArticleBadge
import com.example.ui.components.NoriMascotAvatar
import com.example.ui.components.NoriNotificationRationaleDialog
import com.example.ui.components.NoriOrange
import com.example.ui.components.Recessed3DSegmentedControl
import com.example.ui.components.Recessed3DTray
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.StudioCanvasBackground
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DChip
import com.example.ui.components.Tactile3DIconBadge
import com.example.ui.components.Tactile3DIconButton
import com.example.ui.components.ThreeDProgressBar
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalStudio3D
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioIndigo
import kotlinx.coroutines.launch

private data class GeminiModelPreset(
    val id: String,
    val badgeRu: String
)

private val GEMINI_MODEL_PRESETS = listOf(
    GeminiModelPreset(UserPrefsStore.DEFAULT_GEMINI_MODEL_ID, "по умолчанию · быстрая"),
    GeminiModelPreset(UserPrefsStore.PRO_GEMINI_MODEL_ID, "умная · глубокий разбор"),
    GeminiModelPreset(UserPrefsStore.FAST_LITE_GEMINI_MODEL_ID, "лёгкая · экономит лимит")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    currentThemeMode: ThemeMode,
    currentSessionLimit: SessionLimit,
    totalWordsCount: Int,
    currentAiMode: AiMode,
    nanoStatus: NanoStatusState,
    geminiApiKey: String,
    geminiModelId: String,
    blockedModels: Set<String>,
    availableCloudModels: List<CloudGeminiModel>,
    isLoadingCloudModels: Boolean,
    cloudModelsError: AiResult.Error?,
    uncheckedAiPhotoCount: Int,
    batchPhotoCheckProgress: BatchPhotoCheckProgress,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectSessionLimit: (SessionLimit) -> Unit,
    onSelectAiMode: (AiMode) -> Unit,
    onRefreshNanoStatus: () -> Unit,
    onDownloadNanoModel: () -> Unit,
    onSaveGeminiApiKey: (String) -> Unit,
    onSaveGeminiModelId: (String) -> Unit,
    onRefreshCloudModels: (apiKey: String) -> Unit,
    onTestGeminiConnection: suspend (apiKey: String, modelId: String) -> HybridConnectionTestResult,
    onStartBatchAiPhotoCheck: () -> Unit,
    onStopBatchAiPhotoCheck: () -> Unit,
    onExportJsonToUri: (Uri) -> Unit,
    onImportJsonFromUri: (uri: Uri, updateExisting: Boolean) -> Unit,
    onImportJsonText: (rawJson: String, updateExisting: Boolean) -> Unit,
    onExportZipToUri: (Uri) -> Unit,
    onImportZipFromUri: (uri: Uri, updateExisting: Boolean) -> Unit,
    dailyGoalWords: Int,
    reminderSettings: ReminderSettings,
    onSelectDailyGoal: (Int) -> Unit,
    onUpdateReminderSettings: (enabled: Boolean, hour: Int, minute: Int) -> Unit,
    feedbackEntriesCount: Int,
    onOpenTesterFeedback: () -> Unit,
    availableGermanVoices: List<GermanVoiceOption>,
    activeVoiceSummary: String,
    selectedTtsVoiceName: String,
    ttsSpeechRate: Float,
    onSelectTtsVoiceName: (String) -> Unit,
    onSelectTtsSpeechRate: (Float) -> Unit,
    onPreviewVoice: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val studio = LocalStudio3D.current

    var showPasteJsonDialog by remember { mutableStateOf(false) }
    var updateExistingOnImport by remember { mutableStateOf(false) }

    var apiKeyInput by remember { mutableStateOf(geminiApiKey) }
    var lastCommittedKey by remember { mutableStateOf(geminiApiKey) }
    var modelInput by remember { mutableStateOf(geminiModelId) }
    var lastCommittedModel by remember { mutableStateOf(geminiModelId) }
    var showApiKeyPlain by remember { mutableStateOf(false) }
    var showKeyGuide by remember { mutableStateOf(false) }
    var isTestingConnection by remember { mutableStateOf(false) }
    var connectionResult by remember { mutableStateOf<HybridConnectionTestResult?>(null) }

    val blockedLower = remember(blockedModels) {
        blockedModels.map { it.trim().lowercase() }.toSet()
    }

    LaunchedEffect(Unit) {
        onRefreshNanoStatus()
    }
    LaunchedEffect(geminiApiKey) {
        if (geminiApiKey != lastCommittedKey && apiKeyInput == lastCommittedKey) {
            apiKeyInput = geminiApiKey
            lastCommittedKey = geminiApiKey
        }
    }
    LaunchedEffect(geminiModelId) {
        if (geminiModelId != lastCommittedModel) {
            modelInput = geminiModelId
            lastCommittedModel = geminiModelId
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            onExportJsonToUri(uri)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportJsonFromUri(uri, updateExistingOnImport)
        }
    }

    val exportZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) {
            onExportZipToUri(uri)
        }
    }

    val importZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportZipFromUri(uri, updateExistingOnImport)
        }
    }

    var pendingTestNotificationAfterGrant by remember { mutableStateOf(false) }
    var showNotifRationaleDialog by remember { mutableStateOf(false) }
    var showTimePickerDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val wasTestRequest = pendingTestNotificationAfterGrant
        pendingTestNotificationAfterGrant = false
        if (granted) {
            if (wasTestRequest) {
                scope.launch {
                    val ok = StudyReminderManager.sendRotatedDailyNotification(context)
                    onShowMessage(
                        if (ok) "Нори отправил тестовое уведомление!"
                        else "Не удалось показать уведомление"
                    )
                }
            } else {
                onUpdateReminderSettings(true, reminderSettings.hour, reminderSettings.minute)
                onShowMessage("Ежедневное напоминание Нори включено на ${reminderSettings.formattedTime}")
            }
        } else {
            onShowMessage("Разрешите уведомления в настройках Android, чтобы Нори мог напоминать о занятиях")
        }
    }

    StudioCanvasBackground {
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
                    .widthIn(max = 700.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Studio 3D Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Tactile3DIconButton(
                        onClick = onBack,
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.detail_back_cd),
                        modifier = Modifier.testTag("settings_back_button")
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Настройки",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "ИИ · Голос озвучки · Тема · Бэкап",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // =============================================================
                // SECTION 1: HYBRID AI ASSISTANT (CLOUD GEMINI + ON-DEVICE NANO)
                // =============================================================
                Sculpted3DCard(
                    cornerRadius = 22.dp,
                    lipDepth = 4.dp,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Tactile3DIconBadge(
                                icon = Icons.Rounded.AutoAwesome,
                                containerColor = StudioIndigo,
                                size = 42.dp,
                                iconSize = 22.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ИИ-помощник (Gemini)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Облако + офлайн Gemini Nano",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // 1A. Recessed 3D Segmented Mode Switcher
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Режим работы ИИ",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Recessed3DSegmentedControl(
                                options = AiMode.entries,
                                selectedOption = currentAiMode,
                                labelProvider = { it.shortChipRu },
                                onSelect = onSelectAiMode,
                                activeColor = StudioIndigo,
                                testTagPrefix = "settings_ai_mode"
                            )
                            Text(
                                text = currentAiMode.descriptionRu,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // 1B. On-Device Gemini Nano Status Tray
                        val nanoAccent = when (nanoStatus) {
                            NanoStatusState.Available -> ArticleDasGreen
                            NanoStatusState.Downloadable,
                            is NanoStatusState.Downloading -> ArticleDerBlue
                            NanoStatusState.Checking -> StudioIndigo
                            is NanoStatusState.Unavailable -> StudioGold
                        }
                        Recessed3DTray(
                            cornerRadius = 16.dp,
                            contentPadding = PaddingValues(13.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_nano_status_card")
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PhoneAndroid,
                                            contentDescription = null,
                                            tint = nanoAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "Локальный ИИ (Gemini Nano)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    IconButton(
                                        onClick = onRefreshNanoStatus,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .testTag("settings_nano_refresh_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = "Обновить статус Gemini Nano",
                                            tint = nanoAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                when (val st = nanoStatus) {
                                    NanoStatusState.Checking -> {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                strokeWidth = 2.dp,
                                                color = nanoAccent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Проверяем поддержку на устройстве...",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    NanoStatusState.Available -> {
                                        Text(
                                            text = "✅ Готов к офлайн-работе — сработает без сети и без API-ключа.",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ArticleDasGreen
                                        )
                                    }

                                    NanoStatusState.Downloadable -> {
                                        Text(
                                            text = "Доступен для загрузки на телефон. После установки работает полностью офлайн.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Tactile3DButton(
                                            onClick = onDownloadNanoModel,
                                            variant = Tactile3DButtonVariant.Green,
                                            cornerRadius = 13.dp,
                                            lipDepth = 3.5.dp,
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("settings_download_nano_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Download,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Скачать локальный ИИ",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }

                                    is NanoStatusState.Downloading -> {
                                        val progress = st.progressFraction
                                        val detailText = if (st.totalBytes > 0L) {
                                            val dlMb = st.bytesDownloaded / (1024 * 1024)
                                            val totMb = (st.totalBytes / (1024 * 1024)).coerceAtLeast(1L)
                                            "Скачивается Gemini Nano: $dlMb / $totMb МБ"
                                        } else {
                                            "Скачивается модель Gemini Nano..."
                                        }
                                        Text(
                                            text = detailText,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ArticleDerBlue
                                        )
                                        ThreeDProgressBar(
                                            progress = progress ?: 0.35f,
                                            height = 10.dp,
                                            fillColor = ArticleDerBlue
                                        )
                                    }

                                    is NanoStatusState.Unavailable -> {
                                        Row(
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Info,
                                                contentDescription = null,
                                                tint = StudioGold,
                                                modifier = Modifier.size(17.dp)
                                            )
                                            Text(
                                                text = "Не поддерживается этим устройством — укажите облачный API-ключ ниже.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = studio.cardBorder)

                        // 1C. Cloud Gemini BYOK Block
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Cloud,
                                contentDescription = null,
                                tint = ArticleDerBlue,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = "Облачный Gemini (API-ключ)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Хранится локально на устройстве. Словарь, озвучка и тренировки всегда работают офлайн.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = apiKeyInput,
                            onValueChange = {
                                apiKeyInput = it
                                lastCommittedKey = it.trim()
                                connectionResult = null
                                onSaveGeminiApiKey(it)
                            },
                            label = { Text("Личный Gemini API-ключ") },
                            placeholder = { Text("AIzaSy...", fontFamily = JetBrainsMonoFontFamily) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Key,
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp)
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = { showApiKeyPlain = !showApiKeyPlain },
                                    modifier = Modifier.testTag("settings_toggle_key_visibility")
                                ) {
                                    Icon(
                                        imageVector = if (showApiKeyPlain) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (showApiKeyPlain) "Скрыть ключ" else "Показать ключ"
                                    )
                                }
                            },
                            visualTransformation = if (showApiKeyPlain) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 13.sp
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_gemini_key_input")
                        )

                        // Compact, non-clipping Paste + Get Key 3D buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Tactile3DButton(
                                onClick = {
                                    val clip = UserPrefsStore.sanitizeApiKey(clipboardManager.getText()?.text)
                                    if (clip.isNotBlank()) {
                                        apiKeyInput = clip
                                        lastCommittedKey = clip
                                        connectionResult = null
                                        onSaveGeminiApiKey(clip)
                                        onRefreshCloudModels(clip)
                                    }
                                },
                                variant = Tactile3DButtonVariant.Secondary,
                                cornerRadius = 14.dp,
                                lipDepth = 3.5.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_paste_key_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentPaste,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Вставить",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Tactile3DButton(
                                onClick = {
                                    runCatching {
                                        val intent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://aistudio.google.com/apikey")
                                        )
                                        context.startActivity(intent)
                                    }
                                },
                                variant = Tactile3DButtonVariant.Secondary,
                                cornerRadius = 14.dp,
                                lipDepth = 3.5.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_get_free_key_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Получить ключ",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Compact collapsible 3-step key instruction
                        Recessed3DTray(
                            cornerRadius = 14.dp,
                            contentPadding = PaddingValues(horizontal = 13.dp, vertical = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showKeyGuide = !showKeyGuide }
                                .testTag("settings_key_guide_toggle")
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Как получить бесплатный ключ (3 шага)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = StudioIndigo,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = if (showKeyGuide) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                        tint = StudioIndigo,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                AnimatedVisibility(visible = showKeyGuide) {
                                    Column(
                                        modifier = Modifier.padding(top = 4.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = "1) Войдите в Google-аккаунт на aistudio.google.com/apikey.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "2) Нажмите «Create API key» (карта не нужна).",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "3) Скопируйте ключ и вставьте его в поле выше.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        // Cloud Model Selection Chips (Strictly filtered: NO blocked models, NO legacy 1.x/2.x)
                        val displayedPresets = remember(availableCloudModels, blockedLower) {
                            val filteredLive = availableCloudModels
                                .filter { m ->
                                    val lower = m.id.trim().lowercase()
                                    lower !in blockedLower && !UserPrefsStore.isLegacyGeminiModel(m.id)
                                }
                            if (filteredLive.isNotEmpty()) {
                                filteredLive.map { m ->
                                    val badge = when {
                                        m.id.equals(UserPrefsStore.DEFAULT_GEMINI_MODEL_ID, ignoreCase = true) ->
                                            "по умолчанию · рекомендуемая"
                                        m.id.equals(UserPrefsStore.PRO_GEMINI_MODEL_ID, ignoreCase = true) ->
                                            "умная · глубокий разбор"
                                        m.id.equals(UserPrefsStore.FAST_LITE_GEMINI_MODEL_ID, ignoreCase = true) ->
                                            "лёгкая · экономит лимит"
                                        m.isRecommended -> "рекомендуемая · ваш ключ"
                                        m.isFlash && m.isLite -> "быстрая · экономит лимит"
                                        m.isFlash -> "быстрая · универсальная"
                                        else -> "доступна по ключу"
                                    }
                                    GeminiModelPreset(m.id, badge)
                                }
                            } else {
                                GEMINI_MODEL_PRESETS.filter { preset ->
                                    preset.id.lowercase() !in blockedLower &&
                                        !UserPrefsStore.isLegacyGeminiModel(preset.id)
                                }.ifEmpty { GEMINI_MODEL_PRESETS }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Облачная модель Gemini",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (availableCloudModels.isNotEmpty()) {
                                            "Актуальных моделей: ${displayedPresets.size}"
                                        } else {
                                            "Обновите список моделей вашего ключа"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Tactile3DChip(
                                    label = if (isLoadingCloudModels) "Загрузка..." else "Модели",
                                    selected = false,
                                    onClick = {
                                        if (!isLoadingCloudModels && apiKeyInput.trim().isNotEmpty()) {
                                            val trimmedKey = apiKeyInput.trim()
                                            onSaveGeminiApiKey(trimmedKey)
                                            onRefreshCloudModels(trimmedKey)
                                        }
                                    },
                                    accentColor = StudioIndigo,
                                    leadingIcon = Icons.Rounded.Refresh,
                                    modifier = Modifier.testTag("settings_refresh_models_button")
                                )
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(displayedPresets, key = { it.id }) { preset ->
                                    val selected = modelInput.trim().equals(preset.id, ignoreCase = true)
                                    Tactile3DChip(
                                        label = preset.id,
                                        sublabel = preset.badgeRu,
                                        selected = selected,
                                        onClick = {
                                            modelInput = preset.id
                                            lastCommittedModel = preset.id
                                            connectionResult = null
                                            onSaveGeminiModelId(preset.id)
                                        },
                                        accentColor = StudioIndigo,
                                        modifier = Modifier.testTag("settings_model_chip_${preset.id}")
                                    )
                                }
                            }

                            cloudModelsError?.let { err ->
                                AiErrorBanner(error = err)
                            }

                            OutlinedTextField(
                                value = modelInput,
                                onValueChange = {
                                    modelInput = it
                                    connectionResult = null
                                    if (it.isNotBlank()) {
                                        lastCommittedModel = it.trim().removePrefix("models/")
                                        onSaveGeminiModelId(it)
                                    }
                                },
                                label = { Text("ID модели (подбирается автоматически или вручную)") },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 13.sp
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_model_manual_input")
                            )
                        }

                        // Hybrid Test Connection 3D Button
                        Tactile3DButton(
                            onClick = {
                                val trimmedKey = UserPrefsStore.sanitizeApiKey(apiKeyInput)
                                val trimmedModel = UserPrefsStore.sanitizeModelId(modelInput)
                                apiKeyInput = trimmedKey
                                lastCommittedKey = trimmedKey
                                lastCommittedModel = trimmedModel
                                onSaveGeminiApiKey(trimmedKey)
                                onSaveGeminiModelId(trimmedModel)
                                scope.launch {
                                    isTestingConnection = true
                                    connectionResult = null
                                    try {
                                        val res = onTestGeminiConnection(trimmedKey, trimmedModel)
                                        res.resolvedModelId?.let { healed ->
                                            modelInput = healed
                                            lastCommittedModel = healed
                                            onSaveGeminiModelId(healed)
                                        }
                                        connectionResult = res
                                    } finally {
                                        isTestingConnection = false
                                    }
                                }
                            },
                            variant = Tactile3DButtonVariant.Indigo,
                            enabled = !isTestingConnection,
                            cornerRadius = 16.dp,
                            lipDepth = 5.dp,
                            contentPadding = PaddingValues(vertical = 13.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_test_ai_button")
                        ) {
                            if (isTestingConnection) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Проверяем соединение...",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.WifiTethering,
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Проверить соединение",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        // Hybrid Connection Test Result Status
                        connectionResult?.let { testRes ->
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                when (val cloud = testRes.cloudResult) {
                                    is AiResult.Success -> {
                                        val activeModelLabel = testRes.resolvedModelId
                                            ?: cloud.resolvedModelId
                                            ?: modelInput.trim()
                                        Recessed3DTray(
                                            cornerRadius = 14.dp,
                                            contentPadding = PaddingValues(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("settings_ai_test_success")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = ArticleDasGreen,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Text(
                                                        text = "Облако подключено · ${cloud.latencyMs} мс",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = ArticleDasGreen
                                                    )
                                                    if (activeModelLabel.isNotBlank()) {
                                                        Text(
                                                            text = "Модель: $activeModelLabel",
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontSize = 11.sp,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                    cloud.fallbackNoticeRu?.let { note ->
                                                        Text(
                                                            text = note,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    is AiResult.Error -> {
                                        AiErrorBanner(
                                            error = cloud,
                                            onSwitchToFastLiteModel = {
                                                val currentTrimmed = modelInput.trim()
                                                val eligible = displayedPresets.filter {
                                                    it.id.lowercase() !in blockedLower &&
                                                        !UserPrefsStore.isLegacyGeminiModel(it.id)
                                                }
                                                val liteModel = eligible.firstOrNull {
                                                    it.id.contains("lite", ignoreCase = true) &&
                                                        !it.id.equals(currentTrimmed, ignoreCase = true)
                                                }?.id
                                                    ?: eligible.firstOrNull {
                                                        it.id.contains("lite", ignoreCase = true)
                                                    }?.id
                                                    ?: UserPrefsStore.FAST_LITE_GEMINI_MODEL_ID
                                                modelInput = liteModel
                                                lastCommittedModel = liteModel
                                                onSaveGeminiModelId(liteModel)
                                                connectionResult = null
                                            },
                                            onDownloadNano = if (testRes.nanoStatus is NanoStatusState.Downloadable) {
                                                { onDownloadNanoModel() }
                                            } else null
                                        )
                                    }
                                }

                                val nanoReadyOnCloudError = testRes.nanoStatus is NanoStatusState.Available &&
                                    testRes.cloudResult is AiResult.Error
                                val nanoLine = when (testRes.nanoStatus) {
                                    NanoStatusState.Available -> if (nanoReadyOnCloudError) {
                                        "📱 Gemini Nano готов — в режиме «Авто» ИИ сам переключится на него при перегрузке облака"
                                    } else {
                                        "📱 Gemini Nano на телефоне: готов к офлайн-работе"
                                    }
                                    NanoStatusState.Downloadable -> "📱 Gemini Nano: доступен к скачиванию"
                                    is NanoStatusState.Downloading -> "📱 Gemini Nano: сейчас скачивается"
                                    NanoStatusState.Checking -> "📱 Gemini Nano: проверка..."
                                    is NanoStatusState.Unavailable -> "📱 Gemini Nano: не поддерживается"
                                }
                                Recessed3DTray(
                                    cornerRadius = 12.dp,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_nano_test_summary")
                                ) {
                                    Text(
                                        text = nanoLine,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (nanoReadyOnCloudError) ArticleDasGreen else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                    }
                }

                // =============================================================
                // SECTION 1.5: GERMAN VOICE & TTS SPEED SETTINGS
                // =============================================================
                Sculpted3DCard(
                    cornerRadius = 22.dp,
                    lipDepth = 4.dp,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Tactile3DIconBadge(
                                icon = Icons.Rounded.RecordVoiceOver,
                                containerColor = ArticleDerBlue,
                                size = 42.dp,
                                iconSize = 22.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Голос и озвучка (DE)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = activeVoiceSummary,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Темп речи",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Recessed3DSegmentedControl(
                                options = TtsSpeedPreset.entries,
                                selectedOption = TtsSpeedPreset.closestTo(ttsSpeechRate),
                                labelProvider = { it.labelRu },
                                onSelect = { preset -> onSelectTtsSpeechRate(preset.rate) },
                                activeColor = ArticleDerBlue,
                                testTagPrefix = "settings_tts_speed"
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (availableGermanVoices.isNotEmpty()) {
                                    "Выберите немецкий голос (${availableGermanVoices.size} найдено)"
                                } else {
                                    "Выбор немецкого голоса"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item(key = "tts_voice_auto") {
                                    Tactile3DChip(
                                        label = "Авто (HD)",
                                        sublabel = "Лучший нейро",
                                        selected = selectedTtsVoiceName.isBlank(),
                                        onClick = {
                                            onSelectTtsVoiceName("")
                                            onPreviewVoice("Guten Tag! Das ist die automatische deutsche Stimme.")
                                        },
                                        accentColor = ArticleDerBlue,
                                        modifier = Modifier.testTag("settings_voice_auto")
                                    )
                                }
                                items(availableGermanVoices, key = { it.voiceName }) { voice ->
                                    Tactile3DChip(
                                        label = voice.displayLabelRu,
                                        sublabel = voice.qualityBadgeRu,
                                        selected = selectedTtsVoiceName == voice.voiceName,
                                        onClick = {
                                            onSelectTtsVoiceName(voice.voiceName)
                                            onPreviewVoice("Hallo! Wir messen die Fassade mit dem Lasermessgerät.")
                                        },
                                        accentColor = ArticleDerBlue,
                                        modifier = Modifier.testTag("settings_voice_${voice.voiceName}")
                                    )
                                }
                            }
                            if (availableGermanVoices.isEmpty()) {
                                Text(
                                    text = "Чтобы звучал живой нейронный голос Google вместо стандартного, откройте «Голоса Android» и выберите «Речевые сервисы Google» → Немецкий (Германия).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Tactile3DButton(
                                onClick = {
                                    onPreviewVoice("Guten Tag! Wir messen die Fassade mit dem Lasermessgerät.")
                                },
                                variant = Tactile3DButtonVariant.Primary,
                                cornerRadius = 15.dp,
                                lipDepth = 4.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_preview_voice_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Проверить",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                            Tactile3DButton(
                                onClick = {
                                    val opened = runCatching {
                                        context.startActivity(GermanTtsManager.createSystemTtsSettingsIntent())
                                    }.isSuccess
                                    if (!opened) {
                                        runCatching {
                                            context.startActivity(GermanTtsManager.createInstallTtsDataIntent())
                                        }
                                    }
                                },
                                variant = Tactile3DButtonVariant.Secondary,
                                cornerRadius = 15.dp,
                                lipDepth = 4.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_system_tts_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = ArticleDerBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Голоса Android",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // =============================================================
                // SECTION 2: DAILY TRAINING SESSION LIMIT
                // =============================================================
                Sculpted3DCard(
                    cornerRadius = 22.dp,
                    lipDepth = 4.dp,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Размер сессии тренировки",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Количество карточек за один подход в повторении (по умолчанию — 20).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Recessed3DSegmentedControl(
                            options = SessionLimit.entries,
                            selectedOption = currentSessionLimit,
                            labelProvider = { it.chipLabelRu },
                            onSelect = onSelectSessionLimit,
                            activeColor = ArticleDerBlue,
                            testTagPrefix = "session_limit"
                        )
                    }
                }

                // =============================================================
                // SECTION 2B: DAILY GOAL & SMART STUDY REMINDERS
                // =============================================================
                Sculpted3DCard(
                    cornerRadius = 22.dp,
                    lipDepth = 4.dp,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val goalPresets = remember { listOf(10, 15, 20, 30) }
                    val timePresets = remember {
                        listOf(
                            8 to 0,
                            12 to 30,
                            18 to 0,
                            19 to 0,
                            20 to 30,
                            21 to 30
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NoriMascotAvatar(size = 44.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Напоминания кота Нори и цель дня",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Ежедневное напоминание, защита серии в 20:00 и мягкий возврат",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Цель на день (слов)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Recessed3DSegmentedControl(
                                options = goalPresets,
                                selectedOption = if (dailyGoalWords in goalPresets) dailyGoalWords else 15,
                                labelProvider = { "$it/д" },
                                onSelect = onSelectDailyGoal,
                                activeColor = ArticleDasGreen,
                                testTagPrefix = "daily_goal"
                            )
                        }

                        Recessed3DTray(
                            cornerRadius = 14.dp,
                            contentPadding = PaddingValues(horizontal = 13.dp, vertical = 8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Ежедневное напоминание",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (reminderSettings.enabled) {
                                            "Запланировано каждый день около ${reminderSettings.formattedTime}"
                                        } else {
                                            "Отключено — включите, чтобы не терять серию дней"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = reminderSettings.enabled,
                                    onCheckedChange = { wantEnabled ->
                                        if (wantEnabled) {
                                            if (StudyReminderManager.hasNotificationPermission(context)) {
                                                onUpdateReminderSettings(true, reminderSettings.hour, reminderSettings.minute)
                                                onShowMessage("Напоминание Нори включено на ${reminderSettings.formattedTime}")
                                            } else if (
                                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                                !StudyReminderManager.isRuntimeNotificationPermissionGranted(context)
                                            ) {
                                                pendingTestNotificationAfterGrant = false
                                                showNotifRationaleDialog = true
                                            } else {
                                                onShowMessage("Разрешите уведомления для приложения в системных настройках Android")
                                            }
                                        } else {
                                            onUpdateReminderSettings(false, reminderSettings.hour, reminderSettings.minute)
                                            onShowMessage("Напоминания отключены")
                                        }
                                    },
                                    modifier = Modifier.testTag("settings_reminder_switch")
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Время ежедневного напоминания: ${reminderSettings.formattedTime}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Tactile3DChip(
                                    label = "Выбрать время",
                                    selected = false,
                                    accentColor = NoriOrange,
                                    leadingIcon = Icons.Rounded.Schedule,
                                    onClick = { showTimePickerDialog = true },
                                    modifier = Modifier.testTag("settings_open_time_picker_button")
                                )
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(timePresets, key = { "${it.first}_${it.second}" }) { (h, m) ->
                                    val label = "%02d:%02d".format(h, m)
                                    val isSelected = reminderSettings.hour == h && reminderSettings.minute == m
                                    Tactile3DChip(
                                        label = label,
                                        selected = isSelected,
                                        accentColor = NoriOrange,
                                        onClick = {
                                            onUpdateReminderSettings(reminderSettings.enabled, h, m)
                                            if (reminderSettings.enabled) {
                                                onShowMessage("Время напоминания изменено на $label")
                                            }
                                        },
                                        modifier = Modifier.testTag("settings_reminder_time_${h}_${m}")
                                    )
                                }
                            }
                        }

                        Tactile3DButton(
                            onClick = {
                                if (StudyReminderManager.hasNotificationPermission(context)) {
                                    scope.launch {
                                        val ok = StudyReminderManager.sendRotatedDailyNotification(context)
                                        onShowMessage(
                                            if (ok) "Нори отправил тестовое уведомление!"
                                            else "Не удалось показать уведомление"
                                        )
                                    }
                                } else if (
                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !StudyReminderManager.isRuntimeNotificationPermissionGranted(context)
                                ) {
                                    pendingTestNotificationAfterGrant = true
                                    showNotifRationaleDialog = true
                                } else {
                                    onShowMessage("Уведомления отключены в системных настройках Android")
                                }
                            },
                            variant = Tactile3DButtonVariant.Secondary,
                            cornerRadius = 14.dp,
                            lipDepth = 3.5.dp,
                            contentPadding = PaddingValues(vertical = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_test_notification_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = NoriOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Отправить тестовое уведомление",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // =============================================================
                // SECTION 3: THEME SWITCHER
                // =============================================================
                Sculpted3DCard(
                    cornerRadius = 22.dp,
                    lipDepth = 4.dp,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = "Оформление",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Recessed3DSegmentedControl(
                            options = ThemeMode.entries,
                            selectedOption = currentThemeMode,
                            labelProvider = { it.labelRu },
                            iconProvider = { mode ->
                                when (mode) {
                                    ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                                    ThemeMode.LIGHT -> Icons.Rounded.LightMode
                                    ThemeMode.DARK -> Icons.Rounded.DarkMode
                                }
                            },
                            onSelect = onSelectThemeMode,
                            activeColor = ArticleDerBlue,
                            testTagPrefix = "theme_mode"
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Цветовое кодирование артиклей",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ArticleBadge(wordType = WordType.DER, filled = true)
                                ArticleBadge(wordType = WordType.DIE, filled = true)
                                ArticleBadge(wordType = WordType.DAS, filled = true)
                                ArticleBadge(wordType = WordType.VERB, filled = true)
                                ArticleBadge(wordType = WordType.ADJECTIVE, filled = true)
                                ArticleBadge(wordType = WordType.PHRASE, filled = true)
                            }
                        }
                    }
                }

                // =============================================================
                // SECTION 4: JSON BACKUP EXPORT & IMPORT
                // =============================================================
                Sculpted3DCard(
                    cornerRadius = 22.dp,
                    lipDepth = 4.dp,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "База слов и импорт (JSON)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "В локальной базе $totalWordsCount слов. Загружайте подборки текстом или делайте резервную копию файлом.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Recessed3DTray(
                            cornerRadius = 14.dp,
                            contentPadding = PaddingValues(horizontal = 13.dp, vertical = 8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Обновлять существующие слова",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Обновит переводы и примеры, сохранив прогресс и избранное",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = updateExistingOnImport,
                                    onCheckedChange = { updateExistingOnImport = it },
                                    modifier = Modifier.testTag("import_update_existing_switch")
                                )
                            }
                        }

                        Text(
                            text = "Полный архив ZIP (слова + ваши фото из цеха)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Tactile3DButton(
                                onClick = {
                                    runCatching { exportZipLauncher.launch("werbedeutsch_full_backup.zip") }
                                        .onFailure { onShowMessage("Не удалось открыть файловый менеджер") }
                                },
                                variant = Tactile3DButtonVariant.Green,
                                cornerRadius = 15.dp,
                                lipDepth = 4.5.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_zip_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderZip,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Экспорт ZIP",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }

                            Tactile3DButton(
                                onClick = {
                                    runCatching {
                                        importZipLauncher.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
                                    }.onFailure { onShowMessage("Не удалось открыть файловый менеджер") }
                                },
                                variant = Tactile3DButtonVariant.Secondary,
                                cornerRadius = 15.dp,
                                lipDepth = 4.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("import_zip_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    tint = ArticleDasGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Импорт ZIP",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }

                        HorizontalDivider(color = studio.cardBorder)

                        Tactile3DButton(
                            onClick = { showPasteJsonDialog = true },
                            variant = Tactile3DButtonVariant.Secondary,
                            cornerRadius = 15.dp,
                            lipDepth = 4.dp,
                            contentPadding = PaddingValues(vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("paste_json_button")
                        ) {
                            Icon(imageVector = Icons.Rounded.DataObject, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Вставить JSON текстом",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Tactile3DButton(
                            onClick = {
                                runCatching {
                                    importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                }.onFailure { onShowMessage("Не удалось открыть файловый менеджер") }
                            },
                            variant = Tactile3DButtonVariant.Secondary,
                            cornerRadius = 15.dp,
                            lipDepth = 4.dp,
                            contentPadding = PaddingValues(vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("import_json_button")
                        ) {
                            Icon(imageVector = Icons.Rounded.Download, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Импортировать из файла (JSON)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Tactile3DButton(
                            onClick = {
                                runCatching { exportLauncher.launch("werbedeutsch_backup.json") }
                                    .onFailure { onShowMessage("Не удалось открыть файловый менеджер") }
                            },
                            variant = Tactile3DButtonVariant.Primary,
                            cornerRadius = 16.dp,
                            lipDepth = 5.dp,
                            contentPadding = PaddingValues(vertical = 13.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("export_json_button")
                        ) {
                            Icon(imageVector = Icons.Rounded.Upload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Экспортировать бэкап (JSON)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // =============================================================
                // SECTION 5: TESTER & CLIENT FEEDBACK JOURNAL (OFFLINE + SHARE)
                // =============================================================
                Sculpted3DCard(
                    cornerRadius = 22.dp,
                    lipDepth = 4.dp,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Tactile3DIconBadge(
                                    icon = Icons.Rounded.RateReview,
                                    containerColor = ArticleDasGreen,
                                    size = 38.dp,
                                    iconSize = 20.dp
                                )
                                Text(
                                    text = "Отзывы и тест UX",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = studio.recessedTray
                            ) {
                                Text(
                                    text = "$feedbackEntriesCount зап.",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = "Локальный журнал замечаний по дизайну и терминам с отправкой через Share.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Tactile3DButton(
                            onClick = onOpenTesterFeedback,
                            variant = Tactile3DButtonVariant.Green,
                            cornerRadius = 15.dp,
                            lipDepth = 4.dp,
                            contentPadding = PaddingValues(vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_open_feedback_button")
                        ) {
                            Icon(imageVector = Icons.Rounded.RateReview, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Открыть журнал отзывов",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPasteJsonDialog) {
        PasteJsonImportDialog(
            updateExisting = updateExistingOnImport,
            onDismiss = { showPasteJsonDialog = false },
            onImport = { rawText ->
                showPasteJsonDialog = false
                onImportJsonText(rawText, updateExistingOnImport)
            }
        )
    }

    if (showNotifRationaleDialog && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        NoriNotificationRationaleDialog(
            onConfirmAllow = {
                showNotifRationaleDialog = false
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            },
            onDismissLater = {
                showNotifRationaleDialog = false
                pendingTestNotificationAfterGrant = false
            }
        )
    }

    if (showTimePickerDialog) {
        val pickerState = rememberTimePickerState(
            initialHour = reminderSettings.hour,
            initialMinute = reminderSettings.minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePickerDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NoriMascotAvatar(size = 36.dp)
                    Text(
                        text = "Время напоминания Нори",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = pickerState)
                }
            },
            confirmButton = {
                Tactile3DButton(
                    onClick = {
                        val chosenHour = pickerState.hour
                        val chosenMinute = pickerState.minute
                        showTimePickerDialog = false
                        onUpdateReminderSettings(reminderSettings.enabled, chosenHour, chosenMinute)
                        val formatted = "%02d:%02d".format(chosenHour, chosenMinute)
                        onShowMessage("Время напоминания установлено на $formatted")
                    },
                    containerColor = NoriOrange,
                    contentColor = Color.White,
                    cornerRadius = 12.dp,
                    lipDepth = 3.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
                    modifier = Modifier.testTag("settings_confirm_time_picker_button")
                ) {
                    Text(
                        text = "Сохранить",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showTimePickerDialog = false },
                    modifier = Modifier.testTag("settings_cancel_time_picker_button")
                ) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun PasteJsonImportDialog(
    updateExisting: Boolean,
    onDismiss: () -> Unit,
    onImport: (String) -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val studio = LocalStudio3D.current
    var jsonText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        containerColor = studio.cardSurface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .widthIn(max = 620.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DataObject,
                    contentDescription = null,
                    tint = ArticleDerBlue
                )
                Text(
                    text = "Вставить JSON текстом",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (updateExisting) {
                        "Включено обновление существующих слов (с сохранением прогресса). Вставьте JSON-массив карточек:"
                    } else {
                        "Вставьте JSON-массив карточек с полями processStage (1–7), wordType, article, word, translationRu и др.:"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Tactile3DChip(
                        label = "Из буфера",
                        selected = false,
                        onClick = {
                            val clipText = clipboardManager.getText()?.text
                            if (!clipText.isNullOrBlank()) {
                                jsonText = clipText
                            }
                        },
                        accentColor = ArticleDerBlue,
                        leadingIcon = Icons.Rounded.ContentPaste,
                        modifier = Modifier.testTag("paste_from_clipboard_button")
                    )

                    if (jsonText.isNotBlank()) {
                        TextButton(
                            onClick = { jsonText = "" },
                            modifier = Modifier.testTag("clear_json_text_button")
                        ) {
                            Text("Очистить")
                        }
                    }
                }

                OutlinedTextField(
                    value = jsonText,
                    onValueChange = { jsonText = it },
                    placeholder = {
                        Text(
                            text = "[\n  {\n    \"processStage\": 1,\n    \"wordType\": \"Материал\",\n    \"article\": \"die\",\n    \"word\": \"Alu-Verbundplatte\",\n    \"translationRu\": \"Композитная панель\"\n  }\n]",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp
                        )
                    },
                    textStyle = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    ),
                    shape = RoundedCornerShape(14.dp),
                    minLines = 7,
                    maxLines = 12,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 180.dp, max = 300.dp)
                        .testTag("paste_json_input")
                )
            }
        },
        confirmButton = {
            Tactile3DButton(
                onClick = { onImport(jsonText) },
                enabled = jsonText.isNotBlank(),
                variant = Tactile3DButtonVariant.Primary,
                cornerRadius = 12.dp,
                lipDepth = 3.dp,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier.testTag("confirm_paste_json_button")
            ) {
                Text(
                    text = "Загрузить",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_paste_json_button")
            ) {
                Text(text = stringResource(R.string.action_cancel))
            }
        }
    )
}
