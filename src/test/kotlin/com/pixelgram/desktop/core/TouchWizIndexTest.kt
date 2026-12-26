package com.pixelgram.desktop.core

import org.junit.Assert.assertEquals
import org.junit.Test

class TouchWizIndexTest {
    @Test fun followsAlbumTitleFilePriority() {
        assertEquals(6, touchWizIndex("Album", "Café", "Track.mp3"))
        assertEquals(4, touchWizIndex("  ", "Café", "Track.mp3"))
        assertEquals(6, touchWizIndex(null, "", "sample.m4a"))
        assertEquals(0, touchWizIndex(null, null, null))
    }

    @Test fun canonicalFormsAndPaddingMatch() {
        assertEquals(4, touchWizIndex(null, "\u0000 Cafe\u0301 ", "other.mp3"))
        assertEquals(0, touchWizIndex(null, "Братья", "sample.m4a"))
    }

    @Test fun playerAndGridResourcesMatch() {
        for (index in 1..8) {
            for ((variant, size) in mapOf("player" to 800, "play_grid" to 192)) {
                val name = "/touchwiz/music_${variant}_thumb_0$index.png"
                requireNotNull(javaClass.getResourceAsStream(name)).use {
                    val image = javax.imageio.ImageIO.read(it)
                    assertEquals(size, image.width)
                    assertEquals(size, image.height)
                }
            }
        }
    }
}
