package com.kashtakala.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.kashtakala.ui.theme.BronzeShadow
import com.kashtakala.ui.theme.KashtaBrown
import com.kashtakala.ui.theme.KashtaCream
import com.kashtakala.ui.theme.KashtaGold
import com.kashtakala.ui.theme.KashtaInk
import com.kashtakala.ui.theme.MistOverlay
import com.kashtakala.ui.theme.KashtaWood

@Composable
fun WoodgrainBackdrop(
    modifier: Modifier = Modifier,
    isDarkMode: Boolean = false,
    content: @Composable () -> Unit,
) {
    val base =
        if (isDarkMode) {
            Brush.linearGradient(
                listOf(KashtaInk, KashtaBrown.copy(alpha = 0.92f), Color(0xFF120D0C)),
                start = Offset(0f, 0f),
                end = Offset(1200f, 1600f),
            )
        } else {
            Brush.linearGradient(
                listOf(KashtaCream, KashtaWood.copy(alpha = 0.55f), KashtaBrown.copy(alpha = 0.12f)),
                start = Offset(0f, 0f),
                end = Offset(950f, 1400f),
            )
        }
    val vignette =
        Brush.radialGradient(
            colors =
                listOf(
                    Color.Transparent,
                    MistOverlay.copy(alpha = if (isDarkMode) 0.72f else 0.42f),
                    BronzeShadow.copy(alpha = if (isDarkMode) 0.92f else 0.62f),
                ),
            radius = 1600f,
        )
    val goldRibbon =
        Brush.verticalGradient(
            listOf(Color.Transparent, KashtaGold.copy(alpha = if (isDarkMode) 0.15f else 0.09f)),
        )

    Box(
        modifier
            .fillMaxSize()
            .background(base)
            .background(vignette)
            .background(goldRibbon),
    ) {
        content()
    }
}
