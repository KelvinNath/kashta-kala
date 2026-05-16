package com.kashtakala.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_designs")
data class FavoriteDesignEntity(
    @PrimaryKey val furnitureId: String,
    val addedAtEpoch: Long = System.currentTimeMillis(),
)
