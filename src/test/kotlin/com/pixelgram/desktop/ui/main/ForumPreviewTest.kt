package com.pixelgram.desktop.ui.main

import it.tdlight.jni.TdApi
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForumPreviewTest {
    private val message = TdApi.Message().apply { id = 91L; topicId = TdApi.MessageTopicForum(3) }
    private val topic = TdApi.ForumTopic().apply {
        info = TdApi.ForumTopicInfo().apply { forumTopicId = 3 }
        unreadCount = 1
        lastReadInboxMessageId = 90L
    }

    @Test fun onlyIncomingUnreadInMatchingTopic() {
        assertTrue(unreadForumPreview(message, topic))
        message.isOutgoing = true
        assertFalse(unreadForumPreview(message, topic))
        message.isOutgoing = false
        message.topicId = TdApi.MessageTopicForum(4)
        assertFalse(unreadForumPreview(message, topic))
    }

    @Test fun readMarkerOrZeroCountClearsHighlight() {
        topic.lastReadInboxMessageId = message.id
        assertFalse(unreadForumPreview(message, topic))
        topic.lastReadInboxMessageId = 90L
        topic.unreadCount = 0
        assertFalse(unreadForumPreview(message, topic))
    }
}
