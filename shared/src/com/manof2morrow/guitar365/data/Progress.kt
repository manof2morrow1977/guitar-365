package com.manof2morrow.guitar365.data

import com.manof2morrow.guitar365.KeyValueStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

data class LogEntry(
    val id: Long,
    val epochDay: Long,
    val minutes: Int,
    val note: String,
    val lessonDay: Int?,
)

/** All saved state. Lives in SharedPreferences so it survives app updates. */
class Progress(private val prefs: KeyValueStore) {

    /** Lesson day -> epoch day it was completed. */
    val completed = mutableStateMapOf<Int, Long>()

    /** Power chord plan: day -> epoch day completed. */
    val planCompleted = mutableStateMapOf<Int, Long>()
    var planActive by mutableStateOf(prefs.getBoolean(KEY_PLAN_ON, false))
        private set
    val log = mutableStateListOf<LogEntry>()

    var reminderOn by mutableStateOf(prefs.getBoolean(KEY_REMINDER_ON, false))
        private set
    var reminderMinutes by mutableStateOf(prefs.getInt(KEY_REMINDER_MIN, 19 * 60))
        private set

    init {
        completed.putAll(readCompleted(prefs.getString(KEY_COMPLETED, "")))
        planCompleted.putAll(readCompleted(prefs.getString(KEY_PLAN_DONE, "")))
        val arr = JSONArray(prefs.getString(KEY_LOG, "[]"))
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            log += LogEntry(
                o.getLong("id"), o.getLong("date"), o.getInt("min"), o.optString("note"),
                if (o.has("lesson")) o.getInt("lesson") else null,
            )
        }
    }

    /** The next lesson to do: the first day not yet completed. */
    val currentDay: Int
        get() = (1..Curriculum.TOTAL_DAYS).firstOrNull { it !in completed } ?: Curriculum.TOTAL_DAYS

    val finishedCourse: Boolean get() = completed.size >= Curriculum.TOTAL_DAYS

    /** Next power chord plan day to do. */
    val planDay: Int get() = (1..PowerChordPlan.DAYS).firstOrNull { it !in planCompleted } ?: PowerChordPlan.DAYS
    val planFinished: Boolean get() = planCompleted.size >= PowerChordPlan.DAYS

    fun setPlan(on: Boolean) {
        planActive = on
        prefs.put(KEY_PLAN_ON, on)
    }

    fun completePlanDay(day: Int, minutes: Int, note: String) {
        planCompleted[day] = LocalDate.now().toEpochDay()
        if (minutes > 0 || note.isNotBlank()) addLog(minutes, listOf("Power chords day $day", note.trim()).filter { it.isNotBlank() }.joinToString(": "), null)
        savePlan()
    }

    fun uncompletePlanDay(day: Int) {
        planCompleted.remove(day)
        savePlan()
    }

    private fun savePlan() =
        prefs.put(KEY_PLAN_DONE, planCompleted.entries.joinToString(",") { "${it.key}:${it.value}" })

    fun complete(day: Int, minutes: Int, note: String) {
        val today = LocalDate.now().toEpochDay()
        completed[day] = today
        if (minutes > 0 || note.isNotBlank()) addLog(minutes, note, day)
        saveCompleted()
    }

    fun uncomplete(day: Int) {
        completed.remove(day)
        saveCompleted()
    }

    fun addLog(minutes: Int, note: String, lessonDay: Int?) {
        log.add(0, LogEntry(System.currentTimeMillis(), LocalDate.now().toEpochDay(), minutes, note.trim(), lessonDay))
        saveLog()
    }

    fun deleteLog(id: Long) {
        log.removeAll { it.id == id }
        saveLog()
    }

    fun setReminder(on: Boolean, minutes: Int) {
        reminderOn = on
        reminderMinutes = minutes
        prefs.put(KEY_REMINDER_ON, on); prefs.put(KEY_REMINDER_MIN, minutes)
    }

    private fun activeDays(): Set<Long> = completed.values.toSet() + planCompleted.values + log.map { it.epochDay }

    val currentStreak: Int
        get() {
            val days = activeDays()
            val today = LocalDate.now().toEpochDay()
            var d = when {
                today in days -> today
                today - 1 in days -> today - 1
                else -> return 0
            }
            var n = 0
            while (d in days) { n++; d-- }
            return n
        }

    val longestStreak: Int
        get() {
            val days = activeDays().sorted()
            var best = 0
            var run = 0
            var last = Long.MIN_VALUE
            for (d in days) {
                run = if (d == last + 1) run + 1 else 1
                best = maxOf(best, run)
                last = d
            }
            return best
        }

    val totalMinutes: Int get() = log.sumOf { it.minutes }

    val practicedToday: Boolean get() = LocalDate.now().toEpochDay() in activeDays()

    private fun saveCompleted() {
        prefs.put(KEY_COMPLETED, completed.entries.joinToString(",") { "${it.key}:${it.value}" })
    }

    private fun saveLog() {
        val arr = JSONArray()
        log.forEach {
            arr.put(JSONObject().apply {
                put("id", it.id); put("date", it.epochDay); put("min", it.minutes); put("note", it.note)
                it.lessonDay?.let { d -> put("lesson", d) }
            })
        }
        prefs.put(KEY_LOG, arr.toString())
    }

    companion object {
        const val PREFS = "guitar365"
        private const val KEY_COMPLETED = "completed"
        private const val KEY_LOG = "log"
        const val KEY_REMINDER_ON = "reminder_on"
        const val KEY_REMINDER_MIN = "reminder_min"
        private const val KEY_PLAN_ON = "plan_power_on"
        private const val KEY_PLAN_DONE = "plan_power_done"

        private fun readCompleted(s: String): Map<Int, Long> = s.split(',').mapNotNull {
            val p = it.split(':')
            if (p.size == 2) p[0].toIntOrNull()?.let { d -> p[1].toLongOrNull()?.let { e -> d to e } } else null
        }.toMap()

        /** Used by the reminder (no UI running). */
        fun practicedToday(prefs: KeyValueStore): Boolean {
            val today = LocalDate.now().toEpochDay()
            if (readCompleted(prefs.getString(KEY_COMPLETED, "")).values.contains(today)) return true
            if (readCompleted(prefs.getString(KEY_PLAN_DONE, "")).values.contains(today)) return true
            val arr = JSONArray(prefs.getString(KEY_LOG, "[]"))
            for (i in 0 until arr.length()) if (arr.getJSONObject(i).getLong("date") == today) return true
            return false
        }

        fun reminderSettings(prefs: KeyValueStore): Pair<Boolean, Int> {
            return prefs.getBoolean(KEY_REMINDER_ON, false) to prefs.getInt(KEY_REMINDER_MIN, 19 * 60)
        }
    }
}
