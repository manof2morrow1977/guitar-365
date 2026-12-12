package com.manof2morrow.guitar365.data

/**
 * Teacher's assignment: a 21-day power chord plan (15-20 min a day) that pauses
 * the main course. Low-E-root power chords, palm muting, moving between shapes,
 * and the four chords of Smells Like Teen Spirit.
 */
object PowerChordPlan {
    const val TITLE = "Power chords"
    const val SONG = "Smells Like Teen Spirit"
    const val DAYS = 21

    val weekTitles = listOf("Clean shape + palm muting", "Moving between shapes", SONG)

    /** Chords this plan unlocks in the library and Chord Check. */
    val chords = listOf("A5 (5th fret)", "G5", "F5", "Ab5", "Bb5", "Db5")
    private val songChords = listOf("F5", "Bb5", "Ab5", "Db5")
    private val song = songChords.joinToString(" - ")

    private fun tune(m: Int = 2) = Step(m, "Tune up", "Tune all six strings with the Tuner (tap each string's button to lock onto it).")
    private fun warm(m: Int = 3) = Step(m, "Warm-up", "Spider exercise, one round, to wake up your fingers.", "spider")

    private val shape =
        "Index finger on the low E string, ring finger two frets higher on the A string, pinky on the same fret as the ring finger on the D string. " +
            "Only those three strings should sound. The fret your index finger is on names the chord."

    val lessons: List<Lesson> by lazy {
        fun l(day: Int, title: String, focus: String, chords: List<String>, bpm: Int?, tip: String, vararg steps: Step) =
            Lesson(day, (day - 1) / 7 + 1, (day - 1) % 7 + 1, title, focus, steps.toList(), chords, bpm, tip)
        listOf(
            // ---------------- Week 1: clean shape + palm muting
            l(1, "The power chord shape", "Learn the low-E power chord shape.", listOf("A5 (5th fret)", "G5"), 60,
                "Press with the fingertips, right behind the frets. Power chords need less pressure than you think.",
                tune(),
                Step(5, "Learn the shape at the 5th fret", "$shape Start at the 5th fret (A5): it's the most comfortable spot. Pick each of the three notes one at a time and make sure each rings."),
                Step(4, "Downstrokes", "Strum just those three strings with downstrokes, one per click at 60 BPM, for 2 minutes. Then Chord Check A5."),
                Step(4, "Move it to the 3rd fret", "Same shape, index finger on the 3rd fret: that's G5. Pick each note, strum, then Chord Check."),
                Step(3, "Free play", "Move the shape anywhere on the neck and strum. Every fret is a new power chord."),
            ),
            l(2, "Muting the other strings", "Strum hard without extra strings ringing.", listOf("A5 (5th fret)", "G5"), 60,
                "Rock players strum all over the strings. Good muting is what lets you do that cleanly.",
                warm(),
                Step(6, "Mute with your fretting hand", "Hold A5 and let the underside of your index finger lightly touch the G, B and high e strings. The tip of your index finger can touch the A string slightly too. Strum all six strings: you should hear only the power chord plus dead 'thuds'."),
                Step(5, "Eight per chord", "At 60 BPM: 8 downstrokes on A5, then 8 on G5. Repeat for 3 minutes."),
                Step(4, "Chord Check", "Check A5 and G5. If it hears extra notes, adjust your muting."),
            ),
            l(3, "Palm muting basics", "The chunky rock sound.", listOf("A5 (5th fret)", "G5"), 60,
                "Too far from the bridge and the note dies completely. Too close and there's no mute. Find the sweet spot.",
                warm(),
                Step(6, "Exercise: palm muting", "Find the right spot on the open low E string first.", "palm-mute"),
                Step(5, "Palm-muted A5", "Palm-mute A5 with steady eighth notes (two downstrokes per click) at 60 BPM."),
                Step(4, "On and off", "2 bars palm-muted, 2 bars ringing, back and forth. Keep the tempo steady when you lift your palm."),
            ),
            l(4, "F5 at the 1st fret", "The power chord in the hardest spot.", listOf("F5", "G5", "A5 (5th fret)"), 60,
                "Frets are widest near the headstock. Your hand will open up with practice.",
                warm(),
                Step(5, "Learn F5", "Same shape with the index finger on the 1st fret. It's a bigger stretch, so let your thumb drop lower behind the neck. Pick each note to check it rings."),
                Step(6, "Exercise: power chord shifts", "Slide the shape 5th fret to 3rd to 1st and back: A5, G5, F5.", "power-shift"),
                Step(4, "Chord Check", "Check F5. Then check G5 and A5 again."),
            ),
            l(5, "Shifting in time", "Move between frets without breaking the beat.", listOf("F5", "G5", "A5 (5th fret)"), 60,
                "Ease off the pressure while you move, but keep your fingers touching the strings.",
                warm(),
                Step(7, "One bar each", "At 60 BPM: 4 downstrokes each on F5, G5, A5, G5, and repeat. Move on beat 4 so you land on time."),
                Step(5, "Palm-muted version", "Same thing with palm muting and eighth notes."),
                Step(3, "Free play", "Make up a riff using F5, G5 and A5."),
            ),
            l(6, "Choking the sound", "Stop chords dead, for the scratchy muted strum.", listOf("F5", "A5 (5th fret)"), 70,
                "That muted 'chk' is a huge part of grunge and punk rhythm guitar.",
                warm(),
                Step(7, "Exercise: choke and scratch", "Relax your fretting fingers so the chord stops, keeping them on the strings, and strum the dead strings.", "choke-mute"),
                Step(5, "Ring and choke", "At 70 BPM: 4 ringing strums, then 4 choked 'chk' strums. Repeat on F5 and A5."),
                Step(3, "Record yourself", "Record 30 seconds and listen. Are the chokes fully silent? Do the chords ring cleanly?"),
            ),
            l(7, "Week 1 review", "Check your shapes and muting.", listOf("F5", "G5", "A5 (5th fret)"), 70,
                "Write down what feels hardest. Bring it up at your next lesson.",
                tune(),
                Step(4, "Chord Check", "Check F5, G5 and A5."),
                Step(5, "Shifts at 70 BPM", "F5, G5, A5, G5, one bar each, 3 minutes non-stop."),
                Step(4, "Palm-muted eighths", "Palm-mute the same shifts at 70 BPM."),
                Step(3, "One-minute changes", "F5 to A5 for 60 seconds. Write the count in your practice log.", "one-minute"),
            ),

            // ---------------- Week 2: moving between shapes
            l(8, "Ab5 and Bb5", "Two of the song's chords.", listOf("Ab5", "Bb5", "F5"), 60,
                "Count frets using the dots on the neck: there's a dot on the 3rd, 5th, 7th and 9th frets.",
                warm(),
                Step(5, "Learn Ab5 and Bb5", "Same shape again. Ab5 has the index finger on the 4th fret; Bb5 on the 6th fret (one past the 5th-fret dot). Pick each note to check."),
                Step(5, "Exercise: power chord shifts", "Jump F5 (1st fret) to Bb5 (6th fret) and back. Keep the shape locked while you move.", "power-shift"),
                Step(3, "Chord Check", "Check Ab5 and Bb5."),
                Step(2, "Free play", "Move between F5, Ab5 and Bb5 any way you like."),
            ),
            l(9, "Db5 up the neck", "The fourth chord of the song.", listOf("Db5", "Ab5"), 60,
                "Look at the fret you're going to before you move. Your hand follows your eyes.",
                warm(),
                Step(5, "Learn Db5", "Index finger on the 9th fret (the dot), ring and pinky on the 11th. Frets are closer together up here, so the stretch is easier."),
                Step(5, "Ab5 to Db5", "The biggest jump: 4th fret to 9th fret. Slowly, 20 times, without strumming. Then with one strum each."),
                Step(3, "Look ahead", "Play Ab5 and, while it rings, look at the 9th fret before you move. Then move. 10 times."),
                Step(2, "Chord Check", "Check Db5."),
            ),
            l(10, "The four song chords", "$song in order.", songChords, 60,
                "Move your whole arm, not just your fingers. Your hand shape never changes.",
                warm(),
                Step(6, "In order", "At 60 BPM: $song, 4 downstrokes each, round and round for 3 minutes."),
                Step(6, "One-minute changes", "60 seconds on each pair: F5-Bb5, Bb5-Ab5, Ab5-Db5, Db5-F5. Count your changes.", "one-minute"),
                Step(2, "Log it", "Write each pair's count in your practice log. You'll beat them on day 14."),
            ),
            l(11, "Palm muting with moves", "Keep the mute while changing chords.", songChords, 60,
                "Keep your palm resting in place while your fretting hand moves.",
                warm(),
                Step(6, "Palm-muted song chords", "$song with palm-muted eighth notes at 60 BPM, one bar each."),
                Step(5, "Quiet then loud", "One round palm-muted and quiet, then one round open and loud. Keep switching."),
                Step(3, "Free play", "Your own riff using the four chords."),
            ),
            l(12, "Chokes between chords", "The scratchy strums that glue the song together.", songChords, 60,
                "If a choke lets a note through, relax a bit more but keep your fingers touching the strings.",
                warm(),
                Step(7, "Exercise: choke and scratch", "Practise it on each of the four chords.", "choke-mute"),
                Step(5, "Chords with chokes", "$song at 60 BPM: strum each chord, then choke it with a couple of muted 'chk' strums while you move to the next."),
                Step(3, "Record yourself", "Record it and listen back."),
            ),
            l(13, "Tempo up", "Same moves, faster.", songChords, 70,
                "Only raise the tempo when it's clean 3 times in a row.",
                warm(),
                Step(8, "Exercise: tempo ladder", "$song with eighth-note downstrokes at 70, then 80 BPM.", "speed-ladder"),
                Step(3, "Slow and relaxed", "One minute at 60 BPM with a totally relaxed hand."),
                Step(2, "Log it", "Write your top clean tempo in the practice log."),
            ),
            l(14, "Week 2 review", "Check all the song chords.", songChords, 80,
                "Next week you put it all together with the recording.",
                tune(),
                Step(4, "Chord Check", "Check $song."),
                Step(5, "Song chords at 80 BPM", "$song, one bar each, with chokes between chords."),
                Step(4, "One-minute changes", "Each pair again. Beat your day 10 counts.", "one-minute"),
                Step(2, "Log it", "Write the new counts in your practice log."),
            ),

            // ---------------- Week 3: Smells Like Teen Spirit
            l(15, "Listen and count", "Learn the song's shape by ear.", songChords, 60,
                "Listening carefully is half of learning a song.",
                tune(),
                Step(5, "Listen", "Play the recording of $SONG. Listen to the intro 3 times. Count how many beats each chord lasts and notice where the scratchy muted strums go."),
                Step(6, "Slow play-along", "At 60 BPM, play the four chords using the rhythm your teacher showed you (or plain downstrokes if you're not sure yet)."),
                Step(3, "Free play", "Play the chords however you like."),
            ),
            l(16, "The rhythm, slowly", "Get the strumming rhythm automatic.", songChords, 60,
                "Get the rhythm right on one chord first, then add the changes.",
                warm(),
                Step(6, "Rhythm on one chord", "Practise your teacher's strumming rhythm on F5 alone at 60 BPM until you can do it without thinking."),
                Step(6, "Add the changes", "Same rhythm through all four chords at 60 BPM."),
                Step(3, "Record yourself", "Record it and compare it with the recording."),
            ),
            l(17, "Quiet and loud", "The song's famous dynamics.", songChords, 70,
                "The contrast between quiet and loud is what makes the song hit hard.",
                warm(),
                Step(6, "Soft vs loud", "The song switches between quiet and loud sections. Play the four chords palm-muted and quiet, then full and loud. Keep the same tempo for both."),
                Step(6, "Rhythm at 70 BPM", "Your rhythm through all four chords at 70 BPM."),
                Step(3, "Free play", "Have fun with it."),
            ),
            l(18, "Building the tempo", "Climb towards song speed.", songChords, 80,
                "If your hand tenses up, drop back 10 BPM.",
                warm(),
                Step(8, "Exercise: tempo ladder", "Your rhythm through the four chords at 70, 80, then 90 BPM.", "speed-ladder"),
                Step(3, "Slow and relaxed", "One minute at 60 BPM."),
                Step(2, "Log it", "Write your top clean tempo in the practice log."),
            ),
            l(19, "Toward full speed", "Getting close to the recording.", songChords, 100,
                "At higher speeds, small movements matter: keep your strumming hand loose.",
                warm(),
                Step(7, "90 then 100 BPM", "Your rhythm through the four chords at 90 BPM, then 100. The recording is faster still, so this is a big step."),
                Step(4, "Check the chokes", "At 80 BPM, focus only on making the muted strums completely silent."),
                Step(3, "Record yourself", "Record it and listen back."),
            ),
            l(20, "Play along", "Play with the recording.", songChords, null,
                "It's fine to simplify to downstrokes when it's too fast. Staying in time matters most.",
                tune(),
                Step(10, "Play along", "Play along with the recording: the intro and the loud parts, over and over. Simplify to steady downstrokes if needed, but don't stop."),
                Step(5, "Fix trouble spots", "Note the spot where you fall behind, then practise just that change slowly with the metronome."),
            ),
            l(21, "Performance day", "Three weeks done!", songChords, null,
                "Great work. Make a list of questions for your next lesson.",
                tune(),
                Step(8, "Perform it", "Play along with the recording from the start, as far as you've learned, and record it."),
                Step(3, "Then and now", "Listen to today's recording, then one from week 1. Hear the difference."),
                Step(3, "Chord Check", "Check $song one last time."),
                Step(2, "Log it", "Write in your practice log what went well and what to ask your teacher."),
            ),
        )
    }

    fun lesson(day: Int) = lessons[day.coerceIn(1, DAYS) - 1]
}
