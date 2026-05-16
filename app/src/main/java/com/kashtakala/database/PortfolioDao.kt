package com.kashtakala.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PortfolioDao {
    @Transaction
    @Query("SELECT * FROM portfolio_projects ORDER BY completedAtEpoch DESC")
    fun observeProjectsWithPhotos(): Flow<List<PortfolioWithPhotos>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: PortfolioProjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhotos(photos: List<PortfolioPhotoEntity>)

    @Transaction
    suspend fun insertProjectWithPhotos(
        project: PortfolioProjectEntity,
        photos: List<PortfolioPhotoEntity>,
    ) {
        insertProject(project)
        insertPhotos(photos)
    }

    @Query("DELETE FROM portfolio_projects WHERE id = :projectId")
    suspend fun deleteProject(projectId: String)
}
