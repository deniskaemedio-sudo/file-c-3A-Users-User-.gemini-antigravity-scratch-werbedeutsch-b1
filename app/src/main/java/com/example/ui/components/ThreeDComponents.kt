package com.example.ui.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Legacy compatibility alias forwarding cleanly to [Sculpted3DCard]
 * (eliminates all old dark-blue neon borders & acid ambient glows app-wide).
 */
@Composable
fun Layered3DCard(
    accentColor: Color,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    glowIntensity: Float = 1f,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Sculpted3DCard(
        modifier = modifier,
        cornerRadius = cornerRadius,
        enabled = enabled,
        onClick = onClick,
        contentPadding = contentPadding,
        content = content
    )
}

/**
 * Legacy compatibility alias forwarding cleanly to [StudioCanvasBackground]
 * (eliminates the old blue neon cutting-mat background across every screen).
 */
@Composable
fun TechnicalGridBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    StudioCanvasBackground(
        modifier = modifier,
        content = content
    )
}
