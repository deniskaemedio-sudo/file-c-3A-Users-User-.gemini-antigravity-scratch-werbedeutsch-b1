package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CarRepair
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DesignServices
import androidx.compose.material.icons.outlined.Handyman
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.BuildCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ProcessStage
import com.example.data.model.TermTag
import com.example.data.model.WordCategory
import com.example.data.model.WordType
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.WordVerbSlate
import com.example.ui.theme.accentColor
import com.example.ui.theme.containerTint
import com.example.ui.theme.readableAccentColor

fun ProcessStage.accentColor(): Color = when (this) {
    ProcessStage.STAGE_1 -> ArticleDerBlue
    ProcessStage.STAGE_2 -> Color(0xFF7B1FA2)
    ProcessStage.STAGE_3 -> Color(0xFF00897B)
    ProcessStage.STAGE_4 -> AmberWarning
    ProcessStage.STAGE_5 -> ArticleDieRed
    ProcessStage.STAGE_6 -> Color(0xFFEF6C00)
    ProcessStage.STAGE_7 -> ArticleDasGreen
}

fun ProcessStage.iconVector(): ImageVector = when (this) {
    ProcessStage.STAGE_1 -> Icons.Outlined.Straighten
    ProcessStage.STAGE_2 -> Icons.Outlined.DesignServices
    ProcessStage.STAGE_3 -> Icons.Outlined.Print
    ProcessStage.STAGE_4 -> Icons.Outlined.Lightbulb
    ProcessStage.STAGE_5 -> Icons.Outlined.CarRepair
    ProcessStage.STAGE_6 -> Icons.Outlined.Construction
    ProcessStage.STAGE_7 -> Icons.Outlined.Verified
}

fun TermTag.iconVector(): ImageVector = when (this) {
    TermTag.TOOL -> Icons.Outlined.Build
    TermTag.MATERIAL -> Icons.Outlined.Layers
    TermTag.EQUIPMENT -> Icons.Outlined.Print
    TermTag.PRODUCT -> Icons.Outlined.Storefront
    TermTag.ACTION -> Icons.Outlined.Handyman
    TermTag.PRACTICE -> Icons.Outlined.Description
}

fun WordCategory.iconVector(): ImageVector = when (this) {
    WordCategory.TOOLS -> Icons.Outlined.Build
    WordCategory.MATERIALS -> Icons.Outlined.Layers
    WordCategory.EQUIPMENT -> Icons.Outlined.Print
    WordCategory.PRODUCTS -> Icons.Outlined.Storefront
    WordCategory.ELECTRICAL -> Icons.Outlined.Bolt
    WordCategory.PROCESSES -> Icons.Outlined.Architecture
}

@Composable
fun ArticleBadge(
    wordType: WordType,
    modifier: Modifier = Modifier,
    filled: Boolean = true
) {
    val isDark = LocalIsDarkTheme.current
    val filledAccent = wordType.accentColor()
    val readableAccent = wordType.readableAccentColor(isDark)
    val bg = if (filled) filledAccent else wordType.containerTint(isDark)
    val fg = if (filled) Color.White else readableAccent
    val lip = if (filled) com.example.ui.theme.semantic3DLipFor(filledAccent) else Color.Transparent
    val shape = RoundedCornerShape(9.dp)

    if (filled) {
        Box(modifier = modifier) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(top = 2.dp)
                    .clip(shape)
                    .background(lip)
            )
            Box(
                modifier = Modifier
                    .padding(bottom = 2.dp)
                    .clip(shape)
                    .background(bg)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = wordType.shortBadge,
                    color = fg,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = bg,
            border = BorderStroke(1.dp, readableAccent.copy(alpha = 0.45f))
        ) {
            Text(
                text = wordType.shortBadge,
                color = fg,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
fun StageMiniBadge(
    stage: ProcessStage,
    modifier: Modifier = Modifier
) {
    val accent = stage.accentColor()
    val isDark = LocalIsDarkTheme.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = accent.copy(alpha = if (isDark) 0.20f else 0.11f)
    ) {
        Text(
            text = stage.shortChipRu,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isDark) MaterialTheme.colorScheme.onSurface else accent,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
        )
    }
}

@Composable
fun TermTagBadge(
    termTag: TermTag,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = termTag.shortTitleRu,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
        )
    }
}

fun com.example.data.model.DifficultyLevel.accentColor(): Color = when (this) {
    com.example.data.model.DifficultyLevel.BASIS -> com.example.ui.theme.DifficultyBasisGreen
    com.example.data.model.DifficultyLevel.WERKSTATT -> com.example.ui.theme.DifficultyWerkstattBlue
    com.example.data.model.DifficultyLevel.MEISTER -> com.example.ui.theme.DifficultyMeisterViolet
}

@Composable
fun DifficultyBadge(
    difficulty: com.example.data.model.DifficultyLevel,
    modifier: Modifier = Modifier,
    showCefr: Boolean = false
) {
    val isDark = LocalIsDarkTheme.current
    val baseAccent = difficulty.accentColor()
    val fg = when (difficulty) {
        com.example.data.model.DifficultyLevel.BASIS -> if (isDark) Color(0xFF4ADE80) else baseAccent
        com.example.data.model.DifficultyLevel.WERKSTATT -> if (isDark) Color(0xFF60A5FA) else baseAccent
        com.example.data.model.DifficultyLevel.MEISTER -> if (isDark) Color(0xFFA78BFA) else baseAccent
    }
    val bg = baseAccent.copy(alpha = if (isDark) 0.22f else 0.11f)
    val label = if (showCefr) "${difficulty.labelRu} · ${difficulty.cefrTag}" else difficulty.labelRu

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = if (isDark) 0.40f else 0.24f))
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = fg,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
        )
    }
}

@Composable
fun WorkshopTermBadge(
    workshopTerm: String,
    modifier: Modifier = Modifier
) {
    if (workshopTerm.isBlank()) return
    val isDark = LocalIsDarkTheme.current
    val bg = if (isDark) Color(0xFF282218) else Color(0xFFFEF3C7)
    val border = if (isDark) Color(0xFF78350F) else Color(0xFFFCD34D)
    val fg = if (isDark) Color(0xFFFBBF24) else Color(0xFF92400E)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.BuildCircle,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = "в цеху: $workshopTerm",
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun WordBreakdownPill(
    breakdown: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    if (breakdown.isBlank()) return
    val isDark = LocalIsDarkTheme.current

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = accentColor.copy(alpha = if (isDark) 0.16f else 0.09f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = if (isDark) 0.36f else 0.24f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AccountTree,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = breakdown,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun FavoriteStarButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTagName: String = "favorite_star_button"
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .testTag(testTagName)
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
            contentDescription = if (isFavorite) "Убрать из избранного" else "Добавить в избранное",
            tint = if (isFavorite) AmberWarning else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun SpeakIconButton(
    onClick: () -> Unit,
    accentColor: Color,
    contentDescription: String = stringResource(R.string.dict_speak_cd),
    modifier: Modifier = Modifier,
    testTagName: String = "speak_button"
) {
    Tactile3DIconButton(
        onClick = onClick,
        icon = Icons.Rounded.VolumeUp,
        contentDescription = contentDescription,
        size = 44.dp,
        iconSize = 19.dp,
        cornerRadius = 13.dp,
        lipDepth = 3.dp,
        containerColor = accentColor,
        contentColor = Color.White,
        modifier = modifier.testTag(testTagName)
    )
}

@Composable
fun SrsLevelDots(
    srsLevel: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (level in 1..4) {
            Box(
                modifier = Modifier
                    .size(width = if (level <= srsLevel) 14.dp else 7.dp, height = 6.dp)
                    .clip(CircleShape)
                    .background(
                        if (level <= srsLevel) accentColor
                        else MaterialTheme.colorScheme.outlineVariant
                    )
            )
        }
    }
}

fun srsLevelLabelRu(level: Int): String = when (level) {
    0 -> "Новое слово"
    1 -> "Уровень 1 · Повтор сегодня"
    2 -> "Уровень 2 · Через 2 дня"
    3 -> "Уровень 3 · Через 7 дней"
    else -> "Уровень 4 · Выучено (30 дн.)"
}

fun pluralizeWordsRu(count: Int): String {
    val mod100 = count % 100
    val mod10 = count % 10
    return when {
        mod100 in 11..14 -> "слов"
        mod10 == 1 -> "слово"
        mod10 in 2..4 -> "слова"
        else -> "слов"
    }
}
