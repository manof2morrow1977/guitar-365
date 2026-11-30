package com.manof2morrow.guitar365.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.manof2morrow.guitar365.AppState
import com.manof2morrow.guitar365.Tool
import com.manof2morrow.guitar365.data.Curriculum
import com.manof2morrow.guitar365.reminders.Reminders

@Composable
fun TodayScreen(state: AppState) {
    val p = state.progress
    val day = p.currentDay
    val lesson = Curriculum.lesson(day)
    val week = Curriculum.week(lesson.week)
    val context = LocalContext.current

    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenTitle("Day $day of 365", "Week ${lesson.week}: ${week.title}")
        LinearProgressIndicator(
            progress = { p.completed.size / 365f },
            modifier = Modifier.fillMaxWidth(),
        )
        Text("${p.completed.size} days completed", style = MaterialTheme.typography.bodySmall)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Stat(Modifier.weight(1f), "🔥 ${p.currentStreak}", "day streak")
            Stat(Modifier.weight(1f), "${p.longestStreak}", "best streak")
            Stat(Modifier.weight(1f), "${p.totalMinutes}", "minutes")
        }

        SectionCard {
            if (p.finishedCourse) {
                Text("You finished all 365 days! 🎸", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Revisit any lesson from the Course tab.")
            } else {
                Text("TODAY'S LESSON", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(lesson.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(lesson.focus)
                Text("About ${lesson.minutes} minutes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = { state.openLesson = day }, modifier = Modifier.fillMaxWidth()) { Text("Start lesson") }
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

        SectionCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Daily reminder", fontWeight = FontWeight.Bold)
                    Text(
                        if (p.reminderOn) "Every day at ${formatTime(p.reminderMinutes)}, unless you've already practised" else "Off",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Switch(checked = p.reminderOn, onCheckedChange = { on ->
                    if (on && Build.VERSION.SDK_INT >= 33) notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    p.setReminder(on, p.reminderMinutes)
                    Reminders.apply(context, on, p.reminderMinutes)
                })
            }
            if (p.reminderOn) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        val m = (p.reminderMinutes - 30 + 1440) % 1440
                        p.setReminder(true, m); Reminders.apply(context, true, m)
                    }) { Text("-30m") }
                    Text(formatTime(p.reminderMinutes), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = {
                        val m = (p.reminderMinutes + 30) % 1440
                        p.setReminder(true, m); Reminders.apply(context, true, m)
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
