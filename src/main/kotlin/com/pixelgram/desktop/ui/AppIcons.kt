package com.pixelgram.desktop.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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

class AppIconVariant(val name: String, val resource: String?, val fallback: String? = null)

object AppIcons {
    val variants: List<AppIconVariant> = listOf(
        AppIconVariant("Google", "/icons/variants/pixelGram-Google12.svg", "/icons/variants/pixelGram-Google.png"),
        AppIconVariant("Beatblock", null, "/icons/variants/pixelGram-Beatblock12.png"),
        AppIconVariant("Terminal", null, "/icons/variants/pixelGram-Terminal12.png"),
        AppIconVariant("Glitch", null, "/icons/variants/pixelGram-Glitch12.png"),
    )

    private val mask: BufferedImage? by lazy { readImage("/icon-dark.png") }
    private val cache = object : LinkedHashMap<Pair<Int, Int>, BufferedImage>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Pair<Int, Int>, BufferedImage>): Boolean = size > MaxCachedIcons
    }
    private val maskPixels: IntArray? by lazy {
        mask?.let { it.getRGB(0, 0, it.width, it.height, null, 0, it.width) }
    }

    private val standard: BufferedImage? by lazy { readImage("/icon-light.png") }
    private val variantImages = HashMap<String, BufferedImage?>()

    @Synchronized
    fun variantImage(name: String): BufferedImage? {
        val resolvedName = if (name == "Google 12") "Google" else name
        if (variantImages.containsKey(resolvedName)) return variantImages[resolvedName]
        val variant = variants.firstOrNull { it.name == resolvedName }
        val image = variant?.resource?.let(::rasterizeSvg)
            ?: variant?.fallback?.let(::readImage)
            ?: standard
        variantImages[resolvedName] = image
        return image
    }

    fun variantPainter(name: String): Painter? = variantImage(name)?.let { BitmapPainter(it.toComposeImageBitmap()) }

    private fun readImage(resource: String): BufferedImage? = runCatching {
        AppIcons::class.java.getResourceAsStream(resource)?.use { ImageIO.read(it) }
    }.getOrNull()

    private fun rasterizeSvg(resource: String): BufferedImage? {
        val bytes = runCatching {
            AppIcons::class.java.getResourceAsStream(resource)?.use { it.readBytes() }
        }.getOrNull() ?: return null
        val image = runCatching { rasterizeSvgBytes(bytes) }.getOrNull()
        if (image == null) com.pixelgram.desktop.core.AppLog.write("App icon SVG rasterization failed: $resource")
        return image
    }

    private fun rasterizeSvgBytes(bytes: ByteArray): BufferedImage? {
        return org.jetbrains.skia.Data.makeFromBytes(bytes).use { data ->
            org.jetbrains.skia.svg.SVGDOM(data).use { dom ->
                val root = dom.root ?: return null
                val box = root.viewBox
                val width = box?.width ?: root.width.value
                val height = box?.height ?: root.height.value
                if (!width.isFinite() || !height.isFinite() || width <= 0f || height <= 0f) return null
                val scale = VariantSourceSize / maxOf(width, height)
                org.jetbrains.skia.Bitmap().use { bitmap ->
                    bitmap.allocN32Pixels(VariantSourceSize, VariantSourceSize)
                    val canvas = org.jetbrains.skia.Canvas(bitmap)
                    canvas.clear(0)
                    canvas.save()
                    canvas.translate((VariantSourceSize - width * scale) / 2f, (VariantSourceSize - height * scale) / 2f)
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
    }

    @Synchronized
    fun image(background: Color, glyph: Color): BufferedImage? {
        val source = mask ?: return null
        val pixels = maskPixels ?: return null
        return cache.getOrPut(background.toArgb() to glyph.toArgb()) {
            val bg = background.toArgb()
            val fg = glyph.toArgb()
            val mixed = IntArray(pixels.size)
            for (index in pixels.indices) {
                val pixel = pixels[index]
                val alpha = pixel ushr 24
                if (alpha == 0) continue
                val gray = ((pixel shr 16 and 0xFF) + (pixel shr 8 and 0xFF) + (pixel and 0xFF)) / 3f
                val t = ((gray - MaskBackground) / (255f - MaskBackground)).coerceIn(0f, 1f)
                fun mix(shift: Int) = ((bg shr shift and 0xFF) * (1 - t) + (fg shr shift and 0xFF) * t).toInt()
                val opacity = (alpha * ((bg ushr 24) * (1 - t) + (fg ushr 24) * t) / 255f).toInt()
                mixed[index] = (opacity shl 24) or (mix(16) shl 16) or (mix(8) shl 8) or mix(0)
            }
            val result = BufferedImage(source.width, source.height, BufferedImage.TYPE_INT_ARGB)
            result.setRGB(0, 0, source.width, source.height, mixed, 0, source.width)
            result
        }
    }

    private fun themed(scheme: ColorScheme, variant: String? = null): BufferedImage? {
        val israel = EasterEgg.israel
        return themed(
            if (israel) IsraelWhite else scheme.primaryContainer,
            if (israel) IsraelBlue else scheme.onPrimaryContainer,
            variant,
        )
    }

    private fun themed(background: Color, glyph: Color, variant: String? = null): BufferedImage? =
        variant?.takeIf { it != "Default" }?.let { variantImage(it) } ?: image(background, glyph)

    fun painter(scheme: ColorScheme, variant: String? = null): Painter? =
        themed(scheme, variant)?.let { BitmapPainter(it.toComposeImageBitmap()) }

    fun painter(background: Color, glyph: Color, variant: String? = null): Painter? =
        themed(background, glyph, variant)?.let { BitmapPainter(it.toComposeImageBitmap()) }

    fun writeTo(file: File, scheme: ColorScheme, variant: String? = null) {
        val image = themed(scheme, variant) ?: return
        runCatching { ImageIO.write(image, "png", file) }
    }

    private val sizeCache = HashMap<BufferedImage, List<BufferedImage>>()

    @Synchronized
    fun monochromeSizes(): List<BufferedImage> {
        val image = image(Color.White, Color.Transparent) ?: return emptyList()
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
    private const val MaxCachedIcons = 32
    private const val PinSettleMs = 1_500L
}

@Composable
fun currentAppIconVariant(settings: com.pixelgram.desktop.core.AppSettings? = LocalAppSettings.current): String? {
    return settings?.takeIf { !it.dynamicAppIcon.value }?.appIconVariant?.value?.takeIf { it != "Default" }
}

@Composable
fun themedAppIcon(variant: String? = currentAppIconVariant()): Painter? {
    val scheme = MaterialTheme.colorScheme
    val israel = EasterEgg.israel
    val background by animateColorAsState(
        if (israel) IsraelWhite else scheme.primaryContainer,
        MaterialTheme.motionScheme.defaultEffectsSpec(),
    )
    val glyph by animateColorAsState(
        if (israel) IsraelBlue else scheme.onPrimaryContainer,
        MaterialTheme.motionScheme.defaultEffectsSpec(),
    )
    return remember(background, glyph, variant) { AppIcons.painter(background, glyph, variant) }
}
