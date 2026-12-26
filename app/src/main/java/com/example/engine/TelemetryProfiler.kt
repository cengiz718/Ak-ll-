package com.example.engine

import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.view.Choreographer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class BottleneckRecord(
    val category: String,
    val severity: String,
    val title: String,
    val detail: String,
    val ramUsedMb: Int,
    val fpsSnapshot: Int,
)

data class LiveTelemetryState(
    val currentFps: Int = 60,
    val avgFps: Int = 60,
    val minFps: Int = 60,
    val lastFrameMs: Float = 16.6f,
    val droppedFrames: Int = 0,
    val gcPressureEvents: Int = 0,
    val thermalState: ThermalStateLevel = ThermalStateLevel.NONE,
    val isPowerSaveMode: Boolean = false,
    val fpsHistory: List<Float> = emptyList(),
    val uptimeSeconds: Long = 0,
    val bottleneckCount: Int = 0,
    val lastActionLabel: String = "İzleme aktif",
    val simulatedStressActive: Boolean = false,
    val memorySnapshot: MemorySnapshot? = null,
)

/**
 * Gerçek zamanlı Choreographer FPS, Frame-Time, RAM ve PowerManager termal izleme motoru.
 * Eşikler aşıldığında otomatik darboğaz kaydı üretir ve Dinamik Kalite Ölçekleme (DQS) uygular.
 */
class TelemetryProfiler(
    context: Context,
    private val memoryProfiler: MemoryProfiler,
    private val onBottleneck: (BottleneckRecord) -> Unit,
    private val onRequestDegrade: (reason: String, targetStepDelta: Int) -> Unit,
) : Choreographer.FrameCallback {

    private val appContext = context.applicationContext
    private val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
    private var choreographer: Choreographer? = null
    private var isRunning = false

    private var startTimeMs = System.currentTimeMillis()
    private var lastFrameNs = 0L
    private var sampleAccumNs = 0L
    private var framesInWindow = 0
    private var droppedInSession = 0
    private var gcEvents = 0
    private var lastHeapMb = 0
    private var lastThermalLogMs = 0L
    private var lastFpsLogMs = 0L
    private var lastRamLogMs = 0L
    private var bottleneckCounter = 0
    private var consecutiveLowWindows = 0
    private var consecutiveHighWindows = 0
    private var targetFps = 60
    private var dynamicScalingEnabled = true
    private var thermalThrottleEnabled = true
    private var simulatedStress = false

    // Fixed ring buffer to avoid per-frame list churn
    private val historyBuf = FloatArray(HISTORY_SIZE) { 60f }
    private var historyIndex = 0
    private var historyFilled = false
    private var minFpsObserved = 60
    private var fpsSum = 0L
    private var fpsSamples = 0L

    private val _state = MutableStateFlow(LiveTelemetryState())
    val state: StateFlow<LiveTelemetryState> = _state.asStateFlow()

    fun start() {
        if (isRunning) return
        isRunning = true
        startTimeMs = System.currentTimeMillis()
        lastFrameNs = 0L
        sampleAccumNs = 0L
        framesInWindow = 0
        refreshMemoryAndThermal(forceEmit = true)
        choreographer = Choreographer.getInstance()
        choreographer?.postFrameCallback(this)
    }

    fun stop() {
        isRunning = false
        choreographer?.removeFrameCallback(this)
    }

    fun updatePolicy(
        targetFps: Int,
        dynamicScaling: Boolean,
        thermalThrottle: Boolean,
    ) {
        this.targetFps = targetFps.coerceIn(24, 120)
        this.dynamicScalingEnabled = dynamicScaling
        this.thermalThrottleEnabled = thermalThrottle
    }

    fun setSimulatedStress(enabled: Boolean) {
        simulatedStress = enabled
        if (enabled) {
            bottleneckCounter += 1
            onBottleneck(
                BottleneckRecord(
                    category = "RAM",
                    severity = "WARN",
                    title = "Stres Testi Başlatıldı",
                    detail = "Düşük bellek ve FPS düşüşü senaryosu yerel olarak simüle ediliyor.",
                    ramUsedMb = _state.value.memorySnapshot?.appHeapUsedMb ?: 0,
                    fpsSnapshot = _state.value.currentFps,
                )
            )
            if (dynamicScalingEnabled) {
                onRequestDegrade("Simüle edilmiş darboğaz testi", +2)
            }
        } else {
            consecutiveHighWindows = 0
        }
        refreshMemoryAndThermal(forceEmit = true)
    }

    fun resetSessionStats() {
        minFpsObserved = targetFps
        droppedInSession = 0
        gcEvents = 0
        fpsSum = 0
        fpsSamples = 0
        bottleneckCounter = 0
        refreshMemoryAndThermal(forceEmit = true)
    }

    fun refreshMemoryAndThermal(forceEmit: Boolean = false) {
        val mem = memoryProfiler.captureSnapshot()
        val thermal = readThermalState()
        val powerSave = powerManager?.isPowerSaveMode ?: false
        val now = System.currentTimeMillis()

        // Heuristic GC pressure check (heap dropped > 12 MB abruptly)
        if (lastHeapMb > 0 && lastHeapMb - mem.appHeapUsedMb >= 12) {
            gcEvents += 1
        }
        lastHeapMb = mem.appHeapUsedMb

        if (mem.isLowMemory && now - lastRamLogMs > LOG_COOLDOWN_MS) {
            lastRamLogMs = now
            bottleneckCounter += 1
            onBottleneck(
                BottleneckRecord(
                    category = "RAM",
                    severity = "CRITICAL",
                    title = "Yüksek Bellek Basıncı",
                    detail = "Cihaz RAM kullanımı %${mem.deviceUsedPercent}, uygulama heap ${mem.appHeapUsedMb}/${mem.appHeapMaxMb} MB.",
                    ramUsedMb = mem.appHeapUsedMb,
                    fpsSnapshot = _state.value.currentFps,
                )
            )
            if (dynamicScalingEnabled) {
                onRequestDegrade("Kritik RAM eşiği aşıldı", +1)
            }
        }

        if (thermalThrottleEnabled && thermal.isThrottling && now - lastThermalLogMs > LOG_COOLDOWN_MS) {
            lastThermalLogMs = now
            bottleneckCounter += 1
            onBottleneck(
                BottleneckRecord(
                    category = "THERMAL",
                    severity = if (thermal.code >= 3) "CRITICAL" else "WARN",
                    title = "Termal Kısıtlama: ${thermal.labelTr}",
                    detail = "Enerji ve ısı dengesi için grafik yükü otomatik düşürülüyor.",
                    ramUsedMb = mem.appHeapUsedMb,
                    fpsSnapshot = _state.value.currentFps,
                )
            )
            if (dynamicScalingEnabled) {
                onRequestDegrade("Termal uyarı: ${thermal.labelTr}", +1)
            }
        }

        if (forceEmit) {
            emitSnapshot(mem, thermal, powerSave, _state.value.currentFps, _state.value.lastFrameMs)
        }
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!isRunning) return

        if (lastFrameNs > 0L) {
            val dtNs = frameTimeNanos - lastFrameNs
            val frameMs = (dtNs / 1_000_000f).coerceIn(1f, 250f)
            sampleAccumNs += dtNs
            framesInWindow += 1

            val budgetMs = (1000f / targetFps.toFloat()) * 1.45f
            if (frameMs > budgetMs) {
                droppedInSession += 1
            }

            if (sampleAccumNs >= WINDOW_NS) {
                val realFps = ((framesInWindow * 1_000_000_000.0) / sampleAccumNs.toDouble())
                    .toInt()
                    .coerceIn(1, 120)
                val reportedFps = if (simulatedStress) {
                    (targetFps * 0.58f).toInt().coerceAtLeast(14)
                } else {
                    realFps
                }

                historyBuf[historyIndex] = reportedFps.toFloat()
                historyIndex = (historyIndex + 1) % HISTORY_SIZE
                if (historyIndex == 0) historyFilled = true

                fpsSum += reportedFps
                fpsSamples += 1
                if (reportedFps < minFpsObserved) minFpsObserved = reportedFps

                val mem = memoryProfiler.captureSnapshot()
                val thermal = readThermalState()
                val powerSave = powerManager?.isPowerSaveMode ?: false
                evaluateFpsThresholds(reportedFps, mem, thermal)
                emitSnapshot(mem, thermal, powerSave, reportedFps, frameMs)

                sampleAccumNs = 0L
                framesInWindow = 0
            }
        }
        lastFrameNs = frameTimeNanos
        choreographer?.postFrameCallback(this)
    }

    private fun evaluateFpsThresholds(
        fps: Int,
        mem: MemorySnapshot,
        thermal: ThermalStateLevel,
    ) {
        val now = System.currentTimeMillis()
        val lowThreshold = (targetFps * 0.72f).toInt().coerceAtLeast(18)
        val recoverThreshold = (targetFps * 0.92f).toInt()

        if (fps < lowThreshold) {
            consecutiveLowWindows += 1
            consecutiveHighWindows = 0
            if (consecutiveLowWindows >= 2 && dynamicScalingEnabled && now - lastFpsLogMs > LOG_COOLDOWN_MS) {
                lastFpsLogMs = now
                bottleneckCounter += 1
                onBottleneck(
                    BottleneckRecord(
                        category = "FPS",
                        severity = "WARN",
                        title = "Düşük FPS Algılandı ($fps FPS)",
                        detail = "Hedef $targetFps FPS altında çalışılıyor. Otomatik DQS kademesi uygulanıyor.",
                        ramUsedMb = mem.appHeapUsedMb,
                        fpsSnapshot = fps,
                    )
                )
                onRequestDegrade("FPS düştü ($fps/$targetFps)", +1)
                consecutiveLowWindows = 0
            }
        } else if (fps >= recoverThreshold && !thermal.isThrottling && !mem.isLowMemory && !simulatedStress) {
            consecutiveHighWindows += 1
            consecutiveLowWindows = 0
            if (consecutiveHighWindows >= 6 && dynamicScalingEnabled) {
                onRequestDegrade("Performans kararlı, kalite yükseltiliyor", -1)
                consecutiveHighWindows = 0
            }
        }
    }

    private fun readThermalState(): ThermalStateLevel {
        if (simulatedStress) return ThermalStateLevel.MODERATE
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val status = powerManager?.currentThermalStatus ?: 0
            ThermalStateLevel.fromPowerManagerStatus(status)
        } else {
            ThermalStateLevel.UNKNOWN
        }
    }

    private fun emitSnapshot(
        mem: MemorySnapshot,
        thermal: ThermalStateLevel,
        powerSave: Boolean,
        currentFps: Int,
        frameMs: Float,
    ) {
        val count = if (historyFilled) HISTORY_SIZE else historyIndex
        val list = ArrayList<Float>(count)
        val startIdx = if (historyFilled) historyIndex else 0
        for (i in 0 until count) {
            list.add(historyBuf[(startIdx + i) % HISTORY_SIZE])
        }
        val avg = if (fpsSamples > 0) (fpsSum / fpsSamples).toInt() else currentFps
        val uptimeSec = ((System.currentTimeMillis() - startTimeMs) / 1000L).coerceAtLeast(0L)
        val actionLabel = when {
            simulatedStress -> "Stres testi aktif • DQS koruma devrede"
            thermal.isThrottling -> "Isınma algılandı • Dengeleme aktif"
            mem.isLowMemory -> "Düşük bellek koruması aktif"
            currentFps < (targetFps * 0.72f).toInt() -> "FPS düşüşü izleniyor"
            else -> "Kararlı çalışma"
        }

        _state.value = LiveTelemetryState(
            currentFps = currentFps,
            avgFps = avg,
            minFps = minFpsObserved,
            lastFrameMs = frameMs,
            droppedFrames = droppedInSession,
            gcPressureEvents = gcEvents,
            thermalState = thermal,
            isPowerSaveMode = powerSave,
            fpsHistory = list,
            uptimeSeconds = uptimeSec,
            bottleneckCount = bottleneckCounter,
            lastActionLabel = actionLabel,
            simulatedStressActive = simulatedStress,
            memorySnapshot = mem,
        )
    }

    companion object {
        private const val HISTORY_SIZE = 36
        private const val WINDOW_NS = 700_000_000L // ~0.7s low-overhead telemetry tick
        private const val LOG_COOLDOWN_MS = 6_000L
    }
}
