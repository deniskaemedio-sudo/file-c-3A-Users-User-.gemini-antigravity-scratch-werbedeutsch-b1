package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterAltOff
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CustomSectionSummary
import com.example.data.model.DifficultyLevel
import com.example.data.model.ProcessStage
import com.example.data.model.TermTag
import com.example.data.model.WordEntity
import com.example.data.model.WordKind
import com.example.ui.components.ArticleBadge
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.FavoriteStarButton
import com.example.ui.components.Recessed3DTray
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.SpeakIconButton
import com.example.ui.components.SrsLevelDots
import com.example.ui.components.StageMiniBadge
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.Tactile3DButtonVariant
import com.example.ui.components.Tactile3DChip
import com.example.ui.components.TermTagBadge
import com.example.ui.components.WordVisual
import com.example.ui.components.WorkshopTermBadge
import com.example.ui.components.accentColor
import com.example.ui.components.parseSectionAccentColor
import com.example.ui.theme.ArticleDasGreen
import com.example.ui.theme.ArticleDerBlue
import com.example.ui.theme.ArticleDieRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.WordAdjTeal
import com.example.ui.theme.accentColor
import com.example.ui.theme.readableAccentColor
import com.example.ui.viewmodel.DictionarySortOption

@Composable
fun DictionaryScreen(
    words: List<WordEntity>,
    stageScopedWords: List<WordEntity>,
    customSections: List<CustomSectionSummary>,
    fetchingWordIds: Set<Long>,
    searchQuery: String,
    selectedStage: ProcessStage?,
    selectedCustomSectionId: Long?,
    selectedTermTag: TermTag?,
    selectedWordKind: WordKind?,
    selectedDifficulty: DifficultyLevel?,
    favoritesOnly: Boolean,
    sortOption: DictionarySortOption,
    onSearchQueryChange: (String) -> Unit,
    onSelectStage: (ProcessStage?) -> Unit,
    onSelectCustomSection: (Long?) -> Unit,
    onSelectTermTag: (TermTag?) -> Unit,
    onSelectWordKind: (WordKind?) -> Unit,
    onSelectDifficulty: (DifficultyLevel?) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    onSelectSortOption: (DictionarySortOption) -> Unit,
    onResetFilters: () -> Unit,
    onToggleFavorite: (WordEntity) -> Unit,
    onWordClick: (WordEntity) -> Unit,
    onSpeakWord: (WordEntity) -> Unit,
    onOpenLexiconAnalysis: () -> Unit,
    modifier: Modifier = Modifier
) {
    var filtersExpanded by remember { mutableStateOf(false) }

    val secondaryFilterCount = listOfNotNull(
        selectedStage,
        selectedCustomSectionId,
        selectedTermTag,
        selectedWordKind,
        selectedDifficulty
    ).size
    val hasActiveFilters = secondaryFilterCount > 0 ||
        favoritesOnly ||
        sortOption != DictionarySortOption.DEFAULT

    val tagCounts = remember(stageScopedWords) {
        TermTag.entries.associateWith { tag ->
            stageScopedWords.count { it.parsedTermTag == tag }
        }
    }
    val kindCounts = remember(stageScopedWords) {
        WordKind.entries.associateWith { kind ->
            stageScopedWords.count { it.parsedKind == kind }
        }
    }
    val difficultyCounts = remember(stageScopedWords) {
        DifficultyLevel.entries.associateWith { diff ->
            stageScopedWords.count { it.parsedDifficulty == diff }
        }
    }
    val favoritesCount = remember(stageScopedWords) {
        stageScopedWords.count { it.isDifficultOrFavorite }
    }
    val activeSectionTitle = remember(customSections, selectedCustomSectionId) {
        customSections.firstOrNull { it.section.id == selectedCustomSectionId }?.section?.titleRu
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Header + Recessed 3D Search Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.nav_dictionary),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (hasActiveFilters) {
                            Tactile3DChip(
                                label = "Сброс",
                                selected = true,
                                accentColor = ArticleDieRed,
                                leadingIcon = Icons.Rounded.FilterAltOff,
                                onClick = onResetFilters,
                                modifier = Modifier.testTag("dict_reset_filters_button")
                            )
                        }

                        Tactile3DChip(
                            label = "Анализ",
                            selected = false,
                            accentColor = StudioIndigo,
                            leadingIcon = Icons.Rounded.AccountTree,
                            onClick = onOpenLexiconAnalysis,
                            modifier = Modifier.testTag("dict_open_analysis_button")
                        )

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = "${words.size} шт.",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Recessed 3D Search Tray
                Recessed3DTray(
                    cornerRadius = 16.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Поиск: нем., рус. или сленг (Dibond, Oracal…)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(ArticleDerBlue),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dictionary_search_input")
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.dict_clear_search_cd),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Compact Single-Row Quick Controls: Filters Drawer + Favorites + Sort + Active Filter Pills
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                item {
                    val filterLabel = if (secondaryFilterCount > 0) {
                        "Фильтры ($secondaryFilterCount)"
                    } else {
                        "Фильтры"
                    }
                    Tactile3DChip(
                        label = filterLabel,
                        selected = filtersExpanded || secondaryFilterCount > 0,
                        accentColor = ArticleDerBlue,
                        leadingIcon = Icons.Rounded.Tune,
                        onClick = { filtersExpanded = !filtersExpanded },
                        modifier = Modifier.testTag("dict_toggle_filters_chip")
                    )
                }
                item {
                    Tactile3DChip(
                        label = "Избранное ($favoritesCount)",
                        selected = favoritesOnly,
                        accentColor = StudioGold,
                        leadingIcon = Icons.Rounded.Star,
                        onClick = onToggleFavoritesFilter,
                        modifier = Modifier.testTag("filter_favorites_chip")
                    )
                }
                item {
                    Tactile3DChip(
                        label = sortOption.labelRu,
                        selected = sortOption != DictionarySortOption.DEFAULT,
                        accentColor = StudioIndigo,
                        leadingIcon = Icons.Rounded.Sort,
                        onClick = {
                            val opts = DictionarySortOption.entries
                            val next = opts[(opts.indexOf(sortOption) + 1) % opts.size]
                            onSelectSortOption(next)
                        },
                        modifier = Modifier.testTag("dict_cycle_sort_chip")
                    )
                }
                if (!filtersExpanded && selectedStage != null) {
                    item {
                        Tactile3DChip(
                            label = selectedStage.shortChipRu,
                            selected = true,
                            accentColor = selectedStage.accentColor(),
                            leadingIcon = Icons.Rounded.Close,
                            onClick = { onSelectStage(null) }
                        )
                    }
                }
                if (!filtersExpanded && activeSectionTitle != null) {
                    item {
                        Tactile3DChip(
                            label = activeSectionTitle,
                            selected = true,
                            accentColor = StudioIndigo,
                            leadingIcon = Icons.Rounded.Close,
                            onClick = { onSelectCustomSection(null) }
                        )
                    }
                }
                if (!filtersExpanded && selectedWordKind != null) {
                    item {
                        Tactile3DChip(
                            label = selectedWordKind.shortChipRu,
                            selected = true,
                            accentColor = when (selectedWordKind) {
                                WordKind.NOUN -> ArticleDerBlue
                                WordKind.VERB -> ArticleDieRed
                                WordKind.ADJECTIVE -> WordAdjTeal
                                WordKind.PHRASE -> StudioIndigo
                            },
                            leadingIcon = Icons.Rounded.Close,
                            onClick = { onSelectWordKind(null) }
                        )
                    }
                }
                if (!filtersExpanded && selectedDifficulty != null) {
                    item {
                        Tactile3DChip(
                            label = selectedDifficulty.labelRu,
                            selected = true,
                            accentColor = selectedDifficulty.accentColor(),
                            leadingIcon = Icons.Rounded.Close,
                            onClick = { onSelectDifficulty(null) }
                        )
                    }
                }
                if (!filtersExpanded && selectedTermTag != null) {
                    item {
                        Tactile3DChip(
                            label = selectedTermTag.shortTitleRu,
                            selected = true,
                            accentColor = StudioIndigo,
                            leadingIcon = Icons.Rounded.Close,
                            onClick = { onSelectTermTag(null) }
                        )
                    }
                }
            }

            // Collapsible Full Filter & Sort Drawer
            AnimatedVisibility(visible = filtersExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Row 1: Process Stage (1..7)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        item {
                            Tactile3DChip(
                                label = "Все этапы",
                                selected = selectedStage == null && selectedCustomSectionId == null,
                                onClick = {
                                    onSelectStage(null)
                                    onSelectCustomSection(null)
                                },
                                modifier = Modifier.testTag("filter_stage_all")
                            )
                        }
                        items(ProcessStage.entries.sortedBy { it.stageNumber }, key = { it.name }) { stage ->
                            Tactile3DChip(
                                label = stage.shortChipRu,
                                selected = selectedStage == stage,
                                accentColor = stage.accentColor(),
                                onClick = {
                                    onSelectStage(if (selectedStage == stage) null else stage)
                                },
                                modifier = Modifier.testTag("filter_stage_${stage.stageNumber}")
                            )
                        }
                    }

                    if (customSections.isNotEmpty()) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            items(customSections, key = { it.section.id }) { summary ->
                                val selected = selectedCustomSectionId == summary.section.id
                                Tactile3DChip(
                                    label = "${summary.section.titleRu} (${summary.wordCount})",
                                    selected = selected,
                                    accentColor = parseSectionAccentColor(summary.section.accentHex),
                                    leadingIcon = Icons.Rounded.FolderSpecial,
                                    onClick = {
                                        onSelectCustomSection(if (selected) null else summary.section.id)
                                    },
                                    modifier = Modifier.testTag("filter_custom_section_${summary.section.id}")
                                )
                            }
                        }
                    }

                    // Row 2: Word Kind (Существительные / Глаголы / Прилагательные / Фразы)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        item {
                            Tactile3DChip(
                                label = "Все части речи",
                                selected = selectedWordKind == null,
                                onClick = { onSelectWordKind(null) },
                                modifier = Modifier.testTag("filter_kind_all")
                            )
                        }
                        items(WordKind.entries, key = { it.name }) { kind ->
                            val count = kindCounts[kind] ?: 0
                            val kindColor = when (kind) {
                                WordKind.NOUN -> ArticleDerBlue
                                WordKind.VERB -> ArticleDieRed
                                WordKind.ADJECTIVE -> WordAdjTeal
                                WordKind.PHRASE -> StudioIndigo
                            }
                            Tactile3DChip(
                                label = "${kind.labelRu} ($count)",
                                selected = selectedWordKind == kind,
                                accentColor = kindColor,
                                onClick = {
                                    onSelectWordKind(if (selectedWordKind == kind) null else kind)
                                },
                                modifier = Modifier.testTag("filter_kind_${kind.name.lowercase()}")
                            )
                        }
                    }

                    // Row 3: Difficulty Level (База / Цех / Мастер)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        item {
                            Tactile3DChip(
                                label = "Любой уровень",
                                selected = selectedDifficulty == null,
                                onClick = { onSelectDifficulty(null) },
                                modifier = Modifier.testTag("filter_difficulty_all")
                            )
                        }
                        items(DifficultyLevel.entries, key = { it.name }) { diff ->
                            val count = difficultyCounts[diff] ?: 0
                            Tactile3DChip(
                                label = "${diff.labelRu} · ${diff.cefrTag} ($count)",
                                selected = selectedDifficulty == diff,
                                accentColor = diff.accentColor(),
                                onClick = {
                                    onSelectDifficulty(if (selectedDifficulty == diff) null else diff)
                                },
                                modifier = Modifier.testTag("filter_difficulty_${diff.name.lowercase()}")
                            )
                        }
                    }

                    // Row 4: Term Tag
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        item {
                            Tactile3DChip(
                                label = "Все теги (${stageScopedWords.size})",
                                selected = selectedTermTag == null,
                                onClick = { onSelectTermTag(null) },
                                modifier = Modifier.testTag("filter_tag_all")
                            )
                        }
                        items(TermTag.entries.sortedBy { it.order }, key = { it.name }) { tag ->
                            val count = tagCounts[tag] ?: 0
                            Tactile3DChip(
                                label = "${tag.shortTitleRu} ($count)",
                                selected = selectedTermTag == tag,
                                accentColor = StudioIndigo,
                                onClick = {
                                    onSelectTermTag(if (selectedTermTag == tag) null else tag)
                                },
                                modifier = Modifier.testTag("filter_tag_${tag.name.lowercase()}")
                            )
                        }
                    }

                    // Row 3: Sort Options
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        items(DictionarySortOption.entries, key = { it.name }) { opt ->
                            Tactile3DChip(
                                label = opt.labelRu,
                                selected = sortOption == opt,
                                accentColor = StudioIndigo,
                                leadingIcon = if (sortOption == opt) Icons.Rounded.Sort else null,
                                onClick = { onSelectSortOption(opt) },
                                modifier = Modifier.testTag("dict_sort_${opt.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (words.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 28.dp, end = 28.dp, bottom = 116.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Sculpted3DCard(
                        contentPadding = PaddingValues(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SearchOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = stringResource(R.string.dict_empty_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.dict_empty_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (hasActiveFilters) {
                                Tactile3DButton(
                                    onClick = onResetFilters,
                                    variant = Tactile3DButtonVariant.Primary,
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FilterAltOff,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Сбросить фильтры", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 116.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(words, key = { it.id }) { word ->
                        DictionaryWordCard(
                            word = word,
                            isAutoFetching = word.id in fetchingWordIds,
                            onClick = { onWordClick(word) },
                            onToggleFavorite = { onToggleFavorite(word) },
                            onSpeak = { onSpeakWord(word) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DictionaryWordCard(
    word: WordEntity,
    isAutoFetching: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSpeak: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val rawAccent = word.parsedType.accentColor()
    val accent = word.parsedType.readableAccentColor(isDark)
    val wordFontSize = when {
        word.germanWord.length > 22 -> 13.5.sp
        word.germanWord.length > 16 -> 14.5.sp
        else -> 16.sp
    }
    val wordLineHeight = when {
        word.germanWord.length > 22 -> 17.5.sp
        word.germanWord.length > 16 -> 19.sp
        else -> 21.sp
    }

    Sculpted3DCard(
        cornerRadius = 20.dp,
        lipDepth = 4.dp,
        onClick = onClick,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("word_card_${word.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thick vertical 3D semantic article color bar on the left edge
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(rawAccent)
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                WordVisual(
                    word = word,
                    isAutoFetching = isAutoFetching,
                    cornerRadius = 14.dp,
                    showTechnicalGrid = true,
                    modifier = Modifier.size(68.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ArticleBadge(
                            wordType = word.parsedType,
                            filled = true,
                            modifier = Modifier.padding(top = 1.dp)
                        )
                        Text(
                            text = word.germanWord,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = wordFontSize,
                                lineHeight = wordLineHeight
                            ),
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            softWrap = true,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (word.grammarForm.isNotBlank()) {
                        Text(
                            text = word.grammarForm,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = word.russianTranslation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StageMiniBadge(stage = word.parsedStage)
                        DifficultyBadge(difficulty = word.parsedDifficulty)
                        TermTagBadge(termTag = word.parsedTermTag)
                    }

                    if (word.workshopTerm.isNotBlank()) {
                        WorkshopTermBadge(workshopTerm = word.workshopTerm)
                    }

                    SrsLevelDots(
                        srsLevel = word.srsLevel,
                        accentColor = accent,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FavoriteStarButton(
                        isFavorite = word.isFavorite,
                        onClick = onToggleFavorite,
                        testTagName = "dict_star_${word.id}"
                    )
                    SpeakIconButton(
                        onClick = onSpeak,
                        accentColor = rawAccent,
                        testTagName = "dict_speak_${word.id}"
                    )
                }
            }
        }
    }
}
