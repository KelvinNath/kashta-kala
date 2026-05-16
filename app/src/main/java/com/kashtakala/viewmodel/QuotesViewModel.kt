package com.kashtakala.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kashtakala.database.QuoteEntity
import com.kashtakala.model.WoodType
import com.kashtakala.repository.QuoteRepository
import com.kashtakala.utils.EstimatorEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class QuotesViewModel(
    private val quoteRepository: QuoteRepository,
) : ViewModel() {

    val quotes = quoteRepository
        .observeQuotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList<QuoteEntity>())

    val editing = MutableStateFlow<QuoteEntity?>(null)

    fun beginEdit(entity: QuoteEntity) {
        editing.value = entity
    }

    fun dismissEdit() {
        editing.value = null
    }

    fun persistEdit(updated: QuoteEntity) {
        viewModelScope.launch {
            quoteRepository.update(updated)
            editing.value = null
        }
    }

    fun delete(entity: QuoteEntity) {
        viewModelScope.launch { quoteRepository.delete(entity) }
    }

    companion object {
        fun recomputeTotals(entity: QuoteEntity): QuoteEntity? {
            val type = WoodType.fromDisplay(entity.woodType)
            val res =
                EstimatorEngine.estimate(
                    entity.lengthCm,
                    entity.widthCm,
                    entity.heightCm,
                    type,
                ) ?: return null
            return entity.copy(
                areaSqCm = res.areaSqCm,
                volumeCc = res.volumeCc,
                woodRequiredCc = res.woodRequiredCc,
                materialCostInr = res.materialCostInr,
                laborCostInr = res.laborCostInr,
                totalInr = res.totalInr,
            )
        }
    }
}
