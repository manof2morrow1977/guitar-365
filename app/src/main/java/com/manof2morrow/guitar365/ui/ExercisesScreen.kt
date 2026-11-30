package com.manof2morrow.guitar365.ui

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manof2morrow.guitar365.AppState
import com.manof2morrow.guitar365.data.ExerciseCategory
import com.manof2morrow.guitar365.data.Exercises
import kotlinx.coroutines.delay

@Composable
fun ExercisesScreen(state: AppState) {
    val day = state.progress.currentDay
    var category by remember { mutableStateOf<ExerciseCategory?>(null) }
    val list = Exercises.all.filter { category == null || it.category == category }
        .sortedWith(compareBy({ it.unlockDay > day }, { it.unlockDay }))

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            ScreenTitle("Exercises", "${Exercises.unlockedBy(day).size} of ${Exercises.all.size} unlocked. Each has a timer and metronome built in.")
        }
        item {
            ChipRow(listOf<ExerciseCategory?>(null) + ExerciseCategory.entries, category, { it?.label ?: "All" }) { category = it }
        }
        items(list, key = { it.id }) { ex ->
            val locked = ex.unlockDay > day
            SectionCard(Modifier.clickable { state.openExercise = ex.id }.alpha(if (locked) 0.55f else 1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(ex.category.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(ex.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(ex.goal, style = MaterialTheme.typography.bodySmall)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${ex.minutes} min", style = MaterialTheme.typography.bodySmall)
                        if (locked) Text("Day ${ex.unlockDay}+", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseDetail(state: AppState, id: String) {
    val ex = Exercises[id] ?: run { state.openExercise = null; return }
    var bpm by remember(id) { mutableIntStateOf(ex.bpm ?: 60) }
    val total = ex.minutes * 60
    var left by remember(id) { mutableIntStateOf(total) }
    var running by remember(id) { mutableStateOf(false) }
    var logging by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        while (running && left > 0) {
            delay(1000)
            left--
        }
        if (left == 0 && running) {
            running = false
            try { ToneGenerator(AudioManager.STREAM_MUSIC, 90).startTone(ToneGenerator.TONE_PROP_BEEP2, 600) } catch (_: Exception) {}
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { state.openExercise = null }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text(ex.category.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        ScreenTitle(ex.name, ex.goal)

        SectionCard {
            Text("How to do it", fontWeight = FontWeight.Bold)
            ex.how.forEachIndexed { i, s -> Text("${i + 1}. $s") }
        }

        ex.tab?.let { t ->
            SectionCard {
                Text("Tab", fontWeight = FontWeight.Bold)
                Text("Top line = high e string. Numbers are frets (0 = open). h = hammer-on, p = pull-off, b = bend.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(t, Modifier.horizontalScroll(rememberScrollState()), fontFamily = FontFamily.Monospace, fontSize = 14.sp, softWrap = false)
            }
        }

        SectionCard {
            Text("Practice timer", fontWeight = FontWeight.Bold)
            Text("%d:%02d".format(left / 60, left % 60), Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                fontSize = 56.sp, fontWeight = FontWeight.Bold,
                color = if (left == 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface)
            LinearProgressIndicator(progress = { 1f - left / total.toFloat() }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { if (left == 0) left = total; running = !running }, modifier = Modifier.weight(1f)) {
                    Text(if (running) "Pause" else if (left == total) "Start" else if (left == 0) "Again" else "Resume")
                }
                OutlinedButton(onClick = { running = false; left = total }, modifier = Modifier.weight(1f)) { Text("Reset") }
                OutlinedButton(onClick = { left += 60 }) { Text("+1m") }
            }
            if (left == 0) {
                Text("Done! Nice work.", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { logging = true }, modifier = Modifier.fillMaxWidth()) { Text("Add to practice log") }
            }
        }

        if (ex.bpm != null) SectionCard { MetronomeControls(bpm, { bpm = it }, compact = true) }

        SectionCard {
            Text("Tip", fontWeight = FontWeight.Bold)
            Text(ex.tip, fontStyle = FontStyle.Italic)
        }
        Spacer(Modifier.height(16.dp))
    }

    if (logging) {
        LogDialog("Log exercise", "Save", ex.minutes, onDismiss = { logging = false }) { minutes, note ->
            state.progress.addLog(minutes, listOf(ex.name, note).filter { it.isNotBlank() }.joinToString(": "), null)
            logging = false
        }
    }
}
