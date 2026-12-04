package com.pixelgram.desktop.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.pixelgram.desktop.core.AppPaths
import com.pixelgram.desktop.ui.theme.LocalAppSettings
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

class AppIconVariant(val name: String, val resource: String?)

object AppIcons {
    val variants: List<AppIconVariant> = listOf(
        AppIconVariant("Default", null),
        AppIconVariant("Google 12", "/icons/variants/pixelGram-Google12.svg"),
    )

    private val mask: BufferedImage? by lazy {
        AppIcons::class.java.getResourceAsStream("/icon-dark.png")?.use { ImageIO.read(it) }
    }
    private val cache = HashMap<Pair<Int, Int>, BufferedImage>()

    private val standard: BufferedImage? by lazy {
        AppIcons::class.java.getResourceAsStream("/icon-light.png")?.use { ImageIO.read(it) }
    }
    private val variantImages = HashMap<String, BufferedImage?>()

    @Synchronized
    fun variantImage(name: String): BufferedImage? {
        if (variantImages.containsKey(name)) return variantImages[name]
        val image = variants.firstOrNull { it.name == name }?.resource?.let(::rasterizeSvg) ?: standard
        variantImages[name] = image
        return image
    }

    fun variantPainter(name: String): Painter? = variantImage(name)?.let { BitmapPainter(it.toComposeImageBitmap()) }

    private fun rasterizeSvg(resource: String): BufferedImage? {
        val bytes = runCatching {
            AppIcons::class.java.getResourceAsStream(resource)?.use { it.readBytes() }
        }.getOrNull() ?: return null
        return runCatching {
            org.jetbrains.skia.Data.makeFromBytes(bytes).use { data ->
                org.jetbrains.skia.svg.SVGDOM(data).use { dom ->
                    val root = dom.root ?: return null
                    val box = root.viewBox
                    val width = box?.width ?: root.width.value
                    val height = box?.height ?: root.height.value
                    if (width <= 0f || height <= 0f) return null
                    val scale = VariantSourceSize / maxOf(width, height)
                    org.jetbrains.skia.Bitmap().use { bitmap ->
                        bitmap.allocN32Pixels(VariantSourceSize, VariantSourceSize)
                        val canvas = org.jetbrains.skia.Canvas(bitmap)
                        canvas.clear(0)
                        canvas.save()
                        canvas.scale(scale, scale)
                        dom.setContainerSize(width, height)
                        dom.render(canvas)
                        canvas.restore()
                        org.jetbrains.skia.Image.makeFromBitmap(bitmap).use { image ->
                            image.toComposeImageBitmap().toAwtImage()
                        }
                    }
                }
            }
        }.getOrNull()
    }

    @Synchronized
    fun image(background: Color, glyph: Color): BufferedImage? {
        val source = mask ?: return null
        return cache.getOrPut(background.toArgb() to glyph.toArgb()) {
            val bg = background.toArgb()
            val fg = glyph.toArgb()
            val result = BufferedImage(source.width, source.height, BufferedImage.TYPE_INT_ARGB)
            for (y in 0 until source.height) {
                for (x in 0 until source.width) {
                    val pixel = source.getRGB(x, y)
                    val alpha = pixel ushr 24
                    if (alpha == 0) continue
                    val gray = ((pixel shr 16 and 0xFF) + (pixel shr 8 and 0xFF) + (pixel and 0xFF)) / 3f
                    val t = ((gray - MaskBackground) / (255f - MaskBackground)).coerceIn(0f, 1f)
                    fun mix(shift: Int) = ((bg shr shift and 0xFF) * (1 - t) + (fg shr shift and 0xFF) * t).toInt()
                    result.setRGB(x, y, (alpha shl 24) or (mix(16) shl 16) or (mix(8) shl 8) or mix(0))
                }
            }
            result
        }
    }

    private fun themed(scheme: ColorScheme, variant: String? = null): BufferedImage? =
        variant?.let { variantImage(it) }
            ?: if (EasterEgg.israel) image(IsraelWhite, IsraelBlue) else image(scheme.primaryContainer, scheme.onPrimaryContainer)

    fun painter(scheme: ColorScheme, variant: String? = null): Painter? =
        themed(scheme, variant)?.let { BitmapPainter(it.toComposeImageBitmap()) }

    fun writeTo(file: File, scheme: ColorScheme, variant: String? = null) {
        val image = themed(scheme, variant) ?: return
        runCatching { ImageIO.write(image, "png", file) }
    }

    private val sizeCache = HashMap<BufferedImage, List<BufferedImage>>()

    @Synchronized
    fun monochromeSizes(): List<BufferedImage> {
        val image = image(Color.White, Color.Black) ?: return emptyList()
        return sizeCache.getOrPut(image) { SystemSizes.map { scaled(image, it) } }
    }

    @Synchronized
    fun sizes(scheme: ColorScheme, variant: String? = null): List<BufferedImage> {
        val image = themed(scheme, variant) ?: return emptyList()
        return sizeCache.getOrPut(image) { SystemSizes.map { scaled(image, it) } }
    }

    fun installForSystem(scheme: ColorScheme, variant: String? = null) {
        if (AppPaths.isWindows) installForWindows(scheme, variant)
        if (!AppPaths.isLinux) return
        val image = themed(scheme, variant) ?: return
        val dataHome = System.getenv("XDG_DATA_HOME")?.takeIf { it.isNotBlank() }
            ?: (System.getProperty("user.home") + "/.local/share")
        val hicolor = File(dataHome, "icons/hicolor")
        runCatching {
            SystemSizes.forEach { size ->
                val dir = File(hicolor, "${size}x$size/apps").apply { mkdirs() }
                ImageIO.write(scaled(image, size), "png", File(dir, "com.pixelgram.desktop.png"))
            }
            hicolor.setLastModified(System.currentTimeMillis())
            ProcessBuilder("gtk-update-icon-cache", "-f", "-t", hicolor.path)
                .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start()
        }
    }

    @Volatile private var lastWindowsIcon: Pair<ColorScheme, String?>? = null
    private var pinWatcher: Thread? = null

    private fun watchPins() {
        if (pinWatcher != null) return
        val appData = System.getenv("APPDATA") ?: return
        val pinned = File(appData, "Microsoft\\Internet Explorer\\Quick Launch\\User Pinned\\TaskBar")
        if (!pinned.isDirectory) return
        pinWatcher = Thread {
            runCatching {
                java.nio.file.FileSystems.getDefault().newWatchService().use { watcher ->
                    pinned.toPath().register(watcher, java.nio.file.StandardWatchEventKinds.ENTRY_CREATE, java.nio.file.StandardWatchEventKinds.ENTRY_MODIFY)
                    while (true) {
                        val key = watcher.take()
                        val linked = key.pollEvents().any { it.context().toString().endsWith(".lnk", ignoreCase = true) }
                        key.reset()
                        if (!linked) continue
                        Thread.sleep(PinSettleMs)
                        lastWindowsIcon?.let { (scheme, variant) -> installForWindows(scheme, variant) }
                        Thread.sleep(PinSettleMs)
                        while (true) {
                            val more = watcher.poll() ?: break
                            more.pollEvents()
                            more.reset()
                        }
                    }
                }
            }.onFailure { com.pixelgram.desktop.core.AppLog.write("Taskbar pin watcher stopped", it) }
        }.apply {
            isDaemon = true
            name = "pixelgram-pin-watcher"
            start()
        }
    }

    private fun installForWindows(scheme: ColorScheme, variant: String? = null) {
        lastWindowsIcon = scheme to variant
        watchPins()
        val exe = System.getProperty("jpackage.app-path")?.let { File(it).absoluteFile } ?: return
        val image = themed(scheme, variant) ?: return
        val colors = if (EasterEgg.israel) "israel" else "%08x-%08x".format(scheme.primaryContainer.toArgb(), scheme.onPrimaryContainer.toArgb())
        val key = (variant?.filter { !it.isWhitespace() }?.plus('-') ?: "") + colors
        val dir = File(AppPaths.dataDir, "icons").apply { mkdirs() }
        val ico = File(dir, "pixelgram-$key.ico")
        runCatching {
            if (!ico.exists()) writeIco(image, ico)
            dir.listFiles()?.filter { it.extension == "ico" && it != ico }?.forEach(File::delete)
            val script = WindowsShortcutScript
                .replace("%EXE%", exe.path.replace("'", "''"))
                .replace("%ICO%", ico.path.replace("'", "''"))
            val encoded = java.util.Base64.getEncoder().encodeToString(script.toByteArray(Charsets.UTF_16LE))
            ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass", "-EncodedCommand", encoded)
                .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start()
                .waitFor()
        }.onFailure { com.pixelgram.desktop.core.AppLog.write("Windows icon update failed", it) }
    }

    private fun writeIco(image: BufferedImage, file: File) {
        val images = IcoSizes.map { size ->
            java.io.ByteArrayOutputStream().also { ImageIO.write(scaled(image, size), "png", it) }.toByteArray() to size
        }
        val out = java.io.ByteArrayOutputStream()
        fun short(value: Int) { out.write(value and 0xFF); out.write(value shr 8 and 0xFF) }
        fun int(value: Int) { short(value and 0xFFFF); short(value ushr 16) }
        short(0)
        short(1)
        short(images.size)
        var offset = 6 + 16 * images.size
        images.forEach { (bytes, size) ->
            out.write(if (size >= 256) 0 else size)
            out.write(if (size >= 256) 0 else size)
            out.write(0)
            out.write(0)
            short(1)
            short(32)
            int(bytes.size)
            int(offset)
            offset += bytes.size
        }
        images.forEach { (bytes, _) -> out.write(bytes) }
        file.writeBytes(out.toByteArray())
    }

    private fun scaled(image: BufferedImage, size: Int): BufferedImage {
        var current = image
        while (current.width / 2 >= size) current = draw(current, current.width / 2)
        return if (current.width == size) current else draw(current, size)
    }

    private fun draw(image: BufferedImage, size: Int): BufferedImage {
        val result = BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB)
        val graphics = result.createGraphics()
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
        graphics.drawImage(image, 0, 0, size, size, null)
        graphics.dispose()
        return result
    }

    private val SystemSizes = listOf(16, 24, 32, 48, 64, 128, 256, 512)
    private val IcoSizes = listOf(16, 20, 24, 32, 40, 48, 64, 256)
    private const val VariantSourceSize = 512
    private val WindowsShortcutScript = """
        ${'$'}shell = New-Object -ComObject WScript.Shell
        ${'$'}exe = '%EXE%'
        ${'$'}ico = '%ICO%'
        ${'$'}roots = @(
            "${'$'}env:APPDATA\Microsoft\Internet Explorer\Quick Launch\User Pinned\TaskBar",
            "${'$'}env:APPDATA\Microsoft\Internet Explorer\Quick Launch\User Pinned\StartMenu",
            "${'$'}env:APPDATA\Microsoft\Windows\Start Menu\Programs",
            [Environment]::GetFolderPath('Desktop')
        )
        foreach (${'$'}root in ${'$'}roots) {
            if (-not (Test-Path ${'$'}root)) { continue }
            Get-ChildItem -Path ${'$'}root -Filter *.lnk -Recurse -ErrorAction SilentlyContinue | ForEach-Object {
                try {
                    ${'$'}link = ${'$'}shell.CreateShortcut(${'$'}_.FullName)
                    if (${'$'}link.TargetPath -ieq ${'$'}exe) {
                        ${'$'}link.IconLocation = "${'$'}ico,0"
                        ${'$'}link.Save()
                    }
                } catch {}
            }
        }
        Start-Process -FilePath "${'$'}env:SystemRoot\System32\ie4uinit.exe" -ArgumentList '-show' -WindowStyle Hidden -ErrorAction SilentlyContinue
    """.trimIndent()
    private const val MaskBackground = 74f
    private const val PinSettleMs = 1_500L
}

@Composable
fun themedAppIcon(): Painter? {
    val scheme = MaterialTheme.colorScheme
    val israel = EasterEgg.israel
    val settings = LocalAppSettings.current
    val variant = settings?.takeIf { !it.dynamicAppIcon.value }?.appIconVariant?.value
    return remember(scheme.primaryContainer, scheme.onPrimaryContainer, israel, variant) { AppIcons.painter(scheme, variant) }
}
