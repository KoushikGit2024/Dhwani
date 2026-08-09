package com.yourname.dhwani.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp

@Composable
fun NeonAudioVisualizer(
    fftData: FloatArray,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary,
    barCount: Int = 32
) {
    // Process FFT data into buckets
    val buckets = FloatArray(barCount)
    if (fftData.isNotEmpty()) {
        val bucketSize = fftData.size / barCount
        for (i in 0 until barCount) {
            var sum = 0f
            // We usually care more about lower frequencies, but let's just do a linear grouping for now
            val startIdx = i * bucketSize
            val endIdx = minOf(startIdx + bucketSize, fftData.size)
            for (j in startIdx until endIdx) {
                sum += fftData[j]
            }
            // Normalize sum somewhat (empirically tuned, maximum theoretical value could be high but normally stays low)
            buckets[i] = (sum / (bucketSize * 10f)).coerceIn(0f, 1f)
        }
    }

    // Animate each bucket for smooth transitions
    val animatedBuckets = FloatArray(barCount)
    for (i in 0 until barCount) {
        val animatedHeight by animateFloatAsState(
            targetValue = buckets[i],
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
            label = "visualizer_bar_$i"
        )
        animatedBuckets[i] = animatedHeight
    }

    Canvas(modifier = modifier.fillMaxWidth().height(100.dp)) {
        val width = size.width
        val height = size.height
        val barWidth = width / (barCount * 1.5f)
        val spacing = (width - (barWidth * barCount)) / (barCount - 1)

        for (i in 0 until barCount) {
            val rawHeight = animatedBuckets[i]
            // Scale to canvas height. Add a minimum height of 4dp so bars are always visible
            val barHeight = (rawHeight * height).coerceAtLeast(4.dp.toPx())
            
            val x = i * (barWidth + spacing)
            val y = height - barHeight

            // Draw shadow/glow
            drawRoundRect(
                color = barColor.copy(alpha = 0.3f),
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
            )
            
            // Draw core
            drawRoundRect(
                color = barColor,
                topLeft = Offset(x + 1.dp.toPx(), y + 1.dp.toPx()),
                size = Size(barWidth - 2.dp.toPx(), barHeight - 2.dp.toPx()),
                cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
            )
        }
    }
}
