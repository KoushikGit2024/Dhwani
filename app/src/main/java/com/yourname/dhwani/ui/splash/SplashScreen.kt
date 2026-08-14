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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.yourname.dhwani.R
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

import com.yourname.dhwani.ui.components.WaveSpec
import com.yourname.dhwani.ui.components.buildWavePath
import com.yourname.dhwani.ui.components.closeToBaseline
import com.yourname.dhwani.ui.components.drawGlowingPath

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
    val fgColor   = MaterialTheme.colorScheme.onSurface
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
                    val body = closeToBaseline(wavePath, w, h)
                    drawPath(
                        path = body,
                        brush = Brush.verticalGradient(
                            0f to spec.color.copy(alpha = 0.22f * fillF),
                            0.5f to spec.secondaryColor.copy(alpha = 0.10f * fillF),
                            1f to Color.Transparent
                        ),
                        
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
                    val sparkColors = listOf(primary, fgColor, tertiary)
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
                            
                        )
                        drawCircle(
                            color = fgColor.copy(alpha = 0.85f * sparkAlpha),
                            radius = r * 0.55f,
                            center = Offset(cx, cy),
                            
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
                        color = fgColor.copy(alpha = 0.10f * glow),
                        style = Stroke(width = panelSize * 0.18f),
                        
                    )

                    // Frosted translucent glass backing with a diagonal sheen gradient.
                    drawPath(
                        path = panelPath,
                        brush = Brush.linearGradient(
                            0f   to fgColor.copy(alpha = 0.14f),
                            0.45f to fgColor.copy(alpha = 0.05f),
                            1f   to fgColor.copy(alpha = 0.02f),
                            start = Offset(panelLeft, panelTop),
                            end   = Offset(panelLeft + panelSize, panelTop + panelSize)
                        ),
                        style = Fill
                    )
                    drawPath(
                        path = panelPath,
                        color = fgColor.copy(alpha = 0.4f),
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
                            0.5f to fgColor.copy(alpha = 0.35f * reveal),
                            1f   to tertiary.copy(alpha = 0.45f * reveal),
                            start = Offset(cx - triW / 2f, cy - triH / 2f),
                            end   = Offset(cx + triW / 2f, cy + triH / 2f)
                        ),
                        style = Fill,
                        
                    )
                    drawGlowingPath(
                        path = playTraced,
                        baseColor = fgColor,
                        strokeUnit = strokeUnit * 0.9f,
                        intensity = glow
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // App name beneath the animation, styled to match the theme
            Text(
                text = "Dhwani",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily(Font(R.font.samarkan)),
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