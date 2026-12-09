package com.example.ui.components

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ImageSearch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.R
import com.example.data.ai.AiImagePickerRerankResult
import com.example.data.ai.AiResult
import com.example.data.remote.WebPhotoCandidate
import com.example.data.remote.WebPhotoSearchResult
import com.example.data.remote.WerbeImageLoaderFactory
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ArticleDasGreen
import kotlinx.coroutines.launch

@Composable
fun WebPhotoPickerDialog(
    initialQuery: String,
    onSearch: suspend (String) -> WebPhotoSearchResult,
    onPhotoSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    onAiRerank: (suspend (List<WebPhotoCandidate>) -> AiResult<AiImagePickerRerankResult>)? = null,
    onOpenAiSettings: (() -> Unit)? = null,
    onSwitchToFastLiteModel: (() -> Unit)? = null,
    onDownloadNano: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val imageLoader = remember(context) { WerbeImageLoaderFactory.getImageLoader(context) }
    val scope = rememberCoroutineScope()
    val aiAccent = Color(0xFF7C4DFF)

    var query by remember(initialQuery) { mutableStateOf(initialQuery) }
    var isLoading by remember { mutableStateOf(false) }
    var isNetworkError by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf<List<WebPhotoCandidate>>(emptyList()) }
    var hasSearched by remember { mutableStateOf(false) }

    var isAiReranking by remember { mutableStateOf(false) }
    var aiRerankResult by remember { mutableStateOf<AiImagePickerRerankResult?>(null) }
    var aiRerankError by remember { mutableStateOf<AiResult.Error?>(null) }

    fun runSearch(searchTerm: String) {
        val trimmed = searchTerm.trim()
        if (trimmed.isEmpty()) return
        scope.launch {
            isLoading = true
            isNetworkError = false
            aiRerankResult = null
            aiRerankError = null
            when (val res = onSearch(trimmed)) {
                is WebPhotoSearchResult.Success -> {
                    results = res.items
                    isNetworkError = false
                }
                WebPhotoSearchResult.NetworkError -> {
                    results = emptyList()
                    isNetworkError = true
                }
            }
            hasSearched = true
            isLoading = false
        }
    }

    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) {
            runSearch(initialQuery)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ImageSearch,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = stringResource(R.string.web_picker_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("web_picker_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_cancel)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.web_picker_search_hint),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { runSearch(query) }),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("web_picker_search_input")
                    )
                    Button(
                        onClick = { runSearch(query) },
                        enabled = query.isNotBlank() && !isLoading,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                        modifier = Modifier.testTag("web_picker_search_button")
                    ) {
                        Text(text = stringResource(R.string.web_picker_search_button))
                    }
                }

                // AI Rerank action button when candidates are loaded
                if (onAiRerank != null && results.isNotEmpty() && !isLoading) {
                    FilledTonalButton(
                        onClick = {
                            scope.launch {
                                isAiReranking = true
                                aiRerankError = null
                                aiRerankResult = null
                                when (val res = onAiRerank(results.take(6))) {
                                    is AiResult.Success -> {
                                        aiRerankResult = res.data
                                    }
                                    is AiResult.Error -> {
                                        aiRerankError = res
                                    }
                                }
                                isAiReranking = false
                            }
                        },
                        enabled = !isAiReranking,
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = aiAccent.copy(alpha = 0.16f),
                            contentColor = aiAccent
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("web_picker_ai_rerank_button")
                    ) {
                        if (isAiReranking) {
                            CircularProgressIndicator(
                                strokeWidth = 2.2.dp,
                                color = aiAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ИИ оценивает кандидатов...",
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "✨ Найти лучшее через ИИ",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // AI Rerank Outcome Banner (Winner explanation OR Suggested Query retry)
                AnimatedVisibility(visible = aiRerankResult != null) {
                    aiRerankResult?.let { picked ->
                        val winnerUrl = picked.bestUrl
                        if (picked.bestCandidateIndex != null && !winnerUrl.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ArticleDasGreen.copy(alpha = 0.13f),
                                border = BorderStroke(1.3.dp, ArticleDasGreen.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("web_picker_ai_winner_banner")
                            ) {
                                Column(
                                    modifier = Modifier.padding(11.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = ArticleDasGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "✨ Выбор ИИ (#${picked.bestCandidateIndex + 1})",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = ArticleDasGreen
                                            )
                                        }
                                        AiSourceBadge(source = picked.source)
                                    }
                                    if (picked.reasonRu.isNotBlank()) {
                                        Text(
                                            text = picked.reasonRu,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Button(
                                        onClick = { onPhotoSelected(winnerUrl) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ArticleDasGreen,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("web_picker_apply_ai_winner")
                                    ) {
                                        Text(
                                            text = "Выбрать это фото",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = AmberWarning.copy(alpha = 0.13f),
                                border = BorderStroke(1.2.dp, AmberWarning.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("web_picker_ai_no_match_banner")
                            ) {
                                Column(
                                    modifier = Modifier.padding(11.dp),
                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Точного совпадения среди фото нет",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        AiSourceBadge(source = picked.source)
                                    }
                                    if (picked.reasonRu.isNotBlank()) {
                                        Text(
                                            text = picked.reasonRu,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (picked.suggestedQuery.isNotBlank()) {
                                        FilledTonalButton(
                                            onClick = {
                                                query = picked.suggestedQuery
                                                runSearch(picked.suggestedQuery)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("web_picker_apply_suggested_query")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Search,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Искать: «${picked.suggestedQuery}»",
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // AI Error Banner inside Picker
                aiRerankError?.let { err ->
                    AiErrorBanner(
                        error = err,
                        onOpenAiSettings = onOpenAiSettings?.let { openSettings ->
                            {
                                onDismiss()
                                openSettings()
                            }
                        },
                        onSwitchToFastLiteModel = onSwitchToFastLiteModel?.let { switchLite ->
                            {
                                switchLite()
                                aiRerankError = null
                            }
                        },
                        onDownloadNano = onDownloadNano?.let { dlNano ->
                            {
                                dlNano()
                                aiRerankError = null
                            }
                        }
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 220.dp, max = 380.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isLoading -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator()
                                Text(
                                    text = "Ищем фото в Wikimedia Commons…",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        isNetworkError -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = stringResource(R.string.web_picker_offline),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        hasSearched && results.isEmpty() -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ImageSearch,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = stringResource(R.string.web_picker_empty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        else -> {
                            val winnerIndex = aiRerankResult?.bestCandidateIndex
                            val winnerReason = aiRerankResult?.reasonRu.orEmpty()

                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                itemsIndexed(results, key = { _, item -> item.thumbnailUrl }) { idx, candidate ->
                                    val isAiWinner = winnerIndex == idx
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(
                                            width = if (isAiWinner) 2.5.dp else 1.dp,
                                            color = if (isAiWinner) ArticleDasGreen
                                            else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        color = if (isAiWinner) ArticleDasGreen.copy(alpha = 0.12f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable {
                                                onPhotoSelected(candidate.thumbnailUrl)
                                            }
                                            .testTag(if (isAiWinner) "web_photo_ai_winner" else "web_photo_candidate")
                                    ) {
                                        Column {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(1.25f)
                                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                SubcomposeAsyncImage(
                                                    model = ImageRequest.Builder(context)
                                                        .data(candidate.thumbnailUrl)
                                                        .diskCachePolicy(CachePolicy.ENABLED)
                                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                                        .crossfade(true)
                                                        .build(),
                                                    imageLoader = imageLoader,
                                                    contentDescription = candidate.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize(),
                                                    loading = {
                                                        CircularProgressIndicator(
                                                            modifier = Modifier.size(22.dp),
                                                            strokeWidth = 2.5.dp
                                                        )
                                                    },
                                                    error = {
                                                        Icon(
                                                            imageVector = Icons.Rounded.BrokenImage,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                )

                                                if (isAiWinner) {
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = ArticleDasGreen,
                                                        modifier = Modifier
                                                            .align(Alignment.TopStart)
                                                            .padding(6.dp)
                                                    ) {
                                                        Text(
                                                            text = "✨ Выбор ИИ",
                                                            color = Color.White,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = if (isAiWinner && winnerReason.isNotBlank()) {
                                                    winnerReason
                                                } else {
                                                    candidate.title.substringBeforeLast('.')
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = if (isAiWinner) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isAiWinner) ArticleDasGreen
                                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = if (isAiWinner) 2 else 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
