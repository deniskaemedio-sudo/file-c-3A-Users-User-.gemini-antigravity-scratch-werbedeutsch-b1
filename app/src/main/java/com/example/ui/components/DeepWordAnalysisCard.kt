package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DeepWordAnalysis
import com.example.data.local.DeepWordAnalysisProvider
import com.example.data.local.VerbGrammarProfile
import com.example.data.local.VerbPrefixType
import com.example.data.model.WordEntity
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalStudio3D
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldLip
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.accentColor
import com.example.ui.theme.readableAccentColor

/**
 * Tactile 3D Deep Linguistic & Werbetechnik Word Analysis Card.
 * Works 100% offline for every noun, verb, and phrase in the app.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeepWordAnalysisCard(
    word: WordEntity,
    onSpeak: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = true
) {
    val analysis = remember(word.id, word.germanWord, word.wordType, word.grammarForm, word.breakdown) {
        DeepWordAnalysisProvider.analyze(word)
    }
    DeepWordAnalysisContentCard(
        analysis = analysis,
        onSpeak = onSpeak,
        initiallyExpanded = initiallyExpanded,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeepWordAnalysisContentCard(
    analysis: DeepWordAnalysis,
    onSpeak: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = true
) {
    val word = analysis.word
    val isDark = LocalIsDarkTheme.current
    val studio = LocalStudio3D.current
    val accent = word.parsedType.accentColor()
    val readableAccent = word.parsedType.readableAccentColor(isDark)
    var expanded by rememberSaveable(word.id, initiallyExpanded) { mutableStateOf(initiallyExpanded) }

    Sculpted3DCard(
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("deep_word_analysis_card_${word.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Header row (collapsible)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { expanded = !expanded }
                    .testTag("deep_analysis_toggle_${word.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Tactile3DIconBadge(
                    icon = Icons.Rounded.AccountTree,
                    containerColor = StudioIndigo,
                    size = 40.dp,
                    iconSize = 20.dp,
                    cornerRadius = 12.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            analysis.verbProfile != null -> "Глубокий разбор глагола"
                            analysis.adjectiveProfile != null -> "Разбор прилагательного / состояния"
                            analysis.phraseProfile != null -> "Разбор цеховой фразы"
                            else -> "Глубокий анализ слова"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when {
                            analysis.verbProfile != null -> "Спряжение · Perfekt · Imperativ · Управление"
                            analysis.adjectiveProfile != null -> "Антоним · Цеховые связки · Применение B1"
                            analysis.phraseProfile != null -> "Дословный смысл · Когда применяется в цеху"
                            else -> "Морфемы · Правило рода · 4 падежа · Семья слов"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Свернуть анализ" else "Развернуть анализ",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // 1. Morpheme / Komposita Tiles
                    if (analysis.morphemes.isNotEmpty()) {
                        SectionMiniLabel(
                            title = if (analysis.isCompound) "Состав и морфемы (Kompositum)" else "Структура основы",
                            accent = StudioIndigo
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            analysis.morphemes.forEachIndexed { idx, part ->
                                val tileAccent = if (part.isHead) accent else StudioIndigo
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (part.isHead) tileAccent.copy(alpha = 0.12f) else studio.recessedTray,
                                    border = BorderStroke(
                                        1.dp,
                                        if (part.isHead) tileAccent.copy(alpha = 0.35f) else studio.cardBorder
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(7.dp),
                                            color = tileAccent.copy(alpha = 0.18f)
                                        ) {
                                            Text(
                                                text = if (idx == 0) part.text else "+ ${part.text}",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 12.sp,
                                                color = if (part.isHead) readableAccent else StudioIndigo,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = part.meaningRu,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = part.roleRu,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2A. Verb Grammar Block
                    analysis.verbProfile?.let { verb ->
                        VerbDeepGrammarSection(
                            profile = verb,
                            onSpeak = onSpeak
                        )
                    }

                    // 2A-2. Adjective Profile Block (Antonym + Workshop Collocations)
                    analysis.adjectiveProfile?.let { adjProfile ->
                        adjProfile.antonymDe?.let { antDe ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = accent.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSpeak(antDe, false) }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Антоним (противоположность)",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = readableAccent
                                        )
                                        Text(
                                            text = "${word.germanWord}  ↔  $antDe",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        adjProfile.antonymRu?.let { antRu ->
                                            Text(
                                                text = antRu,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "Озвучить антоним",
                                        tint = readableAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 2A-3. Phrase Profile Block (Literal Meaning + Shop-Floor Usage)
                    analysis.phraseProfile?.let { phraseProfile ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = StudioIndigo.copy(alpha = 0.09f),
                            border = BorderStroke(1.dp, StudioIndigo.copy(alpha = 0.28f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Дословный смысл",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = StudioIndigo
                                )
                                Text(
                                    text = phraseProfile.literalMeaningRu,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                HorizontalDivider(color = StudioIndigo.copy(alpha = 0.16f))
                                Text(
                                    text = "Когда применяется в цеху",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = StudioIndigo
                                )
                                Text(
                                    text = phraseProfile.whenUsedRu,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // 2B. Noun Gender Rule + Gender Trap + 4-Case Declension
                    if (analysis.verbProfile == null && analysis.adjectiveProfile == null && analysis.phraseProfile == null) {
                        analysis.genderRuleTitleRu?.let { ruleTitle ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = accent.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Почему ${word.parsedType.article}: $ruleTitle",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = readableAccent
                                    )
                                    analysis.genderRuleExplanationRu?.let { expl ->
                                        Text(
                                            text = expl,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        analysis.genderTrapWarningRu?.let { trap ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ArticleDieRed.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, ArticleDieRed.copy(alpha = 0.32f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = "Ловушка рода",
                                        tint = ArticleDieRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Ловушка рода (RU ≠ DE)",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = ArticleDieRed
                                        )
                                        Text(
                                            text = trap,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        if (analysis.declensionRows.isNotEmpty()) {
                            SectionMiniLabel(title = "Склонение по 4 падежам (в цеху)", accent = ArticleDerBlue)
                            Recessed3DTray(
                                cornerRadius = 14.dp,
                                contentPadding = PaddingValues(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    analysis.declensionRows.forEachIndexed { i, row ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { onSpeak(row.workshopChunkDe, false) }
                                                .padding(vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = when (row.caseLabel) {
                                                    "Nom" -> ArticleDerBlue.copy(alpha = 0.16f)
                                                    "Akk" -> ArticleDasGreen.copy(alpha = 0.16f)
                                                    "Dat" -> StudioGold.copy(alpha = 0.22f)
                                                    else -> StudioIndigo.copy(alpha = 0.16f)
                                                }
                                            ) {
                                                Text(
                                                    text = row.caseLabel,
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 11.sp,
                                                    color = when (row.caseLabel) {
                                                        "Nom" -> ArticleDerBlue
                                                        "Akk" -> ArticleDasGreen
                                                        "Dat" -> StudioGoldLip
                                                        else -> StudioIndigo
                                                    },
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (row.singularForm != "—") {
                                                        "${row.singularForm}  ·  Pl: ${row.pluralForm}"
                                                    } else {
                                                        row.pluralForm
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "${row.questionRu} → «${row.workshopChunkDe}»",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = "Озвучить фразу ${row.caseLabel}",
                                                tint = ArticleDerBlue,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        if (i < analysis.declensionRows.lastIndex) {
                                            HorizontalDivider(color = studio.cardBorder.copy(alpha = 0.6f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Collocations (clickable for TTS)
                    if (analysis.collocations.isNotEmpty()) {
                        SectionMiniLabel(title = "Устойчивые связки в цеху (нажми для озвучки)", accent = ArticleDasGreen)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            analysis.collocations.forEach { coll ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = studio.recessedTray,
                                    border = BorderStroke(1.dp, studio.cardBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSpeak(coll.phraseDe, false) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "Озвучить связку",
                                            tint = ArticleDasGreen,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = coll.phraseDe,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = coll.phraseRu,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Word Family (Wortfamilie)
                    if (analysis.wordFamily.isNotEmpty()) {
                        SectionMiniLabel(title = "Однокоренные слова (Wortfamilie)", accent = StudioIndigo)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            analysis.wordFamily.forEach { member ->
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = StudioIndigo.copy(alpha = 0.11f),
                                    border = BorderStroke(1.dp, StudioIndigo.copy(alpha = 0.25f))
                                ) {
                                    Text(
                                        text = member,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 5. Pitfall / Key B1 Rule Note
                    if (analysis.pitfallNoteRu.isNotBlank() && analysis.genderTrapWarningRu == null) {
                        Surface(
                            shape = RoundedCornerShape(13.dp),
                            color = StudioGold.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, StudioGold.copy(alpha = 0.34f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(11.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Psychology,
                                    contentDescription = null,
                                    tint = StudioGoldLip,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = analysis.pitfallNoteRu,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerbDeepGrammarSection(
    profile: VerbGrammarProfile,
    onSpeak: (String, Boolean) -> Unit
) {
    val studio = LocalStudio3D.current
    val prefixColor = when (profile.prefixType) {
        VerbPrefixType.SEPARABLE -> ArticleDieRed
        VerbPrefixType.INSEPARABLE -> StudioIndigo
        VerbPrefixType.IEREN -> ArticleDasGreen
        VerbPrefixType.SIMPLE -> ArticleDerBlue
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Prefix Type Banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = prefixColor.copy(alpha = 0.11f),
            border = BorderStroke(1.dp, prefixColor.copy(alpha = 0.32f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = profile.prefixType.titleRu + (profile.prefixPart?.let { " ($it)" } ?: ""),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = prefixColor
                )
                Text(
                    text = profile.prefixType.ruleSummaryRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Core 3 Forms + Present Tense Table
        SectionMiniLabel(title = "Спряжение (Präsens · Präteritum · Perfekt)", accent = ArticleDerBlue)
        Recessed3DTray(
            cornerRadius = 14.dp,
            contentPadding = PaddingValues(11.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ConjugationCell("ich", profile.praesensIch, Modifier.weight(1f), onSpeak)
                    ConjugationCell("du", profile.praesensDu, Modifier.weight(1f), onSpeak)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ConjugationCell("er/sie/es", profile.praesensErSieEs, Modifier.weight(1f), onSpeak)
                    ConjugationCell("wir", profile.praesensWir, Modifier.weight(1f), onSpeak)
                }
                HorizontalDivider(color = studio.cardBorder.copy(alpha = 0.7f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ConjugationCell("Präteritum", profile.praeteritumEr, Modifier.weight(1f), onSpeak)
                    ConjugationCell("Perfekt (B1)", profile.perfekt, Modifier.weight(1f), onSpeak, highlight = true)
                }
            }
        }

        // Imperativ (Workshop Commands)
        SectionMiniLabel(title = "Команды в цеху (Imperativ)", accent = StudioGoldLip)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ImperativeRow("На «ты» (напарнику)", profile.imperativDu, onSpeak)
            ImperativeRow("На «Вы» (клиенту/мастеру)", profile.imperativSie, onSpeak)
        }

        // Rektion + Passiv/Modal
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = studio.recessedTray,
            border = BorderStroke(1.dp, studio.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSpeak(profile.passivOrModalDe, false) }
        ) {
            Column(
                modifier = Modifier.padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Управление: ${profile.rektion}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = StudioIndigo
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Озвучить пример Passiv",
                        tint = ArticleDerBlue,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "Passiv B1: ${profile.passivOrModalDe}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = profile.passivOrModalRu,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ConjugationCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onSpeak: (String, Boolean) -> Unit,
    highlight: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (highlight) ArticleDasGreen.copy(alpha = 0.14f) else LocalStudio3D.current.cardSurface,
        border = BorderStroke(
            1.dp,
            if (highlight) ArticleDasGreen.copy(alpha = 0.35f) else LocalStudio3D.current.cardBorder
        ),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onSpeak(value, false) }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (highlight) ArticleDasGreen else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ImperativeRow(
    roleLabel: String,
    phraseDe: String,
    onSpeak: (String, Boolean) -> Unit
) {
    val studio = LocalStudio3D.current
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = studio.recessedTray,
        border = BorderStroke(1.dp, studio.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .clickable { onSpeak(phraseDe, false) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.RecordVoiceOver,
                contentDescription = "Озвучить команду",
                tint = StudioGoldLip,
                modifier = Modifier.size(17.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = roleLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = phraseDe,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "Озвучить",
                tint = ArticleDerBlue,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SectionMiniLabel(
    title: String,
    accent: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = 14.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(accent)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
