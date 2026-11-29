package com.manof2morrow.guitar365.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.manof2morrow.guitar365.audio.detectPitch
import com.manof2morrow.guitar365.audio.rms
import com.manof2morrow.guitar365.data.Chords
import com.manof2morrow.guitar365.data.Curriculum
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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

@Composable
private fun TunerPanel() {
    var reading by remember { mutableStateOf<Notes.Reading?>(null) }
    var micError by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val main = Handler(Looper.getMainLooper())
        val history = ArrayDeque<Float>()
        var quiet = 0
        val mic = MicInput(4096, 2048) { frame ->
            val f = if (rms(frame) > 0.008f) detectPitch(frame) else -1f
            main.post {
                if (f > 0) {
                    quiet = 0
                    history.addLast(f)
                    while (history.size > 5) history.removeFirst()
                    reading = Notes.read(history.sorted()[history.size / 2])
                } else if (++quiet > 12) {
                    reading = null
                    history.clear()
                }
            }
        }
        micError = !mic.start()
        onDispose { mic.stop() }
    }

    if (micError) {
        Text("Couldn't open the microphone. Is another app using it?", color = Bad)
        return
    }

    val r = reading
    val cents = r?.cents ?: 0f
    val inTune = r != null && abs(cents) < 5
    val color = when {
        r == null -> MaterialTheme.colorScheme.onSurfaceVariant
        inTune -> Good
        abs(cents) < 20 -> Warn
        else -> Bad
    }

    SectionCard {
        Text(
            r?.let { Notes.name(it.midi) } ?: "–",
            Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
            fontSize = 96.sp, fontWeight = FontWeight.Bold, color = color,
        )
        Text(
            if (r == null) "Pick one string and let it ring" else "${Notes.nameWithOctave(r.midi)} · ${"%.1f".format(r.freq)} Hz · ${if (cents >= 0) "+" else ""}${cents.roundToInt()} cents",
            Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
        )
        val needleColor = color
        val track = MaterialTheme.colorScheme.onSurfaceVariant
        Canvas(Modifier.fillMaxWidth().height(60.dp)) {
            val mid = size.width / 2
            for (c in -50..50 step 10) {
                val x = mid + c / 50f * (size.width / 2 - 10f)
                drawLine(track, Offset(x, size.height * (if (c == 0) 0.1f else 0.35f)), Offset(x, size.height * 0.65f), if (c == 0) 4f else 2f)
            }
            if (r != null) {
                val x = mid + cents.coerceIn(-50f, 50f) / 50f * (size.width / 2 - 10f)
                drawLine(needleColor, Offset(x, 0f), Offset(x, size.height), 8f)
            }
        }
        Text(
            when {
                r == null -> ""
                inTune -> "In tune ✓"
                cents < 0 -> "Too low: tighten the string a little"
                else -> "Too high: loosen the string a little"
            },
            Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = color, fontWeight = FontWeight.Bold,
        )
    }

    SectionCard {
        Text("Standard tuning (low to high)", fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Notes.STRINGS.forEachIndexed { i, (midi, label) ->
                val active = r != null && r.stringIndex == i
                val exact = active && r!!.midi == midi
                Box(
                    Modifier.size(44.dp).background(
                        if (exact && inTune) Good else if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        CircleShape,
                    ),
                    contentAlignment = Alignment.Center,
                ) { Text(label, fontWeight = FontWeight.Bold) }
            }
        }
        if (r != null) {
            val (target, label) = Notes.STRINGS[r.stringIndex]
            val semis = r.midi - target
            Text(
                if (semis == 0) "Closest string: $label (${Notes.nameWithOctave(target)}, ${"%.1f".format(Notes.freq(target))} Hz)"
                else "Closest string is $label, but you're on ${Notes.nameWithOctave(r.midi)}, ${abs(semis)} semitone${if (abs(semis) > 1) "s" else ""} ${if (semis < 0) "low: tighten" else "high: loosen"} until it reads ${Notes.name(target)}.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

// ---------------------------------------------------------------- Metronome

@Composable
private fun MetronomePanel(state: AppState) {
    val met = remember { Metronome() }
    var playing by remember { mutableStateOf(false) }
    var beat by remember { mutableIntStateOf(-1) }
    var beats by remember { mutableIntStateOf(4) }
    val taps = remember { mutableStateListOf<Long>() }

    DisposableEffect(Unit) {
        met.onBeat = { beat = it }
        onDispose { met.onBeat = null; met.stop() }
    }
    LaunchedEffect(state.metronomeBpm) { met.bpm = state.metronomeBpm }
    LaunchedEffect(beats) { met.beatsPerBar = beats }

    fun setBpm(v: Int) { state.metronomeBpm = v.coerceIn(30, 240) }

    SectionCard {
        Text("${state.metronomeBpm}", Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontSize = 88.sp, fontWeight = FontWeight.Bold)
        Text("BPM · ${tempoName(state.metronomeBpm)}", Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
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
        Slider(
            value = state.metronomeBpm.toFloat(), onValueChange = { setBpm(it.roundToInt()) },
            valueRange = 30f..240f,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf(-5, -1, +1, +5).forEach { d ->
                OutlinedButton(onClick = { setBpm(state.metronomeBpm + d) }) { Text(if (d > 0) "+$d" else "$d") }
            }
        }
        Button(
            onClick = { if (playing) met.stop() else met.start(); playing = !playing },
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) { Text(if (playing) "Stop" else "Start", fontSize = 18.sp) }
    }

    SectionCard {
        Text("Beats per bar", fontWeight = FontWeight.Bold)
        ChipRow(listOf(2, 3, 4, 6), beats, { "$it" }) { beats = it }
        Spacer(Modifier.height(4.dp))
        OutlinedButton(onClick = {
            val now = SystemClock.elapsedRealtime()
            if (taps.isNotEmpty() && now - taps.last() > 2000) taps.clear()
            taps.add(now)
            while (taps.size > 5) taps.removeAt(0)
            if (taps.size >= 2) {
                val avg = (taps.last() - taps.first()) / (taps.size - 1).toDouble()
                setBpm((60000 / avg).roundToInt())
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Tap tempo") }
    }
}

private fun tempoName(bpm: Int) = when {
    bpm < 60 -> "Largo (very slow)"
    bpm < 76 -> "Adagio (slow)"
    bpm < 108 -> "Andante / Moderato"
    bpm < 140 -> "Allegro (fast)"
    else -> "Presto (very fast)"
}

// ---------------------------------------------------------------- Chord check

private const val LISTEN_MS = 3000L

@Composable
private fun ChordCheckPanel(state: AppState) {
    val analyzer = remember { ChordAnalyzer() }
    val scope = rememberCoroutineScope()
    var listening by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var result by remember { mutableStateOf<ChordAnalyzer.Result?>(null) }
    var micError by remember { mutableStateOf(false) }
    val micHolder = remember { arrayOfNulls<MicInput>(1) }

    DisposableEffect(Unit) { onDispose { micHolder[0]?.stop() } }

    val unlocked = Curriculum.chordsUnlockedBy(state.progress.currentDay)
    val choices = Chords.all.filter { it.name in unlocked || it.name == state.checkTarget }
    val target = Chords[state.checkTarget] ?: Chords.all.first()

    fun listen() {
        analyzer.reset()
        result = null
        val mic = MicInput(ChordAnalyzer.FRAME, ChordAnalyzer.HOP) { analyzer.add(it) }
        if (!mic.start()) { micError = true; return }
        micError = false
        micHolder[0] = mic
        listening = true
        scope.launch {
            val start = SystemClock.elapsedRealtime()
            while (SystemClock.elapsedRealtime() - start < LISTEN_MS) {
                progress = (SystemClock.elapsedRealtime() - start) / LISTEN_MS.toFloat()
                delay(50)
            }
            mic.stop()
            micHolder[0] = null
            result = analyzer.evaluate(target)
            listening = false
        }
    }

    Text("Which chord are you playing?", fontWeight = FontWeight.Bold)
    ChipRow(choices, target, { it.name }) { state.checkTarget = it.name; result = null }

    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ChordDiagram(target, 110.dp)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Notes in ${target.name}:", style = MaterialTheme.typography.bodySmall)
                Text(target.noteNames.joinToString("  "), fontWeight = FontWeight.Bold)
                Text("Tune first, then tap Listen and strum once, letting the chord ring.", style = MaterialTheme.typography.bodySmall)
            }
        }
        Button(onClick = { listen() }, enabled = !listening, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text(if (listening) "Listening… strum now" else "Listen", fontSize = 18.sp)
        }
        if (listening) LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        if (micError) Text("Couldn't open the microphone. Is another app using it?", color = Bad)
    }

    result?.let { r -> ResultCard(r) }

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
                ChordAnalyzer.Verdict.SILENT -> "I didn't hear anything"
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
