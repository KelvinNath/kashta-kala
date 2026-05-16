package com.kashtakala.repository

import com.kashtakala.database.FavoriteDao
import com.kashtakala.database.FavoriteDesignEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoriteRepository(
    private val favoriteDao: FavoriteDao,
) {
    val favoriteIds: Flow<Set<String>> =
        favoriteDao.observeFavoriteIds().map { rows -> rows.toSet() }

    fun isFavoriteFlow(id: String): Flow<Boolean> =
        favoriteDao.observeFavoriteCount(id).map { count -> count > 0 }

    suspend fun toggleFavorite(id: String, shouldFavorite: Boolean) {
        if (shouldFavorite) {
            favoriteDao.upsertFavorite(FavoriteDesignEntity(furnitureId = id))
        } else {
            favoriteDao.deleteFavorite(id)
        }
    }
}
