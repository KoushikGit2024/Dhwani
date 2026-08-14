package com.yourname.dhwani.ui.components.tour

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.yourname.dhwani.ui.components.NeonGlassCard

@Composable
fun AppTourOverlay(
    tourState: TourState,
    onTourFinished: () -> Unit
) {
    if (!tourState.isActive) return

    val currentStepEnum = tourState.steps.getOrNull(tourState.currentStep) ?: return
    val targetRect = tourState.targets[currentStepEnum]

    // Animation for breathing spotlight
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "spotlightPulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                // Intercept all taps while tour is active
                detectTapGestures { }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Draw dim overlay
            drawRect(
                color = Color.Black.copy(alpha = 0.75f),
                size = size
            )

            // Punch hole if target exists
            if (targetRect != null) {
                // Expand rect slightly for padding and pulse
                val expandedRect = targetRect.inflate(8.dp.toPx() + pulse)
                
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = expandedRect.topLeft,
                    size = androidx.compose.ui.geometry.Size(expandedRect.width, expandedRect.height),
                    cornerRadius = CornerRadius(24.dp.toPx()),
                    blendMode = BlendMode.Clear,
                    style = Fill
                )
            }
        }

        // Draw Tooltip Card
        if (targetRect != null) {
            val context = LocalContext.current
            val screenHeight = context.resources.displayMetrics.heightPixels
            val isBottomHalf = targetRect.center.y > (screenHeight / 2)
            
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                NeonGlassCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(0.9f)
                        .graphicsLayer {
                            val yPx = if (isBottomHalf) {
                                targetRect.top - size.height - 32.dp.toPx()
                            } else {
                                targetRect.bottom + 32.dp.toPx()
                            }
                            translationY = yPx.coerceAtLeast(32.dp.toPx())
                        },
                    isActive = true,
                    cornerRadius = 16.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = currentStepEnum.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = com.yourname.dhwani.ui.theme.TillanaFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        Text(
                            text = currentStepEnum.description,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = com.yourname.dhwani.ui.theme.TillanaFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { 
                                    tourState.endTour()
                                    onTourFinished()
                                }
                            ) {
                                Text("Skip Tour", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            
                            Button(
                                onClick = { 
                                    if (tourState.currentStep == tourState.steps.size - 1) {
                                        tourState.endTour()
                                        onTourFinished()
                                    } else {
                                        tourState.nextStep()
                                    }
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(if (tourState.currentStep == tourState.steps.size - 1) "Done" else "Next")
                            }
                        }
                    }
                }
            }
        }
    }
}
