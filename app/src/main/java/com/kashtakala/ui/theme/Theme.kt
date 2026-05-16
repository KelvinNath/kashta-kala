package com.kashtakala.ui.theme

import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private tailrec fun Context.findActivity(): ComponentActivity? =
    when (this) {
        is ComponentActivity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

private val LightColors = lightColorScheme(
    primary = KashtaBrown,
    onPrimary = KashtaCream,
    secondary = KashtaWood,
    onSecondary = KashtaInk,
    tertiary = KashtaGold,
    onTertiary = KashtaInk,
    background = KashtaCream,
    onBackground = KashtaInk,
    surface = Color(0xFFFFFBF6),
    onSurface = KashtaInk,
    surfaceVariant = KashtaWood.copy(alpha = 0.35f),
    onSurfaceVariant = KashtaBrown,
    outline = KashtaWood.copy(alpha = 0.9f),
    primaryContainer = KashtaBrown.copy(alpha = 0.12f),
    secondaryContainer = KashtaWood.copy(alpha = 0.4f),
    surfaceTint = KashtaGold,
)

private val DarkColors = darkColorScheme(
    primary = KashtaWood,
    onPrimary = KashtaInk,
    secondary = KashtaBrown.copy(alpha = 0.92f),
    onSecondary = KashtaCream,
    tertiary = KashtaGold,
    onTertiary = KashtaInk,
    background = Color(0xFF1A1512),
    onBackground = KashtaCream,
    surface = Color(0xFF231C18),
    onSurface = KashtaCream,
    surfaceVariant = Color(0xFF2E241F),
    onSurfaceVariant = KashtaWood,
    outline = KashtaGold.copy(alpha = 0.55f),
    primaryContainer = Color(0xFF3B2B25),
    secondaryContainer = Color(0xFF49352C),
)

@Composable
fun KashtaKalaTheme(
    darkThemeOverride: Boolean? = null,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val useDark = darkThemeOverride ?: isSystemInDarkTheme()
    val ctx = LocalContext.current
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (useDark) dynamicDarkColorScheme(ctx)
                else dynamicLightColorScheme(ctx)
            }

            useDark -> DarkColors
            else -> LightColors
        }

    val view = LocalView.current
    SideEffect {
        val window = view.context.findActivity()?.window
        window?.let { w ->
            WindowCompat.getInsetsController(w, view).apply {
                isAppearanceLightStatusBars = !useDark
                isAppearanceLightNavigationBars = !useDark
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = KashtaTypography,
        content = content,
    )
}
