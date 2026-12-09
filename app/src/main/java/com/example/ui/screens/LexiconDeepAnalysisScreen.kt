package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DeepWordAnalysis
import com.example.data.local.DeepWordAnalysisProvider
import com.example.data.local.LexiconPatternFilter
import com.example.data.local.VerbPrefixType
import com.example.data.model.ProcessStage
import com.example.data.model.WordEntity
import com.example.data.model.WordType
import com.example.ui.components.ArticleBadge
import com.example.ui.components.DeepWordAnalysisContentCard
import com.example.ui.components.Recessed3DTray
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.SpeakIconButton
import com.example.ui.components.StageMiniBadge
import com.example.ui.components.StudioCanvasBackground
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DChip
import com.example.ui.components.Tactile3DIconButton
import com.example.ui.components.accentColor
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalStudio3D
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldLip
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.accentColor

@Composable
fun LexiconDeepAnalysisScreen(
    allWords: List<WordEntity>,
    onSpeak: (String, Boolean) -> Unit,
    onOpenWordDetail: (Long) -> Unit,
    onOpenVerbTrainer: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val allAnalyses = remember(allWords) {
        allWords.sortedWith(compareBy<WordEntity> { it.processStage }.thenBy { it.germanWord.lowercase() })
            .map { DeepWordAnalysisProvider.analyze(it) }
    }

    var selectedPattern by remember { mutableStateOf(LexiconPatternFilter.ALL) }
    var selectedStage by remember { mutableStateOf<ProcessStage?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var expandedWordId by remember { mutableStateOf<Long?>(null) }

    val stats = remember(allAnalyses) {
        val total = allAnalyses.size
        val verbs = allAnalyses.count { it.word.parsedType == WordType.VERB }
        val der = allAnalyses.count { it.word.parsedType == WordType.DER }
        val die = allAnalyses.count { it.word.parsedType == WordType.DIE }
        val das = allAnalyses.count { it.word.parsedType == WordType.DAS }
        val komposita = allAnalyses.count { it.word.parsedType.hasArticle && it.isCompound }
        val traps = allAnalyses.count { it.genderTrapWarningRu != null }
        val sepVerbs = allAnalyses.count { it.verbProfile?.prefixType == VerbPrefixType.SEPARABLE }
        LexiconMacroStats(total, verbs, der, die, das, komposita, traps, sepVerbs)
    }

    val filteredAnalyses = remember(allAnalyses, selectedPattern, selectedStage, searchQuery) {
        val q = searchQuery.trim().lowercase()
        allAnalyses.filter { item ->
            val patternOk = DeepWordAnalysisProvider.matchesPattern(item, selectedPattern)
            val stageOk = selectedStage == null || item.word.parsedStage == selectedStage
            val queryOk = q.isEmpty() ||
                item.word.germanWord.lowercase().contains(q) ||
                item.word.russianTranslation.lowercase().contains(q) ||
                item.morphemes.any { it.text.lowercase().contains(q) } ||
                item.word.workshopTerm.lowercase().contains(q)
            patternOk && stageOk && queryOk
        }
    }

    StudioCanvasBackground(modifier = modifier.fillMaxSize()) {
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
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Tactile3DIconButton(
                            onClick = onBack,
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Назад",
                            modifier = Modifier.testTag("lexicon_analysis_back_button")
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Глубокий анализ слов",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Морфология, корни, падежи и ловушки Werbetechnik",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Macro Linguistic Overview Card
                item {
                    Sculpted3DCard(
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(15.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Структура базы Werbetechnik",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = StudioIndigo.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "${stats.total} терминов",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = StudioIndigo,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            // 4 compact macro metrics
                            Recessed3DTray(
                                cornerRadius = 14.dp,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    MacroStatCol("Глаголы", "${stats.verbs}", StudioGoldLip, Modifier.weight(1f))
                                    MacroStatCol("Komposita", "${stats.komposita}", StudioIndigo, Modifier.weight(1f))
                                    MacroStatCol("RU≠DE род", "${stats.traps}", ArticleDieRed, Modifier.weight(1f))
                                    MacroStatCol("Отдел. гл.", "${stats.sepVerbs}", ArticleDerBlue, Modifier.weight(1f))
                                }
                            }

                            // Proportional der / die / das + verb bar
                            val totalSafe = stats.total.coerceAtLeast(1).toFloat()
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (stats.der > 0) Box(Modifier.weight(stats.der / totalSafe).fillMaxSize().background(ArticleDerBlue))
                                    if (stats.die > 0) Box(Modifier.weight(stats.die / totalSafe).fillMaxSize().background(ArticleDieRed))
                                    if (stats.das > 0) Box(Modifier.weight(stats.das / totalSafe).fillMaxSize().background(ArticleDasGreen))
                                    if (stats.verbs > 0) Box(Modifier.weight(stats.verbs / totalSafe).fillMaxSize().background(StudioGold))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    LegendDot("der ${stats.der}", ArticleDerBlue)
                                    LegendDot("die ${stats.die}", ArticleDieRed)
                                    LegendDot("das ${stats.das}", ArticleDasGreen)
                                    LegendDot("глаголы ${stats.verbs}", StudioGoldLip)
                                }
                            }

                            Tactile3DButton(
                                onClick = onOpenVerbTrainer,
                                variant = Tactile3DButtonVariant.Indigo,
                                cornerRadius = 15.dp,
                                lipDepth = 4.dp,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lexicon_open_verb_trainer_button")
                            ) {
                                Icon(Icons.Rounded.AccountTree, null, Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Открыть тренажёр глаголов (${stats.verbs})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                // Search Bar
                item {
                    Recessed3DTray(
                        cornerRadius = 15.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 46.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Search, null, tint = StudioIndigo, modifier = Modifier.size(19.dp))
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Поиск по слову, корню (-folie, -ung) или переводу…",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(StudioIndigo),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("lexicon_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Очистить поиск",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { searchQuery = "" }
                                )
                            }
                        }
                    }
                }

                // Linguistic Pattern Filter Chips
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            items(LexiconPatternFilter.entries, key = { it.name }) { pattern ->
                                val count = allAnalyses.count { DeepWordAnalysisProvider.matchesPattern(it, pattern) }
                                val chipAccent = when (pattern) {
                                    LexiconPatternFilter.GENDER_TRAPS, LexiconPatternFilter.VERBS_SEPARABLE -> ArticleDieRed
                                    LexiconPatternFilter.VERBS_IEREN, LexiconPatternFilter.STEM_FOLIE -> ArticleDasGreen
                                    LexiconPatternFilter.KOMPOSITA, LexiconPatternFilter.VERBS_INSEPARABLE -> StudioIndigo
                                    else -> ArticleDerBlue
                                }
                                Tactile3DChip(
                                    label = "${pattern.labelRu} ($count)",
                                    selected = selectedPattern == pattern,
                                    accentColor = chipAccent,
                                    onClick = { selectedPattern = pattern },
                                    modifier = Modifier.testTag("lexicon_pattern_${pattern.name.lowercase()}")
                                )
                            }
                        }
                        Text(
                            text = selectedPattern.subtitleRu,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Stage 1-7 Filter Row
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        item {
                            Tactile3DChip(
                                label = "Все этапы",
                                selected = selectedStage == null,
                                accentColor = ArticleDerBlue,
                                onClick = { selectedStage = null },
                                modifier = Modifier.testTag("lexicon_stage_all")
                            )
                        }
                        items(ProcessStage.entries.sortedBy { it.stageNumber }, key = { it.name }) { stage ->
                            Tactile3DChip(
                                label = "${stage.stageNumber}. ${stage.shortChipRu}",
                                selected = selectedStage == stage,
                                accentColor = stage.accentColor(),
                                onClick = { selectedStage = if (selectedStage == stage) null else stage },
                                modifier = Modifier.testTag("lexicon_stage_${stage.stageNumber}")
                            )
                        }
                    }
                }

                // Results count
                item {
                    Text(
                        text = "Показано слов: ${filteredAnalyses.size} (нажмите на слово для полного разбора)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Word Analysis Rows
                items(filteredAnalyses, key = { it.word.id }) { analysis ->
                    val expanded = expandedWordId == analysis.word.id
                    LexiconWordRowCard(
                        analysis = analysis,
                        expanded = expanded,
                        onToggle = { expandedWordId = if (expanded) null else analysis.word.id },
                        onSpeak = onSpeak,
                        onOpenDetail = { onOpenWordDetail(analysis.word.id) }
                    )
                }
            }
        }
    }
}

private data class LexiconMacroStats(
    val total: Int,
    val verbs: Int,
    val der: Int,
    val die: Int,
    val das: Int,
    val komposita: Int,
    val traps: Int,
    val sepVerbs: Int
)

@Composable
private fun MacroStatCol(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LexiconWordRowCard(
    analysis: DeepWordAnalysis,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onOpenDetail: () -> Unit
) {
    val word = analysis.word
    val accent = word.parsedType.accentColor()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Sculpted3DCard(
            cornerRadius = 20.dp,
            lipDepth = 3.5.dp,
            onClick = onToggle,
            contentPadding = PaddingValues(13.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("lexicon_word_card_${word.id}")
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ArticleBadge(wordType = word.parsedType)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = word.germanWord,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = word.russianTranslation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    SpeakIconButton(
                        onClick = { onSpeak(word.spokenGermanText, false) },
                        accentColor = accent,
                        contentDescription = "Озвучить ${word.germanWord}",
                        testTagName = "lexicon_speak_${word.id}"
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Свернуть" else "Развернуть",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Inline linguistic badges row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StageMiniBadge(stage = word.parsedStage)

                    val tagText = analysis.verbProfile?.let {
                        "${it.prefixType.badgeRu} · ${it.perfekt}"
                    } ?: analysis.genderRuleTitleRu ?: if (analysis.isCompound) "Kompositum" else word.grammarForm

                    if (tagText.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = LocalStudio3D.current.recessedTray,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Text(
                                text = tagText,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    if (analysis.genderTrapWarningRu != null) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = ArticleDieRed.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Rounded.WarningAmber, null, tint = ArticleDieRed, modifier = Modifier.size(12.dp))
                                Text(
                                    text = "RU≠DE",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ArticleDieRed
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DeepWordAnalysisContentCard(
                    analysis = analysis,
                    onSpeak = onSpeak,
                    initiallyExpanded = true
                )
                Tactile3DButton(
                    onClick = onOpenDetail,
                    variant = Tactile3DButtonVariant.Secondary,
                    cornerRadius = 14.dp,
                    lipDepth = 3.5.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lexicon_open_detail_${word.id}")
                ) {
                    Icon(Icons.Rounded.OpenInNew, null, Modifier.size(16.dp), tint = ArticleDerBlue)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Перейти в карточку слова",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = ArticleDerBlue
                    )
                }
            }
        }
    }
}
