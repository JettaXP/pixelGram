package com.pixelgram.desktop.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

internal class ImmediatePress(private val target: MutableInteractionSource) : MutableInteractionSource by target {
    private fun pointerPress(event: Interaction) = when (event) {
        is PressInteraction.Press -> event.pressPosition.isSpecified
        is PressInteraction.Cancel -> event.press.pressPosition.isSpecified
        is PressInteraction.Release -> event.press.pressPosition.isSpecified
        else -> false
    }

    override suspend fun emit(interaction: Interaction) {
        if (!pointerPress(interaction)) target.emit(interaction)
    }

    override fun tryEmit(interaction: Interaction) = pointerPress(interaction) || target.tryEmit(interaction)

    fun track(modifier: Modifier, enabled: Boolean): Modifier = if (!enabled) modifier else modifier.pointerInput(this) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            var press: PressInteraction.Press? = null
            fun finish(release: Boolean) {
                val current = press ?: return
                target.tryEmit(if (release) PressInteraction.Release(current) else PressInteraction.Cancel(current))
                press = null
            }
            try {
                var point = down
                while (true) {
                    val inside = point.position.x >= 0 && point.position.x < size.width &&
                        point.position.y >= 0 && point.position.y < size.height
                    if (!inside) finish(false)
                    if (!point.pressed) {
                        finish(inside)
                        break
                    }
                    if (inside && press == null) {
                        press = PressInteraction.Press(point.position).also { target.tryEmit(it) }
                    }
                    awaitPointerEvent(PointerEventPass.Final)
                    if (point !== down && point.isConsumed) break
                    point = awaitPointerEvent(PointerEventPass.Initial).changes.singleOrNull { it.id == down.id } ?: break
                }
            } finally {
                finish(false)
            }
        }
    }
}

@Composable
internal fun rememberImmediatePress(source: MutableInteractionSource? = null) =
    remember(source) { ImmediatePress(source ?: MutableInteractionSource()) }
