package com.manof2morrow.guitar365.data

enum class ExerciseCategory(val label: String) {
    WarmUp("Warm-up"),
    Fretting("Fretting hand"),
    Picking("Picking"),
    Strumming("Strumming"),
    Changes("Chord changes"),
    Lead("Scales & lead"),
    Rhythm("Rhythm"),
    Fingerstyle("Fingerstyle"),
}

data class Exercise(
    val id: String,
    val name: String,
    val category: ExerciseCategory,
    val minutes: Int,
    val bpm: Int?,
    /** First course day this exercise becomes available. */
    val unlockDay: Int,
    val goal: String,
    val how: List<String>,
    val tab: String? = null,
    val tip: String,
)

/**
 * Builds guitar tab text. Each note is (string, fret) where string 1 = high e, 6 = low E.
 * Fret text may include technique letters, e.g. "0h2" (hammer-on) or "7b9" (bend).
 */
fun tab(vararg notes: Pair<Int, String>, perLine: Int = 16): String {
    val names = listOf("e", "B", "G", "D", "A", "E")
    return notes.toList().chunked(perLine).joinToString("\n\n") { chunk ->
        val lines = Array(6) { StringBuilder(names[it] + "|-") }
        for ((string, fret) in chunk) {
            for (s in 0..5) {
                lines[s].append(if (s == string - 1) fret else "-".repeat(fret.length)).append("-")
            }
        }
        lines.joinToString("\n") { it.append("|").toString() }
    }
}

private fun n(string: Int, vararg frets: Int) = frets.map { string to it.toString() }

object Exercises {
    val all: List<Exercise> = listOf(
        // ---------------- Warm-up
        Exercise("open-picking", "Open-string picking", ExerciseCategory.WarmUp, 5, 60, 1,
            "Even, steady pick strokes on every string.",
            listOf(
                "Pick the low E string 4 times, one note per click, with downstrokes.",
                "Move to the A string and repeat, then D, G, B and high e, then come back down.",
                "Round 2: down-up on each string (down on the click, up halfway between clicks).",
                "Keep the pick motion small, and keep your forearm resting on the guitar.",
            ),
            tab = tab(*(n(6, 0, 0, 0, 0) + n(5, 0, 0, 0, 0) + n(4, 0, 0, 0, 0) + n(3, 0, 0, 0, 0) + n(2, 0, 0, 0, 0) + n(1, 0, 0, 0, 0)).toTypedArray()),
            tip = "Watch the pick hit the string. Aim for the same volume on every note."),
        Exercise("spider", "Spider (1-2-3-4)", ExerciseCategory.WarmUp, 5, 60, 1,
            "Wake up all four fingers and build accuracy.",
            listOf(
                "Index on fret 1, middle on 2, ring on 3, pinky on 4: one finger per fret.",
                "Play frets 1-2-3-4 on the low E string, then the A string, and so on up to high e.",
                "Come back down: 4-3-2-1 from high e to low E.",
                "Keep each finger down until you need it elsewhere.",
                "When it's clean at 60 BPM, raise it 5 BPM per day.",
            ),
            tab = tab(*(6 downTo 1).flatMap { n(it, 1, 2, 3, 4) }.toTypedArray()),
            tip = "Press just behind the fret, not on top of it."),
        Exercise("chromatic-walk", "Chromatic walk up the neck", ExerciseCategory.WarmUp, 5, 70, 8,
            "Shifting smoothly along the neck.",
            listOf(
                "Play 1-2-3-4 on the low E string, then shift your whole hand up one fret and play 2-3-4-5.",
                "Keep going: 3-4-5-6, 4-5-6-7, 5-6-7-8. Then walk back down.",
                "Repeat on the A string and the high e string.",
                "Shift with the whole hand. Don't let your fingers bunch up.",
            ),
            tab = tab(*(n(6, 1, 2, 3, 4) + n(6, 2, 3, 4, 5) + n(6, 3, 4, 5, 6) + n(6, 4, 5, 6, 7) + n(6, 5, 6, 7, 8)).toTypedArray()),
            tip = "Lighten your grip while shifting, then press again."),

        // ---------------- Fretting hand
        Exercise("lift-place", "Lift and place", ExerciseCategory.Fretting, 4, null, 1,
            "Make chord shapes automatic: muscle memory.",
            listOf(
                "Form the chord and strum it once to check every string rings.",
                "Lift all your fingers about 1 cm off the strings, keeping the shape in the air.",
                "Drop them back down all together. Strum. Fix anything that buzzes.",
                "Do 20 lifts per chord. Try it with your eyes closed on the last 5.",
            ),
            tip = "Fingers should land together, not one by one."),
        Exercise("independence", "Finger independence (1-3-2-4)", ExerciseCategory.Fretting, 5, 60, 15,
            "Control each finger separately.",
            listOf(
                "On each string play frets 1-3-2-4 using fingers 1-3-2-4.",
                "Go from the low E string to high e, then back down.",
                "Second pattern: 1-4-2-3.",
                "Keep unused fingers hovering close to the strings, not flying away.",
            ),
            tab = tab(*(6 downTo 1).flatMap { n(it, 1, 3, 2, 4) }.toTypedArray()),
            tip = "Slow is fine. This trains control, not speed."),
        Exercise("trills", "Hammer-on and pull-off trills", ExerciseCategory.Fretting, 5, 60, 113,
            "Strength and speed in the fretting hand.",
            listOf(
                "On the G string: pick the open string, hammer on to fret 2, pull off back to open. Repeat, picking only once every 4 notes.",
                "Then 2h4p2 with fingers 1 and 3.",
                "Then 5h7p5 and 5h8p5 on the B string.",
                "Rest after each 30 seconds. Stop if your hand aches.",
            ),
            tab = tab(3 to "0h2p0", 3 to "2h4p2", 2 to "5h7p5", 2 to "5h8p5", perLine = 8),
            tip = "Pull off slightly downward, as if plucking the string with your fingertip."),
        Exercise("barre-builder", "Barre strength builder", ExerciseCategory.Fretting, 5, null, 162,
            "Build a clean barre without squeezing to death.",
            listOf(
                "Lay your index finger across all six strings at the 5th fret (it's easier higher up).",
                "Pick each string one at a time. Roll the finger slightly onto its bony edge until all six ring.",
                "Hold for 10 seconds, relax for 10. Repeat 5 times.",
                "Move to fret 3, then fret 1 as it gets easier.",
            ),
            tip = "Pull back gently with your arm instead of squeezing with your thumb."),

        // ---------------- Picking
        Exercise("string-skip", "String skipping", ExerciseCategory.Picking, 5, 60, 57,
            "Accurate picking when jumping strings.",
            listOf(
                "Pick open strings in this order: E-D, A-G, D-B, G-e, then back down.",
                "Use strict alternate picking (down-up-down-up).",
                "Then try it on fret 2 with your 2nd finger.",
            ),
            tab = tab(*(n(6, 0) + n(4, 0) + n(5, 0) + n(3, 0) + n(4, 0) + n(2, 0) + n(3, 0) + n(1, 0)).toTypedArray()),
            tip = "Small, controlled motions. The pick should barely clear each string."),
        Exercise("tremolo", "Alternate picking tremolo", ExerciseCategory.Picking, 4, 70, 30,
            "Fast, even down-up picking on one string.",
            listOf(
                "On the open high e: 4 notes per click (down-up-down-up) at 70 BPM for 30 seconds.",
                "Rest 15 seconds. Repeat on the B and G strings.",
                "Then fret the 5th fret and keep picking.",
            ),
            tip = "The motion comes from the wrist, like shaking water off your hand."),
        Exercise("pentatonic-3s", "Pentatonic in groups of 3", ExerciseCategory.Picking, 6, 60, 127,
            "Turn the scale into fluid lead-guitar lines.",
            listOf(
                "Using the A minor pentatonic box at the 5th fret, play notes 1-2-3, then 2-3-4, then 3-4-5, and so on up the scale.",
                "Then come back down the same way.",
                "Alternate pick everything.",
            ),
            tab = tab(*(n(6, 5, 8) + n(5, 5) + n(6, 8) + n(5, 5, 7) + n(5, 5, 7) + n(4, 5) + n(5, 7) + n(4, 5, 7)).toTypedArray()),
            tip = "Say the groups in your head: 'one-two-three, two-three-four...'."),

        // ---------------- Strumming
        Exercise("muted-strum", "Muted pendulum strum", ExerciseCategory.Strumming, 4, 70, 22,
            "A steady, never-stopping strumming hand.",
            listOf(
                "Lay your fretting hand lightly across the strings to mute them.",
                "Strum down on every click and up between clicks: 'down-up, down-up'.",
                "Count out loud: '1 & 2 & 3 & 4 &'.",
                "Keep it going for 2 minutes without stopping.",
            ),
            tip = "It's a pendulum. The hand never stops moving, even when you skip a strum."),
        Exercise("folk-strum", "Folk strum: D . D U . U D U", ExerciseCategory.Strumming, 6, 70, 50,
            "The most useful strum pattern in pop and folk.",
            listOf(
                "Count '1 & 2 & 3 & 4 &'. Strum: 1 down, 2 down, & up, (3 miss), & up, 4 down, & up.",
                "On beat 3 your hand still goes down. It just misses the strings.",
                "Practise on muted strings first, then on a G chord, then G-C-D.",
            ),
            tip = "Say 'down, down-up, up-down-up' as you play."),
        Exercise("backbeat", "Accent the backbeat", ExerciseCategory.Strumming, 4, 75, 64,
            "Make strumming groove.",
            listOf(
                "Strum steady down-ups on any chord.",
                "Hit the downstrokes on beats 2 and 4 harder than the rest.",
                "Then try accenting only the upstrokes, which sounds funky and syncopated.",
            ),
            tip = "Exaggerate the accents at first. You can tone it down later."),
        Exercise("funk-16ths", "16th-note funk chucks", ExerciseCategory.Strumming, 5, 70, 267,
            "Tight, percussive rhythm guitar.",
            listOf(
                "Strum four times per click: 'D U D U'.",
                "Release fretting pressure on beats 2 and 4 to make a muted 'chuck'.",
                "Use Em7 or A7 and play for 2 minutes without stopping.",
            ),
            tip = "Keep your wrist loose. Tension kills funk."),

        Exercise("palm-mute", "Palm muting", ExerciseCategory.Strumming, 5, 70, 1,
            "The chunky, muted rock sound.",
            listOf(
                "Rest the edge of your picking hand (below the little finger) on the strings, right where they meet the bridge.",
                "Pick the open low E string with downstrokes, two per click. It should sound short and chunky but still have a pitch.",
                "Slide your palm towards the neck until the note dies, then back towards the bridge until it rings freely. The sweet spot is in between.",
                "Now palm-mute a power chord. Keep your palm in place and move only from the wrist.",
            ),
            tip = "Keep your palm relaxed. Pressing harder makes the notes go sharp and dead."),
        Exercise("power-shift", "Power chord shifts", ExerciseCategory.Changes, 5, 60, 1,
            "Move one locked shape cleanly around the neck.",
            listOf(
                "Make the power chord shape: index on the low E string, ring and pinky two frets higher on the A and D strings.",
                "Line 1: 5th fret (A5), 3rd fret (G5), 1st fret (F5), back to the 3rd. One bar of downstrokes each.",
                "Line 2: bigger jumps. 1st fret (F5) to 6th (Bb5), 4th (Ab5) to 9th (Db5).",
                "Ease off the pressure as you move, keep the shape locked, and press again when you land.",
            ),
            tab = """
                e|----------------|  |----------------|
                B|----------------|  |----------------|
                G|----------------|  |----------------|
                D|-7---5---3---5--|  |-3---8---6---11-|
                A|-7---5---3---5--|  |-3---8---6---11-|
                E|-5---3---1---3--|  |-1---6---4---9--|
                  A5  G5  F5  G5      F5  Bb5 Ab5 Db5
            """.trimIndent(),
            tip = "Look at the target fret before you move. Your hand follows your eyes."),
        Exercise("choke-mute", "Choke and scratch", ExerciseCategory.Strumming, 5, 70, 1,
            "Stop a chord dead and play muted 'scratch' strums.",
            listOf(
                "Strum a power chord and let it ring.",
                "Now relax your fretting fingers so they still touch the strings but don't press them down. The sound stops instantly. That's a choke.",
                "Strum while the strings are relaxed: you get a percussive 'chk'. That's a scratch.",
                "Alternate: 2 ringing strums, 2 scratches. Then 1 ring, 3 scratches.",
            ),
            tip = "Keep the strumming hand moving the whole time. Only the fretting hand changes."),

        // ---------------- Chord changes
        Exercise("one-minute", "One-minute changes", ExerciseCategory.Changes, 5, null, 7,
            "The fastest way to get chord changes smooth.",
            listOf(
                "Pick two chords you're learning (for example Em and Am).",
                "Set the timer for 1 minute. Switch back and forth, strumming once per chord.",
                "Count every change. Write the number in your practice log.",
                "Do this daily and watch the number climb. 30+ per minute is a good goal.",
            ),
            tip = "Accuracy first: a change only counts if the chord rings cleanly."),
        Exercise("anchor", "Anchor-finger changes", ExerciseCategory.Changes, 5, 60, 29,
            "Use shared fingers to change chords faster.",
            listOf(
                "C to Am: fingers 1 and 2 stay down. Only finger 3 moves (A string 3rd fret to G string 2nd fret).",
                "Am to E: keep the exact same shape and move it across by one string.",
                "D to A: both chords use the 2nd fret of the G string. Keep a finger there and move only the others.",
                "Practise each pair 20 times, keeping anchor fingers lightly pressed as you move.",
            ),
            tip = "Before any new change, ask: which finger can stay or slide?"),
        Exercise("early-change", "Change on the last upstroke", ExerciseCategory.Changes, 5, 70, 43,
            "Never be late for the next chord.",
            listOf(
                "Strum 4 down-ups per chord.",
                "On the very last upstroke ('4 &') of each bar, let go and start moving to the next chord.",
                "That upstroke will hit open strings. That's normal and sounds fine.",
                "Practise with G-C-D-Em.",
            ),
            tip = "Pros do this all the time. The open-string strum is part of the sound."),
        Exercise("marathon", "Chord marathon", ExerciseCategory.Changes, 6, 70, 78,
            "Keep every chord you know in shape.",
            listOf(
                "Open the Chords tab. Play every unlocked chord in order, 4 strums each, without stopping.",
                "If a chord is shaky, don't stop. Mark it and come back after.",
                "Finish by playing your 3 shakiest chords 10 times each.",
            ),
            tip = "Do this once a week to keep old chords from going rusty."),

        // ---------------- Scales & lead
        Exercise("ode-to-joy", "First melody: Ode to Joy", ExerciseCategory.Lead, 6, 60, 3,
            "Read tab and play your first tune.",
            listOf(
                "Tab: each line is a string (high e on top). The number tells you which fret; 0 = open string.",
                "Play it slowly, one note per click. Use finger 1 for fret 1 and finger 3 for fret 3.",
                "Line 1 is the main phrase; line 2 is the same tune with a different ending.",
                "When you know it, play it without looking at the tab.",
            ),
            tab = tab(
                *(listOf(1 to 0, 1 to 0, 1 to 1, 1 to 3, 1 to 3, 1 to 1, 1 to 0, 2 to 3, 2 to 1, 2 to 1, 2 to 3, 1 to 0, 1 to 0, 2 to 3, 2 to 3) +
                    listOf(1 to 0, 1 to 0, 1 to 1, 1 to 3, 1 to 3, 1 to 1, 1 to 0, 2 to 3, 2 to 1, 2 to 1, 2 to 3, 1 to 0, 2 to 3, 2 to 1, 2 to 1))
                    .map { it.first to it.second.toString() }.toTypedArray(),
                perLine = 15,
            ),
            tip = "Hum the melody as you play. It helps you hear mistakes."),
        Exercise("pentatonic-box1", "A minor pentatonic, box 1", ExerciseCategory.Lead, 6, 60, 120,
            "The scale behind most rock and blues solos.",
            listOf(
                "Index finger on the 5th fret, ring on 7th, pinky on 8th.",
                "Play up from the low E string to high e, then back down.",
                "Alternate pick: down-up-down-up.",
                "Raise the tempo by 5 BPM once it's clean 3 times in a row.",
            ),
            tab = tab(*(n(6, 5, 8) + n(5, 5, 7) + n(4, 5, 7) + n(3, 5, 7) + n(2, 5, 8) + n(1, 5, 8)).toTypedArray()),
            tip = "The notes on the 5th fret of the low E and D strings are A, the 'home' note."),
        Exercise("g-major-scale", "G major scale, two octaves", ExerciseCategory.Lead, 6, 60, 218,
            "Do-re-mi on the fretboard.",
            listOf(
                "Start on the 3rd fret of the low E string (G).",
                "Use fingers 1, 2 and 4 with one finger per fret (2nd position).",
                "Sing 'do re mi fa sol la ti do' as you go up.",
            ),
            tab = tab(*(n(6, 3, 5) + n(5, 2, 3, 5) + n(4, 2, 4, 5) + n(3, 2, 4, 5) + n(2, 3, 5) + n(1, 2, 3)).toTypedArray()),
            tip = "If a note sounds wrong, it usually is. Trust your ears."),
        Exercise("bend-pitch", "Bend to pitch", ExerciseCategory.Lead, 5, null, 225,
            "Accurate, in-tune string bends.",
            listOf(
                "Play the 9th fret of the B string. That's your target note.",
                "Now play the 7th fret and bend it up until it matches the 9th fret.",
                "Check with the Tuner: the 9th fret of B is C#.",
                "Support the bending finger with the fingers behind it.",
            ),
            tab = tab(2 to "9", 2 to "7b9", 2 to "9", 2 to "7b9", perLine = 8),
            tip = "Push from the wrist, like turning a doorknob, not with the finger alone."),
        Exercise("vibrato", "Vibrato control", ExerciseCategory.Lead, 4, 60, 232,
            "Make long notes sing.",
            listOf(
                "Fret the 7th fret on the G string with your ring finger.",
                "Make small, even bends up and back: 2 wobbles per click.",
                "Then 4 per click. Keep the wobbles the same size.",
            ),
            tip = "Even, controlled vibrato sounds far better than wide, wild vibrato."),

        // ---------------- Rhythm
        Exercise("clap-count", "Clap and count", ExerciseCategory.Rhythm, 4, 70, 3,
            "Feel the beat before you play it.",
            listOf(
                "Start the metronome. Clap on every click and count out loud: '1, 2, 3, 4'.",
                "Now clap twice per click: '1 & 2 & 3 & 4 &'.",
                "Clap only on 1 and 3, then only on 2 and 4.",
                "Finally, strum muted strings instead of clapping.",
            ),
            tip = "Counting out loud feels silly but works."),
        Exercise("speed-ladder", "Tempo ladder", ExerciseCategory.Rhythm, 6, 60, 12,
            "Build speed without losing accuracy.",
            listOf(
                "Pick any exercise or progression. Play it perfectly at a slow tempo.",
                "Raise 5 BPM. Play it again. Repeat until you make a mistake.",
                "Drop back 10 BPM and play it 3 more times cleanly.",
                "Write today's top clean tempo in your practice log.",
            ),
            tip = "The goal isn't the fastest tempo, it's the fastest clean tempo."),

        // ---------------- Fingerstyle
        Exercise("pima", "p-i-m-a arpeggio", ExerciseCategory.Fingerstyle, 5, 60, 92,
            "The foundation of fingerpicking.",
            listOf(
                "Hold Am. Thumb (p) plays the A string, then index (i) G, middle (m) B, ring (a) high e.",
                "Repeat slowly, one note per click.",
                "Then p-i-m-a-m-i (6 notes per bar).",
                "Change to C (same pattern) and Em (thumb on the low E).",
            ),
            tab = tab(*(n(5, 0) + n(3, 2) + n(2, 1) + n(1, 0) + n(5, 0) + n(3, 2) + n(2, 1) + n(1, 0)).toTypedArray()),
            tip = "Rest your thumb on a bass string between notes to keep your hand anchored."),
        Exercise("travis-thumb", "Travis thumb", ExerciseCategory.Fingerstyle, 6, 60, 141,
            "Alternating bass for folk and country.",
            listOf(
                "Hold C. Thumb alternates between the A string (3rd fret) and D string (2nd fret) on every beat.",
                "When that's automatic, add your index finger on the G string between beats.",
                "Then add the middle finger on the B string.",
            ),
            tab = tab(*(n(5, 3) + n(3, 0) + n(4, 2) + n(2, 1) + n(5, 3) + n(3, 0) + n(4, 2) + n(2, 1)).toTypedArray()),
            tip = "Get the thumb on autopilot first. Everything else sits on top."),
    )

    private val byId = all.associateBy { it.id }
    operator fun get(id: String): Exercise? = byId[id]

    fun unlockedBy(day: Int) = all.filter { it.unlockDay <= day }
}
