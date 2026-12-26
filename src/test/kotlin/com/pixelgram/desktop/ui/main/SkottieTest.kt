package com.pixelgram.desktop.ui.main

import org.jetbrains.skia.skottie.Animation
import org.junit.Assert.assertEquals
import org.junit.Test

class SkottieTest {
    @Test fun stickerAnimationCanLoadAndSeek() {
        val json = """{"v":"5.7.4","fr":30,"ip":0,"op":60,"w":128,"h":128,"layers":[]}"""
        Animation.makeFromString(json).use { animation ->
            assertEquals(2f, animation.duration, 0.001f)
            assertEquals(30f, animation.fPS, 0.001f)
            animation.seekFrame(15f)
        }
    }
}
