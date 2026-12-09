package com.manof2morrow.guitar365.audio

import com.manof2morrow.guitar365.Platform

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Sample-accurate metronome: writes click + silence into an audio stream,
 * so timing never drifts. BPM and beats-per-bar changes apply on the next beat.
 */
class Metronome(private val platform: Platform) {
    @Volatile var bpm: Int = 70
    @Volatile var beatsPerBar: Int = 4
    @Volatile var accentFirst: Boolean = true
    var onBeat: ((Int) -> Unit)? = null

    @Volatile private var running = false
    private var thread: Thread? = null

    private val accent = click(1760.0)
    private val normal = click(1100.0)

    private fun click(hz: Double): ShortArray {
        val len = (SAMPLE_RATE * 0.035).toInt()
        return ShortArray(len) {
            val t = it.toDouble() / SAMPLE_RATE
            (sin(2 * PI * hz * t) * exp(-t * 90) * 0.9 * Short.MAX_VALUE).toInt().toShort()
        }
    }

    val isRunning get() = running

    fun start() {
        if (running) return
        running = true
        thread = Thread {
            val out = platform.openPcmOut(SAMPLE_RATE)
            var beat = 0
            val chunk = 512
            val silence = ShortArray(chunk)
            try {
                while (running) {
                    val samplesPerBeat = SAMPLE_RATE * 60 / bpm.coerceIn(20, 300)
                    if (beat >= beatsPerBar) beat = 0
                    val b = beat
                    platform.postToMain { onBeat?.invoke(b) }
                    val sound = if (b == 0 && accentFirst) accent else normal
                    out.write(sound, 0, minOf(sound.size, samplesPerBeat))
                    var left = samplesPerBeat - sound.size
                    while (left > 0 && running) {
                        val n = minOf(chunk, left)
                        out.write(silence, 0, n)
                        left -= n
                    }
                    beat++
                }
            } finally {
                out.close()
            }
        }.apply { name = "metronome"; priority = Thread.MAX_PRIORITY; start() }
    }

    fun stop() {
        running = false
        thread?.join(500)
        thread = null
        platform.postToMain { onBeat?.invoke(-1) }
    }
}
