package com.kashtakala.model

data class Furniture(
    val id: String,
    val name: String,
    val category: FurnitureCategory,
    val priceInr: Int,
    val imageUrls: List<String>,
    val dimensions: Dimensions,
    val woodType: String,
    val description: String,
    val materialSummary: String,
    val isFeatured: Boolean = false,
)
