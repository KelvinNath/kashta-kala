package com.kashtakala.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.kashtakala.viewmodel.CatalogViewModel
import com.kashtakala.viewmodel.DetailViewModel
import com.kashtakala.viewmodel.EstimatorViewModel
import com.kashtakala.viewmodel.HomeViewModel
import com.kashtakala.viewmodel.PortfolioViewModel
import com.kashtakala.viewmodel.ProfileViewModel
import com.kashtakala.viewmodel.QuotesViewModel

class AppViewModelFactory(
    private val container: AppContainer,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val c = container
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(c.furnitureRepository, c.favoriteRepository) as T

            modelClass.isAssignableFrom(CatalogViewModel::class.java) ->
                CatalogViewModel(c.furnitureRepository, c.favoriteRepository) as T

            modelClass.isAssignableFrom(QuotesViewModel::class.java) ->
                QuotesViewModel(c.quoteRepository) as T

            modelClass.isAssignableFrom(PortfolioViewModel::class.java) ->
                PortfolioViewModel(c.portfolioRepository) as T

            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(c.userPreferencesRepository) as T

            else -> throw IllegalArgumentException("Unknown VM ${modelClass.name}")
        }
    }
}

fun detailViewModelFactory(
    furnitureId: String,
    container: AppContainer,
) = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(DetailViewModel::class.java))
        return DetailViewModel(
            furnitureId = furnitureId,
            furnitureRepository = container.furnitureRepository,
            favorites = container.favoriteRepository,
        ) as T
    }
}

fun estimatorViewModelFactory(
    prefillFurnitureId: String?,
    container: AppContainer,
) = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(EstimatorViewModel::class.java))
        return EstimatorViewModel(
            quoteRepository = container.quoteRepository,
            furnitureRepository = container.furnitureRepository,
            initialFurnitureId = prefillFurnitureId?.takeUnless { it == "none" },
        ) as T
    }
}
