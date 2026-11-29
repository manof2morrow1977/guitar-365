package com.manof2morrow.guitar365.data

data class Lesson(
    val day: Int,
    val week: Int,
    val dayOfWeek: Int,
    val title: String,
    val focus: String,
    val minutes: Int,
    val steps: List<String>,
    val chords: List<String>,
    val bpm: Int?,
    val tip: String,
)

data class Week(
    val n: Int,
    val title: String,
    val goal: String,
    val explain: String,
    val chords: List<String> = emptyList(),
    val progression: List<String> = emptyList(),
    val pattern: String = "",
    val bpm: Int = 60,
    val drill: String,
    val tip: String,
)

object Curriculum {
    const val TOTAL_DAYS = 365

    val weeks: List<Week> = listOf(
        Week(1, "Getting started", "Hold the guitar, tune it, and play your first chord.",
            "This week is all about the basics: posture, tuning, picking and your first chord, E minor.",
            chords = listOf("Em"), progression = listOf("Em"), pattern = "D D D D (four downstrokes per bar)", bpm = 50,
            drill = "Spider exercise: frets 1-2-3-4 on each string with fingers 1-2-3-4.",
            tip = "Short practice every day beats one long session a week."),
        Week(2, "Your second chord: Am", "Play Am cleanly and switch between Em and Am.",
            "A minor uses the same shape as E (fingers 2 and 3 side by side) moved over one string, plus your 1st finger on the B string. Don't play the low E string.",
            chords = listOf("Am"), progression = listOf("Em", "Am"), pattern = "D D D D", bpm = 55,
            drill = "Lift-and-place: lift your fingers 1 cm off the strings and drop them back into the Am shape, 20 times.",
            tip = "Keep your thumb behind the neck, roughly behind your 2nd finger, not wrapped over the top."),
        Week(3, "A and D", "Learn A and D and change between them.",
            "A major packs three fingers into the 2nd fret. D is a little triangle on the top three strings: only strum the top four strings (from the open D).",
            chords = listOf("A", "D"), progression = listOf("A", "D"), pattern = "D D D D", bpm = 60,
            drill = "Ghost changes: switch between A and D 30 times without strumming, just moving the shape.",
            tip = "Move all fingers together as one shape instead of one at a time."),
        Week(4, "Strumming basics + month 1 review", "Steady downstrokes over all four chords so far.",
            "Your strumming hand keeps time. This week it learns to keep moving steadily while your fretting hand changes chords.",
            progression = listOf("Em", "Am", "D", "A"), pattern = "D D D D, then D D D DU", bpm = 60,
            drill = "Lightly mute the strings with your fretting hand and strum the pattern so you only hear a 'chk'. Focus 100% on the right hand.",
            tip = "Strum from the elbow and wrist, not the shoulder. Keep the motion small."),
        Week(5, "G and C", "Learn the two most common chords in pop and folk.",
            "G spreads your fingers across the neck; C forms a diagonal staircase. Both are big stretches at first, which is normal.",
            chords = listOf("G", "C"), progression = listOf("G", "C"), pattern = "D . D U D . D U", bpm = 60,
            drill = "Anchor practice: in C, place the 3rd finger first, then 2, then 1. In G, place 3 first. Repeat 15 times each.",
            tip = "If the B string is muted in C, arch your 1st finger more so it doesn't touch the open high e."),
        Week(6, "Eighth-note strumming", "Down on the beat, up on the 'and'.",
            "Count '1 & 2 & 3 & 4 &'. Your hand goes down on numbers and up on '&'. It never stops, like a pendulum.",
            progression = listOf("G", "C", "D"), pattern = "D U D U D U D U", bpm = 65,
            drill = "Count out loud while strumming muted strings: '1 & 2 & 3 & 4 &', down on numbers, up on '&'.",
            tip = "Upstrokes only need to hit the top 3 or 4 strings."),
        Week(7, "E and Dm", "Add E major and D minor, and play a minor-key progression.",
            "E is the same shape as Am, moved up a string, so you know it already. Dm is like D with the top finger moved down to the 1st fret.",
            chords = listOf("E", "Dm"), progression = listOf("Am", "Dm", "E", "Am"), pattern = "D . D U . U D U", bpm = 65,
            drill = "Switch Am to E 30 times: the shape stays the same and just moves across one string.",
            tip = "Notice how E pulls back to Am. That 'pull' is what makes minor keys sound dramatic."),
        Week(8, "Your first four-chord song", "Play the most famous progression in pop music.",
            "G, D, Em, C (I-V-vi-IV) is behind hundreds of hit songs. The strum 'D . D U . U D U' is the classic folk-pop strum.",
            progression = listOf("G", "D", "Em", "C"), pattern = "D . D U . U D U", bpm = 70,
            drill = "The missing strum: on beat 3 your hand still moves down but misses the strings, then comes up for the 'U'.",
            tip = "Say the pattern out loud: 'down, down-up, up-down-up'."),
        Week(9, "Seventh chords and the blues", "Learn A7, D7, E7 and the 12-bar blues.",
            "Seventh chords add a bluesy, unfinished sound. The 12-bar blues is a 12-bar loop: 4 bars of A7, 2 of D7, 2 of A7, then E7, D7, A7, E7.",
            chords = listOf("A7", "D7", "E7"), progression = listOf("A7", "A7", "A7", "A7", "D7", "D7", "A7", "A7", "E7", "D7", "A7", "E7"),
            pattern = "D . D U D . D U", bpm = 70,
            drill = "Compare each 7th with its plain chord: A then A7, D then D7, E then E7. Listen for the difference.",
            tip = "Count the bars out loud the first few times. The 12-bar form will start to feel natural."),
        Week(10, "Groove and accents", "Make your strumming sound alive.",
            "An accent is a strum played slightly harder. Accenting beats 2 and 4 (the backbeat) instantly makes a rhythm groove.",
            progression = listOf("C", "Am", "Dm", "G"), pattern = "D . D U . U D U, accent beats 2 and 4", bpm = 75,
            drill = "Strum straight eighth notes and hit beats 2 and 4 harder than the rest.",
            tip = "Tap your foot on every beat. It locks you to the metronome."),
        Week(11, "More 7ths: G7, C7, B7", "Complete your set of open seventh chords and play blues in E.",
            "B7 is your first four-finger chord. Take it slowly. The blues in E uses E7, A7 and B7.",
            chords = listOf("G7", "C7", "B7"), progression = listOf("E7", "E7", "E7", "E7", "A7", "A7", "E7", "E7", "B7", "A7", "E7", "B7"),
            pattern = "D . D U D . D U", bpm = 75,
            drill = "Practice B7 to E7: your 2nd finger can stay on the A string and slide across.",
            tip = "G7 resolving to C sounds like a door closing. Try G7 to C a few times."),
        Week(12, "Quarter 1 review", "Play everything from the first 3 months.",
            "Twelve weeks in! This week you consolidate: every chord, both strum patterns, and the four-chord song.",
            progression = listOf("G", "Em", "C", "D"), pattern = "D . D U . U D U", bpm = 80,
            drill = "Chord marathon: play every chord you know, 4 strums each, without stopping between them.",
            tip = "Write down your three weakest chords and give them extra time this week."),
        Week(13, "Reading tab and single notes", "Read guitar tab and play simple melodies.",
            "Tab shows six lines (the strings, high e on top) and numbers (frets). '3' on the bottom line means the 3rd fret of the low E string.",
            pattern = "single notes, one per click", bpm = 60,
            drill = "Play E-F-G on the low E string (open, 1, 3), A-B-C on the A string (open, 2, 3), and D-E-F on the D string (open, 2, 3). Up and back down.",
            tip = "Use one finger per fret: fret 1 = finger 1, fret 2 = finger 2, fret 3 = finger 3."),
        Week(14, "Fingerpicking basics", "Play chords with your fingers instead of a pick.",
            "Thumb (p) plays the bass string; index (i), middle (m) and ring (a) play the G, B and high e strings. Pattern: p-i-m-a.",
            progression = listOf("C", "Am", "G", "C"), pattern = "p-i-m-a (thumb on the bass note, then G, B, e)", bpm = 60,
            drill = "On an open Em, play p-i-m-a slowly, 20 times. Keep your hand still and move only the fingers.",
            tip = "Your thumb plays the lowest note of each chord: A string for C and Am, low E for G."),
        Week(15, "Fmaj7, Cmaj7 and Am7", "Add colourful, easy major and minor 7th chords.",
            "Major 7th chords sound dreamy. Fmaj7 is a gentle first step towards the dreaded F chord.",
            chords = listOf("Fmaj7", "Cmaj7", "Am7"), progression = listOf("C", "Fmaj7", "Am7", "G"), pattern = "D . D U . U D U", bpm = 70,
            drill = "C to Fmaj7: fingers 2 and 3 each move over one string together. Do it 30 times.",
            tip = "Only strum the top four strings for Fmaj7."),
        Week(16, "Sus chords", "Decorate chords with sus2 and sus4.",
            "'Sus' chords replace the 3rd with a 2nd or 4th, creating tension that wants to resolve. Lifting or adding one finger turns D into Dsus2 or Dsus4.",
            chords = listOf("Dsus2", "Dsus4", "Asus2", "Asus4"), progression = listOf("D", "Dsus4", "D", "Dsus2", "A", "Asus4", "A", "Asus2"),
            pattern = "D . D U . U D U", bpm = 75,
            drill = "Hold D and add/lift your pinky (Dsus4) and lift your 2nd finger (Dsus2) while strumming.",
            tip = "Keep the base shape still and move only one finger."),
        Week(17, "Hammer-ons and pull-offs", "Play notes with your fretting hand alone.",
            "A hammer-on is fretting a note hard enough to sound it without picking. A pull-off is plucking the string as you lift off.",
            pattern = "pick once, sound two notes", bpm = 60,
            drill = "On each string: pick open, hammer on to fret 2. Then pick fret 2 and pull off to open. Then try 0-2-3 hammer-ons on the G string.",
            tip = "Hammer with the fingertip, close to the fret, quickly and firmly."),
        Week(18, "Minor pentatonic scale", "Learn the most-used scale in rock and blues.",
            "The A minor pentatonic 'box' sits at the 5th fret: 5-8 on low E, 5-7 on A, 5-7 on D, 5-7 on G, 5-8 on B, 5-8 on e.",
            pattern = "alternate picking: down, up, down, up", bpm = 60,
            drill = "Play the A minor pentatonic box up and down, one note per click, using fingers 1 and 3 (or 1 and 4 for 8th-fret notes).",
            tip = "Alternate down and up strokes strictly, even when changing strings."),
        Week(19, "Power chords and palm muting", "Rock rhythm: two-note power chords.",
            "Power chords use only the root and fifth. Rest the edge of your picking hand on the strings near the bridge for a chunky, muted sound.",
            chords = listOf("E5", "A5"), progression = listOf("E5", "A5"), pattern = "8 palm-muted downstrokes per bar", bpm = 80,
            drill = "Palm-mute the open low E string with steady downstrokes. Find the spot where it's chunky but still has pitch.",
            tip = "Only play the strings in the shape. Power chords are two or three strings."),
        Week(20, "Moving power chords", "Slide one shape all over the neck.",
            "The power chord shape (root on fret X, then two frets up on the next two strings) is movable. Its name is the root note.",
            chords = listOf("G5", "C5", "D5", "F5"), progression = listOf("G5", "C5", "D5", "C5"), pattern = "D D D D D D D D (eighths)", bpm = 85,
            drill = "Keep the shape locked and slide it: F5 (1st fret) to G5 (3rd) to A5 (5th) on the low E string.",
            tip = "Lift slightly off the strings while sliding to avoid squeaks, then press again."),
        Week(21, "Travis picking", "The alternating-thumb pattern behind folk and country fingerstyle.",
            "Your thumb alternates between two bass strings on every beat while your fingers add notes in between.",
            progression = listOf("C", "G", "Am", "C"), pattern = "thumb: A-D-A-D (C chord), fingers add B and e strings on the '&'", bpm = 60,
            drill = "Thumb only: alternate between the A and D strings on C, for 2 minutes. When it's automatic, add the index finger on the '&' of 2.",
            tip = "Get the thumb on autopilot first. Everything else sits on top of it."),
        Week(22, "Syncopation and dynamics", "Play off the beat, and play soft and loud.",
            "Syncopation means accenting the 'ands'. Dynamics (soft verses, loud choruses) make even simple chords sound like a performance.",
            progression = listOf("Em", "C", "G", "D"), pattern = "D . D U . U D U (accent the upstrokes)", bpm = 85,
            drill = "Play the progression 4 times very softly, then 4 times loud. Keep the tempo identical.",
            tip = "Getting quieter shouldn't mean slowing down."),
        Week(23, "Using a capo", "Change key without learning new chords.",
            "A capo clamps across a fret and raises every chord. G shapes with a capo on fret 2 sound in the key of A.",
            progression = listOf("G", "C", "D", "Em"), pattern = "D . D U . U D U", bpm = 85,
            drill = "Play G-C-D-Em with no capo, then capo 2, then capo 4. Sing or hum along and notice which key suits your voice.",
            tip = "Put the capo just behind the fret, not on top of it, and retune if needed."),
        Week(24, "The small F", "Your first step into barre chords.",
            "The small F barres just the B and high e strings with your 1st finger. It builds the strength for the full F next week.",
            chords = listOf("F (small)"), progression = listOf("C", "F (small)", "G", "C"), pattern = "D . D U . U D U", bpm = 70,
            drill = "Barre only the B and high e at fret 1 with your index finger and pick both strings. Adjust until both ring clearly.",
            tip = "Roll the index finger slightly onto its bony side. It's harder and frets more cleanly."),
        Week(25, "The full F barre", "Conquer the F chord.",
            "Full F: your index finger barres all six strings at fret 1 while the other fingers form an E shape in front of it. Everyone finds it hard at first.",
            chords = listOf("F"), progression = listOf("C", "F", "G", "Am"), pattern = "D D D D", bpm = 60,
            drill = "Barre all six strings at fret 1 with the index only. Pick each string and find the dead ones. Then add the rest of the shape.",
            tip = "Pull back slightly with your arm instead of squeezing harder with the thumb."),
        Week(26, "Half-year review", "Six months! Consolidate everything.",
            "Halfway there. This week brings everything together: open chords, 7ths, sus chords, power chords, fingerpicking and F.",
            progression = listOf("C", "G", "Am", "F"), pattern = "D . D U . U D U", bpm = 80,
            drill = "Play every chord in your library, 4 strums each, without stopping.",
            tip = "Record yourself playing C-G-Am-F. Keep it and compare at day 365."),
        Week(27, "E-shape minor barre chords", "Movable minor chords: F#m and Gm.",
            "Take the full F shape and lift your 2nd finger: that's a minor barre chord. At fret 2 it's F#m, at fret 3 it's Gm.",
            chords = listOf("F#m", "Gm"), progression = listOf("D", "F#m", "G", "A"), pattern = "D . D U . U D U", bpm = 65,
            drill = "Slide the minor barre shape from fret 1 (Fm) to 2 (F#m) to 3 (Gm) to 5 (Am) and back.",
            tip = "The note under your index finger on the low E string names the chord."),
        Week(28, "A-shape minor barre: Bm, Cm", "The other essential minor barre shape.",
            "Barre from the A string, then make an Am shape two frets up with fingers 2, 3 and 4. At fret 2 it's Bm.",
            chords = listOf("Bm", "Cm"), progression = listOf("D", "Bm", "G", "A"), pattern = "D . D U . U D U", bpm = 65,
            drill = "Bm to G and back, 30 times. Bm is the chord that unlocks songs in D and G.",
            tip = "Mute the low E string by touching it with the tip of your index finger."),
        Week(29, "A-shape major barre: Bb and B", "Movable major chords rooted on the A string.",
            "Barre from the A string and use your 3rd finger to flatten across the D, G and B strings two frets up. Let the high e be the barre note if you can.",
            chords = listOf("Bb", "B"), progression = listOf("F", "Bb", "C", "F"), pattern = "D . D U . U D U", bpm = 65,
            drill = "Slide the shape: Bb (fret 1), B (fret 2), C (fret 3), D (fret 5).",
            tip = "If the high e won't ring under your 3rd-finger barre, it's fine to leave it muted."),
        Week(30, "Barre chord songs", "Use barre chords in real progressions.",
            "Barre chords let you play in any key. Today's progression is common in the key of A.",
            progression = listOf("F#m", "D", "A", "E"), pattern = "D . D U . U D U", bpm = 75,
            drill = "Change F#m to D to A to E, one strum each, focusing on landing the barre cleanly.",
            tip = "Release pressure between chords. Only squeeze while the chord is sounding."),
        Week(31, "Notes on the neck", "Know where every natural note is on the low E and A strings.",
            "Natural notes are A B C D E F G. Between B-C and E-F there's one fret; between all others there are two. Fret 12 is the open note an octave higher.",
            pattern = "say the note name, then play it", bpm = 60,
            drill = "Play and say every natural note on the low E string (E F G A B C D E at frets 0 1 3 5 7 8 10 12), then the A string.",
            tip = "This is how you'll find barre chord roots instantly."),
        Week(32, "The major scale", "Do-re-mi on the guitar.",
            "The G major scale starting on the 3rd fret of the low E string: G A B C D E F# G. It's the foundation of melody and harmony.",
            pattern = "one note per click, alternate picking", bpm = 60,
            drill = "Play G major from the 3rd fret of the low E string over two octaves, up and down. Sing along with 'do re mi'.",
            tip = "Hear the scale. If a note sounds wrong, it probably is."),
        Week(33, "Slides and bends", "Add expression to single notes.",
            "A slide moves one fretted note to another without lifting. A bend pushes the string sideways to raise the pitch.",
            pattern = "expressive single notes", bpm = 60,
            drill = "Slide 5 to 7 on the G string. Then bend the 7th fret of the B string up until it matches the 9th fret (a whole step). Use the tuner to check.",
            tip = "Bend with three fingers together for strength, and push from the wrist."),
        Week(34, "Pentatonic licks and vibrato", "Turn the scale into music.",
            "Box 2 of A minor pentatonic sits at frets 7-10 and connects to box 1. Vibrato (small repeated bends) makes held notes sing.",
            pattern = "licks, repeated 4 times each", bpm = 70,
            drill = "Learn 3 short licks in box 1, end each on the A note (B string, 10th fret or G string 7th) with vibrato.",
            tip = "Steal licks from songs you love. That's how every guitarist learns."),
        Week(35, "Blues shuffle rhythm", "The long-short swing feel.",
            "A shuffle swings the eighth notes: long-short, long-short ('ta-da, ta-da'). The classic boogie pattern alternates between the 5th and 6th of each chord.",
            progression = listOf("A7", "A7", "A7", "A7", "D7", "D7", "A7", "A7", "E7", "D7", "A7", "E7"),
            pattern = "shuffle: long-short strums; or boogie: A5 then add 4th fret on D string", bpm = 80,
            drill = "On the A5 shape (open A + 2nd fret D), add your 3rd finger on the 4th fret of the D string and back: 'A5-A6-A5-A6' with a swing.",
            tip = "Say 'hump-ty dump-ty' to feel the swing."),
        Week(36, "Improvising the blues", "Make up your own solos.",
            "Play the 12-bar rhythm into your phone, then solo over it with A minor pentatonic. Add the 'blue note' Eb (A string, 6th fret).",
            pattern = "call and response phrases", bpm = 75,
            drill = "Solo with only 3 notes for one full 12-bar. Then 5 notes. Leave space between phrases.",
            tip = "Silence is part of a solo. Play short phrases, then breathe."),
        Week(37, "Jazzy seventh chords", "Major 7ths, minor 7ths and a jazz turnaround.",
            "Maj7 and m7 chords give a smooth, sophisticated sound. Dmaj7-Bm7-Em7-A7 is a ii-V style turnaround in D.",
            chords = listOf("Dmaj7", "Amaj7", "Bm7", "F#m7", "Em7"), progression = listOf("Dmaj7", "Bm7", "Em7", "A7"),
            pattern = "D . . U . U D . (relaxed bossa feel)", bpm = 70,
            drill = "Play each new chord, then the plain version (D vs Dmaj7, A vs Amaj7, Bm vs Bm7) to hear the colour.",
            tip = "Play these chords softly. They sound best gentle."),
        Week(38, "Fingerstyle arrangements", "Bass note plus arpeggio.",
            "Play each chord's bass note with your thumb on beat 1, then roll through the higher strings: p-i-m-a-m-i.",
            progression = listOf("Am", "G", "F", "E"), pattern = "p-i-m-a-m-i (6 notes per bar)", bpm = 70,
            drill = "Am with p-i-m-a-m-i, 20 times, until it flows without thinking.",
            tip = "Let the notes ring into each other. Don't lift fingers early."),
        Week(39, "16th-note strumming and funk", "Tight, percussive rhythm.",
            "Sixteenths are 4 strums per beat: '1 e & a'. Release fretting pressure to make muted 'chucks' between chords.",
            progression = listOf("Em7", "A7"), pattern = "D U D U per beat, muted chuck on beats 2 and 4", bpm = 70,
            drill = "Muted strings only, 16th notes at 70 BPM: 'D U D U' per click for 2 minutes.",
            tip = "The hand never stops. The groove comes from which strums you let ring."),
        Week(40, "Rhythm reading", "Understand rhythms on paper.",
            "Whole note = 4 beats, half = 2, quarter = 1, eighth = 1/2. Rests are silence of the same length. Ties join notes together.",
            progression = listOf("G", "C"), pattern = "read and strum: quarter, eighths, rests", bpm = 70,
            drill = "Clap, then strum: 1 bar of whole notes, 1 bar of halves, 1 of quarters, 1 of eighths. Count '1 & 2 & 3 & 4 &' aloud.",
            tip = "Count out loud. It feels silly and works brilliantly."),
        Week(41, "Chord theory: keys", "Why certain chords go together.",
            "Each major key has 7 chords. In G: G, Am, Bm, C, D, Em, F#dim. The I, IV, V and vi chords (G, C, D, Em) power most songs.",
            progression = listOf("D", "G", "A", "Bm"), pattern = "D . D U . U D U", bpm = 80,
            drill = "Play I-IV-V-vi in G (G C D Em), C (C F G Am), D (D G A Bm) and A (A D E F#m).",
            tip = "Once you know a song's key, you can guess most of its chords."),
        Week(42, "Playing by ear", "Figure out songs without tabs.",
            "Find a song's key by humming its 'home' note and finding it on the low E string. Then try the I, IV, V and vi chords of that key.",
            pattern = "listen, hum, find", bpm = 60,
            drill = "Pick a simple song you know well. Find the root note, then work out the chords using the key family from last week.",
            tip = "Use the Tuner to identify notes you hum or sing."),
        Week(43, "The CAGED system", "One chord, five shapes up the neck.",
            "C, A, G, E and D shapes connect up the neck. C can be played as an open C, an A-shape barre at fret 3, a G-shape at 5, an E-shape at 8 and a D-shape at 10.",
            pattern = "one chord, five positions", bpm = 60,
            drill = "Play C in all 5 positions: open C, A-shape at fret 3, G-shape around fret 5, E-shape barre at fret 8, D-shape at fret 10.",
            tip = "Look for the root note C in each shape."),
        Week(44, "Triads on the top strings", "Small, bright chord shapes.",
            "Triads are three-note chords. On the G, B and e strings you can play G major at frets 4-3-3, 7-8-7 and 12-12-10.",
            pattern = "3-note chords, pick or strum", bpm = 65,
            drill = "Play G major on the G-B-e strings at frets 4-3-3, 7-8-7, and 12-12-10, moving up and back down.",
            tip = "These shapes are perfect for a second guitar part over someone else's chords."),
        Week(45, "Alternate picking speed", "Clean, even, faster picking.",
            "Speed comes from accuracy at slow tempos. Increase the metronome only when something is perfect three times in a row.",
            pattern = "strict down-up, 2 notes per click", bpm = 80,
            drill = "Chromatic 1-2-3-4 on each string, strict alternate picking, 2 notes per click. Raise 5 BPM when it's clean.",
            tip = "Keep picking motions tiny. The pick barely needs to clear the string."),
        Week(46, "Major pentatonic and country licks", "Happy-sounding melodies.",
            "G major pentatonic uses the same shape as E minor pentatonic (frets 0 and 3 in open position). It sounds bright over G, C and D.",
            progression = listOf("G", "C", "D", "G"), pattern = "licks between strums", bpm = 75,
            drill = "Play the open G major pentatonic (0 and 3 on low E, 0 and 2 on A, D and G, 0 and 3 on B and e). Add hammer-ons 0-2.",
            tip = "Mix chord strums and little licks, the way country guitarists do."),
        Week(47, "Write your own progression", "Become a songwriter.",
            "Pick a key, choose 4 chords from its family, pick a strum pattern you like, and you've written a song's foundation.",
            pattern = "your choice", bpm = 80,
            drill = "Write 3 different 4-chord progressions in the same key. Play each 10 times and keep your favourite.",
            tip = "Starting on the vi chord (Em in G) sounds moody; starting on I sounds happy."),
        Week(48, "Songwriting", "Verse, chorus and a melody.",
            "Use one progression for the verse and a different one for the chorus. Hum a melody over it, then record it.",
            pattern = "your choice", bpm = 80,
            drill = "Build a verse (4 chords x 2) and chorus (different 4 chords x 2). Hum a melody over it and record the whole thing.",
            tip = "Simple is fine. Most great songs use just 3 or 4 chords."),
        Week(49, "Speed week", "Fast, clean chord changes.",
            "Push every chord change to performance tempo. Your goal: change between any two chords you know without hesitation.",
            progression = listOf("G", "C", "D", "Em", "Am", "F", "Bm"), pattern = "D . D U . U D U", bpm = 100,
            drill = "One-minute changes on your 3 hardest pairs. Beat last week's count.",
            tip = "Look ahead: think about the next chord while playing the current one."),
        Week(50, "Performance prep", "Get 3 songs performance-ready.",
            "Choose 3 songs you can almost play. This week you'll play them start to finish without stopping, even through mistakes.",
            pattern = "full songs", bpm = 80,
            drill = "Play each of your 3 songs top to bottom without stopping. Mistakes don't stop the music.",
            tip = "Practise recovering: if you miss a chord, just come in on the next one."),
        Week(51, "Polish", "Make your songs sound great.",
            "Record your 3 songs, listen back critically, and fix one thing in each: timing, a buzzy chord, or dynamics.",
            pattern = "full songs", bpm = 80,
            drill = "Record each song, list 1 problem per song, and practise only that section for 5 minutes.",
            tip = "Listen back as if you're the audience, not the player."),
        Week(52, "Final review", "A whole year of guitar in one week.",
            "This week you revisit everything: open chords, barre chords, rhythms, scales, fingerpicking and your songs.",
            progression = listOf("C", "G", "Am", "F", "Bm", "D"), pattern = "D . D U . U D U", bpm = 90,
            drill = "Play every chord in the library, then the minor pentatonic, then one fingerpicking pattern.",
            tip = "Look how far you've come since that first Em chord."),
    )

    private val warmups = listOf(
        "Warm-up: spider exercise, frets 1-2-3-4 on every string, up and down (2 minutes).",
        "Warm-up: shake out your hands, then strum each open string slowly while checking your posture.",
        "Warm-up: chromatic walk, 1-2-3-4 on the low E string, shift up one fret and repeat up to fret 5 and back.",
        "Warm-up: play every chord you know so far, 2 strums each, as smoothly as you can.",
    )

    private val generalTips = listOf(
        "Stop before your fingertips get too sore. Calluses build with daily short sessions.",
        "Slow and correct beats fast and sloppy. Speed comes on its own.",
        "Practise with the metronome. Steady time is what makes playing sound good.",
        "Relax your shoulders and jaw. Tension slows you down.",
        "Play something just for fun at the end of every session.",
        "If a chord buzzes, move your finger closer to the fret, not harder.",
    )

    val lessons: List<Lesson> by lazy { build() }

    fun lesson(day: Int): Lesson = lessons[(day.coerceIn(1, TOTAL_DAYS)) - 1]

    fun weekNumberOf(day: Int): Int = ((day - 1) / 7 + 1).coerceAtMost(52)

    fun week(n: Int): Week = weeks[n - 1]

    /** Chords introduced up to and including the given day. */
    fun chordsUnlockedBy(day: Int): Set<String> {
        val result = mutableSetOf<String>()
        weeks.filter { (it.n - 1) * 7 + 1 <= day }.forEach { w -> result += w.chords }
        return result
    }

    private fun build(): List<Lesson> {
        val out = mutableListOf<Lesson>()
        for (w in weeks) {
            if (w.n == 1) out += week1() else for (d in 1..7) out += generate(w, d)
        }
        out += graduation()
        check(out.size == TOTAL_DAYS) { "Curriculum has ${out.size} days" }
        return out
    }

    private fun generate(w: Week, d: Int): Lesson {
        val day = (w.n - 1) * 7 + d
        val prev = weeks.getOrNull(w.n - 2)
        val hasChords = w.chords.isNotEmpty()
        val distinct = w.progression.distinct()
        val hasProg = distinct.isNotEmpty()
        val prog = w.progression.joinToString(" - ")
        val warmup = warmups[(w.n + d) % warmups.size]
        val minutes = minOf(10 + w.n / 2, 35) + if (d == 7) 5 else 0
        val chordsToShow = w.chords.ifEmpty { distinct }
        val material = if (hasProg) "$prog (pattern: ${w.pattern})" else w.drill
        val tip = if (d == 1) w.tip else generalTips[(day) % generalTips.size]
        val slow = (w.bpm - 10).coerceAtLeast(40)

        val (title, steps, bpm) = when (d) {
            1 -> Triple(
                "Learn: ${w.title}",
                buildList {
                    add("Tune up with the Tuner.")
                    add(warmup)
                    add(w.explain)
                    w.chords.forEach { add("Learn $it: place one finger at a time using the diagram below, then pick each string slowly and fix any that buzz or are muted.") }
                    add("Technique: ${w.drill}")
                },
                null,
            )
            2 -> Triple(
                "Slow and clean",
                buildList {
                    add("Tune up and warm up.")
                    if (hasChords) add("For each new chord (${w.chords.joinToString()}): form it, strum 4 slow times, let go, rebuild. Repeat 5 times per chord.")
                    add("At $slow BPM: ${w.drill}")
                    if (hasChords) add("Use Chord Check on each new chord until it says it sounds right.")
                    else if (hasProg) add("Play $prog very slowly, one strum per chord, making every string ring.")
                },
                slow,
            )
            3 -> if (distinct.size >= 2) {
                val pairs = distinct.zipWithNext().map { "${it.first}-${it.second}" } +
                    if (distinct.size > 2) listOf("${distinct.last()}-${distinct.first()}") else emptyList()
                Triple(
                    "Chord changes",
                    listOf(
                        warmup,
                        "One-minute changes. For each pair (${pairs.joinToString()}), switch back and forth for 60 seconds, strumming once per change. Count your changes.",
                        "Write your best count in the practice log. You'll beat it later.",
                        "Choose the hardest pair and do 2 more rounds.",
                        "Look for 'anchor' fingers that can stay put or slide between the two shapes.",
                    ),
                    null,
                )
            } else Triple(
                "Technique deep-dive",
                listOf(
                    warmup,
                    "Round 1 (3 min): ${w.drill} Go as slowly as you need to be perfect.",
                    "Round 2 (3 min): same exercise with your eyes closed or looking away from your hands.",
                    "Round 3 (3 min): with the metronome at $slow BPM.",
                    "Rest your hands for a minute between rounds.",
                ),
                slow,
            )
            4 -> Triple(
                "Rhythm: put it together",
                buildList {
                    add("Tune up and warm up.")
                    add("Metronome at ${w.bpm} BPM.")
                    if (hasProg) add("Play $prog with this pattern: ${w.pattern}. One bar (4 beats) per chord.")
                    else add("${w.drill} Play in time with the metronome (${w.pattern}).")
                    add("Play for 3 minutes without stopping. If you slip, keep your strumming hand moving and catch the next beat.")
                },
                w.bpm,
            )
            5 -> Triple(
                "Tempo up",
                listOf(
                    "Warm up at ${w.bpm} BPM for 2 minutes: $material",
                    "Raise to ${w.bpm + 10} BPM and play the same thing.",
                    "If it's clean 3 times in a row, try ${w.bpm + 20} BPM. If not, drop back 5 BPM and build up again.",
                    "Finish slow: one minute at $slow BPM with a completely relaxed hand.",
                ),
                w.bpm + 10,
            )
            6 -> Triple(
                "Make music",
                listOf(
                    "Tune up and warm up.",
                    "Play it like a song, 4 rounds: soft, medium, loud, soft. $material",
                    "Record yourself on your phone and listen back. What sounds best? What's the weakest spot?",
                    w.tip,
                    "Free play: 5 minutes of anything you like using what you know.",
                ),
                w.bpm,
            )
            else -> Triple(
                "Review week ${w.n}",
                buildList {
                    add("Tune by ear first, then check yourself with the Tuner.")
                    if (prev != null) add("Last week (${prev.title}): ${if (prev.progression.isNotEmpty()) prev.progression.joinToString(" - ") else prev.drill} (3 minutes).")
                    add("This week at ${w.bpm} BPM: $material")
                    if (hasChords) add("Chord Check every chord from this week: ${w.chords.joinToString()}.")
                    add("In your practice log, write one thing that improved and one thing to keep working on.")
                },
                w.bpm,
            )
        }
        return Lesson(day, w.n, d, title, w.goal, minutes, steps, chordsToShow, bpm, tip)
    }

    private fun week1(): List<Lesson> {
        val w = weeks[0]
        fun l(d: Int, title: String, focus: String, minutes: Int, steps: List<String>, chords: List<String> = emptyList(), bpm: Int? = null, tip: String) =
            Lesson(d, 1, d, title, focus, minutes, steps, chords, bpm, tip)
        return listOf(
            l(1, "Meet your guitar", "Get comfortable and learn the strings.", 10, listOf(
                "Learn the parts: headstock and tuning pegs, neck, frets (metal strips), body and bridge.",
                "Posture: sit up straight with the guitar body on your right leg (left leg if you play left-handed), the neck angled slightly upward.",
                "The strings, from thickest to thinnest: E A D G B E. Remember it as 'Eddie Ate Dynamite, Good Bye Eddie'.",
                "Open the Tuner and tune each string, one at a time, until the needle is centred and green.",
                "Pluck each open string 4 times, saying its name out loud.",
            ), tip = "Your fingertips will feel tender for the first couple of weeks. That's normal."),
            l(2, "The pick and open strings", "Hold a pick and play steady notes.", 10, listOf(
                "Tune up.",
                "Hold the pick between your thumb and the side of your index finger, with just the tip showing.",
                "Metronome at 50 BPM: one downstroke on the low E string per click, 8 times. Then each other string.",
                "Now try down-up on each string: down on the click, up halfway between clicks.",
                "Strum all six open strings together, slowly, 8 times.",
            ), bpm = 50, tip = "Grip the pick firmly enough that it doesn't spin, loosely enough that your hand stays relaxed."),
            l(3, "Fretting your first notes", "Press the strings cleanly.", 10, listOf(
                "Tune up.",
                "Press the low E string just behind the 1st fret with the tip of your index finger. Pick it. Adjust until it rings clearly.",
                "Thumb goes behind the neck, roughly opposite your middle finger.",
                "${w.drill} Very slowly, one note at a time.",
                "If a note buzzes, move your finger closer to the fret rather than pressing harder.",
            ), tip = "Keep your fingernails on your fretting hand short."),
            l(4, "Your first chord: Em", "Play E minor cleanly.", 12, listOf(
                "Tune up and do the spider exercise once through.",
                "Em: 2nd finger on the A string, 2nd fret; 3rd finger on the D string, 2nd fret (see the diagram).",
                "Pick each string one at a time, from low E to high e. Every string should ring.",
                "Strum all six strings slowly. Let it ring.",
                "Use Chord Check to see if your Em sounds right.",
            ), chords = listOf("Em"), tip = "Arch your fingers so they don't touch the strings next to them."),
            l(5, "Strumming Em", "Strum in time.", 12, listOf(
                "Tune up and form Em.",
                "Metronome at 50 BPM: 4 downstrokes per bar (one per click). Play 8 bars.",
                "Keep your wrist loose and strum from the elbow.",
                "Every 4 bars, let go of the chord and re-form it as fast as you can.",
            ), chords = listOf("Em"), bpm = 50, tip = "Tap your foot with the click."),
            l(6, "Building strength", "Train your fingers.", 12, listOf(
                "Tune up.",
                "Lift-and-place: lift your fingers off Em and drop them back on, 20 times.",
                "Spider exercise: 1-2-3-4 on each string, twice through.",
                "Metronome at 55 BPM: strum Em, 4 downstrokes per bar, 2 minutes.",
            ), chords = listOf("Em"), bpm = 55, tip = generalTips[0]),
            l(7, "Week 1 review", "Check what you've learned.", 15, listOf(
                "Tune all six strings on your own with the Tuner.",
                "Name each open string out loud as you pick it.",
                "Play Em at 55, then 60 BPM, 4 downstrokes per bar.",
                "Chord Check your Em.",
                "Log your practice and write down how your fingertips feel compared with day 1.",
            ), chords = listOf("Em"), bpm = 60, tip = "One week down! Daily practice is the whole secret."),
        )
    }

    private fun graduation() = Lesson(
        365, 52, 8, "Graduation day", "Celebrate a full year of guitar.", 40, listOf(
            "Tune up and warm up with the spider exercise and the A minor pentatonic.",
            "Play your 3 performance songs from start to finish. Record them.",
            "Listen to the C-G-Am-F recording from day 182 (week 26), then to today's. Hear the difference.",
            "Play every chord in your chord library, 2 strums each.",
            "In your practice log, write down what you can do now that you couldn't on day 1.",
            "What's next? Learn a full song you love, play with other people, or start the course again at a faster tempo.",
        ), Chords.all.map { it.name }.filter { it in setOf("Em", "C", "G", "F", "Bm") }, null,
        "365 days. You're a guitarist.",
    )
}
