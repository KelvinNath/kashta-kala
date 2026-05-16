package com.kashtakala.di

import android.content.Context
import com.kashtakala.data.DummyFurnitureData
import com.kashtakala.database.KashtaDatabase
import com.kashtakala.repository.FavoriteRepository
import com.kashtakala.repository.FurnitureRepository
import com.kashtakala.repository.PortfolioRepository
import com.kashtakala.repository.QuoteRepository
import com.kashtakala.repository.UserPreferencesRepository

class AppContainer(
    context: Context,
) {
    private val db: KashtaDatabase = KashtaDatabase.build(context)

    val furnitureRepository: FurnitureRepository =
        FurnitureRepository(DummyFurnitureData.designs)

    val favoriteRepository: FavoriteRepository =
        FavoriteRepository(db.favoriteDao())

    val quoteRepository: QuoteRepository =
        QuoteRepository(db.quoteDao())

    val portfolioRepository: PortfolioRepository =
        PortfolioRepository(db.portfolioDao())

    val userPreferencesRepository: UserPreferencesRepository =
        UserPreferencesRepository(context)
}
