package com.example.engine

/**
 * Oyun döngüsünde GC allocation'ı sıfıra yakın tutan önceden tahsis edilmiş partikül havuzu.
 * Instantiate/Destroy yerine aktif bayraklarını yeniden kullanır.
 */
class ParticlePool(val capacity: Int = 64) {
    val x = FloatArray(capacity)
    val y = FloatArray(capacity)
    val z = FloatArray(capacity)
    val vx = FloatArray(capacity)
    val vy = FloatArray(capacity)
    val vz = FloatArray(capacity)
    val size = FloatArray(capacity)
    val alpha = FloatArray(capacity)
    val phase = FloatArray(capacity)
    val active = BooleanArray(capacity)

    private var activeCount = 0

    init {
        reset(capacity)
    }

    fun reset(maxToActivate: Int) {
        val limit = maxToActivate.coerceIn(0, capacity)
        activeCount = limit
        for (i in 0 until capacity) {
            if (i < limit) {
                active[i] = true
                val angle = (i * 2.39996f)
                val radius = 1.15f + (i % 7) * 0.22f
                x[i] = kotlin.math.cos(angle) * radius
                y[i] = ((i % 9) - 4) * 0.22f
                z[i] = kotlin.math.sin(angle) * radius
                vx[i] = (kotlin.math.sin(i * 1.3f)) * 0.14f
                vy[i] = 0.08f + (i % 5) * 0.03f
                vz[i] = (kotlin.math.cos(i * 1.7f)) * 0.14f
                size[i] = 2.2f + (i % 4) * 1.1f
                alpha[i] = 0.35f + (i % 5) * 0.12f
                phase[i] = i * 0.7f
            } else {
                active[i] = false
            }
        }
    }

    fun setActiveLimit(maxToActivate: Int) {
        val limit = maxToActivate.coerceIn(0, capacity)
        if (limit == activeCount) return
        for (i in 0 until capacity) {
            active[i] = i < limit
        }
        activeCount = limit
    }

    fun step(dtSec: Float, timeSec: Float) {
        val clampedDt = dtSec.coerceIn(0f, 0.05f)
        for (i in 0 until activeCount) {
            y[i] += vy[i] * clampedDt
            val orbitShift = kotlin.math.sin(timeSec * 0.9f + phase[i]) * 0.08f * clampedDt
            x[i] += vx[i] * clampedDt + orbitShift
            z[i] += vz[i] * clampedDt - orbitShift
            if (y[i] > 1.35f) {
                y[i] = -1.2f
            }
        }
    }
}
