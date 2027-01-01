package com.pixelgram.desktop.ui.components

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.PointerEventPass
import com.pixelgram.desktop.ui.main.isTouchDrag
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.addOutline
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.withFrameNanos

private class WheelGlide {
    var preciseUntil = 0L
    var remaining = 0f
    fun stop() {
        job?.cancel()
        remaining = 0f
    }
    var job: Job? = null
}

fun Modifier.smoothWheel(state: ScrollableState, reverse: Boolean = false, horizontal: Boolean = false): Modifier = composed {
    val scope = rememberCoroutineScope()
    val step = with(LocalDensity.current) { WheelStep.toPx() }
    val glide = remember(state) { WheelGlide() }
    val stretch = remember(state) { androidx.compose.animation.core.Animatable(0f) }
    val settle = remember(state) { arrayOfNulls<Job>(1) }
    clipToBounds().graphicsLayer {
        val amount = stretch.value
        val pivot = if (amount > 0f) 1f else 0f
        transformOrigin = if (horizontal) androidx.compose.ui.graphics.TransformOrigin(pivot, .5f)
            else androidx.compose.ui.graphics.TransformOrigin(.5f, pivot)
        if (horizontal) scaleX = 1f + abs(amount) else scaleY = 1f + abs(amount)
    }.pointerInput(state, reverse, horizontal) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            glide.stop()
            if (!currentEvent.isTouchDrag(down)) return@awaitEachGesture
            glide.job?.cancel()
            glide.remaining = 0f
            var previous = down.position
            var dragging = false
            while (true) {
                val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed || change.isConsumed) break
                if (!dragging) {
                    val motion = change.position - down.position
                    if (motion.getDistance() < viewConfiguration.touchSlop) continue
                    if ((abs(motion.x) > abs(motion.y)) != horizontal) break
                    dragging = true
                }
                val delta = change.position - previous
                previous = change.position
                val distance = if (horizontal) delta.x else delta.y
                state.dispatchRawDelta(distance * if (reverse) 1f else -1f)
                change.consume()
            }
        }
    }.pointerInput(state, reverse, horizontal, step) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.type != PointerEventType.Scroll) continue
                val change = event.changes.firstOrNull() ?: continue
                if (change.isConsumed) continue
                val delta = change.scrollDelta
                if (delta.x != 0f || abs(delta.y - kotlin.math.round(delta.y)) >= NotchTolerance) {
                    glide.preciseUntil = change.uptimeMillis + 180
                    glide.stop()
                }
                if (change.uptimeMillis < glide.preciseUntil) {
                    val motion = if (horizontal) delta.x else delta.y
                    val direction = if (reverse) -motion else motion
                    val edge = if (direction > 0f) !state.canScrollForward else !state.canScrollBackward
                    if (edge && motion != 0f && (state.canScrollForward || state.canScrollBackward)) {
                        settle[0]?.cancel()
                        settle[0] = scope.launch {
                            val extent = if (horizontal) size.width else size.height
                            val pull = motion * step / extent.coerceAtLeast(1)
                            val resistance = 1f - abs(stretch.value) / .08f
                            stretch.snapTo((stretch.value + pull * .35f * resistance).coerceIn(-.08f, .08f))
                            kotlinx.coroutines.delay(55)
                            stretch.animateTo(0f, androidx.compose.animation.core.spring(dampingRatio = 1f, stiffness = 220f))
                        }
                    }
                    continue
                }
                if (delta.y == 0f || abs(delta.x) > abs(delta.y)) continue
                if (horizontal && !(if (delta.y > 0) state.canScrollForward else state.canScrollBackward)) continue
                val sign = if (reverse) -1f else 1f
                val notch = abs(delta.y - kotlin.math.round(delta.y)) < NotchTolerance && abs(delta.y) >= 1f
                if (!notch) continue
                change.consume()
                val impulse = delta.y * step * sign
                val continuing = glide.remaining * impulse > 0f
                val distance = impulse + if (continuing) glide.remaining else 0f
                glide.job?.cancel()
                glide.remaining = distance
                glide.job = scope.launch {
                    val curve = CubicBezierEasing(0.25f, if (continuing) 0.6f else 0f, 0f, 1f)
                    val duration = (abs(distance) * 1.5f).coerceIn(200f, 500f)
                    val start = withFrameNanos { it }
                    while (abs(glide.remaining) >= MinPiece) {
                        val elapsed = (withFrameNanos { it } - start) / 1_000_000f
                        val left = distance * (1f - curve.transform((elapsed / duration).coerceIn(0f, 1f)))
                        val piece = glide.remaining - left
                        glide.remaining = left
                        if (abs(state.dispatchRawDelta(piece)) < abs(piece) * 0.5f) glide.remaining = 0f
                    }
                    if (glide.remaining != 0f) state.dispatchRawDelta(glide.remaining)
                    glide.remaining = 0f
                }
            }
        }
    }
}

internal fun Modifier.settingsScroll(state: ScrollState): Modifier = smoothWheel(state).verticalScroll(state)

object SmoothWheelScope {
    fun Modifier.glide(state: ScrollableState, reverse: Boolean = false): Modifier = smoothWheel(state, reverse)
}

private val WheelStep = 72.dp
private const val MinPiece = 0.5f
private const val NotchTolerance = 0.001f

fun Modifier.smoothClip(shape: androidx.compose.ui.graphics.Shape): Modifier = this
    .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val outside = androidx.compose.ui.graphics.Path().apply {
            addRect(androidx.compose.ui.geometry.Rect(-1f, -1f, size.width + 1f, size.height + 1f))
            addOutline(shape.createOutline(size, layoutDirection, this@drawWithContent))
            fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
        }
        drawPath(outside, androidx.compose.ui.graphics.Color.Black, blendMode = androidx.compose.ui.graphics.BlendMode.DstOut)
    }
