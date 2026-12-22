package com.pixelgram.desktop.ui.main

import com.pixelgram.desktop.ui.components.streamerBlur
import com.pixelgram.desktop.telegram.hasMainWebApp
import com.pixelgram.desktop.telegram.openMainWebApp
import com.pixelgram.desktop.ui.components.groupShapes
import com.pixelgram.desktop.ui.theme.EmojiVisualTransformation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import com.pixelgram.desktop.ui.icons.Icons
import com.pixelgram.desktop.ui.icons.automirrored.filled.ArrowBack
import com.pixelgram.desktop.ui.icons.filled.Close
import com.pixelgram.desktop.ui.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.width
import com.pixelgram.desktop.ui.noBackSwipe
import com.pixelgram.desktop.ui.components.smoothWheel
import androidx.compose.material3.Icon
import com.pixelgram.desktop.ui.components.expressive.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import com.pixelgram.desktop.ui.components.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.pixelgram.desktop.ui.icons.outlined.Lock
import com.pixelgram.desktop.ui.icons.outlined.CalendarMonth
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.telegram.fullName
import com.pixelgram.desktop.ui.components.Avatar
import com.pixelgram.desktop.ui.people.matchingContacts
import com.pixelgram.desktop.telegram.contentText
import com.pixelgram.desktop.ui.components.ChatAvatar
import com.pixelgram.desktop.ui.theme.EmojiText
import it.tdlight.jni.TdApi
import kotlinx.coroutines.delay

object MessageSearch {
    var open by mutableStateOf(false)
    var scopeChatId by mutableStateOf<Long?>(null)
    var jump by mutableStateOf<Pair<Long, Long>?>(null)
    var lastChat by mutableStateOf<Long?>(null)

    fun start(chatId: Long?) {
        scopeChatId = chatId
        if (chatId != null) lastChat = chatId
        open = true
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MessageSearchPanel(telegram: Telegram, settings: AppSettings, onOpen: (Long) -> Unit) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<TdApi.Message>>(emptyList()) }
    var total by remember { mutableStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    val scope = MessageSearch.scopeChatId
    val needle = if (scope == null) query.trim() else ""
    var localChats by remember(telegram, needle) { mutableStateOf<List<Long>>(emptyList()) }
    var remoteChats by remember(telegram, needle) { mutableStateOf<List<Long>>(emptyList()) }
    LaunchedEffect(telegram, scope) { if (scope == null) telegram.loadContacts() }
    if (needle.isNotEmpty()) {
        LaunchedEffect(telegram, needle, telegram.searchVersion, settings.localNames.value, com.pixelgram.desktop.core.I18n.code, telegram.me?.id) {
            localChats = telegram.localChatSearch(needle)
        }
    }
    val hidden = telegram.hiddenChats
    val foundChats = remember(localChats, remoteChats, hidden) { (localChats + remoteChats).distinct().filterNot { it in hidden } }
    val contacts = if (needle.isEmpty()) emptyList() else {
        val matches = matchingContacts(telegram, needle, telegram.contactIds.orEmpty())
        val shown = foundChats.mapNotNull { telegram.chats[it]?.takeIf { chat -> chat.secretChatId == 0 }?.privateUserId }.toSet()
        matches.filter { it.id !in shown && it.id !in hidden && it.id != telegram.me?.id }
    }
    val savedChat = scope != null && telegram.isSavedMessages(scope)
    var tags by remember(scope) { mutableStateOf<List<TdApi.SavedMessagesTag>>(emptyList()) }
    var tag by remember(scope) { mutableStateOf<TdApi.ReactionType?>(null) }
    var calendar by remember(scope) { mutableStateOf(false) }
    LaunchedEffect(scope) { if (savedChat) telegram.savedTags { tags = it } }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    val generation = remember { intArrayOf(0) }
    LaunchedEffect(telegram, query, scope, tag, hidden) {
        val token = ++generation[0]
        if (query.isBlank() && tag == null) {
            results = emptyList()
            total = 0
            busy = false
            return@LaunchedEffect
        }
        busy = true
        results = emptyList()
        delay(ChatSearchDelayMs)
        if (needle.isNotEmpty()) telegram.searchChats(needle) { if (token == generation[0]) remoteChats = it }
        delay(SearchDelayMs)
        telegram.searchMessages(query.trim(), scope, tag) { count, found ->
            if (token != generation[0]) return@searchMessages
            total = count
            results = found
            busy = false
        }
    }
    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp, end = 8.dp, top = 4.dp)) {
            IconButton(onClick = { MessageSearch.open = false }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close search")
            }
            TextField(
                value = query,
                visualTransformation = EmojiVisualTransformation,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text(if (scope == null) "Search" else "Search messages") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = when {
                    query.isNotEmpty() -> {
                        { IconButton(onClick = { query = "" }) { Icon(Icons.Filled.Close, contentDescription = "Clear") } }
                    }
                    scope != null -> {
                        { IconButton(onClick = { calendar = true }) { Icon(Icons.Outlined.CalendarMonth, contentDescription = "Jump to date") } }
                    }
                    else -> null
                },
                shape = MaterialTheme.shapes.extraLarge,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
                modifier = Modifier.weight(1f).focusRequester(focus),
            )
        }
        if (calendar && scope != null) {
            telegram.chats[scope]?.let { chat -> ChatCalendar(chat, telegram, (System.currentTimeMillis() / 1000).toInt()) { calendar = false } }
        }
        if (savedChat && (tags.isNotEmpty() || !telegram.isPremium)) {
            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalMinimumInteractiveComponentSize provides 32.dp) {
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                if (!telegram.isPremium) {
                    androidx.compose.material3.AssistChip(
                        onClick = { Links.open("https://t.me/PremiumBot") },
                        label = { Text("Unlock") },
                        leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    )
                }
                tags.forEach { item ->
                    val emoji = (item.tag as? TdApi.ReactionTypeEmoji)?.emoji
                    val custom = (item.tag as? TdApi.ReactionTypeCustomEmoji)?.customEmojiId
                    FilterChip(
                        selected = tag == item.tag,
                        enabled = telegram.isPremium,
                        onClick = { tag = if (tag == item.tag) null else item.tag },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                when {
                                    emoji != null -> EmojiText(emoji)
                                    custom != null -> CustomEmojiView(custom, "", Modifier.size(18.dp))
                                }
                                Text(listOfNotNull(item.label.takeIf { it.isNotBlank() }, item.count.toString()).joinToString(" "))
                            }
                        },
                    )
                }
            }
            }
        }
        if (query.isBlank() && tag == null && scope == null) {
            SearchHome(telegram, settings, Modifier.weight(1f).fillMaxWidth()) { id ->
                telegram.addRecentChat(id)
                onOpen(id)
            }
            return@Column
        }
        if (query.isBlank() && tag == null) {
            Box(Modifier.fillMaxWidth().padding(top = 32.dp), contentAlignment = Alignment.Center) {
                Text("Search for messages", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (query.isNotBlank() || tag != null) {
            Text(
                when {
                    busy -> "Searching…"
                    total == 1 -> "1 message found"
                    else -> "$total messages found"
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 20.dp, top = 6.dp, bottom = 6.dp),
            )
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            ) {
                if (foundChats.isNotEmpty()) {
                    item(key = "chats-header") { SearchSection("Chats") }
                    itemsIndexed(foundChats, key = { _, id -> "chat:$id" }) { index, id ->
                        val chat = telegram.chats[id] ?: return@itemsIndexed
                        val app = if (chat.privateUserId != 0L && telegram.isBot(chat) && telegram.hasMainWebApp(chat.privateUserId)) {
                            BotApp(null) { telegram.openMainWebApp(chat.id, chat.privateUserId) }
                        } else {
                            null
                        }
                        SegmentedListItem(
                            onClick = {
                                telegram.addRecentChat(id)
                                onOpen(id)
                            },
                            shapes = groupShapes(index, foundChats.size),
                            leadingContent = { ChatAvatar(chat, telegram, settings, size = 44.dp) },
                            trailingContent = app?.let { { BotAppButton(it) } },
                        ) {
                            EmojiText(telegram.chatTitle(chat), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.streamerBlur(clickable = false))
                        }
                    }
                }
                if (contacts.isNotEmpty()) {
                    item(key = "contacts-header") { SearchSection("Contacts") }
                    itemsIndexed(contacts, key = { _, user -> "contact:${user.id}" }) { index, user ->
                        SegmentedListItem(
                            onClick = { telegram.openPrivateChat(user.id) { id -> telegram.addRecentChat(id); onOpen(id) } },
                            shapes = groupShapes(index, contacts.size),
                            leadingContent = { Avatar(user.fullName(), user.profilePhoto?.small, telegram, settings, size = 44.dp) },
                        ) {
                            EmojiText(user.fullName(), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.streamerBlur(clickable = false))
                        }
                    }
                }
                if ((foundChats.isNotEmpty() || contacts.isNotEmpty()) && results.isNotEmpty()) {
                    item(key = "messages-header") { SearchSection("Messages") }
                }
                if (busy && results.isEmpty()) {
                    item(key = "loading") {
                        Box(Modifier.fillMaxWidth().padding(top = 24.dp), contentAlignment = Alignment.TopCenter) { LoadingIndicator() }
                    }
                }
                itemsIndexed(results.distinctBy { "${it.chatId}:${it.id}" }, key = { _, m -> "${m.chatId}:${m.id}" }) { index, message ->
                    val chat = telegram.chats[message.chatId] ?: return@itemsIndexed
                    val ui = message.toUiOrNull()
                    SegmentedListItem(
                        onClick = {
                            MessageSearch.jump = message.chatId to message.id
                            onOpen(message.chatId)
                        },
                        shapes = groupShapes(index, results.size),
                        leadingContent = { ChatAvatar(chat, telegram, settings, size = 44.dp) },
                        supportingContent = {
                            EmojiText(
                                snippet(contentText(message.content), query),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        trailingContent = { Text(formatChatDate(message.date), style = MaterialTheme.typography.labelSmall) },
                    ) {
                        EmojiText(
                            if (scope != null && ui != null) telegram.senderName(ui).ifBlank { telegram.chatTitle(chat) } else telegram.chatTitle(chat),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SearchHome(telegram: Telegram, settings: AppSettings, modifier: Modifier, onOpen: (Long) -> Unit) {
    var top by remember { mutableStateOf<List<Long>>(emptyList()) }
    var recent by remember { mutableStateOf<List<Long>>(emptyList()) }
    var more by remember { mutableStateOf(false) }
    LaunchedEffect(telegram) {
        telegram.topChats { top = it }
        telegram.recentChats { recent = it }
    }
    val frequent = top.filter { it !in telegram.hiddenChats && telegram.chats[it] != null }
    val recents = recent.filter { it !in telegram.hiddenChats && telegram.chats[it] != null }
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        if (frequent.isNotEmpty()) {
            item(key = "frequent") {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val columns = ((maxWidth - 12.dp) / 64.dp).toInt().coerceIn(1, FrequentRow)
                    val strip = rememberLazyListState()
                    val cellWidth = ((maxWidth - 16.dp - 4.dp * (columns - 1)) / columns).coerceAtLeast(1.dp)
                    Column {
                        SearchHeader("Frequent contacts", if (frequent.size > columns) (if (more) "Show less" else "Show more") else null) { more = !more }
                        Column(
                            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.extraLarge)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec())
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val contact: @Composable (Long) -> Unit = { id ->
                                telegram.chats[id]?.let { chat ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(cellWidth).clip(MaterialTheme.shapes.large)
                                            .clickable { onOpen(id) }.padding(vertical = 6.dp),
                                    ) {
                                        ChatAvatar(chat, telegram, settings, size = 52.dp)
                                        EmojiText(telegram.chatTitle(chat),
                                            style = MaterialTheme.typography.labelMedium.copy(textAlign = androidx.compose.ui.text.style.TextAlign.Center),
                                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp).streamerBlur(clickable = false))
                                    }
                                }
                            }
                            if (more) {
                                frequent.chunked(columns).forEach { row ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        row.forEach { contact(it) }
                                    }
                                }
                            } else {
                                LazyRow(state = strip, horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.fillMaxWidth().noBackSwipe().smoothWheel(strip, horizontal = true)) {
                                    itemsIndexed(frequent, key = { _, id -> id }) { _, id -> contact(id) }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (recents.isNotEmpty()) {
            item(key = "recent-header") {
                SearchHeader("Recent", "Clear") {
                    telegram.clearRecentChats()
                    recent = emptyList()
                }
            }
            itemsIndexed(recents, key = { _, id -> "recent:$id" }) { index, id ->
                val chat = telegram.chats[id] ?: return@itemsIndexed
                val presence = telegram.presence(chat)
                SegmentedListItem(
                    onClick = { onOpen(id) },
                    shapes = groupShapes(index, recents.size),
                    leadingContent = { ChatAvatar(chat, telegram, settings, size = 44.dp) },
                    supportingContent = presence?.let { p ->
                        { Text(p.label, maxLines = 1, color = if (p.online) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
                    },
                    trailingContent = {
                        IconButton(onClick = {
                            telegram.removeRecentChat(id)
                            recent = recent - id
                        }) { Icon(Icons.Filled.Close, contentDescription = "Remove") }
                    },
                    modifier = Modifier.animateItem(),
                ) {
                    EmojiText(telegram.chatTitle(chat), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.streamerBlur(clickable = false))
                }
            }
        }
        if (frequent.isEmpty() && recents.isEmpty()) {
            item(key = "empty") {
                Box(Modifier.fillMaxWidth().padding(top = 32.dp), contentAlignment = Alignment.Center) {
                    Text("Search chats and messages", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun SearchHeader(title: String, action: String?, onAction: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 6.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
        if (action != null) {
            androidx.compose.material3.TextButton(onClick = onAction) { Text(action) }
        }
    }
}

@Composable
private fun SearchSection(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 12.dp, top = 10.dp, bottom = 6.dp),
    )
}

private fun TdApi.Message.toUiOrNull() = com.pixelgram.desktop.telegram.UiMessage(
    id, chatId,
    (senderId as? TdApi.MessageSenderUser)?.userId ?: 0L,
    (senderId as? TdApi.MessageSenderChat)?.chatId ?: 0L,
    isOutgoing, date, "",
)

private fun snippet(text: String, query: String): String {
    val flat = text.replace('\n', ' ')
    val at = flat.indexOf(query.trim(), ignoreCase = true)
    if (at <= SnippetLead) return flat
    return "…" + flat.substring(at - SnippetLead)
}

private const val SearchDelayMs = 350L
private const val ChatSearchDelayMs = 150L
private const val SnippetLead = 12
private const val FrequentRow = 5
