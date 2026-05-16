package com.kashtakala.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kashtakala.model.Furniture
import com.kashtakala.repository.FavoriteRepository
import com.kashtakala.repository.FurnitureRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailUiState(
    val furniture: Furniture?,
    val favorite: Boolean,
)

class DetailViewModel(
    private val furnitureId: String,
    private val furnitureRepository: FurnitureRepository,
    private val favorites: FavoriteRepository,
) : ViewModel() {

    val uiState = combine(
        favorites.isFavoriteFlow(furnitureId),
        kotlinx.coroutines.flow.flowOf(furnitureRepository.byId(furnitureId)),
    ) { isFavorite, item ->
        DetailUiState(item, isFavorite)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DetailUiState(null, false),
    )

    fun toggleFavorite() {
        val current = uiState.value.favorite
        viewModelScope.launch {
            favorites.toggleFavorite(furnitureId, !current)
        }
    }
}
