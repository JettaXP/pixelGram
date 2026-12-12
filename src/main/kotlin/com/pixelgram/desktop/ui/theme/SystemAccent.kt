package com.pixelgram.desktop.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.pixelgram.desktop.core.AppPaths
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

object SystemAccent {
    private const val PollIntervalMs = 3000L
    private const val RegistryKey = "HKCU\\Software\\Microsoft\\Windows\\DWM"

    fun supported(): Boolean = AppPaths.isWindows

    fun read(): Color? {
        if (!supported()) return null
        val output = runCatching {
            val process = ProcessBuilder("reg", "query", RegistryKey)
                .redirectErrorStream(true)
                .start()
            process.inputStream.use { it.readBytes().decodeToString() }
        }.getOrNull() ?: return null
        for (line in output.lineSequence()) {
            val value = parseRegistryColor(line) ?: continue
            return value
        }
        return null
    }

    private val accentRegex = Regex("""AccentColor\s+REG_DWORD\s+0x([0-9a-fA-F]{8})""")
    private val colorizationRegex = Regex("""ColorizationColor\s+REG_DWORD\s+0x([0-9a-fA-F]{8})""")

    private fun parseRegistryColor(line: String): Color? {
        accentRegex.find(line)?.let { match ->
            return abgrToColor(match.groupValues[1])
        }
        colorizationRegex.find(line)?.let { match ->
            return abgrToColor(match.groupValues[1])
        }
        return null
    }

    private fun abgrToColor(hex: String): Color? {
        val value = hex.toLongOrNull(16) ?: return null
        val alpha = (value ushr 24) and 0xFF
        val blue = (value ushr 16) and 0xFF
        val green = (value ushr 8) and 0xFF
        val red = value and 0xFF
        return Color(alpha shl 24 or (red shl 16) or (green shl 8) or blue)
    }
}

@Composable
fun rememberSystemAccentColor(): Color? {
    if (!SystemAccent.supported()) return null
    val color by produceState<Color?>(initialValue = null) {
        var last: Color? = null
        var first = true
        while (true) {
            val read = withContext(Dispatchers.IO) { SystemAccent.read() }
            if (first || read != last) {
                first = false
                last = read
                value = read
            }
            delay(SystemAccent.PollIntervalMs)
        }
    }
    return color
}

@Composable
fun rememberSystemAccentSeed(): Int? = rememberSystemAccentColor()?.toArgb()
