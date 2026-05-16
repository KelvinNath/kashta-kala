package com.kashtakala.ui.screens.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kashtakala.di.AppViewModelFactory
import com.kashtakala.di.LocalAppContainer
import com.kashtakala.model.FurnitureCategory
import com.kashtakala.ui.components.AnimatedFavoriteButton
import com.kashtakala.ui.components.FurnitureImage
import com.kashtakala.utils.catalogColumnCount
import com.kashtakala.utils.formatInr
import com.kashtakala.utils.kashtaWindowSizeClass
import com.kashtakala.viewmodel.CatalogViewModel

@Composable
fun CatalogRoute(
    initialCategory: FurnitureCategory?,
    onOpenDesign: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CatalogViewModel = viewModel(factory = AppViewModelFactory(LocalAppContainer.current)),
) {
    LaunchedEffect(initialCategory) {
        if (initialCategory != null && initialCategory != FurnitureCategory.ALL) {
            viewModel.setCategory(initialCategory)
        }
    }
    CatalogScreen(onOpenDesign = onOpenDesign, modifier = modifier, viewModel = viewModel)
}

@Composable
fun CatalogScreen(
    onOpenDesign: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CatalogViewModel = viewModel(factory = AppViewModelFactory(LocalAppContainer.current)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val windowClasses = kashtaWindowSizeClass()
    Surface(color = MaterialTheme.colorScheme.background, modifier = modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Text(
                text = "Design catalogue",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            )
            val filters =
                listOf(
                    FurnitureCategory.ALL,
                    FurnitureCategory.SOFA,
                    FurnitureCategory.BED,
                    FurnitureCategory.CHAIR,
                    FurnitureCategory.TABLE,
                    FurnitureCategory.CABINET,
                    FurnitureCategory.WARDROBE,
                )
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(filters, key = { it.name }) { cat ->
                    val selected = cat == state.category
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setCategory(cat) },
                        label = { Text(cat.displayName) },
                        colors =
                            FilterChipDefaults.filterChipColors().copy(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            ),
                        border = null,
                    )
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(catalogColumnCount(windowClasses.widthSizeClass)),
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .padding(horizontal = 12.dp),
                contentPadding =
                    PaddingValues(bottom = 120.dp, top = 4.dp, start = 10.dp, end = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(items = state.items, key = { it.id }) { furniture ->
                    val fav = furniture.id in state.favoriteIds
                    Card(
                        onClick = { onOpenDesign(furniture.id) },
                        shape = RoundedCornerShape(26.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                    ) {
                        Box {
                            FurnitureImage(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.94f),
                                url = furniture.imageUrls.first(),
                                cornerRadiusDp = 0f,
                            )
                            AnimatedFavoriteButton(
                                modifier =
                                    Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(12.dp),
                                isFavorite = fav,
                                onClick = {
                                    viewModel.toggleFavorite(furniture.id, !fav)
                                },
                            )
                        }
                        Column(Modifier.padding(14.dp)) {
                            Text(text = furniture.name, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = formatInr(furniture.priceInr.toFloat()),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}
