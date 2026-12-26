package com.pixelgram.desktop.core

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UpdaterTest {
    @Test fun windowsUpdatesPreserveArchitectureAndInstallType() {
        val files = listOf("arm64.msi", "portable-arm64.zip", "x64-portable.zip", "x64-setup.exe")
            .map { UpdateAsset("pixelGram-0.57.10-windows-$it", "", 0) }
        assertEquals(files[0], Updater.windowsAsset(files, portable = false, arm = true))
        assertEquals(files[1], Updater.windowsAsset(files, portable = true, arm = true))
        assertEquals(files[2], Updater.windowsAsset(files, portable = true, arm = false))
        assertEquals(files[3], Updater.windowsAsset(files, portable = false, arm = false))
        assertNull(Updater.windowsAsset(files.drop(2), portable = true, arm = true))
        assertNull(Updater.windowsAsset(files.take(2), portable = false, arm = false))
    }

    private val archive = UpdateAsset("pixelGram-0.57.8-linux-x86_64.tar.gz", "", 0)
    private val image = UpdateAsset("pixelGram-0.57.8-x86_64.AppImage", "", 0)
    private val pkg = UpdateAsset("pixelgram-0.57.8-1-x86_64.pkg.tar.zst", "", 0)
    private val assets = listOf(archive, image, pkg)

    @Test fun archUpdatesWaitForThePackageAndOfferPacman() {
        for (path in listOf("/opt/pixelgram/bin/pixelGram", "/usr/bin/pixelgram")) {
            assertNull(Updater.linuxAsset(listOf(archive, image), path, null))
            assertEquals(pkg, Updater.linuxAsset(assets, path, null))
        }
        val file = File("updates dir", pkg.name)
        assertEquals("sudo pacman -U '${file.absolutePath}'", Updater.manualStep(file))
    }

    @Test fun portableAndAppImageKeepTheirOwnFormats() {
        assertEquals(archive, Updater.linuxAsset(assets, "/home/user/pixelGram/bin/pixelGram", null))
        assertEquals(image, Updater.linuxAsset(assets, "/usr/bin/pixelgram", "/home/user/pixelGram.AppImage"))
    }
}
