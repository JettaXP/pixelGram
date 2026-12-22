package com.pixelgram.desktop.telegram

internal fun hiddenFor(value: String, owner: Long): Set<Long> {
    if (owner == 0L) return emptySet()
    val prefix = "$owner:"
    return value.splitToSequence(',').filter { it.startsWith(prefix) }
        .mapNotNull { it.removePrefix(prefix).toLongOrNull() }.filter { it != 0L }.toCollection(linkedSetOf())
}

internal fun changeHidden(value: String, owner: Long, chat: Long, hide: Boolean): String {
    if (owner == 0L || chat == 0L) return value
    val entries = value.splitToSequence(',').filter { it.isNotBlank() }.toCollection(linkedSetOf())
    val key = "$owner:$chat"
    if (hide) entries.add(key) else entries.remove(key)
    return entries.joinToString(",")
}
