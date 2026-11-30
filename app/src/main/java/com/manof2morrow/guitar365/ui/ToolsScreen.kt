package com.manof2morrow.guitar365.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.manof2morrow.guitar365.AppState
import com.manof2morrow.guitar365.Tool
import com.manof2morrow.guitar365.audio.ChordAnalyzer
import com.manof2morrow.guitar365.audio.Metronome
import com.manof2morrow.guitar365.audio.MicInput
import com.manof2morrow.guitar365.audio.Notes
import com.manof2morrow.guitar365.audio.StrumListener
import com.manof2morrow.guitar365.audio.detectPitch
import com.manof2morrow.guitar365.audio.rms
import com.manof2morrow.guitar365.data.Chords
import com.manof2morrow.guitar365.data.Curriculum
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

private val Good = Color(0xFF8BC34A)
private val Warn = Color(0xFFFFB74D)
private val Bad = Color(0xFFE57373)

@Composable
fun ToolsScreen(state: AppState) {
    Column(Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = state.tool.ordinal) {
            Tool.entries.forEach { t ->
                Tab(selected = state.tool == t, onClick = { state.tool = t }, text = { Text(t.label) })
            }
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            when (state.tool) {
                Tool.Tuner -> RequireMic { TunerPanel() }
                Tool.Metronome -> MetronomePanel(state)
                Tool.ChordCheck -> RequireMic { ChordCheckPanel(state) }
            }
        }
    }
}

@Composable
private fun RequireMic(content: @Composable () -> Unit) {
    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    if (granted) content() else SectionCard {
        Text("Microphone needed", fontWeight = FontWeight.Bold)
        Text("The tuner and chord check listen to your guitar through the microphone. Audio is analysed on your phone and never saved or sent anywhere.")
        Button(onClick = { launcher.launch(Manifest.permission.RECORD_AUDIO) }) { Text("Allow microphone") }
    }
}

// ---------------------------------------------------------------- Tuner

/** How long the last note stays on screen after the string stops ringing. */
private const val TUNER_HOLD_MS = 4000L

@Composable
private fun TunerPanel() {
    // null = auto (any note); otherwise index into Notes.STRINGS
    var locked by remember { mutableStateOf<Int?>(null) }
    var freq by remember { mutableFloatStateOf(-1f) }
    var lastHeard by remember { mutableLongStateOf(0L) }
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var micError by remember { mutableStateOf(false) }

    // tick so the "holding" state fades out on time
    LaunchedEffect(Unit) { while (true) { now = SystemClock.elapsedRealtime(); delay(200) } }

    DisposableEffect(locked) {
        val main = Handler(Looper.getMainLooper())
        val history = ArrayDeque<Float>()
        val target = locked?.let { Notes.freq(Notes.STRINGS[it].first) }
        val mic = MicInput(4096, 2048) { frame ->
            val f = if (rms(frame) > 0.004f) {
                if (target != null) detectPitch(frame, minHz = target * 0.7f, maxHz = target * 1.4f, threshold = 0.2f)
                else detectPitch(frame, threshold = 0.2f)
            } else -1f
            if (f > 0) main.post {
                // reject single-frame octave jumps by taking the median of the last 7 readings
                if (history.isNotEmpty() && abs(Notes.midi(f) - Notes.midi(history.last())) > 1.5f) history.clear()
                history.addLast(f)
                while (history.size > 7) history.removeFirst()
                freq = history.sorted()[history.size / 2]
                lastHeard = SystemClock.elapsedRealtime()
            }
        }
        micError = !mic.start()
        onDispose { mic.stop() }
    }

    if (micError) {
        Text("Couldn't open the microphone. Is another app using it?", color = Bad)
        return
    }

    val age = now - lastHeard
    val hasReading = freq > 0 && age < TUNER_HOLD_MS
    val live = hasReading && age < 400
    val reading = if (hasReading) Notes.read(freq) else null

    // cents relative to the locked string, or to the nearest note in auto mode
    val targetMidi = locked?.let { Notes.STRINGS[it].first }
    val cents = when {
        reading == null -> 0f
        targetMidi != null -> (Notes.midi(freq) - targetMidi) * 100f
        else -> reading.cents
    }
    val needle by animateFloatAsState(cents.coerceIn(-50f, 50f), tween(150), label = "needle")
    val inTune = reading != null && abs(cents) < 5
    val color = when {
        reading == null -> MaterialTheme.colorScheme.onSurfaceVariant
        inTune -> Good
        abs(cents) < 20 -> Warn
        else -> Bad
    }

    SectionCard {
        Text("String", fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            StringButton("Auto", locked == null, false) { locked = null; freq = -1f }
            Notes.STRINGS.forEachIndexed { i, (_, label) ->
                val highlight = locked == null && reading?.stringIndex == i && reading.midi == Notes.STRINGS[i].first
                StringButton(label, locked == i, highlight) { locked = i; freq = -1f }
            }
        }
        Text(
            if (locked == null) "Auto: detects any note. Tap a string to lock onto it."
            else "Locked to ${Notes.STRINGS[locked!!].second} (${Notes.nameWithOctave(Notes.STRINGS[locked!!].first)}, ${"%.1f".format(Notes.freq(Notes.STRINGS[locked!!].first))} Hz)",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    SectionCard {
        Column(Modifier.fillMaxWidth().alpha(if (live || reading == null) 1f else 0.6f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(reading?.let { Notes.name(it.midi) } ?: "–", fontSize = 104.sp, fontWeight = FontWeight.Bold, color = color)
            Text(
                if (reading == null) "Pick a string and let it ring"
                else "${Notes.nameWithOctave(reading.midi)} · ${"%.1f".format(freq)} Hz · ${if (cents >= 0) "+" else ""}${cents.roundToInt()} cents",
                textAlign = TextAlign.Center,
            )
            val track = MaterialTheme.colorScheme.onSurfaceVariant
            Canvas(Modifier.fillMaxWidth().height(70.dp).padding(vertical = 6.dp)) {
                val mid = size.width / 2
                val half = size.width / 2 - 12f
                // green "in tune" zone
                drawRect(Good.copy(alpha = 0.25f), topLeft = Offset(mid - half * 0.1f, 0f), size = androidx.compose.ui.geometry.Size(half * 0.2f, size.height))
                for (c in -50..50 step 10) {
                    val x = mid + c / 50f * half
                    drawLine(track, Offset(x, size.height * (if (c == 0) 0.05f else 0.3f)), Offset(x, size.height * 0.7f), if (c == 0) 4f else 2f)
                }
                if (reading != null) {
                    val x = mid + needle / 50f * half
                    drawLine(color, Offset(x, 0f), Offset(x, size.height), 10f)
                }
            }
            Text(
                when {
                    reading == null -> " "
                    inTune -> "In tune ✓"
                    targetMidi != null && cents < -50 -> "Way too low: tighten"
                    targetMidi != null && cents > 50 -> "Way too high: loosen"
                    cents < 0 -> "A little low: tighten"
                    else -> "A little high: loosen"
                },
                color = color, fontWeight = FontWeight.Bold, fontSize = 20.sp,
            )
            if (reading != null && !live) Text("(holding last note)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    Text("Tip: pick the string firmly once and let it ring. Turn the peg slowly while it rings.",
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun StringButton(label: String, selected: Boolean, highlight: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(if (label == "Auto") 52.dp else 40.dp, 40.dp)
            .background(
                when {
                    selected -> MaterialTheme.colorScheme.primary
                    highlight -> Good
                    else -> MaterialTheme.colorScheme.surface
                },
                CircleShape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = if (label == "Auto") 12.sp else 16.sp,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
    }
}

// ---------------------------------------------------------------- Metronome

@Composable
fun MetronomeControls(bpm: Int, onBpm: (Int) -> Unit, compact: Boolean = false) {
    val met = remember { Metronome() }
    var playing by remember { mutableStateOf(false) }
    var beat by remember { mutableIntStateOf(-1) }
    var beats by remember { mutableIntStateOf(4) }
    val taps = remember { mutableStateListOf<Long>() }

    DisposableEffect(Unit) {
        met.onBeat = { beat = it }
        onDispose { met.onBeat = null; met.stop() }
    }
    LaunchedEffect(bpm) { met.bpm = bpm }
    LaunchedEffect(beats) { met.beatsPerBar = beats }

    fun setBpm(v: Int) = onBpm(v.coerceIn(30, 240))

    Text("$bpm", Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontSize = if (compact) 48.sp else 88.sp, fontWeight = FontWeight.Bold)
    Text("BPM · ${tempoName(bpm)}", Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        repeat(beats) { i ->
            Box(
                Modifier.padding(6.dp).size(if (i == 0) 26.dp else 20.dp).background(
                    if (playing && beat == i) (if (i == 0) MaterialTheme.colorScheme.primary else Good) else MaterialTheme.colorScheme.surface,
                    CircleShape,
                ),
            )
        }
    }
    if (!compact) Slider(value = bpm.toFloat(), onValueChange = { setBpm(it.roundToInt()) }, valueRange = 30f..240f)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        listOf(-5, -1, +1, +5).forEach { d ->
            OutlinedButton(onClick = { setBpm(bpm + d) }) { Text(if (d > 0) "+$d" else "$d") }
        }
    }
    Button(
        onClick = { if (playing) met.stop() else met.start(); playing = !playing },
        modifier = Modifier.fillMaxWidth().height(52.dp),
    ) { Text(if (playing) "Stop metronome" else "Start metronome", fontSize = 18.sp) }

    if (!compact) {
        Spacer(Modifier.height(4.dp))
        Text("Beats per bar", fontWeight = FontWeight.Bold)
        ChipRow(listOf(2, 3, 4, 6), beats, { "$it" }) { beats = it }
        OutlinedButton(onClick = {
            val t = SystemClock.elapsedRealtime()
            if (taps.isNotEmpty() && t - taps.last() > 2000) taps.clear()
            taps.add(t)
            while (taps.size > 5) taps.removeAt(0)
            if (taps.size >= 2) setBpm((60000 / ((taps.last() - taps.first()) / (taps.size - 1).toDouble())).roundToInt())
        }, modifier = Modifier.fillMaxWidth()) { Text("Tap tempo") }
    }
}

@Composable
private fun MetronomePanel(state: AppState) {
    SectionCard { MetronomeControls(state.metronomeBpm, { state.metronomeBpm = it }) }
}

private fun tempoName(bpm: Int) = when {
    bpm < 60 -> "Largo (very slow)"
    bpm < 76 -> "Adagio (slow)"
    bpm < 108 -> "Andante / Moderato"
    bpm < 140 -> "Allegro (fast)"
    else -> "Presto (very fast)"
}

// ---------------------------------------------------------------- Chord check

private enum class Listen { Off, Waiting, Hearing }

@Composable
private fun ChordCheckPanel(state: AppState) {
    val analyzer = remember { ChordAnalyzer() }
    var mode by remember { mutableStateOf(Listen.Off) }
    var level by remember { mutableFloatStateOf(0f) }
    var hearingFrames by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<ChordAnalyzer.Result?>(null) }
    var passes by remember { mutableIntStateOf(0) }
    var tries by remember { mutableIntStateOf(0) }
    var micError by remember { mutableStateOf(false) }

    val unlocked = Curriculum.chordsUnlockedBy(state.progress.currentDay)
    val choices = Chords.all.filter { it.name in unlocked || it.name == state.checkTarget }
    val target = Chords[state.checkTarget] ?: Chords.all.first()

    // Mic runs while listening is on; each strum is captured and judged automatically.
    DisposableEffect(mode != Listen.Off, target) {
        if (mode == Listen.Off) return@DisposableEffect onDispose { }
        val main = Handler(Looper.getMainLooper())
        val listener = StrumListener(
            analyzer,
            onLevel = { l -> main.post { level = l; if (mode == Listen.Hearing) hearingFrames++ } },
            onStrum = { main.post { mode = Listen.Hearing; hearingFrames = 0 } },
            onCaptured = {
                val r = analyzer.evaluate(target)
                main.post {
                    result = r
                    tries++
                    if (r.verdict == ChordAnalyzer.Verdict.GOOD) passes++
                    if (mode != Listen.Off) mode = Listen.Waiting
                }
            },
        )
        val mic = MicInput(ChordAnalyzer.FRAME, ChordAnalyzer.HOP) { listener.feed(it) }
        micError = !mic.start()
        if (micError) mode = Listen.Off
        onDispose { mic.stop() }
    }

    Text("Which chord are you playing?", fontWeight = FontWeight.Bold)
    ChipRow(choices, target, { it.name }) { state.checkTarget = it.name; result = null; passes = 0; tries = 0 }

    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ChordDiagram(target, 110.dp)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Notes in ${target.name}:", style = MaterialTheme.typography.bodySmall)
                Text(target.noteNames.joinToString("  "), fontWeight = FontWeight.Bold)
                Text("Tap Start, then take your time. Strum whenever you're ready and let it ring. It keeps listening for your next strum until you tap Stop.",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
        Button(
            onClick = { mode = if (mode == Listen.Off) Listen.Waiting else Listen.Off },
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) { Text(if (mode == Listen.Off) "Start listening" else "Stop", fontSize = 18.sp) }

        when (mode) {
            Listen.Off -> {}
            Listen.Waiting -> {
                Text("Waiting for your strum…", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Input level", style = MaterialTheme.typography.bodySmall)
                LinearProgressIndicator(progress = { (level * 12f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
            }
            Listen.Hearing -> {
                Text("Hearing it… let it ring", fontWeight = FontWeight.Bold, color = Good)
                LinearProgressIndicator(progress = { (hearingFrames / 32f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = Good)
            }
        }
        if (tries > 0) Text("$passes of $tries strums passed", style = MaterialTheme.typography.bodySmall)
        if (micError) Text("Couldn't open the microphone. Is another app using it?", color = Bad)
    }

    result?.let { ResultCard(it) }

    Text(
        "Chord check is approximate: background noise, a guitar that's out of tune, or very quiet strumming can confuse it.",
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ResultCard(r: ChordAnalyzer.Result) {
    val v = r.verdict
    val color = when (v) {
        ChordAnalyzer.Verdict.GOOD -> Good
        ChordAnalyzer.Verdict.CLOSE -> Warn
        else -> Bad
    }
    val other = r.best?.takeIf { it != r.target && !r.sameNotesAsBest }
    SectionCard {
        Text(
            when (v) {
                ChordAnalyzer.Verdict.GOOD -> "✓ That's ${r.target.name}!"
                ChordAnalyzer.Verdict.CLOSE -> "Almost there"
                ChordAnalyzer.Verdict.WRONG -> "Not quite ${r.target.name}"
                ChordAnalyzer.Verdict.SILENT -> "That was too quiet"
            },
            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color,
        )
        when (v) {
            ChordAnalyzer.Verdict.SILENT -> Text("Strum a bit louder, or hold the phone closer to the guitar.")
            ChordAnalyzer.Verdict.GOOD -> Text("Every note came through. Nice and clean.")
            else -> {
                if (r.missingNotes.isNotEmpty()) Text("I can't hear: ${r.missingNotes.joinToString()}. Check that the strings playing those notes ring and aren't muted by a neighbouring finger.")
                if (other != null && v == ChordAnalyzer.Verdict.WRONG) Text("It sounded more like ${other.name}.")
                else if (other != null) Text("It sounded a little like ${other.name}.")
            }
        }
        if (v != ChordAnalyzer.Verdict.SILENT) {
            Text("Match: ${(r.targetScore * 100).roundToInt()}%  ·  Heard: ${r.strongNotes.joinToString(" ")}",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
