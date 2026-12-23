package com.gibberflip.game

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import com.gibberflip.game.ui.GibberflipApp
import com.gibberflip.game.ui.theme.GibberflipTheme
import kotlin.concurrent.thread

class MainActivity : ComponentActivity() {
    @Volatile private var reversedAudio: ByteArray? = null
    @Volatile private var recordingNow = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.RECORD_AUDIO), 10)
        setContent {
            GibberflipTheme {
                GibberflipApp(
                    onRecord = { finished ->
                        if (recordingNow) return@GibberflipApp
                        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                            ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.RECORD_AUDIO), 10)
                            finished(false, "Microphone permission is required.")
                        } else {
                            recordingNow = true
                            thread(name = "GibberflipRecorder") {
                                val rate = 16000
                                val minBuffer = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
                                if (minBuffer <= 0) {
                                    recordingNow = false
                                    runOnUiThread { finished(false, "Microphone could not start.") }
                                    return@thread
                                }
                                val recorder = AudioRecord(MediaRecorder.AudioSource.MIC, rate, AudioFormat.CHANNEL_IN_MONO,
                                    AudioFormat.ENCODING_PCM_16BIT, maxOf(minBuffer, rate * 2))
                                try {
                                    val samples = ShortArray(rate * 5)
                                    recorder.startRecording()
                                    var count = 0
                                    while (count < samples.size) {
                                        val n = recorder.read(samples, count, minOf(2048, samples.size - count))
                                        if (n > 0) count += n
                                    }
                                    recorder.stop()
                                    if (count < rate / 5) {
                                        runOnUiThread { finished(false, "That recording was too short. Try again.") }
                                    } else {
                                        val bytes = ByteArray(count * 2)
                                        for (i in 0 until count) {
                                            val sample = samples[count - 1 - i].toInt()
                                            bytes[i * 2] = (sample and 255).toByte()
                                            bytes[i * 2 + 1] = ((sample shr 8) and 255).toByte()
                                        }
                                        reversedAudio = bytes
                                        runOnUiThread { finished(true, "Your voice is flipped. Pass the phone!") }
                                    }
                                } catch (_: Exception) {
                                    runOnUiThread { finished(false, "Recording failed. Please try again.") }
                                } finally {
                                    try { recorder.release() } catch (_: Exception) {}
                                    recordingNow = false
                                }
                            }
                        }
                    },
                    onPlayReversed = { finished ->
                        val data = reversedAudio
                        if (data == null || data.isEmpty()) finished(false)
                        else thread(name = "GibberflipPlayback") {
                            try {
                                val rate = 16000
                                val min = AudioTrack.getMinBufferSize(rate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
                                val track = AudioTrack.Builder()
                                    .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                        .setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                                    .setBufferSizeInBytes(maxOf(min, data.size))
                                    .setTransferMode(AudioTrack.MODE_STATIC).build()
                                track.write(data, 0, data.size)
                                track.play()
                                while (track.playState == AudioTrack.PLAYSTATE_PLAYING && track.playbackHeadPosition < data.size / 2) Thread.sleep(30)
                                track.stop()
                                track.release()
                                runOnUiThread { finished(true) }
                            } catch (_: Exception) { runOnUiThread { finished(false) } }
                        }
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        reversedAudio = null
        super.onDestroy()
    }
}
