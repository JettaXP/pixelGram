package com.pixelgram.desktop.core

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerSettingsTest {
    @Test fun playerOptionsRoundTripIndependently() {
        val settings = AppSettings.load(readOnly = true)
        settings.cookiePlay.reset()
        assertEquals(false, settings.cookiePlay.value)
        settings.cookiePlay.value = true
        settings.lyricsBlur.reset()
        settings.touchWizArtworks.reset()
        assertEquals(true, settings.lyricsBlur.value)
        assertEquals(true, settings.touchWizArtworks.value)
        settings.lyricsBlur.value = false
        val snapshot = settings.snapshot()
        settings.lyricsBlur.value = true
        settings.touchWizArtworks.value = false
        settings.cookiePlay.value = false
        settings.restore(snapshot)
        assertEquals(true, settings.cookiePlay.value)
        assertEquals(false, settings.lyricsBlur.value)
        assertEquals(true, settings.touchWizArtworks.value)
    }
}
