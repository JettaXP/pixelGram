package com.pixelgram.desktop.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.pixelgram.desktop.ui.theme.EmojiText
import kotlin.math.roundToInt

/**
 * Single-line text that never wraps: when it overflows the available width it
 * scrolls sideways in a smooth loop with a soft alpha fade at the left and
 * right edges, like the Telegram Desktop marquee.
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
    val distance = (content - viewport).coerceAtLeast(0)
    val overflow = distance > OverflowSlack
    val travel = (distance / MarqueeSpeed).roundToInt().coerceAtLeast(MinTravelMs)
    val fraction = if (overflow) {
        rememberInfiniteTransition(label = "marquee").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = remember(travel) {
                infiniteRepeatable(
                    animation = keyframes {
                        durationMillis = HoldMs * 2 + travel * 2
                        0f at 0 with LinearEasing
                        0f at HoldMs with MarqueeEasing
                        1f at (HoldMs + travel) with LinearEasing
                        1f at (HoldMs * 2 + travel) with MarqueeEasing
                    },
                    repeatMode = RepeatMode.Restart,
                )
            },
            label = "marquee-shift",
        ).value
    } else {
        0f
    }
    Box(
        modifier
            .onSizeChanged { viewport = it.width }
            .clipToBounds()
            .then(if (overflow) Modifier.fadeEdges() else Modifier),
        contentAlignment = alignment,
    ) {
        EmojiText(
            raw,
            color = color,
            style = style,
            maxLines = 1,
            modifier = text
                .graphicsLayer { translationX = -distance * fraction }
                .wrapContentWidth(Alignment.Start, unbounded = true)
                .onSizeChanged { content = it.width },
        )
    }
}

private fun Modifier.fadeEdges(): Modifier = graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val fade = (FadeWidth.toPx() / size.width).coerceIn(MinFadeShare, 0.5f)
        drawRect(
            brush = Brush.horizontalGradient(
                colorStops = arrayOf(
                    0f to Color.Transparent,
                    fade to Color.Black,
                    1f - fade to Color.Black,
                    1f to Color.Transparent,
                ),
            ),
            blendMode = BlendMode.DstIn,
        )
    }

private val MarqueeEasing = CubicBezierEasing(0.42f, 0f, 0.2f, 1f)
private val FadeWidth = 24.dp
private const val MinFadeShare = 0.04f
private const val MarqueeSpeed = 0.06f
private const val MinTravelMs = 600
private const val HoldMs = 1200
private const val OverflowSlack = 2
