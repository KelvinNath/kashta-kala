package com.kashtakala.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kashtakala.model.Furniture
import com.kashtakala.model.FurnitureCategory
import com.kashtakala.repository.FavoriteRepository
import com.kashtakala.repository.FurnitureRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CatalogUiState(
    val category: FurnitureCategory,
    val items: List<Furniture>,
    val favoriteIds: Set<String>,
)

class CatalogViewModel(
    private val furnitureRepository: FurnitureRepository,
    private val favoriteRepository: FavoriteRepository,
) : ViewModel() {

    private val category = MutableStateFlow(FurnitureCategory.ALL)

    val uiState = combine(
        category,
        favoriteRepository.favoriteIds,
    ) { cat, favs ->
        CatalogUiState(
            category = cat,
            items = furnitureRepository.byCategory(cat),
            favoriteIds = favs,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CatalogUiState(FurnitureCategory.ALL, emptyList(), emptySet()),
    )

    fun setCategory(c: FurnitureCategory) {
        category.value = c
    }

    fun toggleFavorite(id: String, shouldFavorite: Boolean) {
        viewModelScope.launch {
            favoriteRepository.toggleFavorite(id, shouldFavorite)
        }
    }
}
