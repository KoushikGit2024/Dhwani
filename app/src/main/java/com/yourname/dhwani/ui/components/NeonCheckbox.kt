package com.yourname.dhwani.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun NeonCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    
    val checkProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "check_anim"
    )

    val primary = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .size(24.dp)
            .then(
                if (onCheckedChange != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null // Custom indication can be handled manually if needed
                    ) { onCheckedChange(!checked) }
                } else Modifier
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokeW = size.width * 0.1f
            val corner = size.width * 0.2f

            // Draw glowing box outline if checked, otherwise faint outline
            val boxColor = if (checked) primary else Color.White.copy(alpha = 0.3f)
            
            drawRoundRect(
                color = boxColor,
                topLeft = Offset(strokeW, strokeW),
                size = Size(size.width - strokeW * 2, size.height - strokeW * 2),
                cornerRadius = CornerRadius(corner, corner),
                style = Stroke(width = strokeW)
            )
            
            if (checked) {
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(strokeW, strokeW),
                    size = Size(size.width - strokeW * 2, size.height - strokeW * 2),
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(width = strokeW * 2f),
                    alpha = 0.4f,
                    blendMode = BlendMode.Screen
                )
            }

            if (checkProgress > 0f) {
                // Draw checkmark path
                val checkPath = Path().apply {
                    val startX = size.width * 0.25f
                    val startY = size.height * 0.5f
                    val midX = size.width * 0.45f
                    val midY = size.height * 0.7f
                    val endX = size.width * 0.75f
                    val endY = size.height * 0.3f
                    
                    // Simple path interpolation could be done for progressive drawing
                    // but for simplicity we'll just fade it and scale it slightly
                    moveTo(startX, startY)
                    lineTo(midX, midY)
                    lineTo(endX, endY)
                }

                drawPath(
                    path = checkPath,
                    color = primary,
                    style = Stroke(width = strokeW * 1.5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    alpha = checkProgress
                )
                
                // Outer glow for checkmark
                drawPath(
                    path = checkPath,
                    color = primary,
                    style = Stroke(width = strokeW * 3f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    alpha = checkProgress * 0.5f,
                    blendMode = BlendMode.Screen
                )
            }
        }
    }
}
