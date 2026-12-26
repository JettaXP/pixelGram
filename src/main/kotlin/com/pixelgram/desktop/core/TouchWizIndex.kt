package com.pixelgram.desktop.core

import java.security.MessageDigest
import java.text.Normalizer

internal fun touchWizIndex(album: String?, title: String?, fileName: String?): Int {
    val seed = sequenceOf(album, title, fileName)
        .map { it.orEmpty().replace('\u0000', ' ').trim { char -> char <= ' ' } }
        .firstOrNull { it.isNotEmpty() } ?: "unknown_track"
    val normalized = Normalizer.normalize(seed, Normalizer.Form.NFC)
    val digest = MessageDigest.getInstance("SHA-256").digest("v1|$normalized".toByteArray(Charsets.UTF_8))
    return digest[3].toInt() and 7
}
