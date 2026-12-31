package com.pixelgram.desktop.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AppearanceTest {
    @Test fun starsUseRussianPluralForms() {
        val original = I18n.settings
        try {
            I18n.settings = AppSettings.load(readOnly = true).apply { language.value = "ru" }
            assertEquals("100 звёзд", tr("100 Stars"))
            assertEquals("21 звезда", tr("21 Stars"))
            assertEquals("22 звезды", tr("22 Stars"))
            assertEquals("111 звёзд", tr("111 Stars"))
        } finally {
            I18n.settings = original
        }
    }

    @Test fun manualColorReplacesCloudTheme() {
        val settings = AppSettings.load(readOnly = true)
        settings.cloudTheme.value = "🌙"
        settings.cloudSeed.value = settings.seedColor.value
        settings.cloudLight.value = 123
        settings.cloudDark.value = 456
        val restored = AppSettings.load(readOnly = true)
        restored.restore(settings.snapshot())
        assertEquals("🌙", restored.activeTheme)
        assertEquals(123, restored.cloudLight.value)
        assertEquals(456, restored.cloudDark.value)
        restored.seedColor.value = restored.seedColor.value xor 1
        assertEquals("", restored.activeTheme)
    }
}
