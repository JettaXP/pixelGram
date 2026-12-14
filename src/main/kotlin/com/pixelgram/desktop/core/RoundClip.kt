package com.pixelgram.desktop.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import org.bytedeco.javacpp.Loader
import java.io.File
import java.util.concurrent.TimeUnit

internal data class RoundCrop(val x: Float = 0.5f, val y: Float = 0.5f, val scale: Float = 1f) {
    fun bounded(width: Float, height: Float): RoundCrop {
        val zoom = scale.coerceIn(0.3f, 1f)
        val radius = minOf(width, height) * zoom / 2
        val dx = radius / width
        val dy = radius / height
        return RoundCrop(x.coerceIn(dx, 1 - dx), y.coerceIn(dy, 1 - dy), zoom)
    }

    fun filter(): String {
        val side = "max(2,trunc(min(iw,ih)*$scale/2)*2)"
        return "crop=w='$side':h='$side':x=iw*$x-ow/2:y=ih*$y-oh/2:exact=1,scale=480:480,setsar=1,fps=30"
    }
}

internal suspend fun exportRound(source: File, crop: RoundCrop, startMs: Long, endMs: Long, muted: Boolean): VideoNote {
    val length = endMs - startMs
    require(startMs >= 0 && length in 1..60_000L)
    val file = exportVideo(source, startMs, endMs, muted, crop)
    return VideoNote(file, ((length + 999) / 1000).toInt(), 480, null)
}

internal suspend fun exportVideo(source: File, startMs: Long, endMs: Long, muted: Boolean, crop: RoundCrop? = null): File {
    require(startMs >= 0 && endMs > startMs)
    val length = endMs - startMs
    val target = File.createTempFile(if (crop == null) "video-" else "round-", ".mp4", AppPaths.tempDir)
    try {
        return runInterruptible(Dispatchers.IO) {
            val args = buildList {
                add(Loader.load(org.bytedeco.ffmpeg.ffmpeg::class.java))
                addAll(listOf("-nostdin", "-y", "-loglevel", "error", "-ss", "${startMs}ms", "-i", source.absolutePath,
                    "-t", "${length}ms", "-map", "0:V:0", "-vf", crop?.filter() ?: "pad=ceil(iw/2)*2:ceil(ih/2)*2", "-pix_fmt", "yuv420p",
                    "-c:v", "libopenh264", "-b:v", if (crop == null) "8000k" else "1200k", "-g", "30"))
                if (muted) add("-an") else {
                    addAll(listOf("-map", "0:a:0?", "-c:a", "aac"))
                    if (crop != null) addAll(listOf("-ac", "1", "-ar", "48000", "-b:a", "96k"))
                }
                addAll(listOf("-map_metadata", "-1", "-movflags", "+faststart", target.absolutePath))
            }
            val process = ProcessBuilder(args).redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start()
            try {
                check(process.waitFor(maxOf(3L, length / 30_000), TimeUnit.MINUTES) && process.exitValue() == 0 && target.length() > 0)
            } finally {
                if (process.isAlive) process.destroyForcibly().waitFor()
            }
            target
        }
    } catch (error: Throwable) {
        target.delete()
        throw error
    }
}
