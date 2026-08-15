package com.yourname.dhwani.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.drawWithCache

@Composable
fun PlayingIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    isPlaying: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "equalizer")

    // Heights range from 0.2f to 1.0f of the max height
    val bar1Height by infiniteTransition.animateFloat(
        initialValue = if (isPlaying) 0.3f else 0.2f,
        targetValue = if (isPlaying) 1.0f else 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar1"
    )

    val bar2Height by infiniteTransition.animateFloat(
        initialValue = if (isPlaying) 0.8f else 0.2f,
        targetValue = if (isPlaying) 0.4f else 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 350, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar2"
    )

    val bar3Height by infiniteTransition.animateFloat(
        initialValue = if (isPlaying) 0.5f else 0.2f,
        targetValue = if (isPlaying) 0.9f else 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar3"
    )

    androidx.compose.foundation.layout.Spacer(
        modifier = modifier
            .size(16.dp)
            .drawWithCache {
                val barWidth = size.width / 4f
                val gap = barWidth / 2f
                val cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                
                onDrawBehind {
                    val currentHeight = size.height
                    // Bar 1
                    val h1 = currentHeight * bar1Height
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(0f, currentHeight - h1),
                        size = Size(barWidth, h1),
                        cornerRadius = cornerRadius
                    )

                    // Bar 2
                    val h2 = currentHeight * bar2Height
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(barWidth + gap, currentHeight - h2),
                        size = Size(barWidth, h2),
                        cornerRadius = cornerRadius
                    )

                    // Bar 3
                    val h3 = currentHeight * bar3Height
                    drawRoundRect(
                        color = color,
                        topLeft = Offset((barWidth * 2) + (gap * 2), currentHeight - h3),
                        size = Size(barWidth, h3),
                        cornerRadius = cornerRadius
                    )
                }
            }
    )
}
