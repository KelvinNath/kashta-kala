package com.kashtakala.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp

/** Premium loading veil used while network images hydrate. */
@Composable
fun ShimmerPlaceholder(
    modifier: Modifier,
    cornerRadiusDp: Float = 18f,
    baseAlpha: Float = 0.16f,
) {
    val colors = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "shimmerIdle")
    val shift by transition.animateFloat(
        initialValue = -120f,
        targetValue = 320f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "shimmer",
    )

    Box(
        modifier =
            modifier
                .clip(RoundedCornerShape(cornerRadiusDp.dp))
                .background(
                    Brush.linearGradient(
                        colors =
                            listOf(
                                colors.surfaceVariant.copy(alpha = baseAlpha),
                                colors.primary.copy(alpha = 0.22f),
                                colors.surfaceVariant.copy(alpha = baseAlpha),
                            ),
                        start = Offset(shift - 140f, 0f),
                        end = Offset(shift + 200f, 220f),
                    ),
                ),
    )
}
