package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.VioletAccent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Android TV / Xiaomi Mi Box kumanda D-pad odağını belirginleştiren
 * yüksek kontrastlı odak çerçevesi + ölçek büyümesi + yaylı tıklama efekti.
 */
fun Modifier.tvFocusableAction(
    shape: Shape = RoundedCornerShape(16.dp),
    focusBorderColor: Color? = null,
    focusScale: Float = 1.035f,
    pressScale: Float = 0.95f,
    focusBorderWidth: Dp = 3.dp,
    onSound: (() -> Unit)? = null,
    onClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var isFocused by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val resolvedFocusColor = focusBorderColor ?: MaterialTheme.colorScheme.secondary

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> pressScale
            isFocused -> focusScale
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "tv_focus_scale",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused) focusBorderWidth else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "tv_focus_border",
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .then(
            if (isFocused) {
                Modifier
                    .shadow(elevation = 10.dp, shape = shape, ambientColor = resolvedFocusColor, spotColor = resolvedFocusColor)
                    .border(borderWidth, resolvedFocusColor, shape)
            } else {
                Modifier
            }
        )
        .onFocusChanged { state ->
            isFocused = state.isFocused
        }
        .focusable(interactionSource = interactionSource)
        .clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSound?.invoke()
                onClick()
            },
        )
}

/**
 * Yalnızca odak çerçevesi (Button/Surface gibi zaten clickable olan bileşenler için).
 */
fun Modifier.tvFocusRing(
    shape: Shape = RoundedCornerShape(14.dp),
    borderColor: Color? = null,
): Modifier = composed {
    var isFocused by remember { mutableStateOf(false) }
    val resolvedColor = borderColor ?: MaterialTheme.colorScheme.secondary
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.045f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "ring_scale",
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .then(
            if (isFocused) {
                Modifier
                    .shadow(8.dp, shape = shape, ambientColor = resolvedColor, spotColor = resolvedColor)
                    .border(3.dp, resolvedColor, shape)
            } else {
                Modifier
            }
        )
        .onFocusChanged { isFocused = it.isFocused }
}

/**
 * Dokunma hissi + yaylı (spring) basma animasyonu sağlayan modifier (kısa yol).
 */
fun Modifier.bouncyClickable(
    scaleDown: Float = 0.94f,
    enableHaptic: Boolean = true,
    onSound: (() -> Unit)? = null,
    onClick: () -> Unit,
): Modifier = tvFocusableAction(
    pressScale = scaleDown,
    onSound = if (enableHaptic) onSound else onSound,
    onClick = onClick,
)

enum class BurstStyle { SPARK, CONFETTI, ERROR_RING }

data class BurstEvent(
    val id: Long,
    val style: BurstStyle,
    val color: Color = CyanPrimary,
)

/**
 * Önceden tahsis edilmiş sıfır-GC patlama/konfeti efekt katmanı.
 */
@Composable
fun BurstFxOverlay(
    event: BurstEvent?,
    maxParticles: Int = 36,
    modifier: Modifier = Modifier,
) {
    val capacity = 48
    val px = remember { FloatArray(capacity) }
    val py = remember { FloatArray(capacity) }
    val vx = remember { FloatArray(capacity) }
    val vy = remember { FloatArray(capacity) }
    val pSize = remember { FloatArray(capacity) }
    val pColor = remember { Array(capacity) { CyanPrimary } }
    var ageMs by remember { mutableLongStateOf(9999L) }
    var activeCount by remember { mutableLongStateOf(0L) }
    val palette = remember { arrayOf(CyanPrimary, AmberSecondary, EmeraldOk, VioletAccent, Color.White) }

    LaunchedEffect(event?.id) {
        val ev = event ?: return@LaunchedEffect
        val count = maxParticles.coerceIn(6, capacity)
        activeCount = count.toLong()
        for (i in 0 until count) {
            val angle = (i.toDouble() / count.toDouble()) * 2.0 * PI + (ev.id % 7) * 0.13
            val speed = when (ev.style) {
                BurstStyle.CONFETTI -> 0.45f + (i % 5) * 0.18f
                BurstStyle.ERROR_RING -> 0.32f + (i % 3) * 0.08f
                BurstStyle.SPARK -> 0.38f + (i % 4) * 0.14f
            }
            px[i] = 0.5f
            py[i] = if (ev.style == BurstStyle.CONFETTI) 0.32f else 0.46f
            vx[i] = cos(angle).toFloat() * speed
            vy[i] = sin(angle).toFloat() * speed - (if (ev.style == BurstStyle.CONFETTI) 0.25f else 0.05f)
            pSize[i] = if (ev.style == BurstStyle.CONFETTI) (6f + (i % 4) * 2.5f) else (4.5f + (i % 3) * 2.2f)
            pColor[i] = if (ev.style == BurstStyle.CONFETTI) palette[i % palette.size] else ev.color
        }

        val startNs = System.nanoTime()
        var lastNs = startNs
        ageMs = 0L
        while (ageMs < 950L) {
            withFrameNanos { nowNs ->
                val dt = ((nowNs - lastNs) / 1_000_000_000f).coerceIn(0f, 0.04f)
                lastNs = nowNs
                ageMs = (nowNs - startNs) / 1_000_000L
                val gravity = if (ev.style == BurstStyle.CONFETTI) 0.95f else 0.28f
                for (i in 0 until count) {
                    vy[i] += gravity * dt
                    px[i] += vx[i] * dt
                    py[i] += vy[i] * dt
                }
            }
        }
        activeCount = 0L
    }

    if (activeCount <= 0L) return

    val fade = (1f - (ageMs.toFloat() / 950f)).coerceIn(0f, 1f)
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val count = activeCount.toInt()
        for (i in 0 until count) {
            drawCircle(
                color = pColor[i].copy(alpha = fade * 0.92f),
                radius = pSize[i] * (0.55f + fade * 0.5f),
                center = Offset(px[i] * w, py[i] * h),
            )
        }
    }
}
