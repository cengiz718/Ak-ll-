package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.engine.LiveTelemetryState
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CoralWarn
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldOk

@Composable
fun TelemetryHudStrip(
    telemetry: LiveTelemetryState,
    targetFps: Int,
    profileLabel: String,
    modifier: Modifier = Modifier,
) {
    val fpsColor = when {
        telemetry.currentFps >= (targetFps * 0.85f) -> EmeraldOk
        telemetry.currentFps >= (targetFps * 0.65f) -> AmberSecondary
        else -> CrimsonAlert
    }
    val ramPct = telemetry.memorySnapshot?.deviceUsedPercent ?: 0
    val ramColor = when {
        ramPct >= 85 -> CrimsonAlert
        ramPct >= 70 -> CoralWarn
        else -> CyanPrimary
    }
    val thermalColor = when {
        telemetry.thermalState.code >= 3 -> CrimsonAlert
        telemetry.thermalState.isThrottling -> CoralWarn
        else -> EmeraldOk
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Speed, contentDescription = null, tint = fpsColor, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "${telemetry.currentFps}/$targetFps FPS",
                    style = MaterialTheme.typography.labelMedium,
                    color = fpsColor,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Memory, contentDescription = null, tint = ramColor, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "%$ramPct RAM",
                    style = MaterialTheme.typography.labelMedium,
                    color = ramColor,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Thermostat, contentDescription = null, tint = thermalColor, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = telemetry.thermalState.labelTr,
                    style = MaterialTheme.typography.labelSmall,
                    color = thermalColor,
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = profileLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                )
            }
        }
    }
}

@Composable
fun FpsSparklineChart(
    samples: List<Float>,
    targetFps: Int,
    modifier: Modifier = Modifier,
) {
    val lineColor = CyanPrimary
    val targetColor = AmberSecondary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp),
    ) {
        val w = size.width
        val h = size.height
        val maxVal = maxOf(65f, targetFps.toFloat() + 10f)

        // Horizontal reference lines
        drawLine(gridColor, Offset(0f, h * 0.25f), Offset(w, h * 0.25f), strokeWidth = 1f)
        drawLine(gridColor, Offset(0f, h * 0.65f), Offset(w, h * 0.65f), strokeWidth = 1f)

        // Target FPS dashed threshold line
        val targetY = h - (targetFps / maxVal).coerceIn(0f, 1f) * h
        drawLine(
            color = targetColor.copy(alpha = 0.85f),
            start = Offset(0f, targetY),
            end = Offset(w, targetY),
            strokeWidth = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
        )

        if (samples.size < 2) return@Canvas

        val stepX = w / (samples.size - 1).toFloat()
        val strokePath = Path()
        val fillPath = Path()

        samples.forEachIndexed { idx, fps ->
            val x = idx * stepX
            val y = h - (fps / maxVal).coerceIn(0.04f, 0.98f) * h
            if (idx == 0) {
                strokePath.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                strokePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(w, h)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.30f), Color.Transparent),
                startY = 0f,
                endY = h,
            ),
        )
        drawPath(
            path = strokePath,
            color = lineColor,
            style = Stroke(width = 3.2f, cap = StrokeCap.Round),
        )
    }
}

@Composable
fun MetricCardTile(
    label: String,
    value: String,
    accent: Color,
    sublabel: String? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
            )
            if (sublabel != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = sublabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
