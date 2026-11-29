package com.manof2morrow.guitar365

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.manof2morrow.guitar365.data.Progress
import com.manof2morrow.guitar365.ui.ChordsScreen
import com.manof2morrow.guitar365.ui.CourseScreen
import com.manof2morrow.guitar365.ui.LessonScreen
import com.manof2morrow.guitar365.ui.LogScreen
import com.manof2morrow.guitar365.ui.TodayScreen
import com.manof2morrow.guitar365.ui.ToolsScreen

enum class Tab(val label: String, val icon: ImageVector) {
    Today("Today", Icons.Default.Home),
    Course("Course", Icons.AutoMirrored.Filled.List),
    Chords("Chords", Icons.Default.Star),
    Tools("Tools", Icons.Default.Build),
    Log("Log", Icons.Default.DateRange),
}

enum class Tool(val label: String) { Tuner("Tuner"), Metronome("Metronome"), ChordCheck("Chord Check") }

/** Navigation + cross-screen state. */
class AppState(val progress: Progress) {
    var tab by mutableStateOf(Tab.Today)
    var openLesson by mutableStateOf<Int?>(null)
    var tool by mutableStateOf(Tool.Tuner)
    var metronomeBpm by mutableStateOf(70)
    var checkTarget by mutableStateOf("Em")

    fun openTool(t: Tool) {
        tool = t
        openLesson = null
        tab = Tab.Tools
    }
}

private val Amber = Color(0xFFFFB74D)
private val scheme = darkColorScheme(
    primary = Amber,
    onPrimary = Color(0xFF2A1E14),
    primaryContainer = Color(0xFF4A3520),
    onPrimaryContainer = Color(0xFFFFDDB3),
    secondary = Color(0xFF8BC34A),
    background = Color(0xFF15120F),
    surface = Color(0xFF15120F),
    surfaceVariant = Color(0xFF2B241D),
    surfaceContainer = Color(0xFF221C17),
    onSurfaceVariant = Color(0xFFD6C4B0),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = scheme) { App() }
        }
    }
}

@Composable
fun App() {
    val context = LocalContext.current
    val state = remember { AppState(Progress(context.applicationContext)) }

    BackHandler(enabled = state.openLesson != null || state.tab != Tab.Today) {
        if (state.openLesson != null) state.openLesson = null else state.tab = Tab.Today
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = state.tab == t && state.openLesson == null,
                        onClick = { state.openLesson = null; state.tab = t },
                        icon = { Icon(t.icon, contentDescription = t.label) },
                        label = { Text(t.label) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            val lesson = state.openLesson
            if (lesson != null) {
                LessonScreen(state, lesson)
            } else when (state.tab) {
                Tab.Today -> TodayScreen(state)
                Tab.Course -> CourseScreen(state)
                Tab.Chords -> ChordsScreen(state)
                Tab.Tools -> ToolsScreen(state)
                Tab.Log -> LogScreen(state)
            }
        }
    }
}
