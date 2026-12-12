package com.manof2morrow.guitar365

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.manof2morrow.guitar365.data.Curriculum
import com.manof2morrow.guitar365.data.PowerChordPlan
import com.manof2morrow.guitar365.data.Progress
import com.manof2morrow.guitar365.ui.ChordsScreen
import com.manof2morrow.guitar365.ui.CourseScreen
import com.manof2morrow.guitar365.ui.ExerciseDetail
import com.manof2morrow.guitar365.ui.ExercisesScreen
import com.manof2morrow.guitar365.ui.LessonScreen
import com.manof2morrow.guitar365.ui.LogScreen
import com.manof2morrow.guitar365.ui.PlanLessonScreen
import com.manof2morrow.guitar365.ui.TodayScreen
import com.manof2morrow.guitar365.ui.ToolsScreen

enum class Tab(val label: String, val icon: ImageVector) {
    Today("Today", Icons.Default.Home),
    Course("Course", Icons.AutoMirrored.Filled.List),
    Exercises("Exercises", Icons.Default.Favorite),
    Chords("Chords", Icons.Default.Star),
    Tools("Tools", Icons.Default.Build),
}

enum class Tool(val label: String) { Tuner("Tuner"), Metronome("Metronome"), ChordCheck("Chord Check") }

/** Navigation + cross-screen state. */
class AppState(val progress: Progress) {
    var tab by mutableStateOf(Tab.Today)
    var openLesson by mutableStateOf<Int?>(null)
    var openExercise by mutableStateOf<String?>(null)
    var openPlanDay by mutableStateOf<Int?>(null)
    var showLog by mutableStateOf(false)
    var tool by mutableStateOf(Tool.Tuner)
    var metronomeBpm by mutableStateOf(70)
    var checkTarget by mutableStateOf("Em")

    val canGoBack get() = openExercise != null || openLesson != null || openPlanDay != null || showLog || tab != Tab.Today

    /** Chords from the course so far, plus the power chord plan once it's started. */
    fun unlockedChords(): Set<String> {
        val course = Curriculum.chordsUnlockedBy(progress.currentDay)
        return if (progress.planActive || progress.planCompleted.isNotEmpty()) course + PowerChordPlan.chords else course
    }

    fun back() {
        when {
            openExercise != null -> openExercise = null
            openLesson != null -> openLesson = null
            openPlanDay != null -> openPlanDay = null
            showLog -> showLog = false
            else -> tab = Tab.Today
        }
    }

    fun select(t: Tab) {
        openLesson = null; openExercise = null; openPlanDay = null; showLog = false; tab = t
    }

    fun isSelected(t: Tab) = tab == t && openLesson == null && openExercise == null && openPlanDay == null && !showLog

    fun openTool(t: Tool) {
        tool = t
        openLesson = null
        openPlanDay = null
        openExercise = null
        showLog = false
        tab = Tab.Tools
    }
}

private val Amber = Color(0xFFFFB74D)
val Guitar365Colors = darkColorScheme(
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

/** The whole app. Each platform wraps this in its own window/activity. */
@Composable
fun App(platform: Platform) {
    val state = remember { AppState(Progress(platform.store)) }
    androidx.compose.runtime.CompositionLocalProvider(LocalPlatform provides platform) {
        MaterialTheme(colorScheme = Guitar365Colors) {
            platform.BackHandler(enabled = state.canGoBack) { state.back() }
            BoxWithConstraints(Modifier.fillMaxSize()) {
                if (maxWidth >= 700.dp) WideLayout(state) else NarrowLayout(state)
            }
        }
    }
}

@Composable
private fun NarrowLayout(state: AppState) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = state.isSelected(t),
                        onClick = { state.select(t) },
                        icon = { Icon(t.icon, contentDescription = t.label) },
                        label = { Text(t.label) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) { Content(state) }
    }
}

/** PC / tablet: navigation rail on the left, content kept to a readable width. */
@Composable
private fun WideLayout(state: AppState) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Row(Modifier.fillMaxSize()) {
            NavigationRail(Modifier.fillMaxHeight()) {
                Spacer(Modifier.height(12.dp))
                Tab.entries.forEach { t ->
                    NavigationRailItem(
                        selected = state.isSelected(t),
                        onClick = { state.select(t) },
                        icon = { Icon(t.icon, contentDescription = t.label) },
                        label = { Text(t.label) },
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }
            }
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
                Box(Modifier.widthIn(max = 760.dp).fillMaxSize()) { Content(state) }
            }
        }
    }
}

@Composable
private fun Content(state: AppState) {
    val lesson = state.openLesson
    val exercise = state.openExercise
    when {
        exercise != null -> ExerciseDetail(state, exercise)
        lesson != null -> LessonScreen(state, lesson)
        state.openPlanDay != null -> PlanLessonScreen(state, state.openPlanDay!!)
        state.showLog -> LogScreen(state)
        else -> when (state.tab) {
            Tab.Today -> TodayScreen(state)
            Tab.Course -> CourseScreen(state)
            Tab.Exercises -> ExercisesScreen(state)
            Tab.Chords -> ChordsScreen(state)
            Tab.Tools -> ToolsScreen(state)
        }
    }
}
