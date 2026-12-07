package com.pixelgram.desktop.ui.components

import androidx.compose.material3.toShape
import androidx.compose.material3.toPath
import androidx.compose.material3.MaterialShapes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.graphics.shapes.Morph
import com.pixelgram.desktop.core.AvatarKind
import com.pixelgram.desktop.ui.icons.automirrored.outlined.Reply
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import com.pixelgram.desktop.ui.icons.Icons
import com.pixelgram.desktop.ui.icons.filled.Bookmark
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.pixelgram.desktop.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.telegram.ChatState
import com.pixelgram.desktop.telegram.SavedMessagesTitle
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.ui.AvatarShape
import com.pixelgram.desktop.ui.toShape
import it.tdlight.jni.TdApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image as SkiaImage
import org.jetbrains.skia.Rect
import org.jetbrains.skia.SamplingMode
import org.jetbrains.skia.Surface
import java.io.File

private object ImageCache {
    private const val MaxBytes = 128L * 1024 * 1024
    private var bytes = 0L
    private val cache = object : LinkedHashMap<String, ImageBitmap>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap>): Boolean {
            if (bytes <= MaxBytes) return false
            bytes -= eldest.value.sizeInBytes()
            return true
        }
    }

    private fun ImageBitmap.sizeInBytes() = width.toLong() * height * 4

    @Synchronized
    fun get(key: String): ImageBitmap? = cache[key]

    @Synchronized
    fun put(key: String, image: ImageBitmap) {
        cache.put(key, image)?.let { bytes -= it.sizeInBytes() }
        bytes += image.sizeInBytes()
    }
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
private val ImageDecoding = Dispatchers.IO.limitedParallelism(DecodeThreads)

private const val DecodeThreads = 4

fun cachedImage(path: String?, maxSize: Int = 0): ImageBitmap? = path?.let { ImageCache.get("$it@$maxSize") }

suspend fun loadImage(path: String): ImageBitmap? = loadImage(path, maxSize = 0)

suspend fun loadImage(path: String, maxSize: Int): ImageBitmap? {
    val key = "$path@$maxSize"
    ImageCache.get(key)?.let { return it }
    return withContext(ImageDecoding) {
        runCatching {
            SkiaImage.makeFromEncoded(File(path).readBytes()).use { image ->
                val longer = maxOf(image.width, image.height)
                if (maxSize <= 0 || longer <= maxSize) {
                    image.toComposeImageBitmap()
                } else {
                    val scale = maxSize.toFloat() / longer
                    val width = (image.width * scale).toInt().coerceAtLeast(1)
                    val height = (image.height * scale).toInt().coerceAtLeast(1)
                    Surface.makeRasterN32Premul(width, height).use { surface ->
                        surface.canvas.drawImageRect(
                            image,
                            Rect.makeWH(image.width.toFloat(), image.height.toFloat()),
                            Rect.makeWH(width.toFloat(), height.toFloat()),
                            SamplingMode.CATMULL_ROM,
                            null,
                            true,
                        )
                        surface.makeImageSnapshot().use { it.toComposeImageBitmap() }
                    }
                }
            }
        }.getOrNull()
    }?.also { ImageCache.put(key, it) }
}

@Composable
fun Avatar(
    title: String,
    photo: TdApi.File?,
    telegram: Telegram,
    settings: AppSettings,
    size: Dp,
    modifier: Modifier = Modifier,
    full: TdApi.File? = null,
    kind: AvatarKind? = null,
    onClick: (() -> Unit)? = null,
    localPath: String? = null,
) {
    val shape = settings.avatarShapeFor(kind).toShape(settings.avatarCorner.value)
    AvatarImage(title, photo, telegram, shape, size, modifier, full, onClick, localPath)
}

const val RepliesUserId = 1271266957L

@Composable
fun chatAvatarShape(chat: ChatState, telegram: Telegram, settings: AppSettings): Shape = when {
    telegram.isOfficial(chat) -> MaterialShapes.Cookie12Sided.toShape()
    telegram.isSavedMessages(chat.id) -> settings.avatarShape.value.toShape(settings.avatarCorner.value)
    else -> settings.avatarShapeFor(telegram.avatarKind(chat)).toShape(settings.avatarCorner.value)
}

@Composable
fun ChatAvatar(
    chat: ChatState,
    telegram: Telegram,
    settings: AppSettings,
    size: Dp,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    if (telegram.isOfficial(chat)) {
        AvatarImage(chat.title, chat.photo, telegram, MaterialShapes.Cookie12Sided.toShape(), size, modifier, onClick = onClick)
        return
    }
    val replies = chat.privateUserId == RepliesUserId
    if (!telegram.isSavedMessages(chat.id) && !replies) {
        val local = com.pixelgram.desktop.core.LocalPhotos.get(if (chat.privateUserId != 0L) chat.privateUserId else chat.id)?.takeIf { java.io.File(it).isFile }
        Avatar(chat.title, chat.photo, telegram, settings, size, modifier, kind = telegram.avatarKind(chat), onClick = onClick, localPath = local)
        return
    }
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .size(size)
            .clip(settings.avatarShape.value.toShape(settings.avatarCorner.value))
            .avatarClick(onClick)
            .background(colors.primary),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (replies) Icons.AutoMirrored.Outlined.Reply else Icons.Filled.Bookmark,
            contentDescription = com.pixelgram.desktop.core.tr(if (replies) "Replies" else SavedMessagesTitle),
            tint = colors.onPrimary,
            modifier = Modifier.size(size * 0.5f),
        )
    }
}

@Composable
fun AvatarImage(
    title: String,
    photo: TdApi.File?,
    telegram: Telegram,
    shape: Shape,
    size: Dp,
    modifier: Modifier = Modifier,
    full: TdApi.File? = null,
    onClick: (() -> Unit)? = null,
    localPath: String? = null,
) {
    LaunchedEffect(photo?.id) { telegram.download(photo) }
    LaunchedEffect(full?.id) { telegram.download(full) }
    val path = localPath ?: telegram.localPath(full) ?: telegram.localPath(photo)
    val image by produceState(cachedImage(path), path) {
        value = cachedImage(path)
        if (value == null) value = path?.let { loadImage(it) }
    }
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .size(size)
            .smoothClip(shape)
            .avatarClick(onClick)
            .background(colors.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        val streamer = com.pixelgram.desktop.core.StreamerMode.avatars
        val masked = streamer != com.pixelgram.desktop.core.StreamerAvatars.Keep && title.isNotEmpty() && title != com.pixelgram.desktop.telegram.DeletedAccountTitle
        val bitmap = image.takeIf { !masked }
        if (masked && streamer == com.pixelgram.desktop.core.StreamerAvatars.Solid) {
            Unit
        } else if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size),
            )
        } else if (title == com.pixelgram.desktop.telegram.DeletedAccountTitle) {
            androidx.compose.material3.Icon(GhostIcon, contentDescription = title, tint = colors.onPrimaryContainer, modifier = Modifier.size(size * 0.56f))
        } else {
            Text(
                text = initials(title),
                color = colors.onPrimaryContainer,
                fontWeight = FontWeight.SemiBold,
                fontSize = (size.value * 0.38f).sp,
            )
        }
    }
}

private fun Modifier.avatarClick(onClick: (() -> Unit)?): Modifier =
    if (onClick == null) this else pointerHoverIcon(PointerIcon.Hand).clickable(onClick = onClick)

@Composable
fun ShapePreview(shape: AvatarShape, cornerPercent: Int, size: Dp, selected: Boolean) {
    val colors = MaterialTheme.colorScheme
    val fill by animateColorAsState(
        if (selected) colors.primary else colors.surfaceContainerHighest,
        Motion.effects(),
    )
    Box(
        Modifier
            .size(size)
            .smoothClip(rememberMorphingShape(shape, cornerPercent))
            .background(fill),
    )
}

@Composable
private fun rememberMorphingShape(target: AvatarShape, cornerPercent: Int): Shape {
    val holder = remember { ShapeMorphHolder() }
    val previous = holder.settled
    holder.settled = target
    if (previous != target) {
        val from = previous?.polygon
        val to = target.polygon
        holder.morph = if (from != null && to != null) Morph(from, to) else null
    }
    val morph = holder.morph
    val progress = remember(morph) { Animatable(if (morph == null) 1f else 0f) }
    LaunchedEffect(morph) {
        morph ?: return@LaunchedEffect
        progress.animateTo(1f, Motion.spatial())
    }
    return if (morph == null) target.toShape(cornerPercent) else MorphShape(morph) { progress.value }
}

private class ShapeMorphHolder {
    var settled: AvatarShape? = null
    var morph: Morph? = null
}

private class MorphShape(private val morph: Morph, private val progress: () -> Float) : Shape {
    private val path = Path()

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        path.rewind()
        morph.toPath(progress(), path)
        val matrix = Matrix()
        matrix.scale(size.width, size.height)
        path.transform(matrix)
        path.translate(size.center - path.getBounds().center)
        return Outline.Generic(path)
    }
}

fun initials(title: String): String = title
    .split(' ')
    .mapNotNull { word -> word.codePoints().filter(Character::isLetterOrDigit).findFirst().orElse(-1).takeIf { it >= 0 } }
    .take(2)
    .joinToString("") { String(Character.toChars(it)).uppercase() }
    .ifEmpty { "?" }

private val GhostIcon: androidx.compose.ui.graphics.vector.ImageVector by lazy {
    androidx.compose.ui.graphics.vector.ImageVector.Builder("Ghost", androidx.compose.ui.unit.Dp(24f), androidx.compose.ui.unit.Dp(24f), 960f, 960f)
        .addPath(
            androidx.compose.ui.graphics.vector.addPathNodes(
                "M480 80C304 80 160 224 160 400V860L268 780L374 860L480 780L586 860L692 780L800 860V400C800 224 656 80 480 80Z" +
                    "M370 330A58 70 0 1 0 370 470A58 70 0 1 0 370 330Z" +
                    "M590 330A58 70 0 1 0 590 470A58 70 0 1 0 590 330Z",
            ),
            pathFillType = androidx.compose.ui.graphics.PathFillType.EvenOdd,
            fill = androidx.compose.ui.graphics.SolidColor(androidx.compose.ui.graphics.Color.Black),
        )
        .build()
}
