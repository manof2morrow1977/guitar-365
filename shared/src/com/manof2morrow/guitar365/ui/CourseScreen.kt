package com.manof2morrow.guitar365.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.manof2morrow.guitar365.AppState
import com.manof2morrow.guitar365.data.Curriculum

@Composable
fun CourseScreen(state: AppState) {
    val p = state.progress
    val current = p.currentDay
    val currentWeek = Curriculum.weekNumberOf(current)
    val expanded = remember { mutableStateListOf(currentWeek) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (currentWeek - 1).coerceAtLeast(0))

    LazyColumn(
        Modifier.fillMaxSize(), state = listState,
        contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item { ScreenTitle("Course", "52 weeks, one theme each. Tap a week to see its days.") }
        items(Curriculum.weeks, key = { it.n }) { w ->
            val days = Curriculum.lessons.filter { it.week == w.n }
            val done = days.count { it.day in p.completed }
            val isOpen = w.n in expanded
            SectionCard {
                Row(
                    Modifier.fillMaxWidth().clickable { if (isOpen) expanded.remove(w.n) else expanded.add(w.n) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("WEEK ${w.n}" + if (w.n == currentWeek) "  ·  YOU ARE HERE" else "",
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(w.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("$done / ${days.size} done", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(if (isOpen) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, null)
                }
                if (isOpen) {
                    Text(w.goal, style = MaterialTheme.typography.bodyMedium)
                    days.forEach { l ->
                        val isDone = l.day in p.completed
                        val isCurrent = l.day == current && !p.finishedCourse
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                                .background(if (isCurrent) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                .clickable { state.openLesson = l.day }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Day ${l.day}", Modifier.width(72.dp), style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(l.title, Modifier.weight(1f))
                            if (isDone) Icon(Icons.Default.Check, "done", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}
