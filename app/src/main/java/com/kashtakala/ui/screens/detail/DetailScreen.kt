package com.kashtakala.ui.screens.detail

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kashtakala.di.LocalAppContainer
import com.kashtakala.di.detailViewModelFactory
import com.kashtakala.ui.components.FurnitureImage
import com.kashtakala.utils.formatInr
import com.kashtakala.viewmodel.DetailUiState
import com.kashtakala.viewmodel.DetailViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DetailRoute(
    furnitureId: String,
    onBack: () -> Unit,
    onGenerateQuote: () -> Unit,
) {
    val container = LocalAppContainer.current
    val vm: DetailViewModel =
        viewModel(
            key = furnitureId,
            factory = detailViewModelFactory(furnitureId, container),
        )
    val state by vm.uiState.collectAsStateWithLifecycle()
    FurnitureDetailScreen(
        state = state,
        onBack = onBack,
        onGenerateQuote = onGenerateQuote,
        onToggleFavorite = { vm.toggleFavorite() },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FurnitureDetailScreen(
    state: DetailUiState,
    onBack: () -> Unit,
    onGenerateQuote: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val fur = state.furniture
    if (fur == null) {
        MissingDetail(onBack = onBack)
        return
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 110.dp),
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                FilledTonalButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (state.favorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                    Text(if (state.favorite) "Saved" else "Save to favourites")
                }
            }

            val pager = rememberPagerState(pageCount = { fur.imageUrls.size })
            HorizontalPager(
                modifier = Modifier.padding(top = 6.dp),
                state = pager,
                contentPadding = PaddingValues(horizontal = 16.dp),
                pageSpacing = 16.dp,
            ) { page ->
                FurnitureImage(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(336.dp)
                            .shadow(20.dp, RoundedCornerShape(28.dp)),
                    url = fur.imageUrls[page],
                    cornerRadiusDp = 26f,
                )
            }
        }

        item {
            Column(Modifier.padding(horizontal = 22.dp)) {
                Text(text = fur.name, style = MaterialTheme.typography.headlineSmall)
                Text(
                    fur.category.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 6.dp),
                )
                Text(
                    formatInr(fur.priceInr.toFloat()),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 14.dp),
                )
            }
        }

        item {
            OutlinedCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.padding(horizontal = 16.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Text("Workshop dossier", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    LabelLine(title = "Wood type / finish", value = fur.woodType)
                    LabelLine(title = "Dimensions", value = fur.dimensions.display())
                    LabelLine(title = "Material estimation", value = fur.materialSummary)
                    Text(text = fur.description, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 12.dp))
                }
            }
        }

        item {
            Button(onClick = onGenerateQuote, modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth().height(54.dp)) {
                Text("Generate quote")
            }
        }
    }
}

@Composable
private fun LabelLine(title: String, value: String) {
    Column(Modifier.padding(vertical = 8.dp)) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f))
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun MissingDetail(onBack: () -> Unit) {
    Column(Modifier.padding(24.dp).fillMaxSize()) {
        Text("Design unavailable offline", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onBack) { Text("Back") }
    }
}
