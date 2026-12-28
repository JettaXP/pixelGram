package com.pixelgram.desktop.telegram

import it.tdlight.jni.TdApi
import java.io.File
import java.nio.file.Files

internal const val MessageTextLimit = 4096

internal fun String.needsMessageSplit() =
    length > MessageTextLimit && codePointCount(0, length) > MessageTextLimit

internal fun TdApi.FormattedText.messageParts() = sequence {
    if (!text.needsMessageSplit()) {
        yield(this@messageParts)
        return@sequence
    }
    var start = 0
    var remaining = text.codePointCount(0, text.length)
    while (remaining > 0) {
        val count = minOf(remaining, MessageTextLimit)
        val end = text.offsetByCodePoints(start, count)
        val spans = entities.orEmpty().mapNotNull { entity ->
            val left = maxOf(start, entity.offset)
            val right = minOf(end, entity.offset + entity.length)
            if (right <= left) null else TdApi.TextEntity(left - start, right - left, entity.type)
        }
        yield(TdApi.FormattedText(text.substring(start, end), spans.toTypedArray()))
        start = end
        remaining -= count
    }
}

internal fun messageDocument(root: File, body: String): TdApi.InputMessageDocument {
    val folder = File(root, "text-messages")
    Files.createDirectories(folder.toPath())
    val expired = System.currentTimeMillis() - java.util.concurrent.TimeUnit.DAYS.toMillis(7)
    folder.listFiles()?.forEach { old ->
        if (old.lastModified() < expired && !Files.isSymbolicLink(old.toPath())) {
            File(old, "message.txt").delete()
            old.delete()
        }
    }
    val directory = Files.createTempDirectory(folder.toPath(), "text-").toFile()
    val file = File(directory, "message.txt")
    try {
        file.writeText(body, Charsets.UTF_8)
    } catch (failure: Exception) {
        file.delete()
        directory.delete()
        throw failure
    }
    return TdApi.InputMessageDocument().apply {
        document = TdApi.InputDocument().apply { document = TdApi.InputFileLocal(file.absolutePath) }
        caption = TdApi.FormattedText("", emptyArray())
    }
}
