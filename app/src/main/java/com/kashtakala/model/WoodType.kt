package com.kashtakala.model

/**
 * Estimated material costing model (demo values tuned for illustrative quotes).
 *
 * costPerCc: ₹ per cubic cm of finished lumber (includes typical market variance).
 * wastageFactor: extra multiplier for offcuts, joinery, and sanding loss.
 */
enum class WoodType(
    val displayName: String,
    val costPerCc: Float,
    val wastageFactor: Float,
) {
    TEAK("Teak", 0.018f, 1.28f),
    PLYWOOD("Plywood", 0.006f, 1.18f),
    MDF("MDF", 0.004f, 1.12f),
    OAK("Oak", 0.011f, 1.22f),
    ROSEWOOD("Rosewood", 0.021f, 1.30f),
    ;

    companion object {
        fun fromDisplay(name: String): WoodType =
            entries.firstOrNull { it.displayName.equals(name, ignoreCase = true) } ?: TEAK
    }
}
