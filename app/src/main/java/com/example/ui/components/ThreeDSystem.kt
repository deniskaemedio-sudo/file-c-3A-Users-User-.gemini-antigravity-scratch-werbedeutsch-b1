package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDasGreenLip
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDerBlueLip
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.ArticleDieRedLip
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalStudio3D
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldLip
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.StudioIndigoLip
import com.example.ui.theme.semantic3DLipFor

enum class Tactile3DButtonVariant {
    Primary,
    Secondary,
    Green,
    Indigo,
    Red,
    Gold
}

/**
 * Helper to derive a deeper 3D lip/extrusion color from any vibrant surface color.
 */
fun Color.darkenFor3DLip(fraction: Float = 0.28f): Color =
    lerp(this, Color(0xFF090D16), fraction.coerceIn(0f, 0.85f))

/**
 * Helper to derive a subtle top specular sheen from a base color.
 */
fun Color.lightenFor3DSheen(fraction: Float = 0.12f): Color =
    lerp(this, Color.White, fraction.coerceIn(0f, 0.6f))

/**
 * Clean matte studio canvas background (Studio Light #F1F4F9 / Matte Graphite #111318).
 */
@Composable
fun StudioCanvasBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val studio = LocalStudio3D.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(studio.canvasBackground),
        content = content
    )
}

/**
 * 1) Sculpted3DCard:
 * Physical acrylic/studio 3D card with 22.dp corner radius, visible 4.dp bottom 3D extrusion lip,
 * subtle 1.dp top light rim, and neutral volumetric shadow (ZERO acid/neon glow).
 * Clickable cards physically depress down by 3.dp (lip compresses 4.dp -> 1.dp) with spring physics.
 */
@Composable
fun Sculpted3DCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    lipDepth: Dp = 4.dp,
    surfaceColor: Color = LocalStudio3D.current.cardSurface,
    lipColor: Color = LocalStudio3D.current.cardLip,
    topRimColor: Color = LocalStudio3D.current.cardTopRim,
    borderColor: Color = LocalStudio3D.current.cardBorder,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val studio = LocalStudio3D.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val isInteractive = onClick != null && enabled
    val maxDepress = (lipDepth - 1.dp).coerceAtLeast(1.dp)
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && isInteractive) maxDepress else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "sculpted_3d_card_offset"
    )
    val shadowElev by animateDpAsState(
        targetValue = if (isPressed && isInteractive) 1.5.dp else 6.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "sculpted_3d_card_shadow"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val clickableMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        )
    } else {
        Modifier
    }

    Box(modifier = modifier.then(clickableMod)) {
        // Bottom 3D lip + soft neutral studio shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lipDepth)
                .shadow(
                    elevation = shadowElev,
                    shape = shape,
                    ambientColor = studio.shadowAmbient,
                    spotColor = studio.shadowSpot
                )
                .clip(shape)
                .background(lipColor)
        )

        // Elevated top studio surface with crisp 1.dp top highlight edge
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = lipDepth)
                .offset(y = pressOffset)
                .clip(shape)
                .background(surfaceColor)
                .border(BorderStroke(1.dp, borderColor), shape)
                .drawWithContent {
                    drawContent()
                    // Crisp 1.dp top light rim across top edge
                    val strokePx = 1.dp.toPx()
                    drawLine(
                        color = topRimColor,
                        start = Offset(cornerRadius.toPx() * 0.65f, strokePx * 0.6f),
                        end = Offset(size.width - cornerRadius.toPx() * 0.65f, strokePx * 0.6f),
                        strokeWidth = strokePx
                    )
                }
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * 2) Tactile3DButton (Semantic Variant overload):
 * Physical push key with 18.dp radius, 5.dp bottom 3D lip, 1.dp top sheen rim,
 * and 4.dp downward physical depression + subtle haptic click.
 */
@Composable
fun Tactile3DButton(
    onClick: () -> Unit,
    variant: Tactile3DButtonVariant,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = 18.dp,
    lipDepth: Dp = 5.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
    content: @Composable RowScope.() -> Unit
) {
    val studio = LocalStudio3D.current
    val (bg, lip, fg) = when (variant) {
        Tactile3DButtonVariant.Primary -> Triple(ArticleDerBlue, ArticleDerBlueLip, Color.White)
        Tactile3DButtonVariant.Secondary -> Triple(
            studio.cardSurface,
            studio.cardLip,
            MaterialTheme.colorScheme.onSurface
        )
        Tactile3DButtonVariant.Green -> Triple(ArticleDasGreen, ArticleDasGreenLip, Color.White)
        Tactile3DButtonVariant.Indigo -> Triple(StudioIndigo, StudioIndigoLip, Color.White)
        Tactile3DButtonVariant.Red -> Triple(ArticleDieRed, ArticleDieRedLip, Color.White)
        Tactile3DButtonVariant.Gold -> Triple(StudioGold, StudioGoldLip, Color.White)
    }
    Tactile3DButton(
        onClick = onClick,
        containerColor = bg,
        lipColor = lip,
        contentColor = fg,
        modifier = modifier,
        enabled = enabled,
        cornerRadius = cornerRadius,
        lipDepth = lipDepth,
        contentPadding = contentPadding,
        content = content
    )
}

/**
 * 2) Tactile3DButton (Explicit color overload — preserves full backwards compatibility across all screens).
 */
@Composable
fun Tactile3DButton(
    onClick: () -> Unit,
    containerColor: Color,
    modifier: Modifier = Modifier,
    contentColor: Color = Color.White,
    lipColor: Color = semantic3DLipFor(containerColor),
    enabled: Boolean = true,
    cornerRadius: Dp = 18.dp,
    lipDepth: Dp = 5.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
    content: @Composable RowScope.() -> Unit
) {
    val studio = LocalStudio3D.current
    val isDark = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val isNeutralSurface = containerColor == studio.cardSurface
    val effectiveBase = if (enabled) containerColor else containerColor.copy(alpha = 0.42f)
    val effectiveLip = if (enabled) lipColor else lipColor.copy(alpha = 0.38f)

    val maxShift = (lipDepth - 1.dp).coerceAtLeast(2.dp)
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) maxShift else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "tactile_3d_press_offset"
    )
    val shadowElev by animateDpAsState(
        targetValue = if (isPressed && enabled) 1.dp else if (enabled) 5.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "tactile_3d_shadow"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val surfaceBrush = remember(effectiveBase, isNeutralSurface) {
        if (isNeutralSurface) {
            Brush.verticalGradient(listOf(effectiveBase, effectiveBase))
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    effectiveBase.lightenFor3DSheen(0.08f),
                    effectiveBase
                )
            )
        }
    }
    val borderBrush = if (isNeutralSurface) {
        Brush.verticalGradient(listOf(studio.cardBorder, studio.cardBorder))
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isDark) 0.28f else 0.42f),
                Color.White.copy(alpha = 0.06f),
                Color.Transparent
            )
        )
    }

    Box(
        modifier = modifier
            .heightIn(min = 48.dp + lipDepth)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
    ) {
        // Extruded 3D bottom lip + clean studio shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lipDepth)
                .shadow(
                    elevation = shadowElev,
                    shape = shape,
                    ambientColor = studio.shadowAmbient,
                    spotColor = studio.shadowSpot
                )
                .clip(shape)
                .background(effectiveLip)
        )

        // Tactile key cap that physically depresses downward on touch
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = lipDepth)
                .offset(y = pressOffset)
                .clip(shape)
                .background(surfaceBrush)
                .border(width = 1.dp, brush = borderBrush, shape = shape)
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(
                LocalContentColor provides if (enabled) contentColor else contentColor.copy(alpha = 0.65f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    content = content
                )
            }
        }
    }
}

/**
 * Compact square tactile 3D icon key (48.dp minimum touch target, physical press depression).
 */
@Composable
fun Tactile3DIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    iconSize: Dp = 21.dp,
    cornerRadius: Dp = 14.dp,
    lipDepth: Dp = 3.5.dp,
    containerColor: Color = LocalStudio3D.current.cardSurface,
    lipColor: Color = semantic3DLipFor(containerColor),
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    enabled: Boolean = true
) {
    val studio = LocalStudio3D.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val maxShift = (lipDepth - 1.dp).coerceAtLeast(1.5.dp)
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) maxShift else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "tactile_icon_offset"
    )
    val shape = RoundedCornerShape(cornerRadius)
    val isNeutral = containerColor == studio.cardSurface

    Box(
        modifier = modifier
            .size(width = size, height = size)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lipDepth)
                .shadow(
                    elevation = if (isPressed) 1.dp else 4.dp,
                    shape = shape,
                    ambientColor = studio.shadowAmbient,
                    spotColor = studio.shadowSpot
                )
                .clip(shape)
                .background(if (enabled) lipColor else lipColor.copy(alpha = 0.4f))
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(bottom = lipDepth)
                .offset(y = pressOffset)
                .clip(shape)
                .background(if (enabled) containerColor else containerColor.copy(alpha = 0.45f))
                .border(
                    width = 1.dp,
                    color = if (isNeutral) studio.cardBorder else Color.White.copy(alpha = 0.30f),
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (enabled) contentColor else contentColor.copy(alpha = 0.45f),
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/**
 * 3) Recessed3DTray:
 * Sunken studio tray (#E5EAF2 light / #151820 dark) with subtle top inner shadow and bottom catchlight.
 * Used for search inputs, segmented toggles, and progress tracks.
 */
@Composable
fun Recessed3DTray(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    contentPadding: PaddingValues = PaddingValues(4.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val studio = LocalStudio3D.current
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .clip(shape)
            .background(studio.recessedTray)
            .drawWithContent {
                drawContent()
                val r = cornerRadius.toPx()
                // Subtle top inner shadow gradient
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            studio.recessedInnerShadow,
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = 6.dp.toPx()
                    ),
                    cornerRadius = CornerRadius(r, r)
                )
                // Crisp subtle bottom inner highlight rim
                val rimY = size.height - 0.8.dp.toPx()
                drawLine(
                    color = studio.recessedBottomHighlight,
                    start = Offset(r * 0.6f, rimY),
                    end = Offset(size.width - r * 0.6f, rimY),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .padding(contentPadding),
        content = content
    )
}

/**
 * Segmented control built inside a Recessed3DTray where the active option rises as a tactile 3D key.
 */
@Composable
fun <T> Recessed3DSegmentedControl(
    options: List<T>,
    selectedOption: T,
    labelProvider: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    iconProvider: ((T) -> ImageVector)? = null,
    activeColor: Color = ArticleDerBlue,
    activeLipColor: Color = semantic3DLipFor(activeColor),
    testTagPrefix: String = "segmented"
) {
    val studio = LocalStudio3D.current
    val haptic = LocalHapticFeedback.current

    Recessed3DTray(
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(4.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { idx, option ->
                val selected = option == selectedOption
                val keyShape = RoundedCornerShape(12.dp)
                val lipHeight = if (selected) 3.dp else 0.dp

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                        .clip(keyShape)
                        .clickable {
                            if (!selected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(option)
                            }
                        }
                        .testTag("${testTagPrefix}_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .padding(top = lipHeight)
                                .shadow(
                                    elevation = 3.dp,
                                    shape = keyShape,
                                    ambientColor = studio.shadowAmbient,
                                    spotColor = studio.shadowSpot
                                )
                                .clip(keyShape)
                                .background(activeLipColor)
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .padding(bottom = lipHeight)
                                .clip(keyShape)
                                .background(activeColor)
                                .border(1.dp, Color.White.copy(alpha = 0.28f), keyShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (iconProvider != null) {
                                    Icon(
                                        imageVector = iconProvider(option),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = labelProvider(option),
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (iconProvider != null) {
                                Icon(
                                    imageVector = iconProvider(option),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = labelProvider(option),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 4) Tactile3DChip:
 * Miniature tactile 3D key with 2.5.dp bottom lip for filters, articles, and tags.
 * Guarantees crisp non-clipping single-line text.
 */
@Composable
fun Tactile3DChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = ArticleDerBlue,
    accentLipColor: Color = semantic3DLipFor(accentColor),
    leadingIcon: ImageVector? = null,
    sublabel: String? = null,
    cornerRadius: Dp = 12.dp,
    lipDepth: Dp = 2.5.dp
) {
    val studio = LocalStudio3D.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 1.8.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "tactile_chip_offset"
    )

    val topBg = if (selected) accentColor else studio.cardSurface
    val lipBg = if (selected) accentLipColor else studio.cardLip
    val fg = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
    val subFg = if (selected) Color.White.copy(alpha = 0.86f) else MaterialTheme.colorScheme.onSurfaceVariant
    val borderCol = if (selected) Color.White.copy(alpha = 0.28f) else studio.cardBorder
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lipDepth)
                .clip(shape)
                .background(lipBg)
        )
        Row(
            modifier = Modifier
                .padding(bottom = lipDepth)
                .offset(y = pressOffset)
                .clip(shape)
                .background(topBg)
                .border(1.dp, borderCol, shape)
                .padding(horizontal = 12.dp, vertical = if (sublabel == null) 7.dp else 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (selected) Color.White else accentColor,
                    modifier = Modifier.size(15.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = fg,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                if (!sublabel.isNullOrBlank()) {
                    Text(
                        text = sublabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = subFg,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * 5) ThreeDProgressBar:
 * Sunken 3D trough holding a convex glossy progress fill bar with a soft top specular highlight.
 */
@Composable
fun ThreeDProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
    fillColor: Color = ArticleDerBlue,
    fillLipColor: Color = semantic3DLipFor(fillColor)
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "three_d_progress"
    )
    val pillShape = RoundedCornerShape(height)

    Recessed3DTray(
        cornerRadius = height,
        contentPadding = PaddingValues(2.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        if (animatedProgress > 0.005f) {
            val fillFraction = animatedProgress.coerceAtLeast(0.06f)
            Box(
                modifier = Modifier
                    .fillMaxWidth(fillFraction)
                    .fillMaxHeight()
                    .clip(pillShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                fillColor.lightenFor3DSheen(0.16f),
                                fillColor,
                                fillLipColor
                            )
                        )
                    )
                    .drawWithContent {
                        drawContent()
                        // Soft glossy top sheen strip
                        val sheenH = (size.height * 0.32f).coerceAtLeast(2f)
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.36f),
                            topLeft = Offset(size.height * 0.25f, 1.dp.toPx()),
                            size = Size(
                                width = (size.width - size.height * 0.5f).coerceAtLeast(0f),
                                height = sheenH
                            ),
                            cornerRadius = CornerRadius(sheenH, sheenH)
                        )
                    }
            )
        }
    }
}

/**
 * Physical 3D volumetric icon badge (rounded square with 3D bottom lip & specular rim).
 */
@Composable
fun Tactile3DIconBadge(
    icon: ImageVector,
    containerColor: Color,
    modifier: Modifier = Modifier,
    lipColor: Color = semantic3DLipFor(containerColor),
    contentColor: Color = Color.White,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    cornerRadius: Dp = 14.dp,
    lipDepth: Dp = 3.5.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lipDepth)
                .clip(shape)
                .background(lipColor)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(bottom = lipDepth)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(containerColor.lightenFor3DSheen(0.10f), containerColor)
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.30f), shape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

data class FloatingDockItem(
    val id: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTagName: String
)

/**
 * Floating 3D Dock Capsule:
 * Physical studio 3D capsule (28.dp radius, 16.dp horizontal/bottom margins + navigationBarsPadding,
 * visible 4.dp bottom 3D lip, deep studio shadow).
 * Active tab rises as a tactile blue 3D key with white icon & crisp label.
 */
@Composable
fun Floating3DDock(
    items: List<FloatingDockItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val studio = LocalStudio3D.current
    val haptic = LocalHapticFeedback.current
    val dockShape = RoundedCornerShape(28.dp)
    val dockLipDepth = 4.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // 3D extruded bottom lip of the capsule + deep soft shadow
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(top = dockLipDepth)
                    .shadow(
                        elevation = 14.dp,
                        shape = dockShape,
                        ambientColor = studio.shadowAmbient,
                        spotColor = studio.shadowSpot
                    )
                    .clip(dockShape)
                    .background(studio.cardLip)
            )

            // Main top studio capsule surface
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = dockLipDepth)
                    .clip(dockShape)
                    .background(studio.cardSurface)
                    .border(width = 1.dp, color = studio.cardBorder, shape = dockShape)
                    .padding(horizontal = 7.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = item.id == selectedId
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.08f else 1.0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "dock_icon_scale_${item.id}"
                    )
                    val contentTint by animateColorAsState(
                        targetValue = if (selected) {
                            Color.White
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        label = "dock_tint_${item.id}"
                    )

                    val keyShape = RoundedCornerShape(20.dp)
                    val keyLip = 3.dp

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(keyShape)
                            .clickable {
                                if (!selected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(item.id)
                                }
                            }
                            .testTag(item.testTagName),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            // Raised tactile blue 3D key
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .padding(top = keyLip)
                                    .clip(keyShape)
                                    .background(ArticleDerBlueLip)
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .padding(bottom = keyLip)
                                    .clip(keyShape)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                ArticleDerBlue.lightenFor3DSheen(0.08f),
                                                ArticleDerBlue
                                            )
                                        )
                                    )
                                    .border(1.dp, Color.White.copy(alpha = 0.30f), keyShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = item.selectedIcon,
                                        contentDescription = item.label,
                                        tint = contentTint,
                                        modifier = Modifier
                                            .size(21.dp)
                                            .scale(iconScale)
                                    )
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = contentTint,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = item.unselectedIcon,
                                    contentDescription = item.label,
                                    tint = contentTint,
                                    modifier = Modifier.size(21.dp)
                                )
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = contentTint,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
