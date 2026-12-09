package com.manof2morrow.guitar365

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/** Simple persistent key/value storage (SharedPreferences on Android, a file on Windows). */
interface KeyValueStore {
    fun getString(key: String, default: String): String
    fun getBoolean(key: String, default: Boolean): Boolean
    fun getInt(key: String, default: Int): Int
    fun put(key: String, value: String)
    fun put(key: String, value: Boolean)
    fun put(key: String, value: Int)
}

/** A running microphone. Frames arrive on a background thread. */
fun interface MicHandle {
    fun stop()
}

/** Raw 16-bit mono audio output, written from a background thread. */
interface PcmOut {
    /** Blocks until the samples are queued. */
    fun write(samples: ShortArray, offset: Int, length: Int)
    fun close()
}

/** Everything the shared app needs from the device it runs on. */
interface Platform {
    val store: KeyValueStore

    /**
     * Opens the microphone and delivers a sliding window of [frameSize] samples
     * every [hop] samples. Returns null if the mic couldn't be opened.
     */
    fun openMic(frameSize: Int, hop: Int, onFrame: (FloatArray) -> Unit): MicHandle?

    fun openPcmOut(sampleRate: Int): PcmOut

    /** Run on the UI thread. */
    fun postToMain(block: () -> Unit)

    /** Shows [content] once the microphone may be used, or a prompt asking for permission. */
    @Composable
    fun RequireMic(content: @Composable () -> Unit)

    /** Back gesture / back key (Android back, Esc on PC). */
    @Composable
    fun BackHandler(enabled: Boolean, onBack: () -> Unit)

    val supportsReminders: Boolean
    fun applyReminder(on: Boolean, minutesOfDay: Int)

    fun beep()

    /** Short label shown in the UI, e.g. "phone" or "PC". */
    val deviceWord: String

    /** Shown when the microphone can't be opened. */
    val micHelp: String get() = "Is another app using it?"
}

val LocalPlatform = staticCompositionLocalOf<Platform> { error("No Platform provided") }

/** Milliseconds from a monotonic clock. */
fun nowMs(): Long = System.nanoTime() / 1_000_000
