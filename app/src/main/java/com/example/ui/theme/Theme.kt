package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalIsDarkTheme = staticCompositionLocalOf { false }

@Immutable
data class Studio3DColors(
    val canvasBackground: Color,
    val cardSurface: Color,
    val cardLip: Color,
    val cardTopRim: Color,
    val cardBorder: Color,
    val recessedTray: Color,
    val recessedInnerShadow: Color,
    val recessedBottomHighlight: Color,
    val shadowSpot: Color,
    val shadowAmbient: Color
)

val LightStudio3DColors = Studio3DColors(
    canvasBackground = StudioBackgroundLight,
    cardSurface = StudioSurfaceLight,
    cardLip = StudioCardLipLight,
    cardTopRim = StudioCardTopRimLight,
    cardBorder = Color(0xFFE2E8F0),
    recessedTray = StudioTrayLight,
    recessedInnerShadow = Color(0x22111827),
    recessedBottomHighlight = Color(0xCCFFFFFF),
    shadowSpot = Color(0x1E0F172A),
    shadowAmbient = Color(0x120F172A)
)

val DarkStudio3DColors = Studio3DColors(
    canvasBackground = StudioBackgroundDark,
    cardSurface = StudioSurfaceDark,
    cardLip = StudioCardLipDark,
    cardTopRim = StudioCardTopRimDark,
    cardBorder = Color(0xFF282E3C),
    recessedTray = StudioTrayDark,
    recessedInnerShadow = Color(0x66000000),
    recessedBottomHighlight = Color(0x12FFFFFF),
    shadowSpot = Color(0x99000000),
    shadowAmbient = Color(0x66000000)
)

val LocalStudio3D = staticCompositionLocalOf { LightStudio3DColors }

private val DarkColorScheme = darkColorScheme(
    primary = ArticleDerBlue,
    onPrimary = Color.White,
    primaryContainer = ArticleDerTintDark,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = StudioIndigo,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF242848),
    onSecondaryContainer = Color(0xFFE0E7FF),
    tertiary = ArticleDasGreen,
    onTertiary = Color.White,
    tertiaryContainer = ArticleDasTintDark,
    onTertiaryContainer = Color(0xFFDCFCE7),
    background = StudioBackgroundDark,
    onBackground = StudioOnSurfaceDark,
    surface = StudioSurfaceDark,
    onSurface = StudioOnSurfaceDark,
    surfaceVariant = StudioTrayDark,
    onSurfaceVariant = StudioOnSurfaceVariantDark,
    surfaceContainer = StudioTrayDark,
    surfaceContainerHigh = StudioSurfaceDark,
    surfaceContainerHighest = Color(0xFF252A36),
    outline = StudioOutlineDark,
    outlineVariant = StudioOutlineVariantDark,
    error = ArticleDieRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = ArticleDerBlue,
    onPrimary = Color.White,
    primaryContainer = ArticleDerTintLight,
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = StudioIndigo,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = Color(0xFF312E81),
    tertiary = ArticleDasGreen,
    onTertiary = Color.White,
    tertiaryContainer = ArticleDasTintLight,
    onTertiaryContainer = Color(0xFF14532D),
    background = StudioBackgroundLight,
    onBackground = StudioOnSurfaceLight,
    surface = StudioSurfaceLight,
    onSurface = StudioOnSurfaceLight,
    surfaceVariant = StudioTrayLight,
    onSurfaceVariant = StudioOnSurfaceVariantLight,
    surfaceContainer = StudioTrayLight,
    surfaceContainerHigh = StudioSurfaceLight,
    surfaceContainerHighest = Color(0xFFE5EAF2),
    outline = StudioOutlineLight,
    outlineVariant = StudioOutlineVariantLight,
    error = ArticleDieRed,
    onError = Color.White
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WerbeDeutschTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val studio3D = if (darkTheme) DarkStudio3DColors else LightStudio3DColors

    CompositionLocalProvider(
        LocalIsDarkTheme provides darkTheme,
        LocalStudio3D provides studio3D
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    WerbeDeutschTheme(darkTheme = darkTheme, content = content)
}
