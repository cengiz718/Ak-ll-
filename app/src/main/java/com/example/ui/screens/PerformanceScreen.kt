package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.EngineSettingsEntity
import com.example.engine.BenchmarkResult
import com.example.engine.ContentUpdateState
import com.example.engine.DynamicQualityState
import com.example.engine.GraphicsProfile
import com.example.engine.LiveTelemetryState
import com.example.ui.components.FpsSparklineChart
import com.example.ui.components.MetricCardTile
import com.example.ui.components.tvFocusRing
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CoralWarn
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.MidnightBg

@Composable
fun PerformanceScreen(
    quality: DynamicQualityState,
    telemetry: LiveTelemetryState,
    settings: EngineSettingsEntity,
    benchmarkResult: BenchmarkResult?,
    updateState: ContentUpdateState,
    isBenchmarking: Boolean,
    onSetAutoProfile: (Boolean) -> Unit,
    onSelectProfile: (GraphicsProfile) -> Unit,
    onSetDynamicScaling: (Boolean) -> Unit,
    onSetThermalThrottle: (Boolean) -> Unit,
    onSetSoundEffects: (Boolean) -> Unit,
    onSetAutoUpdate: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenStore: () -> Unit,
    onSetTargetFpsOverride: (Int) -> Unit,
    onRunBenchmark: () -> Unit,
    onToggleStressTest: () -> Unit,
    onPurgeCache: () -> Unit,
    onResetDqs: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mem = telemetry.memorySnapshot
    val deviceRamPct = (mem?.deviceUsedPercent ?: 0) / 100f
    val heapPct = (mem?.appHeapPercent ?: 0) / 100f

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Performans & Telemetri",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = telemetry.lastActionLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (telemetry.simulatedStressActive || telemetry.thermalState.isThrottling) AmberSecondary else CyanPrimary,
                )
            }
        }

        // Live FPS Sparkline Card
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Speed, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Canlı FPS (Choreographer)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = "Hedef: ${quality.effectiveTargetFps} FPS",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberSecondary,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    FpsSparklineChart(
                        samples = telemetry.fpsHistory,
                        targetFps = quality.effectiveTargetFps,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MetricCardTile(
                            label = "Anlık",
                            value = "${telemetry.currentFps}",
                            sublabel = "${String.format("%.1f", telemetry.lastFrameMs)} ms",
                            accent = if (telemetry.currentFps >= quality.effectiveTargetFps * 0.8f) EmeraldOk else AmberSecondary,
                            modifier = Modifier.weight(1f),
                        )
                        MetricCardTile(
                            label = "Ortalama",
                            value = "${telemetry.avgFps}",
                            sublabel = "En düşük ${telemetry.minFps}",
                            accent = CyanPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        MetricCardTile(
                            label = "Atlanan",
                            value = "${telemetry.droppedFrames}",
                            sublabel = "GC: ${telemetry.gcPressureEvents}",
                            accent = if (telemetry.droppedFrames > 15) CoralWarn else EmeraldOk,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // RAM & Thermal Real-Time Breakdown
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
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
                            Icon(Icons.Rounded.Memory, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("RAM & Termal Durum", style = MaterialTheme.typography.titleSmall)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Thermostat,
                                contentDescription = null,
                                tint = if (telemetry.thermalState.isThrottling) CoralWarn else EmeraldOk,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = telemetry.thermalState.labelTr,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (telemetry.thermalState.isThrottling) CoralWarn else EmeraldOk,
                            )
                        }
                    }

                    // Device RAM bar
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Cihaz RAM Kullanımı", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "${mem?.let { it.deviceTotalMb - it.deviceAvailableMb } ?: 0} / ${mem?.deviceTotalMb ?: 0} MB (%${mem?.deviceUsedPercent ?: 0})",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanPrimary,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { deviceRamPct.coerceIn(0f, 1f) },
                            color = if (deviceRamPct > 0.85f) CrimsonAlert else CyanPrimary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )
                    }

                    // App Heap bar
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Uygulama Heap + Native", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "${mem?.appHeapUsedMb ?: 0}/${mem?.appHeapMaxMb ?: 0} MB (Native: ${mem?.nativeHeapMb ?: 0} MB)",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldOk,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { heapPct.coerceIn(0f, 1f) },
                            color = if (heapPct > 0.82f) CoralWarn else EmeraldOk,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )
                    }

                    // Hardware specs row
                    Text(
                        text = "${mem?.glEsVersion ?: "GLES"} • ${mem?.textureCompressionLabel ?: ""} • ${mem?.cpuCores ?: 0} çekirdek • ${mem?.androidVersionLabel ?: ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Dynamic Quality Scaling (DQS) Ladder Card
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Dinamik Kalite Kademesi (DQS)", style = MaterialTheme.typography.titleSmall)
                        if (quality.degradationStep > 0) {
                            Text(
                                text = "Sıfırla",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanPrimary,
                                modifier = Modifier
                                    .clickable { onResetDqs() }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Text(
                        text = "${quality.stepLabelTr} • Neden: ${quality.activeReason}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (quality.degradationStep == 0) EmeraldOk else AmberSecondary,
                    )

                    val steps = listOf(
                        "1. Grafik kalitesi düşür (LOD-${quality.effectivePolyLevel})",
                        "2. Partikülleri azalt (maks ${quality.effectiveMaxParticles})",
                        "3. Gölge kalitesi (${if (quality.effectiveShadows) "Açık" else "Kapalı"})",
                        "4. Render çözünürlüğü (%${(quality.effectiveRenderScale * 100).toInt()})",
                        "5. Ek animasyonlar (${if (quality.effectiveSecondaryAnims) "Açık" else "Kapalı"})",
                    )
                    steps.forEachIndexed { idx, label ->
                        val active = quality.degradationStep >= (idx + 1)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = if (active) AmberSecondary else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(5.dp),
                                modifier = Modifier.size(10.dp),
                            ) {}
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (active) AmberSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Actions: Benchmark, Cache Purge, Stress Test
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onRunBenchmark,
                    enabled = !isBenchmarking,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanPrimary,
                        contentColor = MidnightBg,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("perf_benchmark_button"),
                ) {
                    if (isBenchmarking) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MidnightBg)
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Mikro-Test", style = MaterialTheme.typography.labelLarge)
                    }
                }
                OutlinedButton(
                    onClick = onPurgeCache,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("perf_purge_button"),
                ) {
                    Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Temizle", style = MaterialTheme.typography.labelLarge)
                }
            }
            if (benchmarkResult != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Son test: ${benchmarkResult.summary}",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldOk,
                )
            }
        }

        item {
            OutlinedButton(
                onClick = onToggleStressTest,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (telemetry.simulatedStressActive) CrimsonAlert else CoralWarn.copy(alpha = 0.7f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("perf_stress_toggle_button"),
            ) {
                Icon(
                    Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = if (telemetry.simulatedStressActive) CrimsonAlert else CoralWarn,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (telemetry.simulatedStressActive) {
                        "Stres Testini Durdur (Simülasyon Aktif)"
                    } else {
                        "Darboğaz Stres Testini Simüle Et (Yerel)"
                    },
                    color = if (telemetry.simulatedStressActive) CrimsonAlert else CoralWarn,
                )
            }
        }

        // Graphics Profile Selection
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoMode, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Otomatik RAM Profili", style = MaterialTheme.typography.titleSmall)
                }
                Switch(
                    checked = settings.autoProfile,
                    onCheckedChange = onSetAutoProfile,
                    colors = SwitchDefaults.colors(checkedThumbColor = MidnightBg, checkedTrackColor = CyanPrimary),
                    modifier = Modifier.testTag("switch_auto_profile"),
                )
            }
        }

        items(GraphicsProfile.entries.size, key = { GraphicsProfile.entries[it].key }) { idx ->
            val profile = GraphicsProfile.entries[idx]
            val selected = quality.baseProfile == profile
            Surface(
                color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = if (selected) 1.6.dp else 1.dp,
                    color = if (selected) CyanPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectProfile(profile) }
                    .testTag("profile_card_${profile.key}"),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${profile.displayName} (${profile.ramRangeLabel})",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selected) CyanPrimary else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${profile.targetFps} FPS • ${profile.assetCacheBudgetMb} MB",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberSecondary,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = profile.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // FPS Target Override & Toggles
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Akıllı FPS & Koruma Ayarları", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "Oto", 30 to "30", 45 to "45", 60 to "60").forEach { (fps, label) ->
                            FilterChip(
                                selected = settings.targetFpsOverride == fps,
                                onClick = { onSetTargetFpsOverride(fps) },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = CyanPrimary,
                                ),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Otomatik Kalite Düşürme (DQS)", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = settings.dynamicScalingEnabled, onCheckedChange = onSetDynamicScaling)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Termal Enerji Dengeleme", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = settings.thermalThrottleEnabled, onCheckedChange = onSetThermalThrottle)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Dinamik Tıklama & Oyun Sesleri", style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(checked = settings.soundEffectsEnabled, onCheckedChange = onSetSoundEffects)
                    }
                }
            }
        }

        // Auto-Update Card (Google Play Creator Program compliant — no REQUEST_INSTALL_PACKAGES)
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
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
                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Otomatik Güncelleme & İçerik", style = MaterialTheme.typography.titleSmall)
                        }
                        Text(
                            text = "v${updateState.appVersion} • ${updateState.contentPackVersion}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldOk,
                        )
                    }
                    Text(
                        text = updateState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Açılışta Otomatik Kontrol", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = settings.autoUpdateEnabled, onCheckedChange = onSetAutoUpdate)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onCheckUpdates,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .tvFocusRing(RoundedCornerShape(12.dp))
                                .testTag("perf_check_updates_button"),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Kontrol Et")
                        }
                        OutlinedButton(
                            onClick = onOpenStore,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .tvFocusRing(RoundedCornerShape(12.dp))
                                .testTag("perf_open_store_button"),
                        ) {
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Mağaza")
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(10.dp)) }
    }
}
