package com.example.engine

import com.example.data.DevelopmentDomain
import com.example.data.GameCatalog
import com.example.data.local.AttemptMetricEntity
import com.example.data.local.ChildProfileEntity

enum class DomainStatus(val labelTr: String) {
    COLLECTING("Veri Toplanıyor"),
    STRONG("Güçlü Alan"),
    BALANCED("Dengeli İlerliyor"),
    NEEDS_PRACTICE("Tekrar Önerilir"),
}

data class DomainReport(
    val domain: DevelopmentDomain,
    val totalAttempts: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val accuracyPercent: Int,
    val avgResponseMs: Long,
    val hintUsagePercent: Int,
    val totalRetries: Int,
    val status: DomainStatus,
    val recommendation: String,
    val suggestSpecialistNote: Boolean,
)

data class StudyPlanBlock(
    val domainId: String,
    val domainTitle: String,
    val suggestedMinutes: Int,
    val suggestedDifficultyLabel: String,
    val targetWorldId: String,
    val reason: String,
)

data class ChildDevelopmentReport(
    val child: ChildProfileEntity,
    val totalAttempts: Int,
    val overallAccuracyPercent: Int,
    val avgResponseMs: Long,
    val hintUsagePercent: Int,
    val totalRetries: Int,
    val domainReports: List<DomainReport>,
    val strongDomains: List<DomainReport>,
    val practiceDomains: List<DomainReport>,
    val dailyPlan: List<StudyPlanBlock>,
    val shouldRecommendBreak: Boolean,
    val summaryMessage: String,
)

/**
 * Gerçek Room gözlemlerinden çocuk gelişim analizi ve kişiselleştirilmiş günlük eğitim rotası üretir.
 * - Yeterli gözlem (< 5) olmadan kesin yargı üretmez.
 * - Gelişimsel zorlukları asla hastalık/bozukluk olarak tanımlamaz.
 */
object DevelopmentAnalyzer {
    const val MIN_OBSERVATIONS_FOR_JUDGMENT = 5
    const val SPECIALIST_NOTE_THRESHOLD = 12

    fun analyze(
        child: ChildProfileEntity,
        metrics: List<AttemptMetricEntity>,
    ): ChildDevelopmentReport {
        val grouped = metrics.groupBy { it.domainId }
        val domainReports = GameCatalog.domains.map { domain ->
            val items = grouped[domain.id].orEmpty()
            val total = items.size
            val correct = items.count { it.isCorrect }
            val wrong = total - correct
            val acc = if (total > 0) ((correct.toFloat() / total.toFloat()) * 100f).toInt() else 0
            val avgMs = if (total > 0) items.map { it.responseTimeMs }.average().toLong() else 0L
            val hints = items.count { it.hintUsed }
            val hintPct = if (total > 0) ((hints.toFloat() / total.toFloat()) * 100f).toInt() else 0
            val retries = items.sumOf { it.retryCount }

            val status = when {
                total < MIN_OBSERVATIONS_FOR_JUDGMENT -> DomainStatus.COLLECTING
                acc >= 78 && hintPct <= 45 -> DomainStatus.STRONG
                acc < 55 -> DomainStatus.NEEDS_PRACTICE
                else -> DomainStatus.BALANCED
            }
            val specialistNote = total >= SPECIALIST_NOTE_THRESHOLD && acc < 45
            val recommendation = when {
                status == DomainStatus.COLLECTING -> "Daha net analiz için ${MIN_OBSERVATIONS_FOR_JUDGMENT - total} gözlem daha gerekiyor."
                status == DomainStatus.STRONG -> "Harika gidişat! Bir üst zorluk seviyesine geçilebilir."
                specialistNote -> "Düzenli kolay tekrar önerilir. Uzun süre zorlanma sürerse bir eğitim uzmanına danışmanız faydalı olabilir."
                status == DomainStatus.NEEDS_PRACTICE -> "Kısa ve keyifli günlük kolay egzersizlerle adım adım güçlendirelim."
                else -> "Dengeli ilerleme. Haftalık kısa tekrarlar pekişmeyi artırır."
            }

            DomainReport(
                domain = domain,
                totalAttempts = total,
                correctCount = correct,
                wrongCount = wrong,
                accuracyPercent = acc,
                avgResponseMs = avgMs,
                hintUsagePercent = hintPct,
                totalRetries = retries,
                status = status,
                recommendation = recommendation,
                suggestSpecialistNote = specialistNote,
            )
        }

        val overallTotal = metrics.size
        val overallCorrect = metrics.count { it.isCorrect }
        val overallAcc = if (overallTotal > 0) ((overallCorrect.toFloat() / overallTotal.toFloat()) * 100f).toInt() else 0
        val overallAvgMs = if (overallTotal > 0) metrics.map { it.responseTimeMs }.average().toLong() else 0L
        val overallHintPct = if (overallTotal > 0) ((metrics.count { it.hintUsed }.toFloat() / overallTotal.toFloat()) * 100f).toInt() else 0
        val overallRetries = metrics.sumOf { it.retryCount }

        val strong = domainReports.filter { it.status == DomainStatus.STRONG }
        val practice = domainReports.filter { it.status == DomainStatus.NEEDS_PRACTICE }

        // Build personalized daily study plan (4–5 short blocks of 5–10 minutes)
        val plan = mutableListOf<StudyPlanBlock>()
        practice.take(2).forEach { dr ->
            plan.add(
                StudyPlanBlock(
                    domainId = dr.domain.id,
                    domainTitle = dr.domain.shortTitle,
                    suggestedMinutes = 10,
                    suggestedDifficultyLabel = "Kolay → Orta",
                    targetWorldId = worldIdForDomain(dr.domain.id),
                    reason = "Destek önerilen alan (%${dr.accuracyPercent})",
                )
            )
        }
        val fillerDomains = listOf("memory", "attention", "math", "logic", "creativity")
        for (dId in fillerDomains) {
            if (plan.size >= 5) break
            if (plan.any { it.domainId == dId }) continue
            val d = GameCatalog.domainById(dId)
            val rep = domainReports.firstOrNull { it.domain.id == dId }
            val diffLabel = when {
                rep == null || rep.totalAttempts < MIN_OBSERVATIONS_FOR_JUDGMENT -> "Keşif (Kolay)"
                rep.accuracyPercent >= 80 -> "Orta → Zor"
                else -> "Dengeli (Orta)"
            }
            plan.add(
                StudyPlanBlock(
                    domainId = dId,
                    domainTitle = d.shortTitle,
                    suggestedMinutes = if (child.age <= 6) 8 else 10,
                    suggestedDifficultyLabel = diffLabel,
                    targetWorldId = worldIdForDomain(dId),
                    reason = if (rep != null && rep.totalAttempts >= MIN_OBSERVATIONS_FOR_JUDGMENT) "Mevcut başarı: %${rep.accuracyPercent}" else "Günlük keşif",
                )
            )
        }

        val playedMins = child.todayPlayedSeconds / 60
        val shouldBreak = playedMins >= (child.dailyLimitMinutes - 5).coerceAtLeast(15)
        val summary = when {
            overallTotal == 0 -> "${child.name} için henüz gözlem verisi yok. İlk oyunu oynadığında gerçek gelişim raporu burada oluşur."
            practice.isNotEmpty() -> "${child.name} şu an %$overallAcc başarı oranında. ${practice.first().domain.shortTitle} alanı için hafif günlük tekrar planlandı."
            strong.isNotEmpty() -> "${child.name} özellikle ${strong.first().domain.shortTitle} alanında çok başarılı (%${strong.first().accuracyPercent})!"
            else -> "${child.name} tüm alanlarda veri toplamaya devam ediyor ($overallTotal gözlem, %$overallAcc doğruluk)."
        }

        return ChildDevelopmentReport(
            child = child,
            totalAttempts = overallTotal,
            overallAccuracyPercent = overallAcc,
            avgResponseMs = overallAvgMs,
            hintUsagePercent = overallHintPct,
            totalRetries = overallRetries,
            domainReports = domainReports,
            strongDomains = strong,
            practiceDomains = practice,
            dailyPlan = plan,
            shouldRecommendBreak = shouldBreak,
            summaryMessage = summary,
        )
    }

    private fun worldIdForDomain(domainId: String): String = when (domainId) {
        "mental" -> "logic"
        "memory" -> "memory"
        "attention" -> "attention"
        "math" -> "math"
        "language" -> "word"
        "spatial", "motor" -> "spatial"
        "creativity" -> "creativity"
        "emotional", "social" -> "sel"
        "executive" -> "problem"
        "science" -> "science"
        "life" -> "life"
        "financial" -> "finance"
        "tech" -> "coding"
        else -> "math"
    }
}
