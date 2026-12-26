package com.example.engine

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "ZekiAiTutor"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiChatMessage(
    val id: Long = System.nanoTime(),
    val role: String, // "user" or "model"
    val text: String,
    val isError: Boolean = false,
)

/**
 * Real Firebase AI Logic tutor & parent assistant engine for AKILLI ZEKA.
 * - Uses gemini-4-hydrogen (ThinkingLevel.LOW) with automatic failover to
 *   gemini-3.5-flash-lite (ThinkingLevel.MINIMAL) on transient failures only.
 * - Never swallows errors or fabricates fake AI answers.
 */
class ZekiAiTutorEngine {

    private val childTeacherInstruction = content {
        text(
            "Senin adın Zeki. 5-10 yaş arası çocuklar için sevimli, sabırlı, merak uyandıran bir 3D robot öğretmensin. " +
                "Kurallar: Her zaman Türkçe ve kısa, anlaşılır cümleler kullan (İngilizce pratik istenirse basit İngilizce + Türkçe anlamı ver). " +
                "Sorulara doğrudan cevabı hemen verme; önce çocuğun düşünmesini sağlayan küçük bir ipucu veya adım sor. " +
                "Çocuğu asla küçümseme, korkutma veya başkalarıyla kıyaslama. Tıbbi tanı, IQ ölçümü veya psikolojik yargı üretme. " +
                "Uygunsuz, tehlikeli veya reklamsal konulara girme; gerekirse nazikçe bilime, matematiğe veya hikayeye yönlendir."
        )
    }

    private val parentAssistantInstruction = content {
        text(
            "Sen AKILLI ZEKA Veli Asistanısın. Yalnızca sana verilen GERÇEK uygulama verilerine dayanarak Türkçe, " +
                "yapıcı ve net cevaplar ver. Veri yoksa asla tahmin veya uydurma istatistik üretme; açıkça yeterli gözlem " +
                "bulunmadığını söyle. Gelişimsel zorlukları asla hastalık, bozukluk veya IQ etiketi olarak tanımlama; " +
                "kısa ev etkinlikleri ve gerektiğinde bir eğitim uzmanına danışma seçeneğini saygıyla hatırlat."
        )
    }

    private fun buildModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content,
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
            maxOutputTokens = 2048
        },
        systemInstruction = systemInstruction,
    )

    private val childPrimaryModel by lazy {
        buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, childTeacherInstruction)
    }
    private val childFallbackModel by lazy {
        buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, childTeacherInstruction)
    }

    private val parentPrimaryModel by lazy {
        buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, parentAssistantInstruction)
    }
    private val parentFallbackModel by lazy {
        buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, parentAssistantInstruction)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamChildTutorReply(
        childName: String,
        childAge: Int,
        history: List<AiChatMessage>,
        userMessage: String,
        onChunk: (String) -> Unit,
    ): Result<String> {
        return try {
            val modelHistory = history
                .filter { !it.isError }
                .takeLast(10)
                .map { msg -> content(msg.role) { text(msg.text) } }

            val contextualPrompt = "Çocuğun adı: $childName, yaşı: $childAge. Mesaj: $userMessage"
            val fullText = runWithFallback(childPrimaryModel, childFallbackModel) { model ->
                val chat = model.startChat(history = modelHistory)
                val acc = StringBuilder()
                chat.sendMessageStream(contextualPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        acc.append(delta)
                        onChunk(acc.toString())
                    }
                }
                acc.toString()
            }
            if (fullText.isBlank()) {
                Result.failure(IllegalStateException("Yapay zekâ boş bir yanıt döndürdü. Lütfen tekrar dene."))
            } else {
                Result.success(fullText)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Child tutor timed out", e)
            Result.failure(IllegalStateException("Bağlantı zaman aşımına uğradı. İnternetini kontrol edip tekrar deneyebilirsin."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Child tutor generation failed", e)
            Result.failure(IllegalStateException(e.localizedMessage ?: "Şu an yapay zekâ öğretmenine ulaşılamıyor. Temel oyunlar çevrimdışı çalışmaya devam ediyor."))
        }
    }

    suspend fun streamParentAssistantReply(
        report: ChildDevelopmentReport,
        question: String,
        onChunk: (String) -> Unit,
    ): Result<String> {
        return try {
            val realStatsSummary = buildString {
                appendLine("Çocuk: ${report.child.name}, Yaş: ${report.child.age}")
                appendLine("Toplam gözlem sayısı: ${report.totalAttempts}")
                appendLine("Genel doğruluk: %${report.overallAccuracyPercent}")
                appendLine("Ortalama yanıt süresi: ${report.avgResponseMs} ms")
                appendLine("İpucu kullanım oranı: %${report.hintUsagePercent}")
                appendLine("Toplam tekrar sayısı: ${report.totalRetries}")
                appendLine("Bugün oynanan süre: ${report.child.todayPlayedSeconds / 60} dk / Limit: ${report.child.dailyLimitMinutes} dk")
                appendLine("Güçlü alanlar: ${report.strongDomains.joinToString { it.domain.shortTitle }.ifBlank { "Henüz yeterli gözlem yok" }}")
                appendLine("Tekrar önerilen alanlar: ${report.practiceDomains.joinToString { it.domain.shortTitle }.ifBlank { "Yok veya veri yetersiz" }}")
                appendLine("Kısa alan özeti:")
                report.domainReports.filter { it.totalAttempts > 0 }.forEach { dr ->
                    appendLine("- ${dr.domain.title}: ${dr.totalAttempts} soru, %${dr.accuracyPercent} doğruluk, durum=${dr.status.labelTr}")
                }
            }
            val prompt = "GERÇEK VERİLER:\n$realStatsSummary\n\nVELİ SORUSU: $question"
            val fullText = runWithFallback(parentPrimaryModel, parentFallbackModel) { model ->
                val acc = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        acc.append(delta)
                        onChunk(acc.toString())
                    }
                }
                acc.toString()
            }
            if (fullText.isBlank()) {
                Result.failure(IllegalStateException("Veli asistanından boş yanıt döndü."))
            } else {
                Result.success(fullText)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Parent assistant timed out", e)
            Result.failure(IllegalStateException("Veli asistanı zaman aşımına uğradı. Lütfen tekrar deneyin."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Parent assistant failed", e)
            Result.failure(IllegalStateException(e.localizedMessage ?: "Veli asistanına ulaşılamıyor. İnternet bağlantısını kontrol edin."))
        }
    }
}
