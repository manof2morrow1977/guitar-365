package com.manof2morrow.guitar365.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlin.math.abs
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

const val SAMPLE_RATE = 44100

/**
 * Reads the microphone on a background thread and hands out a sliding
 * window of [frameSize] samples every [hop] samples.
 */
class MicInput(
    private val frameSize: Int,
    private val hop: Int,
    private val onFrame: (FloatArray) -> Unit,
) {
    @Volatile private var running = false
    private var thread: Thread? = null

    /** Call only after RECORD_AUDIO has been granted. Returns false if the mic couldn't open. */
    @SuppressLint("MissingPermission")
    fun start(): Boolean {
        if (running) return true
        val minBuf = AudioRecord.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val rec = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC, SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT, maxOf(minBuf, hop * 2 * 4),
            )
        } catch (e: Exception) {
            return false
        }
        if (rec.state != AudioRecord.STATE_INITIALIZED) {
            rec.release()
            return false
        }
        running = true
        thread = Thread {
            val window = FloatArray(frameSize)
            val chunk = ShortArray(hop)
            try {
                rec.startRecording()
                while (running) {
                    var got = 0
                    while (got < hop && running) {
                        val n = rec.read(chunk, got, hop - got)
                        if (n <= 0) break
                        got += n
                    }
                    if (got < hop) continue
                    System.arraycopy(window, hop, window, 0, frameSize - hop)
                    for (i in 0 until hop) window[frameSize - hop + i] = chunk[i] / 32768f
                    onFrame(window.copyOf())
                }
            } finally {
                try { rec.stop() } catch (_: Exception) {}
                rec.release()
            }
        }.apply { name = "mic"; start() }
        return true
    }

    fun stop() {
        running = false
        thread?.join(500)
        thread = null
    }
}

fun rms(x: FloatArray): Float {
    var s = 0.0
    for (v in x) s += v * v
    return sqrt(s / x.size).toFloat()
}

/** YIN pitch detection. Returns frequency in Hz, or -1 if no clear pitch. */
fun detectPitch(x: FloatArray, sampleRate: Int = SAMPLE_RATE, minHz: Float = 60f, maxHz: Float = 1200f, threshold: Float = 0.15f): Float {
    val tauMin = (sampleRate / maxHz).toInt()
    val tauMax = minOf((sampleRate / minHz).toInt(), x.size / 2)
    val w = x.size - tauMax
    val d = FloatArray(tauMax + 1)
    for (tau in 1..tauMax) {
        var s = 0f
        for (i in 0 until w) {
            val diff = x[i] - x[i + tau]
            s += diff * diff
        }
        d[tau] = s
    }
    val cmnd = FloatArray(tauMax + 1)
    cmnd[0] = 1f
    var running = 0f
    for (tau in 1..tauMax) {
        running += d[tau]
        cmnd[tau] = if (running == 0f) 1f else d[tau] * tau / running
    }
    var tau = tauMin
    var found = -1
    while (tau <= tauMax) {
        if (cmnd[tau] < threshold) {
            while (tau + 1 <= tauMax && cmnd[tau + 1] < cmnd[tau]) tau++
            found = tau
            break
        }
        tau++
    }
    if (found < 0) return -1f
    val t = found
    val refined = if (t in 2 until tauMax) {
        val a = cmnd[t - 1]; val b = cmnd[t]; val c = cmnd[t + 1]
        val den = a + c - 2 * b
        if (den != 0f) t + (a - c) / (2 * den) else t.toFloat()
    } else t.toFloat()
    return sampleRate / refined
}

object Notes {
    val NAMES = arrayOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")

    fun midi(freq: Float): Float = 69f + 12f * log2(freq / 440f)
    fun freq(midi: Int): Float = 440f * 2f.pow((midi - 69) / 12f)
    fun name(midi: Int): String = NAMES[((midi % 12) + 12) % 12]
    fun nameWithOctave(midi: Int): String = name(midi) + (midi / 12 - 1)

    /** Standard tuning, low to high. */
    val STRINGS = listOf(40 to "E", 45 to "A", 50 to "D", 55 to "G", 59 to "B", 64 to "e")

    data class Reading(val freq: Float, val midi: Int, val cents: Float, val stringIndex: Int)

    fun read(freq: Float): Reading {
        val m = midi(freq)
        val nearest = m.roundToInt()
        val cents = (m - nearest) * 100f
        val string = STRINGS.indices.minBy { abs(STRINGS[it].first - m) }
        return Reading(freq, nearest, cents, string)
    }
}
