package com.kashtakala.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Weekend
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kashtakala.ui.components.WoodgrainBackdrop
import com.kashtakala.ui.theme.KashtaGold
import kotlinx.coroutines.delay

private const val NAV_DELAY_MS = 2200L

@Composable
fun SplashRoute(
    isDarkTheme: Boolean,
    onFinished: () -> Unit,
) {
    val ripple = remember { Animatable(0.88f) }
    LaunchedEffect(Unit) {
        ripple.animateTo(1f, tween(durationMillis = 1100, easing = FastOutSlowInEasing))
        delay(NAV_DELAY_MS - 1100)
        onFinished()
    }

    SplashScreen(progress = ripple.value, isDarkTheme = isDarkTheme)
}

@Composable
internal fun SplashScreen(
    progress: Float,
    isDarkTheme: Boolean,
) {
    val glow by animateFloatAsState(progress, animationSpec = spring(), label = "logoGlowScale")
    WoodgrainBackdrop(Modifier.fillMaxSize(), isDarkTheme) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier =
                    Modifier
                        .shadow((48 * glow).dp, shape = RoundedCornerShape(32.dp))
                        .size((170 * glow).dp)
                        .background(
                            MaterialTheme.colorScheme.surface.copy(alpha = if (isDarkTheme) 0.35f else 0.6f),
                            RoundedCornerShape(32.dp),
                        )
                        .border(
                            width = 1.2.dp,
                            brush =
                                Brush.linearGradient(
                                    listOf(MaterialTheme.colorScheme.primary, KashtaGold, MaterialTheme.colorScheme.primary),
                                ),
                            shape = RoundedCornerShape(32.dp),
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Weekend,
                    contentDescription = null,
                    tint = KashtaGold,
                    modifier = Modifier.size(84.dp),
                )
            }
            Text(
                text = "Kashta-Kala",
                style = MaterialTheme.typography.displayLarge,
                modifier = Modifier.padding(top = 32.dp),
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Modern Designs for Skilled Craftsmen",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 8.dp),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(28.dp))
            Text(
                text = "Architectural furniture previews · Responsible timber ethos",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
            )
        }
    }
}
