package com.manof2morrow.guitar365.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.manof2morrow.guitar365.AppState
import com.manof2morrow.guitar365.Tool
import com.manof2morrow.guitar365.data.Chords
import com.manof2morrow.guitar365.data.Curriculum

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonScreen(state: AppState, day: Int) {
    val p = state.progress
    val lesson = Curriculum.lesson(day)
    val week = Curriculum.week(lesson.week)
    val isDone = day in p.completed
    val ticked = remember(day) { mutableStateListOf<Int>() }
    var showComplete by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { state.openLesson = null }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Week ${lesson.week} · ${week.title}", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary)
            IconButton(onClick = { state.openLesson = day - 1 }, enabled = day > 1) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous day") }
            IconButton(onClick = { state.openLesson = day + 1 }, enabled = day < Curriculum.TOTAL_DAYS) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next day") }
        }
        ScreenTitle("Day $day: ${lesson.title}", "${lesson.focus}  ·  ${lesson.minutes} min")

        SectionCard {
            Text("Today's session", fontWeight = FontWeight.Bold)
            Text("${lesson.steps.size} blocks · ${lesson.minutes} minutes. Tick each one off as you go.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        lesson.steps.forEachIndexed { i, step ->
            val done = i in ticked
            SectionCard(Modifier.alpha(if (done) 0.6f else 1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = done, onCheckedChange = { if (it) ticked.add(i) else ticked.remove(i) })
                    Text(step.title, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    Text("${step.minutes} min", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                Text(step.text)
                step.exercise?.let { id ->
                    TextButton(onClick = { state.openExercise = id }) { Text("Open exercise: timer, tab and metronome") }
                }
            }
        }

        val chords = lesson.chords.mapNotNull { Chords[it] }
        if (chords.isNotEmpty()) {
            SectionCard {
                Text("Chords", fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    chords.forEach { c ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ChordDiagram(c, 96.dp)
                            TextButton(onClick = { state.checkTarget = c.name; state.openTool(Tool.ChordCheck) }) { Text("Check") }
                        }
                    }
                }
            }
        }

        if (lesson.bpm != null) {
            OutlinedButton(onClick = { state.metronomeBpm = lesson.bpm; state.openTool(Tool.Metronome) }, modifier = Modifier.fillMaxWidth()) {
                Text("Open metronome at ${lesson.bpm} BPM")
            }
        }
        OutlinedButton(onClick = { state.openTool(Tool.Tuner) }, modifier = Modifier.fillMaxWidth()) { Text("Open tuner") }

        SectionCard {
            Text("Tip", fontWeight = FontWeight.Bold)
            Text(lesson.tip, fontStyle = FontStyle.Italic)
        }

        if (isDone) {
            Text("✓ Completed", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = { p.uncomplete(day) }, modifier = Modifier.fillMaxWidth()) { Text("Mark as not done") }
            if (day < Curriculum.TOTAL_DAYS) Button(onClick = { state.openLesson = day + 1 }, modifier = Modifier.fillMaxWidth()) { Text("Next: day ${day + 1}") }
        } else {
            Button(onClick = { showComplete = true }, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Mark day $day complete") }
        }
        Spacer(Modifier.height(16.dp))
    }

    if (showComplete) {
        LogDialog(
            title = "Nice work! Log this session",
            confirmLabel = "Complete day",
            defaultMinutes = lesson.minutes,
            onDismiss = { showComplete = false },
            onConfirm = { minutes, note ->
                p.complete(day, minutes, note)
                showComplete = false
            },
        )
    }
}
