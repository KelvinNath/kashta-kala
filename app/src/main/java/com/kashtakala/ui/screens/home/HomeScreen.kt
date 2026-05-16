package com.kashtakala.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kashtakala.di.AppViewModelFactory
import com.kashtakala.di.LocalAppContainer
import com.kashtakala.model.FurnitureCategory
import com.kashtakala.ui.components.FurnitureShowcaseCard
import com.kashtakala.utils.formatInr
import com.kashtakala.viewmodel.HomeUiState
import com.kashtakala.viewmodel.HomeViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeRoute(
    onOpenCatalog: (FurnitureCategory) -> Unit,
    onOpenDesign: (String) -> Unit,
    onNavigateEstimator: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelFactory(LocalAppContainer.current)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        onQueryChanged = viewModel::onQueryChanged,
        onBrowseCategory = viewModel::selectCategoryChip,
        onOpenCatalog = onOpenCatalog,
        onOpenDesign = onOpenDesign,
        onNavigateEstimator = onNavigateEstimator,
        onToggleFavorite = viewModel::toggleFavorite,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onQueryChanged: (String) -> Unit,
    onBrowseCategory: (FurnitureCategory) -> Unit,
    onOpenCatalog: (FurnitureCategory) -> Unit,
    onOpenDesign: (String) -> Unit,
    onNavigateEstimator: () -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
) {
    val featured = state.promotedFeatured
    val pagerState = rememberPagerState(pageCount = { maxOf(featured.size, 1) })
    val chips =
        listOf(
            FurnitureCategory.SOFA,
            FurnitureCategory.BED,
            FurnitureCategory.CHAIR,
            FurnitureCategory.TABLE,
            FurnitureCategory.CABINET,
            FurnitureCategory.WARDROBE,
        )

    Surface(color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Curated for your workshop",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = "Catalogue premium furniture, estimate timber, and send quotes from one studio-grade surface.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }

            item {
                TextField(
                    value = state.query,
                    onValueChange = onQueryChanged,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp)),
                    placeholder = { Text("Search silhouettes, materials, rooms") },
                    shape = RoundedCornerShape(22.dp),
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    colors =
                        TextFieldDefaults.colors(
                            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                        ),
                    singleLine = true,
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        AssistChip(
                            onClick = { onOpenCatalog(FurnitureCategory.ALL) },
                            label = { Text("Explore all") },
                            colors =
                                AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                ),
                        )
                    }
                    items(chips, key = { it.name }) { chip ->
                        val active = chip == state.category
                        AssistChip(
                            onClick = { onBrowseCategory(chip) },
                            label = { Text(chip.displayName) },
                            colors =
                                AssistChipDefaults.assistChipColors(
                                    containerColor =
                                        if (active) {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        },
                                ),
                        )
                    }
                }
            }

            item {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(text = "Featured drops", style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = onNavigateEstimator) {
                            Text("Open estimator")
                        }
                    }

                    HorizontalPager(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                        state = pagerState,
                        pageSpacing = 16.dp,
                        contentPadding = PaddingValues(end = 8.dp),
                    ) { index ->
                        if (featured.isEmpty()) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(260.dp),
                            )
                            return@HorizontalPager
                        }
                        val item = featured[index]
                        val fav = item.id in state.favoriteIds
                        FurnitureShowcaseCard(
                            title = item.name,
                            subtitle = item.category.displayName,
                            heroImageUrl = item.imageUrls.first(),
                            priceLabel = formatInr(item.priceInr.toFloat()),
                            isFavorite = fav,
                            heightDp = 320f,
                            onClick = { onOpenDesign(item.id) },
                            onFavoriteToggle = { onToggleFavorite(item.id, !fav) },
                        )
                    }
                    AnimatedVisibility(visible = featured.isNotEmpty()) {
                        IndicatorRow(total = pagerState.pageCount, current = pagerState.currentPage)
                    }
                }
            }

            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Design discoveries", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = { onOpenCatalog(FurnitureCategory.ALL) }) {
                        Text("Full catalogue")
                    }
                }
            }

            items(state.feedVisible, key = { it.id }) { item ->
                val fav = item.id in state.favoriteIds
                FurnitureShowcaseCard(
                    title = item.name,
                    subtitle = item.category.displayName,
                    heroImageUrl = item.imageUrls.first(),
                    priceLabel = formatInr(item.priceInr.toFloat()),
                    isFavorite = fav,
                    heightDp = 280f,
                    onClick = { onOpenDesign(item.id) },
                    onFavoriteToggle = { onToggleFavorite(item.id, !fav) },
                )
            }
        }
    }
}

@Composable
private fun IndicatorRow(
    total: Int,
    current: Int,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.padding(top = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        itemsIndexed(List(total) { it }) { index, _ ->
            val active = index == current
            Box(
                Modifier
                    .padding(vertical = 4.dp)
                    .size(if (active) 10.dp else 6.dp)
                    .clip(CircleShape)
                    .background(
                        if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    ),
            )
        }
    }
}
