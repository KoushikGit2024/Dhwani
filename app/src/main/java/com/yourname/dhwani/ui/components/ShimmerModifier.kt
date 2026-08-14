package com.yourname.dhwani.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.RectangleShape

fun Modifier.shimmerEffect(
    shape: Shape = RectangleShape,
    showShimmer: Boolean = true,
    translation: Float? = null
): Modifier = composed {
    if (!showShimmer) return@composed this

    val baseColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    val shimmerColors = listOf(
        baseColor.copy(alpha = 0.1f),
        baseColor.copy(alpha = 0.03f),
        baseColor.copy(alpha = 0.1f),
    )

    val translateAnimation = if (translation != null) {
        translation
    } else {
        val transition = rememberInfiniteTransition(label = "shimmer_transition")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1000f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 1000,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer_translation"
        ).value
    }

    background(
        brush = Brush.linearGradient(
            colors = shimmerColors,
            start = Offset.Zero,
            end = Offset(x = translateAnimation, y = translateAnimation)
        ),
        shape = shape
    )
}
