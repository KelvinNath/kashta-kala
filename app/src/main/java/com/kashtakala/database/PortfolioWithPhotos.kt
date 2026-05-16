package com.kashtakala.database

import androidx.room.Embedded
import androidx.room.Relation

data class PortfolioWithPhotos(
    @Embedded val project: PortfolioProjectEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "projectId",
    )
    val photos: List<PortfolioPhotoEntity>,
)
