package com.kashtakala.model

data class EstimatorResult(
    val areaSqCm: Float,
    val volumeCc: Float,
    val woodRequiredCc: Float,
    val materialCostInr: Float,
    val laborCostInr: Float,
    val totalInr: Float,
)
