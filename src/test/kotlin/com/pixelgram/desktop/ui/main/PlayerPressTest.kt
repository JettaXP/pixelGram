@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.pixelgram.desktop.ui.main

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Density
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEventType
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO

class PlayerPressTest {
    @Test fun retinaControlsMatchThePhoneDimensions() {
        val scene = ImageComposeScene(400, 158, density = Density(2f)) {
            MaterialTheme {
                androidx.compose.material3.Surface {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        MorphControls(true, {}, {}, {}, scale = .82f, gap = 8.dp, iconSize = 28.dp,
                            playIcon = 34.dp, wide = true, cookie = true, ring = 1f, fraction = .75f)
                    }
                }
            }
        }
        var time = 0L
        fun frame(name: String, frames: Int) {
            repeat(frames) {
                scene.render(time).close()
                time += 16_000_000L
            }
            val bytes = scene.render(time).use { it.encodeToData()!!.use { data -> data.bytes } }
            System.getProperty("player.screens")?.let { java.io.File(it, "$name.png").writeBytes(bytes) }
            val bitmap = ImageIO.read(ByteArrayInputStream(bytes))
            val bg = bitmap.getRGB(0, 0)
            val left = (200 downTo 0).first { bitmap.getRGB(it, 79) == bg } + 1
            val right = (200..399).first { bitmap.getRGB(it, 79) == bg } - 1
            val width = right - left + 1
            if (name.endsWith("held")) {
                val expected = if (name.startsWith("side")) 100 else 159
                assertTrue("$name width=$width", kotlin.math.abs(width - expected) <= 3)
            }
        }
        try {
            frame("retina", 150)
            for ((label, x) in listOf("side" to 48f, "middle" to 200f)) {
                val at = Offset(x, 79f)
                scene.sendPointerEvent(PointerEventType.Move, at)
                scene.sendPointerEvent(PointerEventType.Press, at, button = PointerButton.Primary)
                frame("$label-early", 4)
                frame("$label-mid", 4)
                frame("$label-held", 32)
                scene.sendPointerEvent(PointerEventType.Release, at, button = PointerButton.Primary)
                frame("$label-released", 150)
            }
        } finally {
            scene.close()
        }
    }

    @Test fun secondaryClickOnRingDoesNotSeek() {
        var seeks = 0
        val scene = ImageComposeScene(40, 40) {
            OrbitSeek(Modifier.fillMaxSize(), .2f, { seeks++ }, true) {}
        }
        try {
            scene.render(0).close()
            val point = Offset(38f, 20f)
            for (button in listOf(PointerButton.Secondary, PointerButton.Primary)) {
                scene.sendPointerEvent(PointerEventType.Press, point, button = button)
                scene.sendPointerEvent(PointerEventType.Release, point, button = button)
                org.junit.Assert.assertEquals(if (button == PointerButton.Primary) 1 else 0, seeks)
            }
        } finally {
            scene.close()
        }
    }


    @Test fun playerRowsContrastWithTheDialog() {
        val settings = com.pixelgram.desktop.core.AppSettings.load(readOnly = true)
        val scene = ImageComposeScene(352, 390) {
            MaterialTheme(colorScheme = androidx.compose.material3.darkColorScheme()) {
                androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    com.pixelgram.desktop.ui.settings.PlayerSettings(settings)
                }
            }
        }
        try {
            val bytes = scene.render(0L).use { image -> image.encodeToData()!!.use { it.bytes } }
            System.getProperty("player.screens")?.let { java.io.File(it, "segments.png").writeBytes(bytes) }
            val bitmap = ImageIO.read(ByteArrayInputStream(bytes))
            val background = bitmap.getRGB(0, 0)
            val rows = (1 until bitmap.height).count { y ->
                bitmap.getRGB(6, y - 1) == background && bitmap.getRGB(6, y) != background && bitmap.getRGB(6, y) ushr 24 != 0
            }
            org.junit.Assert.assertEquals(3, rows)
        } finally {
            scene.close()
        }
    }

    @Test fun eitherSideSqueezesTheCenterAndReleasesIt() {
        var ring by androidx.compose.runtime.mutableFloatStateOf(0f)
        val scene = ImageComposeScene(240, 180) {
            MaterialTheme {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
                    PlayerTimeline(ring == 1f, 35f, 143f, true) {}
                    MorphControls(true, {}, {}, {}, scale = 1f, gap = androidx.compose.ui.unit.Dp(8f), cookie = true, ring = ring, fraction = 35f / 143f)
                }
            }
        }
        var time = 0L
        fun frame(name: String, count: Int = 38): Int {
            repeat(count) {
                scene.render(time).close()
                time += 16_000_000L
            }
            val bytes = scene.render(time).use { image -> image.encodeToData()!!.use { it.bytes } }
            System.getProperty("player.screens")?.let { java.io.File(it, "$name.png").writeBytes(bytes) }
            val bitmap = ImageIO.read(ByteArrayInputStream(bytes))
            fun alpha(x: Int, y: Int) = bitmap.getRGB(x, y + 84) ushr 24
            val left = (120 downTo 0).first { alpha(it, 48) < 160 } + 1
            val right = (120..239).first { alpha(it, 48) < 160 } - 1
            if ("held-" in name) {
                val center = (left + right) / 2
                assertTrue(name, alpha(left, 40) > 140 && alpha(left, 55) > 140)
                val hasBar = (0..83).any { y -> bitmap.getRGB(15, y) ushr 24 > 0 }
                assertTrue(name, hasBar == (ring == 0f))
                if (ring == 1f) {
                    assertTrue(name, alpha(center + 7, 3) > 160 && alpha(center + 7, 7) < 30)
                    assertTrue(name, alpha(center - 9, 3) in 30..150)
                } else assertTrue(name, alpha(center, 4) > 160)
            }
            return right - left
        }
        try {
            for (mode in listOf("playing", "queue")) {
                ring = if (mode == "queue") 1f else 0f
                val normal = frame(mode)
                val centerPoint = Offset(120f, 132f)
                scene.sendPointerEvent(PointerEventType.Move, centerPoint)
                scene.sendPointerEvent(PointerEventType.Press, centerPoint, button = PointerButton.Primary)
                frame("$mode-center-start", 4)
                frame("$mode-center-mid", 4)
                val expanded = frame("$mode-center")
                assertTrue("$mode normal=$normal expanded=$expanded", expanded > normal + 10)
                scene.sendPointerEvent(PointerEventType.Release, centerPoint, button = PointerButton.Primary)
                frame("$mode-center-released")
                for (x in listOf(32f, 208f)) {
                    val point = Offset(x, 132f)
                    scene.sendPointerEvent(PointerEventType.Move, point)
                    scene.sendPointerEvent(PointerEventType.Press, point, button = PointerButton.Primary)
                    frame("ripple", 6)
                    val held = frame("$mode-held-${x.toInt()}")
                    scene.sendPointerEvent(PointerEventType.Release, point, button = PointerButton.Primary)
                    val released = frame("released")
                    assertTrue("normal=$normal held=$held released=$released", held < minOf(normal, released) - 3)
                }
            }
        } finally {
            scene.close()
        }
    }
}
