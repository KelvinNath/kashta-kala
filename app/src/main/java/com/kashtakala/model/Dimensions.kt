package com.kashtakala.model

data class Dimensions(
    val lengthCm: Float,
    val widthCm: Float,
    val heightCm: Float,
) {
    val areaSqCm: Float get() = lengthCm * widthCm
    val volumeCc: Float get() = lengthCm * widthCm * heightCm

    fun display(): String =
        "${lengthCm.toInt()} × ${widthCm.toInt()} × ${heightCm.toInt()} cm"
}
