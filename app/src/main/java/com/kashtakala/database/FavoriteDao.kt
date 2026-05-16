package com.kashtakala.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT furnitureId FROM favorite_designs")
    fun observeFavoriteIds(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM favorite_designs WHERE furnitureId = :id")
    fun observeFavoriteCount(id: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(entity: FavoriteDesignEntity)

    @Query("DELETE FROM favorite_designs WHERE furnitureId = :id")
    suspend fun deleteFavorite(id: String)
}
