package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.engine.DynamicQualityState
import com.example.engine.ParticlePool
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.SurfaceDark2
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Sıfır per-frame allocation hedefleyen özel 3D projeksiyonlu "Zeki Robot" sahnesi.
 * Aktif DynamicQualityState'e göre:
 * - Poligon / detay seviyesi (LOD 1..4)
 * - Partikül havuzu sınırı (ParticlePool)
 * - Gölgeler ve post-processing bloom aç/kapa
 * - Dudak senkronizasyonu yalnızca konuşma sırasında (isSpeaking = true) çalışır.
 */
@Composable
fun ZekiRobot3DCanvas(
    quality: DynamicQualityState,
    isSpeaking: Boolean,
    moodColor: Color = CyanPrimary,
    modifier: Modifier = Modifier,
    showHudBadge: Boolean = true,
) {
    val pool = remember { ParticlePool(capacity = 64) }
    val polyBufX = remember { FloatArray(6) }
    val polyBufY = remember { FloatArray(6) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(quality.effectiveMaxParticles) {
        pool.setActiveLimit(quality.effectiveMaxParticles)
    }

    LaunchedEffect(quality.effectiveTargetFps) {
        var lastNs = 0L
        var accumSec = 0f
        val minStepSec = 1f / quality.effectiveTargetFps.coerceIn(24, 60).toFloat()
        while (true) {
            withFrameNanos { frameNs ->
                if (lastNs > 0L) {
                    val dt = ((frameNs - lastNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    accumSec += dt
                    if (accumSec >= minStepSec) {
                        pool.step(accumSec, elapsedSec)
                        elapsedSec += accumSec
                        accumSec = 0f
                    }
                }
                lastNs = frameNs
            }
        }
    }

    val polyLevel = quality.effectivePolyLevel
    val shadows = quality.effectiveShadows
    val postFx = quality.effectivePostProcess
    val secAnim = quality.effectiveSecondaryAnims

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.48f
            val minDim = minOf(w, h)
            val bobOffset = sin(elapsedSec * if (secAnim) 2.2f else 1.1f) * minDim * (if (secAnim) 0.032f else 0.015f)
            val robotY = cy + bobOffset

            // Subtle atmospheric radial gradient background
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        moodColor.copy(alpha = if (postFx) 0.22f else 0.11f),
                        SurfaceDark2.copy(alpha = 0.65f),
                        MidnightBg,
                    ),
                    center = Offset(cx, robotY),
                    radius = minDim * 0.85f,
                )
            )

            // Perspective 3D ground grid (fewer lines on low profiles)
            val gridY = h * 0.80f
            val gridLines = if (polyLevel <= 1) 3 else 5
            val gridColor = moodColor.copy(alpha = 0.16f)
            for (i in 0 until gridLines) {
                val t = i.toFloat() / (gridLines - 1).coerceAtLeast(1)
                val y = gridY + t * (h - gridY) * 0.85f
                drawLine(gridColor, Offset(w * (0.12f - t * 0.08f), y), Offset(w * (0.88f + t * 0.08f), y), strokeWidth = 1.2f)
            }
            val rays = if (polyLevel <= 1) 4 else 7
            for (i in 0 until rays) {
                val xFrac = i.toFloat() / (rays - 1)
                val topX = cx + (xFrac - 0.5f) * w * 0.42f
                val botX = cx + (xFrac - 0.5f) * w * 1.05f
                drawLine(gridColor, Offset(topX, gridY), Offset(botX, h), strokeWidth = 1.2f)
            }

            // Ground contact shadow (only if shadows enabled)
            if (shadows) {
                val shadowScale = 1f - (bobOffset / (minDim * 0.12f)).coerceIn(-0.12f, 0.18f)
                drawOval(
                    color = Color.Black.copy(alpha = 0.42f),
                    topLeft = Offset(cx - minDim * 0.20f * shadowScale, gridY - minDim * 0.03f),
                    size = Size(minDim * 0.40f * shadowScale, minDim * 0.06f),
                )
            }

            // Back particles from pre-allocated pool
            val fov = minDim * 0.9f
            for (i in 0 until pool.capacity) {
                if (!pool.active[i] || pool.z[i] < 0f) continue
                val depth = (pool.z[i] + 3.2f).coerceAtLeast(1.2f)
                val px = cx + (pool.x[i] * fov) / depth
                val py = robotY + (pool.y[i] * fov * 0.72f) / depth
                val rad = (pool.size[i] * (if (postFx) 1.35f else 1.0f)) * (2.6f / depth)
                drawCircle(
                    color = if (i % 3 == 0) AmberSecondary.copy(alpha = pool.alpha[i]) else moodColor.copy(alpha = pool.alpha[i]),
                    radius = rad,
                    center = Offset(px, py),
                )
            }

            // Rotating orbital ring (disabled on ULTRA_LOW to minimize GPU overdraw)
            if (polyLevel >= 2) {
                val ringW = minDim * 0.66f
                val ringH = minDim * 0.18f
                val spin = if (secAnim) sin(elapsedSec * 1.4f) * 0.03f else 0f
                drawOval(
                    color = moodColor.copy(alpha = if (postFx) 0.55f else 0.30f),
                    topLeft = Offset(cx - ringW * 0.5f, robotY - ringH * (0.5f + spin) + minDim * 0.06f),
                    size = Size(ringW, ringH),
                    style = Stroke(width = if (postFx) 3.2f else 2f),
                )
            }

            // Zeki 3D Robot Body & Head
            val headW = minDim * 0.38f
            val headH = minDim * 0.27f
            val headTop = robotY - headH * 0.62f

            // Post-process halo bloom behind head
            if (postFx) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(moodColor.copy(alpha = 0.34f), Color.Transparent),
                        center = Offset(cx, headTop + headH * 0.5f),
                        radius = minDim * 0.34f,
                    ),
                    radius = minDim * 0.34f,
                    center = Offset(cx, headTop + headH * 0.5f),
                )
            }

            // Torso (faceted trapezoid for 3D low-poly feel)
            val torsoTopY = headTop + headH + minDim * 0.025f
            val torsoBotY = torsoTopY + minDim * 0.15f
            val torsoTopW = minDim * 0.20f
            val torsoBotW = minDim * 0.12f
            val torsoPath = Path().apply {
                moveTo(cx - torsoTopW * 0.5f, torsoTopY)
                lineTo(cx + torsoTopW * 0.5f, torsoTopY)
                lineTo(cx + torsoBotW * 0.5f, torsoBotY)
                lineTo(cx - torsoBotW * 0.5f, torsoBotY)
                close()
            }
            drawPath(
                path = torsoPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF475569), Color(0xFF1E293B)),
                    startY = torsoTopY,
                    endY = torsoBotY,
                ),
            )
            drawPath(torsoPath, color = moodColor.copy(alpha = 0.55f), style = Stroke(width = 1.6f))

            // Chest core diamond
            val coreY = (torsoTopY + torsoBotY) * 0.5f
            drawCircle(
                color = AmberSecondary,
                radius = minDim * 0.024f,
                center = Offset(cx, coreY),
            )

            // Thruster flames (animated only on secondaryAnimations)
            if (polyLevel >= 2) {
                val thrust = if (secAnim) 0.85f + 0.3f * sin(elapsedSec * 14f) else 0.75f
                drawCircle(
                    color = AmberSecondary.copy(alpha = 0.78f),
                    radius = minDim * 0.025f * thrust,
                    center = Offset(cx - torsoBotW * 0.3f, torsoBotY + minDim * 0.022f),
                )
                drawCircle(
                    color = AmberSecondary.copy(alpha = 0.78f),
                    radius = minDim * 0.025f * thrust,
                    center = Offset(cx + torsoBotW * 0.3f, torsoBotY + minDim * 0.022f),
                )
            }

            // Antenna
            val antSway = if (secAnim) sin(elapsedSec * 3.1f) * minDim * 0.015f else 0f
            val antTip = Offset(cx + antSway, headTop - minDim * 0.10f)
            drawLine(
                color = Color(0xFF64748B),
                start = Offset(cx, headTop),
                end = antTip,
                strokeWidth = 3.5f,
                cap = StrokeCap.Round,
            )
            drawCircle(color = AmberSecondary, radius = minDim * 0.024f, center = antTip)

            // Robot Head Shell (LOD 1 uses clean octagon/rounded rect, LOD 3-4 adds bevels & ear pods)
            if (polyLevel >= 3) {
                drawRoundRect(
                    color = Color(0xFF334155),
                    topLeft = Offset(cx - headW * 0.56f, headTop + headH * 0.28f),
                    size = Size(headW * 0.10f, headH * 0.42f),
                    cornerRadius = CornerRadius(10f, 10f),
                )
                drawRoundRect(
                    color = Color(0xFF334155),
                    topLeft = Offset(cx + headW * 0.46f, headTop + headH * 0.28f),
                    size = Size(headW * 0.10f, headH * 0.42f),
                    cornerRadius = CornerRadius(10f, 10f),
                )
            }

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF64748B), Color(0xFF1E293B)),
                    startY = headTop,
                    endY = headTop + headH,
                ),
                topLeft = Offset(cx - headW * 0.5f, headTop),
                size = Size(headW, headH),
                cornerRadius = CornerRadius(minDim * 0.06f, minDim * 0.06f),
            )
            drawRoundRect(
                color = moodColor.copy(alpha = 0.72f),
                topLeft = Offset(cx - headW * 0.5f, headTop),
                size = Size(headW, headH),
                cornerRadius = CornerRadius(minDim * 0.06f, minDim * 0.06f),
                style = Stroke(width = if (polyLevel >= 3) 2.5f else 1.6f),
            )

            // Visor screen
            val visorPadX = headW * 0.12f
            val visorPadY = headH * 0.20f
            val visorW = headW - visorPadX * 2f
            val visorH = headH - visorPadY * 2f
            val visorLeft = cx - visorW * 0.5f
            val visorTop = headTop + visorPadY
            drawRoundRect(
                color = Color(0xFF071020),
                topLeft = Offset(visorLeft, visorTop),
                size = Size(visorW, visorH),
                cornerRadius = CornerRadius(minDim * 0.032f, minDim * 0.032f),
            )

            // Eyes (subtle blink every ~4s when secondary animations enabled)
            val blinkPhase = if (secAnim && ((elapsedSec % 4.2f) > 4.02f)) 0.2f else 1f
            val eyeOffsetX = visorW * 0.22f
            val eyeY = visorTop + visorH * 0.42f
            val eyeRx = visorW * 0.11f
            val eyeRy = visorH * 0.16f * blinkPhase
            drawOval(
                color = moodColor,
                topLeft = Offset(cx - eyeOffsetX - eyeRx, eyeY - eyeRy),
                size = Size(eyeRx * 2f, (eyeRy * 2f).coerceAtLeast(3f)),
            )
            drawOval(
                color = moodColor,
                topLeft = Offset(cx + eyeOffsetX - eyeRx, eyeY - eyeRy),
                size = Size(eyeRx * 2f, (eyeRy * 2f).coerceAtLeast(3f)),
            )

            // Lip-sync equalizer (ONLY calculated & drawn when Zeki is actively speaking!)
            val mouthY = visorTop + visorH * 0.74f
            if (isSpeaking) {
                val bars = 5
                val barSpacing = visorW * 0.09f
                val startX = cx - barSpacing * (bars - 1) * 0.5f
                for (b in 0 until bars) {
                    val wave = 0.3f + 0.7f * kotlin.math.abs(sin(elapsedSec * 12f + b * 0.9f))
                    val bh = visorH * 0.19f * wave
                    drawLine(
                        color = EmeraldOk,
                        start = Offset(startX + b * barSpacing, mouthY - bh * 0.5f),
                        end = Offset(startX + b * barSpacing, mouthY + bh * 0.5f),
                        strokeWidth = 3.5f,
                        cap = StrokeCap.Round,
                    )
                }
            } else {
                drawLine(
                    color = moodColor.copy(alpha = 0.75f),
                    start = Offset(cx - visorW * 0.14f, mouthY),
                    end = Offset(cx + visorW * 0.14f, mouthY),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round,
                )
            }

            // Floating rotating 3D polyhedron crystal (LOD >= 3)
            if (polyLevel >= 3) {
                val angle = elapsedSec * 1.15f
                val orbitX = cx + cos(angle) * minDim * 0.36f
                val orbitY = robotY - minDim * 0.08f + sin(angle * 2f) * minDim * 0.05f
                val r = minDim * 0.05f
                val sides = if (polyLevel >= 4) 6 else 4
                for (s in 0 until sides) {
                    val a = angle + s * (2f * PI.toFloat() / sides)
                    polyBufX[s] = orbitX + cos(a) * r
                    polyBufY[s] = orbitY + sin(a) * r
                }
                for (s in 0 until sides) {
                    val next = (s + 1) % sides
                    drawLine(
                        color = AmberSecondary,
                        start = Offset(polyBufX[s], polyBufY[s]),
                        end = Offset(polyBufX[next], polyBufY[next]),
                        strokeWidth = 2.2f,
                    )
                }
            }

            // Front particles from pre-allocated pool
            for (i in 0 until pool.capacity) {
                if (!pool.active[i] || pool.z[i] >= 0f) continue
                val depth = (pool.z[i] + 3.2f).coerceAtLeast(1.2f)
                val px = cx + (pool.x[i] * fov) / depth
                val py = robotY + (pool.y[i] * fov * 0.72f) / depth
                val rad = (pool.size[i] * (if (postFx) 1.5f else 1.0f)) * (2.6f / depth)
                drawCircle(
                    color = if (i % 2 == 0) moodColor.copy(alpha = pool.alpha[i]) else AmberSecondary.copy(alpha = pool.alpha[i]),
                    radius = rad,
                    center = Offset(px, py),
                )
            }
        }

        if (showHudBadge) {
            Surface(
                color = MidnightBg.copy(alpha = 0.78f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
            ) {
                Text(
                    text = "LOD-$polyLevel • ${(quality.effectiveRenderScale * 100).toInt()}% • ${quality.effectiveMaxParticles}P",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}
