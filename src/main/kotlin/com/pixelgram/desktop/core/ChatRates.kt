package com.pixelgram.desktop.core

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.net.HttpURLConnection
import java.net.URL
import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal data class ChatAmount(val amount: BigDecimal, val code: String, val range: IntRange) {
    fun target(home: String) = when {
        code != home -> home
        home == "USD" -> "EUR"
        else -> "USD"
    }
}

internal object ChatRates {
    private val symbols = mapOf("USD" to "$", "EUR" to "€", "UAH" to "₴", "GBP" to "£", "RUB" to "₽", "JPY" to "¥", "BTC" to "₿", "INR" to "₹", "TRY" to "₺", "KZT" to "₸", "ILS" to "₪")
    private val aliases = symbols.entries.associate { it.value to it.key } + mapOf("ГРН" to "UAH", "РУБ" to "RUB", "ZŁ" to "PLN", "Ξ" to "ETH")
    private val crypto = mapOf(
        "BTC" to "bitcoin", "ETH" to "ethereum", "TON" to "the-open-network", "USDT" to "tether",
        "USDC" to "usd-coin", "BNB" to "binancecoin", "SOL" to "solana", "XRP" to "ripple",
        "DOGE" to "dogecoin", "LTC" to "litecoin", "TRX" to "tron", "ADA" to "cardano",
        "XMR" to "monero", "DOT" to "polkadot", "AVAX" to "avalanche-2", "DAI" to "dai",
        "SHIB" to "shiba-inu", "BCH" to "bitcoin-cash", "NOT" to "notcoin", "LINK" to "chainlink",
    )
    private val codes = regionCurrencies.values.toSet() + crypto.keys
    private const val number = """[+-]?(?:[0-9]{1,3}(?:[ \u00a0\u202f][0-9]{3}){1,5}|[0-9]{1,18})(?:[.,][0-9]{1,18})?"""
    private const val unit = """(?:[a-zA-Z]{3,5}|[гГ][рР][нН]|[рР][уУ][бБ]|[zZ][łŁ]|[$€₴£₽¥₿₹₺₸₪Ξ])"""
    private val pattern = Regex("""(?<![\p{L}\p{N}_@/])(?<![0-9][.,])(?:($number)[\p{Zs}\t]?($unit)|($unit)[\p{Zs}\t]?($number))(?![\p{L}\p{N}_]|[.,][0-9])""")
    private val ambiguous = setOf("ALL", "TRY", "MAD", "TOP", "PEN", "GEL", "BAM", "SOS", "NOT", "LINK", "COP", "BOB", "CUP", "RUB")

    fun home(phone: String): String {
        val digits = phone.filter(Char::isDigit)
        val region = if (digits.isEmpty()) null else runCatching {
            val phones = PhoneNumberUtil.getInstance()
            val number = phones.parse("+$digits", null)
            phones.getRegionCodeForNumber(number) ?: phones.getRegionCodeForCountryCode(number.countryCode)
        }.getOrNull()
        return regionCurrencies[region] ?: regionCurrencies[Locale.getDefault().country] ?: "USD"
    }

    fun amounts(text: String): List<ChatAmount> {
        if (text.none { it in '0'..'9' }) return emptyList()
        val result = mutableListOf<ChatAmount>()
        var start = 0
        while (start < text.length) {
            val match = pattern.find(text, start) ?: break
            val token = match.groups[2]?.value ?: match.groupValues[3]
            val upper = token.uppercase(Locale.ROOT)
            val code = aliases[upper] ?: upper
            if (code !in codes || (upper in ambiguous && token != upper && match.groups[3] != null)) {
                start = match.range.first + 1
                continue
            }
            val value = (match.groups[1]?.value ?: match.groupValues[4]).filterNot(Char::isWhitespace).replace(',', '.').toBigDecimalOrNull()
            if (value != null) result += ChatAmount(value, code, match.range)
            start = match.range.last + 1
        }
        return result
    }

    fun expression(text: String): ChatAmount? {
        if (!text.endsWith('=')) return null
        val input = text.dropLast(1).trimEnd()
        return amounts(input).lastOrNull()?.takeIf { it.range.last == input.lastIndex }
    }

    fun format(value: BigDecimal, code: String, spaced: Boolean): String {
        val decimals = when {
            value.signum() != 0 && value.abs() < BigDecimal("0.01") -> (value.scale() - value.precision() + 3).coerceIn(2, 18)
            code in crypto -> 8
            else -> 2
        }
        val digits = value.setScale(decimals, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
        return digits + (if (spaced || code !in symbols) " " else "") + (symbols[code] ?: code)
    }

    fun answer(text: String, value: BigDecimal, target: String): String {
        val gap = if (text.endsWith(" =")) " " else ""
        return gap + format(value, target, false)
    }

    private class Table(val lifetime: Long) {
        private val mutex = Mutex()
        private var retryAfter = 0L
        private var updated = 0L
        private var data = emptyMap<String, BigDecimal>()

        suspend fun get(load: suspend () -> Map<String, BigDecimal>) = mutex.withLock {
            val now = System.currentTimeMillis()
            if (now >= retryAfter || now < updated) {
                val fresh = load()
                if (fresh.isNotEmpty()) {
                    data = fresh
                    updated = now
                }
                retryAfter = now + if (fresh.isEmpty()) 30_000 else lifetime
            }
            if (now - updated in 0..lifetime * 4) data else emptyMap()
        }
    }

    private val daily = Table(6 * 3600_000L)
    private val live = Table(300_000L)

    suspend fun convert(price: ChatAmount, target: String): BigDecimal? = withContext(Dispatchers.IO) {
        val rates = daily.get {
            val primary = dailyRates("https://latest.currency-api.pages.dev/v1/currencies/usd.json")
            primary.ifEmpty {
                currentCoroutineContext().ensureActive()
                dailyRates("https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies/usd.json")
            }
        }
        val coins = if (price.code in crypto) live.get {
            currentCoroutineContext().ensureActive()
            val table = fetch("https://api.coingecko.com/api/v3/simple/price?ids=${crypto.values.joinToString(",")}&vs_currencies=usd")
            crypto.mapNotNull { (symbol, id) ->
                positive((table[id] as? Map<*, *>)?.get("usd"))?.let { symbol to it }
            }.toMap()
        } else emptyMap()
        val usd = coins[price.code]?.multiply(price.amount) ?: price.amount.divide(
            rates[price.code] ?: return@withContext null, MathContext.DECIMAL128,
        )
        usd.multiply(if (target == "USD") BigDecimal.ONE else rates[target] ?: return@withContext null)
    }

    private fun positive(value: Any?) = (value as? Number)?.toString()?.toBigDecimalOrNull()?.takeIf { it.signum() > 0 && it.scale() in -40..60 }

    private fun dailyRates(url: String): Map<String, BigDecimal> {
        val table = fetch(url)["usd"] as? Map<*, *> ?: return emptyMap()
        return table.mapNotNull { (key, value) -> positive(value)?.let { key.toString().uppercase(Locale.ROOT) to it } }
            .toMap().takeIf { it["USD"]?.compareTo(BigDecimal.ONE) == 0 && "EUR" in it }.orEmpty()
    }

    private fun fetch(url: String): Map<*, *> = runCatching {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 3500
            connection.readTimeout = 4500
            connection.setRequestProperty("User-Agent", "pixelGram/1.0")
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            com.pixelgram.desktop.ui.webapp.MiniJson.parse(body) as Map<*, *>
        } finally {
            connection.disconnect()
        }
    }.getOrNull() ?: emptyMap<String, Any>()
}
