package com.pixelgram.desktop.telegram

internal data class ForumReadState(val last: Long = 0, val marker: Long = 0, val unread: Int = 0) {
    fun readThrough(id: Long): ForumReadState {
        if (id <= marker) return this
        return copy(marker = id, unread = if (last in 1..id) 0 else unread)
    }

    fun snapshot(latest: Long, cursor: Long, count: Int): ForumReadState {
        val current = readThrough(cursor)
        if (latest < last) return current
        val remaining = when {
            latest in 1..current.marker -> 0
            latest == last && cursor < marker -> minOf(current.unread, count)
            else -> count
        }
        return current.copy(last = latest, unread = remaining)
    }

    fun incoming(id: Long): ForumReadState =
        if (id <= last || id <= marker) this else copy(last = id, unread = unread + 1)
}
