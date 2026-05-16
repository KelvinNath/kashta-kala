package com.kashtakala.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kashtakala.database.PortfolioPhotoEntity
import com.kashtakala.database.PortfolioProjectEntity
import com.kashtakala.database.PortfolioWithPhotos
import com.kashtakala.repository.PortfolioRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class PortfolioViewModel(
    private val portfolioRepository: PortfolioRepository,
) : ViewModel() {

    val projects = portfolioRepository
        .observeProjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList<PortfolioWithPhotos>())

    fun addProject(
        title: String,
        notes: String,
        completedAtEpoch: Long,
        photoUris: List<String>,
    ) {
        if (photoUris.isEmpty() || title.isBlank()) return
        viewModelScope.launch {
            val id = UUID.randomUUID().toString()
            val proj =
                PortfolioProjectEntity(
                    id = id,
                    title = title.trim(),
                    customerNotes = notes.trim(),
                    completedAtEpoch = completedAtEpoch,
                )
            val photos =
                photoUris.mapIndexed { index, uri ->
                    PortfolioPhotoEntity(
                        id = UUID.randomUUID().toString(),
                        projectId = id,
                        uriStr = uri,
                        sortIndex = index,
                    )
                }
            portfolioRepository.addProject(proj, photos)
        }
    }

    fun delete(projectId: String) {
        viewModelScope.launch { portfolioRepository.delete(projectId) }
    }
}
