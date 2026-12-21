package com.pixelgram.desktop.core

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

internal sealed interface ChatToken {
    val range: IntRange
}

internal data class LocalConversion(
    override val range: IntRange,
    val source: String,
    val answer: String,
    val label: String = answer,
    val choices: Map<String, String> = emptyMap(),
) : ChatToken

enum class Measure(val symbol: String, val scale: String, val names: String) {
    NM("nm", "0.000000001", "нм|нанометр|нанометра|нанометров|нанометрів|nanometer|nanometers|nanometre|nanometres|纳米|奈米"),
    UM("µm", "0.000001", "μm|um|мкм|микрон|микрона|микронов|микрометр|микрометра|микрометров|мікрометр|мікрометрів|micron|microns|micrometer|micrometers|micrometre|micrometres|mikrometer|micromètres|micrómetros|微米"),
    DM("dm", "0.1", "дм|дециметр|дециметра|дециметров|дециметрів|decimeter|decimeters|decimetre|decimetres|分米"),
    MM("mm", "0.001", "мм|міліметр|міліметрів|миллиметры|миллиметр|миллиметра|миллиметров|millimeters|millimeter|millimetre|millimetres|毫米"),
    CM("cm", "0.01", "см|сантиметр|сантиметра|сантиметров|сантиметри|сантиметрів|сантыметраў|сантыметры|centimeter|centimeters|centimetre|centimetres|zentimeter|centimètres|centimètre|centímetros|centímetro|centymetrów|centymetry|厘米|公分"),
    IN("in", "0.0254", "inch|inches|дюйм|дюйма|дюймов|дюйми|дюймів|цаля|цалі|цаляў|zoll|pouces|pouce|pulgadas|pulgada|cale|cali|英寸|英吋|″|\""),
    M("m", "1", "м|метр|метра|метров|метри|метрів|метраў|метры|meters|meter|metre|metres|mètre|mètres|metro|metros|米|公尺"),
    FT("ft", "0.3048", "foot|feet|фут|фута|футов|фути|футів|fuß|pied|pieds|pies|英尺|呎|′"),
    YD("yd", "0.9144", "yard|yards|ярд|ярда|ярдов|碼|码"),
    KM("km", "1000", "км|километр|километра|километров|километры|кілометр|кілометри|кілометрів|кіламетраў|kilometer|kilometers|kilometre|kilometres|kilomètres|kilómetros|kilometrów|公里|千米"),
    MI("mi", "1609.344", "mile|miles|миля|мили|миль|милі|міль|meilen|millas|英里"),
    UG("µg", "0.000000001", "μg|ug|mcg|мкг|микрограмм|микрограмма|микрограммов|мікрограмів|microgram|micrograms|微克"),
    MG("mg", "0.000001", "мг|миллиграмм|миллиграмма|миллиграммов|міліграмів|milligram|milligrams|milligrammes|毫克"),
    T("t", "1000", "т|тонна|тонны|тонну|тонн|тонни|tonne|tonnes|metric ton|metric tons|toneladas|tonnen|吨|噸|公噸"),
    G("g", "0.001", "г|гр|граммы|gram|grams|грамм|грамма|граммов|грам|грами|грамів|грамаў|grammes|gramme|gramm|gramos|克|公克"),
    KG("kg", "1", "кг|килограмм|килограмма|килограммов|кило|кілограм|кілограми|кілограмів|кілаграмаў|kilogram|kilograms|kgs|kilos|kilogramm|kilogrammes|kilogramos|kilogramów|千克|公斤"),
    LB("lb", "0.45359237", "lbs|pound|pounds|фунт|фунта|фунтов|фунти|фунтів|фунтаў|pfund|livres|libras|磅"),
    OZ("oz", "0.028349523125", "ounce|ounces|унция|унции|унций|унцій|унції|盎司"),
    ML("ml", "0.001", "мл|миллилитр|миллилитра|миллилитров|мілілітрів|milliliter|milliliters|millilitre|millilitres|毫升"),
    L("L", "1", "л|литр|литра|литров|літр|літра|літри|літрів|літраў|liter|liters|litre|litres|litro|litros|litrów|升|公升"),
    GAL("US gal", "3.785411784", "gal|gallon|gallons|us gallons|us gallon|гал|галлон|галлона|галлонов|галон|галони|галонів|galones|加仑|加侖"),
    IMP("imp gal", "4.54609", "uk gal|imperial gallon|imperial gallons|uk gallon|uk gallons"),
    FLOZ("fl oz", "0.0295735295625", "fluid ounce|fluid ounces"),
    C("°C", "1", "°с|° c|° с|celsius|摄氏度|攝氏度|℃"),
    F("°F", "1", "° f|fahrenheit|华氏度|華氏度|℉"),
    KMH("km/h", "1", "км/ч|км/год|км/г|kph|kmh|公里/小时|公里/小時"),
    MPH("mph", "1.609344", "mi/h|миль/ч|миль/год");

    fun convert(number: BigDecimal, target: Measure): String {
        val value = when {
            this == C && target == F -> number * BigDecimal("1.8") + BigDecimal(32)
            this == F && target == C -> (number - BigDecimal(32)).divide(BigDecimal("1.8"), MathContext.DECIMAL128)
            else -> (number * BigDecimal(scale)).divide(BigDecimal(target.scale), MathContext.DECIMAL128)
        }
        val rounded = if (value.abs() < BigDecimal("0.1")) value.round(MathContext(3, RoundingMode.HALF_UP))
            else value.setScale(2, RoundingMode.HALF_UP)
        return rounded.stripTrailingZeros().toPlainString() + " " + target.symbol
    }
}

enum class Quantity(val home: Measure, val alternative: Measure, vararg val extra: Measure) {
    Length(Measure.CM, Measure.IN, Measure.MM, Measure.M, Measure.FT, Measure.YD, Measure.DM, Measure.UM, Measure.NM),
    Distance(Measure.KM, Measure.MI),
    Mass(Measure.KG, Measure.LB, Measure.G, Measure.OZ, Measure.MG, Measure.UG, Measure.T),
    Volume(Measure.L, Measure.GAL, Measure.ML, Measure.FLOZ, Measure.IMP),
    Temperature(Measure.C, Measure.F),
    Speed(Measure.KMH, Measure.MPH);

    val units = listOf(home, alternative) + extra
}

data class ConversionPrefs(
    val zone: String = "",
    val times: Boolean = true,
    val units: Boolean = true,
    val inlineTimes: Boolean = true,
    val inlineUnits: Boolean = true,
    val showOwn: Boolean = false,
    val preferred: Map<Quantity, Measure> = emptyMap(),
    val alternatives: Map<Quantity, Measure> = emptyMap(),
) {
    fun home(q: Quantity) = preferred[q] ?: q.home
    fun other(q: Quantity) = alternatives[q]?.takeUnless { it == home(q) }
        ?: if (home(q) == q.alternative) q.home else q.alternative

    fun encode() = listOf(zone, times, units, inlineTimes, inlineUnits, showOwn,
        Quantity.entries.joinToString(",") { home(it).name },
        Quantity.entries.joinToString(",") { other(it).name }).joinToString(";")

    companion object {
        fun decode(raw: String): ConversionPrefs {
            if (raw.isEmpty()) return ConversionPrefs()
            val parts = raw.split(';')
            fun flag(index: Int, default: Boolean = true) = parts.getOrNull(index)?.toBooleanStrictOrNull() ?: default
            fun choices(index: Int): Map<Quantity, Measure> {
                val codes = parts.getOrNull(index)?.split(',') ?: return emptyMap()
                return Quantity.entries.mapNotNull { q ->
                    q.units.firstOrNull { it.name == codes.getOrNull(q.ordinal) }?.let { q to it }
                }.toMap()
            }
            return ConversionPrefs(parts.first().takeIf { it in ChatConversions.zones }.orEmpty(), flag(1), flag(2),
                flag(3), flag(4), flag(5, false), choices(6), choices(7))
        }
    }
}

internal object ChatConversions {
    private val clock = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
    val zones = (-48..56).map { ZoneOffset.ofTotalSeconds(it * 900).id.replace("Z", "+00:00") }
    private val city = buildMap {
        fun add(zone: String, aliases: String) = aliases.split('|').forEach { put(it, zone) }
        add("+03:00", "мск|msk|москва|москве|москві|маскве|московскому времени|moscow|莫斯科")
        add("Europe/Kyiv", "киев|киеву|києву|київ|київським часом|кіеў|кіеве|kyiv|kiev|基辅|基輔")
        add("Europe/Minsk", "минск|минску|мінск|мінску|minsk")
        add("Europe/London", "лондон|лондону|london|伦敦|倫敦")
        add("Europe/Berlin", "берлин|берлину|berlin|柏林")
        add("Europe/Warsaw", "варшава|варшаве|warsaw|warszawa")
        add("Europe/Paris", "париж|парижу|paris|巴黎")
        add("America/New_York", "нью-йорк|нью-йорку|new york|nyc|纽约|紐約")
        add("America/Los_Angeles", "los angeles|лос-анджелесу|лос-анджелес")
        add("Asia/Tokyo", "tokyo|токио|東京|东京")
        add("Asia/Shanghai", "beijing|пекин|пекину|北京|北京时间|北京時間")
        add("Asia/Taipei", "taipei|台北|臺北|台北時間")
        add("+01:00", "cet")
        add("+02:00", "cest|eet")
        add("+03:00", "eest")
        add("+05:00", "екб|yekt|екатеринбург|екатеринбургу")
        add("+05:30", "ist")
        add("+09:00", "jst|kst")
        add("-05:00", "est|cdt")
        add("-04:00", "edt")
        add("-06:00", "cst|mdt")
        add("-07:00", "mst|pdt")
        add("-08:00", "pst")
    }
    private val measures = buildMap {
        for (u in Measure.entries) {
            put(u.symbol.lowercase(Locale.ROOT), u)
            u.names.split('|').forEach { put(it, u) }
        }
    }
    private fun alternatives(keys: Set<String>) = keys.sortedByDescending { it.length }.joinToString("|") { Regex.escape(it) }
    private const val gap = """[\p{Zs}\t]*"""
    private const val boundary = """(?![\p{L}0-9_])"""
    private val time = Regex("""(?<![\p{L}0-9_@:.,/+−-])([01]?[0-9]|2[0-3])(?::([0-5][0-9]))?${gap}(?:(?:utc|gmt)(?:${gap}([+−-])${gap}([0-9]{1,2})(?::?([0-5][0-9]))?)?(?!${gap}[+−-]\s*[0-9]|:[0-9])|(?:(?:по|за)[\p{Zs}\t]+)?(${alternatives(city.keys)}))$boundary""", RegexOption.IGNORE_CASE)
    private val amount = Regex("""(?<![\p{L}0-9_@:.,/+\-−])([+−-]?[0-9]{1,16}(?:[.,][0-9]{1,10})?)$gap(${alternatives(measures.keys)})$boundary""", RegexOption.IGNORE_CASE)
    private val target = Regex("""(?:[\p{Zs}\t]+(?:(?:to|в)[\p{Zs}\t]+)?|→[\p{Zs}\t]*)(${alternatives(measures.keys)})$""", RegexOption.IGNORE_CASE)

    private fun timeMatch(m: MatchResult, zone: ZoneId, now: Instant): LocalConversion? {
        val (hour, minute, sign, offset, fraction, name) = m.destructured
        val id = if (name.isNotEmpty()) city[name.lowercase(Locale.ROOT)] ?: return null else {
            val minutes = (offset.toIntOrNull() ?: 0) * 60 + (fraction.toIntOrNull() ?: 0)
            if (minutes > 840) return null
            ZoneOffset.ofTotalSeconds(minutes * if (sign == "-" || sign == "−") -60 else 60).id
        }
        val from = runCatching { ZoneId.of(id) }.getOrNull()
            ?: if (id == "Europe/Kyiv") ZoneId.of("Europe/Kiev") else return null
        val date = now.atZone(from).toLocalDate()
        val local = LocalTime.of(hour.toInt(), minute.toIntOrNull() ?: 0)
        val converted = date.atTime(local).atZone(from).withZoneSameInstant(zone)
        val delta = ChronoUnit.DAYS.between(date, converted.toLocalDate())
        val result = converted.format(clock) + when (delta) {
            0L -> ""
            else -> " (" + (if (delta > 0) "+" else "") + delta + ")"
        }
        return LocalConversion(m.range, m.value, result)
    }

    fun hidesMassAlias(text: String, price: ChatAmount, prefs: ConversionPrefs): Boolean {
        if (!prefs.units || prefs.showOwn || price.code !in setOf("GBP", "GRAM")) return false
        val match = amount.matchEntire(text.substring(price.range)) ?: return false
        val name = match.groupValues[2]
        return name != "GRAM" && measures[name.lowercase(Locale.ROOT)] == prefs.home(Quantity.Mass)
    }

    private fun measurement(m: MatchResult, prefs: ConversionPrefs, inline: Boolean, explicit: Measure?): LocalConversion? {
        if (m.groupValues[2] == "GRAM") return null
        val unit = measures[m.groupValues[2].lowercase(Locale.ROOT)] ?: return null
        val q = Quantity.entries.first { unit in it.units }
        val own = unit == prefs.home(q)
        if (!inline && own && !prefs.showOwn) return null
        val to = explicit ?: if (own) prefs.other(q) else prefs.home(q)
        val sameDimension = when (q) {
            Quantity.Length, Quantity.Distance -> to in Quantity.Length.units || to in Quantity.Distance.units
            else -> to in q.units
        }
        if (to == unit || !sameDimension) return null
        val number = BigDecimal(m.groupValues[1].replace(',', '.').replace('−', '-'))
        val answer = unit.convert(number, to)
        val choices = if (own && !inline) q.units.filter { it != unit }.associate { it.symbol to unit.convert(number, it) } else emptyMap()
        return LocalConversion(m.range, m.value, answer, "≈ $answer", choices)
    }

    fun matches(text: String, prefs: ConversionPrefs, now: Instant = Instant.now(), device: ZoneId = ZoneId.systemDefault()): List<LocalConversion> {
        if ((!prefs.times && !prefs.units) || text.none { it in '0'..'9' }) return emptyList()
        return buildList {
            if (prefs.times) {
                val zone = if (prefs.zone.isBlank()) device else ZoneOffset.of(prefs.zone)
                time.findAll(text).mapNotNullTo(this) { timeMatch(it, zone, now) }
            }
            if (prefs.units) amount.findAll(text).mapNotNullTo(this) { measurement(it, prefs, false, null) }
        }.sortedBy { it.range.first }
    }

    fun suggestion(text: String, prefs: ConversionPrefs, now: Instant = Instant.now(), device: ZoneId = ZoneId.systemDefault()): String? {
        if (!text.endsWith('=')) return null
        val input = text.dropLast(1).trimEnd().takeLast(160)
        val prefix = if (text.endsWith(" =")) " " else ""
        if (prefs.inlineTimes) {
            val m = time.findAll(input).lastOrNull()
            if (m != null && m.range.last == input.lastIndex) {
                val zone = if (prefs.zone.isBlank()) device else ZoneOffset.of(prefs.zone)
                return timeMatch(m, zone, now)?.let { prefix + it.answer }
            }
        }
        if (!prefs.inlineUnits) return null
        val m = amount.findAll(input).lastOrNull() ?: return null
        val tail = input.substring(m.range.last + 1)
        val explicit = if (tail.isEmpty()) null else {
            val suffix = target.matchEntire(tail) ?: return null
            measures[suffix.groupValues[1].lowercase(Locale.ROOT)] ?: return null
        }
        return measurement(m, prefs, true, explicit)?.let { prefix + it.answer }
    }
}
