package com.manof2morrow.guitar365

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.manof2morrow.guitar365.audio.SAMPLE_RATE
import com.manof2morrow.guitar365.data.Progress
import com.manof2morrow.guitar365.reminders.Reminders
import com.manof2morrow.guitar365.ui.SectionCard

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val platform = AndroidPlatform(this)
        setContent { App(platform) }
    }
}

/** SharedPreferences-backed store. Same file and keys as before, so progress carries over. */
class PrefsStore(context: Context) : KeyValueStore {
    private val prefs = context.getSharedPreferences(Progress.PREFS, Context.MODE_PRIVATE)
    override fun getString(key: String, default: String) = prefs.getString(key, default) ?: default
    override fun getBoolean(key: String, default: Boolean) = prefs.getBoolean(key, default)
    override fun getInt(key: String, default: Int) = prefs.getInt(key, default)
    override fun put(key: String, value: String) = prefs.edit().putString(key, value).apply()
    override fun put(key: String, value: Boolean) = prefs.edit().putBoolean(key, value).apply()
    override fun put(key: String, value: Int) = prefs.edit().putInt(key, value).apply()
}

class AndroidPlatform(private val activity: Activity) : Platform {
    private val main = Handler(Looper.getMainLooper())

    override val store: KeyValueStore = PrefsStore(activity.applicationContext)
    override val supportsReminders = true
    override val deviceWord = "phone"

    override fun postToMain(block: () -> Unit) {
        main.post(block)
    }

    @SuppressLint("MissingPermission")
    override fun openMic(frameSize: Int, hop: Int, onFrame: (FloatArray) -> Unit): MicHandle? {
        val minBuf = AudioRecord.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val rec = try {
            AudioRecord(MediaRecorder.AudioSource.MIC, SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, maxOf(minBuf, hop * 8))
        } catch (e: Exception) {
            return null
        }
        if (rec.state != AudioRecord.STATE_INITIALIZED) {
            rec.release(); return null
        }
        val running = java.util.concurrent.atomic.AtomicBoolean(true)
        val thread = Thread {
            val window = FloatArray(frameSize)
            val chunk = ShortArray(hop)
            try {
                rec.startRecording()
                while (running.get()) {
                    var got = 0
                    while (got < hop && running.get()) {
                        val n = rec.read(chunk, got, hop - got)
                        if (n <= 0) break
                        got += n
                    }
                    if (got < hop) continue
                    System.arraycopy(window, hop, window, 0, frameSize - hop)
                    for (i in 0 until hop) window[frameSize - hop + i] = chunk[i] / 32768f
                    onFrame(window.copyOf())
                }
            } finally {
                try { rec.stop() } catch (_: Exception) {}
                rec.release()
            }
        }.apply { name = "mic"; start() }
        return MicHandle { running.set(false); thread.join(500) }
    }

    override fun openPcmOut(sampleRate: Int): PcmOut {
        val minBuf = AudioTrack.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val track = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
            .setAudioFormat(AudioFormat.Builder().setSampleRate(sampleRate).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        track.play()
        return object : PcmOut {
            override fun write(samples: ShortArray, offset: Int, length: Int) {
                track.write(samples, offset, length)
            }
            override fun close() {
                track.pause(); track.flush(); track.release()
            }
        }
    }

    @Composable
    override fun RequireMic(content: @Composable () -> Unit) {
        var granted by remember {
            mutableStateOf(ContextCompat.checkSelfPermission(activity, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
        }
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
        if (granted) content() else SectionCard {
            Text("Microphone needed", fontWeight = FontWeight.Bold)
            Text("The tuner and chord check listen to your guitar through the microphone. Audio is analysed on your phone and never saved or sent anywhere.")
            Button(onClick = { launcher.launch(Manifest.permission.RECORD_AUDIO) }) { Text("Allow microphone") }
        }
    }

    @Composable
    override fun BackHandler(enabled: Boolean, onBack: () -> Unit) {
        androidx.activity.compose.BackHandler(enabled, onBack)
    }

    override fun applyReminder(on: Boolean, minutesOfDay: Int) {
        if (on && Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        Reminders.apply(activity, on, minutesOfDay)
    }

    override fun beep() {
        try { ToneGenerator(AudioManager.STREAM_MUSIC, 90).startTone(ToneGenerator.TONE_PROP_BEEP2, 600) } catch (_: Exception) {}
    }
}
