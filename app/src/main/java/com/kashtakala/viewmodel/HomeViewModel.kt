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

data class HomeUiState(
    val query: String,
    val category: FurnitureCategory,
    val promotedFeatured: List<Furniture>,
    val feedVisible: List<Furniture>,
    val favoriteIds: Set<String>,
)

class HomeViewModel(
    private val furnitureRepository: FurnitureRepository,
    private val favoriteRepository: FavoriteRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val categoryFilter = MutableStateFlow(FurnitureCategory.ALL)

    val uiState = combine(
        query,
        categoryFilter,
        favoriteRepository.favoriteIds,
    ) { q, cat, favorites ->
        val searchable = furnitureRepository.search(q).let { list ->
            when (cat) {
                FurnitureCategory.ALL -> list
                else -> list.filter { it.category == cat }
            }
        }
        HomeUiState(
            query = q,
            category = cat,
            promotedFeatured = furnitureRepository.featured().take(5),
            feedVisible = searchable,
            favoriteIds = favorites,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState("", FurnitureCategory.ALL, emptyList(), emptyList(), emptySet()),
    )

    fun onQueryChanged(value: String) {
        query.value = value
    }

    fun selectCategoryChip(category: FurnitureCategory) {
        categoryFilter.value = category
    }

    fun toggleFavorite(id: String, shouldFavorite: Boolean) {
        viewModelScope.launch {
            favoriteRepository.toggleFavorite(id, shouldFavorite)
        }
    }
}
