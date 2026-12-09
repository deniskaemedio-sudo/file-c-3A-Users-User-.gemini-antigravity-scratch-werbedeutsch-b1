package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.AiResult
import com.example.data.ai.AiSource
import com.example.data.ai.GeminiErrorKind
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioIndigo

/**
 * Compact studio badge indicating whether an AI response came from Cloud Gemini or On-Device Gemini Nano.
 */
@Composable
fun AiSourceBadge(
    source: AiSource,
    compactChatStyle: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val accent = when (source) {
        AiSource.CLOUD -> StudioIndigo
        AiSource.ON_DEVICE -> ArticleDasGreen
    }
    val textAccent = when (source) {
        AiSource.CLOUD -> if (isDark) Color(0xFFA5B4FC) else StudioIndigo
        AiSource.ON_DEVICE -> if (isDark) Color(0xFF4ADE80) else ArticleDasGreen
    }
    val label = when {
        compactChatStyle -> source.chatBadgeRu
        source == AiSource.ON_DEVICE -> "📱 Локальный Gemini Nano"
        else -> source.badgeRu
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = if (isDark) 0.18f else 0.11f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.32f)),
        modifier = modifier.testTag("ai_source_badge_${source.name.lowercase()}")
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textAccent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

/**
 * Studio Tactile 3D actionable error card for Hybrid AI requests across Settings, AddCard,
 * WordDetail, AI Workshop, and AI Dialogs.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiErrorBanner(
    error: AiResult.Error,
    onOpenAiSettings: (() -> Unit)? = null,
    onSwitchToFastLiteModel: (() -> Unit)? = null,
    onDownloadNano: (() -> Unit)? = null,
    onGenerateWithNanoOffline: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val accent = when (error.kind) {
        GeminiErrorKind.NO_API_KEY,
        GeminiErrorKind.RATE_LIMITED,
        GeminiErrorKind.SERVER_OVERLOADED,
        GeminiErrorKind.GEO_RESTRICTED,
        GeminiErrorKind.NANO_PHOTO_HINT -> StudioGold
        GeminiErrorKind.NO_INTERNET,
        GeminiErrorKind.NANO_DOWNLOADABLE,
        GeminiErrorKind.NANO_DOWNLOADING -> ArticleDerBlue
        else -> ArticleDieRed
    }
    val icon = when (error.kind) {
        GeminiErrorKind.NO_API_KEY,
        GeminiErrorKind.INVALID_KEY -> Icons.Rounded.Key
        GeminiErrorKind.NO_INTERNET,
        GeminiErrorKind.SERVER_OVERLOADED,
        GeminiErrorKind.GEO_RESTRICTED -> Icons.Rounded.CloudOff
        GeminiErrorKind.RATE_LIMITED -> Icons.Rounded.Bolt
        GeminiErrorKind.NANO_DOWNLOADABLE,
        GeminiErrorKind.NANO_DOWNLOADING,
        GeminiErrorKind.NANO_UNAVAILABLE,
        GeminiErrorKind.NANO_PHOTO_HINT -> Icons.Rounded.PhoneAndroid
        else -> Icons.Rounded.WarningAmber
    }

    val showNanoOfflineRetry = onGenerateWithNanoOffline != null && error.kind in setOf(
        GeminiErrorKind.SERVER_OVERLOADED,
        GeminiErrorKind.RATE_LIMITED,
        GeminiErrorKind.NO_INTERNET,
        GeminiErrorKind.MODEL_NOT_FOUND,
        GeminiErrorKind.GEO_RESTRICTED
    )

    Sculpted3DCard(
        cornerRadius = 20.dp,
        lipDepth = 4.dp,
        borderColor = accent.copy(alpha = 0.45f),
        contentPadding = PaddingValues(15.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai_error_banner")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Tactile3DIconBadge(
                    icon = icon,
                    containerColor = accent,
                    size = 38.dp,
                    iconSize = 20.dp,
                    cornerRadius = 12.dp,
                    lipDepth = 3.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = error.userMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (error.detail.isNotBlank()) {
                        Recessed3DTray(
                            cornerRadius = 10.dp,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = error.detail,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (showNanoOfflineRetry) {
                Tactile3DButton(
                    onClick = { onGenerateWithNanoOffline?.invoke() },
                    variant = Tactile3DButtonVariant.Green,
                    cornerRadius = 14.dp,
                    lipDepth = 4.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_generate_nano_offline_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneAndroid,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = "Сгенерировать через Gemini Nano (офлайн)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val hasSecondaryActions = (error.nanoDownloadable && onDownloadNano != null) ||
                ((error.kind == GeminiErrorKind.RATE_LIMITED ||
                    error.kind == GeminiErrorKind.SERVER_OVERLOADED ||
                    error.kind == GeminiErrorKind.MODEL_NOT_FOUND) && onSwitchToFastLiteModel != null) ||
                (onOpenAiSettings != null && error.kind in setOf(
                    GeminiErrorKind.NO_API_KEY,
                    GeminiErrorKind.INVALID_KEY,
                    GeminiErrorKind.GEO_RESTRICTED,
                    GeminiErrorKind.BAD_REQUEST,
                    GeminiErrorKind.MODEL_NOT_FOUND,
                    GeminiErrorKind.RATE_LIMITED,
                    GeminiErrorKind.SERVER_OVERLOADED,
                    GeminiErrorKind.NANO_DOWNLOADABLE,
                    GeminiErrorKind.NANO_UNAVAILABLE,
                    GeminiErrorKind.NANO_PHOTO_HINT
                ))

            if (hasSecondaryActions) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (error.nanoDownloadable && onDownloadNano != null) {
                        Tactile3DChip(
                            label = "Скачать локальный ИИ",
                            selected = true,
                            onClick = onDownloadNano,
                            accentColor = ArticleDasGreen,
                            leadingIcon = Icons.Rounded.Download,
                            modifier = Modifier.testTag("ai_download_nano_button")
                        )
                    }

                    if ((error.kind == GeminiErrorKind.RATE_LIMITED ||
                            error.kind == GeminiErrorKind.SERVER_OVERLOADED ||
                            error.kind == GeminiErrorKind.MODEL_NOT_FOUND) &&
                        onSwitchToFastLiteModel != null
                    ) {
                        Tactile3DChip(
                            label = "Быстрая Lite-модель",
                            selected = true,
                            onClick = onSwitchToFastLiteModel,
                            accentColor = StudioGold,
                            leadingIcon = Icons.Rounded.Bolt,
                            modifier = Modifier.testTag("ai_switch_lite_model_button")
                        )
                    }

                    if (onOpenAiSettings != null &&
                        error.kind in setOf(
                            GeminiErrorKind.NO_API_KEY,
                            GeminiErrorKind.INVALID_KEY,
                            GeminiErrorKind.GEO_RESTRICTED,
                            GeminiErrorKind.BAD_REQUEST,
                            GeminiErrorKind.MODEL_NOT_FOUND,
                            GeminiErrorKind.RATE_LIMITED,
                            GeminiErrorKind.SERVER_OVERLOADED,
                            GeminiErrorKind.NANO_DOWNLOADABLE,
                            GeminiErrorKind.NANO_UNAVAILABLE,
                            GeminiErrorKind.NANO_PHOTO_HINT
                        )
                    ) {
                        Tactile3DChip(
                            label = "Настройки ИИ",
                            selected = false,
                            onClick = onOpenAiSettings,
                            accentColor = StudioIndigo,
                            leadingIcon = Icons.Rounded.Settings,
                            modifier = Modifier.testTag("ai_open_settings_button")
                        )
                    }
                }
            }
        }
    }
}
