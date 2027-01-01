package com.pixelgram.desktop.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tanh
import androidx.compose.ui.input.pointer.isSecondaryPressed
import com.pixelgram.desktop.ui.icons.outlined.FavoriteBorder
import com.pixelgram.desktop.ui.icons.filled.Favorite
import com.pixelgram.desktop.ui.components.expressive.Slider
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.ripple
import androidx.compose.material3.LocalContentColor
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import com.pixelgram.desktop.ui.icons.TrackNote
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.pixelgram.desktop.ui.icons.Icons
import com.pixelgram.desktop.ui.icons.RepeatOne
import com.pixelgram.desktop.ui.icons.OpenInFull
import com.pixelgram.desktop.ui.icons.automirrored.filled.VolumeOff
import com.pixelgram.desktop.ui.icons.automirrored.filled.VolumeUp
import com.pixelgram.desktop.ui.icons.filled.Close
import com.pixelgram.desktop.ui.icons.filled.MoreVert
import com.pixelgram.desktop.ui.icons.outlined.Timer
import com.pixelgram.desktop.ui.icons.filled.Repeat
import com.pixelgram.desktop.ui.icons.rounded.SkipNext
import com.pixelgram.desktop.ui.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import com.pixelgram.desktop.ui.components.expressive.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.pixelgram.desktop.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pixelgram.desktop.core.AudioPlayer
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.telegram.UiMessage
import it.tdlight.jni.TdApi

enum class RepeatMode { Off, All, One }

class QueueTrack(val key: Long, val audio: TdApi.Audio?, val title: String, val performer: String, val message: UiMessage?)

object AudioQueue {
    var pending by mutableStateOf<UiMessage?>(null)
    var pendingTrack by mutableStateOf<TdApi.Audio?>(null)
    var playlist by mutableStateOf<List<TdApi.Audio>>(emptyList())
    var custom by mutableStateOf<List<UiMessage>?>(null)
    var playlistOwner by mutableStateOf(0L)
    var shuffle by mutableStateOf(false)
    var repeatMode by mutableStateOf(RepeatMode.Off)
        private set

    fun cycleRepeat() {
        repeatMode = RepeatMode.entries[(repeatMode.ordinal + 1) % RepeatMode.entries.size]
        AudioPlayer.repeat = repeatMode == RepeatMode.One
    }

    fun trackTitle(audio: TdApi.Audio): String =
        listOf(audio.performer, audio.title).filter { it.isNotBlank() }.joinToString(" – ").ifBlank { audio.fileName }

    var direction by androidx.compose.runtime.mutableIntStateOf(1)

    fun move(telegram: Telegram, key: Long, direction: Int) {
        this.direction = if (direction < 0) -1 else 1
        val index = playlist.indexOfFirst { it.audio.id.toLong() == key }
        if (index < 0) return step(telegram, key, direction)
        val next = pick(playlist, index, direction) ?: return
        pendingTrack = next
        telegram.download(next.audio)
    }

    fun file(message: UiMessage): TdApi.File? = when (val content = message.content) {
        is TdApi.MessageAudio -> content.audio.audio
        is TdApi.MessageVoiceNote -> content.voiceNote.voice
        else -> null
    }

    fun title(message: UiMessage): String = when (val content = message.content) {
        is TdApi.MessageAudio -> audioTitle(content.audio)
        else -> "Voice message"
    }

    private var lastChatList: List<UiMessage> = emptyList()

    private fun chatList(telegram: Telegram, key: Long): List<UiMessage> {
        custom?.takeIf { list -> list.any { it.key == key } }?.let { return it }
        val all = telegram.messages(AudioPlayer.chatId)
        val kind = all.firstOrNull { it.key == key }?.content?.javaClass
            ?: return lastChatList.takeIf { list -> list.any { it.key == key } } ?: emptyList()
        return all.filter { it.content?.javaClass == kind && file(it) != null }.reversed().also { lastChatList = it }
    }

    fun step(telegram: Telegram, key: Long, direction: Int) {
        val list = chatList(telegram, key)
        val index = list.indexOfFirst { it.key == key }
        if (index < 0) return
        val next = pick(list, index, direction) ?: return
        pending = next
        telegram.download(file(next))
    }

    private fun <T> pick(list: List<T>, index: Int, direction: Int): T? {
        if (shuffle && direction > 0 && list.size > 1) return list.filterIndexed { i, _ -> i != index }.random()
        list.getOrNull(index + direction)?.let { return it }
        return if (repeatMode == RepeatMode.All) list.getOrNull(if (direction > 0) 0 else list.lastIndex) else null
    }

    fun tracks(telegram: Telegram): List<QueueTrack> {
        val key = AudioPlayer.current ?: return emptyList()
        if (playlist.any { it.audio.id.toLong() == key }) {
            return playlist.map { QueueTrack(it.audio.id.toLong(), it, it.title.ifBlank { it.fileName }, it.performer, null) }
        }
        val list = chatList(telegram, key).map { message ->
            val audio = (message.content as? TdApi.MessageAudio)?.audio
            QueueTrack(message.key, audio, audio?.let { it.title.ifBlank { it.fileName } } ?: title(message), audio?.performer.orEmpty(), message)
        }
        if (list.isNotEmpty()) return list
        val audio = AudioPlayer.audio
        return listOf(QueueTrack(key, audio, audio?.title?.ifBlank { null } ?: AudioPlayer.title, audio?.performer.orEmpty(), null))
    }

    fun reorder(telegram: Telegram, from: Int, to: Int) {
        val key = AudioPlayer.current ?: return
        if (playlist.any { it.audio.id.toLong() == key }) {
            playlist = playlist.toMutableList().apply { add(to, removeAt(from)) }
            return
        }
        custom = chatList(telegram, key).toMutableList().apply { add(to, removeAt(from)) }
    }

    fun playAt(telegram: Telegram, track: QueueTrack) {
        val message = track.message
        if (message != null) {
            pending = message
            telegram.download(file(message))
        } else if (track.audio != null) {
            pendingTrack = track.audio
            telegram.download(track.audio.audio)
        }
    }
}

@Composable
fun AudioQueueEffects(telegram: Telegram) {
    val pending = AudioQueue.pending
    LaunchedEffect(pending?.key) {
        val message = pending ?: return@LaunchedEffect
        val file = AudioQueue.file(message)
        val path = awaitStream(telegram, file) ?: return@LaunchedEffect
        if (AudioQueue.pending?.key != message.key) return@LaunchedEffect
        AudioQueue.pending = null
        AudioPlayer.play(message.key, path, AudioQueue.title(message), message.chatId, (message.content as? TdApi.MessageAudio)?.audio) { telegram.isDownloaded(file) }
    }
    val track = AudioQueue.pendingTrack
    LaunchedEffect(track?.audio?.id) {
        val next = track ?: return@LaunchedEffect
        val path = awaitStream(telegram, next.audio) ?: return@LaunchedEffect
        if (AudioQueue.pendingTrack?.audio?.id != next.audio.id) return@LaunchedEffect
        AudioQueue.pendingTrack = null
        AudioPlayer.play(next.audio.id.toLong(), path, AudioQueue.trackTitle(next), 0L, next) { telegram.isDownloaded(next.audio) }
    }
    DisposableEffect(telegram) {
        AudioPlayer.onFinished = { key -> AudioQueue.move(telegram, key, 1) }
        onDispose { AudioPlayer.onFinished = null }
    }
}

@Composable
fun MiniPlayer(telegram: Telegram, compact: Boolean = false) {
    LaunchedEffect(telegram, telegram.me?.id) { telegram.loadMyProfileAudios() }
    AnimatedVisibility(
        visible = (AudioPlayer.current != null || AudioQueue.pending != null) && !(FullPlayer.open && AudioPlayer.current != null),
        enter = expandVertically(com.pixelgram.desktop.ui.components.Motion.spatial()) + fadeIn(com.pixelgram.desktop.ui.components.Motion.effects()),
        exit = shrinkVertically(com.pixelgram.desktop.ui.components.Motion.fastSpatial()) + fadeOut(com.pixelgram.desktop.ui.components.Motion.fastEffects()),
    ) {
        val key = AudioPlayer.current
        var menu by remember { mutableStateOf(false) }
        val audio = AudioPlayer.audio
        val title = audio?.title?.ifBlank { audio.fileName } ?: AudioPlayer.title
        val performer = audio?.performer.orEmpty()
        val (cover, mini) = coverFile(audio)
        LaunchedEffect(cover?.id) { telegram.download(cover) }
        val path = com.pixelgram.desktop.core.CoverArt.path(audio) ?: telegram.localPath(cover)
        val fallback = if (audio != null && path == null && mini == null && touchWizEnabled(audio)) touchWizBitmap(audio, telegram, true) else null
        val seed by produceState<Color?>(null, path, fallback) { value = coverPalette(path, fallback)?.lastOrNull() }
        val dark = MaterialTheme.colorScheme.surface.luminance() < .5f
        val style = com.pixelgram.desktop.ui.theme.LocalAppSettings.current?.colorStyle?.value ?: com.pixelgram.desktop.ui.theme.ColorStyle.TonalSpot
        val themed = remember(seed, dark, style) { seed?.let { com.pixelgram.desktop.ui.theme.schemeFromSeed(it.toArgb(), dark, style) } }
        val accent by animateColorAsState(themed?.primary ?: MaterialTheme.colorScheme.primary, label = "mini-accent")
        val secondary by animateColorAsState(themed?.onSurfaceVariant ?: MaterialTheme.colorScheme.onSurfaceVariant, label = "mini-secondary")
        val surfaceTint by animateColorAsState(if (themed != null) accent.copy(alpha = if (dark) SurfaceTintDark else SurfaceTintLight) else Color.Transparent, label = "mini-surface")
        val scope = rememberCoroutineScope()
        val density = androidx.compose.ui.platform.LocalDensity.current
        val full = with(density) { BarHeight.toPx() }
        val swipe = remember { Animatable(0f) }
        val shrink = full * ShrinkShare * tanh(swipe.value / (3f * full * ShrinkShare))
        Box(
            Modifier
                .padding(horizontal = if (compact) 0.dp else 12.dp, vertical = 4.dp)
                .fillMaxWidth()
                .height(BarHeight - with(density) { shrink.toDp() })
                .clip(RoundedCornerShape(CapsuleRadius))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .graphicsLayer {
                    alpha = 1f - (shrink / (full * ShrinkShare)).coerceIn(0f, 1f) * 0.35f
                    clip = true
                }
                .background(surfaceTint)
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                if (swipe.value > CloseDistance.toPx()) stopMiniPlayer()
                                swipe.animateTo(0f, spring(dampingRatio = 0.8f, stiffness = 400f))
                            }
                        },
                        onDragCancel = { scope.launch { swipe.animateTo(0f) } },
                    ) { change, amount ->
                        change.consume()
                        scope.launch { swipe.snapTo((swipe.value - amount).coerceAtLeast(0f)) }
                    }
                }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.type == androidx.compose.ui.input.pointer.PointerEventType.Press && event.buttons.isSecondaryPressed) {
                                menu = true
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
                }
                .clickable { FullPlayer.open = true },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (compact) Arrangement.Center else Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize().padding(start = if (compact) 0.dp else 6.dp, end = if (compact) 0.dp else 3.dp),
            ) {
                if (!compact) {
                    AnimatedContent(key, transitionSpec = {
                        (fadeIn() + androidx.compose.animation.scaleIn(initialScale = .7f)) togetherWith
                            (fadeOut() + androidx.compose.animation.scaleOut(targetScale = .7f))
                    }) { id ->
                        val art = remember(id) { audio }
                        MiniCover(telegram, art)
                    }
                    AnimatedContent(
                        targetState = title to performer,
                        transitionSpec = {
                            val up = AudioQueue.direction
                            (slideInVertically { it * up } + fadeIn()) togetherWith (slideOutVertically { -it * up } + fadeOut())
                        },
                        modifier = Modifier.weight(1f),
                        label = "mini-title",
                    ) { (title, performer) ->
                        Column {
                            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (performer.isNotBlank()) Text(performer, style = MaterialTheme.typography.bodySmall, color = secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val short = AudioPlayer.duration < 600f
                    if (!compact && short) {
                        Slot(accent, onClick = { key?.let { AudioQueue.move(telegram, it, -1) } }) {
                            Icon(Icons.Rounded.SkipPrevious, "Previous", tint = accent, modifier = Modifier.size(20.dp))
                        }
                    }
                    OrbitSeek(Modifier.size(SlotSize), key?.let(AudioPlayer::progress) ?: 0f, AudioPlayer::seekCurrent, AudioPlayer.duration > 0f) { progress ->
                        Slot(accent, onClick = AudioPlayer::pauseOrResume) {
                            ProgressRing(progress, AudioPlayer.playing, accent)
                            PlayPauseMorph(AudioPlayer.playing, 18.dp, accent)
                        }
                    }
                    val close by animateFloatAsState(if (AudioPlayer.playing) 0f else 1f, spring(dampingRatio = 0.8f, stiffness = 380f), label = "mini-close")
                    val closeColor = lerp(accent, secondary, close)
                    if (!compact) Slot(closeColor, onClick = { if (AudioPlayer.playing) key?.let { AudioQueue.move(telegram, it, 1) } else stopMiniPlayer() }) {
                        Icon(
                            Icons.Rounded.SkipNext,
                            if (AudioPlayer.playing) "Next" else null,
                            tint = accent,
                            modifier = Modifier.size(20.dp).graphicsLayer {
                                alpha = (1f - close).coerceIn(0f, 1f)
                                rotationZ = close * 90f
                                scaleX = 1f - 0.4f * close
                                scaleY = 1f - 0.4f * close
                            },
                        )
                        Icon(
                            Icons.Filled.Close,
                            if (!AudioPlayer.playing) "Close" else null,
                            tint = secondary,
                            modifier = Modifier.size(20.dp).graphicsLayer {
                                alpha = close.coerceIn(0f, 1f)
                                rotationZ = (1f - close) * 90f
                                scaleX = 0.6f + 0.4f * close
                                scaleY = 0.6f + 0.4f * close
                            },
                        )
                    }
                }
            }
            MiniOverflow(telegram, menu, onDismiss = { menu = false })
        }
    }
}

private fun stopMiniPlayer() {
    AudioQueue.pending = null
    FullPlayer.open = false
    AudioPlayer.stop()
}

@Composable
private fun Slot(color: Color, onClick: () -> Unit, content: @Composable () -> Unit) {
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val radius by androidx.compose.animation.core.animateDpAsState(if (pressed) 10.dp else SlotRadius, spring(dampingRatio = 0.6f, stiffness = 600f), label = "slot")
    Box(
        Modifier
            .size(SlotSize)
            .padding(SlotInset)
            .clip(RoundedCornerShape(radius))
            .background(color.copy(alpha = if (pressed) 0.18f else 0f))
            .clickable(interaction, ripple(), onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun ProgressRing(progress: Float, playing: Boolean, color: Color, box: androidx.compose.ui.unit.Dp = RingBox) {
    val wave = remember { Animatable(if (playing) 1f else 0f) }
    LaunchedEffect(playing) { wave.animateTo(if (playing) 1f else 0f, spring(dampingRatio = 1f, stiffness = 200f)) }
    var phase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(playing) {
        var last = 0L
        while (playing) {
            withFrameNanos { now ->
                if (last != 0L) phase = (phase + (now - last) / 1_000_000_000f * WaveSpeed * 2f * PI.toFloat()) % (2000f * PI.toFloat())
                last = now
            }
        }
    }
    val shown by animateFloatAsState(progress.coerceIn(0f, 1f), androidx.compose.animation.core.tween(300), label = "ring")
    Canvas(Modifier.size(box)) {
        val radius = (box / 2f - 2.dp).toPx()
        val stroke = RingStroke.toPx()
        val center = Offset(size.width / 2f, size.height / 2f)
        val circumference = radius * 2f * PI.toFloat()
        if (shown < 1f) {
            val gap = if (shown > 0f) (2.dp.toPx() + stroke) / circumference * 360f else 0f
            val sweep = (1f - shown) * 360f - gap * 2f
            if (sweep > 0f) {
                drawArc(color.copy(alpha = TrackAlpha), shown * 360f - 90f + gap, sweep, false, Offset(center.x - radius, center.y - radius), Size(radius * 2, radius * 2), style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
        if (shown <= 0f) return@Canvas
        val edge = when {
            shown < 0.1f -> shown / 0.1f
            shown > 0.9f -> (1f - shown) / 0.1f
            else -> 1f
        }
        val amp = 1.dp.toPx() * wave.value * edge.coerceIn(0f, 1f)
        if (amp < 0.25f) {
            drawArc(color, -90f, shown * 360f, false, Offset(center.x - radius, center.y - radius), Size(radius * 2, radius * 2), style = Stroke(stroke, cap = StrokeCap.Round))
        } else {
            val length = circumference * shown
            val wavelength = 11.dp.toPx()
            val steps = maxOf(2, (length / 1.dp.toPx()).toInt())
            val path = Path()
            for (i in 0..steps) {
                val along = i * length / steps
                val angle = along / radius - PI.toFloat() / 2f
                val r = radius + sin(along / wavelength * 2f * PI.toFloat() + phase) * amp
                val x = center.x + cos(angle) * r
                val y = center.y + sin(angle) * r
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, color, style = Stroke(stroke, cap = StrokeCap.Round))
        }
    }
}

private val BarHeight = 48.dp
private val CoverSize = 36.dp
private val CoverRadius = 18.dp
private val CapsuleRadius = 24.dp
private val SlotSize = 36.dp
private val SlotInset = 0.dp
private val SlotRadius = 15.dp
private val RingBox = 34.dp
private val RingStroke = 2.5.dp
private val CloseDistance = 40.dp
private const val ShrinkShare = 0.3f
private const val TrackAlpha = 0.3f
private const val WaveSpeed = 7f / 11f
private const val SurfaceTintDark = 0.12f
private const val SurfaceTintLight = 0.08f

private fun speedLabel(speed: Float) = when (speed) {
    1f -> "1X"
    1.5f -> "1.5X"
    else -> "2X"
}

private val SeekHeight = 8.dp

private enum class Control { Previous, Play, Next }

@Composable
internal fun MorphControls(
    playing: Boolean,
    onPrevious: () -> Unit,
    onPlay: () -> Unit,
    onNext: () -> Unit,
    scale: Float = ControlScale,
    gap: androidx.compose.ui.unit.Dp = ControlGap,
    iconSize: androidx.compose.ui.unit.Dp = 22.dp,
    playIcon: androidx.compose.ui.unit.Dp = 26.dp,
    wide: Boolean = false,
    cookie: Boolean = false,
    ring: Float = 0f,
    fraction: Float = 0f,
    onSeek: (Float) -> Unit = {},
    onHold: ((Int) -> Unit)? = null,
) {
    val sources = remember { Control.entries.associateWith { MutableInteractionSource() } }
    val pressed = Control.entries.firstOrNull { sources.getValue(it).collectIsPressedAsState().value }
    var held by remember { mutableStateOf(0) }
    val holding = when (pressed) {
        Control.Previous -> -1
        Control.Next -> 1
        else -> 0
    }
    LaunchedEffect(holding) {
        if (onHold == null) return@LaunchedEffect
        if (holding != 0) {
            kotlinx.coroutines.delay(HoldDelayMs)
            held = holding
            onHold(holding)
        } else if (held != 0) {
            onHold(0)
        }
    }
    val release: (() -> Unit) -> () -> Unit = { action ->
        {
            if (held != 0) {
                held = 0
                onHold?.invoke(0)
            } else {
                action()
            }
        }
    }
    val sideWidth = { me: Control ->
        when (pressed) {
            me -> if (cookie) 80f else 76f
            Control.Play -> if (cookie) 54f else 58f
            else -> 64f
        }
    }
    val playWidth = when (pressed) {
        Control.Play -> 100f
        Control.Previous, Control.Next -> 80f
        else -> 88f
    } + if (wide) 44f else 0f
    val scheme = MaterialTheme.colorScheme
    Row(horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
        MorphButton(
            width = sideWidth(Control.Previous),
            height = 64f,
            radius = if (!cookie && pressed == Control.Previous) 18f else 32f,
            colors = scheme.secondaryContainer to scheme.onSecondaryContainer,
            source = sources.getValue(Control.Previous),
            onClick = release(onPrevious),
            scale = scale,
        ) { Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(iconSize)) }
        if (cookie) {
            CookiePlayButton(playing, scale, sources.getValue(Control.Play), onPlay, fraction, onSeek, holding != 0, ring)
        } else MorphButton(
            width = playWidth,
            height = 88f,
            radius = when {
                pressed == Control.Play -> 20f
                playing -> 28f
                else -> 44f
            },
            colors = scheme.primary to scheme.onPrimary,
            source = sources.getValue(Control.Play),
            onClick = onPlay,
            scale = scale,
        ) { PlayPauseMorph(playing, playIcon) }
        MorphButton(
            width = sideWidth(Control.Next),
            height = 64f,
            radius = if (!cookie && pressed == Control.Next) 18f else 32f,
            colors = scheme.secondaryContainer to scheme.onSecondaryContainer,
            source = sources.getValue(Control.Next),
            onClick = release(onNext),
            scale = scale,
        ) { Icon(Icons.Rounded.SkipNext, contentDescription = "Next", modifier = Modifier.size(iconSize)) }
    }
}

@Composable
private fun MorphButton(
    width: Float,
    height: Float,
    radius: Float,
    colors: Pair<Color, Color>,
    source: MutableInteractionSource,
    onClick: () -> Unit,
    scale: Float = ControlScale,
    content: @Composable () -> Unit,
) {
    val shownWidth by animateFloatAsState(width, spring(dampingRatio = 1f, stiffness = 700f))
    val shownRadius by animateFloatAsState(radius, spring(dampingRatio = 0.55f, stiffness = 520f))
    Box(
        Modifier
            .size((shownWidth * scale).dp, (height * scale).dp)
            .clip(RoundedCornerShape((shownRadius * scale).coerceAtLeast(0f).dp))
            .background(colors.first)
            .playerSparkles(source, colors.second)
            .clickable(interactionSource = source, indication = ripple(), onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.second) { content() }
    }
}

@Composable
private fun PlayPauseIcon(playing: Boolean) = PlayPauseMorph(playing, 26.dp)

@Composable
fun PlayPauseMorph(playing: Boolean, size: androidx.compose.ui.unit.Dp, tint: Color = LocalContentColor.current, turn: Float = MorphTurn) {
    val alt by animateFloatAsState(if (playing) 1f else 0f, spring(dampingRatio = 0.7f, stiffness = 480f))
    Box(contentAlignment = Alignment.Center) {
        Icon(
            com.pixelgram.desktop.ui.icons.rounded.playArrowSymbol,
            contentDescription = if (playing) null else "Play",
            tint = tint,
            modifier = Modifier.size(size).graphicsLayer {
                alpha = (1f - alt * 1.6f).coerceIn(0f, 1f)
                rotationZ = turn * alt
                scaleX = 1f - 0.3f * alt
                scaleY = 1f - 0.3f * alt
            },
        )
        Icon(
            com.pixelgram.desktop.ui.icons.rounded.pauseSymbol,
            contentDescription = if (playing) "Pause" else null,
            tint = tint,
            modifier = Modifier.size(size).graphicsLayer {
                alpha = ((alt - 0.35f) * 1.6f).coerceIn(0f, 1f)
                rotationZ = -turn * (1f - alt)
                scaleX = 0.7f + 0.3f * alt
                scaleY = 0.7f + 0.3f * alt
            },
        )
    }
}

private const val MorphTurn = 45f

private const val ControlScale = 0.5f
private const val HoldDelayMs = 400L
private val ControlGap = 4.dp

private const val WaveSettleMs = 420
private val MiniVolumeWidth = 96.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WavySeekBar(fraction: Float, onSeek: (Float) -> Unit, modifier: Modifier = Modifier, playing: Boolean = true, duration: Float = 0f) {
    var drag by remember { mutableStateOf<Float?>(null) }
    val amplitude = remember { androidx.compose.animation.core.Animatable(if (playing) 1f else 0f) }
    var phase by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    val active = playing && drag == null
    LaunchedEffect(active) {
        amplitude.animateTo(if (active) 1f else 0f, androidx.compose.animation.core.tween(WaveSettleMs, easing = androidx.compose.animation.core.FastOutSlowInEasing))
    }
    LaunchedEffect(active) {
        var last = 0L
        while (active || amplitude.value > 0.001f) {
            androidx.compose.runtime.withFrameNanos { now ->
                if (last != 0L) phase += (now - last) / 1_000_000_000f * WaveCyclesPerSecond * amplitude.value
                last = now
            }
        }
    }
    var anchorFraction by remember { androidx.compose.runtime.mutableFloatStateOf(fraction) }
    var anchorTime by remember { androidx.compose.runtime.mutableLongStateOf(System.nanoTime()) }
    var nowTime by remember { androidx.compose.runtime.mutableLongStateOf(System.nanoTime()) }
    if (fraction != anchorFraction) {
        anchorFraction = fraction
        anchorTime = System.nanoTime()
    }
    LaunchedEffect(playing, duration) {
        while (playing && duration > 0f) androidx.compose.runtime.withFrameNanos { nowTime = System.nanoTime() }
    }
    val extrapolated = if (playing && duration > 0f) anchorFraction + ((nowTime - anchorTime).coerceIn(0L, MaxExtrapolationNanos) / 1_000_000_000f) / duration else anchorFraction
    val colors = MaterialTheme.colorScheme
    val shown = (drag ?: extrapolated).coerceIn(0f, 1f)
    Box(modifier.height(28.dp)) {
        androidx.compose.foundation.Canvas(
            Modifier
                .matchParentSize()
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val down = awaitPointerEvent()
                            val first = down.changes.firstOrNull { it.pressed } ?: continue
                            var at = (first.position.x / size.width).coerceIn(0f, 1f)
                            drag = at
                            first.consume()
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull() ?: break
                                at = (change.position.x / size.width).coerceIn(0f, 1f)
                                drag = at
                                change.consume()
                                if (!change.pressed) break
                            }
                            onSeek(at)
                            drag = null
                        }
                    }
                },
        ) {
            val mid = size.height / 2f
            val stroke = 4.dp.toPx()
            val gap = 5.dp.toPx()
            val x = size.width * shown
            val amp = 3.dp.toPx() * amplitude.value
            val wavelength = 30.dp.toPx()
            val end = (x - gap).coerceAtLeast(0f)
            if (end > stroke / 2) {
                val path = androidx.compose.ui.graphics.Path()
                var px = stroke / 2
                path.moveTo(px, mid + amp * kotlin.math.sin((px / wavelength + phase) * 2f * kotlin.math.PI.toFloat()))
                while (px < end) {
                    px = (px + 1f).coerceAtMost(end)
                    path.lineTo(px, mid + amp * kotlin.math.sin((px / wavelength + phase) * 2f * kotlin.math.PI.toFloat()))
                }
                drawPath(path, colors.primary, style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = StrokeCap.Round))
            }
            val rest = x + gap
            if (rest < size.width - stroke / 2) {
                drawLine(colors.secondaryContainer, Offset(rest, mid), Offset(size.width - stroke / 2, mid), stroke, StrokeCap.Round)
            }
            drawCircle(colors.primary, stroke / 2, Offset(size.width - stroke / 2, mid))
            val thumb = if (drag != null) 6.dp.toPx() else 4.dp.toPx()
            drawRoundRect(
                colors.primary,
                topLeft = Offset(x - thumb / 2, mid - 11.dp.toPx()),
                size = androidx.compose.ui.geometry.Size(thumb, 22.dp.toPx()),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(thumb / 2),
            )
        }
        val label = drag
        if (label != null && duration > 0f) {
            androidx.compose.ui.layout.Layout(
                content = {
                    Surface(shape = CircleShape, color = colors.inverseSurface, contentColor = colors.inverseOnSurface, shadowElevation = 4.dp) {
                        Text(formatDuration((label * duration).toInt()), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                },
                modifier = Modifier.matchParentSize().zIndex(1f),
            ) { measurables, constraints ->
                val bubble = measurables.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
                layout(constraints.maxWidth, constraints.maxHeight) {
                    val x = (constraints.maxWidth * label - bubble.width / 2f).toInt().coerceIn(0, (constraints.maxWidth - bubble.width).coerceAtLeast(0))
                    bubble.place(x, -bubble.height - 6.dp.roundToPx())
                }
            }
        }
    }
}

private const val WaveCyclesPerSecond = 0.45f

@Composable
private fun MiniCover(telegram: Telegram, audio: TdApi.Audio?) {
    val file = audio?.albumCoverThumbnail?.file ?: audio?.externalAlbumCovers?.minByOrNull { it.width }?.file
    val mini = audio?.albumCoverMinithumbnail
    androidx.compose.runtime.LaunchedEffect(file?.id) { telegram.download(file) }
    val local = file?.let { telegram.localPath(it) }
    val found = if (local == null) com.pixelgram.desktop.core.CoverArt.path(audio) else null
    val hasImage = found != null || mini != null || local != null
    Box(
        Modifier.size(CoverSize).clip(RoundedCornerShape(CoverRadius)).background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Rounded.TrackNote, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
        if (hasImage) ThumbImage(file, mini, telegram, Modifier.fillMaxSize(), localPath = found)
        else if (audio != null && touchWizEnabled(audio)) TouchWizArtwork(audio, telegram, Modifier.fillMaxSize())
    }
}

@Composable
private fun MiniOverflow(telegram: Telegram, open: Boolean, onDismiss: () -> Unit) {
    val showPrevious = AudioPlayer.duration >= 600f
    Box {
        androidx.compose.material3.DropdownMenu(expanded = open, onDismissRequest = onDismiss, shape = RoundedCornerShape(16.dp)) {
            val item = @Composable { label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: androidx.compose.ui.graphics.Color, action: () -> Unit ->
                androidx.compose.material3.DropdownMenuItem(
                    text = { Text(label) },
                    leadingIcon = { Icon(icon, contentDescription = null, tint = tint) },
                    onClick = {
                        onDismiss()
                        action()
                    },
                )
            }
            val plain = androidx.compose.material3.LocalContentColor.current
            val accent = MaterialTheme.colorScheme.primary
            if (showPrevious) item("Previous", Icons.Rounded.SkipPrevious, plain) {
                AudioPlayer.current?.let { AudioQueue.move(telegram, it, -1) }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { AudioPlayer.muted = !AudioPlayer.muted }) {
                    Icon(if (AudioPlayer.muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp, "Mute")
                }
                Slider(
                    value = if (AudioPlayer.muted) 0f else AudioPlayer.volume,
                    onValueChange = { volume ->
                        AudioPlayer.volume = volume
                        AudioPlayer.muted = volume == 0f
                    },
                    modifier = Modifier.width(MiniVolumeWidth).padding(end = 4.dp),
                )
            }
            item(
                when (AudioQueue.repeatMode) {
                    RepeatMode.Off -> "Repeat: off"
                    RepeatMode.All -> "Repeat: all"
                    RepeatMode.One -> "Repeat: one"
                },
                if (AudioQueue.repeatMode == RepeatMode.One) Icons.Rounded.RepeatOne else Icons.Filled.Repeat,
                if (AudioQueue.repeatMode != RepeatMode.Off) accent else plain,
            ) { AudioQueue.cycleRepeat() }
            item(com.pixelgram.desktop.core.tr("Speed") + " " + speedLabel(AudioPlayer.speed), Icons.Outlined.Timer, plain) { AudioPlayer.nextSpeed() }
            AudioPlayer.audio?.let { track ->
                val saved = telegram.isInProfile(track)
                item(if (saved) "Remove from profile" else "Add to profile", if (saved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, if (saved) accent else plain) {
                    telegram.toggleProfileAudio(track)
                }
            }
            item(if (FullPlayer.open) "Close full player" else "Full player", Icons.Rounded.OpenInFull, plain) { FullPlayer.open = !FullPlayer.open }
            item("Close player", Icons.Filled.Close, plain) {
                AudioQueue.pending = null
                FullPlayer.open = false
                AudioPlayer.stop()
            }
        }
    }
}


private suspend fun awaitStream(telegram: Telegram, file: TdApi.File?): String? {
    file ?: return null
    telegram.download(file)
    var waited = 0L
    while (true) {
        telegram.streamPath(file)?.let { return it }
        kotlinx.coroutines.delay(StreamPollMs)
        waited += StreamPollMs
        if (waited % StreamRetryMs == 0L && telegram.progress(file) == null) telegram.retryDownload(file)
    }
}

private const val StreamPollMs = 150L
private const val StreamRetryMs = 3_000L

private const val MaxExtrapolationNanos = 1_500_000_000L
