package com.manof2morrow.guitar365.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.manof2morrow.guitar365.AppState
import com.manof2morrow.guitar365.LocalPlatform
import com.manof2morrow.guitar365.Tool
import com.manof2morrow.guitar365.data.Curriculum
import com.manof2morrow.guitar365.data.PowerChordPlan

@Composable
fun TodayScreen(state: AppState) {
    val p = state.progress
    val day = p.currentDay
    val lesson = Curriculum.lesson(day)
    val week = Curriculum.week(lesson.week)
    val platform = LocalPlatform.current

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        val onPlan = p.planActive
        if (onPlan) {
            val pd = p.planDay
            val pl = PowerChordPlan.lesson(pd)
            ScreenTitle("${PowerChordPlan.TITLE}: day $pd of ${PowerChordPlan.DAYS}", "Teacher's assignment · ${PowerChordPlan.weekTitles[pl.week - 1]}")
            LinearProgressIndicator(progress = { p.planCompleted.size / PowerChordPlan.DAYS.toFloat() }, modifier = Modifier.fillMaxWidth())
            Text("${p.planCompleted.size} of ${PowerChordPlan.DAYS} days done · Course paused at day $day",
                style = MaterialTheme.typography.bodySmall)
        } else {
            ScreenTitle("Day $day of 365", "Week ${lesson.week}: ${week.title}")
            LinearProgressIndicator(
                progress = { p.completed.size / 365f },
                modifier = Modifier.fillMaxWidth(),
            )
            Text("${p.completed.size} days completed", style = MaterialTheme.typography.bodySmall)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Stat(Modifier.weight(1f), "\uD83D\uDD25 ${p.currentStreak}", "day streak")
            Stat(Modifier.weight(1f), "${p.longestStreak}", "best streak")
            Stat(Modifier.weight(1f), "${p.totalMinutes}", "minutes")
        }

        if (onPlan) {
            SectionCard {
                if (p.planFinished) {
                    Text("Plan complete! \uD83C\uDFB8", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("You've done all ${PowerChordPlan.DAYS} days of power chords and ${PowerChordPlan.SONG}. Ready to pick the course back up at day $day?")
                    Button(onClick = { p.setPlan(false) }, modifier = Modifier.fillMaxWidth()) { Text("Resume the course") }
                } else {
                    val pd = p.planDay
                    val pl = PowerChordPlan.lesson(pd)
                    Text("TODAY'S PRACTICE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(pl.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(pl.focus)
                    Text("About ${pl.minutes} minutes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = { state.openPlanDay = pd }, modifier = Modifier.fillMaxWidth()) { Text("Start practice") }
                }
            }
            if (!p.planFinished) OutlinedButton(onClick = { p.setPlan(false) }, modifier = Modifier.fillMaxWidth()) {
                Text("Pause plan and go back to the course")
            }
        } else {
            SectionCard {
                if (p.finishedCourse) {
                    Text("You finished all 365 days! \uD83C\uDFB8", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Revisit any lesson from the Course tab.")
                } else {
                    Text("TODAY'S LESSON", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(lesson.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(lesson.focus)
                    Text("About ${lesson.minutes} minutes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = { state.openLesson = day }, modifier = Modifier.fillMaxWidth()) { Text("Start lesson") }
                }
            }
            if (!p.planFinished) SectionCard {
                Text("TEACHER'S ASSIGNMENT", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text("${PowerChordPlan.TITLE} + ${PowerChordPlan.SONG}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    if (p.planCompleted.isEmpty()) "${PowerChordPlan.DAYS} days, 15-20 minutes each: power chord shapes, palm muting, moving between chords, and the song. The course pauses until you're done."
                    else "${p.planCompleted.size} of ${PowerChordPlan.DAYS} days done. Pick up where you left off.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Button(onClick = { p.setPlan(true) }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (p.planCompleted.isEmpty()) "Start the 3-week plan" else "Continue the plan")
                }
            }
        }

        OutlinedButton(onClick = { state.showLog = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Practice log (${p.log.size} sessions)")
        }

        SectionCard {
            Text("Quick tools", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { state.openTool(Tool.Tuner) }, modifier = Modifier.weight(1f)) { Text("Tune") }
                OutlinedButton(onClick = { state.openTool(Tool.Metronome) }, modifier = Modifier.weight(1f)) { Text("Click") }
                OutlinedButton(onClick = { state.openTool(Tool.ChordCheck) }, modifier = Modifier.weight(1f)) { Text("Check") }
            }
        }

        if (platform.supportsReminders) SectionCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Daily reminder", fontWeight = FontWeight.Bold)
                    Text(
                        if (p.reminderOn) "Every day at ${formatTime(p.reminderMinutes)}, unless you've already practised" else "Off",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Switch(checked = p.reminderOn, onCheckedChange = { on ->
                    p.setReminder(on, p.reminderMinutes)
                    platform.applyReminder(on, p.reminderMinutes)
                })
            }
            if (p.reminderOn) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        val m = (p.reminderMinutes - 30 + 1440) % 1440
                        p.setReminder(true, m); platform.applyReminder(true, m)
                    }) { Text("-30m") }
                    Text(formatTime(p.reminderMinutes), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = {
                        val m = (p.reminderMinutes + 30) % 1440
                        p.setReminder(true, m); platform.applyReminder(true, m)
                    }) { Text("+30m") }
                }
            }
        }
        Spacer(Modifier.padding(8.dp))
    }
}

@Composable
private fun Stat(modifier: Modifier, value: String, label: String) {
    SectionCard(modifier) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

fun formatTime(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    val ampm = if (h < 12) "AM" else "PM"
    val h12 = if (h % 12 == 0) 12 else h % 12
    return "%d:%02d %s".format(h12, m, ampm)
}
