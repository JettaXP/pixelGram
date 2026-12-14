package com.pixelgram.desktop.telegram

import java.text.Normalizer

internal class PeerSearch {
    private val words = hashMapOf<Long, Set<String>>()
    private val initials = hashMapOf<Char, MutableSet<Long>>()

    fun update(id: Long, names: List<String>) {
        val next = names.flatMapTo(linkedSetOf()) { variants(it) }
        val previous = words.put(id, next).orEmpty()
        previous.forEach { initials[it.first()]?.remove(id) }
        next.forEach { initials.getOrPut(it.first()) { linkedSetOf() }.add(id) }
    }

    fun find(query: String): List<Long> {
        val terms = split(normalize(query))
        val candidates = terms.map { initials[it.first()] ?: return emptyList() }.minByOrNull { it.size } ?: return emptyList()
        return candidates.filter { id -> matches(words.getValue(id), terms) }
    }

    companion object {
        private val separators = Regex("""[@\s\p{Z}\-+()\[\]{}<>,.:!_;"'\x00«»‘’‚“”„]+""")
        private val accents = Regex("[\\u0300-\\u036f]+")
        private val latin = Regex("\\p{IsLatin}+")
        private val letters = "абвгґдеєёжзиїійклмнопрстуўфхцчшщъыьэюя".toList().zip(
            "a b v g g d e ye yo zh z i yi i j k l m n o p r s t u w f kh ts ch sh sch  y  e yu ya".split(' ')
        ).toMap()
        private val pairs = mapOf("ия" to "ia", "ий" to "y", "кс" to "x", "ый" to "y", "ье" to "ye")
        private val exceptions = mapOf("александр" to "alexander", "филипп" to "philip", "пётр" to "petr", "гай" to "gai", "ильин" to "ilyin")
        private val layouts = listOf("йцукенгшщзхъфывапролджэячсмитьбю", "йцукенгшщзхїфівапролджєячсмитьбю").map { keys ->
            val mapping = "qwertyuiop[]asdfghjkl;'zxcvbnm,.".zip(keys)
            (mapping + mapping.map { (a, b) -> b to a }).toMap()
        }

        private fun normalize(value: String) = accents.replace(latin.replace(value.lowercase()) {
            Normalizer.normalize(it.value, Normalizer.Form.NFD)
        }, "").replace('ł', 'l').replace('ø', 'o').replace('đ', 'd')

        private fun split(value: String) = value.split(separators).filter(String::isNotEmpty)

        private fun transliterate(value: String) = exceptions[value] ?: buildString {
            var i = 0
            while (i < value.length) {
                val pair = if (i + 1 < value.length) pairs[value.substring(i, i + 2)] else null
                append(pair ?: letters[value[i]] ?: value[i].toString())
                i += if (pair == null) 1 else 2
            }
        }

        internal fun variants(name: String): Set<String> = buildSet {
            val value = normalize(name)
            val base = if (value.any { it in letters }) "$value ${split(value).joinToString(" ", transform = ::transliterate)}" else value
            addAll(split(base))
            for (keys in layouts) addAll(split(buildString { for (c in base) append(keys[c] ?: c) }))
        }

        private fun matches(words: Set<String>, terms: List<String>) = terms.all { term -> words.any { it.startsWith(term) } }
        fun filter(query: String): (Set<String>) -> Boolean {
            val terms = split(normalize(query))
            return { terms.isNotEmpty() && matches(it, terms) }
        }
    }
}
