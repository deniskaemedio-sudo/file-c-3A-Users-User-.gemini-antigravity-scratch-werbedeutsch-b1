package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.AiGeneratedCard
import com.example.data.ai.AiWordAuditSuggestion
import com.example.data.ai.WorkshopDeckMode
import com.example.data.model.WordEntity
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalStudio3D
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.accentColor
import com.example.ui.viewmodel.WorkshopDraftUiState
import kotlinx.coroutines.delay

fun parseSectionAccentColor(hex: String, fallback: Color = ArticleDerBlue): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex.trim()))
    }.getOrDefault(fallback)
}

fun sectionIconVector(iconKey: String): ImageVector = when (iconKey.trim().lowercase()) {
    "verbs" -> Icons.Rounded.Bolt
    "web" -> Icons.Rounded.Language
    "light" -> Icons.Rounded.Lightbulb
    "wrap" -> Icons.Rounded.DirectionsCar
    "tools" -> Icons.Rounded.Build
    else -> Icons.Rounded.AutoAwesome
}

/**
 * Human-in-the-loop Studio Tactile 3D preview & 1-click approval panel for AI-generated
 * dynamic sections and web-discovered outdoor advertising cards.
 */
@Composable
fun WorkshopDraftPreviewPanel(
    state: WorkshopDraftUiState,
    existingWordsLower: Set<String>,
    existingSectionTitle: String?,
    onApprove: (sectionTitleRu: String, selectedCards: List<AiGeneratedCard>, includeExistingVerbs: Boolean) -> Unit,
    onCancel: () -> Unit,
    onDismiss: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onSwitchToFastLiteModel: () -> Unit,
    onDownloadNano: () -> Unit,
    onGenerateWithNanoOffline: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val studio = LocalStudio3D.current

    if (state.isLoading) {
        var elapsedSec by remember(state.startedAtMillis) { mutableLongStateOf(0L) }
        LaunchedEffect(state.isLoading, state.startedAtMillis) {
            val base = if (state.startedAtMillis > 0L) state.startedAtMillis else System.currentTimeMillis()
            while (true) {
                elapsedSec = ((System.currentTimeMillis() - base) / 1000L).coerceAtLeast(0L)
                delay(500L)
            }
        }

        Sculpted3DCard(
            cornerRadius = 22.dp,
            lipDepth = 4.dp,
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("workshop_loading_card")
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 3.dp,
                        color = StudioIndigo
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        val stepLabel = state.loadingMessage.ifBlank { "Запрос к ИИ" }
                        Text(
                            text = "$stepLabel (${elapsedSec} сек)…",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("workshop_loading_step_text")
                        )
                        Text(
                            text = "Подбираем 8–10 ключевых терминов с предпросмотром перед сохранением.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Tactile3DButton(
                    onClick = onCancel,
                    variant = Tactile3DButtonVariant.Secondary,
                    cornerRadius = 14.dp,
                    lipDepth = 3.5.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("workshop_cancel_generation_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Отмена",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        return
    }

    state.error?.let { err ->
        AiErrorBanner(
            error = err,
            onOpenAiSettings = onOpenAiSettings,
            onSwitchToFastLiteModel = onSwitchToFastLiteModel,
            onDownloadNano = onDownloadNano,
            onGenerateWithNanoOffline = onGenerateWithNanoOffline,
            modifier = Modifier.fillMaxWidth()
        )
        return
    }

    val draft = state.draft ?: return
    val accent = parseSectionAccentColor(draft.accentHex, StudioIndigo)

    var editableTitle by remember(draft) { mutableStateOf(draft.titleRu) }
    var includeExistingVerbs by remember(draft, state.mode) {
        mutableStateOf(state.mode == WorkshopDeckMode.VERBS && state.targetExistingSectionId == null)
    }
    val selectionMap = remember(draft) {
        mutableStateMapOf<Int, Boolean>().apply {
            draft.cards.forEachIndexed { idx, _ -> put(idx, true) }
        }
    }
    val selectedCards = draft.cards.filterIndexed { idx, _ -> selectionMap[idx] != false }
    val allSelected = selectedCards.size == draft.cards.size

    Sculpted3DCard(
        cornerRadius = 22.dp,
        lipDepth = 4.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("workshop_preview_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Предпросмотр",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                state.source?.let { src ->
                    AiSourceBadge(source = src)
                }
            }

            if (!state.fallbackNoticeRu.isNullOrBlank()) {
                Recessed3DTray(
                    cornerRadius = 12.dp,
                    contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.fallbackNoticeRu,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (draft.usedWebSearch) {
                Recessed3DTray(
                    cornerRadius = 12.dp,
                    contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = ArticleDerBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Найдено через веб-поиск Google",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (existingSectionTitle != null) {
                Text(
                    text = "Добавляем в раздел: «$existingSectionTitle»",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                OutlinedTextField(
                    value = editableTitle,
                    onValueChange = { editableTitle = it },
                    label = { Text("Название нового раздела") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("workshop_preview_title_input")
                )
            }

            if (draft.descriptionRu.isNotBlank()) {
                Text(
                    text = draft.descriptionRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (draft.webSources.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Источники из веба:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(draft.webSources, key = { idx, it -> "${idx}_${it.url}" }) { _, src ->
                            Tactile3DChip(
                                label = src.title.take(26),
                                selected = false,
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(src.url))
                                        )
                                    }
                                },
                                accentColor = ArticleDerBlue,
                                leadingIcon = Icons.Rounded.OpenInNew
                            )
                        }
                    }
                }
            }

            if (state.mode == WorkshopDeckMode.VERBS && state.targetExistingSectionId == null) {
                Recessed3DTray(
                    cornerRadius = 14.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Включить глаголы, уже имеющиеся в базе",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = includeExistingVerbs,
                            onCheckedChange = { includeExistingVerbs = it },
                            modifier = Modifier.testTag("workshop_include_existing_verbs_switch")
                        )
                    }
                }
            }

            HorizontalDivider(color = studio.cardBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Выбрано: ${selectedCards.size} из ${draft.cards.size}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(
                    onClick = {
                        val target = !allSelected
                        draft.cards.indices.forEach { selectionMap[it] = target }
                    },
                    modifier = Modifier.testTag("workshop_toggle_all_cards_button")
                ) {
                    Text(if (allSelected) "Снять все" else "Выбрать все")
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                draft.cards.forEachIndexed { idx, card ->
                    val checked = selectionMap[idx] != false
                    val alreadyInDb = card.word.trim().lowercase() in existingWordsLower
                    val stripColor = if (checked) card.wordType.accentColor() else studio.cardBorder

                    Sculpted3DCard(
                        cornerRadius = 16.dp,
                        lipDepth = 3.dp,
                        surfaceColor = if (checked) studio.cardSurface else studio.recessedTray,
                        borderColor = if (checked) stripColor.copy(alpha = 0.35f) else studio.cardBorder,
                        contentPadding = PaddingValues(0.dp),
                        onClick = { selectionMap[idx] = !checked },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("workshop_preview_card_item_$idx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(5.dp)
                                    .fillMaxHeight()
                                    .background(stripColor)
                            )
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { selectionMap[idx] = it }
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        ArticleBadge(wordType = card.wordType, filled = true)
                                        Text(
                                            text = card.word,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (alreadyInDb) {
                                            Surface(
                                                shape = RoundedCornerShape(7.dp),
                                                color = studio.recessedTray
                                            ) {
                                                Text(
                                                    text = "В базе",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (card.pluralOrPerfekt.isNotBlank()) {
                                        Text(
                                            text = card.pluralOrPerfekt,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 11.sp,
                                            color = accent
                                        )
                                    }
                                    Text(
                                        text = card.translationRu,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (card.exampleDe.isNotBlank()) {
                                        Text(
                                            text = "«${card.exampleDe}»",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Tactile3DButton(
                    onClick = onDismiss,
                    variant = Tactile3DButtonVariant.Secondary,
                    cornerRadius = 15.dp,
                    lipDepth = 4.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(0.38f)
                        .testTag("workshop_preview_cancel_button")
                ) {
                    Text(
                        text = "Отмена",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
                Tactile3DButton(
                    onClick = {
                        onApprove(editableTitle, selectedCards, includeExistingVerbs)
                    },
                    enabled = selectedCards.isNotEmpty() || includeExistingVerbs,
                    variant = Tactile3DButtonVariant.Green,
                    cornerRadius = 15.dp,
                    lipDepth = 4.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(0.62f)
                        .testTag("workshop_preview_approve_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Одобрить (${selectedCards.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Human-in-the-loop Studio Tactile 3D diff card ("Было -> Стало") for AI dictionary error auditing.
 */
@Composable
fun AuditSuggestionDiffCard(
    suggestion: AiWordAuditSuggestion,
    currentWord: WordEntity,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val studio = LocalStudio3D.current
    val diffs = remember(suggestion, currentWord) { suggestion.diffFields(currentWord) }

    Sculpted3DCard(
        cornerRadius = 18.dp,
        lipDepth = 3.5.dp,
        borderColor = if (checked) ArticleDerBlue.copy(alpha = 0.45f) else studio.cardBorder,
        contentPadding = PaddingValues(14.dp),
        onClick = { onCheckedChange(!checked) },
        modifier = modifier
            .fillMaxWidth()
            .testTag("audit_suggestion_${suggestion.wordId}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = onCheckedChange
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentWord.fullGermanDisplay,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = suggestion.reasonRu,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            diffs.forEach { diff ->
                Recessed3DTray(
                    cornerRadius = 12.dp,
                    contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = diff.labelRu,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Было: ${diff.oldValue}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ArticleDieRed,
                            textDecoration = TextDecoration.LineThrough
                        )
                        Text(
                            text = "Стало: ${diff.newValue}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = ArticleDasGreen
                        )
                    }
                }
            }
        }
    }
}
