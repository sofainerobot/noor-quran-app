package com.example.prayer

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Visible adhan diagnostics (2026-12-25): last scheduled/fired/played/error. */
object AdhanDiagnostics {
    private fun prefs(c: Context) = c.getSharedPreferences("adhan_prefs", Context.MODE_PRIVATE)
    private fun stamp() = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
    fun scheduled(c: Context, label: String, atMs: Long) {
        val at = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(atMs))
        prefs(c).edit().putString("diag_scheduled", "$label @ $at").apply()
    }
    fun fired(c: Context, label: String) =
        prefs(c).edit().putString("diag_fired", "$label ${stamp()}").apply()
    fun played(c: Context, label: String) =
        prefs(c).edit().putString("diag_played", "$label ${stamp()}").putString("diag_error", "").apply()
    fun error(c: Context, msg: String) =
        prefs(c).edit().putString("diag_error", "$msg ${stamp()}").apply()
    /** Raise the ALARM stream to max so a low alarm volume cannot silence it. */
    fun raiseAlarmVolume(c: Context) {
        runCatching {
            val am = c.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
            am.setStreamVolume(
                android.media.AudioManager.STREAM_ALARM,
                am.getStreamMaxVolume(android.media.AudioManager.STREAM_ALARM), 0
            )
        }
    }
    fun summary(c: Context, arabic: Boolean): String {
        val p = prefs(c)
        val s = p.getString("diag_scheduled", null)
        val f = p.getString("diag_fired", null)
        val pl = p.getString("diag_played", null)
        val e = p.getString("diag_error", null)?.takeIf { it.isNotBlank() }
        return if (arabic) {
            "آخر منبه مجدول: ${s ?: "—"}\nآخر منبه اشتغل: ${f ?: "لم يشتغل بعد"}\nآخر أذان سُمع: ${pl ?: "لم يُسمع بعد"}" +
                (e?.let { "\nآخر خطأ: $it" } ?: "")
        } else {
            "Last scheduled: ${s ?: "—"}\nLast fired: ${f ?: "never"}\nLast played: ${pl ?: "never"}" +
                (e?.let { "\nLast error: $it" } ?: "")
        }
    }
}
