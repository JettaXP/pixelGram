package com.pixelgram.desktop.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isPrimaryPressed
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

    @Composable
    fun track(modifier: Modifier, enabled: Boolean, onClick: () -> Unit): Modifier = track(modifier, enabled, false, onClick)

    @Composable
    fun track(modifier: Modifier, enabled: Boolean, clipped: Boolean, onClick: () -> Unit): Modifier {
        if (!enabled) return modifier
        val click = androidx.compose.runtime.rememberUpdatedState(onClick)
        return modifier.androidSparkle(target, clipped).pointerInput(this) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val mouse = down.type == PointerType.Mouse
                if (mouse && !currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture
                var exited = false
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
                        if (!inside) {
                            exited = true
                            finish(false)
                        }
                        if (!point.pressed) {
                            finish(inside)
                            if (exited && inside && !point.isConsumed) {
                                awaitPointerEvent(PointerEventPass.Main)
                                if (!point.isConsumed) {
                                    point.consume()
                                    click.value()
                                }
                            }
                            break
                        }
                        if (inside && press == null) {
                            press = PressInteraction.Press(point.position).also { target.tryEmit(it) }
                        }
                        awaitPointerEvent(PointerEventPass.Final)
                        if (point !== down && point.isConsumed) break
                        point = awaitPointerEvent(PointerEventPass.Initial).changes.singleOrNull()?.takeIf { it.id == down.id } ?: break
                    }
                } finally {
                    finish(false)
                }
            }
        }
    }
}

@Composable
internal fun rememberImmediatePress(source: MutableInteractionSource? = null) =
    remember(source) { ImmediatePress(source ?: MutableInteractionSource()) }

internal fun Modifier.returnClickable(
    enabled: Boolean = true,
    source: MutableInteractionSource? = null,
    clipped: Boolean = false,
    onClick: () -> Unit,
): Modifier = composed {
    val feedback = rememberImmediatePress(source)
    feedback.track(this, enabled, clipped, onClick)
        .clickable(interactionSource = feedback, indication = androidx.compose.material3.ripple(), enabled = enabled, onClick = onClick)
}
