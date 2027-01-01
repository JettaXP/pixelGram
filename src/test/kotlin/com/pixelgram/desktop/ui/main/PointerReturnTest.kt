@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.pixelgram.desktop.ui.main

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import com.pixelgram.desktop.telegram.ChatListKey
import com.pixelgram.desktop.ui.components.expressive.PressListItem
import com.pixelgram.desktop.ui.components.groupShapes
import com.pixelgram.desktop.ui.components.returnClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.dp
import com.pixelgram.desktop.ui.components.expressive.IconButton
import org.junit.Assert.assertEquals
import org.junit.Test

class PointerReturnTest {
    @Test fun monochromeMenuIconCutsOutTheInnerSymbol() {
        val image = com.pixelgram.desktop.ui.AppIcons.monochromeSizes().last()
        val pixels = image.getRGB(0, 0, image.width, image.height, null, 0, image.width)
        org.junit.Assert.assertTrue(pixels.any { it ushr 24 == 255 })
        org.junit.Assert.assertTrue(pixels.filter { it ushr 24 == 255 }.all { it and 0xFFFFFF == 0xFFFFFF })
        val center = image.width / 2
        org.junit.Assert.assertTrue((center / 2..center * 3 / 2).any { image.getRGB(it, center) ushr 24 == 0 })
    }

    @Test fun folderRailReturns() = verifyReturn { click ->
        FolderRailItem(FolderTab(ChatListKey.Main, "Chats"), false, click)
    }

    @Test fun menuRestoresPress() {
        val source = MutableInteractionSource()
        var pressed = false
        verifyReturn({ assertEquals(it, pressed) }) { click ->
            pressed = source.collectIsPressedAsState().value
            PressListItem(click, groupShapes(0, 1), Modifier.width(110.dp), interactionSource = source) {}
        }
    }

    @Test fun childDoesNotTriggerParent() {
        var parents = 0
        verifyReturn { click ->
            Box(Modifier.size(100.dp).returnClickable { parents++ }) {
                IconButton(onClick = click, modifier = Modifier.size(60.dp)) {}
            }
        }
        assertEquals(0, parents)
    }

    @Test fun releasingOnTheOriginalButtonOnlyClicksOnce() = verifyReturn { click ->
        IconButton(onClick = click, modifier = Modifier.size(60.dp)) {}
    }

    private fun verifyReturn(checkPress: (Boolean) -> Unit = {}, content: @Composable (() -> Unit) -> Unit) {
        var clicks = 0
        val scene = ImageComposeScene(240, 100) {
            MaterialTheme {
                Box {
                    content { clicks++ }
                }
            }
        }
        try {
            scene.render(0).close()
            val inside = Offset(30f, 30f)
            val outside = Offset(210f, 30f)
            var time = 0L
            fun frame(pressed: Boolean) {
                repeat(3) {
                    time += 16_000_000L
                    scene.render(time).close()
                }
                checkPress(pressed)
            }
            for (back in listOf(false, true)) {
                scene.sendPointerEvent(PointerEventType.Move, inside)
                scene.sendPointerEvent(PointerEventType.Press, inside, button = PointerButton.Primary)
                frame(true)
                scene.sendPointerEvent(PointerEventType.Move, outside)
                frame(false)
                if (back) scene.sendPointerEvent(PointerEventType.Move, inside)
                frame(back)
                assertEquals(0, clicks)
                scene.sendPointerEvent(PointerEventType.Release, if (back) inside else outside, button = PointerButton.Primary)
                frame(false)
                assertEquals(if (back) 1 else 0, clicks)
            }
            scene.sendPointerEvent(PointerEventType.Press, inside, button = PointerButton.Primary)
            scene.sendPointerEvent(PointerEventType.Release, inside, button = PointerButton.Primary)
            assertEquals(2, clicks)
        } finally {
            scene.close()
        }
    }
}
