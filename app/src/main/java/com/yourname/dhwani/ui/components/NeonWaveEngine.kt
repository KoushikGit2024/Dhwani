package com.yourname.dhwani.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

/**
 * Describes one procedural neon soundwave.
 */
data class WaveSpec(
    val color: Color,
    val secondaryColor: Color,
    val baseAmplitude: Float,
    val frequency: Float,
    val speed: Float,
    val phaseOffset: Float,
    val centerY: Float,
    val strokeWeight: Float = 1f
)

/** Builds a smooth multi-point wave path across [width]x[height] using quadratic segments. */
fun buildWavePath(
    spec: WaveSpec,
    width: Float,
    height: Float,
    phase: Float,
    amplitudeScale: Float,
    samples: Int = 56
): Path {
    val path = Path()
    val amp = spec.baseAmplitude * height * amplitudeScale
    val centerY = spec.centerY * height

    fun yAt(x: Float): Float {
        val t = x / width
        val fundamental = sin(2f * PI.toFloat() * spec.frequency * t + phase + spec.phaseOffset)
        val harmonic = 0.35f * sin(4f * PI.toFloat() * spec.frequency * t + phase * 1.7f + spec.phaseOffset)
        val envelope = sin((PI.toFloat() * t).coerceIn(0.0001f, PI.toFloat() - 0.0001f)).pow(0.6f)
        return centerY + amp * (fundamental + harmonic) * envelope
    }

    path.moveTo(0f, yAt(0f))
    val step = width / samples
    var x = step
    while (x <= width + 0.001f) {
        val prevX = x - step
        val midX = prevX + step / 2f
        path.quadraticTo(midX, yAt(midX), x, yAt(x))
        x += step
    }
    return path
}

/** Mirrors a wave path down to [baseline] to build a closed, fillable body. */
fun closeToBaseline(wave: Path, width: Float, baseline: Float): Path {
    val body = Path()
    body.addPath(wave)
    body.lineTo(width, baseline)
    body.lineTo(0f, baseline)
    body.close()
    return body
}

/**
 * Draws [path] three times with increasing opacity / decreasing stroke width
 * to fake a soft neon bloom.
 */
fun DrawScope.drawGlowingPath(
    path: Path,
    baseColor: Color,
    strokeUnit: Float,
    intensity: Float = 1f
) {
    drawPath(
        path = path,
        color = baseColor.copy(alpha = 0.16f * intensity),
        style = Stroke(width = strokeUnit * 5.5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        blendMode = BlendMode.Screen
    )
    drawPath(
        path = path,
        color = baseColor.copy(alpha = 0.55f * intensity),
        style = Stroke(width = strokeUnit * 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        blendMode = BlendMode.Screen
    )
    drawPath(
        path = path,
        color = baseColor.copy(alpha = 0.92f * intensity),
        style = Stroke(width = strokeUnit, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}
