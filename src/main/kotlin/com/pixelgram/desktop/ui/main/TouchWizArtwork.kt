package com.pixelgram.desktop.ui.main

import androidx.compose.foundation.Image
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.pixelgram.desktop.core.touchWizIndex
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.ui.theme.LocalAppSettings
import it.tdlight.jni.TdApi
import org.bytedeco.javacv.FFmpegFrameGrabber
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private val albums = object : LinkedHashMap<String, String>(64, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>) = size > 256
}

@Composable
private fun rememberArtworkIndex(audio: TdApi.Audio, path: String?): Int {
    val album by androidx.compose.runtime.key(path) {
        produceState(synchronized(albums) { albums[path] }, path) {
            if (path == null || value != null) return@produceState
            val name = withContext(Dispatchers.IO) {
                val file = File(path)
                if (!file.isFile) return@withContext null
                runCatching { readAlbum(file).orEmpty() }.getOrNull()
            } ?: return@produceState
            synchronized(albums) { albums[path] = name }
            value = name
        }
    }
    return remember(album, audio.title, audio.fileName) { touchWizIndex(album, audio.title, audio.fileName) }
}

private fun readAlbum(file: File): String? = FFmpegFrameGrabber(file).use { grabber ->
    grabber.setOption("protocol_whitelist", "file")
    grabber.setOption("format_whitelist", "mp3,flac,ogg,wav,mov,mp4,m4a,3gp,3g2,mj2,aac,asf,matroska,webm")
    grabber.start(false)
    grabber.getMetadata("album")
}

private val artworkCache = java.util.concurrent.ConcurrentHashMap<String, ImageBitmap>()

@Composable
internal fun touchWizEnabled(audio: TdApi.Audio?) =
    audio != null && LocalAppSettings.current?.touchWizArtworks?.value != false

@Composable
internal fun touchWizBitmap(audio: TdApi.Audio, telegram: Telegram, large: Boolean): ImageBitmap? {
    val index = rememberArtworkIndex(audio, telegram.localPath(audio.audio))
    val prefix = if (large) "player" else "play_grid"
    val name = "/touchwiz/music_${prefix}_thumb_0${index + 1}.png"
    val image = androidx.compose.runtime.key(name) {
        val bitmap by produceState(artworkCache[name], name) {
            if (value == null) value = withContext(Dispatchers.IO) {
                artworkCache.computeIfAbsent(name) {
                    val bytes = requireNotNull(Telegram::class.java.getResourceAsStream(it)).use { stream -> stream.readBytes() }
                    org.jetbrains.skia.Image.makeFromEncoded(bytes).use { decoded -> decoded.toComposeImageBitmap() }
                }
            }
        }
        bitmap
    }
    return image
}

@Composable
internal fun TouchWizArtwork(audio: TdApi.Audio, telegram: Telegram, modifier: Modifier, large: Boolean = false) {
    touchWizBitmap(audio, telegram, large)?.let { Image(it, null, modifier, contentScale = ContentScale.Crop) }
}
