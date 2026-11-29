package com.manof2morrow.guitar365.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.manof2morrow.guitar365.AppState
import com.manof2morrow.guitar365.Tool
import com.manof2morrow.guitar365.data.Chords
import com.manof2morrow.guitar365.data.Curriculum

@Composable
fun ChordsScreen(state: AppState) {
    val unlocked = Curriculum.chordsUnlockedBy(state.progress.currentDay)
    var showAll by remember { mutableStateOf(false) }
    val list = if (showAll) Chords.all else Chords.all.filter { it.name in unlocked }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                ScreenTitle("Chord library", "${unlocked.size} of ${Chords.all.size} unlocked. Tap a chord to check it.")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Show upcoming chords", Modifier.weight(1f))
                    Switch(checked = showAll, onCheckedChange = { showAll = it })
                }
            }
        }
        items(list, key = { it.name }) { c ->
            val locked = c.name !in unlocked
            Column(
                Modifier.clickable { state.checkTarget = c.name; state.openTool(Tool.ChordCheck) }.padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ChordDiagram(c, 92.dp, dim = locked)
                Text(c.noteNames.joinToString(" "), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
