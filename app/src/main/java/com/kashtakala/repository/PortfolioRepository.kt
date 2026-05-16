package com.kashtakala.repository

import com.kashtakala.database.PortfolioDao
import com.kashtakala.database.PortfolioPhotoEntity
import com.kashtakala.database.PortfolioProjectEntity
import com.kashtakala.database.PortfolioWithPhotos
import kotlinx.coroutines.flow.Flow

class PortfolioRepository(
    private val portfolioDao: PortfolioDao,
) {
    fun observeProjects(): Flow<List<PortfolioWithPhotos>> =
        portfolioDao.observeProjectsWithPhotos()

    suspend fun addProject(
        project: PortfolioProjectEntity,
        photos: List<PortfolioPhotoEntity>,
    ) {
        portfolioDao.insertProjectWithPhotos(project, photos)
    }

    suspend fun delete(projectId: String) {
        portfolioDao.deleteProject(projectId)
    }
}
