package com.pixelgram.desktop.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import com.pixelgram.desktop.core.ChatAmount
import com.pixelgram.desktop.core.ChatRates
import com.pixelgram.desktop.core.tr
import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.telegram.Telegram
import java.math.BigDecimal

private class RateContext(val home: String, val highlight: Boolean, val suggest: Boolean) {
    var selected by mutableStateOf<ChatAmount?>(null)
}

private val LocalRates = compositionLocalOf<RateContext?> { null }

@Composable
internal fun ChatRatesHost(telegram: Telegram, settings: AppSettings, content: @Composable () -> Unit) {
    val phone = telegram.me?.phoneNumber.orEmpty()
    val home = remember(telegram, phone) { ChatRates.home(phone) }
    val rates = remember(telegram, home, settings.chatRates.value, settings.inlineRates.value) {
        RateContext(home, settings.chatRates.value, settings.inlineRates.value)
    }
    CompositionLocalProvider(LocalRates provides rates, content = content)
    rates.selected?.let { price ->
        if (!com.pixelgram.desktop.core.AppLock.locked) RateDialog(price, home) { rates.selected = null }
        else LaunchedEffect(rates) { rates.selected = null }
    }
}

@Composable
internal fun rateSuggestion(text: String): String? {
    val rates = LocalRates.current ?: return null
    if (!rates.suggest || !text.endsWith('=')) return null
    val price = remember(text) { ChatRates.expression(text) } ?: return null
    val target = price.target(rates.home)
    return key(text, target) {
        val suggestion by produceState<String?>(null) {
            value = ChatRates.convert(price, target)?.let { ChatRates.answer(text, it, target) }
        }
        suggestion
    }
}

@Composable
internal fun pricedText(text: AnnotatedString, accent: Color, excluded: List<IntRange> = emptyList()): AnnotatedString {
    val rates = LocalRates.current ?: return text
    if (!rates.highlight) return text
    return remember(text, rates, accent, excluded) {
        val amounts = ChatRates.amounts(text.text).filter { price ->
            price.code != rates.home && text.getLinkAnnotations(price.range.first, price.range.last + 1).isEmpty() &&
                excluded.none { it.first <= price.range.last && it.last >= price.range.first }
        }
        if (amounts.isEmpty()) text else AnnotatedString.Builder(text).apply {
            val styles = TextLinkStyles(SpanStyle(color = accent, fontWeight = FontWeight.Medium, background = accent.copy(alpha = 0.10f)))
            for (price in amounts) {
                val action = LinkAnnotation.Clickable("amount-${price.range.first}", styles) { rates.selected = price }
                addLink(action, price.range.first, price.range.last + 1)
            }
        }.toAnnotatedString()
    }
}

@Composable
private fun RateDialog(price: ChatAmount, target: String, close: () -> Unit) {
    val progress = remember(price, target) { Animatable(0f) }
    var result by remember(price, target) { mutableStateOf<BigDecimal?>(null) }
    var failed by remember(price, target) { mutableStateOf(false) }
    LaunchedEffect(price, target) {
        result = ChatRates.convert(price, target)
        failed = result == null
        if (!failed) progress.animateTo(1f, tween(650))
    }
    AlertDialog(
        onDismissRequest = close,
        title = { Text("${price.amount.toPlainString()} ${price.code}") },
        text = {
            val value = result
            when {
                failed -> Text(tr("Rate unavailable"))
                value == null -> Text(tr("Loading rate…"))
                else -> Text(
                    ChatRates.format(value.multiply(progress.value.toBigDecimal()), target, true),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.headlineMedium,
                )
            }
        },
        confirmButton = { TextButton(onClick = close) { Text(tr("Close")) } },
    )
}
