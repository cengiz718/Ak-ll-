package com.example

import com.example.data.GameCatalog
import com.example.engine.AssetStreamingPipeline
import com.example.engine.DynamicQualityState
import com.example.engine.GraphicsProfile
import com.example.engine.ParticlePool
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineUnitTests {

    @Test
    fun ramProfileClassificationMatchesBuckets() {
        assertEquals(GraphicsProfile.ULTRA_LOW, GraphicsProfile.fromTotalRamMb(2048L))
        assertEquals(GraphicsProfile.LOW, GraphicsProfile.fromTotalRamMb(3072L))
        assertEquals(GraphicsProfile.STANDARD, GraphicsProfile.fromTotalRamMb(4096L))
        assertEquals(GraphicsProfile.HIGH, GraphicsProfile.fromTotalRamMb(6144L))
        assertEquals(GraphicsProfile.HIGH, GraphicsProfile.fromTotalRamMb(8192L))
    }

    @Test
    fun dynamicQualityScalingStepsDownInOrder() {
        val base = GraphicsProfile.HIGH
        val s0 = DynamicQualityState.compute(base, 0)
        val s1 = DynamicQualityState.compute(base, 1)
        val s2 = DynamicQualityState.compute(base, 2)
        val s3 = DynamicQualityState.compute(base, 3)
        val s4 = DynamicQualityState.compute(base, 4)
        val s5 = DynamicQualityState.compute(base, 5)

        assertTrue(s0.effectivePostProcess)
        assertFalse(s1.effectivePostProcess)
        assertTrue(s1.effectivePolyLevel < s0.effectivePolyLevel)
        assertTrue(s2.effectiveMaxParticles < s1.effectiveMaxParticles)
        assertTrue(s2.effectiveShadows)
        assertFalse(s3.effectiveShadows)
        assertTrue(s4.effectiveRenderScale < s1.effectiveRenderScale)
        assertFalse(s5.effectiveSecondaryAnims)
    }

    @Test
    fun assetPipelineStreamsAndPurgesWithZeroLeaks() = runTest {
        val pipeline = AssetStreamingPipeline()
        pipeline.configure(GraphicsProfile.LOW, "ETC2 uyumlu mod")
        assertEquals("ETC2", pipeline.state.value.textureFormat)

        val key1 = pipeline.streamSessionAssets("math", 12, GraphicsProfile.LOW)
        assertEquals(5, pipeline.state.value.activeEntries.size)
        assertTrue(pipeline.state.value.residentKb > 0)

        val key2 = pipeline.streamSessionAssets("science", 205, GraphicsProfile.LOW)
        assertEquals(key2, pipeline.state.value.activeSessionKey)
        assertEquals(5, pipeline.state.value.activeEntries.size)
        assertTrue(pipeline.state.value.activeEntries.none { it.sessionOwner == key1 })

        val report = pipeline.releaseSession(key2)
        assertEquals(5, report.releasedCount)
        assertEquals(0, report.remainingActiveHandles)
        assertFalse(report.leakDetected)
        assertEquals(0, pipeline.state.value.activeEntries.size)
        assertEquals(0, pipeline.state.value.residentKb)
    }

    @Test
    fun gameCatalogLoadsPagedWithoutAllInMemory() {
        val firstPage = GameCatalog.loadPage(
            worldFilterId = null,
            ageFilter = com.example.data.AgeGroup.ALL,
            difficultyFilter = 0,
            query = "",
            allowedCategoryIds = null,
            offset = 0,
            limit = GameCatalog.PAGE_SIZE,
        )
        assertEquals(20, firstPage.size)
        assertEquals(1, firstPage.first().id)
        assertEquals(20, firstPage.last().id)

        val sciencePage = GameCatalog.loadPage(
            worldFilterId = "science",
            ageFilter = com.example.data.AgeGroup.ALL,
            difficultyFilter = 0,
            query = "",
            allowedCategoryIds = null,
            offset = 0,
            limit = 10,
        )
        assertEquals(10, sciencePage.size)
        assertTrue(sciencePage.all { it.worldId == "science" })

        val packet = GameCatalog.createGamePacket(999)
        assertEquals(999, packet.descriptor.id)
        assertEquals(5, packet.questions.size)
        assertTrue(packet.questions.all { it.correctIndex in it.options.indices })
        assertTrue(com.example.data.ContentHub.factCards.size >= 24)
        assertTrue(com.example.ui.theme.AppThemeOption.entries.size >= 6)
    }

    @Test
    fun exact1000GamesAnd15DomainsDistribution() {
        assertEquals(15, GameCatalog.domains.size)
        assertEquals(14, GameCatalog.worlds.size)
        assertEquals(1000, GameCatalog.worlds.sumOf { it.count })

        val expectedCounts = mapOf(
            "memory" to 100,
            "attention" to 100,
            "logic" to 100,
            "math" to 100,
            "word" to 100,
            "visual" to 100,
            "creativity" to 60,
            "problem" to 80,
            "sel" to 60,
            "spatial" to 60,
            "science" to 40,
            "coding" to 40,
            "life" to 30,
            "finance" to 30,
        )
        expectedCounts.forEach { (id, count) ->
            assertEquals("Kategori $id beklenen sayı eşleşmedi", count, GameCatalog.worldById(id).count)
        }
    }

    @Test
    fun developmentAnalyzerRespectsMinimumObservationsAndGuidance() {
        val child = com.example.data.local.ChildProfileEntity(id = 1, name = "Deneme", age = 7)
        val fewMetrics = (1..4).map {
            com.example.data.local.AttemptMetricEntity(
                childId = 1,
                gameId = 301,
                categoryId = "math",
                domainId = "math",
                isCorrect = true,
                responseTimeMs = 2000L,
                hintUsed = false,
                retryCount = 0,
            )
        }
        val collectingReport = com.example.engine.DevelopmentAnalyzer.analyze(child, fewMetrics)
        val mathCollecting = collectingReport.domainReports.first { it.domain.id == "math" }
        assertEquals(com.example.engine.DomainStatus.COLLECTING, mathCollecting.status)

        val strongMetrics = (1..6).map {
            com.example.data.local.AttemptMetricEntity(
                childId = 1,
                gameId = 301,
                categoryId = "math",
                domainId = "math",
                isCorrect = it != 6, // 5/6 = 83%
                responseTimeMs = 2200L,
                hintUsed = false,
                retryCount = 0,
            )
        }
        val strongReport = com.example.engine.DevelopmentAnalyzer.analyze(child, strongMetrics)
        val mathStrong = strongReport.domainReports.first { it.domain.id == "math" }
        assertEquals(com.example.engine.DomainStatus.STRONG, mathStrong.status)

        val practiceMetrics = (1..12).map {
            com.example.data.local.AttemptMetricEntity(
                childId = 1,
                gameId = 101,
                categoryId = "attention",
                domainId = "attention",
                isCorrect = it <= 4, // 4/12 = 33%
                responseTimeMs = 4500L,
                hintUsed = true,
                retryCount = 1,
            )
        }
        val practiceReport = com.example.engine.DevelopmentAnalyzer.analyze(child, practiceMetrics)
        val attPractice = practiceReport.domainReports.first { it.domain.id == "attention" }
        assertEquals(com.example.engine.DomainStatus.NEEDS_PRACTICE, attPractice.status)
        assertTrue(attPractice.suggestSpecialistNote)
    }

    @Test
    fun platformContentCompleteness() {
        assertEquals(20, com.example.data.PlatformContent.academies.size)
        assertEquals(15, com.example.data.PlatformContent.cityBuildings.size)
        assertEquals(8, com.example.data.PlatformContent.discoveryWorlds.size)
        assertTrue(com.example.data.PlatformContent.stories.isNotEmpty())
        assertTrue(com.example.data.PlatformContent.screenFreeActivities.size >= 6)
        assertTrue(com.example.data.PlatformContent.assessmentModes.size >= 6)
    }

    @Test
    fun particlePoolRespectsDynamicLimitAndBounds() {
        val pool = ParticlePool(capacity = 64)
        pool.setActiveLimit(10)
        val activeCount = pool.active.count { it }
        assertEquals(10, activeCount)
        pool.step(0.016f, 1.0f)
        assertEquals(10, pool.active.count { it })
    }
}
