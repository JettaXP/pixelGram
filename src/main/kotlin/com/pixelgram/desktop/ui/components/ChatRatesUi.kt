package com.pixelgram.desktop.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.ui.graphics.TransformOrigin
import kotlinx.coroutines.delay
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.material3.Surface
import androidx.compose.material3.Text as RateText
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import com.pixelgram.desktop.core.ChatAmount
import com.pixelgram.desktop.core.ChatConversions
import com.pixelgram.desktop.core.ConversionPrefs
import com.pixelgram.desktop.core.LocalConversion
import com.pixelgram.desktop.core.ChatToken
import com.pixelgram.desktop.core.ChatRates
import com.pixelgram.desktop.core.tr
import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.telegram.Telegram
import java.math.BigDecimal

internal class RateContext(
    val home: String,
    val highlight: Boolean,
    val suggest: Boolean,
    val conversions: ConversionPrefs = ConversionPrefs(),
    val convert: suspend (ChatAmount, String) -> BigDecimal? = ChatRates::convert,
) {
    var license by mutableStateOf<String?>(null)
}

private fun RateContext.tokens(text: String): List<ChatToken> {
    val local = ChatConversions.matches(text, conversions)
    if (!highlight) return local
    val currency = ChatRates.amounts(text).filterNot { ChatConversions.hidesMassAlias(text, it, conversions) }
    if (local.isEmpty()) return currency
    return (local + currency.filter { p -> local.none { it.range.first <= p.range.last && it.range.last >= p.range.first } })
        .sortedBy { it.range.first }
}

private val LocalRates = compositionLocalOf<RateContext?> { null }

@Composable
internal fun ChatRatesHost(telegram: Telegram, settings: AppSettings, content: @Composable () -> Unit) {
    val phone = telegram.me?.phoneNumber.orEmpty()
    val home = remember(telegram, phone) { ChatRates.home(phone) }
    val conversions = remember(settings.conversions.value) { ConversionPrefs.decode(settings.conversions.value) }
    val rates = remember(conversions, telegram, home, settings.chatRates.value, settings.inlineRates.value) {
        val options = lazy {
            kotlinx.coroutines.CompletableDeferred<List<it.tdlight.jni.TdApi.StarPaymentOption>>().also { pending ->
                telegram.send(it.tdlight.jni.TdApi.GetStarPaymentOptions()) { result ->
                    pending.complete((result as? it.tdlight.jni.TdApi.StarPaymentOptions)?.options?.toList().orEmpty())
                }
            }
        }
        RateContext(home, settings.chatRates.value, settings.inlineRates.value, conversions) { price, target ->
            val quote = if (price.code == "XTR") kotlinx.coroutines.withTimeoutOrNull(3500) {
                ChatRates.starQuote(price, target, options.value.await())
            } else null
            quote ?: ChatRates.convert(price, target)
        }
    }
    ChatRatesHost(rates, content)
}

@Composable
internal fun ChatRatesHost(rates: RateContext, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalRates provides rates, content = content)
    rates.license?.let { id ->
        com.pixelgram.desktop.ui.main.LicenseDialog(id) { rates.license = null }
    }
}

@Composable
internal fun rateSuggestion(text: String): String? {
    val rates = LocalRates.current ?: return null
    if (!text.endsWith('=')) return null
    val local = remember(text, rates.conversions) { ChatConversions.suggestion(text, rates.conversions) }
    if (local != null) return local
    if (!rates.suggest) return null
    val price = remember(text) { ChatRates.expression(text) } ?: return null
    val target = price.target(rates.home)
    return key(rates, text, target) {
        val suggestion by produceState<String?>(null) {
            value = rates.convert(price, target)?.let { ChatRates.answer(text, it, target) }
        }
        suggestion
    }
}

@Composable
internal fun pricedText(text: AnnotatedString, accent: Color, excluded: List<IntRange>, selection: MutableState<ChatToken?>): AnnotatedString {
    val rates = LocalRates.current ?: return text
    return remember(text, rates, accent, excluded, selection) {
        val amounts = rates.tokens(text.text).filter { price ->
            text.getLinkAnnotations(price.range.first, price.range.last + 1).isEmpty() &&
                excluded.none { it.first <= price.range.last && it.last >= price.range.first }
        }
        val licenses = com.pixelgram.desktop.core.LicenseReader.matches(text.text).filter { (range, _) ->
            text.getLinkAnnotations(range.first, range.last + 1).isEmpty() &&
                excluded.none { it.first <= range.last && it.last >= range.first }
        }
        if (amounts.isEmpty() && licenses.isEmpty()) text else AnnotatedString.Builder(text).apply {
            val styles = TextLinkStyles(SpanStyle(color = accent, fontWeight = FontWeight.Medium))
            for ((range, id) in licenses) {
                val action = LinkAnnotation.Clickable("license-$id", styles) { rates.license = id }
                addLink(action, range.first, range.last + 1)
            }
            for (price in amounts) {
                val action = LinkAnnotation.Clickable("amount-${price.range.first}", styles) { selection.value = price }
                addLink(action, price.range.first, price.range.last + 1)
            }
        }.toAnnotatedString()
    }
}

internal fun TextLayoutResult.amountBounds(range: IntRange): List<Rect> = buildList {
    if (range.isEmpty() || range.first < 0 || range.last >= layoutInput.text.length) return@buildList
    for (line in getLineForOffset(range.first)..getLineForOffset(range.last)) {
        val start = maxOf(range.first, getLineStart(line))
        val end = minOf(range.last + 1, getLineEnd(line, visibleEnd = true))
        if (start < end) add(getPathForRange(start, end).getBounds())
    }
}

internal class RatePosition(private val amount: IntRect, private val gap: Int) : PopupPositionProvider {
    var above by mutableStateOf(true)
        private set
    var pivot by mutableFloatStateOf(0.5f)
        private set

    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
        val x = anchorBounds.left + amount.center.x - popupContentSize.width / 2
        val above = anchorBounds.top + amount.top - gap - popupContentSize.height
        this.above = above >= gap
        val y = if (this.above) above else anchorBounds.top + amount.bottom + gap
        val left = x.coerceIn(gap, (windowSize.width - popupContentSize.width - gap).coerceAtLeast(gap))
        val edge = (gap * 2).coerceAtMost(popupContentSize.width / 2)
        pivot = (anchorBounds.left + amount.center.x - left).coerceIn(edge, popupContentSize.width - edge).toFloat() / popupContentSize.width.coerceAtLeast(1)
        return IntOffset(left, y.coerceIn(gap, (windowSize.height - popupContentSize.height - gap).coerceAtLeast(gap)))
    }
}

@Composable
internal fun RatePopup(price: ChatToken, layout: TextLayoutResult?, press: androidx.compose.ui.geometry.Offset?, close: () -> Unit) {
    val rates = LocalRates.current ?: return
    if ((price is ChatAmount && !rates.highlight) || com.pixelgram.desktop.core.AppLock.locked) {
        LaunchedEffect(Unit) { close() }
        return
    }
    val lines = layout?.amountBounds(price.range).orEmpty()
    val anchor = (press?.let { p -> lines.firstOrNull { it.contains(p) }?.copy(left = p.x, right = p.x) } ?: lines.firstOrNull())?.roundToIntRect() ?: return
    key(rates, price) {
        val gap = with(LocalDensity.current) { 8.dp.roundToPx() }
        val position = remember(anchor, gap) { RatePosition(anchor, gap) }
        var closing by remember { mutableStateOf(false) }
        Popup(
            popupPositionProvider = position,
            onDismissRequest = { closing = true },
            properties = PopupProperties(focusable = false),
        ) {
            DisableSelection {
                RateCard(price, rates, position, closing, { closing = true }, close)
            }
        }
    }
}

@Composable
private fun RateCard(price: ChatToken, rates: RateContext, position: RatePosition, closing: Boolean, dismiss: () -> Unit, close: () -> Unit) {
    val money = price as? ChatAmount
    val local = price as? LocalConversion
    val target = money?.target(rates.home).orEmpty()
    var picked by remember { mutableStateOf(local?.answer) }
    var expanded by remember { mutableStateOf(false) }
    val openness = remember { Animatable(0f) }
    var result by remember { mutableStateOf<BigDecimal?>(null) }
    var loaded by remember { mutableStateOf(local != null) }
    var showLoading by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (money == null) return@LaunchedEffect
        result = rates.convert(money, target)
        loaded = true
    }
    LaunchedEffect(loaded, expanded, picked) {
        if (expanded) return@LaunchedEffect
        if (!loaded) {
            delay(80)
            showLoading = true
        }
        delay(if (loaded) 2850 else 4920)
        dismiss()
    }
    LaunchedEffect(closing) {
        if (closing) {
            openness.animateTo(0f, tween(160, easing = LinearEasing))
            close()
        } else {
            openness.animateTo(1f, tween(320, easing = LinearEasing))
        }
    }
    val source = local?.source ?: "${money!!.amount.toPlainString()} ${money.code}"
    val value = result
    val label = when {
        local != null -> if (picked == local.answer) local.label else "≈ $picked"
        value != null -> (if (money?.code == "XTR") "≈ " else "") + ChatRates.format(value, target, true)
        loaded -> tr("Rate unavailable")
        showLoading -> tr("Loading rate…")
        else -> ""
    }
    Surface(
        onClick = { if (!local?.choices.isNullOrEmpty()) expanded = true else dismiss() },
        modifier = Modifier.graphicsLayer {
            val progress = openness.value
            val remaining = 1f - progress
            val scale = if (closing) progress else 1f - remaining * remaining * (1.14f * remaining - 0.14f)
            scaleX = 0.76f + 0.24f * scale
            scaleY = 0.57f + 0.43f * scale
            val direction = if (position.above) 1f else -1f
            transformOrigin = TransformOrigin(position.pivot, (if (position.above) 1f else 0f) + direction * 6.dp.toPx() / size.height.coerceAtLeast(1f))
            translationY = direction * 10.dp.toPx() * (1f - ratePhase(progress))
            alpha = ratePhase(progress, 0f, 0.35f)
        },
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 4.dp,
    ) {
        Column(Modifier.animateContentSize(tween(250, easing = EaseOutCubic))
            .widthIn(min = 86.dp).padding(horizontal = 14.dp, vertical = 6.dp), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
            val style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp, lineHeight = 25.sp, fontFeatureSettings = "tnum")
            Box(Modifier.graphicsLayer {
                alpha = ratePhase(openness.value, 0.13f, 0.78f)
                translationY = (if (position.above) 1f else -1f) * 5.dp.toPx() * (1f - alpha)
            }) {
                RateText(label, modifier = Modifier.graphicsLayer { alpha = 0f }.clearAndSetSemantics {}, style = style)
                if (local != null && local.choices.isNotEmpty()) {
                    androidx.compose.material3.Text("$label ▾", style = style)
                    androidx.compose.material3.DropdownMenu(expanded, { expanded = false }) {
                        local.choices.forEach { (_, result) ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { androidx.compose.material3.Text(result) },
                                onClick = { picked = result; expanded = false },
                            )
                        }
                    }
                } else if (value == null) {
                    RateText(label, style = style)
                } else {
                    AnimatedRateAmount(value, target, money?.code == "XTR", style, showLoading)
                }
            }
            RateText(source, modifier = Modifier.graphicsLayer {
                alpha = ratePhase(openness.value, 0.24f, 0.9f)
                translationY = 5.dp.toPx() * (1f - alpha)
            }, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium.copy(lineHeight = 20.sp))
        }
    }
}

private fun ratePhase(progress: Float, start: Float = 0f, end: Float = 1f): Float {
    val remaining = 1f - ((progress - start) / (end - start)).coerceIn(0f, 1f)
    return 1f - remaining * remaining * remaining
}

@Composable
private fun AnimatedRateAmount(value: BigDecimal, target: String, approximate: Boolean, style: TextStyle, replacing: Boolean) {
    val progress = remember(value, target) { Animatable(0f) }
    LaunchedEffect(value, target) { progress.animateTo(1f, tween(440, easing = LinearEasing)) }
    val prefix = if (approximate) "≈ " else ""
    val digits = remember(value, target) {
        ChatRates.format(value, target, true).substringBefore(' ').substringAfter('.', "").length
    }
    val current = value.multiply(ratePhase(progress.value).toBigDecimal()).setScale(digits, java.math.RoundingMode.HALF_UP)
    val change = if (replacing) ratePhase(progress.value * 440f / 250f) else 1f
    if (change < 1f) {
        RateText(tr("Loading rate…"), modifier = Modifier.graphicsLayer {
            translationY = -10.dp.toPx() * change
            alpha = 1f - change
        }.clearAndSetSemantics {}, style = style)
    }
    RateText(prefix + ChatRates.format(current, target, true), modifier = Modifier.graphicsLayer {
        translationY = 11.dp.toPx() * (1f - change)
        alpha = change
    }, style = style)
}
