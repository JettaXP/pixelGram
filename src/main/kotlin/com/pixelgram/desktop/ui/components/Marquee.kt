package com.pixelgram.desktop.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.pixelgram.desktop.core.InstantMotion
import com.pixelgram.desktop.ui.theme.EmojiText

/**
 * Single-line text that never wraps: when it overflows the available width it
 * scrolls sideways in a seamless loop, following the Telegram Desktop marquee
 * (Ui::MarqueeLabel): the text travels its full width plus a gap, slows down
 * at both ends, pauses shortly and then wraps around seamlessly, with a soft
 * alpha fade at the left and right edges.
 */
@Composable
fun MarqueeText(
    raw: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    text: Modifier = Modifier,
    alignment: Alignment = Alignment.CenterStart,
) {
    var viewport by remember { mutableIntStateOf(0) }
    var content by remember { mutableIntStateOf(0) }
    val offset = remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val gapPx = with(density) { MarqueeGap.toPx() }
    val total = content + gapPx
    val overflow = content - viewport > OverflowSlack
    val animate = overflow && Motion.scheme !== InstantMotion
    LaunchedEffect(animate, total, viewport) {
        if (!animate) {
            offset.floatValue = 0f
            return@LaunchedEffect
        }
        val fast = with(density) { MarqueeFast.toPx() }
        val slow = with(density) { MarqueeSlow.toPx() }
        val slowdown = with(density) { MarqueeSlowdown.toPx() }
        var delayLeft = MarqueeDelayMs * NanosPerMilli
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val delta = (now - last).coerceAtMost(FrameDeltaNanos)
            last = now
            if (delayLeft > 0) {
                delayLeft -= delta
                continue
            }
            val value = offset.floatValue
            val speed = when {
                value < slowdown -> slow + (fast - slow) * (value / slowdown)
                value >= total - slowdown -> fast - (fast - slow) * ((value - (total - slowdown)) / slowdown)
                else -> fast
            }
            var next = value + delta / NanosPerSecond * speed
            if (next >= total) {
                next = 0f
                delayLeft = MarqueeDelayMs * NanosPerMilli
            }
            offset.floatValue = next
        }
    }
    Box(
        modifier
            .onSizeChanged { viewport = it.width }
            .clipToBounds()
            .then(if (overflow) Modifier.marqueeFades(offset, total) else Modifier),
        contentAlignment = alignment,
    ) {
        Row(
            modifier = Modifier
                .graphicsLayer { translationX = -offset.floatValue }
                .wrapContentWidth(Alignment.Start, unbounded = true),
        ) {
            EmojiText(
                raw,
                color = color,
                style = style,
                maxLines = 1,
                modifier = text.onSizeChanged { content = it.width },
            )
            if (overflow) {
                Spacer(Modifier.width(MarqueeGap))
                EmojiText(
                    raw,
                    color = color,
                    style = style,
                    maxLines = 1,
                    modifier = text,
                )
            }
        }
    }
}

private fun Modifier.marqueeFades(offset: FloatState, total: Float): Modifier =
    graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
        drawContent()
        val fade = MarqueeFade.toPx()
        val ramp = MarqueeRamp.toPx()
        val value = offset.floatValue
        val leftOpacity = when {
            value < ramp -> value / ramp
            value > total - ramp -> 1f - (value - (total - ramp)) / ramp
            else -> 1f
        }
        if (leftOpacity > 0f) {
            drawRect(
                brush = Brush.horizontalGradient(listOf(Color.Black, Color.Transparent)),
                topLeft = Offset.Zero,
                size = Size(fade, size.height),
                alpha = leftOpacity.coerceIn(0f, 1f),
                blendMode = BlendMode.DstOut,
            )
        }
        drawRect(
            brush = Brush.horizontalGradient(listOf(Color.Transparent, Color.Black)),
            topLeft = Offset(size.width - fade, 0f),
            size = Size(fade, size.height),
            blendMode = BlendMode.DstOut,
        )
    }

private val MarqueeGap = 16.dp
private val MarqueeFade = 6.dp
private val MarqueeRamp = 10.dp
private val MarqueeSlowdown = 100.dp
private val MarqueeFast = 50.dp
private val MarqueeSlow = 30.dp
private const val MarqueeDelayMs = 500L
private const val OverflowSlack = 2
private const val NanosPerMilli = 1_000_000L
private const val FrameDeltaNanos = 16L * NanosPerMilli
private const val NanosPerSecond = 1_000_000_000f
