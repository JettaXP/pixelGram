package com.pixelgram.desktop.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.sin
import kotlin.random.Random

private const val SnowPerPixels = 12_000f
private const val SnowMinCount = 48
private const val SnowMaxCount = 240
private const val Tau = (2f * Math.PI).toFloat()

private class Snowflake(
    var xRatio: Float,
    var yPx: Float,
    val radiusPx: Float,
    val speedPxPerSec: Float,
    val swayAmplitudePx: Float,
    val swayFreqRadPerSec: Float,
    val phase: Float,
    val alpha: Float,
)

private class SnowState {
    var size: Size = Size.Zero
    val flakes = mutableListOf<Snowflake>()
    var ageSec: Float = 0f
}

@Composable
fun Snowfall(enabled: Boolean, modifier: Modifier = Modifier, background: Boolean = false) {
    val tint = if (background) androidx.compose.material3.MaterialTheme.colorScheme.onSurface else Color.White
    val density = LocalDensity.current
    val state = remember { SnowState() }
    var frameTick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(enabled) {
        if (enabled && state.size.width > 0f && state.size.height > 0f && state.flakes.isEmpty()) {
            populateFlakes(state, density.density, background)
        }
        var lastNanos = 0L
        while (enabled || state.flakes.isNotEmpty()) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) lastNanos = nanos
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                state.ageSec += dt

                val w = state.size.width
                val h = state.size.height
                if (w > 0f && h > 0f) {
                    val targetCount = (w * h / SnowPerPixels).toInt().coerceIn(SnowMinCount, SnowMaxCount)
                    if (enabled && state.flakes.size < targetCount) {
                        val missing = targetCount - state.flakes.size
                        repeat(missing) {
                            state.flakes += createTopFlake(h, density.density, stagger = true)
                        }
                    }

                    val marginPx = 32f * density.density
                    val iter = state.flakes.listIterator()
                    while (iter.hasNext()) {
                        val flake = iter.next()
                        flake.yPx += flake.speedPxPerSec * dt
                        if (flake.yPx - flake.radiusPx > h + marginPx) {
                            if (enabled) {
                                flake.xRatio = Random.nextFloat()
                                flake.yPx = -flake.radiusPx - Random.nextFloat() * 40f * density.density
                            } else {
                                iter.remove()
                            }
                        }
                    }
                }
                frameTick = nanos
            }
        }
    }

    if (!enabled && state.flakes.isEmpty()) return

    Canvas(modifier) {
        @Suppress("UNUSED_EXPRESSION")
        frameTick
        if (state.size != size) {
            state.size = size
            if (enabled && state.flakes.isEmpty() && size.width > 0f && size.height > 0f) {
                populateFlakes(state, density.density, background)
            }
        }
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return@Canvas
        val t = state.ageSec
        state.flakes.forEach { flake ->
            if (flake.yPx + flake.radiusPx < 0f || flake.yPx - flake.radiusPx > height) return@forEach
            val sway = sin(flake.swayFreqRadPerSec * t + flake.phase) * flake.swayAmplitudePx
            val x = ((flake.xRatio * width + sway) % width + width) % width
            drawCircle(
                color = tint,
                radius = flake.radiusPx,
                center = Offset(x, flake.yPx),
                alpha = flake.alpha,
            )
        }
    }
}

private fun populateFlakes(state: SnowState, density: Float, background: Boolean) {
    val w = state.size.width
    val h = state.size.height
    if (w <= 0f || h <= 0f) return
    val count = (w * h / SnowPerPixels).toInt().coerceIn(SnowMinCount, SnowMaxCount)
    repeat(count) {
        state.flakes += createTopFlake(h, density, stagger = !background).apply {
            if (background) yPx = Random.nextFloat() * h
        }
    }
}

private fun createTopFlake(heightPx: Float, density: Float, stagger: Boolean): Snowflake {
    val big = Random.nextFloat() < 0.3f
    val radiusDp = if (big) Random.nextFloat() * 1.2f + 2.4f else Random.nextFloat() * 1f + 1.2f
    val radiusPx = radiusDp * density
    val speedDp = if (big) Random.nextFloat() * 40f + 80f else Random.nextFloat() * 32f + 48f
    val yStart = if (stagger) -radiusPx - Random.nextFloat() * heightPx else -radiusPx
    return Snowflake(
        xRatio = Random.nextFloat(),
        yPx = yStart,
        radiusPx = radiusPx,
        speedPxPerSec = speedDp * density,
        swayAmplitudePx = (Random.nextFloat() * 18f + 8f) * density,
        swayFreqRadPerSec = Random.nextFloat() * 1.1f + 0.6f,
        phase = Random.nextFloat() * Tau,
        alpha = if (big) Random.nextFloat() * 0.2f + 0.75f else Random.nextFloat() * 0.3f + 0.45f,
    )
}
