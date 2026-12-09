package com.manof2morrow.guitar365.audio

import com.manof2morrow.guitar365.data.Chord
import com.manof2morrow.guitar365.data.Chords
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.log2
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Listens to a strummed chord and works out which notes are sounding
 * (a 12-bin "chroma" profile), then compares it to chord shapes.
 * Approximate by nature: overtones and room noise affect it.
 */
class ChordAnalyzer {
    companion object {
        const val FRAME = 8192
        const val HOP = 4096
        private const val MIN_HZ = 70.0
        private const val MAX_HZ = 1050.0
        private const val SILENCE_RMS = 0.012f
    }

    private val chroma = DoubleArray(12)
    private var loudFrames = 0
    private val window = DoubleArray(FRAME) { 0.5 - 0.5 * cos(2 * PI * it / (FRAME - 1)) }

    @Synchronized
    fun reset() {
        chroma.fill(0.0)
        loudFrames = 0
    }

    @Synchronized
    fun add(frame: FloatArray) {
        val level = rms(frame)
        if (level < SILENCE_RMS) return
        loudFrames++
        val re = DoubleArray(FRAME) { frame[it] * window[it] }
        val im = DoubleArray(FRAME)
        fft(re, im)
        val half = FRAME / 2
        val mag = DoubleArray(half) { sqrt(re[it] * re[it] + im[it] * im[it]) }
        val kMin = (MIN_HZ * FRAME / SAMPLE_RATE).toInt().coerceAtLeast(2)
        val kMax = (MAX_HZ * FRAME / SAMPLE_RATE).toInt().coerceAtMost(half - 2)
        var maxMag = 0.0
        for (k in kMin..kMax) if (mag[k] > maxMag) maxMag = mag[k]
        if (maxMag <= 0) return
        val frameChroma = DoubleArray(12)
        for (k in kMin..kMax) {
            val b = mag[k]
            if (b < 0.05 * maxMag || b <= mag[k - 1] || b < mag[k + 1]) continue
            val a = mag[k - 1]; val c = mag[k + 1]
            val den = a - 2 * b + c
            val p = if (den != 0.0) 0.5 * (a - c) / den else 0.0
            val f = (k + p) * SAMPLE_RATE / FRAME
            val midi = 69 + 12 * log2(f / 440.0)
            val nearest = midi.roundToInt()
            val closeness = (1 - 2 * abs(midi - nearest)).coerceAtLeast(0.0)
            // Higher partials are mostly overtones, so weight low notes more.
            frameChroma[((nearest % 12) + 12) % 12] += b * closeness / (1 + f / 400.0)
        }
        val norm = sqrt(frameChroma.sumOf { it * it })
        if (norm > 0) for (i in 0..11) chroma[i] += frameChroma[i] / norm
    }

    data class Result(
        val heardSomething: Boolean,
        val target: Chord,
        val targetScore: Double,
        val best: Chord?,
        val bestScore: Double,
        val strongNotes: List<String>,
        val missingNotes: List<String>,
    ) {
        val sameNotesAsBest get() = best != null && best.pitchClasses == target.pitchClasses
        val verdict: Verdict
            get() = when {
                !heardSomething -> Verdict.SILENT
                (best == target || sameNotesAsBest || targetScore >= bestScore - 0.03) && targetScore >= 0.72 -> Verdict.GOOD
                targetScore >= 0.55 -> Verdict.CLOSE
                else -> Verdict.WRONG
            }
    }

    enum class Verdict { SILENT, GOOD, CLOSE, WRONG }

    @Synchronized
    fun evaluate(target: Chord, candidates: List<Chord> = Chords.all): Result {
        if (loudFrames < 2) return Result(false, target, 0.0, null, 0.0, emptyList(), emptyList())
        val norm = sqrt(chroma.sumOf { it * it })
        val v = DoubleArray(12) { if (norm > 0) chroma[it] / norm else 0.0 }
        fun score(ch: Chord): Double {
            val t = DoubleArray(12)
            ch.pitchClasses.forEach { t[it] = 1.0 }
            t[ch.bassPitchClass] += 0.3
            val tn = sqrt(t.sumOf { it * it })
            return (0..11).sumOf { v[it] * t[it] } / tn
        }
        val targetScore = score(target)
        val best = candidates.maxBy { score(it) }
        val max = v.max()
        val strong = (0..11).filter { v[it] >= 0.45 * max }.map { Notes.NAMES[it] }
        val missing = target.pitchClasses.filter { v[it] < 0.2 * max }.map { Notes.NAMES[it] }
        return Result(true, target, targetScore, best, score(best), strong, missing)
    }
}

/** In-place iterative radix-2 FFT. Size must be a power of two. */
fun fft(re: DoubleArray, im: DoubleArray) {
    val n = re.size
    var j = 0
    for (i in 1 until n) {
        var bit = n shr 1
        while (j and bit != 0) { j = j xor bit; bit = bit shr 1 }
        j = j xor bit
        if (i < j) {
            val tr = re[i]; re[i] = re[j]; re[j] = tr
            val ti = im[i]; im[i] = im[j]; im[j] = ti
        }
    }
    var len = 2
    while (len <= n) {
        val ang = -2 * PI / len
        val wr = cos(ang); val wi = sin(ang)
        var i = 0
        while (i < n) {
            var cr = 1.0; var ci = 0.0
            for (k in 0 until len / 2) {
                val ur = re[i + k]; val ui = im[i + k]
                val xr = re[i + k + len / 2]; val xi = im[i + k + len / 2]
                val vr = xr * cr - xi * ci
                val vi = xr * ci + xi * cr
                re[i + k] = ur + vr; im[i + k] = ui + vi
                re[i + k + len / 2] = ur - vr; im[i + k + len / 2] = ui - vi
                val ncr = cr * wr - ci * wi
                ci = cr * wi + ci * wr
                cr = ncr
            }
            i += len
        }
        len = len shl 1
    }
}

/**
 * Hands-free chord checking: waits for a strum (a sudden jump in loudness),
 * captures the next few seconds, then reports and waits for the next strum.
 * Call [feed] from the mic thread.
 */
class StrumListener(
    private val analyzer: ChordAnalyzer,
    private val captureFrames: Int = 32, // ~3 seconds at 4096-sample hops
    private val onLevel: (Float) -> Unit,
    private val onStrum: () -> Unit,
    private val onCaptured: () -> Unit,
) {
    private var capturing = false
    private var count = 0
    private var prevLevel = 0f

    fun feed(frame: FloatArray) {
        val level = rms(frame)
        onLevel(level)
        if (!capturing) {
            if (level > 0.015f && level > 2f * prevLevel) {
                analyzer.reset()
                analyzer.add(frame)
                capturing = true
                count = 1
                onStrum()
            }
        } else {
            analyzer.add(frame)
            if (++count >= captureFrames) {
                capturing = false
                onCaptured()
            }
        }
        prevLevel = level
    }
}
