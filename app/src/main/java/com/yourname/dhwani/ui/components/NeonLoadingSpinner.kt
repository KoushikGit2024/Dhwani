package com.yourname.dhwani.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.PI

/**
 * A beautiful, animated neon wave spinner that replaces the standard Material 
 * CircularProgressIndicator for loading states.
 */
@Composable
fun NeonLoadingSpinner(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    secondaryColor: Color = MaterialTheme.colorScheme.secondary
) {
    val infinite = rememberInfiniteTransition(label = "loading_spinner")
    
    val clockRadians by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "clock"
    )

    val breathe by infinite.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    val waves = remember(color, secondaryColor) {
        listOf(
            WaveSpec(
                color = color, secondaryColor = secondaryColor,
                baseAmplitude = 0.5f, frequency = 2f, speed = 1.5f,
                phaseOffset = 0f, centerY = 0.5f, strokeWeight = 0.8f
            ),
            WaveSpec(
                color = secondaryColor, secondaryColor = color,
                baseAmplitude = 0.4f, frequency = 1.5f, speed = -1.2f,
                phaseOffset = PI.toFloat() / 2f, centerY = 0.5f, strokeWeight = 1.0f
            )
        )
    }

    Canvas(modifier = modifier.size(48.dp)) {
        val w = size.width
        val h = size.height
        val strokeUnit = (w / 100f).coerceAtLeast(1f) * 0.1f

        waves.forEach { spec ->
            val phase = clockRadians * spec.speed
            val wavePath = buildWavePath(spec, w, h, phase, breathe, samples = 30) // lower samples for small size
            
            drawGlowingPath(
                path = wavePath,
                baseColor = spec.color,
                strokeUnit = strokeUnit * spec.strokeWeight,
                intensity = 0.8f
            )
        }
    }
}
