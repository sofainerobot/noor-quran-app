package com.example

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.view.View
import androidx.test.core.app.ApplicationProvider
import com.example.admin.RemoteConfigStore
import com.example.prayer.PrayerCountdownNotification
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser

/**
 * سفيان 2026-12-22: turned the lanterns OFF in admin and they still
 * showed. Causes: the toggle was in-memory only (a receiver in a fresh
 * process read the default "on") and the posted notification was never
 * re-posted. Also: lantern must sit on the physical right of the green
 * space (opposite side from before).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LanternToggleTest {

    @Test
    fun toggles_persistAndReadBackFromPrefs() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        RemoteConfigStore.applyLanternToggles(false, false, context)
        val (rain, notif) = RemoteConfigStore.lanternToggles(context)
        assertFalse("lantern rain off must persist", rain)
        assertFalse("notification lantern off must persist", notif)
        RemoteConfigStore.applyLanternToggles(true, true, context)
        assertTrue(RemoteConfigStore.lanternToggles(context).second)
        RemoteConfigStore.applyLanternToggles(false, false, context)
    }

    @Test
    fun notificationLanternOff_postsWithLanternGone() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        shadowOf(context as Application)
            .grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        RemoteConfigStore.applyLanternToggles(false, false, context)
        val target = System.currentTimeMillis() + 3_600_000L
        PrayerCountdownNotification.show(context, "الفجر", "Fajr", target, true, "06:21")
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
            as NotificationManager
        val posted = shadowOf(manager)
            .getNotification(PrayerCountdownNotification.NOTIFICATION_ID)
        assertNotNull(posted)
        val root = posted.contentView.apply(context, null)
        val lantern = root.findViewById<View>(R.id.prayer_countdown_lantern)
        assertNotNull(lantern)
        assertEquals(
            "lantern must be GONE after admin turned it off",
            View.GONE, lantern.visibility
        )
        val big = posted.bigContentView.apply(context, null)
        assertEquals(
            View.GONE,
            big.findViewById<View>(R.id.prayer_countdown_lantern).visibility
        )
    }

    @Test
    fun notificationLantern_sitsOnPhysicalRight() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        for (layout in listOf(
            R.layout.notification_prayer_countdown,
            R.layout.notification_prayer_countdown_collapsed
        )) {
            val parser = context.resources.getLayout(layout)
            var gravity: String? = null
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && parser.name == "ImageView") {
                    for (i in 0 until parser.attributeCount) {
                        if (parser.getAttributeName(i) == "layout_gravity") {
                            gravity = parser.getAttributeValue(i)
                        }
                    }
                }
                event = parser.next()
            }
            assertNotNull("lantern gravity missing in $layout", gravity)
            // 0x05 = Gravity.RIGHT (physical), 0x30 = TOP. Compiled
            // layouts store gravity as an int; accept the raw form too.
            val gravityInt = gravity!!.removePrefix("0x")
                .toIntOrNull(if (gravity.startsWith("0x")) 16 else 10)
            assertTrue(
                "lantern must hang on the right side, gravity=$gravity",
                gravity.contains("right") ||
                    gravityInt?.let { it and 0x07 == 0x05 } == true
            )
        }
    }
}
