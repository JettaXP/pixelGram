package com.pixelgram.desktop.core

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UpdaterTest {
    @Test fun webFallbackWaitsForPublishedPackages() {
        val prefix = "/JettaXP/pixelGram/releases/download/v0.57.15/"
        val name = "pixelGram-0.57.15-windows-x64-setup.exe"
        val page = """
            <a href="$prefix$name"></a>
            <a href="/JettaXP/pixelGram/releases/download/v0.57.14/old.msi"></a>
            <a href="${prefix}../bad.msi"></a>
        """
        val files = Updater.publishedAssets("0.57.15", page)
        assertEquals(listOf(name), files.map { it.name })
        assertEquals("https://github.com$prefix$name", files.single().url)
        assertNull(Updater.windowsAsset(files, portable = false, arm = true))
    }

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
