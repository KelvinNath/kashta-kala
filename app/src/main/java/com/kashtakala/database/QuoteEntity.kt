package com.kashtakala.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey val id: String,
    val customerName: String,
    val furnitureLabel: String,
    val lengthCm: Float,
    val widthCm: Float,
    val heightCm: Float,
    val woodType: String,
    val areaSqCm: Float,
    val volumeCc: Float,
    val woodRequiredCc: Float,
    val materialCostInr: Float,
    val laborCostInr: Float,
    val totalInr: Float,
    val createdAtEpoch: Long,
)
