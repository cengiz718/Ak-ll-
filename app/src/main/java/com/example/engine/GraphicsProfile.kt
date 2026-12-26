package com.example.engine

/**
 * 4 otomatik grafik profili: başlangıçta RAM kapasitesine göre seçilir,
 * ardından canlı mikro-benchmark ve FPS/termal telemetriye göre ayarlanır.
 */
enum class GraphicsProfile(
    val key: String,
    val displayName: String,
    val shortName: String,
    val ramRangeLabel: String,
    val targetFps: Int,
    val minHealthyFps: Int,
    val maxParticles: Int,
    val defaultRenderScale: Float,
    val shadowsEnabled: Boolean,
    val postProcessEnabled: Boolean,
    val robotPolyLevel: Int, // 1 = Çok düşük, 2 = Düşük, 3 = Orta, 4 = Yüksek
    val maxBonesActive: Int,
    val secondaryAnimations: Boolean,
    val assetCacheBudgetMb: Int,
    val textureBudgetPx: Int,
    val summary: String,
) {
    ULTRA_LOW(
        key = "ULTRA_LOW",
        displayName = "Ultra Düşük RAM",
        shortName = "Ultra Düşük",
        ramRangeLabel = "1–2 GB RAM",
        targetFps = 30,
        minHealthyFps = 22,
        maxParticles = 6,
        defaultRenderScale = 0.55f,
        shadowsEnabled = false,
        postProcessEnabled = false,
        robotPolyLevel = 1,
        maxBonesActive = 4,
        secondaryAnimations = false,
        assetCacheBudgetMb = 6,
        textureBudgetPx = 256,
        summary = "Gölge ve post-process kapalı, düşük poligonlu robot, 30 FPS kararlı hedef.",
    ),
    LOW(
        key = "LOW",
        displayName = "Düşük RAM",
        shortName = "Düşük",
        ramRangeLabel = "3 GB RAM",
        targetFps = 30,
        minHealthyFps = 24,
        maxParticles = 14,
        defaultRenderScale = 0.70f,
        shadowsEnabled = false,
        postProcessEnabled = false,
        robotPolyLevel = 2,
        maxBonesActive = 6,
        secondaryAnimations = false,
        assetCacheBudgetMb = 14,
        textureBudgetPx = 512,
        summary = "Hafif partiküller, optimize edilmiş robot kemik sayısı, düşük bellek kullanımı.",
    ),
    STANDARD(
        key = "STANDARD",
        displayName = "Standart RAM",
        shortName = "Standart",
        ramRangeLabel = "4 GB RAM",
        targetFps = 45,
        minHealthyFps = 32,
        maxParticles = 32,
        defaultRenderScale = 0.85f,
        shadowsEnabled = true,
        postProcessEnabled = false,
        robotPolyLevel = 3,
        maxBonesActive = 10,
        secondaryAnimations = true,
        assetCacheBudgetMb = 28,
        textureBudgetPx = 1024,
        summary = "Dengeli 3D görsellik, yumuşak gölge, 45–60 FPS akıllı hedef.",
    ),
    HIGH(
        key = "HIGH",
        displayName = "Yüksek RAM",
        shortName = "Yüksek",
        ramRangeLabel = "6+ GB RAM",
        targetFps = 60,
        minHealthyFps = 48,
        maxParticles = 64,
        defaultRenderScale = 1.0f,
        shadowsEnabled = true,
        postProcessEnabled = true,
        robotPolyLevel = 4,
        maxBonesActive = 16,
        secondaryAnimations = true,
        assetCacheBudgetMb = 64,
        textureBudgetPx = 2048,
        summary = "Tam detaylı Zeki 3D robot, parıltı efektleri, 60 FPS hedefi.",
    );

    companion object {
        fun fromKey(key: String?): GraphicsProfile =
            entries.firstOrNull { it.key == key } ?: STANDARD

        fun fromTotalRamMb(totalRamMb: Long): GraphicsProfile = when {
            totalRamMb <= 2560L -> ULTRA_LOW
            totalRamMb <= 3584L -> LOW
            totalRamMb <= 5120L -> STANDARD
            else -> HIGH
        }
    }
}

enum class ThermalStateLevel(
    val code: Int,
    val labelTr: String,
    val isThrottling: Boolean,
) {
    NONE(0, "Serin", false),
    LIGHT(1, "Hafif Ilık", false),
    MODERATE(2, "Orta Isınma", true),
    SEVERE(3, "Yüksek Isınma", true),
    CRITICAL(4, "Kritik Sıcaklık", true),
    EMERGENCY(5, "Acil Durum", true),
    UNKNOWN(-1, "Ölçülemiyor", false),
    ;

    companion object {
        fun fromPowerManagerStatus(status: Int): ThermalStateLevel = when (status) {
            0 -> NONE
            1 -> LIGHT
            2 -> MODERATE
            3 -> SEVERE
            4 -> CRITICAL
            5, 6 -> EMERGENCY
            else -> UNKNOWN
        }
    }
}

/**
 * Dinamik Kalite Ölçekleme (DQS) kademesi.
 * Sıra: 0 = Tam Profil -> 1 = Grafik Kalitesi -> 2 = Partikül -> 3 = Gölge ->
 *       4 = Render Çözünürlüğü -> 5 = İkincil Animasyonlar
 */
data class DynamicQualityState(
    val baseProfile: GraphicsProfile,
    val degradationStep: Int = 0, // 0..5
    val effectiveRenderScale: Float = baseProfile.defaultRenderScale,
    val effectiveMaxParticles: Int = baseProfile.maxParticles,
    val effectiveShadows: Boolean = baseProfile.shadowsEnabled,
    val effectivePostProcess: Boolean = baseProfile.postProcessEnabled,
    val effectivePolyLevel: Int = baseProfile.robotPolyLevel,
    val effectiveSecondaryAnims: Boolean = baseProfile.secondaryAnimations,
    val effectiveTargetFps: Int = baseProfile.targetFps,
    val activeReason: String = "Nominal",
) {
    val stepLabelTr: String
        get() = when (degradationStep) {
            0 -> "Tam Profil"
            1 -> "1. Adım: Grafik Kalitesi ↓"
            2 -> "2. Adım: Partiküller ↓"
            3 -> "3. Adım: Gölgeler Kapalı"
            4 -> "4. Adım: Çözünürlük Ölçeği ↓"
            else -> "5. Adım: Ek Animasyonlar Kapalı"
        }

    companion object {
        fun compute(
            base: GraphicsProfile,
            step: Int,
            targetFpsOverride: Int = 0,
            reason: String = "Nominal",
        ): DynamicQualityState {
            val s = step.coerceIn(0, 5)
            val resolvedFps = if (targetFpsOverride > 0) targetFpsOverride else base.targetFps
            val poly = if (s >= 1) (base.robotPolyLevel - 1).coerceAtLeast(1) else base.robotPolyLevel
            val post = if (s >= 1) false else base.postProcessEnabled
            val particles = when {
                s >= 4 -> (base.maxParticles / 4).coerceAtLeast(3)
                s >= 2 -> (base.maxParticles / 2).coerceAtLeast(5)
                else -> base.maxParticles
            }
            val shadows = if (s >= 3) false else base.shadowsEnabled
            val scale = when {
                s >= 4 -> (base.defaultRenderScale - 0.18f).coerceAtLeast(0.50f)
                s >= 1 -> (base.defaultRenderScale - 0.08f).coerceAtLeast(0.55f)
                else -> base.defaultRenderScale
            }
            val secAnim = if (s >= 5) false else base.secondaryAnimations
            return DynamicQualityState(
                baseProfile = base,
                degradationStep = s,
                effectiveRenderScale = scale,
                effectiveMaxParticles = particles,
                effectiveShadows = shadows,
                effectivePostProcess = post,
                effectivePolyLevel = poly,
                effectiveSecondaryAnims = secAnim,
                effectiveTargetFps = resolvedFps,
                activeReason = reason,
            )
        }
    }
}
