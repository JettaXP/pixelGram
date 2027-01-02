package com.pixelgram.desktop.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.skia.ImageFilter
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder
import kotlin.math.*

internal object AndroidEffects {
    private fun load(name: String) = RuntimeEffect.makeForShader(
        requireNotNull(javaClass.getResource("/aosp/$name.sksl")).readText()
    )

    val ripple by lazy { load("ripple") }
    val stretch by lazy { load("stretch") }
}

internal fun RuntimeShaderBuilder.rippleUniforms(size: Size, touch: Offset, progress: Float, phase: Float) {
    val (w, h) = size
    uniform("in_origin", w / 2, h / 2)
    uniform("in_touch", touch.x, touch.y)
    uniform("in_progress", progress)
    uniform("in_maxRadius", hypot(w / 2, h / 2) * 2.3f)
    uniform("in_resolutionScale", 1f / w, 1f / h)
    uniform("in_noiseScale", 2.1f / w, 2.1f / h)
    uniform("in_color", 0f, 0f, 0f, 0f)
    uniform("in_sparkleColor", 1f, 1f, 1f, 141f / 255f)
    uniform("in_noisePhase", phase * .001f)
    uniform("in_turbulencePhase", phase)
    fun circle(i: Int, origin: Double, speed: Double, angle: Double, rotation: Double) {
        uniform("in_tCircle$i", (origin + phase * speed * cos(angle)).toFloat(), (origin + phase * speed * sin(angle)).toFloat())
        uniform("in_tRotation$i", cos(rotation).toFloat(), sin(rotation).toFloat())
    }
    val turn = phase * PI / 128
    circle(1, .75, .01, 1.5 * .55, turn + 1.7 * PI)
    circle(2, .30, -.0066, 1.5 * .45, -turn + 2 * PI)
    circle(3, 1.5, -.0066, 1.5 * .35, turn + 2.75 * PI)
}

@Composable
internal fun Modifier.androidSparkle(source: InteractionSource, clipped: Boolean = false): Modifier {
    var touch by remember(source) { mutableStateOf(Offset.Unspecified) }
    var elapsed by remember(source) { mutableFloatStateOf(0f) }
    var phase by remember(source) { mutableFloatStateOf(0f) }
    LaunchedEffect(source) {
        var job: Job? = null
        source.interactions.collect { event ->
            if (event !is PressInteraction.Press || !event.pressPosition.isSpecified) return@collect
            job?.cancel()
            job = launch {
                touch = event.pressPosition
                elapsed = 0f
                val start = withFrameNanos { it }
                phase = (start / 1_000_000L % 100000).toFloat()
                while (elapsed < 450f) elapsed = withFrameNanos { (it - start) / 1_000_000f }
                touch = Offset.Unspecified
            }
        }
    }
    return drawWithContent {
        if (!touch.isSpecified || elapsed <= 0f || size.isEmpty()) {
            drawContent()
        } else {
            val canvas = drawContext.canvas
            canvas.saveLayer(androidx.compose.ui.geometry.Rect(Offset.Zero, size), Paint())
            try {
                drawContent()
                RuntimeShaderBuilder(AndroidEffects.ripple).use { builder ->
                    builder.rippleUniforms(size, touch, .5f * FastOutSlowInEasing.transform(elapsed / 450f), phase + elapsed * 32f / 7000f)
                    builder.makeShader().use { shader ->
                        org.jetbrains.skia.Paint().use { paint ->
                            paint.shader = shader
                            if (!clipped) paint.blendMode = org.jetbrains.skia.BlendMode.SRC_ATOP
                            canvas.skiaCanvas.drawRect(org.jetbrains.skia.Rect.makeWH(size.width, size.height), paint)
                        }
                    }
                }
            } finally {
                canvas.restore()
            }
        }
    }
}

internal fun dampStretch(pull: Float): Float =
    sign(pull) * (.016f * abs(pull) + .016f * (1 - exp(-abs(pull) * E / .33))).toFloat()

internal fun RuntimeShaderBuilder.stretchUniforms(size: Size, x: Float, y: Float) {
    uniform("uInterpolationStrength", .7f)
    fun axis(name: String, dimension: String, extent: Float, distance: Float) {
        val stretched = extent / (1 + abs(distance))
        uniform("uStretchAffectedDist$name", extent)
        uniform("uDistanceStretched$name", stretched)
        uniform("uInverseDistanceStretched$name", 1f / extent)
        uniform("uDistDiff$name", stretched - extent)
        uniform("uOverscroll$name", distance)
        uniform("uScroll$name", 0f)
        uniform(dimension, extent)
    }
    axis("X", "viewportWidth", size.width, x)
    axis("Y", "viewportHeight", size.height, y)
}

internal class EdgeSpring {
    var distance by mutableFloatStateOf(0f)
    private var velocity = 0.0

    fun pull(delta: Float) {
        velocity = 0.0
        distance = (distance + delta).coerceIn(-1f, 1f)
    }

    fun step(dt: Double, extent: Float) {
        val position = distance * extent
        val decay = 24.657 * .98
        val frequency = 24.657 * sqrt(1 - .98 * .98)
        val sine = (decay * position + velocity) / frequency
        val scale = exp(-decay * dt)
        val c = cos(frequency * dt)
        val s = sin(frequency * dt)
        val next = if (abs(velocity) <= 200 && abs(position) < 8 && sign(velocity) == -sign(position.toDouble())) {
            velocity = sign(velocity) * 200
            position + velocity * dt
        } else {
            val value = scale * (position * c + sine * s)
            velocity = -decay * value + scale * frequency * (sine * c - position * s)
            value
        }
        distance = if (next * position <= 0 || (abs(velocity) < .01 && abs(next) < .001)) 0f else (next / extent).toFloat()
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
internal fun Modifier.androidStretch(state: ScrollableState, horizontal: Boolean, reverse: Boolean, precise: () -> Boolean): Modifier {
    val scope = rememberCoroutineScope()
    val edge = remember(state, horizontal, reverse) { EdgeSpring() }
    return pointerInput(edge) {
        var release: Job? = null
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Main)
                val change = event.changes.firstOrNull() ?: continue
                val delta = when {
                    event.type == PointerEventType.PanMove -> change.panOffset
                    event.type == PointerEventType.Scroll && precise() -> {
                        val units = (event.nativeEvent as? java.awt.event.MouseWheelEvent)?.scrollAmount ?: 1
                        change.scrollDelta * (-10.dp.toPx() * units)
                    }
                    else -> continue
                }
                val extent = (if (horizontal) size.width else size.height).toFloat()
                val distance = if (horizontal) delta.x else delta.y
                if (extent <= 0 || distance == 0f || !(state.canScrollForward || state.canScrollBackward)) continue
                if (horizontal && abs(delta.y) > abs(delta.x) || !horizontal && abs(delta.x) > abs(delta.y)) continue
                val forward = (distance < 0) != reverse
                if (if (forward) state.canScrollForward else state.canScrollBackward) continue
                release?.cancel()
                edge.pull(distance / extent)
                release = scope.launch {
                    delay(50)
                    var last = withFrameNanos { it }
                    while (edge.distance != 0f) {
                        val now = withFrameNanos { it }
                        edge.step((now - last) / 1e9, extent)
                        last = now
                    }
                }
            }
        }
    }
        .drawWithContent {
            val amount = dampStretch(edge.distance)
            if (amount == 0f || size.isEmpty()) drawContent()
            else drawStretch(if (horizontal) amount else 0f, if (horizontal) 0f else amount)
        }
}

internal fun ContentDrawScope.drawStretch(x: Float, y: Float) {
    RuntimeShaderBuilder(AndroidEffects.stretch).use { builder ->
        builder.stretchUniforms(size, x, y)
        ImageFilter.makeRuntimeShader(builder, "uContentTexture", null).use { filter ->
            org.jetbrains.skia.Paint().use { paint ->
                paint.imageFilter = filter
                val canvas = drawContext.canvas.skiaCanvas
                canvas.saveLayer(0f, 0f, size.width, size.height, paint)
                try {
                    drawContent()
                } finally {
                    canvas.restore()
                }
            }
        }
    }
}
