package com.pixelgram.desktop.core

import java.io.File

object AppPaths {
    private val os = System.getProperty("os.name").lowercase()

    val isWindows = os.contains("win")
    val isMac = os.contains("mac")
    val isLinux = !isWindows && !isMac

    private val home = File(System.getProperty("user.home"))

    val appDir: File? by lazy {
        val launcher = System.getProperty("jpackage.app-path")?.let { File(it).absoluteFile }
            ?: if (isMac) ProcessHandle.current().info().command().orElse(null)?.let { File(it).absoluteFile }
                ?.takeIf { it.parentFile?.name == "MacOS" && it.parentFile?.parentFile?.name == "Contents" } else null
        when {
            launcher == null -> null
            isWindows -> launcher.parentFile
            isMac -> generateSequence(launcher.parentFile) { it.parentFile }
                .firstOrNull { it.name.endsWith(".app") }
                ?: launcher.parentFile?.parentFile
            else -> launcher.parentFile?.parentFile
        }
    }

    /** True when the JVM runs from a macOS application bundle (needed by native APIs). */
    val isMacBundle: Boolean get() = isMac && appDir?.name?.endsWith(".app") == true

    val portableDir: File? by lazy {
        if (isMac) return@lazy null
        appDir?.let { File(it, "pixelgram-data") }?.takeIf { it.isDirectory && (!isLinux || it.canWrite()) }
    }

    val isPortable: Boolean get() = portableDir != null

    const val DataDirProperty = "pixelgram.dataDir"

    val dataDir: File by lazy {
        System.getProperty(DataDirProperty)?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.isDirectory }?.let { return@lazy it.absoluteFile }
        portableDir?.let { return@lazy it }
        val base = when {
            isWindows -> System.getenv("APPDATA")?.let(::File) ?: home
            isMac -> File(home, "Library/Application Support")
            else -> System.getenv("XDG_DATA_HOME")?.takeIf { it.isNotBlank() }?.let(::File)
                ?: File(home, ".local/share")
        }
        File(base, "pixelgram").apply { mkdirs() }
    }

    val configDir: File by lazy {
        if (isMac) return@lazy File(dataDir, "config").apply { mkdirs() }
        val base = System.getenv("XDG_CONFIG_HOME")?.takeIf { it.isNotBlank() }?.let(::File)
            ?: File(home, ".config")
        File(base, "pixelgram").apply { mkdirs() }
    }

    fun accountDir(account: Int): File =
        if (account == 0) File(dataDir, "tdlib") else File(dataDir, "accounts/$account")
    val settingsFile: File get() = File(dataDir, "settings.properties")

    val lastCrashFile: File get() = File(dataDir, "last_crash.txt")

    val nativesDir: File get() = File(dataDir, "natives").apply { mkdirs() }

    val logsDir: File get() = File(dataDir, "logs").apply { mkdirs() }

    val tempDir: File get() = File(dataDir, "temp").apply { mkdirs() }

    val translucentWindows: Boolean by lazy {
        if (isLinux && !System.getenv("WAYLAND_DISPLAY").isNullOrBlank()) return@lazy false
        runCatching {
            java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().defaultScreenDevice
                .isWindowTranslucencySupported(java.awt.GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT)
        }.getOrDefault(true)
    }
}
