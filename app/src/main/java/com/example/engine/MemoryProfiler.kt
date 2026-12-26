package com.example.engine

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Debug
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin

data class MemorySnapshot(
    val deviceTotalMb: Long,
    val deviceAvailableMb: Long,
    val deviceUsedPercent: Int,
    val isLowMemory: Boolean,
    val appHeapUsedMb: Int,
    val appHeapMaxMb: Int,
    val appHeapPercent: Int,
    val nativeHeapMb: Int,
    val recommendedProfile: GraphicsProfile,
    val glEsVersion: String,
    val textureCompressionLabel: String,
    val isLowRamDeviceFlag: Boolean,
    val cpuCores: Int,
    val androidVersionLabel: String,
)

data class BenchmarkResult(
    val score: Int,
    val durationMs: Long,
    val matrixOpsPerMs: Int,
    val recommendedProfile: GraphicsProfile,
    val summary: String,
)

/**
 * Gerçek Android ActivityManager / Runtime / NativeHeap üzerinden RAM ve donanım analizi.
 */
class MemoryProfiler(context: Context) {
    private val appContext = context.applicationContext
    private val activityManager = appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager

    fun captureSnapshot(benchmarkScore: Int = 0): MemorySnapshot {
        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)

        val totalMb = (memInfo.totalMem / BYTES_PER_MB).coerceAtLeast(1024L)
        val availMb = (memInfo.availMem / BYTES_PER_MB).coerceAtLeast(0L)
        val usedDevicePercent = (((totalMb - availMb).toFloat() / totalMb.toFloat()) * 100f)
            .toInt().coerceIn(0, 100)

        val rt = Runtime.getRuntime()
        val heapMaxBytes = rt.maxMemory().coerceAtLeast(1L)
        val heapUsedBytes = (rt.totalMemory() - rt.freeMemory()).coerceAtLeast(0L)
        val heapUsedMb = (heapUsedBytes / BYTES_PER_MB).toInt()
        val heapMaxMb = (heapMaxBytes / BYTES_PER_MB).toInt()
        val heapPercent = ((heapUsedBytes.toFloat() / heapMaxBytes.toFloat()) * 100f)
            .toInt().coerceIn(0, 100)

        val nativeMb = (Debug.getNativeHeapAllocatedSize() / BYTES_PER_MB).toInt()
        val isLowRamFlag = activityManager?.isLowRamDevice ?: false
        val glEs = activityManager?.deviceConfigurationInfo?.glEsVersion ?: "2.0"
        val glMajor = glEs.substringBefore(".").toIntOrNull() ?: 2
        val texLabel = if (glMajor >= 3) {
            "ASTC destekli (yedek: ETC2)"
        } else {
            "ETC2 uyumlu mod"
        }

        val ramProfile = if (isLowRamFlag) {
            GraphicsProfile.ULTRA_LOW
        } else {
            GraphicsProfile.fromTotalRamMb(totalMb)
        }

        val calibratedProfile = adjustWithBenchmark(ramProfile, benchmarkScore, isLowRamFlag)

        return MemorySnapshot(
            deviceTotalMb = totalMb,
            deviceAvailableMb = availMb,
            deviceUsedPercent = usedDevicePercent,
            isLowMemory = memInfo.lowMemory || usedDevicePercent >= 88 || heapPercent >= 85,
            appHeapUsedMb = heapUsedMb,
            appHeapMaxMb = heapMaxMb,
            appHeapPercent = heapPercent,
            nativeHeapMb = nativeMb,
            recommendedProfile = calibratedProfile,
            glEsVersion = "GLES $glEs",
            textureCompressionLabel = texLabel,
            isLowRamDeviceFlag = isLowRamFlag,
            cpuCores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1),
            androidVersionLabel = "Android ${Build.VERSION.RELEASE ?: Build.VERSION.SDK_INT}",
        )
    }

    private fun adjustWithBenchmark(
        ramProfile: GraphicsProfile,
        benchmarkScore: Int,
        isLowRamFlag: Boolean,
    ): GraphicsProfile {
        if (benchmarkScore <= 0 || isLowRamFlag) return ramProfile
        return when {
            benchmarkScore < 350 -> GraphicsProfile.ULTRA_LOW
            benchmarkScore < 650 -> minOf(ramProfile, GraphicsProfile.LOW)
            benchmarkScore < 950 -> minOf(ramProfile, GraphicsProfile.STANDARD)
            else -> ramProfile
        }
    }

    /**
     * Ana iş parçacığını bloke etmeden hafif CPU matris + trigonometri mikro-benchmark'ı.
     */
    suspend fun runCalibrationBenchmark(): BenchmarkResult = withContext(Dispatchers.Default) {
        val iterations = 48_000
        var acc = 0.0
        val startNs = System.nanoTime()
        var i = 1
        while (i <= iterations) {
            val angle = i * 0.0017
            acc += sin(angle) * cos(angle * 0.5)
            i++
        }
        val elapsedNs = (System.nanoTime() - startNs).coerceAtLeast(1L)
        val elapsedMs = (elapsedNs / 1_000_000L).coerceAtLeast(1L)
        val opsPerMs = (iterations / elapsedMs).toInt().coerceAtLeast(1)

        // Normalize to 150..1200 score band (avoid dead-code elimination using acc)
        val guard = if (acc > 1e9) 1 else 0
        val rawScore = (opsPerMs / 6 + guard).coerceIn(180, 1200)

        val snap = captureSnapshot(benchmarkScore = 0)
        val profile = adjustWithBenchmark(snap.recommendedProfile, rawScore, snap.isLowRamDeviceFlag)

        BenchmarkResult(
            score = rawScore,
            durationMs = elapsedMs,
            matrixOpsPerMs = opsPerMs,
            recommendedProfile = profile,
            summary = "Skor: $rawScore • Süre: ${elapsedMs}ms • Önerilen: ${profile.displayName}",
        )
    }

    companion object {
        const val BYTES_PER_MB = 1024L * 1024L
    }
}
