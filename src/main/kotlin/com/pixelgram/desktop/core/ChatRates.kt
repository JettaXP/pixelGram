package com.pixelgram.desktop.core

import it.tdlight.jni.TdApi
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

internal data class ChatAmount(val amount: BigDecimal, val code: String, override val range: IntRange, val targetCode: String? = null) : ChatToken {
    fun target(home: String) = targetCode ?: when {
        code != home -> home
        home == "USD" -> "EUR"
        else -> "USD"
    }
}

internal object ChatRates {
    private val symbols = mapOf(
        "USD" to "$", "EUR" to "€", "RUB" to "₽", "GBP" to "£", "JPY" to "¥", "KZT" to "₸", "UAH" to "₴",
        "TRY" to "₺", "INR" to "₹", "ILS" to "₪", "KRW" to "₩", "GEL" to "₾", "AZN" to "₼", "AMD" to "֏",
        "VND" to "₫", "THB" to "฿", "PHP" to "₱", "NGN" to "₦", "BTC" to "₿", "XTR" to "⭐",
    )
    private val aliases = symbols.entries.associate { it.value to it.key } + mapOf(
        "US$" to "USD", "CA$" to "CAD", "AU$" to "AUD", "HK$" to "HKD", "NZ$" to "NZD",
        "CN¥" to "CNY", "JP¥" to "JPY", "R$" to "BRL",
        "★" to "XTR", "ГРН" to "UAH", "РУБ" to "RUB", "ZŁ" to "PLN", "Ξ" to "ETH",
    )
    private val names = buildMap {
        fun add(code: String, words: String) = words.split('|').forEach { put(it.uppercase(Locale.ROOT), code) }
        add("USD", "доллар|доллара|долларов|доллары|долларах|долл|долар|долари|доларів|бакс|бакса|баксов|баксів|баксами|баксу|дол|доллары сша|долларов сша|доллар сша|баксы|баксах|бакси|баксів|dollar|dollars|buck|bucks")
        add("UAH", "гривна|гривны|гривен|гривну|гривне|гривной|гривнами|гривнах|гривня|гривні|гривні́|гривень|гривню|гривнею|гривнями|гривнях|грн|hryvnia|hryvnias|hryvna|hryvnas")
        add("RUB", "рубль|рубля|рублей|рубли|рублях|рублів|рублі|руб|р|рублей рф|рубля рф|рубль рф|рубликов|рублик|рублями|ruble|rubles|rouble|roubles|российский рубль|российских рубля|российских рублей")
        add("BYN", "белорусский рубль|белорусских рубля|белорусских рублей|белорусские рубли|бел. руб.|белорусских руб.|беларускі рубель|беларускія рублі|беларускіх рублёў|белруб|белрубля|белрублей|бун|буна|буны|бунов|бунаў|belarusian ruble|belarusian rubles")
        add("KZT", "тенге|теңге|tenge|тг")
        add("EUR", "евро|євро|еврик|еврика|евриков|еврики|euro|euros")
        add("GBP", "фунт|фунта|фунтов|фунты|фунтах|pound|pounds|quid")
        add("PLN", "злотый|злотого|злотых|злотые|злотих|zloty|zlotys|złoty|złote|złotych|zł")
        add("CZK", "kč")
        add("TRY", "лира|лиры|лир|лирах|lira|liras")
        add("JPY", "иена|иены|иен|иенах|йена|йены|йен|йенах|yen")
        add("CNY", "юань|юаня|юаней|юани|юанях|yuan")
        add("INR", "рупия|рупии|рупий|рупиях|rupee|rupees")
        add("CHF", "франк|франка|франков|франки|франках|franc|francs")
        add("UZS", "сум|сума|сумов|сумы|сумах|soʻm")
        add("KGS", "сом|сома|сомов|сомах|som")
        add("AMD", "драм|драма|драмов|драмы|драмах|dram|drams")
        add("GEL", "лари|lari")
        add("AED", "дирхам|дирхама|дирхамов|дирхамы|дирхамах|dirham|dirhams")
        add("THB", "бат|бата|батов|баты|батах|baht")
        add("ILS", "шекель|шекеля|шекелей|шекели|шекелях|shekel|shekels")
        add("VND", "донг|донга|донгов|đồng|dong")
        add("CAD", "canadian dollar|canadian dollars|канадских долларов")
        add("AUD", "australian dollar|australian dollars|австралийских долларов")
        add("XTR", "звезда|звезды|звёзды|звезд|звёзд|звездах|звёздах|звездами|звёздами|звезду|зірка|зірки|зірок|star|stars")
        add("GRAM", "грам|грама|грамы|грамов|граму|грамом|грамам|грамами|грамах|грамм|грамма|граммы|граммов|грамів|gram|grams|тон|тона|тонов|тоны|тону|тоном|тонам|тонами|тонах|тонів|тонкоин|тонкоина|тонкоинов|ton|toncoin|toncoins")
        add("BTC", "биткоин|биткоина|биткоины|биткоинов|биткоинах|биткойн|биткойна|биткойнов|биткойны|биткойнах|біткоїн|біткоїни|біткоїнів|bitcoin|bitcoins")
        add("ETH", "эфир|эфира|эфиры|эфиров|эфириум|эфириума|эфириумов|эфириумах|ethereum|ether")
        add("USDT", "юсдт|тезер|тезера|тезеры|тезеров|tether")
    }
    private val crypto = mapOf(
        "BTC" to "bitcoin", "ETH" to "ethereum", "TON" to "the-open-network", "GRAM" to "the-open-network", "USDT" to "tether",
        "USDC" to "usd-coin", "BNB" to "binancecoin", "SOL" to "solana", "XRP" to "ripple",
        "DOGE" to "dogecoin", "LTC" to "litecoin", "TRX" to "tron", "ADA" to "cardano",
        "XMR" to "monero", "XNO" to "nano", "DOT" to "polkadot", "AVAX" to "avalanche-2", "DAI" to "dai",
        "SHIB" to "shiba-inu", "BCH" to "bitcoin-cash", "NOT" to "notcoin", "LINK" to "chainlink",
    )
    private val codes = java.util.Currency.getAvailableCurrencies().mapTo(mutableSetOf()) { it.currencyCode } + regionCurrencies.values + crypto.keys + names.values + setOf("CZK", "CHF", "THB", "VND", "PHP", "NGN", "KRW", "AZN")
    private const val decimal = """[+−-]?(?:[0-9]{1,3}(?:[ \u00a0\u202f.,’'][0-9]{3}){1,5}|[0-9]{1,18})(?:[.,][0-9]{1,18})?"""
    private const val number = """$decimal[kKкК]?"""
    private val labels = (names.keys + aliases.keys).sortedByDescending { it.length }.joinToString("|") { Regex.escape(it) }
    private val unit = """(?:$labels|[a-zA-Z]{3,5})"""
    private val pattern = Regex("""(?iu)(?<![\p{L}\p{N}_@/])(?<![0-9][.,])(?:($number)[\p{Zs}\t]*($unit)|([+−-]?)($unit)[\p{Zs}\t]*($number))(?![\p{L}\p{M}\p{N}_/]|[.,][0-9])""")
    private val ambiguous = setOf("ALL", "TRY", "MAD", "TOP", "PEN", "GEL", "BAM", "SOS", "NOT", "LINK", "COP", "BOB", "CUP", "RUB", "Р")
    private val explicitTarget = Regex("""(?i)[\p{Zs}\t]+(?:(to)[\p{Zs}\t]+)?([a-z]{3,5})$""")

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
            val token = match.groups[2]?.value ?: match.groupValues[4]
            val upper = token.uppercase(Locale.ROOT)
            val code = aliases[upper] ?: names[upper] ?: upper
            if (code !in codes || (upper in ambiguous && token != upper && match.groups[4] != null)) {
                start = match.range.first + 1
                continue
            }
            val raw = match.groups[1]?.value ?: (match.groupValues[3] + match.groupValues[5])
            val value = parseAmount(raw, code)
            if (value != null) result += ChatAmount(value, code, match.range)
            start = match.range.last + 1
        }
        return result
    }

    private fun parseAmount(raw: String, code: String, abbreviated: Boolean = false): BigDecimal? {
        if (!abbreviated && raw.last() in "kKкК") return parseAmount(raw.dropLast(1), code, abbreviated = true)?.movePointRight(3)
        val digits = raw.replace('−', '-').filterNot { it.isWhitespace() || it == '\'' || it == '’' }
        val separator = digits.indexOfLast { it == ',' || it == '.' }
        if (separator < 0) return digits.toBigDecimalOrNull()
        val whole = digits.take(separator)
        val grouped = digits[separator] in whole ||
            (!abbreviated && digits.length - separator == 4 && code !in crypto && whole.trimStart('+', '-') != "0" &&
                '.' !in whole && ',' !in whole)
        val integer = whole.filterNot { it == '.' || it == ',' }
        val fraction = digits.substring(separator + 1)
        return (if (grouped) integer + fraction else "$integer.$fraction").toBigDecimalOrNull()
    }

    fun expression(text: String): ChatAmount? {
        if (!text.endsWith('=')) return null
        val input = text.dropLast(1).trimEnd()
        val targetMatch = explicitTarget.find(input)
        val targetCode = targetMatch?.groupValues?.get(2)?.uppercase(Locale.ROOT)
        if (targetCode != null && targetCode !in codes && targetCode !in names) return null
        if (targetMatch != null && targetCode != null && targetCode in codes) {
            val source = input.take(targetMatch.range.first)
            val normalized = if (targetMatch.groups[1] != null && source.endsWith("ush", ignoreCase = true)) {
                source.dropLast(3) + "USD"
            } else source
            val amount = amounts(normalized).lastOrNull()?.takeIf { it.range.last == normalized.lastIndex }
            if (amount != null) return amount.copy(targetCode = targetCode)
        }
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

    internal fun starQuote(price: ChatAmount, target: String, options: List<TdApi.StarPaymentOption>): BigDecimal? {
        if (price.code != "XTR") return null
        val pack = options.filter { it.currency == target && it.starCount > 0L && it.amount > 0L }
            .minByOrNull { (price.amount.abs() - it.starCount.toBigDecimal()).abs() } ?: return null
        val digits = runCatching { java.util.Currency.getInstance(target).defaultFractionDigits }.getOrNull()?.takeIf { it >= 0 } ?: return null
        return BigDecimal.valueOf(pack.amount, digits).multiply(price.amount).divide(pack.starCount.toBigDecimal(), MathContext.DECIMAL128)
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
            val table = fetch("https://api.coingecko.com/api/v3/simple/price?ids=${crypto.values.distinct().joinToString(",")}&vs_currencies=usd")
            crypto.mapNotNull { (symbol, id) ->
                positive((table[id] as? Map<*, *>)?.get("usd"))?.let { symbol to it }
            }.toMap()
        } else emptyMap()
        quote(price, target, rates, coins)
    }

    internal fun quote(price: ChatAmount, target: String, rates: Map<String, BigDecimal>, coins: Map<String, BigDecimal>): BigDecimal? {
        val source = if (price.code == "GRAM") "TON" else price.code
        val usd = if (price.code == "XTR") price.amount.multiply(BigDecimal("0.013"))
        else (coins[price.code] ?: coins[source])?.multiply(price.amount) ?: price.amount.divide(
            rates[source] ?: return null, MathContext.DECIMAL128,
        )
        return usd.multiply(if (target == "USD") BigDecimal.ONE else rates[target] ?: return null)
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
