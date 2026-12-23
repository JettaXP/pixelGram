package com.pixelgram.desktop.core

import java.io.File
import java.nio.file.Files

internal object PackageTerminal {
    private val terminals = listOf(
        listOf("xdg-terminal-exec", "-e"),
        listOf("x-terminal-emulator", "-e"),
        listOf("gnome-terminal", "--"),
        listOf("konsole", "-e"),
        listOf("xfce4-terminal", "-x"),
        listOf("xterm", "-e"),
    )

    private const val Script = """
        test -t 0 && test -f "${'$'}1" && mkdir "${'$'}2" || exit 1
        printf 'sudo pacman -U %s\n' "${'$'}1"
        sudo pacman -U "${'$'}1" || { printf 'Press Enter to close'; read -r answer; }
    """

    fun start(file: File) {
        val dir = Files.createTempDirectory("pixelgram-terminal-").toFile()
        val started = File(dir, "started")
        try {
            val command = listOf("/bin/sh", "-c", Script, "pixelGram", file.absolutePath, started.absolutePath)
            for (terminal in terminals) {
                val process = runCatching { ProcessBuilder(terminal + command).start() }.getOrNull() ?: continue
                val deadline = System.nanoTime() + 8_000_000_000L
                while (System.nanoTime() < deadline) {
                    if (started.isDirectory) return
                    if (!process.isAlive && process.exitValue() != 0) break
                    Thread.sleep(100)
                }
                if (process.isAlive || process.exitValue() == 0) break
            }
            error("Terminal did not start")
        } finally {
            started.delete()
            dir.delete()
        }
    }
}
