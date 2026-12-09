package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.ai.AiGeneratedCard
import com.example.data.ai.AiImagePickerRerankResult
import com.example.data.ai.AiPhotoTermDescriptor
import com.example.data.ai.AiResult
import com.example.data.ai.AiSource
import com.example.data.local.PhotoStorageManager
import com.example.data.model.ProcessStage
import com.example.data.model.TermTag
import com.example.data.model.WordCategory
import com.example.data.model.WordEntity
import com.example.data.model.WordType
import com.example.data.remote.WebPhotoCandidate
import com.example.data.remote.WebPhotoSearchResult
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiSourceBadge
import com.example.ui.components.Recessed3DTray
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DChip
import com.example.ui.components.Tactile3DIconBadge
import com.example.ui.components.WordVisual
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.LocalStudio3D
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.accentColor
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCardScreen(
    allWords: List<WordEntity>,
    photoStorageManager: PhotoStorageManager,
    onPersistPickedPhoto: suspend (Uri) -> String?,
    onSearchWebPhotos: suspend (String) -> WebPhotoSearchResult,
    onAiRerankWebPhotos: suspend (AiPhotoTermDescriptor, List<WebPhotoCandidate>) -> AiResult<AiImagePickerRerankResult>,
    onScanCardWithAi: suspend (descriptionHint: String, localImagePath: String?) -> AiResult<AiGeneratedCard>,
    onOpenAiSettings: () -> Unit,
    onSwitchToFastLiteModel: () -> Unit,
    onDownloadNano: () -> Unit,
    onOpenExistingWord: (Long) -> Unit,
    onSaveCard: (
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
        localPhotoPath: String?,
        remotePhotoUrl: String?
    ) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val studio = LocalStudio3D.current

    var selectedType by remember { mutableStateOf(WordType.DER) }
    var germanWord by remember { mutableStateOf("") }
    var grammarForm by remember { mutableStateOf("") }
    var russianTranslation by remember { mutableStateOf("") }
    var selectedStage by remember { mutableStateOf(ProcessStage.STAGE_4) }
    var selectedTermTag by remember { mutableStateOf(TermTag.MATERIAL) }
    var workshopTerm by remember { mutableStateOf("") }
    var breakdown by remember { mutableStateOf("") }
    var imageSearchQuery by remember { mutableStateOf("") }
    var exampleDe by remember { mutableStateOf("") }
    var exampleRu by remember { mutableStateOf("") }

    var aiHintInput by remember { mutableStateOf("") }
    var isAiScanning by remember { mutableStateOf(false) }
    var aiScanError by remember { mutableStateOf<AiResult.Error?>(null) }
    var lastAiSource by remember { mutableStateOf<AiSource?>(null) }

    var localPhotoPath by remember { mutableStateOf<String?>(null) }
    var remotePhotoUrl by remember { mutableStateOf<String?>(null) }
    var pendingCameraUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var stageMenuExpanded by remember { mutableStateOf(false) }

    var germanError by remember { mutableStateOf(false) }
    var russianError by remember { mutableStateOf(false) }

    val existingDuplicate = remember(germanWord, allWords) {
        val cleaned = germanWord.trim()
            .removePrefix("der ").removePrefix("Der ")
            .removePrefix("die ").removePrefix("Die ")
            .removePrefix("das ").removePrefix("Das ")
            .trim()
        if (cleaned.length < 2) null
        else allWords.firstOrNull { it.germanWord.trim().equals(cleaned, ignoreCase = true) }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = onPersistPickedPhoto(uri)
                if (saved != null) {
                    localPhotoPath = saved
                    remotePhotoUrl = null
                    aiScanError = null
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUriString?.let { runCatching { Uri.parse(it) }.getOrNull() }
        if (success && uri != null) {
            scope.launch {
                val saved = onPersistPickedPhoto(uri)
                if (saved != null) {
                    localPhotoPath = saved
                    remotePhotoUrl = null
                    aiScanError = null
                }
            }
        }
        pendingCameraUriString = null
    }

    val cameraDeniedMsg = stringResource(R.string.camera_permission_denied)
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
            onShowMessage(cameraDeniedMsg)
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

    val previewCategory = WordCategory.fromTermTag(selectedTermTag)

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.add_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.add_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Photo Preview + Pickers Card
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
                        Text(
                            text = stringResource(R.string.add_photo_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (localPhotoPath != null) {
                            Tactile3DChip(
                                label = "Убрать",
                                selected = false,
                                onClick = {
                                    localPhotoPath = null
                                    remotePhotoUrl = null
                                },
                                leadingIcon = Icons.Rounded.Close
                            )
                        }
                    }

                    Recessed3DTray(
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        WordVisual(
                            schematicKey = "custom_${previewCategory.name.lowercase()}",
                            wordType = selectedType,
                            category = previewCategory,
                            customImagePath = localPhotoPath,
                            remoteImageUrl = null,
                            germanWord = germanWord,
                            stage = selectedStage,
                            termTag = selectedTermTag,
                            contentDescription = "Превью фото карточки",
                            cornerRadius = 12.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(152.dp)
                        )
                    }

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
                            cornerRadius = 14.dp,
                            lipDepth = 3.5.dp,
                            contentPadding = PaddingValues(vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_gallery_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Галерея", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                        Tactile3DButton(
                            onClick = { launchCamera() },
                            variant = Tactile3DButtonVariant.Secondary,
                            cornerRadius = 14.dp,
                            lipDepth = 3.5.dp,
                            contentPadding = PaddingValues(vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_camera_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Камера", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // AI Scanner & Autofill Card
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Tactile3DIconBadge(
                                icon = Icons.Rounded.AutoAwesome,
                                containerColor = StudioIndigo,
                                size = 38.dp,
                                iconSize = 20.dp
                            )
                            Text(
                                text = "ИИ-сканер карточки",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        lastAiSource?.let { src ->
                            AiSourceBadge(source = src)
                        }
                    }

                    Text(
                        text = if (localPhotoPath != null) {
                            "Фото загружено — ИИ распознает инструмент или материал и заполнит поля."
                        } else {
                            "Добавьте фото выше или опишите предмет на русском/немецком."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = aiHintInput,
                        onValueChange = {
                            aiHintInput = it
                            aiScanError = null
                        },
                        label = { Text("Описание для ИИ (необязательно)") },
                        placeholder = { Text("напр. лента с нитью для резки плёнки") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_ai_hint_input")
                    )

                    Tactile3DButton(
                        onClick = {
                            val combinedHint = listOf(
                                aiHintInput.trim(),
                                germanWord.trim(),
                                russianTranslation.trim()
                            ).filter { it.isNotBlank() }.joinToString(" / ")

                            if (localPhotoPath == null && combinedHint.isBlank()) {
                                onShowMessage("Добавьте фото с камеры/галереи или введите описание для ИИ")
                                return@Tactile3DButton
                            }

                            scope.launch {
                                isAiScanning = true
                                aiScanError = null
                                when (val result = onScanCardWithAi(combinedHint, localPhotoPath)) {
                                    is AiResult.Success -> {
                                        val card = result.data
                                        selectedStage = card.processStage
                                        selectedTermTag = card.termTag
                                        selectedType = card.wordType
                                        germanWord = card.word
                                        grammarForm = card.pluralOrPerfekt
                                        russianTranslation = card.translationRu
                                        workshopTerm = card.workshopTerm
                                        breakdown = card.breakdown
                                        exampleDe = card.exampleDe
                                        exampleRu = card.exampleRu
                                        imageSearchQuery = card.imageSearchQuery
                                        germanError = false
                                        russianError = false
                                        lastAiSource = result.source
                                        val noticeSuffix = result.fallbackNoticeRu?.let { " · $it" }.orEmpty()
                                        onShowMessage("Заполнено (${result.source.badgeRu}, ${result.latencyMs} мс)$noticeSuffix")
                                    }
                                    is AiResult.Error -> {
                                        aiScanError = result
                                    }
                                }
                                isAiScanning = false
                            }
                        },
                        variant = Tactile3DButtonVariant.Indigo,
                        enabled = !isAiScanning,
                        cornerRadius = 16.dp,
                        lipDepth = 5.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_ai_autofill_button")
                    ) {
                        if (isAiScanning) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ИИ анализирует...",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Заполнить через ИИ",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    aiScanError?.let { err ->
                        AiErrorBanner(
                            error = err,
                            onOpenAiSettings = onOpenAiSettings,
                            onSwitchToFastLiteModel = {
                                onSwitchToFastLiteModel()
                                aiScanError = null
                                onShowMessage("Переключено на быструю Lite-модель — попробуйте снова")
                            },
                            onDownloadNano = {
                                onDownloadNano()
                                aiScanError = null
                            }
                        )
                    }
                }
            }

            // Duplicate Warning Card
            existingDuplicate?.let { duplicate ->
                Sculpted3DCard(
                    cornerRadius = 18.dp,
                    lipDepth = 3.5.dp,
                    borderColor = StudioGold.copy(alpha = 0.55f),
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_duplicate_warning")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Tactile3DIconBadge(
                            icon = Icons.Rounded.Info,
                            containerColor = StudioGold,
                            size = 36.dp,
                            iconSize = 18.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Уже есть в словаре",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${duplicate.fullGermanDisplay} — ${duplicate.russianTranslation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Tactile3DChip(
                            label = "Открыть",
                            selected = true,
                            onClick = { onOpenExistingWord(duplicate.id) },
                            accentColor = StudioGold,
                            leadingIcon = Icons.Rounded.OpenInNew,
                            modifier = Modifier.testTag("add_open_duplicate_button")
                        )
                    }
                }
            }

            // Main Term Form Card
            Sculpted3DCard(
                cornerRadius = 22.dp,
                lipDepth = 4.dp,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Article / Type Selector
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Артикль / часть речи",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(WordType.entries, key = { it.name }) { type ->
                                Tactile3DChip(
                                    label = type.shortBadge,
                                    selected = selectedType == type,
                                    onClick = {
                                        selectedType = type
                                        if (type == WordType.VERB) selectedTermTag = TermTag.ACTION
                                        else if (type == WordType.PHRASE || type == WordType.ADJECTIVE) selectedTermTag = TermTag.PRACTICE
                                    },
                                    accentColor = type.accentColor(),
                                    modifier = Modifier.testTag("add_type_${type.name.lowercase()}")
                                )
                            }
                        }
                    }

                    // Process Stage (1..7)
                    ExposedDropdownMenuBox(
                        expanded = stageMenuExpanded,
                        onExpandedChange = { stageMenuExpanded = !stageMenuExpanded }
                    ) {
                        OutlinedTextField(
                            value = "${selectedStage.titleRu} (${selectedStage.subtitleDe})",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Этап производства (1–7)") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = stageMenuExpanded)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("add_stage_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = stageMenuExpanded,
                            onDismissRequest = { stageMenuExpanded = false },
                            containerColor = studio.cardSurface,
                            shadowElevation = 8.dp,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, studio.cardBorder)
                        ) {
                            ProcessStage.entries.sortedBy { it.stageNumber }.forEach { stage ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = stage.titleRu,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = stage.subtitleDe,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    onClick = {
                                        selectedStage = stage
                                        stageMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Term Tag (6 tags)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Тип термина (тег)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(TermTag.entries.sortedBy { it.order }, key = { it.name }) { tag ->
                                Tactile3DChip(
                                    label = tag.titleRu,
                                    selected = selectedTermTag == tag,
                                    onClick = { selectedTermTag = tag },
                                    accentColor = ArticleDerBlue,
                                    modifier = Modifier.testTag("add_term_tag_${tag.name.lowercase()}")
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = germanWord,
                        onValueChange = {
                            germanWord = it
                            germanError = false
                        },
                        label = { Text(stringResource(R.string.add_german_label)) },
                        placeholder = {
                            Text(
                                text = when (selectedType) {
                                    WordType.VERB -> stringResource(R.string.add_german_verb_placeholder)
                                    WordType.ADJECTIVE -> "например: blasenfrei, UV-beständig"
                                    WordType.PHRASE -> "например: auf Stoß kleben"
                                    else -> stringResource(R.string.add_german_placeholder)
                                }
                            )
                        },
                        isError = germanError,
                        supportingText = if (germanError) {
                            { Text(stringResource(R.string.add_error_german)) }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_german_input")
                    )

                    OutlinedTextField(
                        value = grammarForm,
                        onValueChange = { grammarForm = it },
                        label = { Text(stringResource(R.string.add_grammar_label)) },
                        placeholder = { Text(stringResource(R.string.add_grammar_placeholder)) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_grammar_input")
                    )

                    OutlinedTextField(
                        value = russianTranslation,
                        onValueChange = {
                            russianTranslation = it
                            russianError = false
                        },
                        label = { Text(stringResource(R.string.add_russian_label)) },
                        placeholder = { Text(stringResource(R.string.add_russian_placeholder)) },
                        isError = russianError,
                        supportingText = if (russianError) {
                            { Text(stringResource(R.string.add_error_russian)) }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_russian_input")
                    )

                    OutlinedTextField(
                        value = workshopTerm,
                        onValueChange = { workshopTerm = it },
                        label = { Text("В цеху / сленг / бренд (необязательно)") },
                        placeholder = { Text("напр. Forex, Dibond, Oracal") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_workshop_input")
                    )

                    OutlinedTextField(
                        value = breakdown,
                        onValueChange = { breakdown = it },
                        label = { Text("Разбивка слова для артикля (необязательно)") },
                        placeholder = { Text("напр. Schaufenster + die Beschriftung") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_breakdown_input")
                    )

                    OutlinedTextField(
                        value = exampleDe,
                        onValueChange = { exampleDe = it },
                        label = { Text(stringResource(R.string.add_example_de_label)) },
                        placeholder = { Text(stringResource(R.string.add_example_de_placeholder)) },
                        minLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_example_de_input")
                    )

                    OutlinedTextField(
                        value = exampleRu,
                        onValueChange = { exampleRu = it },
                        label = { Text(stringResource(R.string.add_example_ru_label)) },
                        placeholder = { Text(stringResource(R.string.add_example_ru_placeholder)) },
                        minLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_example_ru_input")
                    )
                }
            }

            Tactile3DButton(
                onClick = {
                    val gOk = germanWord.isNotBlank()
                    val rOk = russianTranslation.isNotBlank()
                    germanError = !gOk
                    russianError = !rOk
                    if (gOk && rOk) {
                        onSaveCard(
                            germanWord,
                            selectedType,
                            grammarForm,
                            russianTranslation,
                            selectedStage,
                            selectedTermTag,
                            exampleDe,
                            exampleRu,
                            workshopTerm,
                            breakdown,
                            imageSearchQuery,
                            localPhotoPath,
                            remotePhotoUrl
                        )
                        germanWord = ""
                        grammarForm = ""
                        russianTranslation = ""
                        workshopTerm = ""
                        breakdown = ""
                        imageSearchQuery = ""
                        exampleDe = ""
                        exampleRu = ""
                        aiHintInput = ""
                        localPhotoPath = null
                        remotePhotoUrl = null
                        aiScanError = null
                        lastAiSource = null
                    }
                },
                containerColor = selectedType.accentColor(),
                contentColor = Color.White,
                cornerRadius = 18.dp,
                lipDepth = 5.dp,
                contentPadding = PaddingValues(vertical = 15.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_save_button")
            ) {
                Icon(imageVector = Icons.Rounded.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.add_save_button),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }

}
