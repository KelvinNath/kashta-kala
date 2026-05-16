package com.kashtakala.utils

import com.kashtakala.model.EstimatorResult
import com.kashtakala.model.WoodType
import kotlin.math.sqrt

object EstimatorEngine {
    /** Material + fabricated labor heuristic for workshop pricing demos. */
    fun estimate(
        lengthCm: Float,
        widthCm: Float,
        heightCm: Float,
        woodType: WoodType,
    ): EstimatorResult? {
        if (lengthCm <= 0f || widthCm <= 0f || heightCm <= 0f) return null
        val volume = lengthCm * widthCm * heightCm
        val area = lengthCm * widthCm
        val woodRequired = volume * woodType.wastageFactor
        val materialCost = woodRequired * woodType.costPerCc + area * 0.35f
        val laborHoursEstimate = sqrt(volume / 450_000f) * 56f // scales gently with complexity
        val laborCost = 420f + laborHoursEstimate * 185f // base bench fee + artisan hours
        val total = materialCost + laborCost
        return EstimatorResult(
            areaSqCm = area,
            volumeCc = volume,
            woodRequiredCc = woodRequired,
            materialCostInr = materialCost,
            laborCostInr = laborCost,
            totalInr = total,
        )
    }
}
