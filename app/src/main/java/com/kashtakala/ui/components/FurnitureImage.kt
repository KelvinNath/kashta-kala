package com.kashtakala.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest

@Composable
fun FurnitureImage(
    url: String,
    modifier: Modifier = Modifier,
    cornerRadiusDp: Float = 24f,
) {
    Box(modifier.clip(RoundedCornerShape(cornerRadiusDp.dp))) {
        val context = LocalContext.current
        SubcomposeAsyncImage(
            model =
                ImageRequest.Builder(context)
                    .data(url)
                    .crossfade(900)
                    .build(),
            contentDescription = null,
            loading = {
                ShimmerPlaceholder(Modifier.matchParentSize(), cornerRadiusDp = 0f)
            },
            error = {
                ShimmerPlaceholder(Modifier.matchParentSize(), cornerRadiusDp = 0f, baseAlpha = 0.08f)
            },
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
        )
    }
}
