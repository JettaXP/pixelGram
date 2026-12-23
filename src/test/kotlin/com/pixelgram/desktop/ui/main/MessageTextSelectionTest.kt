@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.pixelgram.desktop.ui.main

import androidx.compose.material3.Text
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import com.pixelgram.desktop.telegram.UiMessage
import it.tdlight.jni.TdApi
import org.junit.Assert.*
import org.junit.Test

class MessageTextSelectionTest {
    private val selection = MessageTextSelection()
    private val body = TdApi.FormattedText("word 🚀 word", arrayOf(
        TdApi.TextEntity(0, 4, TdApi.TextEntityTypeItalic()),
        TdApi.TextEntity(7, 4, TdApi.TextEntityTypeBold()),
    ))
    private val message = UiMessage(42, 10, 3, 0, false, 0, body.text, content = TdApi.MessageText().apply { text = body })

    @Test fun mouseDragSelectsTheSecondWordBeforeRightClick() {
        lateinit var layout: TextLayoutResult
        lateinit var active: MessageTextSelection
        val actions = MessageActions({}, {}, {}, {}, {}, {}, { _, _ -> }, { _, _ -> }, canReact = false, onQuote = {})
        val scene = ImageComposeScene(480, 320) {
            MessageGestures(message, actions) {
                active = requireNotNull(LocalMessageSelection.current)
                MessageSelection {
                    Text(AnnotatedString(body.text).withQuotePositions(0), onTextLayout = { layout = it })
                }
            }
        }
        try {
            scene.render().close()
            val first = layout.getBoundingBox(8)
            val last = layout.getBoundingBox(11)
            val start = Offset(first.left + 1, first.center.y)
            val end = Offset(last.right - 1, last.center.y)
            scene.sendPointerEvent(PointerEventType.Move, start)
            scene.sendPointerEvent(PointerEventType.Press, start, button = PointerButton.Primary)
            scene.sendPointerEvent(PointerEventType.Move, end)
            scene.sendPointerEvent(PointerEventType.Release, end, button = PointerButton.Primary)
            scene.render().close()
            assertEquals(8, active.quote(message)?.position)
            scene.sendPointerEvent(PointerEventType.Press, last.center, button = PointerButton.Secondary)
            scene.sendPointerEvent(PointerEventType.Release, last.center, button = PointerButton.Secondary)
            scene.render().close()
        } finally {
            scene.close()
        }
    }

    @Test fun onlyOriginalTextAndCaptionsCanBeQuoted() {
        val text = AnnotatedString("word").withQuotePositions(0)
        val photo = message.copy(content = TdApi.MessagePhoto().apply { caption = body })
        assertNotNull(selection.quote(photo, text))
        assertNotNull(selection.quote(message.copy(id = 43, content = null, album = listOf(photo)), text))
        assertNull(selection.quote(message.copy(content = TdApi.MessagePoll()), text))
        assertNull(selection.quote(message.copy(content = TdApi.MessageSticker()), text))
        assertNull(selection.quote(message.copy(service = true), text))
        assertNull(selection.quote(message.copy(text = "word translated"), text))
    }

    @Test fun repeatedTextKeepsUtf16PositionAndClipsFormatting() {
        val selected = AnnotatedString(message.text).withQuotePositions(0).subSequence(8, 12)
        val quote = requireNotNull(selection.quote(message, selected))
        assertEquals(8, quote.position)
        assertEquals("word", quote.text.text)
        val entity = quote.text.entities.single()
        assertTrue(entity.type is TdApi.TextEntityTypeBold)
        assertEquals(0, entity.offset)
        assertEquals(3, entity.length)
    }

    @Test fun codeAndFoldedBlocksReferenceTheOriginalMessage() {
        val code = AnnotatedString("word").withQuotePositions(8)
        val folded = AnnotatedString("…word").withQuotePositions(0, intArrayOf(-1, 8, 9, 10, 11))
        assertEquals(8, selection.quote(message, code)?.position)
        assertEquals(8, selection.quote(message, folded.subSequence(1, 5))?.position)
        assertNull(selection.quote(message, folded))
        assertNull(selection.quote(message, AnnotatedString("word")))
        assertNull(selection.quote(message.copy(text = "edited"), code))
    }
}
