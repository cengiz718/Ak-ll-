package com.example.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Sıfır dış dosya gerektiren, düşük bellekli prosedürel ses efekt motoru (AudioTrack PCM).
 * Tıklama, sekme geçişi, doğru/yanlış cevap, seri kombo, seviye tamamlama, ipucu ve
 * sahne temizleme seslerini anında üretir ve düşük bellekte tamponları serbest bırakır.
 */
class SoundFxEngine {
    @Volatile
    var enabled: Boolean = true

    private val executor = Executors.newSingleThreadExecutor()
    private val sampleRate = 22050
    private val attrs = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
    private val format = AudioFormat.Builder()
        .setSampleRate(sampleRate)
        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
        .build()

    // Compact cached PCM buffers (total < 120 KB!)
    private var clickPcm: ShortArray? = null
    private var tabPcm: ShortArray? = null
    private var hintPcm: ShortArray? = null
    private var wrongPcm: ShortArray? = null
    private var startPcm: ShortArray? = null
    private var purgePcm: ShortArray? = null
    private var fanfarePcm: ShortArray? = null
    private var pokePcm: ShortArray? = null

    fun playClick() {
        playCached({ clickPcm ?: synthTone(freqStart = 760.0, freqEnd = 1120.0, durationMs = 42, vol = 0.28).also { clickPcm = it } })
    }

    fun playTabSwitch() {
        playCached({ tabPcm ?: synthTone(freqStart = 520.0, freqEnd = 780.0, durationMs = 58, vol = 0.22).also { tabPcm = it } })
    }

    fun playHint() {
        playCached({ hintPcm ?: synthArpeggio(doubleArrayOf(660.0, 990.0, 1320.0), noteMs = 60, vol = 0.24).also { hintPcm = it } })
    }

    fun playPoke() {
        playCached({ pokePcm ?: synthArpeggio(doubleArrayOf(480.0, 740.0, 620.0, 980.0), noteMs = 45, vol = 0.24).also { pokePcm = it } })
    }

    fun playStartGame() {
        playCached({ startPcm ?: synthArpeggio(doubleArrayOf(392.0, 523.25, 659.25, 783.99), noteMs = 62, vol = 0.26).also { startPcm = it } })
    }

    fun playCorrect(streak: Int) {
        val boost = (streak.coerceIn(1, 8) - 1) * 45.0
        playCached({
            synthArpeggio(
                doubleArrayOf(523.25 + boost, 659.25 + boost, 783.99 + boost),
                noteMs = 58,
                vol = 0.30,
            )
        })
    }

    fun playWrong() {
        playCached({ wrongPcm ?: synthTone(freqStart = 280.0, freqEnd = 145.0, durationMs = 190, vol = 0.28).also { wrongPcm = it } })
    }

    fun playLevelUp() {
        playCached({
            fanfarePcm ?: synthArpeggio(
                doubleArrayOf(523.25, 659.25, 783.99, 1046.5),
                noteMs = 85,
                vol = 0.34,
            ).also { fanfarePcm = it }
        })
    }

    fun playPurge() {
        playCached({ purgePcm ?: synthTone(freqStart = 860.0, freqEnd = 210.0, durationMs = 150, vol = 0.22).also { purgePcm = it } })
    }

    fun playBeatTone(step: Int) {
        val scale = doubleArrayOf(261.63, 293.66, 329.63, 392.00, 440.00, 523.25, 587.33, 659.25)
        val freq = scale[step.coerceIn(0, scale.lastIndex)]
        playCached({ synthTone(freqStart = freq, freqEnd = freq * 1.02, durationMs = 110, vol = 0.26) })
    }

    fun releaseBuffers() {
        clickPcm = null
        tabPcm = null
        hintPcm = null
        wrongPcm = null
        startPcm = null
        purgePcm = null
        fanfarePcm = null
        pokePcm = null
    }

    fun shutdown() {
        releaseBuffers()
        executor.shutdownNow()
    }

    private fun playCached(provider: () -> ShortArray) {
        if (!enabled) return
        try {
            executor.execute {
                var track: AudioTrack? = null
                try {
                    val pcm = provider()
                    val byteLen = pcm.size * 2
                    track = AudioTrack.Builder()
                        .setAudioAttributes(attrs)
                        .setAudioFormat(format)
                        .setBufferSizeInBytes(byteLen)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build()
                    track.write(pcm, 0, pcm.size)
                    track.play()
                    Thread.sleep(((pcm.size.toLong() * 1000L) / sampleRate) + 25L)
                } catch (_: Throwable) {
                    // Fail silently on headless / muted audio backends
                } finally {
                    try {
                        track?.stop()
                        track?.release()
                    } catch (_: Throwable) {
                    }
                }
            }
        } catch (_: Throwable) {
        }
    }

    private fun synthTone(
        freqStart: Double,
        freqEnd: Double,
        durationMs: Int,
        vol: Double,
    ): ShortArray {
        val count = ((sampleRate * durationMs) / 1000).coerceAtLeast(1)
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count.toDouble()
            val freq = freqStart + (freqEnd - freqStart) * t
            phase += (2.0 * PI * freq) / sampleRate
            val env = exp(-t * 4.2) * (1.0 - t * 0.15)
            val s = sin(phase) * env * vol
            out[i] = (s * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthArpeggio(
        freqs: DoubleArray,
        noteMs: Int,
        vol: Double,
    ): ShortArray {
        val noteLen = ((sampleRate * noteMs) / 1000).coerceAtLeast(1)
        val out = ShortArray(noteLen * freqs.size)
        var outIdx = 0
        for (f in freqs) {
            var phase = 0.0
            for (i in 0 until noteLen) {
                val t = i.toDouble() / noteLen.toDouble()
                phase += (2.0 * PI * f) / sampleRate
                val attack = (i.toDouble() / (sampleRate * 0.004)).coerceAtMost(1.0)
                val decay = exp(-t * 3.5)
                val wave = (sin(phase) * 0.8 + sin(phase * 2.0) * 0.2)
                val s = wave * attack * decay * vol
                out[outIdx++] = (s * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return out
    }
}
