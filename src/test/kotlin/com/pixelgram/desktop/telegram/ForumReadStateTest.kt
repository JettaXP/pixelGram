package com.pixelgram.desktop.telegram

import org.junit.Assert.assertEquals
import org.junit.Test

class ForumReadStateTest {
    private val bugs = ForumReadState().snapshot(107, 100, 7)

    @Test fun stalePageCannotRestoreSevenAfterReading() {
        val read = bugs.readThrough(107)
        assertEquals(0, read.unread)
        assertEquals(read, read.snapshot(107, 100, 7))
        assertEquals(read, read.readThrough(101))
    }

    @Test fun partialReadKeepsBadgeUntilFreshCount() {
        val partial = bugs.readThrough(104)
        assertEquals(3, partial.snapshot(107, 104, 3).unread)
        assertEquals(3, partial.snapshot(107, 104, 3).snapshot(107, 100, 7).unread)
    }

    @Test fun newerMessageSurvivesOlderReceiptsAndPages() {
        val next = bugs.readThrough(107).incoming(108)
        assertEquals(1, next.unread)
        assertEquals(next, next.snapshot(107, 107, 0).readThrough(107).incoming(108))
        assertEquals(0, next.readThrough(108).unread)
    }

    @Test fun outgoingTailAllowsCorrectedCountWithoutMovingMarkerBack() {
        val read = bugs.readThrough(106).snapshot(107, 100, 0)
        assertEquals(0, read.unread)
        assertEquals(106L, read.marker)
        assertEquals(read, read.snapshot(107, 100, 7))
    }

    @Test fun readEventBeforeFirstPageWins() {
        assertEquals(0, ForumReadState().readThrough(107).snapshot(107, 100, 7).unread)
    }
}
