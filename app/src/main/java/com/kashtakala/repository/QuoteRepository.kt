package com.kashtakala.repository

import com.kashtakala.database.QuoteDao
import com.kashtakala.database.QuoteEntity
import kotlinx.coroutines.flow.Flow

class QuoteRepository(
    private val quoteDao: QuoteDao,
) {
    fun observeQuotes(): Flow<List<QuoteEntity>> = quoteDao.observeQuotes()

    suspend fun upsert(entity: QuoteEntity) = quoteDao.insert(entity)

    suspend fun update(entity: QuoteEntity) = quoteDao.update(entity)

    suspend fun delete(entity: QuoteEntity) = quoteDao.delete(entity)
}
