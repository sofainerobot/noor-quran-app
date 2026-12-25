package com.example.prayer

import android.content.BroadcastReceiver
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.PowerManager
import com.example.R

/**
 * Last-resort adhan playback inside the broadcast receiver itself.
 * If Android/OEM restrictions refuse the foreground-service start at
 * prayer time, the old code degraded to a SILENT notification — the
 * exact failure سفيان reported. goAsync() keeps the process alive
 * while the bundled full adhan plays on the alarm stream.
 */
object AdhanDirectPlayer {

    @Volatile private var player: MediaPlayer? = null

    fun playBundled(context: Context, pendingResult: BroadcastReceiver.PendingResult) {
        val app = context.applicationContext
        runCatching {
            stop()
            val mp = MediaPlayer()
            player = mp
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            val volume = PrayerAlarmStore.adhanVolume(app)
            mp.setVolume(volume, volume)
            mp.setWakeMode(app, PowerManager.PARTIAL_WAKE_LOCK)
            val voice = AdhanVoices.byId(
                app.getSharedPreferences("adhan_prefs", Context.MODE_PRIVATE)
                    .getString("adhan_voice_id", null)
            )
            if (AdhanAudioStore.isDownloaded(app, voice)) {
                mp.setDataSource(AdhanAudioStore.localFile(app, voice).absolutePath)
            } else {
                mp.setDataSource(
                    app,
                    android.net.Uri.parse("android.resource://${app.packageName}/" + R.raw.adhan_full_alafasy)
                )
            }
            mp.setOnPreparedListener {
                AdhanDiagnostics.raiseAlarmVolume(app)
                it.start()
                AdhanDiagnostics.played(app, "direct")
            }
            mp.setOnCompletionListener {
                stop()
                runCatching { pendingResult.finish() }
            }
            mp.setOnErrorListener { _, what, extra ->
                AdhanDiagnostics.error(app, "direct player $what/$extra")
                stop()
                runCatching { pendingResult.finish() }
                true
            }
            mp.prepareAsync()
        }.onFailure {
            stop()
            runCatching { pendingResult.finish() }
        }
    }

    fun stop() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
    }
}
