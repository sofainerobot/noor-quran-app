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
 * Small lanterns raining gently over the whole app (سفيان 2026-12-22):
 * scattered everywhere, falling top to bottom without stopping, a
 * balanced count (28), background layer with no touch handling.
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

private val lanterns: List<Lantern> = (0 until 28).map { i ->
    // Deterministic pseudo-random spread, no allocation per frame.
    val r1 = ((i * 37 + 11) % 100) / 100f
    val r2 = ((i * 53 + 7) % 100) / 100f
    val r3 = ((i * 29 + 3) % 100) / 100f
    Lantern(
        xFraction = (i + r1 * 0.8f) / 28f,
        speed = 0.028f + r2 * 0.035f,          // full fall in ~16-36s
        sizeDp = 11f + r3 * 9f,                // small: 11-20dp
        phase = r1 * (2f * PI.toFloat()),
        swayDp = 6f + r2 * 10f,
        alpha = 0.35f + r3 * 0.45f,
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
            val h = w * 1.5f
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
    // Soft glow
    drawCircle(
        color = gold.copy(alpha = alpha * 0.16f),
        radius = w * 0.95f,
        center = Offset(cx, cy)
    )
    // String
    drawLine(
        color = deepGold.copy(alpha = alpha),
        start = Offset(cx, cy - h / 2f),
        end = Offset(cx, cy - h * 0.32f),
        strokeWidth = w * 0.05f
    )
    // Top cap
    val cap = Path().apply {
        moveTo(cx - w * 0.30f, cy - h * 0.22f)
        lineTo(cx + w * 0.30f, cy - h * 0.22f)
        lineTo(cx + w * 0.16f, cy - h * 0.36f)
        lineTo(cx - w * 0.16f, cy - h * 0.36f)
        close()
    }
    drawPath(cap, deepGold.copy(alpha = alpha))
    // Glowing body
    drawRoundRect(
        color = gold.copy(alpha = alpha),
        topLeft = Offset(cx - w / 2f, cy - h * 0.20f),
        size = Size(w, h * 0.52f),
        cornerRadius = CornerRadius(w * 0.28f, w * 0.28f)
    )
    drawRoundRect(
        color = Color(0xFFFFF3C4).copy(alpha = alpha),
        topLeft = Offset(cx - w * 0.30f, cy - h * 0.12f),
        size = Size(w * 0.60f, h * 0.36f),
        cornerRadius = CornerRadius(w * 0.20f, w * 0.20f)
    )
    // Frame ribs
    drawLine(
        deepGold.copy(alpha = alpha),
        Offset(cx, cy - h * 0.20f), Offset(cx, cy + h * 0.32f),
        strokeWidth = w * 0.045f
    )
    drawRoundRect(
        color = deepGold.copy(alpha = alpha),
        topLeft = Offset(cx - w / 2f, cy - h * 0.20f),
        size = Size(w, h * 0.52f),
        cornerRadius = CornerRadius(w * 0.28f, w * 0.28f),
        style = Stroke(width = w * 0.05f)
    )
    // Bottom + tassel
    val bottom = Path().apply {
        moveTo(cx - w * 0.28f, cy + h * 0.36f)
        lineTo(cx + w * 0.28f, cy + h * 0.36f)
        lineTo(cx + w * 0.12f, cy + h * 0.46f)
        lineTo(cx - w * 0.12f, cy + h * 0.46f)
        close()
    }
    drawPath(bottom, deepGold.copy(alpha = alpha))
    drawLine(
        deepGold.copy(alpha = alpha),
        Offset(cx, cy + h * 0.46f), Offset(cx, cy + h * 0.58f),
        strokeWidth = w * 0.06f
    )
}
