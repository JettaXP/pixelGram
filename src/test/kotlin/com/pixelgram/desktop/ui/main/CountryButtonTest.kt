@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.pixelgram.desktop.ui.main

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEventType
import com.pixelgram.desktop.ui.auth.CountryButton
import org.junit.Assert.*
import org.junit.Test

class CountryButtonTest {
    @Test fun consecutivePressesRenderFeedback() {
        var closePicker: (() -> Unit)? = null
        val scene = ImageComposeScene(320, 80) {
            MaterialTheme {
                CountryButton("Country", true) { dismiss ->
                    androidx.compose.runtime.DisposableEffect(Unit) {
                        closePicker = dismiss
                        onDispose { closePicker = null }
                    }
                }
            }
        }
        var time = 0L
        fun frame(): Int {
            time += 16_000_000L
            return scene.render(time).use { image ->
                image.encodeToData()!!.use { it.bytes.contentHashCode() }
            }
        }
        try {
            frame()
            val point = Offset(160f, 20f)
            scene.sendPointerEvent(PointerEventType.Move, point)
            repeat(3) {
                repeat(45) { frame() }
                val resting = frame()
                scene.sendPointerEvent(PointerEventType.Press, point, button = PointerButton.Primary)
                repeat(2) { frame() }
                val start = frame()
                repeat(4) { frame() }
                assertNotEquals(start, frame())
                assertNotEquals(resting, frame())
                scene.sendPointerEvent(PointerEventType.Release, point, button = PointerButton.Primary)
                frame()
                repeat(5) { frame() }
                assertNotNull(closePicker)
                closePicker!!.invoke()
                repeat(5) { frame() }
                assertNull(closePicker)
            }
        } finally { scene.close() }
    }
}
