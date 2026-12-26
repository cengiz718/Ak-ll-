package com.example.engine

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Gerçek Android TextToSpeech tabanlı Türkçe seslendirme motoru.
 * - Ayarlanabilir konuşma hızı (0.75f .. 1.25f)
 * - Çocuğa ismiyle hitap, soru okuma, kutlama ve cesaretlendirme mesajları
 * - TTS motoru bulunmayan cihazlarda sessizce ve güvenle devam eder.
 */
class TurkishVoiceEngine(context: Context) {
    private var tts: TextToSpeech? = null
    @Volatile private var ready: Boolean = false
    @Volatile var enabled: Boolean = true
    @Volatile var speechRate: Float = 1.0f

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val trLocale = Locale.Builder().setLanguage("tr").setRegion("TR").build()
                    val res = tts?.setLanguage(trLocale)
                    ready = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
                    if (!ready) {
                        // Fall back to default locale if Turkish voice pack isn't installed on emulator
                        tts?.language = Locale.getDefault()
                        ready = true
                    }
                    tts?.setPitch(1.12f) // Friendly slightly bright robot voice
                }
            }
        } catch (_: Throwable) {
            ready = false
        }
    }

    fun speak(text: String, flush: Boolean = true) {
        if (!enabled || !ready || text.isBlank()) return
        try {
            val engine = tts ?: return
            engine.setSpeechRate(speechRate.coerceIn(0.65f, 1.35f))
            val clean = text.replace("\n", ". ").replace("□", "boş kutu")
            engine.speak(
                clean,
                if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
                null,
                "az_tts_${System.nanoTime()}",
            )
        } catch (_: Throwable) {
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Throwable) {
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
        } finally {
            tts = null
            ready = false
        }
    }
}
