package com.pixelgram.desktop.ui.components

import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.pixelgram.desktop.core.tr

val LocalHighlightText = androidx.compose.runtime.compositionLocalOf<String?> { null }

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun Modifier.highlightIf(text: String): Modifier {
    if (LocalHighlightText.current != text) return this
    val requester = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    val glow = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    val color = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
    val window = androidx.compose.ui.platform.LocalWindowInfo.current.containerSize
    val size = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        androidx.compose.runtime.withFrameNanos { }
        val margin = window.height * HighlightCenterShare
        val item = size.value
        requester.bringIntoView(androidx.compose.ui.geometry.Rect(0f, -margin, item.width.toFloat(), item.height + margin))
        repeat(HighlightPulses) {
            glow.animateTo(1f, androidx.compose.animation.core.tween(HighlightPulseMs))
            glow.animateTo(0.35f, androidx.compose.animation.core.tween(HighlightPulseMs))
        }
        glow.animateTo(0f, androidx.compose.animation.core.tween(HighlightPulseMs * 2))
    }
    return this
        .bringIntoViewRequester(requester)
        .onSizeChanged { size.value = it }
        .drawBehind {
            if (glow.value > 0f) {
                val padX = HighlightPad.toPx()
                val padY = HighlightPad.toPx() / 2
                val corner = HighlightCorner.toPx()
                drawRoundRect(
                    color.copy(alpha = glow.value),
                    topLeft = androidx.compose.ui.geometry.Offset(-padX, -padY),
                    size = androidx.compose.ui.geometry.Size(this.size.width + padX * 2, this.size.height + padY * 2),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner),
                )
            }
        }
}

private const val HighlightPulses = 2
private const val HighlightPulseMs = 350
private val HighlightPad = androidx.compose.ui.unit.Dp(8f)
private val HighlightCorner = androidx.compose.ui.unit.Dp(10f)
private const val HighlightCenterShare = 0.35f

@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current,
    translate: Boolean = true,
) {
    val danger = com.pixelgram.desktop.ui.components.expressive.LocalDangerSink.current
    val error = androidx.compose.material3.MaterialTheme.colorScheme.error
    if (danger != null && color == error) androidx.compose.runtime.SideEffect { danger.value = true }
    androidx.compose.material3.Text(
        if (translate) tr(text) else text,
        modifier = modifier.highlightIf(text).linkTarget(text),
        color = if (danger != null && color == error) Color.Unspecified else color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = onTextLayout,
        style = style,
    )
}

@Composable
fun Text(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    inlineContent: Map<String, InlineTextContent> = mapOf(),
    onTextLayout: (TextLayoutResult) -> Unit = {},
    style: TextStyle = LocalTextStyle.current,
) {
    androidx.compose.material3.Text(
        text,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        inlineContent = inlineContent,
        onTextLayout = onTextLayout,
        style = style,
    )
}
