package com.pixelgram.desktop.ui.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.core.tr
import com.pixelgram.desktop.telegram.ChatState
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.telegram.demoTopics
import com.pixelgram.desktop.ui.components.Text
import com.pixelgram.desktop.ui.components.expressive.AlertDialog
import com.pixelgram.desktop.ui.components.expressive.TextButton
import it.tdlight.jni.TdApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

internal data class TopicDetails(val info: TdApi.ForumTopicInfo, val count: Int?) {
    val label get() = when (count) {
        null -> "…"
        0 -> tr("No messages")
        1 -> tr("1 message")
        else -> tr("$count messages")
    }
}

private suspend fun <T : TdApi.Object> Telegram.topicResult(request: TdApi.Function<T>): TdApi.Object =
    suspendCancellableCoroutine { continuation -> send(request) { continuation.resume(it) } }

@Composable
internal fun rememberTopic(telegram: Telegram, chat: ChatState, id: Int, newest: Long?, loaded: Int): TopicDetails = key(telegram, chat.id, id) {
    val demo = System.getProperty("pixelgram.demo") == "true"
    val title = telegram.selectedTopicName(chat.id).orEmpty()
    var info by remember { mutableStateOf(TdApi.ForumTopicInfo().apply {
        chatId = chat.id
        forumTopicId = id
        name = title
        icon = TdApi.ForumTopicIcon(0x6FB9F0, 0L)
    }) }
    var count by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(telegram.topicsVersion(chat.id), title) {
        val result = if (demo) demoTopics(chat.id).find { it.info.forumTopicId == id }
            else telegram.topicResult(TdApi.GetForumTopic(chat.id, id)) as? TdApi.ForumTopic
        result?.let { info = it.info }
    }
    LaunchedEffect(newest, loaded) {
        if (demo) {
            count = loaded
            return@LaunchedEffect
        }
        delay(160)
        val page = telegram.topicResult(TdApi.GetForumTopicHistory(chat.id, id, 0, 0, 10)) as? TdApi.Messages ?: return@LaunchedEffect
        val messages = page.messages.orEmpty().filterNotNull()
        val created = messages.count { it.content is TdApi.MessageForumTopicCreated }
        count = maxOf(page.totalCount, messages.size, loaded) - created
    }
    TopicDetails(info, count)
}

@Composable
internal fun TopicGreeting(info: TdApi.ForumTopicInfo, modifier: Modifier) {
    Surface(modifier, shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TopicIcon(info, 64.dp)
            Text("Topic started!", style = MaterialTheme.typography.titleLarge)
            Text("Send a message to start the topic.")
        }
    }
}

@Composable
internal fun TopicProfile(chat: ChatState, telegram: Telegram, settings: AppSettings, topic: TopicDetails, openChat: (Long) -> Unit, parent: () -> Unit, close: () -> Unit) {
    val id = topic.info.forumTopicId
    val community = telegram.communityOf(chat)
    var showCommunity by remember { mutableStateOf(false) }
    if (showCommunity && community != null) CommunityDialog(community, telegram, settings, { close(); openChat(it) }) { showCommunity = false }
    var link by remember(chat.id, id) { mutableStateOf("") }
    var index by remember(chat.id, id) { mutableIntStateOf(0) }
    val totals = remember(chat.id, id) { mutableStateMapOf<MediaTab, Int>() }
    val actions = rememberMediaActions(telegram, settings, openChat, close)
    LaunchedEffect(chat.id, id) {
        telegram.send(TdApi.GetForumTopicLink(chat.id, id)) { if (it is TdApi.MessageLink) link = it.link }
    }
    LaunchedEffect(chat.id, id, topic.count) {
        MediaTab.entries.forEach { tab ->
            telegram.send(TdApi.GetChatMessageCount(chat.id, TdApi.MessageTopicForum(id), tab.filter(), false)) {
                if (it is TdApi.Count) totals[tab] = it.count
            }
        }
    }
    AlertDialog(onDismissRequest = close, title = {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            TopicIcon(topic.info, 72.dp)
            Text(topic.info.name, style = MaterialTheme.typography.headlineSmall)
            Text(topic.label, style = MaterialTheme.typography.bodyMedium)
        }
    }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = { close(); parent() }) { Text(telegram.chatTitle(chat)) }
            if (community != null) TextButton(onClick = { showCommunity = true }) { Text(community.name) }
            if (link.isNotEmpty()) {
                val clipboard = LocalClipboardManager.current
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { SelectionContainer { Text(link, color = MaterialTheme.colorScheme.primary) } }
                    TextButton(onClick = { clipboard.setText(AnnotatedString(link)) }) { Text("Copy") }
                }
            }
            PillTabs(MediaTab.entries.map { tr(it.title) + " " + (totals[it] ?: "…") }, index, { index = it })
            SharedMediaPane(chat.id, MediaTab.entries[index], telegram, Modifier.fillMaxWidth().heightIn(max = 280.dp), actions = actions, forumTopicId = id)
        }
    }, confirmButton = { TextButton(onClick = close) { Text("Close") } })
}

@Composable
internal fun TopicIconPicker(telegram: Telegram, selected: Long, pick: (Long) -> Unit) {
    var defaults by remember(telegram) { mutableStateOf(emptyList<Long>()) }
    val premium = telegram.me?.isPremium == true
    LaunchedEffect(telegram, premium) {
        if (premium) telegram.loadEmojiPacks()
        telegram.send(TdApi.GetForumTopicDefaultIcons()) { result ->
            defaults = (result as? TdApi.Stickers)?.stickers.orEmpty().mapNotNull { (it.fullType as? TdApi.StickerFullTypeCustomEmoji)?.customEmojiId }
        }
    }
    var query by remember(telegram, premium) { mutableStateOf("") }
    if (premium) {
        OutlinedTextField(query, { query = it }, singleLine = true, modifier = Modifier.fillMaxWidth(), label = { Text("Search emoji") })
    }
    val options = if (premium && query.isNotBlank()) key(telegram, query.trim()) {
        val results by produceState(emptyList<Long>()) {
            val text = query.trim()
            delay(250)
            val stickers = suspendCancellableCoroutine<List<TdApi.Sticker>> { continuation ->
                telegram.searchCustomEmoji(text) { continuation.resume(it) }
            }
            value = stickers.mapNotNull { (it.fullType as? TdApi.StickerFullTypeCustomEmoji)?.customEmojiId }.distinct()
        }
        results
    } else if (premium) {
        (defaults + telegram.emojiPacks.flatMap { pack -> pack.emoji.map { it.second } }).distinct()
    } else defaults.distinct()
    LazyVerticalGrid(GridCells.Adaptive(44.dp), Modifier.fillMaxWidth().heightIn(max = 200.dp)) {
        items(options, key = { it }) { emoji ->
            IconToggleButton(checked = selected == emoji, onCheckedChange = { pick(if (it) emoji else 0L) },
                colors = IconButtonDefaults.iconToggleButtonColors(checkedContainerColor = MaterialTheme.colorScheme.primaryContainer)) {
                CustomEmojiView(emoji, "", Modifier.size(32.dp))
            }
        }
    }
}
