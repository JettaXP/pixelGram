package com.pixelgram.desktop.ui.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.ui.components.Text
import it.tdlight.jni.TdApi

@Composable
internal fun CollectibleUsername(telegram: Telegram, name: String, names: List<String>, choose: (String) -> Unit, close: () -> Unit) = key(name) {
    var info by remember { mutableStateOf<TdApi.CollectibleItemInfo?>(null) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(name) {
        telegram.send(TdApi.GetCollectibleItemInfo(TdApi.CollectibleItemTypeUsername(name))) {
            info = it as? TdApi.CollectibleItemInfo
            loading = false
        }
    }
    val links = androidx.compose.ui.platform.LocalUriHandler.current
    AlertDialog(onDismissRequest = close, title = { Text("@$name") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (loading) LoadingIndicator() else info?.let { item ->
                val date = java.text.DateFormat.getDateInstance(java.text.DateFormat.LONG).format(java.util.Date(item.purchaseDate * 1000L))
                Text(date)
                if (item.cryptocurrencyAmount > 0) Text("${java.math.BigDecimal.valueOf(item.cryptocurrencyAmount, 9).stripTrailingZeros().toPlainString()} TON", style = MaterialTheme.typography.headlineSmall)
                if (item.amount > 0 && item.currency.isNotBlank()) Text(formatPrice(item.amount, item.currency))
                if (item.url.startsWith("https://fragment.com/")) TextButton(onClick = { links.openUri(item.url) }) { Text("Fragment") }
            } ?: Text("No purchase information available")
            names.filterNot { it == name }.forEach { other -> TextButton(onClick = { choose(other) }) { Text("@$other") } }
        }
    }, confirmButton = { TextButton(onClick = close) { Text("Close") } })
}
