package com.kashtakala.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QuoteDao {
    @Query("SELECT * FROM quotes ORDER BY createdAtEpoch DESC")
    fun observeQuotes(): Flow<List<QuoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: QuoteEntity)

    @Update
    suspend fun update(entity: QuoteEntity)

    @Delete
    suspend fun delete(entity: QuoteEntity)
}
