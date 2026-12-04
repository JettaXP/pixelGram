package com.pixelgram.desktop.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.math.sin
import kotlin.random.Random

private const val SnowPeriodMs = 24_000
private const val SnowPerPixels = 12_000f
private const val SnowMinCount = 48
private const val SnowMaxCount = 240
private const val Tau = (2 * Math.PI).toFloat()

private class Snowflake(
    val x: Float,
    val start: Float,
    val radiusPx: Float,
    val fall: Float,
    val drift: Float,
    val swayCycles: Float,
    val phase: Float,
    val alpha: Float,
)

private class SnowCache {
    var size: Size = Size.Zero
    var flakes: List<Snowflake> = emptyList()
}

@Composable
fun Snowfall(modifier: Modifier = Modifier) {
    val time by rememberInfiniteTransition(label = "Snowfall").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(SnowPeriodMs, easing = LinearEasing)),
        label = "SnowfallTime",
    )
    val cache = remember { SnowCache() }
    Canvas(modifier) {
        if (cache.size != size) {
            cache.size = size
            cache.flakes = createFlakes(size)
        }
        val flakes = cache.flakes
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return@Canvas
        flakes.forEach { flake ->
            val sway = sin(Tau * flake.swayCycles * time + flake.phase)
            val x = ((flake.x + flake.drift * sway) % 1f + 1f) % 1f * width
            val y = ((flake.start + flake.fall * time) % 1f + 1f) % 1f * height
            drawCircle(Color.White, radius = flake.radiusPx, center = Offset(x, y), alpha = flake.alpha)
        }
    }
}

private fun Density.createFlakes(size: Size): List<Snowflake> {
    val count = (size.width * size.height / SnowPerPixels).toInt().coerceIn(SnowMinCount, SnowMaxCount)
    return List(count) {
        val big = Random.nextFloat() < 0.3f
        val radius = if (big) Random.nextFloat() * 1.2f + 2.4f else Random.nextFloat() * 1f + 1.2f
        Snowflake(
            x = Random.nextFloat(),
            start = Random.nextFloat(),
            radiusPx = radius.dp.toPx(),
            fall = if (big) 2f else 1f,
            drift = Random.nextFloat() * 0.04f + 0.008f,
            swayCycles = if (Random.nextBoolean()) 1f else 2f,
            phase = Random.nextFloat() * Tau,
            alpha = if (big) Random.nextFloat() * 0.2f + 0.75f else Random.nextFloat() * 0.3f + 0.45f,
        )
    }
}
