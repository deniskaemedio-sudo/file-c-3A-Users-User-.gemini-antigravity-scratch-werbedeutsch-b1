package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.model.WordType

// ==================== Semantic 3D Color Pairs (Top + Dark 3D Lip) ====================

// Primary Blue / der
val ArticleDerBlue = Color(0xFF2563EB)
val ArticleDerBlueLip = Color(0xFF1D4ED8)

// Red / die
val ArticleDieRed = Color(0xFFDC2626)
val ArticleDieRedLip = Color(0xFFB91C1C)

// Green / das
val ArticleDasGreen = Color(0xFF16A34A)
val ArticleDasGreenLip = Color(0xFF15803D)

// Gold (Favorites / Records)
val StudioGold = Color(0xFFF59E0B)
val StudioGoldLip = Color(0xFFB45309)
val AmberWarning = StudioGold

// Indigo (AI icons & accents ONLY)
val StudioIndigo = Color(0xFF6366F1)
val StudioIndigoLip = Color(0xFF4338CA)

// Neutral Slate (Verbs / Phrases)
val WordVerbSlate = Color(0xFF475569)
val WordVerbSlateLip = Color(0xFF334155)

// Teal (Adjectives / States)
val WordAdjTeal = Color(0xFF0D9488)
val WordAdjTealLip = Color(0xFF0F766E)

// Difficulty semantic accents
val DifficultyBasisGreen = Color(0xFF15803D)
val DifficultyWerkstattBlue = Color(0xFF1D4ED8)
val DifficultyMeisterViolet = Color(0xFF7C3AED)

// Soft semantic container tints (Light)
val ArticleDerTintLight = Color(0xFFDBEAFE)
val ArticleDieTintLight = Color(0xFFFEE2E2)
val ArticleDasTintLight = Color(0xFFDCFCE7)
val WordVerbTintLight = Color(0xFFE2E8F0)
val WordAdjTintLight = Color(0xFFCCFBF1)

// Soft semantic container tints (Dark)
val ArticleDerTintDark = Color(0xFF172554)
val ArticleDieTintDark = Color(0xFF450A0A)
val ArticleDasTintDark = Color(0xFF052E16)
val WordVerbTintDark = Color(0xFF1E293B)
val WordAdjTintDark = Color(0xFF134E4A)

// ==================== Studio Light 3D Palette (Default) ====================
val StudioBackgroundLight = Color(0xFFF1F4F9)
val StudioSurfaceLight = Color(0xFFFFFFFF)
val StudioCardLipLight = Color(0xFFDCE2EC)
val StudioCardTopRimLight = Color(0xFFFFFFFF)
val StudioTrayLight = Color(0xFFE5EAF2)
val StudioOnSurfaceLight = Color(0xFF111827)
val StudioOnSurfaceVariantLight = Color(0xFF5B6475)
val StudioOutlineLight = Color(0xFFCBD5E1)
val StudioOutlineVariantLight = Color(0xFFDCE2EC)

// ==================== Matte Graphite 3D Palette (Dark) ====================
val StudioBackgroundDark = Color(0xFF111318)
val StudioSurfaceDark = Color(0xFF1D212B)
val StudioCardLipDark = Color(0xFF0B0D12)
val StudioCardTopRimDark = Color(0x14FFFFFF) // rgba(255,255,255,0.08)
val StudioTrayDark = Color(0xFF151820)
val StudioOnSurfaceDark = Color(0xFFF3F5F8)
val StudioOnSurfaceVariantDark = Color(0xFF9CA3AF)
val StudioOutlineDark = Color(0xFF2E3444)
val StudioOutlineVariantDark = Color(0xFF232836)

fun WordType.accentColor(): Color = when (this) {
    WordType.DER -> ArticleDerBlue
    WordType.DIE -> ArticleDieRed
    WordType.DAS -> ArticleDasGreen
    WordType.ADJECTIVE -> WordAdjTeal
    WordType.VERB, WordType.PHRASE -> WordVerbSlate
}

fun WordType.lipColor(): Color = when (this) {
    WordType.DER -> ArticleDerBlueLip
    WordType.DIE -> ArticleDieRedLip
    WordType.DAS -> ArticleDasGreenLip
    WordType.ADJECTIVE -> WordAdjTealLip
    WordType.VERB, WordType.PHRASE -> WordVerbSlateLip
}

fun WordType.readableAccentColor(isDark: Boolean): Color = when (this) {
    WordType.DER -> if (isDark) Color(0xFF60A5FA) else ArticleDerBlue
    WordType.DIE -> if (isDark) Color(0xFFF87171) else ArticleDieRed
    WordType.DAS -> if (isDark) Color(0xFF4ADE80) else ArticleDasGreen
    WordType.ADJECTIVE -> if (isDark) Color(0xFF2DD4BF) else WordAdjTeal
    WordType.VERB, WordType.PHRASE -> if (isDark) Color(0xFFCBD5E1) else WordVerbSlate
}

fun WordType.containerTint(isDark: Boolean): Color = when (this) {
    WordType.DER -> if (isDark) ArticleDerTintDark else ArticleDerTintLight
    WordType.DIE -> if (isDark) ArticleDieTintDark else ArticleDieTintLight
    WordType.DAS -> if (isDark) ArticleDasTintDark else ArticleDasTintLight
    WordType.ADJECTIVE -> if (isDark) WordAdjTintDark else WordAdjTintLight
    WordType.VERB, WordType.PHRASE -> if (isDark) WordVerbTintDark else WordVerbTintLight
}

fun semantic3DLipFor(color: Color): Color = when (color) {
    ArticleDerBlue -> ArticleDerBlueLip
    ArticleDieRed -> ArticleDieRedLip
    ArticleDasGreen -> ArticleDasGreenLip
    WordAdjTeal -> WordAdjTealLip
    StudioGold -> StudioGoldLip
    StudioIndigo -> StudioIndigoLip
    WordVerbSlate -> WordVerbSlateLip
    StudioSurfaceLight -> StudioCardLipLight
    StudioSurfaceDark -> StudioCardLipDark
    else -> androidx.compose.ui.graphics.lerp(color, Color(0xFF090D16), 0.30f)
}
