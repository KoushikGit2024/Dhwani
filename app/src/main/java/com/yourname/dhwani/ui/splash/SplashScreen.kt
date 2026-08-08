package com.yourname.dhwani.ui.splash

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

// ─────────────────────────────────────────────────────────────────────────────
// Wave model
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Describes one procedural neon soundwave. Unlike a fixed SVG string, this
 * generates its curve from a sum of sine terms every frame, so it can be
 * redrawn with a shifting phase and breathing amplitude for genuinely
 * lively, non-repeating motion — and it scales to any canvas width.
 */
private data class WaveSpec(
    val color: Color,
    val secondaryColor: Color,
    /** Base amplitude as a fraction of canvas height. */
    val baseAmplitude: Float,
    /** How many crests span the canvas width. */
    val frequency: Float,
    /** Radians/second-equivalent the phase advances — controls scroll speed & direction. */
    val speed: Float,
    /** Starting phase offset so waves don't move in lockstep. */
    val phaseOffset: Float,
    /** Vertical position of the wave's centerline, 0..1 of canvas height. */
    val centerY: Float,
    /** Stroke glow width multiplier — thicker waves read as "louder". */
    val strokeWeight: Float = 1f
)

/** Builds a smooth multi-point wave path across [width]x[height] using quadratic segments. */
private fun buildWavePath(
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
        // Sum of a fundamental + soft harmonic for an organic waveform,
        // instead of one flat sine — closer to a real audio trace.
        val fundamental = sin(2f * PI.toFloat() * spec.frequency * t + phase + spec.phaseOffset)
        val harmonic = 0.35f * sin(4f * PI.toFloat() * spec.frequency * t + phase * 1.7f + spec.phaseOffset)
        // Envelope tapers the wave toward the edges so it settles into the frame.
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
private fun closeToBaseline(wave: Path, width: Float, baseline: Float): Path {
    val body = Path()
    body.addPath(wave)
    body.lineTo(width, baseline)
    body.lineTo(0f, baseline)
    body.close()
    return body
}

/**
 * Draws [path] three times with increasing opacity / decreasing stroke width
 * to fake a soft neon bloom: a wide translucent outer glow, a mid-strength
 * glow, and a crisp bright core line on top. [BlendMode.Screen] on the glow
 * passes makes overlapping colors additively burn toward white where waves
 * cross, matching the "neon collision" look of the reference art.
 */
private fun DrawScope.drawGlowingPath(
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

@Composable
fun SplashScreen(
    onNavigateToLibrary: () -> Unit,
    onNavigateToPermission: () -> Unit
) {
    val context = LocalContext.current
    val permissionToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    // ── Colors drawn from the active MaterialTheme palette ──────────────────────
    // primary  → the app's main accent (periwinkle / cyan / rose / etc.)
    // secondary → complement color per theme
    // tertiary → third accent used as the "orange" wave
    val primary   = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary  = MaterialTheme.colorScheme.tertiary
    val white     = Color.White
    val bgColor   = MaterialTheme.colorScheme.background

    // ── Procedural wave definitions ────────────────────────────────────────────
    // Each wave has its own amplitude, frequency, speed and lane, so they cross
    // organically rather than tracing one fixed shape.
    val waves = remember(primary, secondary, tertiary) {
        listOf(
            WaveSpec(
                color = primary, secondaryColor = tertiary,
                baseAmplitude = 0.16f, frequency = 1.35f, speed = 0.55f,
                phaseOffset = 0f, centerY = 0.42f, strokeWeight = 1.0f
            ),
            WaveSpec(
                color = secondary, secondaryColor = primary,
                baseAmplitude = 0.20f, frequency = 1.05f, speed = -0.42f,
                phaseOffset = PI.toFloat() / 2f, centerY = 0.55f, strokeWeight = 1.15f
            ),
            WaveSpec(
                color = tertiary, secondaryColor = secondary,
                baseAmplitude = 0.12f, frequency = 1.8f, speed = 0.7f,
                phaseOffset = PI.toFloat(), centerY = 0.5f, strokeWeight = 0.85f
            )
        )
    }
    val waveMeasures = remember { waves.map { PathMeasure() } }
    val playMeasure = remember { PathMeasure() }

    // ── One-shot entrance choreography ─────────────────────────────────────────
    val revealFraction = remember { Animatable(0f) }   // 0→1 line trace-in
    val fillFraction   = remember { Animatable(0f) }   // fills bloom in after lines
    val playScale      = remember { Animatable(0.55f) } // glass panel pop
    val playRotation   = remember { Animatable(-18f) }  // panel settles from a slight tilt

    // ── Perpetual idle motion (keeps playing after the intro finishes) ────────
    val infinite = rememberInfiniteTransition(label = "ambient")

    // Master clock: one clean 0→2π sweep every 8 seconds, looped forever.
    val clockRadians by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "clock"
    )

    // Amplitude "breathing" — waves swell and relax like they're pulsing to audio.
    val breathe by infinite.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    // Glow intensity pulse, independent period from amplitude for a less robotic feel.
    val glowPulse by infinite.animateFloat(
        initialValue = 0.8f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    // Drift used for spark accents so they bob independently of the waves.
    val sparkDrift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkDrift"
    )

    LaunchedEffect(Unit) {
        revealFraction.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
        fillFraction.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
        playScale.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        playRotation.animateTo(0f, tween(550, easing = FastOutSlowInEasing))
        delay(500)
        val granted = ContextCompat.checkSelfPermission(context, permissionToRequest) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) onNavigateToLibrary() else onNavigateToPermission()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                val w = size.width
                val h = size.height
                val strokeUnit = (w / 100f).coerceAtLeast(1f) * 0.045f
                val reveal = revealFraction.value
                val fillF  = fillFraction.value
                val amp    = breathe
                val glow   = glowPulse

                // Each wave's live phase: a small extra unroll during the intro,
                // then it hands off smoothly to the perpetual clock once revealed.
                fun phaseFor(spec: WaveSpec): Float {
                    val introPhase = (1f - reveal) * 2.4f
                    return clockRadians * spec.speed - introPhase
                }

                // ── 1. Soft filled wave bodies — dreamy blurred glass backdrop ─────
                waves.forEach { spec ->
                    val wavePath = buildWavePath(spec, w, h, phaseFor(spec), amp)
                    val body = closeToBaseline(wavePath, w, h * spec.centerY)
                    drawPath(
                        path = body,
                        brush = Brush.verticalGradient(
                            0f to spec.color.copy(alpha = 0.22f * fillF),
                            0.5f to spec.secondaryColor.copy(alpha = 0.10f * fillF),
                            1f to Color.Transparent
                        ),
                        blendMode = BlendMode.Plus
                    )
                }

                // ── 2. Traced glowing wave lines, revealed left→right then alive ───
                waves.forEachIndexed { i, spec ->
                    val fullWave = buildWavePath(spec, w, h, phaseFor(spec), amp)
                    val measure = waveMeasures[i]
                    measure.setPath(fullWave, false)
                    val traced = Path()
                    measure.getSegment(0f, measure.length * reveal, traced, true)
                    drawGlowingPath(
                        path = traced,
                        baseColor = spec.color,
                        strokeUnit = strokeUnit * spec.strokeWeight,
                        intensity = glow
                    )
                }

                // ── 3. Spark accents drifting along the midline crossings ──────────
                if (reveal > 0.35f) {
                    val sparkAlpha = ((reveal - 0.35f) / 0.65f).coerceIn(0f, 1f)
                    val sparkXs = listOf(0.28f, 0.5f, 0.72f)
                    val sparkColors = listOf(primary, white, tertiary)
                    sparkXs.forEachIndexed { i, xf ->
                        val angle = Math.toRadians((sparkDrift + i * 130).toDouble())
                        val bob = sin(angle).toFloat()
                        val cx = w * xf
                        val cy = h * 0.5f + bob * h * 0.03f
                        val r = (w * 0.006f) * (1f + 0.4f * bob) * glow
                        drawCircle(
                            color = sparkColors[i].copy(alpha = 0.32f * sparkAlpha),
                            radius = r * 3.4f,
                            center = Offset(cx, cy),
                            blendMode = BlendMode.Screen
                        )
                        drawCircle(
                            color = white.copy(alpha = 0.85f * sparkAlpha),
                            radius = r * 0.55f,
                            center = Offset(cx, cy),
                            blendMode = BlendMode.Screen
                        )
                    }
                }

                // ── 4. Frosted glass play button, centered, riding above the waves ──
                withTransform({
                    translate(w / 2f, h / 2f)
                    rotate(playRotation.value, pivot = Offset.Zero)
                    scale(playScale.value, playScale.value, pivot = Offset.Zero)
                    translate(-w / 2f, -h / 2f)
                }) {
                    val panelSize = w * 0.30f
                    val panelLeft = w / 2f - panelSize / 2f
                    val panelTop  = h / 2f - panelSize / 2f
                    val corner    = panelSize * 0.22f

                    val panelPath = Path().apply {
                        addRoundRect(
                            RoundRect(
                                left = panelLeft, top = panelTop,
                                right = panelLeft + panelSize, bottom = panelTop + panelSize,
                                cornerRadius = CornerRadius(corner, corner)
                            )
                        )
                    }

                    // Outer ambient bloom behind the glass so it lifts off the waves.
                    drawPath(
                        path = panelPath,
                        color = white.copy(alpha = 0.10f * glow),
                        style = Stroke(width = panelSize * 0.18f),
                        blendMode = BlendMode.Screen
                    )

                    // Frosted translucent glass backing with a diagonal sheen gradient.
                    drawPath(
                        path = panelPath,
                        brush = Brush.linearGradient(
                            0f   to white.copy(alpha = 0.14f),
                            0.45f to white.copy(alpha = 0.05f),
                            1f   to white.copy(alpha = 0.02f),
                            start = Offset(panelLeft, panelTop),
                            end   = Offset(panelLeft + panelSize, panelTop + panelSize)
                        ),
                        style = Fill
                    )
                    drawPath(
                        path = panelPath,
                        color = white.copy(alpha = 0.4f),
                        style = Stroke(width = panelSize * 0.012f)
                    )

                    // ── 5. Play triangle: translucent tri-color fill + glowing edge ──
                    val triW = panelSize * 0.42f
                    val triH = panelSize * 0.5f
                    val cx   = w / 2f
                    val cy   = h / 2f
                    val playPath = Path().apply {
                        moveTo(cx - triW * 0.32f, cy - triH / 2f)
                        lineTo(cx + triW * 0.62f, cy)
                        lineTo(cx - triW * 0.32f, cy + triH / 2f)
                        close()
                    }
                    playMeasure.setPath(playPath, true)
                    val playTraced = Path()
                    playMeasure.getSegment(0f, playMeasure.length * reveal, playTraced, true)

                    drawPath(
                        path = playPath,
                        brush = Brush.linearGradient(
                            0f   to primary.copy(alpha = 0.5f * reveal),
                            0.5f to white.copy(alpha = 0.35f * reveal),
                            1f   to tertiary.copy(alpha = 0.45f * reveal),
                            start = Offset(cx - triW / 2f, cy - triH / 2f),
                            end   = Offset(cx + triW / 2f, cy + triH / 2f)
                        ),
                        style = Fill,
                        blendMode = BlendMode.Screen
                    )
                    drawGlowingPath(
                        path = playTraced,
                        baseColor = white,
                        strokeUnit = strokeUnit * 0.9f,
                        intensity = glow
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // App name beneath the animation, styled to match the theme
            Text(
                text = "Dhwani",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp,
                    brush = Brush.horizontalGradient(
                        listOf(primary, secondary)
                    )
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Your Music, Your World",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                letterSpacing = 1.5.sp
            )
        }
    }
}