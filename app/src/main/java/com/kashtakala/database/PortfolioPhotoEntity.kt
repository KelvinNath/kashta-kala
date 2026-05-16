package com.kashtakala.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "portfolio_photos",
    foreignKeys = [
        ForeignKey(
            entity = PortfolioProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["projectId"])],
)
data class PortfolioPhotoEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val uriStr: String,
    val sortIndex: Int,
)
