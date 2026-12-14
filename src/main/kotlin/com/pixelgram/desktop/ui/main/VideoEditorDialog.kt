package com.pixelgram.desktop.ui.main

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.pixelgram.desktop.core.RoundCrop
import com.pixelgram.desktop.core.VideoNote
import com.pixelgram.desktop.core.exportRound
import com.pixelgram.desktop.core.exportVideo
import com.pixelgram.desktop.core.tr
import com.pixelgram.desktop.ui.components.expressive.BasicAlertDialog
import com.pixelgram.desktop.ui.icons.Icons
import com.pixelgram.desktop.ui.icons.rounded.Pause
import com.pixelgram.desktop.ui.icons.rounded.PlayArrow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToInt

@Composable
internal fun VideoEditorDialog(
    source: File,
    allowRound: Boolean,
    onClose: () -> Unit,
    onApply: (File) -> Unit,
    onSendRound: (VideoNote) -> Unit,
) = key(source) {
    val engine = remember { VideoEngine(source.absolutePath, loop = false, maxWidth = 960) }
    DisposableEffect(engine) {
        engine.start()
        onDispose { engine.close() }
    }
    val duration = engine.duration
    var round by remember(allowRound) { mutableStateOf(false) }
    var start by remember(duration) { mutableLongStateOf(0L) }
    var end by remember(duration) { mutableLongStateOf(duration) }
    var videoRange by remember(duration) { mutableStateOf(0L..duration) }
    var crop by remember { mutableStateOf(RoundCrop()) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val ready = engine.frameAspect != null && duration > 0 && !engine.failed
    LaunchedEffect(ready, engine.position >= end, engine.ended, end) {
        if (ready && (engine.position >= end || engine.ended)) {
            if (engine.playing) engine.toggle()
            engine.seek(start)
        }
    }
    BasicAlertDialog(onDismissRequest = onClose) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Column(Modifier.width(480.dp).padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Edit video"), style = MaterialTheme.typography.titleLarge)
                Box(Modifier.fillMaxWidth().weight(1f, fill = false).height(320.dp).background(Color.Black), contentAlignment = Alignment.Center) {
                    when {
                        engine.failed || engine.ended && !ready -> Text(tr("Couldn't open this video"), color = Color.White)
                        !ready -> CircularProgressIndicator()
                        else -> VideoPreview(engine, if (round) crop else null, !busy) { crop = it }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(enabled = ready && !busy, onClick = { engine.toggle() }) {
                        Crossfade(engine.playing) { playing ->
                            Icon(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, tr(if (playing) "Pause" else "Play"))
                        }
                    }
                    Text("${clipTime(start)} – ${clipTime(end)}", modifier = Modifier.weight(1f))
                }
                if (duration > 0) RangeSlider(
                    value = start.toFloat()..end.toFloat(), valueRange = 0f..duration.toFloat(), enabled = !busy,
                    onValueChange = { range ->
                        val minimum = minOf(500L, duration)
                        if (range.start != start.toFloat()) {
                            start = range.start.toLong().coerceIn(0, end - minimum)
                            if (round) end = minOf(end, start + 60_000)
                            engine.seek(start)
                        } else {
                            end = range.endInclusive.toLong().coerceIn(start + minimum, duration)
                            if (round) start = maxOf(start, end - 60_000)
                            engine.seek(maxOf(start, end - 80))
                        }
                    },
                    onValueChangeFinished = { engine.seek(start) },
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(!engine.muted, { engine.muted = !engine.muted }, { Text(tr("Sound")) }, enabled = ready && !busy)
                    if (allowRound) FilterChip(
                        selected = round,
                        onClick = {
                            if (round) {
                                start = videoRange.first
                                end = videoRange.last
                            } else {
                                videoRange = start..end
                                end = minOf(end, start + 60_000L)
                            }
                            round = !round
                            error = false
                            engine.seek(start)
                        },
                        label = { Text(tr("Video message")) },
                        enabled = ready && !busy,
                    )
                }
                if (error) Text(tr("Couldn't prepare this video"), color = MaterialTheme.colorScheme.error)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onClose) { Text(tr("Cancel")) }
                    Button(enabled = ready && !busy, onClick = {
                        busy = true
                        error = false
                        if (engine.playing) engine.toggle()
                        scope.launch {
                            try {
                                if (round) {
                                    onSendRound(exportRound(source, crop, start, end, engine.muted))
                                } else {
                                    val unchanged = start == 0L && end == duration && !engine.muted
                                    onApply(if (unchanged) source else exportVideo(source, start, end, engine.muted))
                                }
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                error = true
                                busy = false
                                return@launch
                            }
                        }
                    }) {
                        if (busy) CircularProgressIndicator(Modifier.size(20.dp)) else Text(tr(if (round) "Send" else "Done"))
                    }
                }
            }
        }
    }
}

private fun clipTime(ms: Long) = "%d:%02d.%d".format(ms / 60000, ms / 1000 % 60, ms / 100 % 10)

@Composable
private fun VideoPreview(engine: VideoEngine, crop: RoundCrop?, enabled: Boolean, onChange: (RoundCrop) -> Unit) {
    val ratio = engine.frameAspect ?: return
    val angle = engine.displayAngle
    val swap = (angle / 90).roundToInt() % 2 != 0
    BoxWithConstraints(Modifier.aspectRatio(if (swap) 1f / ratio else ratio), contentAlignment = Alignment.Center) {
        VideoFrame(engine, Modifier.requiredSize(if (swap) maxHeight else maxWidth, if (swap) maxWidth else maxHeight).graphicsLayer { rotationZ = angle })
        if (crop == null) return@BoxWithConstraints
        val current by rememberUpdatedState(crop)
        Spacer(Modifier.matchParentSize().pointerInput(enabled, maxWidth, maxHeight) {
            if (!enabled) return@pointerInput
            val w = size.width.toFloat()
            val h = size.height.toFloat()
            val side = minOf(w, h)
            var initial = current
            var origin = Offset.Zero
            var distance = 0f
            var resizing = false
            detectDragGestures(onDragStart = { point ->
                initial = current
                origin = Offset(initial.x * w, initial.y * h)
                distance = (point - origin).getDistance()
                val handle = origin + Offset(0.35355f, 0.35355f) * (side * initial.scale)
                resizing = (point - handle).getDistance() < 20.dp.toPx()
            }) { change, delta ->
                change.consume()
                val next = if (resizing) {
                    initial.copy(scale = initial.scale + 2 * ((change.position - origin).getDistance() - distance) / side)
                } else current.copy(x = current.x + delta.x / w, y = current.y + delta.y / h)
                onChange(next.bounded(w, h))
            }
        }.drawBehind {
            val center = Offset(crop.x * size.width, crop.y * size.height)
            val radius = size.minDimension * crop.scale / 2
            val square = Rect(center, radius)
            val mask = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(Offset.Zero, size))
                addRect(square)
            }
            drawPath(mask, Color.Black.copy(alpha = 0.65f))
            mask.reset()
            mask.fillType = PathFillType.EvenOdd
            mask.addRect(square)
            mask.addOval(square)
            drawPath(mask, Color.Black.copy(alpha = 0.35f))
            drawRect(Color.Black.copy(alpha = 0.6f), square.topLeft, square.size, style = Stroke(4.dp.toPx()))
            drawCircle(Color.Black.copy(alpha = 0.6f), radius, center, style = Stroke(4.dp.toPx()))
            drawRect(Color.White, square.topLeft, square.size, style = Stroke(1.5.dp.toPx()))
            drawCircle(Color.White, radius, center, style = Stroke(2.dp.toPx()))
            val handle = center + Offset(0.7071f, 0.7071f) * radius
            drawCircle(Color.Black.copy(alpha = 0.6f), 10.dp.toPx(), handle)
            drawCircle(Color.White, 9.dp.toPx(), handle)
        })
    }
}
