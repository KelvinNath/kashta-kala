package com.kashtakala.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kashtakala.model.CarpenterProfile
import com.kashtakala.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val preferences: UserPreferencesRepository,
) : ViewModel() {

    val profile = preferences.profile.stateIn(viewModelScope, SharingStarted.Eagerly, CarpenterProfile("", "", "", "", 0))
    val darkTheme = preferences.darkTheme.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun persist(profile: CarpenterProfile) {
        viewModelScope.launch { preferences.saveProfile(profile) }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { preferences.setDarkTheme(enabled) }
    }
}
