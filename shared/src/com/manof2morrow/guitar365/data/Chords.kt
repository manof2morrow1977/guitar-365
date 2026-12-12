package com.manof2morrow.guitar365.data

/**
 * A chord shape. Strings are listed low E -> high e.
 * frets: -1 = muted, 0 = open, n = fret number.
 * fingers: 0 = none, 1..4 = index..pinky.
 */
class Chord(val name: String, val frets: IntArray, val fingers: IntArray) {

    /** Pitch classes (0 = C ... 11 = B) that this fingering actually sounds. */
    val pitchClasses: Set<Int> = frets.indices
        .filter { frets[it] >= 0 }
        .map { (OPEN_MIDI[it] + frets[it]) % 12 }
        .toSet()

    /** The lowest sounding note's pitch class. */
    val bassPitchClass: Int = frets.indices.first { frets[it] >= 0 }.let { (OPEN_MIDI[it] + frets[it]) % 12 }

    val noteNames: List<String> get() = pitchClasses.sorted().map { NOTE_NAMES[it] }

    companion object {
        /** MIDI numbers of the open strings in standard tuning: E2 A2 D3 G3 B3 E4. */
        val OPEN_MIDI = intArrayOf(40, 45, 50, 55, 59, 64)
        val NOTE_NAMES = arrayOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
    }
}

private fun parse(s: String): IntArray = s.map { if (it == 'x') -1 else it.digitToInt() }.toIntArray()
private fun c(name: String, frets: String, fingers: String) = Chord(name, parse(frets), parse(fingers.replace('x', '0')))

object Chords {
    /** In the order the course introduces them. */
    val all: List<Chord> = listOf(
        c("Em", "022000", "023000"),
        c("Am", "x02210", "x02310"),
        c("A", "x02220", "x01230"),
        c("D", "xx0232", "xx0132"),
        c("G", "320003", "210003"),
        c("C", "x32010", "x32010"),
        c("E", "022100", "023100"),
        c("Dm", "xx0231", "xx0231"),
        c("A7", "x02020", "x01020"),
        c("D7", "xx0212", "xx0213"),
        c("E7", "020100", "020100"),
        c("G7", "320001", "320001"),
        c("C7", "x32310", "x32410"),
        c("B7", "x21202", "x21304"),
        c("Fmaj7", "xx3210", "xx3210"),
        c("Cmaj7", "x32000", "x32000"),
        c("Am7", "x02010", "x02010"),
        c("Dsus2", "xx0230", "xx0130"),
        c("Dsus4", "xx0233", "xx0134"),
        c("Asus2", "x02200", "x01200"),
        c("Asus4", "x02230", "x01230"),
        c("E5", "022xxx", "012xxx"),
        c("A5", "x022xx", "x012xx"),
        c("G5", "355xxx", "134xxx"),
        c("C5", "x355xx", "x134xx"),
        c("D5", "x577xx", "x134xx"),
        c("F5", "133xxx", "134xxx"),
        c("A5 (5th fret)", "577xxx", "134xxx"),
        c("Ab5", "466xxx", "134xxx"),
        c("Bb5", "688xxx", "134xxx"),
        Chord("Db5", intArrayOf(9, 11, 11, -1, -1, -1), intArrayOf(1, 3, 4, 0, 0, 0)),
        c("F (small)", "xx3211", "xx3211"),
        c("F", "133211", "134211"),
        c("F#m", "244222", "134111"),
        c("Gm", "355333", "134111"),
        c("Bm", "x24432", "x13421"),
        c("Cm", "x35543", "x13421"),
        c("Bb", "x13331", "x13331"),
        c("B", "x24442", "x13331"),
        c("Dmaj7", "xx0222", "xx0123"),
        c("Amaj7", "x02120", "x02130"),
        c("Bm7", "x20202", "x10203"),
        c("F#m7", "242222", "131111"),
        c("Em7", "020000", "010000"),
    )

    private val byName = all.associateBy { it.name }

    operator fun get(name: String): Chord? = byName[name]
}
