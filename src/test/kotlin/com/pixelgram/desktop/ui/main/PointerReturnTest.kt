@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.pixelgram.desktop.ui.main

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

    @Test fun releasingOnTheOriginalButtonOnlyClicksOnce() {
        var clicks = 0
        val scene = ImageComposeScene(180, 80) {
            MaterialTheme {
                Box {
                    IconButton(onClick = { clicks++ }, modifier = Modifier.size(60.dp)) {}
                }
            }
        }
        try {
            scene.render(0).close()
            val inside = Offset(30f, 30f)
            val outside = Offset(140f, 30f)
            for (back in listOf(false, true)) {
                scene.sendPointerEvent(PointerEventType.Move, inside)
                scene.sendPointerEvent(PointerEventType.Press, inside, button = PointerButton.Primary)
                scene.sendPointerEvent(PointerEventType.Move, outside)
                if (back) scene.sendPointerEvent(PointerEventType.Move, inside)
                assertEquals(0, clicks)
                scene.sendPointerEvent(PointerEventType.Release, if (back) inside else outside, button = PointerButton.Primary)
                assertEquals(if (back) 1 else 0, clicks)
            }
        } finally {
            scene.close()
        }
    }
}
