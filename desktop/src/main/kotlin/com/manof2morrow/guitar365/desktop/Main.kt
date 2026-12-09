package com.manof2morrow.guitar365.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.manof2morrow.guitar365.App
import com.manof2morrow.guitar365.KeyValueStore
import com.manof2morrow.guitar365.MicHandle
import com.manof2morrow.guitar365.PcmOut
import com.manof2morrow.guitar365.Platform
import com.manof2morrow.guitar365.audio.SAMPLE_RATE
import java.io.File
import java.util.Properties
import java.util.concurrent.atomic.AtomicBoolean
import javax.imageio.ImageIO
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.DataLine
import javax.sound.sampled.SourceDataLine
import javax.sound.sampled.TargetDataLine
import javax.swing.SwingUtilities
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

fun main() = application {
    val platform = remember { DesktopPlatform() }
    val icon = remember {
        Thread.currentThread().contextClassLoader.getResourceAsStream("icon.png")?.use {
            BitmapPainter(ImageIO.read(it).toComposeImageBitmap())
        }
    }
    Window(
        onCloseRequest = ::exitApplication,
        title = "Guitar 365",
        icon = icon,
        state = rememberWindowState(size = DpSize(1100.dp, 860.dp)),
        onPreviewKeyEvent = { e ->
            if (e.key == Key.Escape && e.type == KeyEventType.KeyDown) {
                platform.backAction?.invoke(); platform.backAction != null
            } else false
        },
    ) {
        window.minimumSize = java.awt.Dimension(420, 600)
        App(platform)
    }
}

/** Saves progress to %APPDATA%\Guitar365\progress.properties. */
class FileStore(private val file: File) : KeyValueStore {
    private val props = Properties()

    init {
        if (file.exists()) file.inputStream().use { props.load(it) }
    }

    override fun getString(key: String, default: String): String = props.getProperty(key) ?: default
    override fun getBoolean(key: String, default: Boolean) = props.getProperty(key)?.toBooleanStrictOrNull() ?: default
    override fun getInt(key: String, default: Int) = props.getProperty(key)?.toIntOrNull() ?: default
    override fun put(key: String, value: String) { props.setProperty(key, value); save() }
    override fun put(key: String, value: Boolean) = put(key, value.toString())
    override fun put(key: String, value: Int) = put(key, value.toString())

    @Synchronized
    private fun save() {
        file.parentFile?.mkdirs()
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.outputStream().use { props.store(it, "Guitar 365 progress") }
        if (!tmp.renameTo(file)) {
            file.delete(); tmp.renameTo(file)
        }
    }
}

class DesktopPlatform : Platform {
    private val dataDir = File(System.getenv("APPDATA") ?: System.getProperty("user.home"), "Guitar365")
    override val store: KeyValueStore = FileStore(File(dataDir, "progress.properties"))
    override val supportsReminders = false
    override val deviceWord = "PC"
    override val micHelp =
        "Check that a microphone is plugged in, and that Windows Settings > Privacy & security > Microphone > \"Let desktop apps access your microphone\" is on."

    @Volatile var backAction: (() -> Unit)? = null

    private val format = AudioFormat(SAMPLE_RATE.toFloat(), 16, 1, true, false)

    override fun postToMain(block: () -> Unit) = SwingUtilities.invokeLater(block)

    override fun openMic(frameSize: Int, hop: Int, onFrame: (FloatArray) -> Unit): MicHandle? {
        val line = try {
            (AudioSystem.getLine(DataLine.Info(TargetDataLine::class.java, format)) as TargetDataLine).apply {
                open(format, hop * 2 * 4)
                start()
            }
        } catch (e: Exception) {
            return null
        }
        val running = AtomicBoolean(true)
        val thread = Thread {
            val window = FloatArray(frameSize)
            val bytes = ByteArray(hop * 2)
            try {
                while (running.get()) {
                    var got = 0
                    while (got < bytes.size && running.get()) {
                        val n = line.read(bytes, got, bytes.size - got)
                        if (n <= 0) break
                        got += n
                    }
                    if (got < bytes.size) continue
                    System.arraycopy(window, hop, window, 0, frameSize - hop)
                    for (i in 0 until hop) {
                        val s = (bytes[2 * i].toInt() and 0xFF) or (bytes[2 * i + 1].toInt() shl 8)
                        window[frameSize - hop + i] = s.toShort() / 32768f
                    }
                    onFrame(window.copyOf())
                }
            } finally {
                line.stop(); line.close()
            }
        }.apply { name = "mic"; isDaemon = true; start() }
        return MicHandle { running.set(false); line.stop(); thread.join(500) }
    }

    override fun openPcmOut(sampleRate: Int): PcmOut {
        val fmt = AudioFormat(sampleRate.toFloat(), 16, 1, true, false)
        val line = (AudioSystem.getLine(DataLine.Info(SourceDataLine::class.java, fmt)) as SourceDataLine).apply {
            open(fmt, 4096) // ~46 ms buffer keeps the beat lights in step with the clicks
            start()
        }
        return object : PcmOut {
            private var buf = ByteArray(0)
            override fun write(samples: ShortArray, offset: Int, length: Int) {
                if (buf.size < length * 2) buf = ByteArray(length * 2)
                for (i in 0 until length) {
                    val v = samples[offset + i].toInt()
                    buf[2 * i] = (v and 0xFF).toByte()
                    buf[2 * i + 1] = (v shr 8).toByte()
                }
                line.write(buf, 0, length * 2)
            }
            override fun close() {
                line.drain(); line.stop(); line.close()
            }
        }
    }

    @Composable
    override fun RequireMic(content: @Composable () -> Unit) = content()

    @Composable
    override fun BackHandler(enabled: Boolean, onBack: () -> Unit) {
        SideEffect { backAction = if (enabled) onBack else null }
    }

    override fun applyReminder(on: Boolean, minutesOfDay: Int) {}

    /** Three short beeps when an exercise timer finishes. */
    override fun beep() {
        Thread {
            try {
                val out = openPcmOut(SAMPLE_RATE)
                val tone = ShortArray(SAMPLE_RATE / 6) {
                    val t = it.toDouble() / SAMPLE_RATE
                    (sin(2 * PI * 880 * t) * exp(-t * 8) * 0.6 * Short.MAX_VALUE).toInt().toShort()
                }
                val gap = ShortArray(SAMPLE_RATE / 10)
                repeat(3) { out.write(tone, 0, tone.size); out.write(gap, 0, gap.size) }
                out.close()
            } catch (_: Exception) {
                java.awt.Toolkit.getDefaultToolkit().beep()
            }
        }.apply { isDaemon = true; start() }
    }
}
