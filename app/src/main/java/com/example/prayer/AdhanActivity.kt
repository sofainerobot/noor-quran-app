package com.example.prayer

import android.app.Activity
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Full-screen adhan screen, launched by the notification's full-screen
 * intent (the path working adhan apps use). Shows over the lock screen
 * and turns the screen on; being a foreground activity it can always
 * start the playback foreground service, which a background receiver
 * on HiOS often cannot.
 */
class AdhanActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val arabic = PrayerAlarmStore.isArabicUi(this)
        val prayerAr = intent.getStringExtra(AdhanReceiver.EXTRA_PRAYER_AR) ?: "الصلاة"
        val prayerEn = intent.getStringExtra(AdhanReceiver.EXTRA_PRAYER_EN) ?: "Prayer"
        val prayerTime = intent.getStringExtra(AdhanReceiver.EXTRA_PRAYER_TIME) ?: ""

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(4, 47, 36))
            setPadding(64, 64, 64, 64)
        }
        root.addView(TextView(this).apply {
            text = if (arabic) "حان وقت صلاة $prayerAr" else "Time for $prayerEn prayer"
            textSize = 34f
            setTextColor(Color.rgb(243, 211, 138))
            gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = if (arabic) "حيّ على الصلاة — $prayerTime" else "Come to prayer — $prayerTime"
            textSize = 20f
            setTextColor(Color.rgb(255, 248, 231))
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 64)
        })
        root.addView(Button(this).apply {
            text = if (arabic) "إيقاف الأذان" else "Stop adhan"
            textSize = 20f
            setOnClickListener {
                AdhanDirectPlayer.stop()
                runCatching { stopService(android.content.Intent(this@AdhanActivity, AdhanPlaybackService::class.java)) }
                finish()
            }
        })
        setContentView(root)

        // Foreground activity: FGS start is always allowed here.
        // The receiver may already have started it; the service
        // ignores duplicate triggers for the same prayer.
        runCatching { AdhanPlaybackService.start(this, intent) }
    }
}
