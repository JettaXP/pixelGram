package com.pixelgram.desktop.ui.main

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import kotlin.math.abs
import kotlin.random.Random

@Composable
internal fun Modifier.playerSparkles(source: InteractionSource, color: Color): Modifier {
    val progress = remember(source) { Animatable(1f) }
    val origin = remember(source) { androidx.compose.runtime.mutableStateOf(Offset.Zero) }
    LaunchedEffect(source) {
        source.interactions.filterIsInstance<PressInteraction.Press>().collectLatest {
            origin.value = it.pressPosition
            progress.snapTo(0f)
            progress.animateTo(1f, tween(480, easing = LinearEasing))
        }
    }
    return drawWithContent {
        drawContent()
        val t = progress.value
        if (t >= 1f) return@drawWithContent
        val start = origin.value.takeIf { it.x.isFinite() && it.y.isFinite() } ?: center
        val reach = (center - start).getDistance() + size.minDimension * .65f
        val radius = reach * (1f - (1f - t) * (1f - t))
        val band = size.minDimension * .36f
        val random = Random((t * 18).toInt())
        repeat((size.width * size.height / (9f * density * density)).toInt().coerceIn(64, 900)) {
            val point = Offset(random.nextFloat() * size.width, random.nextFloat() * size.height)
            val intensity = 1f - abs((point - start).getDistance() - radius) / band
            if (intensity > 0f) drawCircle(color, .75.dp.toPx(), point, alpha = intensity * (1f - t) * .68f)
        }
    }
}
