package com.pixelgram.desktop.core

object Changelog {
    fun section(version: String): String? {
        val raw = runCatching {
            Changelog::class.java.getResourceAsStream("/CHANGELOG.md")?.bufferedReader()?.readText()
        }.getOrNull() ?: return null
        val lines = raw.lines()
        val start = lines.indexOfFirst { it.isHeading(version) }
        if (start < 0) return null
        val end = lines.drop(start + 1).indexOfFirst { it.startsWith(HeadingPrefix) }
            .takeIf { it >= 0 }?.let { start + 1 + it } ?: lines.size
        return lines.subList(start + 1, end)
            .map(String::trim)
            .filter(String::isNotEmpty)
            .joinToString("\n")
    }

    private fun String.isHeading(version: String): Boolean =
        this == "$HeadingPrefix$version" || this.startsWith("$HeadingPrefix$version ")

    private const val HeadingPrefix = "## "
}
