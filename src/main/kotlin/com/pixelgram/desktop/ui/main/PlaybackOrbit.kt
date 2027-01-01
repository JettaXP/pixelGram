package com.pixelgram.desktop.ui.main

import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.circle
import androidx.graphics.shapes.pillStar
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.atan2

internal fun orbitFraction(offset: Offset): Float {
    val angle = atan2(offset.x, -offset.y) / (2 * Math.PI)
    return (if (angle < 0) angle + 1 else angle).toFloat()
}

private fun watchMorph(innerRadius: Float, rounding: Float): Morph {
    val star = RoundedPolygon.pillStar(40f, 40f, 10, innerRadius, CornerRounding(rounding))
    return Morph(RoundedPolygon.circle().normalized(), star.normalized())
}

private fun PathMeasure.segment(path: Path, start: Float, distance: Float) {
    path.reset()
    val from = (start % length + length) % length
    val end = from + distance
    getSegment(from, minOf(length, end), path, true)
    if (end > length) getSegment(0f, end - length, path, false)
}

@Composable
internal fun PlaybackOrbit(
    diameter: Dp,
    width: Dp,
    shape: Shape,
    rotation: State<Float>,
    fraction: Float,
    onSeek: (Float) -> Unit,
    ring: Float = 1f,
    content: @Composable () -> Unit,
) {
    val primary = MaterialTheme.colorScheme.primary
    OrbitSeek(Modifier.size(width, diameter), fraction, onSeek, ring >= .5f) { value ->
        if (ring > 0f) Spacer(Modifier.fillMaxSize().graphicsLayer {
            alpha = ring
            scaleX = .85f + .15f * ring
            scaleY = scaleX
        }.drawWithCache {
            val width = size.minDimension * .05f
            val stroke = Stroke(width, cap = StrokeCap.Round)
            val bounds = androidx.compose.ui.geometry.Size(size.width - width, size.height - width)
            val outline = shape.createOutline(bounds, layoutDirection, this)
            val rim = when (outline) {
                is Outline.Generic -> outline.path
                is Outline.Rounded -> Path().apply { addRoundRect(outline.roundRect, Path.Direction.Clockwise) }
                is Outline.Rectangle -> Path().apply { addRect(outline.rect, Path.Direction.Clockwise) }
            }
            rim.translate(Offset(width / 2, width / 2))
            val measure = PathMeasure().apply { setPath(rim, true) }
            val length = measure.length
            val origin = orbitFraction(measure.getPosition(0f) - Offset(size.width / 2, size.height / 2))
            val segment = Path()
            val gap = width + .006f * length
            val track = primary.copy(alpha = .3f)
            onDrawBehind {
                val angle = rotation.value
                rotate(angle) {
                    if (value <= 0f || value >= 1f || length <= 2 * gap) {
                        drawPath(rim, if (value >= 1f) primary else track, style = stroke)
                    } else {
                        val start = -(origin + angle / 360f) * length + gap / 2
                        val elapsed = (length * value).coerceIn(gap + .1f, length - gap - .1f)
                        measure.segment(segment, start, elapsed - gap)
                        drawPath(segment, primary, style = stroke)
                        measure.segment(segment, start + elapsed, length - elapsed - gap)
                        drawPath(segment, track, style = stroke)
                    }
                }
            }
        })
        content()
    }
}

@Composable
internal fun CookiePlayButton(
    playing: Boolean, scale: Float, source: MutableInteractionSource, onPlay: () -> Unit,
    fraction: Float, onSeek: (Float) -> Unit, sidePressed: Boolean, ring: Float,
) {
    val insetFace = remember { watchMorph(.82f, 8f) }
    val rim = remember { watchMorph(.8f, 12f) }
    val face = if (ring > .5f) insetFace else rim
    val pressed by source.collectIsPressedAsState()
    val width by animateFloatAsState(
        when {
            sidePressed -> 80f
            pressed -> 116f
            else -> 96f
        },
        spring(dampingRatio = 1f, stiffness = 700f),
    )
    val progress by animateFloatAsState(if (playing && !pressed && !sidePressed) 1f else 0f, spring(dampingRatio = 1f, stiffness = 330f))
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(playing, pressed, sidePressed) {
        if (!playing || pressed || sidePressed) rotation.animateTo(0f, tween(135))
        while (playing && !pressed && !sidePressed) {
            rotation.animateTo(-36f, tween(3000, easing = LinearEasing))
            rotation.snapTo(0f)
            withFrameNanos { }
        }
    }
    val shape = remember(face, progress) { if (progress < .01f) CircleShape else MorphShape(face, progress) }
    val orbit = remember(progress) { if (progress < .01f) CircleShape else MorphShape(rim, progress) }
    val diameter = (96 * scale).dp
    val buttonWidth = (width * scale).dp
    val inset = diameter * (.05f + .15f * ring)
    PlaybackOrbit(diameter, buttonWidth, orbit, rotation.asState(), fraction, onSeek, ring) {
        FilledIconButton(
            onClick = onPlay,
            shape = shape,
            interactionSource = source,
            modifier = Modifier.size(buttonWidth - inset, diameter - inset)
                .graphicsLayer { rotationZ = rotation.value }
                .clip(shape)
                .playerSparkles(source, MaterialTheme.colorScheme.onPrimary),
        ) {
            Box(Modifier.graphicsLayer { rotationZ = -rotation.value }) {
                PlayPauseMorph(playing, (36 * scale).dp, turn = 0f)
            }
        }
    }
}

@Composable
internal fun OrbitSeek(
    modifier: Modifier,
    fraction: Float,
    onSeek: (Float) -> Unit,
    enabled: Boolean,
    content: @Composable BoxScope.(Float) -> Unit,
) {
    var preview by remember { mutableStateOf<Float?>(null) }
    val seek by rememberUpdatedState(onSeek)
    val value = preview ?: fraction.coerceIn(0f, 1f)
    Box(
        modifier.semantics {
            if (!enabled) return@semantics
            progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..1f)
            setProgress { seek(it.coerceIn(0f, 1f)); true }
        }.pointerInput(enabled) {
            if (!enabled) return@pointerInput
            awaitEachGesture {
                val down = awaitFirstDown(false, PointerEventPass.Initial)
                if (down.type == PointerType.Mouse && !currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture
                val center = Offset(size.width / 2f, size.height / 2f)
                val distance = (down.position - center).getDistance()
                if (distance < minOf(size.width, size.height) * .38f || distance > maxOf(size.width, size.height) * .54f) return@awaitEachGesture
                down.consume()
                preview = orbitFraction(down.position - center)
                try {
                    while (true) {
                        val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: break
                        if (change.isConsumed) break
                        change.consume()
                        val offset = change.position - center
                        if (offset.getDistance() > size.width * .18f) preview = orbitFraction(offset)
                        if (!change.pressed) {
                            preview?.let(seek)
                            break
                        }
                    }
                } finally {
                    preview = null
                }
            }
        },
        contentAlignment = Alignment.Center,
    ) { content(value) }
}
