package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.TelemetryEventEntity
import com.example.engine.AssetPipelineState
import com.example.engine.LiveTelemetryState
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CoralWarn
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.MidnightBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class DeviceMatrixRow(
    val name: String,
    val profileTarget: String,
    val fpsTarget: String,
    val status: String,
)

@Composable
fun TestsAndAssetsScreen(
    assetState: AssetPipelineState,
    telemetry: LiveTelemetryState,
    events: List<TelemetryEventEntity>,
    onAggressivePurge: () -> Unit,
    onClearLogs: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val budgetPct = if (assetState.cacheBudgetKb > 0) {
        (assetState.residentKb.toFloat() / assetState.cacheBudgetKb.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val deviceMatrix = listOf(
        DeviceMatrixRow("2 GB RAM Android", "Ultra Düşük RAM", "30 FPS", "Saha testi bekliyor"),
        DeviceMatrixRow("3 GB RAM Android", "Düşük RAM", "30 FPS", "Saha testi bekliyor"),
        DeviceMatrixRow("4 GB RAM Android", "Standart RAM", "45–60 FPS", "Saha testi bekliyor"),
        DeviceMatrixRow("6 GB+ RAM Android", "Yüksek RAM", "60 FPS", "Saha testi bekliyor"),
        DeviceMatrixRow("Düşük Android TV", "Ultra Düşük / Düşük", "30 FPS", "Saha testi bekliyor"),
        DeviceMatrixRow("Xiaomi Mi Box", "Düşük RAM (ETC2/ASTC)", "30 FPS", "Saha testi bekliyor"),
    )

    val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Varlık Akışı & Testler",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Addressables mimarisiyle isteğe bağlı yükleme, anlık boşaltma ve darboğaz günlüğü",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Addressables Pipeline Summary Card
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Varlık Akış Hattı (Addressables)", style = MaterialTheme.typography.titleSmall)
                        }
                        Surface(
                            color = if (assetState.leakedHandleCount == 0) EmeraldOk.copy(alpha = 0.18f) else CrimsonAlert.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "Sızıntı: ${assetState.leakedHandleCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (assetState.leakedHandleCount == 0) EmeraldOk else CrimsonAlert,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Bellekte: ${assetState.residentKb} / ${assetState.cacheBudgetKb} KB",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanPrimary,
                        )
                        Text(
                            text = "Doku: ${assetState.textureFormat}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberSecondary,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { budgetPct },
                        color = CyanPrimary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                    )

                    Text(
                        text = "Toplam yüklenen: ${assetState.totalLoadedSinceStart} • Boşaltılan: ${assetState.totalPurgedSinceStart} (${assetState.totalFreedKbSinceStart} KB)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    val report = assetState.lastPurgeReport
                    if (report != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    if (report.leakDetected) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (report.leakDetected) CrimsonAlert else EmeraldOk,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Son çıkış temizliği (${report.sessionKey}): ${report.releasedCount} handle, ${report.freedKb} KB boşaltıldı.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    if (assetState.activeEntries.isNotEmpty()) {
                        assetState.activeEntries.forEach { entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${entry.group.labelTr} (${entry.formatLabel})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "ref=${entry.refCount} • ${entry.estimatedKb} KB",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanPrimary,
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Şu anda bellekte açık oyun sahnesi yok (sıfır gereksiz yük).",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldOk,
                        )
                    }

                    Button(
                        onClick = onAggressivePurge,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanPrimary,
                            contentColor = MidnightBg,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("tests_aggressive_purge_button"),
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Tüm Aktif Varlıkları Boşalt")
                    }
                }
            }
        }

        // Real-Device Verification Matrix (Honest status — no fabricated 60-min guarantees!)
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = AmberSecondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Gerçek Cihaz Test Matrisi", style = MaterialTheme.typography.titleSmall)
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Bu oturum çalışma süresi: ${telemetry.uptimeSeconds} sn. Gerçek fiziksel cihazlarda 60 dakikalık kesintisiz test tamamlanmadan donanım performans garantisi verilmez.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberSecondary,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                    deviceMatrix.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(row.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                Text("${row.profileTarget} • Hedef ${row.fpsTarget}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = CoralWarn, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(row.status, style = MaterialTheme.typography.labelSmall, color = CoralWarn)
                            }
                        }
                    }
                }
            }
        }

        // Bottleneck & Recovery Event Log Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Otomatik Darboğaz Günlüğü (${events.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                OutlinedButton(
                    onClick = onClearLogs,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("tests_clear_logs_button"),
                ) {
                    Text("Temizle", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        if (events.isEmpty()) {
            item {
                Text(
                    text = "Henüz kaydedilen darboğaz veya olay yok.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(events, key = { it.id }) { ev ->
                val badgeColor = when (ev.severity) {
                    "CRITICAL" -> CrimsonAlert
                    "WARN" -> AmberSecondary
                    else -> CyanPrimary
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "[${ev.category}] ${ev.title}",
                                style = MaterialTheme.typography.labelMedium,
                                color = badgeColor,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = timeFmt.format(Date(ev.timestamp)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = ev.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(10.dp)) }
    }
}
