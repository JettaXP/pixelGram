package com.pixelgram.desktop.ui.main

import it.tdlight.jni.TdApi
import org.junit.Assert.*
import org.junit.Test

class MusicDialogTest {
    @Test fun audioSearchUsesAllChatsAndTheServerCursor() {
        val request = musicSearch("  Clouds  ", "next")
        assertTrue(request.filter is TdApi.SearchMessagesFilterAudio)
        assertEquals("Clouds", request.query)
        assertEquals("next", request.offset)
        assertNull(request.chatList)
        assertNull(request.chatTypeFilter)
    }

    @Test fun excludesHiddenChatsAndProtectedTracksWithoutChangingOrder() {
        fun song(id: Long, allowed: Boolean = true) = TdApi.Message().apply {
            chatId = id
            canBeSaved = allowed
            content = TdApi.MessageAudio().apply { audio = TdApi.Audio().apply { title = "Track $id" } }
        }
        val page = arrayOf(song(4), song(3, false), song(2), song(1), TdApi.Message())
        assertEquals(listOf("Track 4", "Track 1"), chatTracks(page) { it != 2L }.map { it.title })
    }
}
