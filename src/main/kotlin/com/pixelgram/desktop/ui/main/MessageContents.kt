package com.pixelgram.desktop.ui.main

import com.pixelgram.desktop.ui.icons.filled.Star
import com.pixelgram.desktop.ui.icons.outlined.Diamond
import androidx.compose.ui.graphics.Brush
import com.pixelgram.desktop.core.tr
import com.pixelgram.desktop.telegram.stopLiveLocation
import com.pixelgram.desktop.telegram.recognizeSpeech
import com.pixelgram.desktop.ui.icons.outlined.ExpandLess
import com.pixelgram.desktop.ui.icons.outlined.Subtitles
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.pixelgram.desktop.core.Downloads
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.draganddrop.dragAndDropSource
import androidx.compose.animation.core.animateFloatAsState
import com.pixelgram.desktop.ui.icons.rounded.Close
import androidx.compose.material3.CircularWavyProgressIndicator
import com.pixelgram.desktop.ui.icons.filled.Settings
import com.pixelgram.desktop.ui.icons.filled.Palette
import com.pixelgram.desktop.core.Backup
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.foundation.border
import com.pixelgram.desktop.ui.icons.filled.ArrowDownward
import com.pixelgram.desktop.core.AudioPlayer
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Checkbox
import com.pixelgram.desktop.ui.icons.filled.CheckCircle
import com.pixelgram.desktop.ui.icons.rounded.Pause
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.pixelgram.desktop.ui.icons.Icons
import com.pixelgram.desktop.ui.icons.automirrored.filled.CallMade
import com.pixelgram.desktop.ui.icons.automirrored.filled.CallMissed
import com.pixelgram.desktop.ui.icons.automirrored.filled.CallMissedOutgoing
import com.pixelgram.desktop.ui.icons.automirrored.filled.CallReceived
import com.pixelgram.desktop.ui.icons.filled.Call
import com.pixelgram.desktop.ui.icons.filled.Extension
import com.pixelgram.desktop.ui.icons.filled.InsertDriveFile
import com.pixelgram.desktop.ui.icons.filled.MusicNote
import com.pixelgram.desktop.ui.icons.filled.Person
import com.pixelgram.desktop.ui.icons.filled.Place
import com.pixelgram.desktop.ui.icons.rounded.PlayArrow
import com.pixelgram.desktop.ui.icons.filled.Videocam
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import com.pixelgram.desktop.ui.components.expressive.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.pixelgram.desktop.ui.components.Text
import com.pixelgram.desktop.ui.components.expressive.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.togetherWith
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.desktop.core.AppLog
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.telegram.UiMessage
import com.pixelgram.desktop.ui.components.loadImage
import com.pixelgram.desktop.ui.theme.EmojiText
import it.tdlight.jni.TdApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Rect
import org.jetbrains.skia.skottie.Animation
import com.pixelgram.desktop.core.PowerSaving
import java.io.File
import java.net.URI
import java.util.zip.GZIPInputStream
import org.jetbrains.skia.Image as SkiaImage

fun isBareContent(content: TdApi.MessageContent?): Boolean =
    content is TdApi.MessageSticker || content is TdApi.MessageAnimatedEmoji || content is TdApi.MessageDice ||
        content is TdApi.MessageVideoNote || content is TdApi.MessageTonWalletTransfer

fun isGiftContent(content: TdApi.MessageContent?): Boolean =
    content is TdApi.MessageGift || content is TdApi.MessageUpgradedGift ||
        content is TdApi.MessageGiftedStars || content is TdApi.MessageGiftedPremium

fun isMediaContent(content: TdApi.MessageContent?): Boolean =
    content is TdApi.MessageVideo || content is TdApi.MessageAnimation

@Composable
fun StickerView(
    sticker: TdApi.Sticker?,
    telegram: Telegram,
    size: Dp,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    runs: Int = -1,
    onEnd: () -> Unit = {},
    loopWhile: (() -> Boolean)? = null,
    raster: Boolean = false,
    fallbackEmoji: String? = null,
    onStart: (() -> Unit)? = null,
) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        if (sticker == null) {
            LoadingIndicator(Modifier.size(size / 3))
            return@Box
        }
        LaunchedEffect(sticker.sticker?.id) { telegram.download(sticker.sticker) }
        val path = telegram.localPath(sticker.sticker)
        when {
            path != null && sticker.format is TdApi.StickerFormatTgs -> LottieView(path, Modifier.fillMaxSize(), animate, runs, onEnd, loopWhile, raster, fallbackEmoji, onStart)
            path != null && sticker.format is TdApi.StickerFormatWebp -> FileImage(path, Modifier.fillMaxSize(), ContentScale.Fit)
            path != null && sticker.format is TdApi.StickerFormatWebm -> VideoStickerView(path, Modifier.fillMaxSize(), animate)
            !fallbackEmoji.isNullOrBlank() -> EmojiPlaceholder(fallbackEmoji, Modifier.fillMaxSize())
            else -> ThumbImage(sticker.thumbnail?.file, null, telegram, Modifier.fillMaxSize(), ContentScale.Fit)
        }
    }
}

@Composable
private fun EmojiPlaceholder(emoji: String, modifier: Modifier) {
    androidx.compose.foundation.layout.BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val font = with(LocalDensity.current) { (minOf(maxHeight, maxWidth) * 0.72f).toSp() }
        Text(emoji, fontSize = font, lineHeight = font, maxLines = 1, translate = false)
    }
}

@Composable
fun LottieView(
    path: String,
    modifier: Modifier,
    play: Boolean = true,
    runs: Int = -1,
    onEnd: () -> Unit = {},
    loopWhile: (() -> Boolean)? = null,
    raster: Boolean = false,
    fallbackEmoji: String? = null,
    onStart: (() -> Unit)? = null,
) {
    val lease = remember(path) { LottieLease(path) }
    LaunchedEffect(lease) {
        if (lease.animation != null) return@LaunchedEffect
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val json = GZIPInputStream(File(path).inputStream()).use { it.readBytes().decodeToString() }
                Animation.makeFromString(json)
            }.onFailure { AppLog.write("Sticker animation failed", it) }.getOrNull()
        }
        if (loaded != null) lease.adopt(loaded)
    }
    val animation = lease.animation
    if (animation == null && !fallbackEmoji.isNullOrBlank()) {
        EmojiPlaceholder(fallbackEmoji, modifier)
        return
    }
    LaunchedEffect(animation, runs) { if (animation != null && play && runs > 0) onStart?.invoke() }
    val ended by rememberUpdatedState(onEnd)
    val looping by rememberUpdatedState(loopWhile)
    val held = loopWhile != null
    val focused = androidx.compose.ui.platform.LocalWindowInfo.current.isWindowFocused
    val frame by produceState(0, animation, play, runs, focused, held) {
        val current = animation ?: return@produceState
        if (!play || runs == 0 || (!focused && runs < 0 && !held)) {
            value = 0
            return@produceState
        }
        val fps = current.fPS.takeIf { it > 0f } ?: DefaultLottieFps
        val total = (current.duration * fps).toInt().coerceAtLeast(1)
        val start = withFrameNanos { it }
        var cycle = 0L
        while (true) {
            var done = false
            withFrameNanos { now ->
                val passed = ((now - start) / 1_000_000_000.0 * fps).toLong()
                val reached = passed / total
                if (held && reached > cycle) {
                    if (looping?.invoke() == true) cycle = reached else done = true
                }
                if (done || (runs > 0 && !held && passed >= total)) {
                    done = true
                    value = 0
                } else {
                    val next = (passed % total).toInt()
                    if (next != value) value = next
                }
            }
            if (done) {
                ended()
                break
            }
        }
    }
    Canvas(modifier.graphicsLayer()) {
        val width = size.width.toInt()
        val height = size.height.toInt()
        if (raster && width > 0 && height > 0) {
            val player = LottieRaster.frames(path, width, height)
            player.ready.intValue
            val image = player.frame(frame)
            if (image != null) {
                drawIntoCanvas { canvas -> canvas.nativeCanvas.drawImageRect(image, Rect.makeWH(size.width, size.height)) }
                return@Canvas
            }
        }
        val current = animation ?: return@Canvas
        drawIntoCanvas { canvas ->
            synchronized(current) {
                current.seekFrame(frame.toFloat())
                current.render(canvas.nativeCanvas, Rect.makeWH(size.width, size.height))
            }
        }
    }
}

private const val DefaultLottieFps = 60f

private class LottieLease(private val path: String) : androidx.compose.runtime.RememberObserver {
    var animation by mutableStateOf(LottieCache.acquire(path))
        private set
    private var released = false

    fun adopt(loaded: Animation) {
        if (released || animation != null) return loaded.close()
        animation = LottieCache.adopt(path, loaded)
    }

    override fun onRemembered() = Unit

    override fun onForgotten() = release()

    override fun onAbandoned() = release()

    private fun release() {
        if (released) return
        released = true
        animation?.let { LottieCache.release(it) }
    }
}

private object LottieCache {
    private const val MaxEntries = 64

    private class Entry(val animation: Animation) {
        var users = 0
        var evicted = false
    }

    private val entries = java.util.IdentityHashMap<Animation, Entry>()
    private val cache = object : LinkedHashMap<String, Entry>(MaxEntries, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Entry>): Boolean {
            if (size <= MaxEntries) return false
            eldest.value.evicted = true
            if (eldest.value.users == 0) dispose(eldest.value)
            return true
        }
    }

    @Synchronized
    fun acquire(path: String): Animation? = cache[path]?.also { it.users++ }?.animation

    @Synchronized
    fun adopt(path: String, loaded: Animation): Animation {
        cache[path]?.let { existing ->
            loaded.close()
            existing.users++
            return existing.animation
        }
        val entry = Entry(loaded).apply { users = 1 }
        entries[loaded] = entry
        cache[path] = entry
        return loaded
    }

    @Synchronized
    fun release(animation: Animation) {
        val entry = entries[animation] ?: return
        entry.users--
        if (entry.users <= 0 && entry.evicted) dispose(entry)
    }

    private fun dispose(entry: Entry) {
        entries.remove(entry.animation)
        synchronized(entry.animation) { entry.animation.close() }
    }
}
private const val AutoplayVideoBytes = 20L * 1024 * 1024
private const val AutoplayDownloadDelayMs = 400L

@Composable
private fun AnimatedEmojiView(message: UiMessage, content: TdApi.MessageAnimatedEmoji, telegram: Telegram) {
    val sticker = content.animatedEmoji?.sticker
    val size = StickerSize / 1.4f
    if (sticker == null) {
        EmojiPlaceholder(content.emoji, Modifier.size(size))
        return
    }
    val animate = PowerSaving.stickersInChat
    val key = message.chatId to message.key
    val runs = remember(key) { if (animate && AnimatedEmojiPlays.first(key)) 1 else 0 }
    var effect by remember(key) { mutableStateOf<TdApi.Sticker?>(null) }
    var effectRuns by remember(key) { mutableStateOf(0) }
    var watching by remember(key) { mutableStateOf(false) }
    val focused = androidx.compose.ui.platform.LocalWindowInfo.current.isWindowFocused
    var visible by remember(key) { mutableStateOf(false) }
    val topic = telegram.selectedTopic(message.chatId)
    LaunchedEffect(telegram, message.chatId, message.id, animate, focused, visible) {
        if (!animate || !focused || !visible) {
            effect = null
            return@LaunchedEffect
        }
        telegram.emojiClicks.collect { event ->
            if (event.chatId != message.chatId || event.messageId != message.id) return@collect
            watching = true
            effect = event.sticker
            effectRuns++
        }
    }
    Box(Modifier.onGloballyPositioned { visible = !it.boundsInWindow().isEmpty }) {
        StickerView(
            sticker,
            telegram,
            size,
            Modifier.clickable(interactionSource = null, indication = androidx.compose.material3.ripple()) {
                if (!animate) return@clickable
                if (effect == null) {
                    telegram.clickAnimatedEmoji(message.chatId, message.id) { result ->
                        if (result != null && effect == null) {
                            watching = false
                            effect = result
                            effectRuns++
                        }
                    }
                }
            },
            animate = animate,
            runs = runs,
            fallbackEmoji = content.emoji,
        )
        effect?.let { shown ->
            LaunchedEffect(effectRuns) { kotlinx.coroutines.delay(8000); effect = null }
            val shift = with(LocalDensity.current) { (size * EffectShift).roundToPx() }
            androidx.compose.ui.window.Popup(
                alignment = Alignment.Center,
                offset = IntOffset(if (message.isOutgoing) -shift else shift, 0),
            ) {
                StickerView(
                    shown,
                    telegram,
                    size * EffectScale,
                    Modifier.graphicsLayer { if (!message.isOutgoing) scaleX = -1f },
                    runs = effectRuns,
                    onStart = {
                        if (watching && focused && visible) telegram.sendAction(message.chatId, TdApi.ChatActionWatchingAnimations(content.emoji), topic)
                    },
                    onEnd = { effect = null },
                )
            }
        }
    }
}

private object AnimatedEmojiPlays {
    private val played = object : LinkedHashMap<Pair<Long, Long>, Boolean>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Pair<Long, Long>, Boolean>) = size > MaxRemembered
    }

    fun first(key: Pair<Long, Long>): Boolean = played.put(key, true) == null

    private const val MaxRemembered = 4000
}

private const val EffectScale = 3f
private const val EffectShift = 1f

@Composable
fun FileImage(path: String, modifier: Modifier, scale: ContentScale) {
    val image by produceState(com.pixelgram.desktop.ui.components.cachedImage(path, 640), path) { value = loadImage(path, maxSize = 640) }
    image?.let { Image(it, contentDescription = null, contentScale = scale, filterQuality = FilterQuality.High, modifier = modifier) }
}

@Composable
fun ThumbImage(
    file: TdApi.File?,
    mini: TdApi.Minithumbnail?,
    telegram: Telegram,
    modifier: Modifier,
    scale: ContentScale = ContentScale.Crop,
    localPath: String? = null,
) {
    LaunchedEffect(file?.id) { telegram.download(file) }
    val path = localPath ?: telegram.localPath(file)
    val miniImage = remember(mini) {
        mini?.data?.let { runCatching { SkiaImage.makeFromEncoded(it).use { image -> image.toComposeImageBitmap() } }.getOrNull() }
    }
    Box(modifier) {
        if (path != null) {
            FileImage(path, Modifier.fillMaxSize(), scale)
        } else if (miniImage != null) {
            Image(miniImage, contentDescription = null, contentScale = scale, modifier = Modifier.fillMaxSize().blur(8.dp))
        }
    }
}

fun replyThumb(message: UiMessage): Pair<TdApi.File?, TdApi.Minithumbnail?>? {
    val thumb = when (val content = message.content) {
        is TdApi.MessageVideo -> content.video.thumbnail?.file to content.video.minithumbnail
        is TdApi.MessageAnimation -> content.animation.thumbnail?.file to content.animation.minithumbnail
        is TdApi.MessageVideoNote -> content.videoNote.thumbnail?.file to content.videoNote.minithumbnail
        is TdApi.MessageDocument -> content.document.thumbnail?.file to content.document.minithumbnail
        is TdApi.MessageSticker -> content.sticker.thumbnail?.file to null
        is TdApi.MessagePhoto -> message.photo to content.photo.minithumbnail
        else -> message.photo to null
    }
    return thumb.takeIf { it.first != null || it.second != null }
}

@Composable
fun ReplyThumb(message: UiMessage?, telegram: Telegram?, size: androidx.compose.ui.unit.Dp) {
    val thumb = message?.let(::replyThumb) ?: return
    if (telegram == null) return
    ThumbImage(thumb.first, thumb.second, telegram, Modifier.size(size).clip(RoundedCornerShape(6.dp)))
}

fun openFile(path: String) {
    Thread {
        runCatching { com.pixelgram.desktop.core.SystemOpen.file(File(path)) }.onFailure { AppLog.write("Open file failed", it) }
    }.apply { isDaemon = true }.start()
}

fun showInFolder(path: String) {
    Thread {
        val file = File(path)
        val os = System.getProperty("os.name").lowercase()
        runCatching {
            when {
                os.contains("win") -> ProcessBuilder("explorer.exe", "/select,", file.absolutePath).start()
                os.contains("mac") -> ProcessBuilder("open", "-R", file.absolutePath).start()
                else -> {
                    val shown = runCatching {
                        ProcessBuilder(
                            "gdbus", "call", "--session",
                            "--dest", "org.freedesktop.FileManager1",
                            "--object-path", "/org/freedesktop/FileManager1",
                            "--method", "org.freedesktop.FileManager1.ShowItems",
                            "['${file.toURI()}']", "",
                        ).start().waitFor() == 0
                    }.getOrDefault(false)
                    if (!shown) com.pixelgram.desktop.core.SystemOpen.file(file.parentFile)
                }
            }
        }.onFailure { AppLog.write("Show in folder failed", it) }
    }.apply { isDaemon = true }.start()
}

fun openUrl(url: String) {
    Links.open(url)
}

@Composable
fun rememberOpener(file: TdApi.File?, telegram: Telegram, onReady: (String) -> Unit): Pair<Boolean, () -> Unit> {
    var waiting by remember(file?.id) { mutableStateOf(false) }
    val path = telegram.localPath(file)
    LaunchedEffect(path, waiting) {
        if (waiting && path != null) {
            waiting = false
            onReady(path)
        }
    }
    return (waiting && path == null) to {
        if (path != null) onReady(path) else {
            waiting = true
            telegram.download(file)
        }
    }
}

@Composable
fun rememberStreamOpener(file: TdApi.File?, telegram: Telegram, onReady: (String) -> Unit): Pair<Boolean, () -> Unit> {
    var waiting by remember(file?.id) { mutableStateOf(false) }
    val path = telegram.streamPath(file)
    LaunchedEffect(path, waiting) {
        if (waiting && path != null) {
            waiting = false
            onReady(path)
        }
    }
    return (waiting && path == null) to {
        if (path != null) onReady(path) else {
            waiting = true
            telegram.download(file)
        }
    }
}

fun formatSize(bytes: Long): String = when {
    bytes >= 1L shl 30 -> "%.1f GB".format(bytes / (1L shl 30).toDouble())
    bytes >= 1L shl 20 -> "%.1f MB".format(bytes / (1L shl 20).toDouble())
    bytes >= 1L shl 10 -> "%.1f KB".format(bytes / (1L shl 10).toDouble())
    else -> "$bytes B"
}

fun formatDuration(seconds: Int): String = "%d:%02d".format(seconds / 60, seconds % 60)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FileRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    busy: Boolean,
    preview: (@Composable (Modifier) -> Unit)? = null,
    progress: Float? = null,
    onCancel: (() -> Unit)? = null,
    dragPath: String? = null,
    downloaded: Boolean = true,
    onClick: () -> Unit,
) {
    val transferring = busy || progress != null
    val scheme = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .then(if (dragPath != null) Modifier.fileDragSource(dragPath) else Modifier)
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
    ) {
        if (preview != null) {
            Box(
                Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)).background(scheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                preview(Modifier.matchParentSize())
                if (transferring) TransferRing(progress, scheme.primary, onCancel, 40.dp)
            }
        } else Box(Modifier.size(46.dp).clip(CircleShape).background(scheme.primary), contentAlignment = Alignment.Center) {
            val state = when {
                transferring -> FileState.Transfer
                !downloaded -> FileState.Remote
                else -> FileState.Local
            }
            val swapFade = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
            val swapScale = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
            androidx.compose.animation.AnimatedContent(
                targetState = state,
                transitionSpec = {
                    (androidx.compose.animation.fadeIn(swapFade) + androidx.compose.animation.scaleIn(swapScale, initialScale = FileSwapScale)) togetherWith
                        (androidx.compose.animation.fadeOut(swapFade) + androidx.compose.animation.scaleOut(swapScale, targetScale = FileSwapScale))
                },
                contentAlignment = Alignment.Center,
            ) { current ->
                when (current) {
                    FileState.Transfer -> TransferRing(progress, scheme.onPrimary, onCancel, 40.dp)
                    FileState.Remote -> Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                        CircularWavyProgressIndicator(
                            progress = { 0f },
                            modifier = Modifier.size(40.dp),
                            color = scheme.onPrimary,
                            trackColor = scheme.onPrimary.copy(alpha = 0.45f),
                            waveSpeed = 0.dp,
                        )
                        Icon(Icons.Filled.ArrowDownward, contentDescription = "Download", tint = scheme.onPrimary, modifier = Modifier.size(20.dp))
                    }
                    FileState.Local -> Icon(icon, contentDescription = null, tint = scheme.onPrimary)
                }
            }
        }
        Column(Modifier.widthIn(max = 280.dp)) {
            EmojiText(
                title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            com.pixelgram.desktop.ui.icons.StarText(subtitle, style = MaterialTheme.typography.bodySmall, color = LocalContentColorAlpha(), starSize = 14.dp)
        }
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
fun Modifier.fileDragSource(path: String): Modifier = dragAndDropSource { _ ->
    androidx.compose.ui.draganddrop.DragAndDropTransferData(
        androidx.compose.ui.draganddrop.DragAndDropTransferable(FileTransfer(File(path))),
        supportedActions = listOf(androidx.compose.ui.draganddrop.DragAndDropTransferAction.Copy),
    )
}

private class FileTransfer(private val file: File) : java.awt.datatransfer.Transferable {
    override fun getTransferDataFlavors() = arrayOf(java.awt.datatransfer.DataFlavor.javaFileListFlavor)
    override fun isDataFlavorSupported(flavor: java.awt.datatransfer.DataFlavor) = flavor == java.awt.datatransfer.DataFlavor.javaFileListFlavor
    override fun getTransferData(flavor: java.awt.datatransfer.DataFlavor): Any = listOf(file)
}

private val PreviewExtensions = listOf(".png", ".jpg", ".jpeg", ".webp")

@Composable
internal fun LocalContentColorAlpha(): Color = androidx.compose.material3.LocalContentColor.current.copy(alpha = 0.7f)

@Composable
fun BlockContent(message: UiMessage, telegram: Telegram, onPlugin: (String) -> Unit) {
    when (val content = message.content) {
        is TdApi.MessageDocument -> {
            val document = content.document
            val name = com.pixelgram.desktop.core.FileSafety.clean(document.fileName).ifBlank { "File" }
            val plugin = name.endsWith(".plugin", ignoreCase = true)
            val backup = Backup.isBackup(name)
            val theme = ThemeImport.isTheme(name)
            val scope = rememberCoroutineScope()
            val downloaded = telegram.localPath(document.document)
            var saved by remember(downloaded) { mutableStateOf(downloaded?.let { Downloads.exported(it, name) }) }
            LaunchedEffect(downloaded) {
                if (downloaded != null && saved == null && !message.sending) saved = Downloads.export(downloaded, name)
            }
            val (busy, open) = rememberOpener(document.document, telegram) { path ->
                when {
                    plugin -> onPlugin(path)
                    backup -> BackupViewer.path = path
                    theme -> ThemeImport.request = ThemeRequest(telegram, document.document, name)
                    else -> scope.launch { openDocument(Downloads.export(path, name)) }
                }
            }
            val image = PreviewExtensions.any { name.endsWith(it, ignoreCase = true) }
            val local = telegram.localPath(document.document)?.takeIf { image }
            val thumb = document.thumbnail?.file
            val mini = document.minithumbnail
            val preview: (@Composable (Modifier) -> Unit)? = when {
                plugin || backup -> null
                local != null -> { modifier -> FileImage(local, modifier, ContentScale.Crop) }
                thumb != null || mini != null -> { modifier -> ThumbImage(thumb, mini, telegram, modifier) }
                else -> null
            }
            val total = document.document?.let { maxOf(it.size, it.expectedSize) } ?: 0
            val progress = telegram.progress(document.document)
            FileRow(
                when {
                    plugin -> Icons.Filled.Extension
                    backup -> Icons.Filled.Settings
                    theme -> Icons.Filled.Palette
                    else -> Icons.Filled.InsertDriveFile
                },
                name,
                if (progress != null) "${formatSize((total * progress).toLong())} / ${formatSize(total)}" else formatSize(total),
                busy || message.sending,
                preview,
                progress,
                onCancel = {
                    if (message.sending) telegram.cancelSending(message) else telegram.cancelDownload(document.document)
                },
                dragPath = saved ?: downloaded,
                downloaded = downloaded != null || message.sending,
                onClick = open,
            )
        }
        is TdApi.MessageAudio -> AudioContent(message, content.audio, telegram)
        is TdApi.MessageVoiceNote -> VoiceContent(message, content.voiceNote, telegram)
        is TdApi.MessageCall -> CallContent(content, message.isOutgoing, message.date)
        is TdApi.MessagePoll -> PollContent(message, content, telegram)
        is TdApi.MessageChecklist -> ChecklistContent(message, content.list, telegram)
        is TdApi.MessagePaidMedia -> Box(Modifier.clickable { com.pixelgram.desktop.ui.premium.PaymentRequest.current = telegram to TdApi.InputInvoiceMessage(message.chatId, message.id) }) { PaidMediaContent(content, telegram) }
        is TdApi.MessageInvoice -> FileRow(
            Icons.Filled.Star,
            content.productInfo.title,
            (if (content.currency == "XTR") "⭐ ${content.totalAmount}" else com.pixelgram.desktop.ui.premium.price(content.totalAmount, content.currency)) + " · " + content.productInfo.description.text,
            busy = false,
            onClick = { if (content.receiptMessageId == 0L) com.pixelgram.desktop.ui.premium.PaymentRequest.current = telegram to TdApi.InputInvoiceMessage(message.chatId, message.id) },
        )
        is TdApi.MessageTonWalletTransfer -> TonTransferContent(message, content)
        is TdApi.MessageRichMessage -> RichMessageContent(message, content.message, telegram)
        is TdApi.MessageContact -> {
            val contact = content.contact
            FileRow(
                Icons.Filled.Person,
                listOf(contact.firstName, contact.lastName).filter { it.isNotBlank() }.joinToString(" "),
                contact.phoneNumber.let { if (it.startsWith("+")) it else "+$it" },
                false,
            ) {}
        }
        is TdApi.MessageLiveLocation -> LocationCard(message, telegram, content.location.location, live = content)
        is TdApi.MessageLocation -> LocationCard(message, telegram, content.location)
        is TdApi.MessageVenue -> LocationCard(message, telegram, content.venue.location, venue = content.venue)
        else -> Unit
    }
}

internal fun liveSecondsLeft(date: Int, period: Int, expiresIn: Int, now: Long): Int {
    if (expiresIn <= 0 || period <= 0) return 0
    if (period == Int.MAX_VALUE) return Int.MAX_VALUE
    return (date.toLong() + period - now).coerceIn(0L, expiresIn.toLong()).toInt()
}

@Composable
private fun remainingTime(date: Int, live: TdApi.MessageLiveLocation): Int {
    val period = live.location.livePeriod
    fun remaining() = liveSecondsLeft(date, period, live.expiresIn, System.currentTimeMillis() / 1000)
    return androidx.compose.runtime.key(date, period, live.expiresIn) {
        produceState(remaining()) {
            while (value in 1 until Int.MAX_VALUE) {
                kotlinx.coroutines.delay(1000)
                value = remaining()
            }
        }.value
    }
}

private fun timeLeft(seconds: Int): String = when {
    seconds == Int.MAX_VALUE -> "∞"
    seconds >= 3600 -> "%d:%02d:%02d".format(seconds / 3600, seconds / 60 % 60, seconds % 60)
    else -> "%d:%02d".format(seconds / 60, seconds % 60)
}

@Composable
private fun LocationCard(
    message: UiMessage,
    telegram: Telegram,
    point: TdApi.Location,
    venue: TdApi.Venue? = null,
    live: TdApi.MessageLiveLocation? = null,
) {
    val lat = point.latitude
    val lon = point.longitude
    val file = remember(telegram, message.chatId, lat, lon) { mutableStateOf<TdApi.File?>(null) }
    LaunchedEffect(file) {
        telegram.send(TdApi.GetMapThumbnailFile(point, 15, 280, 150, 2, message.chatId)) { file.value = it as? TdApi.File }
    }
    val left = if (live != null) remainingTime(message.date, live) else 0
    val title = venue?.title?.takeIf { it.isNotBlank() } ?: tr(if (live == null) "Location" else "Live location")
    val detail = when {
        live != null -> if (left > 0) timeLeft(left) else tr("Sharing ended")
        else -> venue?.address?.takeIf { it.isNotBlank() } ?: "%.5f, %.5f".format(lat, lon)
    }
    Column(Modifier.width(280.dp)) {
        Surface(
            onClick = { openUrl("https://www.openstreetmap.org/?mlat=$lat&mlon=$lon#map=16/$lat/$lon") },
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column {
                Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                    ThumbImage(file.value, null, telegram, Modifier.fillMaxSize())
                    Icon(Icons.Filled.Place, null, Modifier.padding(bottom = 26.dp).size(32.dp), tint = MaterialTheme.colorScheme.error)
                }
                Column(Modifier.padding(10.dp)) {
                    Text(title, style = MaterialTheme.typography.titleSmall)
                    Text(detail, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        if (left > 0 && message.isOutgoing) {
            TextButton(onClick = { telegram.stopLiveLocation(message) }) { Text("Stop sharing") }
        }
    }
}

private val GramCardWidth = 280.dp

@Composable
private fun TonTransferContent(message: UiMessage, content: TdApi.MessageTonWalletTransfer) {
    val colors = MaterialTheme.colorScheme
    val outgoing = message.isOutgoing
    val amount = gramText(if (outgoing) -content.amount else content.amount, signed = true)
    val comment = content.comment.trim()
    val shape = RoundedCornerShape(24.dp)
    Column(
        Modifier
            .width(GramCardWidth)
            .clip(shape)
            .background(Brush.linearGradient(listOf(colors.primary, colors.tertiary)))
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Diamond, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(7.dp))
            Text(
                tr(if (outgoing) "Sent" else "Received").uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onPrimary.copy(alpha = 0.72f),
                letterSpacing = 1.sp,
                modifier = Modifier.weight(1f),
            )
            Text(
                tr("GRAM transfer"),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onPrimary.copy(alpha = 0.72f),
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                amount,
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Medium),
                color = colors.onPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "GRAM",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onPrimary.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
        if (comment.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(
                (if (content.isCommentEncrypted) "🔒 " else "") + comment,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onPrimary.copy(alpha = 0.9f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (content.peerAddress.isBlank()) tr("Gram wallet") else content.peerAddress.chunked(4).joinToString(" "),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace),
                color = colors.onPrimary.copy(alpha = 0.55f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.Outlined.Diamond, contentDescription = null, tint = colors.onPrimary.copy(alpha = 0.5f), modifier = Modifier.size(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PlayButton(key: Long, chatId: Long, title: String, file: TdApi.File?, telegram: Telegram, audio: TdApi.Audio? = null, cover: TdApi.File? = null, coverPath: String? = null) {
    val scheme = MaterialTheme.colorScheme
    val (busy, start) = rememberStreamOpener(file, telegram) { path -> AudioPlayer.toggle(key, path, title, chatId, audio) { telegram.isDownloaded(file) } }
    val active = AudioPlayer.current == key
    val downloaded = telegram.localPath(file) != null
    val fallback = cover == null && coverPath == null && audio?.albumCoverMinithumbnail == null && touchWizEnabled(audio)
    val hasCover = cover != null || coverPath != null || fallback || audio?.albumCoverMinithumbnail != null
    val size = if (hasCover) CoverButton else PlayerButton
    Box(Modifier.size(size)) {
        Box(
            Modifier.fillMaxSize().clip(CircleShape).background(if (hasCover) androidx.compose.ui.graphics.Color.Transparent else scheme.primary).clickable(onClick = start),
            contentAlignment = Alignment.Center,
        ) {
            if (hasCover) {
                if (fallback && audio != null) TouchWizArtwork(audio, telegram, Modifier.fillMaxSize())
                else ThumbImage(cover, audio?.albumCoverMinithumbnail, telegram, Modifier.fillMaxSize(), localPath = coverPath)
                Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black.copy(alpha = CoverScrim)))
            }
            val tint = if (hasCover) androidx.compose.ui.graphics.Color.White else scheme.onPrimary
            when {
                busy -> TransferRing(telegram.progress(file), tint, { telegram.cancelDownload(file) }, 40.dp)
                active && AudioPlayer.loading -> LoadingIndicator(Modifier.size(32.dp), color = tint)
                else -> PlayPauseMorph(active && AudioPlayer.playing, 30.dp, tint)
            }
        }
        if (!downloaded && !busy) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(scheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.ArrowDownward, contentDescription = null, tint = scheme.onPrimaryContainer, modifier = Modifier.size(14.dp))
            }
        }
    }
}

private fun Modifier.seekable(key: Long, file: TdApi.File?, telegram: Telegram): Modifier = pointerInput(key) {
    detectTapGestures { offset ->
        val path = telegram.localPath(file) ?: return@detectTapGestures telegram.download(file)
        AudioPlayer.seek(key, path, offset.x / size.width)
    }
}.pointerInput(key) {
    detectHorizontalDragGestures { change, _ ->
        val path = telegram.localPath(file) ?: return@detectHorizontalDragGestures
        AudioPlayer.seek(key, path, change.position.x / size.width)
    }
}

@Composable
private fun VoiceContent(message: UiMessage, voice: TdApi.VoiceNote, telegram: Telegram) {
    val key = message.key
    val bars = remember(voice.waveform) { waveform(voice.waveform) }
    val color = androidx.compose.material3.LocalContentColor.current
    val active = AudioPlayer.current == key
    val progress = AudioPlayer.progress(key)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PlayButton(key, message.chatId, "Voice message", voice.voice, telegram)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Canvas(Modifier.width(WaveWidth).height(28.dp).seekable(key, voice.voice, telegram)) {
                val step = size.width / bars.size
                val width = step * 0.62f
                bars.forEachIndexed { index, value ->
                    val height = (value * size.height).coerceAtLeast(width)
                    val played = (index + 0.5f) / bars.size <= progress
                    drawRoundRect(
                        if (played) color else color.copy(alpha = 0.35f),
                        topLeft = Offset(index * step, (size.height - height) / 2),
                        size = Size(width, height),
                        cornerRadius = CornerRadius(width / 2),
                    )
                }
            }
            Text(
                if (active) formatDuration(AudioPlayer.position.toInt()) else formatDuration(voice.duration),
                style = MaterialTheme.typography.bodySmall,
                color = LocalContentColorAlpha(),
            )
        }
        TranscribeButton(message, voice.speechRecognitionResult, telegram, buttonSize = PlayerButton, iconSize = 22.dp)
    }
    TranscriptText(message, voice.speechRecognitionResult)
    }
}

private val transcriptsShown = androidx.compose.runtime.mutableStateMapOf<Long, Boolean>()

@Composable
private fun TranscribeButton(
    message: UiMessage,
    result: TdApi.SpeechRecognitionResult?,
    telegram: Telegram,
    modifier: Modifier = Modifier,
    buttonSize: androidx.compose.ui.unit.Dp = 40.dp,
    iconSize: androidx.compose.ui.unit.Dp = 20.dp,
) {
    var busy by remember(message.key) { mutableStateOf(false) }
    var error by remember(message.key) { mutableStateOf<String?>(null) }
    val shown = transcriptsShown[message.key] == true
    androidx.compose.material3.FilledTonalIconButton(
        onClick = {
            if (result != null) {
                transcriptsShown[message.key] = !shown
            } else if (!busy) {
                busy = true
                transcriptsShown[message.key] = true
                telegram.recognizeSpeech(message) { failure ->
                    busy = false
                    error = failure
                }
            }
        },
        modifier = modifier.size(buttonSize),
    ) {
        Icon(if (shown && result != null) Icons.Outlined.ExpandLess else Icons.Outlined.Subtitles, contentDescription = "Transcribe", modifier = Modifier.size(iconSize))
    }
    error?.let { failure ->
        LaunchedEffect(failure) { TopNotice.text = failure }
    }
}

@Composable
private fun TranscriptText(message: UiMessage, result: TdApi.SpeechRecognitionResult?) {
    val (text, pending) = com.pixelgram.desktop.telegram.speechText(result) ?: return
    androidx.compose.animation.AnimatedVisibility(transcriptsShown[message.key] == true, enter = com.pixelgram.desktop.ui.components.Motion.appear(), exit = com.pixelgram.desktop.ui.components.Motion.disappear()) {
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (pending) LocalContentColorAlpha() else androidx.compose.material3.LocalContentColor.current,
            modifier = Modifier.width(WaveWidth + 88.dp),
        )
    }
}

@Composable
private fun AudioContent(message: UiMessage, audio: TdApi.Audio, telegram: Telegram) {
    val key = message.key
    val active = AudioPlayer.current == key
    val title = audioTitle(audio)
    val cover = audio.albumCoverThumbnail?.file ?: audio.externalAlbumCovers?.firstOrNull()?.file
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PlayButton(key, message.chatId, title, audio.audio, telegram, audio, cover = cover, coverPath = com.pixelgram.desktop.core.CoverArt.path(audio))
        Column(Modifier.width(WaveWidth)) {
            val name = audio.title.ifBlank { audio.fileName.ifBlank { "Audio" } }
            EmojiText(name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (audio.performer.isNotBlank()) {
                EmojiText(audio.performer, style = MaterialTheme.typography.bodyMedium, color = LocalContentColorAlpha(), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            val total = "%d:%02d".format(audio.duration / 60, audio.duration % 60)
            Text(
                when {
                    active -> "%d:%02d / %s".format(AudioPlayer.position.toInt() / 60, AudioPlayer.position.toInt() % 60, total)
                    audio.performer.isNotBlank() || audio.title.isNotBlank() -> "0:00 / $total"
                    else -> "$total, ${formatSize(audio.audio?.size ?: 0)}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = LocalContentColorAlpha(),
                maxLines = 1,
            )
        }
    }
}

fun audioTitle(audio: TdApi.Audio): String =
    listOf(audio.performer, audio.title).filter { it.isNotBlank() }.joinToString(" – ")
        .ifBlank { audio.fileName.ifBlank { "Audio" } }

private fun waveform(data: ByteArray?): List<Float> {
    val bits = data ?: return List(Bars) { 0.15f }
    val values = (0 until bits.size * 8 / 5).map { i ->
        val bit = i * 5
        val byte = bit / 8
        val shift = bit % 8
        val raw = ((bits[byte].toInt() and 0xFF) or ((bits.getOrNull(byte + 1)?.toInt() ?: 0) and 0xFF shl 8)) shr shift
        (raw and 31) / 31f
    }
    if (values.isEmpty()) return List(Bars) { 0.15f }
    return List(Bars) { i -> values[i * values.size / Bars] }
}

private const val Bars = 36
private val WaveWidth = 190.dp
private val PlayerButton = 46.dp
private val CoverButton = 56.dp
private const val CoverScrim = 0.3f

@Composable
private fun CallContent(call: TdApi.MessageCall, outgoing: Boolean, date: Int) {
    val missed = call.discardReason is TdApi.CallDiscardReasonMissed
    val declined = call.discardReason is TdApi.CallDiscardReasonDeclined
    val title = when {
        outgoing && (missed || declined) -> "Canceled call"
        missed -> "Missed call"
        declined -> "Declined call"
        outgoing -> "Outgoing call"
        else -> "Incoming call"
    }.let { if (call.isVideo) it.replace("call", "video call") else it }
    val bad = !outgoing && (missed || declined)
    val arrow = when {
        outgoing && (missed || declined) -> Icons.AutoMirrored.Filled.CallMissedOutgoing
        outgoing -> Icons.AutoMirrored.Filled.CallMade
        bad -> Icons.AutoMirrored.Filled.CallMissed
        else -> Icons.AutoMirrored.Filled.CallReceived
    }
    val scheme = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.widthIn(min = 220.dp)) {
        Column(Modifier.weight(1f, fill = false)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(arrow, contentDescription = null, tint = if (bad) scheme.error else scheme.primary, modifier = Modifier.size(16.dp))
                Text(
                    formatTime(date) + if (call.duration > 0) ", " + callLength(call.duration) else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalContentColorAlpha(),
                )
            }
        }
        Spacer(Modifier.width(24.dp).weight(1f))
        Icon(if (call.isVideo) Icons.Filled.Videocam else Icons.Filled.Call, contentDescription = null, tint = scheme.primary)
    }
}

private fun callLength(seconds: Int): String = when {
    seconds >= 3600 -> "${seconds / 3600} h ${seconds % 3600 / 60} min"
    seconds >= 60 -> "${seconds / 60} min ${seconds % 60} s"
    else -> "$seconds s"
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PollContent(message: UiMessage, content: TdApi.MessagePoll, telegram: Telegram) {
    val poll = content.poll
    val scheme = MaterialTheme.colorScheme
    val voted = poll.options.any { it.isChosen }
    val results = poll.isClosed || voted
    val multiple = poll.allowsMultipleAnswers && poll.type !is TdApi.PollTypeQuiz
    val picked = remember(poll.id, voted) { androidx.compose.runtime.mutableStateListOf<Int>() }
    val startedOpen = remember(poll.id) { !results }
    val freshVote = startedOpen && results
    var showVoters by remember(poll.id) { mutableStateOf(false) }
    if (showVoters) PollVotersDialog(message.chatId, message.id, poll, telegram) { showVoters = false }
    Column(Modifier.widthIn(min = 260.dp, max = 360.dp).animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        EmojiText(poll.question.text, style = MaterialTheme.typography.titleSmall)
        content.description?.text?.takeIf { it.isNotBlank() }?.let { EmojiText(it, style = MaterialTheme.typography.bodyMedium) }
        Text(
            when {
                poll.isClosed -> "Final results"
                poll.type is TdApi.PollTypeQuiz -> if (poll.isAnonymous) "Anonymous quiz" else "Quiz"
                poll.isAnonymous -> "Anonymous poll"
                else -> "Public poll"
            },
            style = MaterialTheme.typography.bodySmall,
            color = LocalContentColorAlpha(),
        )
        poll.options.forEachIndexed { index, option ->
            if (results) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${option.votePercentage}%", style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(44.dp))
                        EmojiText(
                            option.text.text,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (option.isChosen) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        if (option.isChosen) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                    val target = option.votePercentage / 100f
                    val fill = remember(poll.id, index) { androidx.compose.animation.core.Animatable(if (freshVote) 0f else target) }
                    LaunchedEffect(target) {
                        fill.animateTo(target, androidx.compose.animation.core.tween(VoteWaveMs, easing = androidx.compose.animation.core.FastOutSlowInEasing))
                    }
                    LinearWavyProgressIndicator(
                        progress = { fill.value },
                        color = scheme.primary,
                        trackColor = scheme.primary.copy(alpha = 0.2f),
                        waveSpeed = 0.dp,
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    )
                }
            } else {
                val selected = index in picked
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            if (multiple) {
                                if (selected) picked.remove(index) else picked.add(index)
                            } else {
                                telegram.votePoll(message.chatId, message.id, intArrayOf(index))
                            }
                        },
                ) {
                    if (multiple) {
                        Checkbox(checked = selected, onCheckedChange = null, modifier = Modifier.padding(8.dp))
                    } else {
                        RadioButton(selected = false, onClick = null, modifier = Modifier.padding(8.dp))
                    }
                    EmojiText(option.text.text, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (poll.totalVoterCount == 1) "1 vote" else "${poll.totalVoterCount} votes",
                style = MaterialTheme.typography.bodySmall,
                color = LocalContentColorAlpha(),
                modifier = Modifier.weight(1f),
            )
            if (results && !poll.isAnonymous && poll.totalVoterCount > 0) {
                TextButton(onClick = { showVoters = true }) { Text("${com.pixelgram.desktop.core.tr("View votes")} (${poll.totalVoterCount})") }
            }
            when {
                !results && multiple -> TextButton(
                    onClick = { telegram.votePoll(message.chatId, message.id, picked.sorted().toIntArray()) },
                    enabled = picked.isNotEmpty(),
                ) { Text("Vote") }
                voted && !poll.isClosed && poll.type !is TdApi.PollTypeQuiz && poll.allowsRevoting -> TextButton(
                    onClick = { telegram.votePoll(message.chatId, message.id, IntArray(0)) },
                ) { Text("Retract vote") }
            }
        }
    }
}

private const val VoteWaveMs = 600

val MediaMaxWidth = 420.dp
private val MediaMaxHeight = 520.dp
private val MediaMinWidth = 160.dp
private val MediaMinHeight = 64.dp

fun mediaFrame(width: Int, height: Int, fallback: Float): DpSize {
    val ratio = if (width > 0 && height > 0) width.toFloat() / height else fallback
    var frameWidth = MediaMaxWidth
    var frameHeight = frameWidth / ratio
    if (frameHeight > MediaMaxHeight) {
        frameHeight = MediaMaxHeight
        frameWidth = (frameHeight * ratio).coerceAtLeast(MediaMinWidth)
    }
    return DpSize(frameWidth, frameHeight.coerceAtLeast(MediaMinHeight))
}

fun mediaFrameOf(message: UiMessage): DpSize? = when (val content = message.content) {
    is TdApi.MessageVideo -> mediaFrame(content.video.width, content.video.height, 16f / 9f)
    is TdApi.MessageAnimation -> mediaFrame(content.animation.width, content.animation.height, 16f / 9f)
    else -> if (message.photo != null) mediaFrame(message.photoWidth, message.photoHeight, 4f / 3f) else null
}

@Composable
fun MediaContent(message: UiMessage, telegram: Telegram, corner: Dp) {
    val content = message.content
    val (file, thumb, mini, duration, size) = when (content) {
        is TdApi.MessageVideo -> MediaInfo(content.video.video, content.video.thumbnail?.file, content.video.minithumbnail, content.video.duration, content.video.width to content.video.height)
        is TdApi.MessageAnimation -> MediaInfo(content.animation.animation, content.animation.thumbnail?.file, content.animation.minithumbnail, -1, content.animation.width to content.animation.height)
        else -> return
    }
    val gif = content is TdApi.MessageAnimation
    val autoplay = !message.sending && if (gif) PowerSaving.autoplayGifs else PowerSaving.autoplayVideos && ((file?.size ?: 0L) in 1..AutoplayVideoBytes)
    var started by remember(file?.id) { mutableStateOf(false) }
    LaunchedEffect(file?.id, autoplay, started) {
        if (started) telegram.download(file)
        else if (autoplay) {
            kotlinx.coroutines.delay(AutoplayDownloadDelayMs)
            telegram.download(file)
        }
    }
    val path = telegram.localPath(file)
    val inline = path != null && (autoplay || started)
    val open = {
        when (content) {
            is TdApi.MessageVideo -> VideoPlayer.open(telegram, content.video, message.text)
            is TdApi.MessageAnimation -> VideoPlayer.open(telegram, content.animation, message.text)
            else -> Unit
        }
    }
    val busy = started && path == null
    Box(
        Modifier
            .size(mediaFrame(size.first, size.second, 16f / 9f))
            .clip(RoundedCornerShape(corner))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable { if (inline || autoplay) open() else started = true },
        contentAlignment = Alignment.Center,
    ) {
        ThumbImage(thumb, mini, telegram, Modifier.fillMaxSize())
        if (inline && path != null) InlineVideo(path, Modifier.fillMaxSize())
        if (message.sending) {
            Box(Modifier.size(52.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)), contentAlignment = Alignment.Center) {
                TransferRing(telegram.progress(file), Color.White, { telegram.cancelSending(message) }, 44.dp)
            }
        } else if (!inline) {
            val progress = telegram.progress(file)
            val loading = path == null && (busy || (autoplay && progress != null))
            if (loading) {
                Box(Modifier.size(52.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)), contentAlignment = Alignment.Center) {
                    TransferRing(progress, Color.White, {
                        telegram.cancelDownload(file)
                        started = false
                    }, 44.dp)
                }
            } else {
                PlayBadge(false)
            }
            val total = file?.let { maxOf(it.size, it.expectedSize) } ?: 0L
            if (total > 0 && path == null) {
                SizePill(if (loading) "${formatSize((total * (progress ?: 0f)).toLong())} / ${formatSize(total)}" else formatSize(total), Modifier.align(Alignment.BottomStart).padding(8.dp))
            }
        }
        Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.45f),
            contentColor = Color.White,
            modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
        ) {
            Text(
                if (duration < 0) "GIF" else formatDuration(duration),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
    }
}

private data class MediaInfo(
    val file: TdApi.File?,
    val thumb: TdApi.File?,
    val mini: TdApi.Minithumbnail?,
    val duration: Int,
    val size: Pair<Int, Int>,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TransferRing(progress: Float?, color: Color, onCancel: (() -> Unit)?, size: Dp) {
    Box(
        Modifier.size(size).then(if (onCancel != null) Modifier.clip(CircleShape).clickable(onClick = onCancel) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        val shown by animateFloatAsState((progress ?: 0f).coerceIn(MinRingProgress, 1f), animationSpec = com.pixelgram.desktop.ui.components.Motion.effects())
        CircularWavyProgressIndicator(
            progress = { shown },
            modifier = Modifier.size(size),
            color = color,
            trackColor = color.copy(alpha = 0.25f),
            amplitude = { value -> if (value < RingFlattenFrom) 1f else ((1f - value) / (1f - RingFlattenFrom)).coerceIn(0f, 1f) },
        )
        if (onCancel != null) {
            Icon(Icons.Rounded.Close, contentDescription = "Cancel", tint = color, modifier = Modifier.size(size * 0.42f))
        }
    }
}

private const val RingFlattenFrom = 0.8f
private const val FileSwapScale = 0.6f
private const val RoundDecodeWidth = 480

object RoundPlayback {
    var current by mutableStateOf<Long?>(null)
}

private enum class FileState { Transfer, Remote, Local }
private const val MinRingProgress = 0.02f

@Composable
fun SizePill(text: String, modifier: Modifier = Modifier) {
    Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.45f), contentColor = Color.White, modifier = modifier) {
        Text(text, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
    }
}

@Composable
fun PlayBadge(busy: Boolean) {
    Box(Modifier.size(52.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)), contentAlignment = Alignment.Center) {
        if (busy) LoadingIndicator(Modifier.size(34.dp), color = Color.White) else
            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(30.dp))
    }
}

@Composable
fun BareContent(message: UiMessage, telegram: Telegram) {
    when (val content = message.content) {
        is TdApi.MessageSticker -> StickerView(
            content.sticker,
            telegram,
            StickerSize,
            Modifier.openPack(telegram, message.chatId, content.sticker),
            animate = PowerSaving.stickersInChat,
        )
        is TdApi.MessageAnimatedEmoji -> AnimatedEmojiView(message, content, telegram)
        is TdApi.MessageDice -> {
            val sticker = (content.finalState as? TdApi.DiceStickersRegular)?.sticker
            if (sticker != null) StickerView(sticker, telegram, StickerSize / 1.4f, animate = PowerSaving.stickersInChat) else
                Text("${content.emoji} ${content.value}", fontSize = 40.sp)
        }
        is TdApi.MessageVideoNote -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val note = content.videoNote
            val path = telegram.localPath(note.video)
            val progress = telegram.progress(note.video)
            val active = RoundPlayback.current == message.key
            val engine = if (active && path != null) {
                remember(path) { VideoEngine(path, loop = false, sound = true, maxWidth = RoundDecodeWidth).apply { start() } }
            } else {
                null
            }
            if (engine != null) {
                DisposableEffect(engine) { onDispose { engine.close() } }
                LaunchedEffect(engine.ended) { if (engine.ended) RoundPlayback.current = null }
            }
            val click = {
                when {
                    path == null && progress != null -> telegram.cancelDownload(note.video)
                    path == null -> telegram.download(note.video)
                    engine != null -> engine.toggle()
                    else -> {
                        AudioPlayer.stop()
                        RoundPlayback.current = message.key
                    }
                }
            }
            Box(Modifier.size(VideoNoteSize)) {
                Box(
                    Modifier.fillMaxSize().clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHighest).clickable(onClick = click),
                    contentAlignment = Alignment.Center,
                ) {
                    ThumbImage(note.thumbnail?.file, note.minithumbnail, telegram, Modifier.fillMaxSize())
                    if (engine != null) VideoFrame(engine, Modifier.fillMaxSize())
                    if (engine != null && engine.duration > 0) {
                        val fraction = (engine.position.toFloat() / engine.duration).coerceIn(0f, 1f)
                        val paused = !engine.playing
                        CircularWavyProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier.fillMaxSize().padding(4.dp),
                            color = Color.White,
                            trackColor = if (paused) Color.White.copy(alpha = 0.3f) else Color.Transparent,
                            amplitude = { if (paused) 1f else 0f },
                            waveSpeed = 0.dp,
                        )
                    }
                    when {
                        progress != null -> Box(Modifier.size(52.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)), contentAlignment = Alignment.Center) {
                            TransferRing(progress, Color.White, { telegram.cancelDownload(note.video) }, 44.dp)
                        }
                        path == null -> Box(Modifier.size(52.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.ArrowDownward, contentDescription = "Download", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        engine == null -> PlayBadge(false)
                        !engine.playing -> PlayBadge(false)
                    }
                }
                TranscribeButton(
                    message,
                    note.speechRecognitionResult,
                    telegram,
                    Modifier.align(Alignment.BottomEnd).padding(end = 0.dp, bottom = 27.dp),
                )
            }
            TranscriptText(message, note.speechRecognitionResult)
        }
        is TdApi.MessageTonWalletTransfer -> TonTransferContent(message, content)
        else -> Unit
    }
}

@Composable
fun GiftCard(message: UiMessage, telegram: Telegram, modifier: Modifier = Modifier) {
    val content = message.content
    var details by remember(message.id) { mutableStateOf(false) }
    if (details) GiftDetailsDialog(message, telegram) { details = false }
    val sticker: TdApi.Sticker?
    val title: String
    val subtitle: String
    when (content) {
        is TdApi.MessageGift -> {
            sticker = content.gift.sticker
            val other = if (message.isOutgoing) content.receiverId else content.senderId
            val name = telegram.senderTitle(other)
            title = when {
                name.isBlank() -> "Gift"
                message.isOutgoing -> "Gift for $name"
                else -> com.pixelgram.desktop.core.tr("Gift from {name}").replace("{name}", name)
            }
            subtitle = stars(content.gift.starCount)
        }
        is TdApi.MessageUpgradedGift -> {
            sticker = content.gift.model?.sticker
            title = "${content.gift.title} #${content.gift.number}"
            subtitle = "Collectible gift"
        }
        is TdApi.MessageGiftedStars -> {
            sticker = content.sticker
            title = stars(content.starCount)
            subtitle = paidPrice(content.currency, content.amount, content.cryptocurrency, content.cryptocurrencyAmount)?.let { "Gift · $it" } ?: "Gift"
        }
        is TdApi.MessageGiftedPremium -> {
            sticker = content.sticker
            title = "Telegram Premium"
            val length = if (content.monthCount > 0) "for ${content.monthCount} months" else "for ${content.dayCount} days"
            subtitle = paidPrice(content.currency, content.amount, content.cryptocurrency, content.cryptocurrencyAmount)?.let { "$length · $it" } ?: length
        }
        else -> return
    }
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.width(GiftWidth),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            StickerView(sticker, telegram, 120.dp)
            EmojiText(title, style = MaterialTheme.typography.titleMedium.copy(textAlign = TextAlign.Center))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = LocalContentColorAlpha())
            if (message.text.isNotBlank()) {
                EmojiText(message.text, style = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Center))
            }
            FilledTonalButton(onClick = { details = true }) { Text("View") }
        }
    }
}

fun giftServiceText(message: UiMessage, telegram: Telegram): String? = when (val content = message.content) {
    is TdApi.MessageGift ->
        if (message.isOutgoing) "You sent a gift for ${stars(content.gift.starCount)}"
        else com.pixelgram.desktop.core.tr("{name} sent you a gift for {stars}").replace("{name}", telegram.senderTitle(content.senderId)).replace("{stars}", stars(content.gift.starCount))
    is TdApi.MessageUpgradedGift -> "Collectible gift"
    is TdApi.MessageGiftedStars -> {
        val paid = paidPrice(content.currency, content.amount, content.cryptocurrency, content.cryptocurrencyAmount)?.let { " for $it" }.orEmpty()
        if (message.isOutgoing) "You gifted ${stars(content.starCount)}$paid" else "You received ${stars(content.starCount)}$paid"
    }
    is TdApi.MessageGiftedPremium -> {
        val paid = paidPrice(content.currency, content.amount, content.cryptocurrency, content.cryptocurrencyAmount)?.let { " for $it" }.orEmpty()
        if (message.isOutgoing) "You gifted Telegram Premium$paid" else "You received Telegram Premium$paid"
    }
    else -> null
}

val StickerSize = 180.dp
internal val VideoNoteSize = 220.dp
private val GiftWidth = 240.dp

@Composable
private fun PaidMediaContent(content: TdApi.MessagePaidMedia, telegram: Telegram) {
    val media = content.media.firstOrNull()
    val (width, height) = when (media) {
        is TdApi.PaidMediaPreview -> media.width to media.height
        is TdApi.PaidMediaPhoto -> (media.photo.sizes.lastOrNull()?.width ?: 1) to (media.photo.sizes.lastOrNull()?.height ?: 1)
        is TdApi.PaidMediaVideo -> media.video.width to media.video.height
        else -> 1 to 1
    }
    val ratio = if (width > 0 && height > 0) (width.toFloat() / height).coerceIn(0.5f, 2f) else 1f
    val locked = media is TdApi.PaidMediaPreview || media == null
    Box(
        Modifier.widthIn(max = PaidMediaWidth).fillMaxWidth().aspectRatio(ratio).clip(MaterialTheme.shapes.large),
        contentAlignment = Alignment.Center,
    ) {
        when (media) {
            is TdApi.PaidMediaPhoto -> ThumbImage(media.photo.sizes.lastOrNull()?.photo, media.photo.minithumbnail, telegram, Modifier.fillMaxSize())
            is TdApi.PaidMediaVideo -> ThumbImage(media.video.thumbnail?.file, media.video.minithumbnail, telegram, Modifier.fillMaxSize())
            is TdApi.PaidMediaPreview -> {
                val mini = remember(media.minithumbnail) {
                    media.minithumbnail?.data?.let { runCatching { SkiaImage.makeFromEncoded(it).use { image -> image.toComposeImageBitmap() } }.getOrNull() }
                }
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerHighest))
                if (mini != null) {
                    Image(
                        mini,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().blur(PaidBlur, androidx.compose.ui.draw.BlurredEdgeTreatment.Rectangle),
                    )
                }
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.scrim.copy(alpha = PaidScrimAlpha)))
            }
            else -> Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerHighest))
        }
        if (locked) {
            Surface(
                shape = androidx.compose.foundation.shape.CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = PaidPillAlpha),
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                val label = com.pixelgram.desktop.core.tr("Unlock for {star} {n}").replace("{n}", content.starCount.toString())
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(label.substringBefore("{star}").trimEnd(), style = MaterialTheme.typography.labelLarge)
                    androidx.compose.foundation.Image(com.pixelgram.desktop.ui.icons.TelegramStar, contentDescription = null, modifier = Modifier.padding(horizontal = 4.dp).size(16.dp))
                    Text(label.substringAfter("{star}").trimStart(), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        if (content.media.size > 1) {
            Text(
                "1/${content.media.size}",
                style = MaterialTheme.typography.labelMedium,
                color = androidx.compose.ui.graphics.Color.White,
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.4f), androidx.compose.foundation.shape.CircleShape)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
    }
}

private val PaidMediaWidth = 360.dp
private val PaidBlur = 24.dp
private const val PaidScrimAlpha = 0.18f
private const val PaidPillAlpha = 0.9f
