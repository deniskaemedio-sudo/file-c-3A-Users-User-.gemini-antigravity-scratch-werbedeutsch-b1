package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.TesterFeedbackCategory
import com.example.data.local.TesterFeedbackEntry
import com.example.ui.components.Recessed3DTray
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.StudioCanvasBackground
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DChip
import com.example.ui.components.Tactile3DIconBadge
import com.example.ui.components.Tactile3DIconButton
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TesterFeedbackScreen(
    entries: List<TesterFeedbackEntry>,
    initialScreenContext: String,
    initialWordContext: String,
    onSaveEntry: (
        rating: Int,
        category: TesterFeedbackCategory,
        screenContext: String,
        wordContext: String,
        comment: String
    ) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onClearAll: () -> Unit,
    onBuildShareReport: (List<TesterFeedbackEntry>) -> String,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()) }

    var rating by remember { mutableIntStateOf(5) }
    var category by remember(initialWordContext) {
        mutableStateOf(
            if (initialWordContext.isNotBlank()) TesterFeedbackCategory.WORD_ERROR
            else TesterFeedbackCategory.DESIGN_UX
        )
    }
    var comment by remember { mutableStateOf("") }

    fun shareEntries(list: List<TesterFeedbackEntry>) {
        if (list.isEmpty()) return
        val reportText = onBuildShareReport(list)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Отчёт тестировщика WerbeDeutsch B1")
            putExtra(Intent.EXTRA_TEXT, reportText)
        }
        runCatching {
            context.startActivity(Intent.createChooser(sendIntent, "Отправить отчёт тестировщика"))
        }.onFailure {
            onShowMessage("Не найдено приложение для отправки текста")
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
                    .widthIn(max = 700.dp),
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
                            modifier = Modifier.testTag("feedback_back_button")
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Отзыв и тест UX",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Локальный журнал · Отправка через Share",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (entries.isNotEmpty()) {
                            Tactile3DIconButton(
                                onClick = { shareEntries(entries) },
                                icon = Icons.Rounded.Share,
                                contentDescription = "Отправить весь журнал отзывов",
                                modifier = Modifier.testTag("feedback_share_all_topbar_button")
                            )
                        }
                    }
                }

                // New Note Card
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
                                    icon = Icons.Rounded.RateReview,
                                    containerColor = ArticleDerBlue,
                                    size = 38.dp,
                                    iconSize = 20.dp
                                )
                                Text(
                                    text = "Новая заметка тестировщика",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Recessed3DTray(
                                cornerRadius = 11.dp,
                                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 7.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = buildString {
                                        append("Контекст: $initialScreenContext")
                                        if (initialWordContext.isNotBlank()) {
                                            append(" · $initialWordContext")
                                        }
                                    },
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Оценка дизайна и удобства: $rating из 5",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (star in 1..5) {
                                        IconButton(
                                            onClick = { rating = star },
                                            modifier = Modifier.testTag("feedback_star_$star")
                                        ) {
                                            Icon(
                                                imageVector = if (star <= rating) {
                                                    Icons.Rounded.Star
                                                } else {
                                                    Icons.Outlined.StarBorder
                                                },
                                                contentDescription = "Оценка $star из 5",
                                                tint = if (star <= rating) StudioGold else MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(TesterFeedbackCategory.entries, key = { it.name }) { cat ->
                                    Tactile3DChip(
                                        label = cat.shortChipRu,
                                        selected = category == cat,
                                        onClick = { category = cat },
                                        accentColor = ArticleDerBlue,
                                        modifier = Modifier.testTag("feedback_cat_${cat.name.lowercase()}")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = comment,
                                onValueChange = { comment = it },
                                label = { Text("Что понравилось, что неудобно или где ошибка?") },
                                placeholder = { Text("Например: кнопка слишком мелкая / лучше перевести как…") },
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("feedback_comment_input")
                            )

                            Tactile3DButton(
                                onClick = {
                                    onSaveEntry(
                                        rating,
                                        category,
                                        initialScreenContext,
                                        initialWordContext,
                                        comment
                                    )
                                    comment = ""
                                    onShowMessage("Заметка сохранена в локальный журнал")
                                },
                                enabled = comment.trim().isNotEmpty(),
                                variant = Tactile3DButtonVariant.Green,
                                cornerRadius = 15.dp,
                                lipDepth = 4.dp,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("feedback_save_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Save,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Сохранить в журнал (офлайн)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                // Journal Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Журнал отзывов (${entries.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (entries.isNotEmpty()) {
                            var showClearConfirm by remember { mutableStateOf(false) }
                            TextButton(
                                onClick = { showClearConfirm = true },
                                modifier = Modifier.testTag("feedback_clear_all_button")
                            ) {
                                Text("Очистить")
                            }
                            if (showClearConfirm) {
                                AlertDialog(
                                    onDismissRequest = { showClearConfirm = false },
                                    title = { Text("Очистить журнал отзывов?") },
                                    text = { Text("Все сохранённые заметки (${entries.size}) будут удалены с устройства.") },
                                    confirmButton = {
                                        TextButton(onClick = {
                                            showClearConfirm = false
                                            onClearAll()
                                        }) { Text("Удалить") }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { showClearConfirm = false }) { Text("Отмена") }
                                    }
                                )
                            }
                        }
                    }
                }

                if (entries.isNotEmpty()) {
                    item {
                        Tactile3DButton(
                            onClick = { shareEntries(entries) },
                            variant = Tactile3DButtonVariant.Primary,
                            cornerRadius = 16.dp,
                            lipDepth = 5.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("feedback_share_report_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Отправить отчёт разработчику (${entries.size})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    items(entries, key = { it.id }) { item ->
                        Sculpted3DCard(
                            cornerRadius = 18.dp,
                            lipDepth = 3.5.dp,
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("feedback_entry_${item.id}")
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val safeRating = item.rating.coerceIn(0, 5)
                                        Text(
                                            text = "★".repeat(safeRating) + "☆".repeat(5 - safeRating),
                                            color = StudioGold,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(7.dp),
                                            color = ArticleDerBlue.copy(alpha = 0.12f)
                                        ) {
                                            Text(
                                                text = item.category.shortChipRu,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ArticleDerBlue,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = dateFormat.format(Date(item.createdAtMillis)),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Text(
                                    text = buildString {
                                        append(item.screenContext)
                                        if (item.wordContext.isNotBlank()) append(" · ${item.wordContext}")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = item.comment,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Tactile3DChip(
                                        label = "Поделиться",
                                        selected = false,
                                        onClick = { shareEntries(listOf(item)) },
                                        accentColor = ArticleDerBlue,
                                        leadingIcon = Icons.Rounded.Share
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    IconButton(onClick = { onDeleteEntry(item.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Удалить заметку",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Recessed3DTray(
                            cornerRadius = 16.dp,
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Журнал пока пуст. Записывайте замечания по дизайну, переводу и ИИ прямо во время работы, а затем отправьте отчёт одной кнопкой.",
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
