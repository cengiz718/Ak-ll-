package com.example

import android.app.Application
import android.content.ComponentCallbacks2
import android.content.Context
import android.util.Log
import com.example.data.local.AppDatabase
import com.example.data.local.AppRepository
import com.example.engine.AssetStreamingPipeline
import com.example.engine.MemoryProfiler
import com.example.engine.SoundFxEngine
import com.example.engine.TurkishVoiceEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * AKILLI ZEKA uygulama sınıfı: bellek uyarıları (ComponentCallbacks2),
 * güvenli çökme kaydı, prosedürel ses efektleri, Türkçe TTS ve varlık hattını yönetir.
 */
class AkilliZekaApp : Application() {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var repository: AppRepository
        private set
    lateinit var memoryProfiler: MemoryProfiler
        private set
    lateinit var assetPipeline: AssetStreamingPipeline
        private set
    lateinit var soundFx: SoundFxEngine
        private set
    lateinit var voiceEngine: TurkishVoiceEngine
        private set

    override fun onCreate() {
        super.onCreate()
        repository = AppRepository(AppDatabase.getInstance(this).appDao())
        memoryProfiler = MemoryProfiler(this)
        assetPipeline = AssetStreamingPipeline()
        soundFx = SoundFxEngine()
        voiceEngine = TurkishVoiceEngine(this)

        installSafeCrashRecorder()
        checkAndRecordPreviousCrash()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE ||
            level == ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN
        ) {
            val aggressive = level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL ||
                level >= ComponentCallbacks2.TRIM_MEMORY_COMPLETE
            val report = assetPipeline.purgeAllNonEssential(aggressive = aggressive)
            if (aggressive) {
                soundFx.releaseBuffers()
                voiceEngine.stop()
            }
            val mem = memoryProfiler.captureSnapshot()
            appScope.launch {
                repository.logTelemetry(
                    severity = if (aggressive) "CRITICAL" else "WARN",
                    category = "RAM",
                    title = "Sistem Bellek Uyarısı (Seviye $level)",
                    detail = "${report.releasedCount} varlık serbest bırakıldı (${report.freedKb} KB).",
                    ramUsedMb = mem.appHeapUsedMb,
                    fpsSnapshot = 0,
                )
            }
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        assetPipeline.purgeAllNonEssential(aggressive = true)
        soundFx.releaseBuffers()
        voiceEngine.stop()
    }

    override fun onTerminate() {
        soundFx.shutdown()
        voiceEngine.shutdown()
        super.onTerminate()
    }

    private fun installSafeCrashRecorder() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            try {
                val prefs = getSharedPreferences(PREFS_CRASH, Context.MODE_PRIVATE)
                prefs.edit()
                    .putString(KEY_LAST_CRASH, "${throwable.javaClass.simpleName}: ${throwable.message ?: "Bilinmeyen hata"}")
                    .putLong(KEY_LAST_CRASH_AT, System.currentTimeMillis())
                    .apply()
            } catch (_: Throwable) {
                Log.w("AkilliZekaApp", "Crash record failed")
            } finally {
                defaultHandler?.uncaughtException(Thread.currentThread(), throwable)
            }
        }
    }

    private fun checkAndRecordPreviousCrash() {
        val prefs = getSharedPreferences(PREFS_CRASH, Context.MODE_PRIVATE)
        val msg = prefs.getString(KEY_LAST_CRASH, null) ?: return
        val at = prefs.getLong(KEY_LAST_CRASH_AT, 0L)
        prefs.edit().remove(KEY_LAST_CRASH).remove(KEY_LAST_CRASH_AT).apply()
        appScope.launch {
            repository.logTelemetry(
                severity = "CRITICAL",
                category = "CRASH",
                title = "Önceki Oturum Kurtarma Kaydı",
                detail = "$msg (Zaman: $at)",
                ramUsedMb = 0,
                fpsSnapshot = 0,
            )
        }
    }

    companion object {
        private const val PREFS_CRASH = "az3d_crash_guard"
        private const val KEY_LAST_CRASH = "last_crash_msg"
        private const val KEY_LAST_CRASH_AT = "last_crash_at"
    }
}
