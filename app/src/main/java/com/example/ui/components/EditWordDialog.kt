package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.ProcessStage
import com.example.data.model.TermTag
import com.example.data.model.WordEntity
import com.example.data.model.WordType
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.accentColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditWordDialog(
    word: WordEntity,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    var selectedType by remember(word.id) { mutableStateOf(word.parsedType) }
    var selectedStage by remember(word.id) { mutableStateOf(word.parsedStage) }
    var selectedTermTag by remember(word.id) { mutableStateOf(word.parsedTermTag) }
    var germanWord by remember(word.id) { mutableStateOf(word.germanWord) }
    var grammarForm by remember(word.id) { mutableStateOf(word.grammarForm) }
    var russianTranslation by remember(word.id) { mutableStateOf(word.russianTranslation) }
    var workshopTerm by remember(word.id) { mutableStateOf(word.workshopTerm) }
    var breakdown by remember(word.id) { mutableStateOf(word.breakdown) }
    var imageSearchQuery by remember(word.id) { mutableStateOf(word.imageSearchQuery) }
    var exampleDe by remember(word.id) { mutableStateOf(word.exampleDe) }
    var exampleRu by remember(word.id) { mutableStateOf(word.exampleRu) }
    var disableAutoImage by remember(word.id) { mutableStateOf(word.disableAutoImage) }

    var stageMenuExpanded by remember { mutableStateOf(false) }
    var germanError by remember { mutableStateOf(false) }
    var russianError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 20.dp)
            .widthIn(max = 640.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Редактировать карточку",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Grammar article / type selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    WordType.entries.forEach { type ->
                        val isSelected = selectedType == type
                        val accent = type.accentColor()
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) accent else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) accent else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedType = type }
                                .testTag("edit_type_${type.name.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = type.shortBadge,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = if (isSelected) Color.White else accent,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Stage (1..7) opaque dropdown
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
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .testTag("edit_stage_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = stageMenuExpanded,
                        onDismissRequest = { stageMenuExpanded = false },
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shadowElevation = 8.dp,
                        tonalElevation = 4.dp,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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

                // Term Tag selector
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TermTag.entries.sortedBy { it.order }, key = { it.name }) { tag ->
                        FilterChip(
                            selected = selectedTermTag == tag,
                            onClick = { selectedTermTag = tag },
                            label = { Text(tag.shortTitleRu, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = germanWord,
                    onValueChange = {
                        germanWord = it
                        germanError = false
                    },
                    label = { Text("Немецкое слово") },
                    isError = germanError,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_german_input")
                )

                OutlinedTextField(
                    value = grammarForm,
                    onValueChange = { grammarForm = it },
                    label = { Text("Множественное число / Perfekt") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_grammar_input")
                )

                OutlinedTextField(
                    value = russianTranslation,
                    onValueChange = {
                        russianTranslation = it
                        russianError = false
                    },
                    label = { Text("Перевод (рус.)") },
                    isError = russianError,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_russian_input")
                )

                OutlinedTextField(
                    value = workshopTerm,
                    onValueChange = { workshopTerm = it },
                    label = { Text("В цеху / сленг / бренд") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_workshop_input")
                )

                OutlinedTextField(
                    value = breakdown,
                    onValueChange = { breakdown = it },
                    label = { Text("Разбивка сложного слова") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_breakdown_input")
                )

                OutlinedTextField(
                    value = exampleDe,
                    onValueChange = { exampleDe = it },
                    label = { Text("Пример предложения (DE)") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_example_de_input")
                )

                OutlinedTextField(
                    value = exampleRu,
                    onValueChange = { exampleRu = it },
                    label = { Text("Перевод примера (RU)") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_example_ru_input")
                )

                Spacer(modifier = Modifier.height(4.dp))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val gOk = germanWord.isNotBlank()
                    val rOk = russianTranslation.isNotBlank()
                    germanError = !gOk
                    russianError = !rOk
                    if (gOk && rOk) {
                        onSave(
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
                            disableAutoImage
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("edit_save_button")
            ) {
                Text("Сохранить", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("edit_cancel_button")
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
