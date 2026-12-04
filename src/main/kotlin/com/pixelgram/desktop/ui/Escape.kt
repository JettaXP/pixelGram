package com.pixelgram.desktop.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

object EscapeStack {
    private val overlays = mutableListOf<() -> Boolean>()
    private val bases = mutableListOf<() -> Boolean>()

    fun dispatch(): Boolean = overlays.asReversed().any { it() } || bases.asReversed().any { it() }

    internal fun add(overlay: Boolean, handler: () -> Boolean) {
        (if (overlay) overlays else bases).add(handler)
    }

    internal fun remove(overlay: Boolean, handler: () -> Boolean) {
        (if (overlay) overlays else bases).remove(handler)
    }
}

@Composable
fun OnEscape(overlay: Boolean = false, handler: () -> Boolean) {
    val current by rememberUpdatedState(handler)
    DisposableEffect(overlay) {
        val entry = { current() }
        EscapeStack.add(overlay, entry)
        onDispose { EscapeStack.remove(overlay, entry) }
    }
}
