package com.kashtakala

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kashtakala.navigation.KashtaSurfaceApp
import com.kashtakala.ui.theme.KashtaKalaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val app = application as KashtaKalaApplication
        val preferencesRepository = app.container.userPreferencesRepository
        setContent {
            val darkThemePreference by preferencesRepository.darkTheme.collectAsStateWithLifecycle(initialValue = false)
            KashtaKalaTheme(darkThemeOverride = darkThemePreference, dynamicColor = false) {
                KashtaSurfaceApp(
                    container = app.container,
                    isDarkPreference = darkThemePreference,
                )
            }
        }
    }
}
