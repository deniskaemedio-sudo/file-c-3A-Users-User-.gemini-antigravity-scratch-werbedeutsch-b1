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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ai.AiGeneratedCard
import com.example.data.ai.AiWordAuditSuggestion
import com.example.data.ai.WorkshopDeckMode
import com.example.data.model.CustomSectionSummary
import com.example.data.model.WordEntity
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiSourceBadge
import com.example.ui.components.AuditSuggestionDiffCard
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
import com.example.ui.components.WorkshopDraftPreviewPanel
import com.example.ui.components.parseSectionAccentColor
import com.example.ui.components.sectionIconVector
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalStudio3D
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioIndigo
import com.example.ui.viewmodel.AuditScopeOption
import com.example.ui.viewmodel.DictionaryAuditUiState
import com.example.ui.viewmodel.WorkshopDraftUiState
import kotlinx.coroutines.delay

enum class WorkshopTab(val labelRu: String) {
    SECTIONS("Разделы"),
    WEB_DISCOVERY("Веб-поиск"),
    AUDIT("Аудит")
}

private val TOPIC_PRESETS = listOf(
    "Все глаголы для наружной рекламы" to WorkshopDeckMode.VERBS,
    "Оклейка авто (Car Wrapping)" to WorkshopDeckMode.CUSTOM_TOPIC,
    "Световые вывески и LED-модули" to WorkshopDeckMode.CUSTOM_TOPIC,
    "Монтаж на высоте и охрана труда" to WorkshopDeckMode.CUSTOM_TOPIC,
    "Широкоформатная печать и плоттер" to WorkshopDeckMode.CUSTOM_TOPIC
)

private val WEB_DISCOVERY_PRESETS = listOf(
    "Виды световых вывесок в Германии (Leuchtkasten, Profilbuchstaben, Ausleger)",
    "Форматы наружной рекламы в Германии (Pylon, City-Light, Mega-Light, Spannrahmen)",
    "Виды рекламных плёнок и оклейки транспорта (Car Wrapping, Lochfolie, Milchglasfolie)",
    "Цифровые экраны и навигация (Digital Signage, Wegeleitsystem, Aufsteller)"
)

@Composable
fun AiWorkshopScreen(
    allWords: List<WordEntity>,
    customSections: List<CustomSectionSummary>,
    draftState: WorkshopDraftUiState,
    auditState: DictionaryAuditUiState,
    initialTab: WorkshopTab = WorkshopTab.SECTIONS,
    onSyncOfflineVerbsSection: () -> Unit,
    onGenerateDraft: (mode: WorkshopDeckMode, topic: String, targetSectionId: Long?) -> Unit,
    onRetryWithNanoOffline: () -> Unit,
    onCancelGeneration: () -> Unit,
    onApproveDraft: (titleRu: String, cards: List<AiGeneratedCard>, includeExistingVerbs: Boolean) -> Unit,
    onDismissDraft: () -> Unit,
    onOpenSectionInDictionary: (CustomSectionSummary) -> Unit,
    onTrainSectionFlashcards: (CustomSectionSummary) -> Unit,
    onDeleteSection: (Long) -> Unit,
    onRunAuditBatch: (AuditScopeOption) -> Unit,
    onCancelAudit: () -> Unit,
    onApplyAuditSuggestions: (List<AiWordAuditSuggestion>) -> Unit,
    onOpenAiSettings: () -> Unit,
    onSwitchToFastLiteModel: () -> Unit,
    onDownloadNano: () -> Unit,
    onOpenFeedback: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var customTopicInput by remember { mutableStateOf("") }
    var webQueryInput by remember { mutableStateOf("") }
    var selectedAuditScope by remember { mutableStateOf(AuditScopeOption.ALL_ROTATING) }
    var sectionPendingDelete by remember { mutableStateOf<CustomSectionSummary?>(null) }

    val wordsById = remember(allWords) { allWords.associateBy { it.id } }
    val existingWordsLower = remember(allWords) {
        allWords.map { it.germanWord.trim().lowercase() }.toSet()
    }
    val existingTargetSectionTitle = remember(draftState.targetExistingSectionId, customSections) {
        draftState.targetExistingSectionId?.let { id ->
            customSections.firstOrNull { it.section.id == id }?.section?.titleRu
        }
    }

    val auditCheckMap = remember(auditState.suggestions) {
        mutableStateMapOf<Long, Boolean>().apply {
            auditState.suggestions.forEach { put(it.wordId, true) }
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Studio 3D Top Bar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Tactile3DIconButton(
                            onClick = onBack,
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.detail_back_cd),
                            modifier = Modifier.testTag("workshop_back_button")
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ИИ-мастерская",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Разделы · Веб-поиск · Аудит словаря",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Tactile3DIconButton(
                            onClick = onOpenFeedback,
                            icon = Icons.Rounded.RateReview,
                            contentDescription = "Оставить отзыв о дизайне и ИИ",
                            modifier = Modifier.testTag("workshop_feedback_button")
                        )
                    }
                }

                // Recessed 3D Segmented Control (Разделы / Веб-поиск / Аудит)
                item {
                    Recessed3DSegmentedControl(
                        options = WorkshopTab.entries,
                        selectedOption = activeTab,
                        labelProvider = { it.labelRu },
                        iconProvider = { tab ->
                            when (tab) {
                                WorkshopTab.SECTIONS -> Icons.Rounded.FolderSpecial
                                WorkshopTab.WEB_DISCOVERY -> Icons.Rounded.Public
                                WorkshopTab.AUDIT -> Icons.Rounded.FactCheck
                            }
                        },
                        onSelect = { activeTab = it },
                        activeColor = StudioIndigo,
                        testTagPrefix = "workshop_tab"
                    )
                }

                when (activeTab) {
                    WorkshopTab.SECTIONS -> {
                        // Offline instant Verbs section shortcut + AI Builder
                        item {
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
                                            icon = Icons.Rounded.Bolt,
                                            containerColor = ArticleDasGreen,
                                            size = 42.dp,
                                            iconSize = 22.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Глаголы Werbetechnik",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Из словаря офлайн или новые через ИИ",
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
                                            onClick = onSyncOfflineVerbsSection,
                                            variant = Tactile3DButtonVariant.Secondary,
                                            cornerRadius = 15.dp,
                                            lipDepth = 4.dp,
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("workshop_sync_offline_verbs_button")
                                        ) {
                                            Text(
                                                text = "Из базы",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }
                                        Tactile3DButton(
                                            onClick = {
                                                onGenerateDraft(
                                                    WorkshopDeckMode.VERBS,
                                                    "Все глаголы для наружной рекламы",
                                                    customSections.firstOrNull { it.section.iconKey == "verbs" }?.section?.id
                                                )
                                            },
                                            enabled = !draftState.isLoading,
                                            variant = Tactile3DButtonVariant.Indigo,
                                            cornerRadius = 15.dp,
                                            lipDepth = 4.dp,
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("workshop_generate_verbs_ai_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = "Добавить ИИ",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Custom topic builder card
                        item {
                            Sculpted3DCard(
                                cornerRadius = 22.dp,
                                lipDepth = 4.dp,
                                contentPadding = PaddingValues(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Tactile3DIconBadge(
                                            icon = Icons.Rounded.AutoAwesome,
                                            containerColor = StudioIndigo,
                                            size = 38.dp,
                                            iconSize = 20.dp
                                        )
                                        Text(
                                            text = "Создать свой раздел",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(TOPIC_PRESETS) { (label, mode) ->
                                            Tactile3DChip(
                                                label = label,
                                                selected = customTopicInput == label,
                                                onClick = { customTopicInput = label },
                                                accentColor = StudioIndigo,
                                                modifier = Modifier.testTag("workshop_preset_${mode.name.lowercase()}")
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = customTopicInput,
                                        onValueChange = { customTopicInput = it },
                                        placeholder = { Text("Например: Неоновые вывески и блоки питания") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("workshop_custom_topic_input")
                                    )

                                    Tactile3DButton(
                                        onClick = {
                                            val chosenMode = TOPIC_PRESETS.firstOrNull {
                                                it.first.equals(customTopicInput.trim(), ignoreCase = true)
                                            }?.second ?: WorkshopDeckMode.CUSTOM_TOPIC
                                            onGenerateDraft(
                                                chosenMode,
                                                customTopicInput.trim().ifBlank { "Специальные термины Werbetechnik" },
                                                null
                                            )
                                        },
                                        enabled = !draftState.isLoading && customTopicInput.trim().isNotEmpty(),
                                        variant = Tactile3DButtonVariant.Indigo,
                                        cornerRadius = 16.dp,
                                        lipDepth = 5.dp,
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("workshop_generate_topic_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Сгенерировать раздел",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Preview panel
                        if (draftState.isLoading || draftState.draft != null || draftState.error != null) {
                            item {
                                WorkshopDraftPreviewPanel(
                                    state = draftState,
                                    existingWordsLower = existingWordsLower,
                                    existingSectionTitle = existingTargetSectionTitle,
                                    onApprove = onApproveDraft,
                                    onCancel = onCancelGeneration,
                                    onDismiss = onDismissDraft,
                                    onOpenAiSettings = onOpenAiSettings,
                                    onSwitchToFastLiteModel = onSwitchToFastLiteModel,
                                    onDownloadNano = onDownloadNano,
                                    onGenerateWithNanoOffline = onRetryWithNanoOffline
                                )
                            }
                        }

                        // Saved dynamic sections list
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Мои разделы",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${customSections.size} шт.",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (customSections.isEmpty()) {
                            item {
                                Recessed3DTray(
                                    cornerRadius = 16.dp,
                                    contentPadding = PaddingValues(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Пока нет пользовательских разделов. Нажмите «Из базы» для глаголов или создайте новый раздел с помощью ИИ выше.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            items(customSections, key = { it.section.id }) { summary ->
                                CustomSectionCard(
                                    summary = summary,
                                    allWordsById = wordsById,
                                    isGenerating = draftState.isLoading,
                                    onOpenWords = { onOpenSectionInDictionary(summary) },
                                    onTrain = { onTrainSectionFlashcards(summary) },
                                    onExpandWithAi = {
                                        val mode = if (summary.section.iconKey == "verbs") {
                                            WorkshopDeckMode.VERBS
                                        } else {
                                            WorkshopDeckMode.CUSTOM_TOPIC
                                        }
                                        onGenerateDraft(
                                            mode,
                                            summary.section.sourceTopic.ifBlank { summary.section.titleRu },
                                            summary.section.id
                                        )
                                    },
                                    onDelete = { sectionPendingDelete = summary }
                                )
                            }
                        }
                    }

                    WorkshopTab.WEB_DISCOVERY -> {
                        item {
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
                                            icon = Icons.Rounded.Public,
                                            containerColor = ArticleDerBlue,
                                            size = 42.dp,
                                            iconSize = 22.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Поиск видов рекламы в вебе",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Ищет актуальные немецкие форматы вывесок и отсеивает дубликаты.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(WEB_DISCOVERY_PRESETS) { preset ->
                                            Tactile3DChip(
                                                label = preset.take(32) + if (preset.length > 32) "…" else "",
                                                selected = webQueryInput == preset,
                                                onClick = { webQueryInput = preset },
                                                accentColor = ArticleDerBlue
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = webQueryInput,
                                        onValueChange = { webQueryInput = it },
                                        placeholder = { Text("Например: Виды фасадных вывесок и пилонов") },
                                        minLines = 1,
                                        maxLines = 2,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("workshop_web_query_input")
                                    )

                                    Tactile3DButton(
                                        onClick = {
                                            onGenerateDraft(
                                                WorkshopDeckMode.WEB_DISCOVERY,
                                                webQueryInput.trim().ifBlank { WEB_DISCOVERY_PRESETS.first() },
                                                null
                                            )
                                        },
                                        enabled = !draftState.isLoading,
                                        variant = Tactile3DButtonVariant.Primary,
                                        cornerRadius = 16.dp,
                                        lipDepth = 5.dp,
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("workshop_web_search_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Найти новые виды рекламы",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        if (draftState.isLoading || draftState.draft != null || draftState.error != null) {
                            item {
                                WorkshopDraftPreviewPanel(
                                    state = draftState,
                                    existingWordsLower = existingWordsLower,
                                    existingSectionTitle = existingTargetSectionTitle,
                                    onApprove = onApproveDraft,
                                    onCancel = onCancelGeneration,
                                    onDismiss = onDismissDraft,
                                    onOpenAiSettings = onOpenAiSettings,
                                    onSwitchToFastLiteModel = onSwitchToFastLiteModel,
                                    onDownloadNano = onDownloadNano,
                                    onGenerateWithNanoOffline = onRetryWithNanoOffline
                                )
                            }
                        }
                    }

                    WorkshopTab.AUDIT -> {
                        item {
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
                                                icon = Icons.Rounded.FactCheck,
                                                containerColor = StudioGold,
                                                size = 40.dp,
                                                iconSize = 21.dp
                                            )
                                            Column {
                                                Text(
                                                    text = "Аудитор словаря",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "Проверено: ${auditState.totalAuditedInSession}/${allWords.size}",
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = "Проверяет артикли (der/die/das), орфографию, формы глаголов/мн.ч. и переводы для Werbetechnik. Изменения применяются только после подтверждения.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(AuditScopeOption.entries, key = { it.name }) { opt ->
                                            Tactile3DChip(
                                                label = opt.labelRu,
                                                selected = selectedAuditScope == opt,
                                                onClick = { selectedAuditScope = opt },
                                                accentColor = StudioGold,
                                                modifier = Modifier.testTag("audit_scope_${opt.name.lowercase()}")
                                            )
                                        }
                                    }

                                    Tactile3DButton(
                                        onClick = { onRunAuditBatch(selectedAuditScope) },
                                        enabled = !auditState.isRunning && allWords.isNotEmpty(),
                                        variant = Tactile3DButtonVariant.Gold,
                                        cornerRadius = 16.dp,
                                        lipDepth = 5.dp,
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("workshop_run_audit_button")
                                    ) {
                                        if (auditState.isRunning) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.5.dp,
                                                color = Color.White
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Проверяем карточки…",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.FactCheck,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Проверить пакет (до 12 слов)",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }

                                    if (auditState.isRunning) {
                                        var auditElapsedSec by remember(auditState.startedAtMillis) {
                                            mutableLongStateOf(0L)
                                        }
                                        LaunchedEffect(auditState.isRunning, auditState.startedAtMillis) {
                                            val base = if (auditState.startedAtMillis > 0L) {
                                                auditState.startedAtMillis
                                            } else {
                                                System.currentTimeMillis()
                                            }
                                            while (true) {
                                                auditElapsedSec = ((System.currentTimeMillis() - base) / 1000L)
                                                    .coerceAtLeast(0L)
                                                delay(500L)
                                            }
                                        }
                                        val stepLabel = auditState.loadingMessage.ifBlank { "Запрос к ИИ" }
                                        Text(
                                            text = "$stepLabel (${auditElapsedSec} сек)…",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.testTag("workshop_audit_step_text")
                                        )
                                        Tactile3DButton(
                                            onClick = onCancelAudit,
                                            variant = Tactile3DButtonVariant.Secondary,
                                            cornerRadius = 14.dp,
                                            lipDepth = 3.5.dp,
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("workshop_cancel_audit_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Отмена", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        auditState.error?.let { err ->
                            item {
                                AiErrorBanner(
                                    error = err,
                                    onOpenAiSettings = onOpenAiSettings,
                                    onSwitchToFastLiteModel = onSwitchToFastLiteModel,
                                    onDownloadNano = onDownloadNano,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        if (!auditState.statusMessage.isNullOrBlank()) {
                            item {
                                Sculpted3DCard(
                                    cornerRadius = 18.dp,
                                    lipDepth = 3.dp,
                                    contentPadding = PaddingValues(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = if (auditState.suggestions.isEmpty()) ArticleDasGreen else ArticleDerBlue,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = auditState.statusMessage,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        auditState.source?.let { AiSourceBadge(source = it) }
                                    }
                                }
                            }
                        }

                        if (auditState.suggestions.isNotEmpty()) {
                            val selectedSuggestions = auditState.suggestions.filter {
                                auditCheckMap[it.wordId] != false
                            }
                            items(auditState.suggestions, key = { it.wordId }) { item ->
                                val currentWord = wordsById[item.wordId]
                                if (currentWord != null) {
                                    AuditSuggestionDiffCard(
                                        suggestion = item,
                                        currentWord = currentWord,
                                        checked = auditCheckMap[item.wordId] != false,
                                        onCheckedChange = { auditCheckMap[item.wordId] = it }
                                    )
                                }
                            }
                            item {
                                Tactile3DButton(
                                    onClick = { onApplyAuditSuggestions(selectedSuggestions) },
                                    enabled = selectedSuggestions.isNotEmpty(),
                                    variant = Tactile3DButtonVariant.Green,
                                    cornerRadius = 16.dp,
                                    lipDepth = 5.dp,
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("workshop_apply_audit_fixes_button")
                                ) {
                                    Text(
                                        text = "Применить исправления (${selectedSuggestions.size})",
                                        style = MaterialTheme.typography.labelLarge,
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

    sectionPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { sectionPendingDelete = null },
            containerColor = LocalStudio3D.current.cardSurface,
            title = {
                Text(
                    text = "Удалить раздел «${target.section.titleRu}»?",
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "Будет удалена только сама подборка. Все слова (${target.wordCount}), их фото и ваш прогресс повторения полностью останутся в словаре.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteSection(target.section.id)
                        sectionPendingDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_section_button")
                ) {
                    Text("Удалить раздел", color = ArticleDieRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { sectionPendingDelete = null }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun CustomSectionCard(
    summary: CustomSectionSummary,
    allWordsById: Map<Long, WordEntity>,
    isGenerating: Boolean,
    onOpenWords: () -> Unit,
    onTrain: () -> Unit,
    onExpandWithAi: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = parseSectionAccentColor(summary.section.accentHex, ArticleDerBlue)
    val wordsInSection = remember(summary.wordIds, allWordsById) {
        summary.wordIds.mapNotNull { allWordsById[it] }
    }
    val learnedCount = remember(wordsInSection) { wordsInSection.count { it.isLearned } }
    val progress = if (wordsInSection.isEmpty()) 0f else learnedCount.toFloat() / wordsInSection.size.toFloat()

    Sculpted3DCard(
        cornerRadius = 22.dp,
        lipDepth = 4.dp,
        contentPadding = PaddingValues(15.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_section_card_${summary.section.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Tactile3DIconBadge(
                    icon = sectionIconVector(summary.section.iconKey),
                    containerColor = accent,
                    size = 44.dp,
                    iconSize = 22.dp
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.section.titleRu,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (summary.section.subtitleDe.isNotBlank()) {
                        Text(
                            text = summary.section.subtitleDe,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Слов: ${wordsInSection.size} · Выучено: $learnedCount",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_section_${summary.section.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Удалить раздел",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (summary.section.descriptionRu.isNotBlank()) {
                Text(
                    text = summary.section.descriptionRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            ThreeDProgressBar(
                progress = progress,
                height = 10.dp,
                fillColor = accent
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Tactile3DButton(
                    onClick = onOpenWords,
                    variant = Tactile3DButtonVariant.Secondary,
                    cornerRadius = 13.dp,
                    lipDepth = 3.dp,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_section_words_${summary.section.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Слова", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Tactile3DButton(
                    onClick = onTrain,
                    enabled = wordsInSection.isNotEmpty(),
                    variant = Tactile3DButtonVariant.Primary,
                    cornerRadius = 13.dp,
                    lipDepth = 3.dp,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("train_section_${summary.section.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Учить", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Tactile3DButton(
                    onClick = onExpandWithAi,
                    enabled = !isGenerating,
                    variant = Tactile3DButtonVariant.Indigo,
                    cornerRadius = 13.dp,
                    lipDepth = 3.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                    modifier = Modifier.testTag("expand_section_ai_${summary.section.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Дополнить раздел через ИИ",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("ИИ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}
