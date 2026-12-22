package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import kotlin.math.PI
import kotlin.math.sin

/**
 * Small lanterns raining gently BEHIND the app content (سفيان
 * 2026-12-22): scattered everywhere, falling top to bottom without
 * stopping, a balanced count (22), subtle alpha so reading is never
 * disturbed, background layer with no touch handling.
 * Lightweight: one Canvas, deterministic lanterns, frame clock only
 * while the app is resumed (paused off-screen / in background).
 */
private data class Lantern(
    val xFraction: Float,
    val speed: Float,      // fraction of height per second
    val sizeDp: Float,
    val phase: Float,
    val swayDp: Float,
    val alpha: Float,
    val startFraction: Float
)

private val lanterns: List<Lantern> = (0 until 22).map { i ->
    // Deterministic pseudo-random spread, no allocation per frame.
    val r1 = ((i * 37 + 11) % 100) / 100f
    val r2 = ((i * 53 + 7) % 100) / 100f
    val r3 = ((i * 29 + 3) % 100) / 100f
    Lantern(
        xFraction = (i + r1 * 0.8f) / 22f,
        speed = 0.020f + r2 * 0.025f,          // slow fall, ~22-50s
        sizeDp = 15f + r3 * 8f,                // small but readable: 15-23dp
        phase = r1 * (2f * PI.toFloat()),
        swayDp = 6f + r2 * 10f,
        alpha = 0.30f + r3 * 0.25f,  // subtle, behind content
        startFraction = r2
    )
}

@Composable
fun LanternRain(modifier: Modifier = Modifier) {
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val resumed = lifecycleState.isAtLeast(Lifecycle.State.RESUMED)
    var elapsedMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(resumed) {
        if (!resumed) return@LaunchedEffect
        var last = -1L
        while (true) {
            withFrameMillis { frame ->
                if (last >= 0L) elapsedMs += (frame - last).coerceAtMost(50L)
                last = frame
            }
        }
    }

    val gold = Color(0xFFF3D38A)
    val deepGold = Color(0xFFC9A44C)
    Canvas(modifier = modifier.fillMaxSize().testTag("lantern_rain")) {
        val t = elapsedMs / 1000f
        for (lantern in lanterns) {
            val fall = (lantern.startFraction + t * lantern.speed) % 1.15f - 0.075f
            val sway = sin(t * 0.9f + lantern.phase) * lantern.swayDp * density
            val cx = lantern.xFraction * size.width + sway
            val cy = fall * size.height
            val w = lantern.sizeDp * density
            val h = w * 1.6f
            val tilt = sin(t * 0.9f + lantern.phase) * 9f
            rotate(degrees = tilt, pivot = Offset(cx, cy - h / 2f)) {
                drawLantern(cx, cy, w, h, gold, deepGold, lantern.alpha)
            }
        }
    }
}

private fun DrawScope.drawLantern(
    cx: Float, cy: Float, w: Float, h: Float,
    gold: Color, deepGold: Color, alpha: Float
) {
    // Real fanous proportions (mirrors ic_lantern.xml): chain + ring,
    // domed cap, tapered glass body with ribs and a flame, base and a
    // small crescent finial. Coordinates in a 40x64 box scaled to w/h.
    val u = w / 40f
    val v = h / 64f
    fun x(px: Float) = cx + (px - 20f) * u
    fun y(py: Float) = cy + (py - 32f) * v
    val dark = Color(0xFF8A6D1F).copy(alpha = alpha)
    val brass = deepGold.copy(alpha = alpha)
    // Soft glow
    drawCircle(
        color = gold.copy(alpha = alpha * 0.14f),
        radius = w * 0.85f,
        center = Offset(cx, y(38f))
    )
    // Chain links + ring
    drawLine(brass, Offset(x(20f), y(0f)), Offset(x(20f), y(3f)), strokeWidth = 1.6f * u)
    drawCircle(brass, radius = 2.2f * u, center = Offset(x(20f), y(4.2f)),
        style = Stroke(width = 1.3f * u))
    drawLine(brass, Offset(x(20f), y(5.5f)), Offset(x(20f), y(8.5f)), strokeWidth = 1.6f * u)
    drawCircle(Color(0xFFE8C476).copy(alpha = alpha), radius = 3.4f * u,
        center = Offset(x(20f), y(11f)), style = Stroke(width = 1.7f * u))
    drawLine(brass, Offset(x(20f), y(13.5f)), Offset(x(20f), y(16f)), strokeWidth = 1.8f * u)
    // Domed cap
    val cap = Path().apply {
        moveTo(x(8f), y(24f))
        quadraticBezierTo(x(9f), y(15.5f), x(20f), y(15.5f))
        quadraticBezierTo(x(31f), y(15.5f), x(32f), y(24f))
        close()
    }
    drawPath(cap, brass)
    drawRect(dark, Offset(x(6.5f), y(24f)), Size(27f * u, 3f * v))
    // Glass body
    val body = Path().apply {
        moveTo(x(9f), y(27f)); lineTo(x(31f), y(27f))
        lineTo(x(27.5f), y(46f))
        quadraticBezierTo(x(27f), y(49f), x(24f), y(49f))
        lineTo(x(16f), y(49f))
        quadraticBezierTo(x(13f), y(49f), x(12.5f), y(46f))
        close()
    }
    drawPath(body, Color(0xFFFFE9A8).copy(alpha = alpha))
    val inner = Path().apply {
        moveTo(x(13.5f), y(30f)); lineTo(x(26.5f), y(30f))
        lineTo(x(24.5f), y(44f))
        quadraticBezierTo(x(24.2f), y(46.5f), x(22f), y(46.5f))
        lineTo(x(18f), y(46.5f))
        quadraticBezierTo(x(15.8f), y(46.5f), x(15.5f), y(44f))
        close()
    }
    drawPath(inner, Color(0xFFFFF6D8).copy(alpha = alpha))
    // Flame
    val flame = Path().apply {
        moveTo(x(20f), y(32.5f))
        quadraticBezierTo(x(23.2f), y(37f), x(22.4f), y(40.5f))
        quadraticBezierTo(x(21.8f), y(43.5f), x(20f), y(43.5f))
        quadraticBezierTo(x(18.2f), y(43.5f), x(17.6f), y(40.5f))
        quadraticBezierTo(x(16.8f), y(37f), x(20f), y(32.5f))
        close()
    }
    drawPath(flame, Color(0xFFF59E0B).copy(alpha = alpha))
    // Ribs + outline
    val rib = Color(0xFFB8860B).copy(alpha = alpha)
    drawLine(rib, Offset(x(15.3f), y(27f)), Offset(x(16.4f), y(49f)), strokeWidth = 1.2f * u)
    drawLine(rib, Offset(x(24.7f), y(27f)), Offset(x(23.6f), y(49f)), strokeWidth = 1.2f * u)
    drawLine(rib, Offset(x(20f), y(27f)), Offset(x(20f), y(49f)), strokeWidth = 1.2f * u)
    drawLine(rib, Offset(x(10.2f), y(35.5f)), Offset(x(29.8f), y(35.5f)), strokeWidth = 1.0f * u)
    drawLine(rib, Offset(x(11.4f), y(43f)), Offset(x(28.6f), y(43f)), strokeWidth = 1.0f * u)
    drawPath(body, dark, style = Stroke(width = 1.8f * u))
    // Base + crescent finial
    val base = Path().apply {
        moveTo(x(12f), y(49f)); lineTo(x(28f), y(49f))
        lineTo(x(30f), y(53f)); lineTo(x(10f), y(53f)); close()
    }
    drawPath(base, brass)
    val foot = Path().apply {
        moveTo(x(15f), y(53f)); lineTo(x(25f), y(53f))
        lineTo(x(23f), y(56.5f)); lineTo(x(17f), y(56.5f)); close()
    }
    drawPath(foot, dark)
    drawLine(brass, Offset(x(20f), y(56.5f)), Offset(x(20f), y(58.5f)), strokeWidth = 1.4f * u)
    val crescent = Path().apply {
        moveTo(x(23.2f), y(58.6f))
        arcTo(
            rect = androidx.compose.ui.geometry.Rect(
                x(16.6f), y(57.6f), x(23.4f), y(64.4f)
            ),
            startAngleDegrees = -55f, sweepAngleDegrees = 290f, forceMoveTo = false
        )
        quadraticBezierTo(x(19.5f), y(61f), x(23.2f), y(58.6f))
        close()
    }
    drawPath(crescent, Color(0xFFE8C476).copy(alpha = alpha))
}
