package com.yourname.dhwani.ui.components.tour

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourname.dhwani.ui.components.NeonGlassCard

private fun iconForStep(step: TourStep): ImageVector = when (step) {
    TourStep.LIBRARY_TAB  -> Icons.Filled.FolderOpen
    TourStep.PLAYLISTS_TAB -> Icons.AutoMirrored.Filled.QueueMusic
    TourStep.SETTINGS_ICON -> Icons.Filled.Settings
}

@Composable
fun AppTourOverlay(
    tourState: TourState,
    onTourFinished: () -> Unit
) {
    if (!tourState.isActive) return

    val currentStepEnum = tourState.steps.getOrNull(tourState.currentStep) ?: return
    val targetRect = tourState.targets[currentStepEnum]

    // Breathing spotlight pulse
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "spotlightPulse"
    )

    // Neon glow ring alpha
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                // Tap anywhere outside tooltip to advance
                detectTapGestures {
                    if (tourState.currentStep == tourState.steps.size - 1) {
                        tourState.endTour()
                        onTourFinished()
                    } else {
                        tourState.nextStep()
                    }
                }
            }
    ) {
        // Dim overlay with spotlight cutout
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = Color.Black.copy(alpha = 0.78f), size = size)

            if (targetRect != null) {
                val expandedRect = targetRect.inflate(10.dp.toPx() + pulse)

                // Clear the spotlight
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = expandedRect.topLeft,
                    size = androidx.compose.ui.geometry.Size(expandedRect.width, expandedRect.height),
                    cornerRadius = CornerRadius(28.dp.toPx()),
                    blendMode = BlendMode.Clear,
                    style = Fill
                )

                // Neon glow ring around spotlight
                val ringRect = expandedRect.inflate(3.dp.toPx())
                drawRoundRect(
                    brush = Brush.sweepGradient(
                        colors = listOf(primary, secondary, primary),
                        center = Offset(ringRect.center.x, ringRect.center.y)
                    ),
                    topLeft = ringRect.topLeft,
                    size = androidx.compose.ui.geometry.Size(ringRect.width, ringRect.height),
                    cornerRadius = CornerRadius(32.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx()),
                    alpha = glowAlpha
                )
            }
        }

        // Tooltip Card
        if (targetRect != null) {
            val context = LocalContext.current
            val screenHeight = context.resources.displayMetrics.heightPixels
            val isBottomHalf = targetRect.center.y > (screenHeight / 2)

            // Animated card entrance keyed to step
            AnimatedContent(
                targetState = tourState.currentStep,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 3 } + fadeOut())
                    } else {
                        (slideInHorizontally { -it / 3 } + fadeIn()) togetherWith
                            (slideOutHorizontally { it / 3 } + fadeOut())
                    }
                },
                label = "tourCard"
            ) { step ->
                val stepEnum = tourState.steps.getOrNull(step) ?: return@AnimatedContent

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NeonGlassCard(
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .fillMaxWidth()
                            .graphicsLayer {
                                val yPx = if (isBottomHalf) {
                                    targetRect.top - size.height - 24.dp.toPx()
                                } else {
                                    targetRect.bottom + 24.dp.toPx()
                                }
                                translationY = yPx.coerceIn(
                                    24.dp.toPx(),
                                    screenHeight - size.height - 24.dp.toPx()
                                )
                            },
                        isActive = true,
                        cornerRadius = 20.dp,
                        padding = 0.dp
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {

                            // Header strip with icon
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 20.dp, end = 20.dp, top = 20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Icon circle
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = iconForStep(stepEnum),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    // Step counter
                                    Text(
                                        text = "Step ${step + 1} of ${tourState.steps.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        text = stepEnum.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontFamily = com.yourname.dhwani.ui.theme.TillanaFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            // Description
                            Text(
                                text = stepEnum.description,
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = com.yourname.dhwani.ui.theme.TillanaFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                            )

                            // Step dots
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                tourState.steps.forEachIndexed { index, _ ->
                                    val isActive = index == step
                                    val dotWidth by animateDpAsState(
                                        targetValue = if (isActive) 20.dp else 6.dp,
                                        animationSpec = tween(300),
                                        label = "dot"
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .padding(horizontal = 3.dp)
                                            .height(6.dp)
                                            .width(dotWidth),
                                        shape = RoundedCornerShape(3.dp),
                                        color = if (isActive) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                                    ) {}
                                }
                            }

                            // Action buttons
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = {
                                    tourState.endTour()
                                    onTourFinished()
                                }) {
                                    Text(
                                        "Skip",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                val isLast = step == tourState.steps.size - 1
                                Button(
                                    onClick = {
                                        if (isLast) {
                                            tourState.endTour()
                                            onTourFinished()
                                        } else {
                                            tourState.nextStep()
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Text(if (isLast) "🎉  Let's Go!" else "Next  →")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
