package com.kashtakala.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kashtakala.model.CarpenterProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPreferencesStore: DataStore<Preferences> by preferencesDataStore("kashta_user_prefs")

class UserPreferencesRepository(
    context: Context,
) {
    private val store = context.userPreferencesStore

    val darkTheme: Flow<Boolean> =
        store.data.map { prefs -> prefs[DARK_THEME] ?: false }

    val profile: Flow<CarpenterProfile> =
        store.data.map { prefs ->
            CarpenterProfile(
                fullName = prefs[NAME].orEmpty().ifBlank { "Master Craftsman" },
                shopName = prefs[SHOP].orEmpty().ifBlank { "Kashta Atelier" },
                phone = prefs[PHONE].orEmpty().ifBlank { "+91 90000 00000" },
                location = prefs[LOCATION].orEmpty().ifBlank { "Bengaluru, Karnataka" },
                yearsExperience = prefs[YEARS] ?: 12,
            )
        }

    suspend fun setDarkTheme(value: Boolean) {
        store.edit { it[DARK_THEME] = value }
    }

    suspend fun saveProfile(profile: CarpenterProfile) {
        store.edit { prefs ->
            prefs[NAME] = profile.fullName
            prefs[SHOP] = profile.shopName
            prefs[PHONE] = profile.phone
            prefs[LOCATION] = profile.location
            prefs[YEARS] = profile.yearsExperience
        }
    }

    private companion object {
        val DARK_THEME = booleanPreferencesKey("dark_theme")

        val NAME = stringPreferencesKey("carpenter_name")
        val SHOP = stringPreferencesKey("shop_name")
        val PHONE = stringPreferencesKey("phone")
        val LOCATION = stringPreferencesKey("location")
        val YEARS = intPreferencesKey("years_experience")
    }
}
