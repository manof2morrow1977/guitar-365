package com.manof2morrow.guitar365.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manof2morrow.guitar365.data.Chord

@Composable
fun SectionCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
fun ScreenTitle(text: String, sub: String? = null) {
    Column(Modifier.padding(bottom = 4.dp)) {
        Text(text, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        if (sub != null) Text(sub, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Dialog to log minutes + a note (used when completing a lesson and on the Log tab). */
@Composable
fun LogDialog(
    title: String,
    confirmLabel: String,
    defaultMinutes: Int,
    onDismiss: () -> Unit,
    onConfirm: (minutes: Int, note: String) -> Unit,
) {
    var minutes by remember { mutableIntStateOf(defaultMinutes) }
    var note by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Minutes practised")
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { minutes = (minutes - 5).coerceAtLeast(0) }) { Text("-5") }
                    Text("$minutes", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.width(48.dp))
                    OutlinedButton(onClick = { minutes += 5 }) { Text("+5") }
                }
                OutlinedTextField(
                    value = note, onValueChange = { note = it },
                    label = { Text("Notes (optional)") },
                    placeholder = { Text("e.g. 32 Em-Am changes, B string buzzing on C") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2,
                )
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(minutes, note) }) { Text(confirmLabel) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun <T> ChipRow(items: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items.size) { i ->
            val it = items[i]
            FilterChip(selected = it == selected, onClick = { onSelect(it) }, label = { Text(label(it)) })
        }
    }
}

/** Chord box diagram: strings vertical (low E on the left), frets horizontal. */
@Composable
fun ChordDiagram(chord: Chord, width: Dp = 110.dp, dim: Boolean = false) {
    val measurer = rememberTextMeasurer()
    val fg = if (dim) Color(0x66FFFFFF) else Color(0xFFEDE0D4)
    val dot = if (dim) Color(0x66FFB74D) else MaterialTheme.colorScheme.primary
    val onDot = MaterialTheme.colorScheme.onPrimary
    val fretted = chord.frets.filter { it > 0 }
    val maxFret = fretted.maxOrNull() ?: 0
    val startFret = if (maxFret > 4) fretted.min() else 1
    val shownFrets = 5

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(chord.name, fontWeight = FontWeight.Bold, color = fg, style = MaterialTheme.typography.titleMedium)
        Canvas(Modifier.size(width, width * 1.3f)) {
            val left = size.width * 0.18f
            val right = size.width * 0.9f
            val top = size.height * 0.14f
            val bottom = size.height * 0.98f
            val sGap = (right - left) / 5f
            val fGap = (bottom - top) / shownFrets
            val labelStyle = TextStyle(color = fg, fontSize = 11.sp)

            // strings & frets
            for (s in 0..5) drawLine(fg, Offset(left + s * sGap, top), Offset(left + s * sGap, bottom), 1.5f)
            for (f in 0..shownFrets) {
                val w = if (f == 0 && startFret == 1) 7f else 1.5f
                drawLine(fg, Offset(left, top + f * fGap), Offset(right, top + f * fGap), w)
            }
            if (startFret > 1) {
                val t = measurer.measure("${startFret}fr", labelStyle)
                drawText(t, topLeft = Offset(0f, top + fGap / 2 - t.size.height / 2))
            }

            // open / muted markers
            for (s in 0..5) {
                val f = chord.frets[s]
                if (f <= 0) {
                    val t = measurer.measure(if (f < 0) "x" else "o", labelStyle)
                    drawText(t, topLeft = Offset(left + s * sGap - t.size.width / 2, top - t.size.height - 2f))
                }
            }

            // barre: finger 1 on the same fret on 2+ strings
            val barreStrings = (0..5).filter { chord.fingers[it] == 1 && chord.frets[it] > 0 }
            if (barreStrings.size >= 2 && barreStrings.map { chord.frets[it] }.distinct().size == 1) {
                val f = chord.frets[barreStrings.first()] - startFret
                val y = top + (f + 0.5f) * fGap
                val r = sGap * 0.38f
                drawRoundRect(
                    dot, topLeft = Offset(left + barreStrings.first() * sGap - r, y - r),
                    size = Size((barreStrings.last() - barreStrings.first()) * sGap + 2 * r, 2 * r),
                    cornerRadius = CornerRadius(r, r),
                )
            }

            // finger dots
            for (s in 0..5) {
                val f = chord.frets[s]
                if (f <= 0) continue
                val cx = left + s * sGap
                val cy = top + (f - startFret + 0.5f) * fGap
                drawCircle(dot, radius = sGap * 0.38f, center = Offset(cx, cy))
                val finger = chord.fingers[s]
                if (finger > 0) {
                    val t = measurer.measure("$finger", TextStyle(color = onDot, fontSize = 11.sp, fontWeight = FontWeight.Bold))
                    drawText(t, topLeft = Offset(cx - t.size.width / 2, cy - t.size.height / 2))
                }
            }
        }
    }
}
