package com.manof2morrow.guitar365.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.manof2morrow.guitar365.AppState
import com.manof2morrow.guitar365.data.LogEntry
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val dateFmt = DateTimeFormatter.ofPattern("EEE, MMM d")

@Composable
fun LogScreen(state: AppState) {
    val p = state.progress
    var adding by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<LogEntry?>(null) }

    LazyColumn(
        Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            IconButton(onClick = { state.showLog = false }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        }
        item {
            ScreenTitle("Practice log", "${p.totalMinutes} minutes over ${p.log.map { it.epochDay }.distinct().size} days")
        }
        item {
            Button(onClick = { adding = true }, modifier = Modifier.fillMaxWidth()) { Text("Log a practice session") }
        }
        if (p.log.isEmpty()) item {
            Text("No sessions yet. Completing a lesson logs it automatically, or add free practice here.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(p.log, key = { it.id }) { e ->
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(LocalDate.ofEpochDay(e.epochDay).format(dateFmt), fontWeight = FontWeight.Bold)
                        Text("${e.minutes} min" + (e.lessonDay?.let { " · Day $it" } ?: " · Free practice"),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { deleting = e }) { Icon(Icons.Default.Delete, "Delete entry") }
                }
                if (e.note.isNotBlank()) Text(e.note)
            }
        }
    }

    if (adding) {
        LogDialog("Log practice", "Save", 15, onDismiss = { adding = false }) { minutes, note ->
            p.addLog(minutes, note, null)
            adding = false
        }
    }
    deleting?.let { e ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete this entry?") },
            text = { Text("${e.minutes} min on ${LocalDate.ofEpochDay(e.epochDay).format(dateFmt)}") },
            confirmButton = { TextButton(onClick = { p.deleteLog(e.id); deleting = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } },
        )
    }
}
