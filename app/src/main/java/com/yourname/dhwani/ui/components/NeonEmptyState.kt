package com.yourname.dhwani.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.PI

/**
 * A stunning, animated empty state component replacing static icons with a miniature
 * procedural neon wave. Uses the NeonWaveEngine to maintain aesthetic consistency.
 */
@Composable
fun NeonEmptyState(
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    val infinite = rememberInfiniteTransition(label = "empty_state")
    
    val clockRadians by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(30000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "clock"
    )

    val breathe by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    val waves = remember(primary, secondary, tertiary) {
        listOf(
            WaveSpec(
                color = primary, secondaryColor = tertiary,
                baseAmplitude = 0.4f, frequency = 1.5f, speed = 3f,
                phaseOffset = 0f, centerY = 0.5f, strokeWeight = 0.6f
            ),
            WaveSpec(
                color = tertiary, secondaryColor = primary,
                baseAmplitude = 0.3f, frequency = 1.2f, speed = -2f,
                phaseOffset = PI.toFloat() / 2f, centerY = 0.5f, strokeWeight = 0.8f
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(80.dp)
        ) {
            val w = size.width
            val h = size.height
            val strokeUnit = (w / 100f).coerceAtLeast(1f) * 0.08f

            waves.forEach { spec ->
                val phase = clockRadians * spec.speed
                val wavePath = buildWavePath(spec, w, h, phase, breathe)
                
                drawGlowingPath(
                    path = wavePath,
                    baseColor = spec.color,
                    strokeUnit = strokeUnit * spec.strokeWeight,
                    intensity = 0.6f
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            fontFamily = com.yourname.dhwani.ui.theme.TillanaFontFamily,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
        
        if (action != null) {
            Spacer(modifier = Modifier.height(24.dp))
            action()
        }
    }
}
