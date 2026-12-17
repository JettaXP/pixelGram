package com.pixelgram.desktop.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.material3.Surface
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
import com.pixelgram.desktop.core.ChatRates
import com.pixelgram.desktop.core.tr
import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.telegram.Telegram
import java.math.BigDecimal

internal class RateContext(
    val home: String,
    val highlight: Boolean,
    val suggest: Boolean,
    val convert: suspend (ChatAmount, String) -> BigDecimal? = ChatRates::convert,
)

private val LocalRates = compositionLocalOf<RateContext?> { null }

@Composable
internal fun ChatRatesHost(telegram: Telegram, settings: AppSettings, content: @Composable () -> Unit) {
    val phone = telegram.me?.phoneNumber.orEmpty()
    val home = remember(telegram, phone) { ChatRates.home(phone) }
    val rates = remember(telegram, home, settings.chatRates.value, settings.inlineRates.value) {
        val options = lazy {
            kotlinx.coroutines.CompletableDeferred<List<it.tdlight.jni.TdApi.StarPaymentOption>>().also { pending ->
                telegram.send(it.tdlight.jni.TdApi.GetStarPaymentOptions()) { result ->
                    pending.complete((result as? it.tdlight.jni.TdApi.StarPaymentOptions)?.options?.toList().orEmpty())
                }
            }
        }
        RateContext(home, settings.chatRates.value, settings.inlineRates.value) { price, target ->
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
}

@Composable
internal fun rateSuggestion(text: String): String? {
    val rates = LocalRates.current ?: return null
    if (!rates.suggest || !text.endsWith('=')) return null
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
internal fun pricedText(text: AnnotatedString, accent: Color, excluded: List<IntRange>, selection: MutableState<ChatAmount?>): AnnotatedString {
    val rates = LocalRates.current ?: return text
    if (!rates.highlight) return text
    return remember(text, rates, accent, excluded, selection) {
        val amounts = ChatRates.amounts(text.text).filter { price ->
            text.getLinkAnnotations(price.range.first, price.range.last + 1).isEmpty() &&
                excluded.none { it.first <= price.range.last && it.last >= price.range.first }
        }
        if (amounts.isEmpty()) text else AnnotatedString.Builder(text).apply {
            val styles = TextLinkStyles(SpanStyle(color = accent, fontWeight = FontWeight.Medium))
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
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
        val x = anchorBounds.left + amount.center.x - popupContentSize.width / 2
        val above = anchorBounds.top + amount.top - gap - popupContentSize.height
        val y = if (above >= gap) above else anchorBounds.top + amount.bottom + gap
        return IntOffset(x.coerceIn(gap, (windowSize.width - popupContentSize.width - gap).coerceAtLeast(gap)),
            y.coerceIn(gap, (windowSize.height - popupContentSize.height - gap).coerceAtLeast(gap)))
    }
}

@Composable
internal fun RatePopup(price: ChatAmount, layout: TextLayoutResult?, press: androidx.compose.ui.geometry.Offset?, close: () -> Unit) {
    val rates = LocalRates.current ?: return
    if (!rates.highlight || com.pixelgram.desktop.core.AppLock.locked) {
        LaunchedEffect(Unit) { close() }
        return
    }
    val lines = layout?.amountBounds(price.range).orEmpty()
    val anchor = (press?.let { p -> lines.firstOrNull { it.contains(p) }?.copy(left = p.x, right = p.x) } ?: lines.firstOrNull())?.roundToIntRect() ?: return
    val gap = with(LocalDensity.current) { 8.dp.roundToPx() }
    key(rates, price) {
        var closing by remember { mutableStateOf(false) }
        Popup(popupPositionProvider = remember(anchor, gap) { RatePosition(anchor, gap) }, onDismissRequest = { closing = true }, properties = PopupProperties(focusable = false)) {
            DisableSelection {
                RateCard(price, rates, closing, { closing = true }, close)
            }
        }
    }
}

@Composable
private fun RateCard(price: ChatAmount, rates: RateContext, closing: Boolean, dismiss: () -> Unit, close: () -> Unit) {
    val target = price.target(rates.home)
    val entrance = remember { Animatable(0f) }
    var result by remember { mutableStateOf<BigDecimal?>(null) }
    var failed by remember { mutableStateOf(false) }
    val onClosed by rememberUpdatedState(close)
    LaunchedEffect(closing) {
        entrance.animateTo(if (closing) 0f else 1f, tween(if (closing) 140 else 220))
        if (closing) onClosed()
    }
    LaunchedEffect(rates, price, target) {
        withFrameNanos { }
        result = rates.convert(price, target)
        failed = result == null
    }
    Surface(onClick = dismiss, enabled = !closing, modifier = Modifier.graphicsLayer {
        alpha = entrance.value
        scaleX = 0.84f + 0.16f * entrance.value
        scaleY = scaleX
    }, shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurface, shadowElevation = 4.dp) {
        Column(Modifier.widthIn(min = 104.dp, max = 260.dp).padding(horizontal = 14.dp, vertical = 8.dp)) {
            Text("${price.amount.toPlainString()} ${price.code}", style = MaterialTheme.typography.labelMedium, translate = false)
            val value = result
            when {
                failed -> Text(tr("Rate unavailable"))
                value == null -> Text(tr("Loading rate…"))
                else -> AnimatedRateAmount(value, target, price.code == "XTR")
            }
        }
    }
}

@Composable
private fun AnimatedRateAmount(value: BigDecimal, target: String, approximate: Boolean) {
    val progress = remember(value, target) { Animatable(0f) }
    LaunchedEffect(value, target) { progress.animateTo(1f, tween(440, easing = Easing { fraction ->
        val remaining = 1f - fraction
        1f - remaining * remaining * remaining
    })) }
    val prefix = if (approximate) "≈ " else ""
    val style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum")
    Box {
        Text(prefix + ChatRates.format(value, target, true), modifier = Modifier.graphicsLayer { alpha = 0f }.clearAndSetSemantics {}, style = style, translate = false)
        Text(prefix + ChatRates.format(value.multiply(progress.value.toBigDecimal()), target, true),
            color = MaterialTheme.colorScheme.primary, style = style, translate = false)
    }
}
