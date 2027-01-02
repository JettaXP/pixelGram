package com.pixelgram.desktop.ui.main

import com.pixelgram.desktop.ui.components.streamerBlur
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import com.pixelgram.desktop.ui.components.returnClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.desktop.telegram.ChatState
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.telegram.can
import com.pixelgram.desktop.telegram.contentText
import com.pixelgram.desktop.telegram.createForumTopic
import com.pixelgram.desktop.telegram.forumTopics
import com.pixelgram.desktop.ui.components.Text
import com.pixelgram.desktop.ui.components.expressive.AlertDialog
import com.pixelgram.desktop.ui.components.expressive.IconButton
import com.pixelgram.desktop.ui.components.expressive.TextButton
import com.pixelgram.desktop.ui.icons.Icons
import com.pixelgram.desktop.ui.icons.outlined.Add
import com.pixelgram.desktop.ui.icons.automirrored.filled.ArrowBack
import com.pixelgram.desktop.ui.icons.outlined.Lock
import com.pixelgram.desktop.ui.theme.EmojiText
import it.tdlight.jni.TdApi
import kotlinx.coroutines.delay

private const val TopicNameLimit = 128
private const val TopicRefreshMs = 400L
internal val SidebarWidth = 260.dp

@Composable
fun TopicIcon(info: TdApi.ForumTopicInfo, size: Dp) {
    val emoji = info.icon?.customEmojiId ?: 0L
    if (!info.isGeneral && emoji != 0L) {
        Box(Modifier.size(size), contentAlignment = Alignment.Center) {
            CustomEmojiView(emoji, info.name.trim().take(1), Modifier.size(size * TopicEmojiScale))
        }
        return
    }
    if (info.isGeneral) {
        Box(Modifier.size(size).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHighest), contentAlignment = Alignment.Center) {
            Text("#", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.5f).sp, maxLines = 1)
        }
        return
    }
    val color = Color(0xFF000000 or (info.icon?.color?.toLong() ?: 0x6FB9F0L))
    val bubble = androidx.compose.foundation.shape.RoundedCornerShape(topStartPercent = 50, topEndPercent = 50, bottomEndPercent = 50, bottomStartPercent = 14)
    Box(
        Modifier
            .size(size * TopicBubbleScale)
            .clip(bubble)
            .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(lerpWhite(color), color))),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            info.name.trim().take(1).uppercase(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.42f).sp,
            maxLines = 1,
        )
    }
}

private fun lerpWhite(color: Color): Color = androidx.compose.ui.graphics.lerp(color, Color.White, TopicHighlight)

private const val TopicEmojiScale = 0.9f
private const val TopicBubbleScale = 0.86f
private const val TopicHighlight = 0.3f

@Composable
fun ForumSidebar(chat: ChatState, telegram: Telegram, settings: com.pixelgram.desktop.core.AppSettings, modifier: Modifier = Modifier, onClose: (() -> Unit)? = null) {
    var topics by remember(chat.id) { mutableStateOf<List<TdApi.ForumTopic>?>(null) }
    var reload by remember(chat.id) { mutableIntStateOf(0) }
    var creating by remember(chat.id) { mutableStateOf(false) }
    val version = telegram.topicsVersion(chat.id)
    val open = { topic: TdApi.ForumTopic, reopen: Boolean ->
        telegram.selectTopic(chat.id, topic.info.forumTopicId, topic.info.name, topic.unreadCount, topic.lastReadInboxMessageId, reopen = reopen)
    }
    LaunchedEffect(chat.id, reload, version) {
        val initial = topics == null
        if (!initial) delay(TopicRefreshMs)
        telegram.forumTopics(chat.id) { list ->
            topics = list
            telegram.syncTopics(chat.id, list)
            val current = telegram.selectedTopic(chat.id)
            val chosen = list.firstOrNull { it.info.forumTopicId == current } ?: list.firstOrNull()
            if (chosen != null && (current == null || initial)) {
                open(chosen, initial && telegram.topicUnreadCount(chat.id, chosen) > 0)
            }
        }
    }
    val selected = telegram.selectedTopic(chat.id)
    val canCreate = telegram.can(chat) { it.canManageTopics } || chat.permissions?.canCreateTopics == true
    Column(modifier.width(SidebarWidth).padding(start = 4.dp, top = 12.dp, bottom = 12.dp)) {
        if (onClose != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            ) {
                IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Row(
                    Modifier.weight(1f).returnClickable { SidePanel.toggle(SideContent.Profile) }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    com.pixelgram.desktop.ui.components.ChatAvatar(chat, telegram, settings, size = 40.dp)
                    Column(Modifier.weight(1f).padding(start = 8.dp)) {
                        EmojiText(telegram.chatTitle(chat), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.streamerBlur())
                        telegram.presence(chat)?.label?.let { label ->
                            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                    }
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, bottom = 8.dp).height(40.dp),
        ) {
            Text("Topics", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            if (canCreate) {
                IconButton(onClick = { creating = true }) { Icon(Icons.Outlined.Add, contentDescription = "New topic") }
            }
        }
        val shown = topics
        if (shown == null) {
            Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { LoadingIndicator() }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.fillMaxSize()) {
                itemsIndexed(shown, key = { _, topic -> topic.info.forumTopicId }) { index, topic ->
                    TopicRow(index, shown.size, topic, telegram.topicUnreadCount(chat.id, topic), topic.info.forumTopicId == selected, telegram) { open(topic, false) }
                }
            }
        }
    }
    if (creating) {
        NewTopicDialog(telegram, onDismiss = { creating = false }) { name, icon ->
            telegram.createForumTopic(chat.id, name, icon) { error ->
                if (error != null) TopNotice.text = error else reload++
            }
            creating = false
        }
    }
}

@Composable
private fun TopicRow(index: Int, count: Int, topic: TdApi.ForumTopic, unread: Int, selected: Boolean, telegram: Telegram, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val background by animateColorAsState(if (selected) colors.secondaryContainer else colors.surfaceContainerHigh, animationSpec = com.pixelgram.desktop.ui.components.Motion.effects())
    val preview = topic.lastMessage?.let { last ->
        val membership = telegram.membershipText(last)
        val text = contentText(last.content)
        val sender = last.senderId?.let { telegram.senderTitle(it).substringBefore(' ') }.orEmpty()
        membership ?: if (sender.isNotBlank() && !last.isOutgoing) "$sender: $text" else text
    }.orEmpty()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(com.pixelgram.desktop.ui.components.groupShapes(index, count).shape)
            .background(background)
            .returnClickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        TopicIcon(topic.info, 36.dp)
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                EmojiText(
                    topic.info.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) colors.onSecondaryContainer else colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (topic.info.isClosed) Icon(Icons.Outlined.Lock, contentDescription = "Closed", modifier = Modifier.size(14.dp))
            }
            if (preview.isNotBlank()) {
                EmojiText(
                    preview,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (unread > 0) Badge { Text(unread.toString()) }
    }
}

@Composable
private fun NewTopicDialog(telegram: Telegram, onDismiss: () -> Unit, onCreate: (String, Long) -> Unit) {
    var icon by remember(telegram, telegram.me?.isPremium) { mutableStateOf(0L) }
    var name by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New topic") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(TopicNameLimit) },
                    label = { Text("Topic name") },
                    trailingIcon = if (icon == 0L) null else {{ CustomEmojiView(icon, "", Modifier.size(28.dp)) }},
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(focus).onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown && event.key == Key.Enter && name.isNotBlank()) {
                            onCreate(name, icon)
                            true
                        } else {
                            false
                        }
                    },
                )
                TopicIconPicker(telegram, icon) { icon = it }
            }
        },
        confirmButton = { TextButton(enabled = name.isNotBlank(), onClick = { onCreate(name, icon) }) { Text("Create") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
