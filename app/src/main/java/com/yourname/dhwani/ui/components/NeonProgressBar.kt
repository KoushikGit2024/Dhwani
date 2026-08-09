package com.yourname.dhwani.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A stunning neon progress bar that replaces standard LinearProgressIndicators.
 * Features a multi-layered tracing core and a pulsing neon glow when active.
 */
@Composable
fun NeonProgressBar(
    progress: Float = 0f,
    modifier: Modifier = Modifier,
    isActive: Boolean = true,
    isIndeterminate: Boolean = false,
    height: Dp = 4.dp
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    
    val infinite = rememberInfiniteTransition(label = "neon_progress")
    val pulse by infinite.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    val indeterminateOffset by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "indeterminate"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val w = size.width
        val h = size.height
        val trackColor = Color.White.copy(alpha = 0.1f)
        
        // Draw background track
        drawLine(
            color = trackColor,
            start = Offset(0f, h / 2f),
            end = Offset(w, h / 2f),
            strokeWidth = h,
            cap = StrokeCap.Round
        )

        if (progress > 0f || isIndeterminate) {
            val path = Path()
            if (isIndeterminate) {
                val barWidth = w * 0.3f
                val startX = (w - barWidth) * indeterminateOffset
                path.moveTo(startX, h / 2f)
                path.lineTo(startX + barWidth, h / 2f)
            } else {
                val endX = w * progress.coerceIn(0f, 1f)
                path.moveTo(0f, h / 2f)
                path.lineTo(endX, h / 2f)
            }
            
            val intensity = if (isActive) pulse else 0.4f
            
            val gradient = Brush.horizontalGradient(
                colors = listOf(primary, secondary),
                startX = 0f,
                endX = w // Gradient stretches across whole bar so colors change as song progresses
            )

            // Outer wide bloom
            drawPath(
                path = path,
                brush = gradient,
                style = Stroke(width = h * 4f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                alpha = 0.2f * intensity,
                blendMode = BlendMode.Screen
            )
            
            // Mid glow
            drawPath(
                path = path,
                brush = gradient,
                style = Stroke(width = h * 2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                alpha = 0.5f * intensity,
                blendMode = BlendMode.Screen
            )
            
            // Solid hot core
            drawPath(
                path = path,
                brush = gradient,
                style = Stroke(width = h, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}
