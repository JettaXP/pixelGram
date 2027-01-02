@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.pixelgram.desktop.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.jetbrains.skia.RuntimeShaderBuilder
import org.junit.Assert.*
import org.junit.Test

class AndroidEffectsTest {
    @Test fun repeatedSparklesOverAnAlreadyPaintedBackground() {
        val source = MutableInteractionSource()
        val scene = ImageComposeScene(100, 100) {
            Box(Modifier.size(100.dp).background(Color.Black).androidSparkle(source, clipped = true))
        }
        var time = 0L
        fun frame() = scene.render(time).use { image ->
            time += 16_000_000L
            image.encodeToData()!!.use { it.bytes.contentHashCode() }
        }
        try {
            val idle = frame()
            repeat(2) {
                val press = PressInteraction.Press(Offset(50f, 50f))
                source.tryEmit(press)
                source.tryEmit(PressInteraction.Release(press))
                assertTrue(List(16) { frame() }.any { it != idle })
                repeat(20) { frame() }
                assertEquals(idle, frame())
            }
        } finally {
            scene.close()
        }
    }

    @Test fun shaderBindings() {
        RuntimeShaderBuilder(AndroidEffects.ripple).use {
            it.rippleUniforms(Size(200f, 90f), Offset(20f, 20f), .2f, 345f)
            it.makeShader().close()
        }
    }

    @Test fun springReturnsWithoutOvershooting() {
        for (direction in listOf(-1f, 1f)) {
            val edge = EdgeSpring()
            edge.pull(direction)
            assertEquals(.03199f, dampStretch(edge.distance) * direction, .0001f)
            repeat(60) {
                val previous = edge.distance * direction
                edge.step(.016, 800f)
                assertTrue(edge.distance * direction in 0f..previous)
            }
            assertEquals(0f, edge.distance)
        }
    }

    @Test fun preciseScrollAtTopStretchesThenReturns() {
        val state = ScrollState(0)
        val scene = ImageComposeScene(120, 400) {
            Box(Modifier.size(120.dp, 400.dp).smoothWheel(state).verticalScroll(state)) {
                Box(Modifier.size(120.dp, 800.dp).background(Color.Black)) {
                    Box(Modifier.size(100.dp, 160.dp).background(Color.White))
                }
            }
        }
        try {
            fun render(ms: Long) = scene.render(ms * 1_000_000L).use { it.encodeToData()!!.use { data -> data.bytes.toList() } }
            val original = render(0)
            assertTrue(state.canScrollForward)
            val point = Offset(70f, 230f)
            scene.sendPointerEvent(PointerEventType.Move, point)
            repeat(6) {
                scene.sendPointerEvent(PointerEventType.Scroll, point, scrollDelta = Offset(0f, -1.5f))
                render(it * 16L)
            }
            assertEquals(0, state.value)
            assertNotEquals(original, render(96))
            Thread.sleep(100)
            repeat(60) { render(112L + it * 16) }
            assertEquals(original, render(1100))
        } finally {
            scene.close()
        }
    }

    @Test fun stretchMovesContentAtTheEdge() {
        fun render(amount: Float): List<Byte> {
            val scene = ImageComposeScene(120, 400) {
                Box(Modifier.drawWithContent { drawStretch(0f, amount) }.size(120.dp, 400.dp).background(Color.Black)) {
                    Box(Modifier.size(100.dp, 160.dp).background(Color.White))
                }
            }
            try {
                return scene.render(0).use { it.encodeToData()!!.use { data -> data.bytes.toList() } }
            } finally {
                scene.close()
            }
        }
        assertNotEquals(render(.03f), render(-.03f))
    }
}
