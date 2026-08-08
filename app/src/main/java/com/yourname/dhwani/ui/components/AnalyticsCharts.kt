package com.yourname.dhwani.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max

/**
 * A beautiful glassmorphism card to hold charts and stats
 */
@Composable
fun StatGlassCard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                    )
                )
            )
            .padding(20.dp),
        content = content
    )
}

/**
 * An animated 7-day Bar Chart to show listening time.
 * @param data A list of pairs (Label e.g. "Mon", Value e.g. 120f for minutes)
 */
@Composable
fun AnimatedBarChart(
    data: List<Pair<String, Float>>,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary,
    gradientEndColor: Color = MaterialTheme.colorScheme.tertiary
) {
    val maxValue = max(data.maxOfOrNull { it.second } ?: 1f, 1f)
    
    // Animation state
    var animationPlayed by remember { mutableStateOf(false) }
    val heightMultiplier by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 1000, delayMillis = 200, easing = FastOutSlowInEasing),
        label = "BarChartAnimation"
    )

    LaunchedEffect(data) {
        animationPlayed = false
        kotlinx.coroutines.delay(50)
        animationPlayed = true
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .padding(vertical = 16.dp)
        ) {
            val barWidth = size.width / (data.size * 2f)
            val spacing = barWidth

            data.forEachIndexed { index, pair ->
                val (label, value) = pair
                // Compute height dynamically
                val normalizedValue = (value / maxValue) * size.height * heightMultiplier
                
                val xOffset = (index * (barWidth + spacing)) + (spacing / 2)
                val yOffset = size.height - normalizedValue

                // Draw gradient bar
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(barColor, gradientEndColor.copy(alpha = 0.3f)),
                        startY = yOffset,
                        endY = size.height
                    ),
                    topLeft = Offset(xOffset, yOffset),
                    size = Size(barWidth, normalizedValue),
                    cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
                )
            }
        }
        
        // Labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            data.forEach { (label, _) ->
                Text(
                    text = label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * An animated Donut Chart to show Completion Ratio, Skip Ratio, etc.
 * @param values A list of floats representing the data slices.
 * @param colors A list of colors for each slice.
 */
@Composable
fun AnimatedDonutChart(
    values: List<Float>,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    centerText: String = ""
) {
    val total = max(values.sum(), 1f)
    
    // Animation state
    var animationPlayed by remember { mutableStateOf(false) }
    val sweepMultiplier by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 1200, delayMillis = 300, easing = FastOutSlowInEasing),
        label = "DonutChartAnimation"
    )

    LaunchedEffect(values) {
        animationPlayed = false
        kotlinx.coroutines.delay(50)
        animationPlayed = true
    }

    Box(
        modifier = modifier.size(160.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = size.width * 0.15f
            val radius = (size.width - strokeWidth) / 2
            
            // Draw background track
            drawCircle(
                color = colors.firstOrNull()?.copy(alpha = 0.1f) ?: Color.Gray,
                radius = radius,
                style = Stroke(width = strokeWidth)
            )

            var startAngle = -90f
            values.forEachIndexed { index, value ->
                val sweepAngle = (value / total) * 360f * sweepMultiplier
                
                // Draw slice
                drawArc(
                    color = colors.getOrElse(index) { Color.Gray },
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    size = Size(radius * 2, radius * 2),
                    topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
                )
                startAngle += sweepAngle
            }
        }
        
        // Center Text
        if (centerText.isNotEmpty()) {
            Text(
                text = centerText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * An animated Line Chart with a smooth bezier curve and gradient fill underneath.
 */
@Composable
fun AnimatedLineChart(
    data: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    gradientEndColor: Color = MaterialTheme.colorScheme.tertiary
) {
    val maxValue = max(data.maxOrNull() ?: 1f, 1f)

    var animationPlayed by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 1500, delayMillis = 100, easing = FastOutSlowInEasing),
        label = "LineChartAnimation"
    )

    LaunchedEffect(data) {
        animationPlayed = false
        kotlinx.coroutines.delay(50)
        animationPlayed = true
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .padding(vertical = 16.dp)
    ) {
        if (data.size < 2) return@Canvas

        val stepX = size.width / (data.size - 1)
        val points = data.mapIndexed { index, value ->
            val normalizedValue = (value / maxValue) * size.height * progress
            Offset(
                x = index * stepX,
                y = size.height - normalizedValue
            )
        }

        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 0 until points.size - 1) {
                val p1 = points[i]
                val p2 = points[i + 1]
                
                // Calculate control points for a smooth Bezier curve
                val controlPoint1 = Offset(p1.x + (p2.x - p1.x) / 2f, p1.y)
                val controlPoint2 = Offset(p1.x + (p2.x - p1.x) / 2f, p2.y)
                
                cubicTo(
                    controlPoint1.x, controlPoint1.y,
                    controlPoint2.x, controlPoint2.y,
                    p2.x, p2.y
                )
            }
        }

        // Create a fill path that closes at the bottom
        val fillPath = androidx.compose.ui.graphics.Path().apply {
            addPath(path)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }

        // Draw gradient fill
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.4f), Color.Transparent),
                startY = 0f,
                endY = size.height
            )
        )

        // Draw the smooth line
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )
        
        // Draw dots at each data point
        points.forEach { point ->
            drawCircle(
                color = gradientEndColor,
                radius = 4.dp.toPx(),
                center = point
            )
        }
    }
}

/**
 * An animated Radar (Spider) Chart to visualize multi-dimensional data (e.g., Acoustic, Energy, Danceability).
 */
@Composable
fun AnimatedRadarChart(
    data: List<Pair<String, Float>>,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    if (data.isEmpty()) return

    val maxValue = max(data.maxOfOrNull { it.second } ?: 1f, 1f)

    var animationPlayed by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 1200, delayMillis = 200, easing = FastOutSlowInEasing),
        label = "RadarChartAnimation"
    )

    LaunchedEffect(data) {
        animationPlayed = false
        kotlinx.coroutines.delay(50)
        animationPlayed = true
    }

    Box(
        modifier = modifier.size(240.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val maxRadius = (size.width / 2) * 0.7f // leave room for labels
            val angleStep = (2 * Math.PI) / data.size

            // Draw background web (concentric polygons)
            val webLevels = 4
            for (level in 1..webLevels) {
                val levelRadius = maxRadius * (level.toFloat() / webLevels)
                val webPath = androidx.compose.ui.graphics.Path()
                
                for (i in data.indices) {
                    val angle = i * angleStep - Math.PI / 2 // Start at top
                    val x = center.x + levelRadius * kotlin.math.cos(angle).toFloat()
                    val y = center.y + levelRadius * kotlin.math.sin(angle).toFloat()
                    
                    if (i == 0) webPath.moveTo(x, y) else webPath.lineTo(x, y)
                }
                webPath.close()
                drawPath(
                    path = webPath,
                    color = Color.Gray.copy(alpha = 0.2f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Draw axis lines
            for (i in data.indices) {
                val angle = i * angleStep - Math.PI / 2
                val x = center.x + maxRadius * kotlin.math.cos(angle).toFloat()
                val y = center.y + maxRadius * kotlin.math.sin(angle).toFloat()
                drawLine(
                    color = Color.Gray.copy(alpha = 0.2f),
                    start = center,
                    end = Offset(x, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Draw Data Polygon
            val dataPath = androidx.compose.ui.graphics.Path()
            data.forEachIndexed { i, pair ->
                val angle = i * angleStep - Math.PI / 2
                val normalizedRadius = (pair.second / maxValue) * maxRadius * progress
                val x = center.x + normalizedRadius * kotlin.math.cos(angle).toFloat()
                val y = center.y + normalizedRadius * kotlin.math.sin(angle).toFloat()
                
                if (i == 0) dataPath.moveTo(x, y) else dataPath.lineTo(x, y)
            }
            dataPath.close()

            // Fill
            drawPath(
                path = dataPath,
                color = color.copy(alpha = 0.4f)
            )
            // Stroke
            drawPath(
                path = dataPath,
                color = color,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
            
            // Draw points
            data.forEachIndexed { i, pair ->
                val angle = i * angleStep - Math.PI / 2
                val normalizedRadius = (pair.second / maxValue) * maxRadius * progress
                val x = center.x + normalizedRadius * kotlin.math.cos(angle).toFloat()
                val y = center.y + normalizedRadius * kotlin.math.sin(angle).toFloat()
                drawCircle(color = color, radius = 4.dp.toPx(), center = Offset(x, y))
            }
        }
    }
}
