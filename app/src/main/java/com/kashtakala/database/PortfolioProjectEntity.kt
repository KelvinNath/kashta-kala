package com.kashtakala.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "portfolio_projects")
data class PortfolioProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val customerNotes: String,
    val completedAtEpoch: Long,
)
