package com.manof2morrow.guitar365

import com.manof2morrow.guitar365.audio.ChordAnalyzer
import com.manof2morrow.guitar365.audio.SAMPLE_RATE
import com.manof2morrow.guitar365.audio.detectPitch
import com.manof2morrow.guitar365.data.Chord
import com.manof2morrow.guitar365.data.Chords
import com.manof2morrow.guitar365.data.Curriculum
import com.manof2morrow.guitar365.data.Exercises
import com.manof2morrow.guitar365.data.PowerChordPlan
import com.manof2morrow.guitar365.audio.StrumListener
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

class CoreTest {
    private fun midiHz(m: Int) = 440.0 * 2.0.pow((m - 69) / 12.0)

    /** Plucked-string-ish tone: 8 harmonics with decaying amplitude. */
    private fun pluck(hz: Double, n: Int, out: FloatArray = FloatArray(n), gain: Double = 0.15, offset: Int = 0): FloatArray {
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            var v = 0.0
            for (h in 1..8) v += sin(2 * PI * hz * h * t) / h.toDouble().pow(1.3)
            out[i] += (v * gain * exp(-t * 1.2)).toFloat()
        }
        return out
    }

    @Test fun curriculum() {
        assertEquals(365, Curriculum.lessons.size)
        Curriculum.lessons.forEachIndexed { i, l ->
            assertEquals(i + 1, l.day)
            assertTrue("day ${l.day} has no steps", l.steps.isNotEmpty())
            l.chords.forEach { assertNotNull("day ${l.day}: unknown chord $it", Chords[it]) }
            assertTrue("day ${l.day} too short: ${l.minutes}", l.minutes >= 25)
            l.steps.forEach { st ->
                st.exercise?.let { id ->
                    val ex = Exercises[id]
                    assertNotNull("day ${l.day}: unknown exercise $id", ex)
                    assertTrue("day ${l.day} uses $id before unlock ${ex!!.unlockDay}", ex.unlockDay <= l.day)
                }
            }
        }
        Curriculum.weeks.forEach { w -> (w.chords + w.progression).forEach { assertNotNull("week ${w.n}: $it", Chords[it]) } }
        // every progression chord is unlocked by the time it's used
        Curriculum.weeks.forEach { w ->
            val unlocked = Curriculum.chordsUnlockedBy((w.n - 1) * 7 + 1)
            w.progression.distinct().forEach { c ->
                val isPower = c.endsWith("5")
                assertTrue("week ${w.n} uses $c before it's taught", c in unlocked || isPower && c in unlocked)
            }
        }
        println("Days: ${Curriculum.lessons.size}, chords: ${Chords.all.size}")
        listOf(1, 4, 9, 15, 50, 100, 182, 250, 364, 365).forEach { d ->
            val l = Curriculum.lesson(d); println("Day $d [w${l.week}] ${l.title} (${l.minutes}m, bpm=${l.bpm}) chords=${l.chords}")
        }
        for (d in listOf(1, 59)) { println("--- Day $d (${Curriculum.lesson(d).minutes} min):"); Curriculum.lesson(d).steps.forEach { println("  * ${it.minutes}m ${it.title}: ${it.text.take(90)} ${it.exercise ?: ""}") } }
        println("Lesson minutes range: ${Curriculum.lessons.minOf { it.minutes }}-${Curriculum.lessons.maxOf { it.minutes }}")
        println(Exercises["spider"]!!.tab!!.lines().take(6).joinToString("\n"))
    }

    @Test fun powerChordPlan() {
        assertEquals(21, PowerChordPlan.lessons.size)
        PowerChordPlan.lessons.forEachIndexed { i, l ->
            assertEquals(i + 1, l.day)
            assertTrue("plan day ${l.day} is ${l.minutes} min", l.minutes in 15..20)
            l.chords.forEach { assertNotNull("plan day ${l.day}: unknown chord $it", Chords[it]) }
            l.steps.forEach { st -> st.exercise?.let { assertNotNull("plan day ${l.day}: unknown exercise $it", Exercises[it]) } }
        }
        PowerChordPlan.chords.forEach { assertNotNull(it, Chords[it]) }
        assertEquals(setOf(10, 5), Chords["Bb5"]!!.pitchClasses)   // Bb F
        assertEquals(setOf(8, 3), Chords["Ab5"]!!.pitchClasses)    // Ab Eb
        assertEquals(setOf(1, 8), Chords["Db5"]!!.pitchClasses)    // Db Ab
        assertEquals(setOf(9, 4), Chords["A5 (5th fret)"]!!.pitchClasses)
        println("Plan minutes: " + PowerChordPlan.lessons.joinToString { "${it.minutes}" })
        println(Exercises["power-shift"]!!.tab)
    }

    @Test fun chordPitchClasses() {
        assertEquals(setOf(4, 7, 11), Chords["Em"]!!.pitchClasses)      // E G B
        assertEquals(setOf(0, 4, 7), Chords["C"]!!.pitchClasses)        // C E G
        assertEquals(setOf(7, 11, 2), Chords["G"]!!.pitchClasses)       // G B D
        assertEquals(setOf(2, 6, 9), Chords["D"]!!.pitchClasses)
        assertEquals(setOf(5, 9, 0), Chords["F"]!!.pitchClasses)
        assertEquals(setOf(11, 2, 6), Chords["Bm"]!!.pitchClasses)
        assertEquals(setOf(9, 1, 4, 7), Chords["A7"]!!.pitchClasses)
        assertEquals(setOf(11, 3, 6, 9), Chords["B7"]!!.pitchClasses)
        assertEquals(setOf(6, 9, 1), Chords["F#m"]!!.pitchClasses)
        assertEquals(setOf(10, 2, 5), Chords["Bb"]!!.pitchClasses)
        assertEquals(setOf(2, 6, 9, 1), Chords["Dmaj7"]!!.pitchClasses)
        assertEquals(setOf(11, 2, 6, 9), Chords["Bm7"]!!.pitchClasses)
        // every major/minor triad named chord contains its root
        Chords.all.forEach { c ->
            val root = Chord.NOTE_NAMES.indexOf(c.name.takeWhile { it != ' ' }.let { n -> if (n.length > 1 && n[1] in "#b") n.substring(0, 2) else n.substring(0, 1) }.replace("Bb", "A#").replace("Db", "C#").replace("Ab", "G#"))
            assertTrue("${c.name} missing root", root in c.pitchClasses)
        }
    }

    @Test fun tuner() {
        for ((m, name) in listOf(40 to "E2", 45 to "A2", 50 to "D3", 55 to "G3", 59 to "B3", 64 to "E4", 52 to "E3 slightly sharp")) {
            val hz = midiHz(m) * if (name.contains("sharp")) 1.01 else 1.0
            val f = detectPitch(pluck(hz, 4096))
            val cents = 1200 * kotlin.math.ln(f / hz) / kotlin.math.ln(2.0)
            println("Tuner $name: expected %.2f got %.2f (%.1f cents)".format(hz, f, cents))
            assertTrue("$name off by $cents cents", abs(cents) < 3)
        }
    }

    private fun strum(chord: Chord, detune: Double = 0.0, noise: Double = 0.0): FloatArray {
        val n = SAMPLE_RATE * 3
        val out = FloatArray(n)
        val rnd = Random(1)
        chord.frets.forEachIndexed { s, f ->
            if (f < 0) return@forEachIndexed
            val hz = midiHz(Chord.OPEN_MIDI[s] + f) * (1 + detune * (rnd.nextDouble() - 0.5))
            pluck(hz, n, out, 0.08)
        }
        if (noise > 0) for (i in out.indices) out[i] += ((rnd.nextDouble() - 0.5) * noise).toFloat()
        return out
    }

    private fun analyze(audio: FloatArray, target: Chord): ChordAnalyzer.Result {
        val a = ChordAnalyzer()
        var i = 0
        while (i + ChordAnalyzer.FRAME <= audio.size) {
            a.add(audio.copyOfRange(i, i + ChordAnalyzer.FRAME)); i += ChordAnalyzer.HOP
        }
        return a.evaluate(target)
    }

    @Test fun chordCheck() {
        var good = 0
        val bad = mutableListOf<String>()
        for (c in Chords.all) {
            val r = analyze(strum(c, detune = 0.004, noise = 0.02), c)
            val ok = r.verdict == ChordAnalyzer.Verdict.GOOD
            if (ok) good++ else bad += "${c.name} -> ${r.verdict} best=${r.best?.name} ${"%.2f".format(r.targetScore)} vs ${"%.2f".format(r.bestScore)}"
        }
        println("Chord check correct chord accepted: $good / ${Chords.all.size}"); bad.forEach { println("  MISS $it") }
        assertTrue(good >= Chords.all.size - 3)

        // wrong chord should NOT pass
        val pairs = listOf("Em" to "Am", "G" to "C", "A" to "Am", "E" to "Em", "D" to "Dm", "C" to "Am", "G" to "Em", "D" to "A", "F" to "C", "Bm" to "D")
        var rejected = 0
        for ((played, target) in pairs) {
            val r = analyze(strum(Chords[played]!!, 0.004, 0.02), Chords[target]!!)
            println("Played $played, target $target -> ${r.verdict} (best ${r.best?.name}, missing ${r.missingNotes})")
            if (r.verdict != ChordAnalyzer.Verdict.GOOD) rejected++
        }
        println("Wrong chords rejected: $rejected / ${pairs.size}")
        assertTrue(rejected >= pairs.size - 2)

        // muted string: Em with G string dead -> should not be GOOD
        val muted = Chord("Em-muted", intArrayOf(0, 2, 2, -1, -1, 0), intArrayOf(0, 2, 3, 0, 0, 0))
        val r = analyze(strum(muted, 0.004, 0.02), Chords["Em"]!!)
        println("Em with G+B muted -> ${r.verdict}, missing ${r.missingNotes}")

        // hands-free listener: silence, strum, ring, silence, second strum
        val audio = FloatArray(SAMPLE_RATE) + strum(Chords["G"]!!, 0.004, 0.02) + FloatArray(SAMPLE_RATE) + strum(Chords["G"]!!, 0.004, 0.02)
        val an = ChordAnalyzer()
        var strums = 0
        val verdicts = mutableListOf<ChordAnalyzer.Verdict>()
        val listener = StrumListener(an, onLevel = {}, onStrum = { strums++ }, onCaptured = { verdicts += an.evaluate(Chords["G"]!!).verdict })
        var j = 0
        while (j + ChordAnalyzer.FRAME <= audio.size) { listener.feed(audio.copyOfRange(j, j + ChordAnalyzer.FRAME)); j += ChordAnalyzer.HOP }
        println("Listener: strums=$strums verdicts=$verdicts")
        assertEquals(2, strums)
        assertEquals(listOf(ChordAnalyzer.Verdict.GOOD, ChordAnalyzer.Verdict.GOOD), verdicts)

        // silence
        assertEquals(ChordAnalyzer.Verdict.SILENT, analyze(FloatArray(SAMPLE_RATE * 3), Chords["Em"]!!).verdict)
    }
}
