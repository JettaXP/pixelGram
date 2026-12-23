@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class, androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.pixelgram.desktop.ui.main

import androidx.compose.foundation.text.selection.SelectionState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.text.AnnotatedString
import com.pixelgram.desktop.telegram.UiMessage
import com.pixelgram.desktop.telegram.messageBody
import it.tdlight.jni.TdApi
import java.awt.event.MouseEvent

internal val LocalMessageSelection = compositionLocalOf<MessageTextSelection?> { null }
internal val LocalTextOffset = compositionLocalOf { 0 }

internal fun AnnotatedString.withQuotePositions(base: Int, offsets: IntArray? = null): AnnotatedString {
    val builder = AnnotatedString.Builder(this)
    for (index in indices) {
        val position = offsets?.getOrNull(index) ?: index
        if (position >= 0) builder.addStringAnnotation("quote-offset", (base + position).toString(), index, index + 1)
    }
    return builder.toAnnotatedString()
}

internal class MessageTextSelection {
    var state: SelectionState? = null

    fun quote(message: UiMessage): TdApi.InputTextQuote? = state?.selectedTexts?.singleOrNull()?.let { quote(message, it) }

    internal fun quote(message: UiMessage, selected: AnnotatedString): TdApi.InputTextQuote? {
        val source = message.album.firstOrNull { it.text == message.text } ?: message
        val body = messageBody(source.content) ?: return null
        if (source.service || source.sending || source.failed || source.id <= 0 || body.text != message.text) return null
        val text = selected.text.takeIf { it.isNotBlank() } ?: return null
        val start = selected.getStringAnnotations("quote-offset", 0, 1).firstOrNull()?.item?.toIntOrNull() ?: return null
        if (!message.text.startsWith(text, start)) return null
        val entities = body.entities.orEmpty().mapNotNull {
            val from = maxOf(start, it.offset)
            val to = minOf(start + text.length, it.offset + it.length)
            if (from >= to) return@mapNotNull null
            when (it.type) {
                is TdApi.TextEntityTypeBold, is TdApi.TextEntityTypeItalic, is TdApi.TextEntityTypeUnderline,
                is TdApi.TextEntityTypeStrikethrough, is TdApi.TextEntityTypeSpoiler, is TdApi.TextEntityTypeCustomEmoji, is TdApi.TextEntityTypeDateTime ->
                    TdApi.TextEntity(from - start, to - from, it.type)
                else -> null
            }
        }
        return TdApi.InputTextQuote(TdApi.FormattedText(text, entities.toTypedArray()), start)
    }
}

private val touchSource by lazy {
    runCatching {
        val accessor = Class.forName("sun.awt.AWTAccessor").getMethod("getMouseEventAccessor").invoke(null)
        val method = Class.forName("sun.awt.AWTAccessor\$MouseEventAccessor").getMethod("isCausedByTouchEvent", MouseEvent::class.java)
        accessor to method
    }.getOrNull()
}

internal fun PointerEvent.isTouchDrag(change: PointerInputChange): Boolean {
    if (change.type == PointerType.Touch) return true
    val event = nativeEvent as? MouseEvent ?: return false
    val (accessor, method) = touchSource ?: return false
    return runCatching { method.invoke(accessor, event) == true }.getOrDefault(false)
}
