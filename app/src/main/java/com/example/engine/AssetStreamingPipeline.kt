package com.example.engine

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

enum class AssetGroup(val labelTr: String) {
    GAME_MODULE("Oyun Modülü"),
    ROBOT_LOD_MESH("Robot 3D LOD"),
    WORLD_GEOMETRY("Dünya Sahnesi"),
    AUDIO_PACK("Ses Paketi"),
    TEXTURE_ATLAS("Doku Paketi"),
}

data class AssetEntryInfo(
    val address: String,
    val group: AssetGroup,
    val formatLabel: String,
    val estimatedKb: Int,
    val refCount: Int,
    val sessionOwner: String,
    val loadedAtMs: Long,
)

data class PipelinePurgeReport(
    val sessionKey: String,
    val releasedCount: Int,
    val freedKb: Int,
    val remainingActiveHandles: Int,
    val leakDetected: Boolean,
    val timestampMs: Long,
)

data class AssetPipelineState(
    val activeEntries: List<AssetEntryInfo> = emptyList(),
    val activeSessionKey: String? = null,
    val residentKb: Int = 0,
    val cacheBudgetKb: Int = 28 * 1024,
    val totalLoadedSinceStart: Long = 0,
    val totalPurgedSinceStart: Long = 0,
    val totalFreedKbSinceStart: Long = 0,
    val leakedHandleCount: Int = 0,
    val textureFormat: String = "ASTC",
    val isStreaming: Boolean = false,
    val streamProgress: Float = 0f,
    val lastPurgeReport: PipelinePurgeReport? = null,
)

/**
 * Unity Addressables mimarisine eşdeğer yerel Android isteğe bağlı varlık akış ve
 * deterministik bellek boşaltma (purge) hattı.
 * - Referans sayımlı (ref-counted) handle yönetimi
 * - Yalnızca aktif oyun oturumuna ait modül/ses/3D LOD varlıklarını bellekte tutma
 * - Oyun çıkışında anında serbest bırakma ve bellek sızıntısı denetimi
 */
class AssetStreamingPipeline {
    private val refCounter = AtomicInteger(0)
    private val loadedTotal = AtomicLong(0)
    private val purgedTotal = AtomicLong(0)
    private val freedKbTotal = AtomicLong(0)

    private data class InternalHandle(
        val address: String,
        val group: AssetGroup,
        val formatLabel: String,
        val estimatedKb: Int,
        var refCount: Int,
        val sessionOwner: String,
        val loadedAtMs: Long,
        var payload: ByteArray?, // Simulated compact streamed buffer sized safely for low RAM
    )

    private val registry = ConcurrentHashMap<String, InternalHandle>()
    private val _state = MutableStateFlow(AssetPipelineState())
    val state: StateFlow<AssetPipelineState> = _state.asStateFlow()

    private var activeFormat = "ASTC"
    private var budgetKb = 28 * 1024

    fun configure(profile: GraphicsProfile, textureCompressionLabel: String) {
        activeFormat = if (textureCompressionLabel.contains("ASTC")) "ASTC" else "ETC2"
        budgetKb = profile.assetCacheBudgetMb * 1024
        publishSnapshot(isStreaming = false, progress = 0f, sessionKey = _state.value.activeSessionKey)
    }

    /**
     * Seçilen oyun oturumu için yalnızca gerekli modül, ses ve 3D LOD varlıklarını
     * arka planda parça parça (chunked) yükler.
     */
    suspend fun streamSessionAssets(
        worldId: String,
        gameId: Int,
        profile: GraphicsProfile,
    ): String = withContext(Dispatchers.Default) {
        val sessionKey = "scene_${worldId}_g$gameId"
        // Ensure previous scene is deterministically unloaded before loading a new one
        val previous = _state.value.activeSessionKey
        if (previous != null && previous != sessionKey) {
            releaseSession(previous)
        }

        val scaleFactor = when (profile) {
            GraphicsProfile.ULTRA_LOW -> 0.45f
            GraphicsProfile.LOW -> 0.65f
            GraphicsProfile.STANDARD -> 0.85f
            GraphicsProfile.HIGH -> 1.0f
        }

        val manifest = listOf(
            Quad("addr://module/$worldId/g_$gameId.pak", AssetGroup.GAME_MODULE, "JSON-Z", (180 * scaleFactor).toInt()),
            Quad("addr://robot/zeki_lod${profile.robotPolyLevel}.mesh", AssetGroup.ROBOT_LOD_MESH, "LOD-${profile.robotPolyLevel}", (420 * scaleFactor).toInt()),
            Quad("addr://world/$worldId/sector_active.geo", AssetGroup.WORLD_GEOMETRY, "MESH-OPT", (680 * scaleFactor).toInt()),
            Quad("addr://audio/$worldId/sfx_pack_light.ogg", AssetGroup.AUDIO_PACK, "OGG-STRM", (310 * scaleFactor).toInt()),
            Quad("addr://tex/$worldId/atlas_${profile.textureBudgetPx}.$activeFormat", AssetGroup.TEXTURE_ATLAS, activeFormat, (520 * scaleFactor).toInt()),
        )

        val total = manifest.size
        manifest.forEachIndexed { idx, spec ->
            val progress = (idx + 1).toFloat() / total.toFloat()
            publishSnapshot(isStreaming = true, progress = progress, sessionKey = sessionKey)
            // Keep actual allocated heap buffer small (1–4 KB) so we never stress low-RAM devices
            val actualSafeBufferBytes = (spec.sizeKb.coerceIn(64, 1024)) * 2
            val existing = registry[spec.address]
            if (existing != null) {
                existing.refCount += 1
            } else {
                registry[spec.address] = InternalHandle(
                    address = spec.address,
                    group = spec.group,
                    formatLabel = spec.format,
                    estimatedKb = spec.sizeKb,
                    refCount = 1,
                    sessionOwner = sessionKey,
                    loadedAtMs = System.currentTimeMillis(),
                    payload = ByteArray(actualSafeBufferBytes),
                )
                refCounter.incrementAndGet()
                loadedTotal.incrementAndGet()
            }
            // Brief yield to simulate incremental async streaming without blocking UI frames
            delay(18L)
        }

        enforceBudgetTrim(keepSession = sessionKey)
        publishSnapshot(isStreaming = false, progress = 1f, sessionKey = sessionKey)
        sessionKey
    }

    /**
     * Oyun oturumundan çıkıldığında o oturuma ait tüm handle'ları referans sayımını düşürerek
     * anında serbest bırakır ve bellek sızıntısı denetimi yapar.
     */
    fun releaseSession(sessionKey: String): PipelinePurgeReport {
        var releasedCount = 0
        var freedKb = 0
        val iterator = registry.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            val handle = entry.value
            if (handle.sessionOwner == sessionKey) {
                handle.refCount -= 1
                if (handle.refCount <= 0) {
                    handle.payload = null
                    iterator.remove()
                    releasedCount += 1
                    freedKb += handle.estimatedKb
                    refCounter.decrementAndGet()
                    purgedTotal.incrementAndGet()
                    freedKbTotal.addAndGet(handle.estimatedKb.toLong())
                }
            }
        }
        val remainingForSession = registry.values.count { it.sessionOwner == sessionKey }
        val report = PipelinePurgeReport(
            sessionKey = sessionKey,
            releasedCount = releasedCount,
            freedKb = freedKb,
            remainingActiveHandles = registry.size,
            leakDetected = remainingForSession > 0,
            timestampMs = System.currentTimeMillis(),
        )
        val nextActive = if (_state.value.activeSessionKey == sessionKey) null else _state.value.activeSessionKey
        publishSnapshot(
            isStreaming = false,
            progress = 0f,
            sessionKey = nextActive,
            report = report,
        )
        return report
    }

    /**
     * Düşük bellek uyarısı (onTrimMemory) veya önbellek temizliğinde tüm oturum dışı
     * varlıkları ve gerekirse aktif ses/doku paketlerini boşaltır.
     */
    fun purgeAllNonEssential(aggressive: Boolean = false): PipelinePurgeReport {
        val currentSession = _state.value.activeSessionKey
        var releasedCount = 0
        var freedKb = 0
        val iterator = registry.entries.iterator()
        while (iterator.hasNext()) {
            val handle = iterator.next().value
            val shouldDrop = aggressive ||
                handle.sessionOwner != currentSession ||
                handle.group == AssetGroup.AUDIO_PACK ||
                handle.group == AssetGroup.TEXTURE_ATLAS
            if (shouldDrop) {
                handle.payload = null
                iterator.remove()
                releasedCount += 1
                freedKb += handle.estimatedKb
                refCounter.decrementAndGet()
                purgedTotal.incrementAndGet()
                freedKbTotal.addAndGet(handle.estimatedKb.toLong())
            }
        }
        val report = PipelinePurgeReport(
            sessionKey = if (aggressive) "AGGRESSIVE_TRIM" else "CACHE_TRIM",
            releasedCount = releasedCount,
            freedKb = freedKb,
            remainingActiveHandles = registry.size,
            leakDetected = false,
            timestampMs = System.currentTimeMillis(),
        )
        publishSnapshot(
            isStreaming = false,
            progress = 0f,
            sessionKey = if (aggressive) null else currentSession,
            report = report,
        )
        return report
    }

    private fun enforceBudgetTrim(keepSession: String) {
        var totalKb = registry.values.sumOf { it.estimatedKb }
        if (totalKb <= budgetKb) return
        val candidates = registry.values
            .filter { it.sessionOwner != keepSession }
            .sortedBy { it.loadedAtMs }
        for (c in candidates) {
            if (totalKb <= budgetKb) break
            c.payload = null
            if (registry.remove(c.address) != null) {
                totalKb -= c.estimatedKb
                refCounter.decrementAndGet()
                purgedTotal.incrementAndGet()
                freedKbTotal.addAndGet(c.estimatedKb.toLong())
            }
        }
    }

    private fun publishSnapshot(
        isStreaming: Boolean,
        progress: Float,
        sessionKey: String?,
        report: PipelinePurgeReport? = _state.value.lastPurgeReport,
    ) {
        val list = registry.values
            .map {
                AssetEntryInfo(
                    address = it.address,
                    group = it.group,
                    formatLabel = it.formatLabel,
                    estimatedKb = it.estimatedKb,
                    refCount = it.refCount,
                    sessionOwner = it.sessionOwner,
                    loadedAtMs = it.loadedAtMs,
                )
            }
            .sortedBy { it.group.ordinal }
        val resident = list.sumOf { it.estimatedKb }
        val leaked = if (sessionKey == null) list.size else 0
        _state.value = AssetPipelineState(
            activeEntries = list,
            activeSessionKey = sessionKey,
            residentKb = resident,
            cacheBudgetKb = budgetKb,
            totalLoadedSinceStart = loadedTotal.get(),
            totalPurgedSinceStart = purgedTotal.get(),
            totalFreedKbSinceStart = freedKbTotal.get(),
            leakedHandleCount = leaked,
            textureFormat = activeFormat,
            isStreaming = isStreaming,
            streamProgress = progress,
            lastPurgeReport = report,
        )
    }

    private data class Quad(
        val address: String,
        val group: AssetGroup,
        val format: String,
        val sizeKb: Int,
    )
}
