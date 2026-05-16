package com.kashtakala.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kashtakala.database.QuoteEntity
import com.kashtakala.model.EstimatorResult
import com.kashtakala.model.WoodType
import com.kashtakala.repository.FurnitureRepository
import com.kashtakala.repository.QuoteRepository
import com.kashtakala.utils.EstimatorEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class EstimatorUiState(
    val lengthCm: String,
    val widthCm: String,
    val heightCm: String,
    val wood: WoodType,
    val result: EstimatorResult?,
    val fieldError: String?,
    val toast: String?,
    val prefillLabel: String?,
)

class EstimatorViewModel(
    private val quoteRepository: QuoteRepository,
    furnitureRepository: FurnitureRepository,
    initialFurnitureId: String?,
) : ViewModel() {

    private val length = MutableStateFlow("")
    private val width = MutableStateFlow("")
    private val height = MutableStateFlow("")
    private val wood = MutableStateFlow(WoodType.TEAK)
    private val fieldError = MutableStateFlow<String?>(null)
    private val toast = MutableStateFlow<String?>(null)
    private val prefillLabel =
        MutableStateFlow(
            initialFurnitureId?.let { id ->
                furnitureRepository.byId(id)?.let { fur -> "${fur.name} (${fur.category.displayName})" }
            },
        )

    init {
        val pre = initialFurnitureId?.let { furnitureRepository.byId(it) }
        if (pre != null) {
            length.value = pre.dimensions.lengthCm.toInt().toString()
            width.value = pre.dimensions.widthCm.toInt().toString()
            height.value = pre.dimensions.heightCm.toInt().toString()
        }
    }

    private data class DimsWood(
        val length: String,
        val width: String,
        val height: String,
        val wood: WoodType,
    )

    private val dimsAndWood =
        combine(length, width, height, wood) { l, w, h, tw ->
            DimsWood(length = l, width = w, height = h, wood = tw)
        }

    val uiState =
        combine(dimsAndWood, fieldError, toast, prefillLabel) { dw, fe, t, pl ->
            val lf = dw.length.toFloatOrNull()
            val wf = dw.width.toFloatOrNull()
            val hf = dw.height.toFloatOrNull()
            val result =
                when {
                    lf == null || wf == null || hf == null -> null
                    else -> EstimatorEngine.estimate(lf, wf, hf, dw.wood)
                }
            EstimatorUiState(
                dw.length,
                dw.width,
                dw.height,
                dw.wood,
                result,
                fe,
                t,
                pl,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EstimatorUiState("", "", "", WoodType.TEAK, null, null, null, null),
        )

    fun updateLength(v: String) {
        length.value = v.filter { it.isDigit() || it == '.' }
        fieldError.value = null
    }

    fun updateWidth(v: String) {
        width.value = v.filter { it.isDigit() || it == '.' }
        fieldError.value = null
    }

    fun updateHeight(v: String) {
        height.value = v.filter { it.isDigit() || it == '.' }
        fieldError.value = null
    }

    fun updateWood(wt: WoodType) {
        wood.value = wt
    }

    fun clearToast() {
        toast.update { null }
    }

    fun attemptSaveQuote(customerName: String, furnitureLabel: String) {
        val st = uiState.value
        val l = st.lengthCm.toFloatOrNull()
        val w = st.widthCm.toFloatOrNull()
        val h = st.heightCm.toFloatOrNull()
        if (customerName.isBlank()) {
            fieldError.value = "Add a customer name to save this workshop quote."
            return
        }
        if (l == null || w == null || h == null) {
            fieldError.value = "Enter valid numeric dimensions in centimeters."
            return
        }
        val res = EstimatorEngine.estimate(l, w, h, st.wood)
        if (res == null) {
            fieldError.value = "Measurements must be greater than zero."
            return
        }
        viewModelScope.launch {
            val entity =
                QuoteEntity(
                    id = UUID.randomUUID().toString(),
                    customerName = customerName.trim(),
                    furnitureLabel = furnitureLabel.ifBlank { "Custom joinery" },
                    lengthCm = l,
                    widthCm = w,
                    heightCm = h,
                    woodType = st.wood.displayName,
                    areaSqCm = res.areaSqCm,
                    volumeCc = res.volumeCc,
                    woodRequiredCc = res.woodRequiredCc,
                    materialCostInr = res.materialCostInr,
                    laborCostInr = res.laborCostInr,
                    totalInr = res.totalInr,
                    createdAtEpoch = System.currentTimeMillis(),
                )
            quoteRepository.upsert(entity)
            toast.value = "Quote saved to your workshop ledger."
        }
    }
}
