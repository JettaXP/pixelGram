package com.pixelgram.desktop.ui.main

import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.core.AudioPlayer
import com.pixelgram.desktop.ui.AppIcons
import com.pixelgram.desktop.ui.premium.transactionPeer
import com.pixelgram.desktop.ui.settings.selectManualColor
import it.tdlight.jni.TdApi
import org.junit.Assert.*
import org.junit.Test

class DesktopPolishTest {
    @Test fun launcherIconsHaveDistinctArtwork() {
        val images = listOf("Google", "Beatblock", "Terminal", "Glitch").map { name ->
            val image = requireNotNull(AppIcons.variantImage(name))
            assertNotSame(AppIcons.variantImage("missing"), image)
            image.getRGB(0, 0, image.width, image.height, null, 0, image.width).contentHashCode()
        }
        assertEquals(4, images.distinct().size)
    }

    @Test fun manualColorOverridesAutomaticSources() {
        val settings = AppSettings.load(readOnly = true)
        settings.wallpaperColors.value = true
        settings.systemAccent.value = true
        settings.cloudTheme.value = "test"
        settings.selectManualColor(0xff336699.toInt())
        assertFalse(settings.wallpaperColors.value)
        assertFalse(settings.systemAccent.value)
        assertEquals("", settings.cloudTheme.value)
        assertEquals(0xff336699.toInt(), settings.seedColor.value)
    }

    @Test fun holdAcceleratesInBothDirections() {
        val times = listOf(0L, 1999L, 2000L, 3999L, 4000L)
        assertEquals(listOf(-3, -3, -6, -6, -12), times.map { AudioPlayer.rateForHold(-1, it) })
        assertEquals(listOf(4, 4, 7, 7, 13), times.map { AudioPlayer.rateForHold(1, it) })
        assertEquals(0, AudioPlayer.rateForHold(0, 5000L))
    }

    @Test fun giftUsesRecipientAvatar() {
        val gift = TdApi.StarTransactionTypeGiftPurchase().apply { ownerId = TdApi.MessageSenderUser(123L) }
        assertSame(gift.ownerId, transactionPeer(gift))
    }
}
