package com.pixelgram.desktop.telegram

import it.tdlight.jni.TdApi
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.nio.file.Files

class LongMessageTest {
    @Test fun exactBoundaries() {
        for (size in listOf(4095, 4096, 4097, 8192, 8193, 100000)) {
            val text = "я".repeat(size)
            assertEquals(size > 4096, text.needsMessageSplit())
            val parts = TdApi.FormattedText(text, emptyArray()).messageParts().toList()
            assertEquals(text.chunked(4096), parts.map { it.text })
        }
    }

    @Test fun unicodeAndFormatting() {
        val text = "a".repeat(4095) + "🙂" + "б".repeat(4096) + "!"
        val bold = TdApi.TextEntity(4094, 6, TdApi.TextEntityTypeBold())
        val parts = TdApi.FormattedText(text, arrayOf(bold)).messageParts().toList()
        assertEquals(text, parts.joinToString("") { it.text })
        assertTrue(parts.first().text.endsWith("🙂"))
        assertFalse(parts.first().text.needsMessageSplit())
        assertEquals(listOf(4094, 0), parts.flatMap { it.entities.map { span -> span.offset } })
        assertEquals(listOf(3, 3), parts.flatMap { it.entities.map { span -> span.length } })
    }

    @Test fun filesKeepWhitespaceAndDoNotOverwrite() {
        val root = Files.createTempDirectory("messages").toFile()
        try {
            fun write(text: String): File {
                val input = messageDocument(root, text).document.document as TdApi.InputFileLocal
                return File(input.path)
            }
            val body = "  привет🙂\n".repeat(1000)
            val first = write(body)
            val second = write(body + "2")
            assertEquals("message.txt", first.name)
            assertNotEquals(first, second)
            assertArrayEquals(body.toByteArray(), first.readBytes())
        } finally {
            root.deleteRecursively()
        }
    }
}
