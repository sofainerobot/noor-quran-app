package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.LayoutInflater
import android.view.View
import android.widget.Chronometer
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * Regression: RemoteViews layouts must only use supported classes
 * (a plain <View> once killed the whole notification) and the elapsed
 * pill must fit the full +HH:MM:SS without clipping.
 * Also renders collapsed + expanded previews for visual verification.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NotificationLayoutTest {

    private fun render(layout: Int, name: String, widthDp: Int = 360) {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val view = LayoutInflater.from(context).inflate(layout, null)
        view.findViewById<TextView>(R.id.prayer_countdown_meta).text =
            "الإثنين 12 رجب 1448  |  بغلية"
        view.findViewById<TextView>(R.id.prayer_countdown_title).text =
            "الصلاة القادمة: الفجر • 06:20"
        view.findViewById<TextView>(R.id.prayer_countdown_label).text = "الوقت المتبقي"
        view.findViewById<Chronometer>(R.id.prayer_countdown_time).text = "10:15:07"
        val elapsed = view.findViewById<Chronometer>(R.id.prayer_countdown_elapsed)
        elapsed.text = "+01:04:12"

        val density = context.resources.displayMetrics.density
        val width = (widthDp * density).toInt()
        view.measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        view.layout(0, 0, view.measuredWidth, view.measuredHeight)

        // Elapsed pill must be wide enough for the full +HH:MM:SS text.
        val textWidth = elapsed.paint.measureText("+01:04:12")
        val available = elapsed.measuredWidth - elapsed.paddingLeft - elapsed.paddingRight
        assertTrue(
            "elapsed pill clips text: available=$available text=$textWidth",
            available >= textWidth
        )

        val bitmap = Bitmap.createBitmap(
            view.measuredWidth, view.measuredHeight, Bitmap.Config.ARGB_8888
        )
        bitmap.eraseColor(android.graphics.Color.parseColor("#1C1C1E"))
        view.draw(Canvas(bitmap))
        val dir = File("screenshots-out").apply { mkdirs() }
        FileOutputStream(File(dir, "$name.png")).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    @Test fun collapsedLayout_inflatesAndElapsedNotClipped() {
        render(R.layout.notification_prayer_countdown_collapsed, "11-notification-collapsed")
    }

    @Test fun expandedLayout_inflatesAndElapsedNotClipped() {
        render(R.layout.notification_prayer_countdown, "12-notification-expanded")
    }

    @Test fun layouts_useOnlyRemoteViewsSupportedClasses() {
        val allowed = setOf(
            "LinearLayout", "RelativeLayout", "FrameLayout", "GridLayout",
            "TextView", "ImageView", "ImageButton", "Button",
            "Chronometer", "ProgressBar", "ViewFlipper", "ListView",
            "GridView", "StackView", "AdapterViewFlipper"
        )
        listOf(
            "notification_prayer_countdown.xml",
            "notification_prayer_countdown_collapsed.xml"
        ).forEach { file ->
            val xml = File("src/main/res/layout/$file").readText().replace(Regex("<!--[\\s\\S]*?-->"), "")
            val tags = Regex("""<([A-Za-z][A-Za-z0-9_.]*)[\s>]""")
                .findAll(xml).map { it.groupValues[1] }.toSet()
            assertTrue("$file has unsupported tags: ${tags - allowed}", (tags - allowed).isEmpty())
            assertEquals(false, tags.contains("View"))
        }
    }
}
