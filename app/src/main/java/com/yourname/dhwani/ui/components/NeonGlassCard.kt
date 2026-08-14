package com.yourname.dhwani.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A beautiful glassmorphism card that mimics the Splash screen aesthetics.
 * It features a frosted translucent backing and a subtle glowing border.
 * When [isActive] is true, the border pulses brightly with neon colors,
 * imitating the "Neon Trace" effect for currently playing songs.
 */
@Composable
fun NeonGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    padding: Dp = 20.dp,
    isActive: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    val intensity by animateFloatAsState(
        targetValue = if (isActive) 1f else 0.0f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "intensity"
    )
    
    val pulseAnim = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(1f) }
    androidx.compose.runtime.LaunchedEffect(isActive) {
        if (isActive) {
            pulseAnim.animateTo(
                targetValue = 1.2f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        } else {
            pulseAnim.snapTo(1f)
        }
    }
    val pulse = pulseAnim.value

    val shape = RoundedCornerShape(cornerRadius)

    val surface = MaterialTheme.colorScheme.surface
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val backgroundBrush = androidx.compose.runtime.remember(surface, surfaceVariant) {
        Brush.linearGradient(colors = listOf(surface, surfaceVariant))
    }

    var cachedBrush by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Brush?>(null) }
    var cachedSize by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(androidx.compose.ui.geometry.Size.Zero) }

    Box(
        modifier = modifier
            .clip(shape)
            .background(brush = backgroundBrush)
            .drawWithContent {
                drawContent()
                
                // Draw the glowing neon trace border
                val w = size.width
                val h = size.height
                val corner = cornerRadius.toPx()
                
                val currentIntensity = intensity * (if (isActive) pulse else 1f)
                
                if (currentIntensity > 0.01f) {
                    if (cachedBrush == null || cachedSize != size) {
                        cachedSize = size
                        cachedBrush = Brush.sweepGradient(
                            0.0f to primary,
                            0.3f to secondary,
                            0.6f to tertiary,
                            1.0f to primary,
                            center = androidx.compose.ui.geometry.Offset(w/2f, h/2f)
                        )
                    }
                    val brush = cachedBrush!!
                    
                    // Outer bloom
                    drawRoundRect(
                        brush = brush,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner),
                        style = Stroke(width = 4.dp.toPx() * currentIntensity),
                        alpha = 0.25f * currentIntensity,
                        blendMode = BlendMode.Screen
                    )
                    
                    // Inner core line
                    drawRoundRect(
                        brush = brush,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner),
                        style = Stroke(width = 1.dp.toPx() * (if(isActive) 2f else 1f)),
                        alpha = 0.8f * currentIntensity,
                        blendMode = BlendMode.Screen
                    )
                } else {
                    // Subtle default border when inactive
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.05f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
            .padding(padding),
        content = content
    )
}

@Composable
private fun animateFloatAsState(targetValue: Float, animationSpec: androidx.compose.animation.core.AnimationSpec<Float>, label: String): androidx.compose.runtime.State<Float> {
    return androidx.compose.animation.core.animateFloatAsState(
        targetValue = targetValue,
        animationSpec = animationSpec,
        label = label
    )
}
