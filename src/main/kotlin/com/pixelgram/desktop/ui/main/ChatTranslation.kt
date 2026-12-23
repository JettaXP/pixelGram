package com.pixelgram.desktop.ui.main

import com.pixelgram.desktop.ui.components.expressive.OutlinedButton
import com.pixelgram.desktop.ui.components.expressive.Button
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.telegram.UiMessage
import com.pixelgram.desktop.telegram.translateMessage
import com.pixelgram.desktop.ui.webapp.MiniJson
import com.pixelgram.desktop.ui.components.Text
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlin.coroutines.resume

internal enum class TranslationMode { Original, Telegram, AI }

internal class ChatTranslation {
    var mode by mutableStateOf(TranslationMode.Original)
    private val permits = Semaphore(2)
    private val cache = object : LinkedHashMap<List<Any>, String>(128, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<List<Any>, String>?) = size > 500
    }

    @Composable
    fun display(message: UiMessage, telegram: Telegram, language: String, visible: Boolean): UiMessage {
        val engine = mode
        if (engine == TranslationMode.Original || message.service || message.id <= 0L || message.text.none { it.isLetter() }) return message
        val provider = if (engine == TranslationMode.AI) listOf(AiTranslator.endpoint, AiTranslator.model, AiTranslator.token) else emptyList()
        val key = listOf(engine, language, message.chatId, message.id, message.text, provider)
        val active = visible && !com.pixelgram.desktop.core.PowerSaving.background.value
        val translated by key(key) { produceState(cache[key], key, active) {
            if (value != null) return@produceState
            if (!active) return@produceState
            delay(220)
            permits.withPermit {
                val result = withTimeoutOrNull(20000) {
                    if (engine == TranslationMode.AI) AiTranslator.translate(message.text, language, provider[0], provider[1], provider[2])
                    else suspendCancellableCoroutine<String?> { continuation ->
                        telegram.translateMessage(message, language) { text, _ -> if (continuation.isActive) continuation.resume(text) }
                    }
                }
                ensureActive()
                if (!result.isNullOrBlank()) {
                    cache[key] = result
                    value = result
                }
            }
        } }
        val text = translated?.takeIf { it != message.text } ?: return message
        return message.copy(text = text, entities = emptyList())
    }
}

internal object AiTranslator {
    var endpoint by mutableStateOf("https://api.openai.com/v1")
    var model by mutableStateOf("gpt-4o-mini")
    var token by mutableStateOf("")

    suspend fun translate(text: String, language: String, apiEndpoint: String, apiModel: String, apiToken: String): String? = withContext(Dispatchers.IO) {
        val target = java.util.Locale.forLanguageTag(language).getDisplayLanguage(java.util.Locale.ENGLISH)
        val body = MiniJson.write(mapOf("model" to apiModel, "messages" to listOf(
            mapOf("role" to "system", "content" to "Translate into $target. Preserve formatting and return only the translation."),
            mapOf("role" to "user", "content" to text),
        )))
        runCatching {
            val connection = java.net.URI("${apiEndpoint.trimEnd('/')}/chat/completions").toURL().openConnection() as javax.net.ssl.HttpsURLConnection
            try {
                connection.instanceFollowRedirects = false
                connection.connectTimeout = 5000
                connection.readTimeout = 13000
                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $apiToken")
                connection.outputStream.use { it.write(body.toByteArray()) }
                val response = MiniJson.parse(connection.inputStream.bufferedReader().use { it.readText() }) as Map<*, *>
                val choice = (response["choices"] as List<*>).first() as Map<*, *>
                (choice["message"] as Map<*, *>)["content"] as String
            } finally {
                connection.disconnect()
            }
        }.getOrNull()
    }
}

@Composable
internal fun TranslationSetup(close: () -> Unit, start: () -> Unit) {
    var endpoint by remember { mutableStateOf(AiTranslator.endpoint) }
    var model by remember { mutableStateOf(AiTranslator.model) }
    var token by remember { mutableStateOf(AiTranslator.token) }
    AlertDialog(onDismissRequest = close, title = { Text("Translate chat with AI") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Visible messages go to your AI provider. Scrolling can quickly use up your quota.")
            OutlinedTextField(endpoint, { if (it != endpoint) token = ""; endpoint = it }, label = { Text("API URL") }, singleLine = true)
            OutlinedTextField(model, { model = it }, label = { Text("Model") }, singleLine = true)
            OutlinedTextField(token, { token = it }, label = { Text("API key (this session)") }, singleLine = true, visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation())
        }
    }, confirmButton = {
        Button(enabled = endpoint.startsWith("https://") && token.isNotBlank() && model.isNotBlank(), onClick = {
            AiTranslator.endpoint = endpoint.trim()
            AiTranslator.model = model.trim()
            AiTranslator.token = token.trim()
            start()
        }) { Text("Translate") }
    }, dismissButton = { OutlinedButton(onClick = close) { Text("Cancel") } })
}
