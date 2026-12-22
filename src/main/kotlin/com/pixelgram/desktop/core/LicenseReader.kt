package com.pixelgram.desktop.core

internal object LicenseReader {
    private val aliases = buildMap {
        for ((key, version) in listOf("GPL" to "3.0", "GPL" to "2.0", "AGPL" to "3.0", "LGPL" to "2.1", "LGPL" to "3.0")) {
            for (separator in listOf("", "-", " ", "v", " v")) {
                for (value in listOf(version, version.removeSuffix(".0"))) {
                    val short = "$key$separator$value"
                    put(short, "$key-$version-only")
                    put("$short-only", "$key-$version-only")
                    if (key != "LGPL") {
                        put("$short+", "$key-$version-or-later")
                        put("$short-or-later", "$key-$version-or-later")
                    }
                }
            }
        }
        for (name in listOf("MIT", "Apache-2.0", "MPL-2.0", "BSD-2-Clause", "BSD-3-Clause", "ISC", "CC0-1.0", "Unlicense", "Zlib")) put(name, name)
        put("Apache 2.0", "Apache-2.0")
        put("Apache2", "Apache-2.0")
        put("MPL2", "MPL-2.0")
        put("BSD3", "BSD-3-Clause")
        put("BSD2", "BSD-2-Clause")
        put("CC0", "CC0-1.0")
    }.mapKeys { it.key.lowercase() }
    private val pattern = Regex("""(?<![\p{L}\p{N}_-])(?:${aliases.keys.sortedByDescending { it.length }.joinToString("|") { Regex.escape(it) }})(?![\p{L}\p{N}_+-]|\.\d)""", RegexOption.IGNORE_CASE)

    fun matches(text: String) = pattern.findAll(text).mapNotNull { match ->
        val id = aliases[match.value.lowercase()] ?: return@mapNotNull null
        if (id == "MIT" && match.value != "MIT") return@mapNotNull null
        match.range to id
    }.toList()

    fun text(id: String): String {
        require(id in aliases.values)
        return requireNotNull(javaClass.getResourceAsStream("/licenses/$id.txt")).bufferedReader().use { it.readText() }
    }
}
