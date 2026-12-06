package com.pixelgram.desktop.ui.main

import com.pixelgram.desktop.ui.components.itemMotion
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import it.tdlight.jni.TdApi
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.height
import com.pixelgram.desktop.ui.toShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import com.pixelgram.desktop.ui.icons.Icons
import com.pixelgram.desktop.ui.icons.automirrored.outlined.Reply
import com.pixelgram.desktop.ui.icons.filled.Close
import com.pixelgram.desktop.ui.icons.automirrored.filled.ArrowBack
import com.pixelgram.desktop.ui.icons.automirrored.filled.KeyboardArrowRight
import com.pixelgram.desktop.ui.icons.automirrored.filled.Send
import com.pixelgram.desktop.ui.icons.outlined.ChatBubbleOutline
import com.pixelgram.desktop.ui.components.expressive.Button
import com.pixelgram.desktop.ui.components.expressive.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.pixelgram.desktop.ui.components.expressive.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.pixelgram.desktop.ui.components.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.telegram.ChatState
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.telegram.UiMessage
import com.pixelgram.desktop.ui.OnEscape
import com.pixelgram.desktop.ui.theme.EmojiVisualTransformation

@Composable
fun CommentsBar(count: Int, onClick: () -> Unit, commenters: List<TdApi.MessageSender> = emptyList(), telegram: Telegram? = null) {
    val faces = if (telegram != null) commenters.take(MaxCommenters) else emptyList()
    val accent = MaterialTheme.colorScheme.primary
    Column {
        HorizontalDivider(Modifier.padding(horizontal = 12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            if (faces.isEmpty() || telegram == null) {
                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(20.dp))
            } else {
                val settings = com.pixelgram.desktop.ui.theme.LocalAppSettings.current
                val shape = settings?.avatarShapeFor(com.pixelgram.desktop.core.AvatarKind.Private)?.toShape(settings.avatarCorner.value)
                    ?: androidx.compose.foundation.shape.CircleShape
                Box(Modifier.width(CommenterSize + (CommenterSize - CommenterOverlap) * (faces.size - 1)).height(CommenterSize)) {
                    faces.forEachIndexed { index, sender ->
                        com.pixelgram.desktop.ui.components.AvatarImage(
                            telegram.senderTitle(sender),
                            telegram.senderPhoto(sender),
                            telegram,
                            shape,
                            CommenterSize,
                            Modifier.offset(x = (CommenterSize - CommenterOverlap) * index),
                        )
                    }
                }
            }
            Text(
                when (count) {
                    0 -> "Leave a comment"
                    1 -> "1 comment"
                    else -> "$count comments"
                },
                style = MaterialTheme.typography.labelLarge,
                color = if (faces.isNotEmpty()) accent else androidx.compose.ui.graphics.Color.Unspecified,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = if (faces.isNotEmpty()) accent else androidx.compose.material3.LocalContentColor.current, modifier = Modifier.size(20.dp))
        }
    }
}

private const val MaxCommenters = 3
private val CommenterSize = 26.dp
private val CommenterOverlap = 8.dp

@Composable
fun CommentsView(post: UiMessage, telegram: Telegram, settings: AppSettings, onOpenChat: ((Long) -> Unit)? = null, onBack: () -> Unit) {
    var error by remember(post.key) { mutableStateOf<String?>(null) }
    var profile by remember(post.key) { mutableStateOf<ChatState?>(null) }
    val openSender = { message: UiMessage ->
        if (message.senderUserId != 0L) {
            telegram.openPrivateChat(message.senderUserId) { id -> telegram.chats[id]?.let { profile = it } }
        } else {
            telegram.chats[message.senderChatId]?.let { profile = it }
        }
    }
    DisposableEffect(post.key) {
        telegram.openThread(post.chatId, post.id) { error = it }
        onDispose { telegram.closeThread() }
    }
    OnEscape {
        onBack()
        true
    }
    val thread = telegram.activeThread
    val listState = remember(post.key) { androidx.compose.foundation.lazy.LazyListState() }
    val newestComment = telegram.threadMessages.firstOrNull()?.key
    val seenComment = remember(post.key) { arrayOf(newestComment) }
    LaunchedEffect(post.key, newestComment) {
        if (newestComment == null) {
            seenComment[0] = null
            return@LaunchedEffect
        }
        if (newestComment == seenComment[0]) return@LaunchedEffect
        seenComment[0] = newestComment
        val own = telegram.threadMessages.firstOrNull()?.isOutgoing == true
        if (own || listState.firstVisibleItemIndex <= 1) {
            androidx.compose.runtime.withFrameNanos { }
            if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
                listState.animateScrollToItem(0)
            }
        }
    }
    var replyTo by remember(post.key) { mutableStateOf<UiMessage?>(null) }
    var deleting by remember(post.key) { mutableStateOf<UiMessage?>(null) }
    var forwarding by remember(post.key) { mutableStateOf<UiMessage?>(null) }
    val actions = remember(post.key) {
        MessageActions(
            onReply = { replyTo = it },
            onEdit = {},
            onDelete = { deleting = it },
            onQuoteClick = {},
            onCopyPhoto = { message -> telegram.photoPath(message)?.let(Attachments::copyImage) },
            onForward = { forwarding = it },
            onReact = { message, emoji -> telegram.toggleReaction(message, emoji) },
            loadReactions = { message, done -> telegram.availableReactions(message, done) },
            canEdit = { _, done -> done(false) },
            properties = { message, done -> telegram.messageProperties(message, done) },
            onDoubleClick = { replyTo = it },
        )
    }
    Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxSize()) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Column {
                    Text("Discussion", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Comments",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                when {
                    error != null -> Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
                    thread == null -> LoadingIndicator()
                    else -> LazyColumn(
                        state = listState,
                        reverseLayout = true,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom),
                    ) {
                        if (telegram.threadMessages.isEmpty()) {
                            item(key = "empty") {
                                Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                                        Text(
                                            "No comments here yet…",
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                        itemsIndexed(telegram.threadMessages, key = { _, message -> message.key }) { index, message ->
                            val shown = telegram.threadMessages
                            val firstInRun = !sameSender(shown.getOrNull(index + 1), message)
                            val lastInRun = !sameSender(shown.getOrNull(index - 1), message)
                            Row(verticalAlignment = Alignment.Bottom, modifier = itemMotion()) {
                                if (!message.isOutgoing) {
                                    Box(Modifier.width(SenderAvatarSlot)) {
                                        if (lastInRun) SenderAvatar(message, telegram, settings) { openSender(message) }
                                    }
                                }
                                MessageGestures(message, actions, Modifier.weight(1f)) {
                                    MessageBubble(
                                        modifier = Modifier.fillMaxWidth(),
                                        message = message,
                                        senderName = if (message.isOutgoing || !firstInRun) null else telegram.senderName(message),
                                        senderTag = if (message.isOutgoing || !firstInRun) null else telegram.chats[message.chatId]?.let { telegram.senderTag(it, message) },
                                        settings = settings,
                                        telegram = telegram,
                                        onReact = { emoji -> telegram.toggleReaction(message, emoji) },
                                    )
                                }
                            }
                        }
                        telegram.threadRoot?.let { root ->
                            item(key = "root") {
                                Box(Modifier.padding(bottom = 8.dp)) {
                                    MessageBubble(message = root, senderName = telegram.senderName(root), settings = settings, telegram = telegram)
                                }
                            }
                        }
                    }
                }
            }
            if (thread != null) {
                if (telegram.mustJoin(thread.first)) {
                    var joining by remember { mutableStateOf(false) }
                    Button(
                        onClick = {
                            joining = true
                            telegram.joinChat(thread.first) { failure ->
                                joining = false
                                error = failure
                            }
                        },
                        enabled = !joining,
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                    ) { Text("Join group") }
                } else {
                    replyTo?.let { target ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 6.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.Reply, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(telegram.senderName(target), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                                Text(target.text.ifBlank { "Message" }, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { replyTo = null }) { Icon(Icons.Filled.Close, contentDescription = "Cancel reply") }
                        }
                    }
                    CommentComposer {
                        telegram.sendComment(it, replyTo?.id ?: 0L)
                        replyTo = null
                    }
                }
            }
        }
    }
    profile?.let { shown -> ChatInfoDialog(shown, telegram, settings, onOpenChat) { profile = null } }
    deleting?.let { message ->
        DeleteMessageDialog(
            canRevoke = message.isOutgoing,
            revokeLabel = "Delete for everyone",
            onDismiss = { deleting = null },
            onConfirm = { revoke ->
                telegram.deleteMessages(message.chatId, longArrayOf(message.id), revoke)
                deleting = null
            },
        )
    }
    forwarding?.let { message ->
        ForwardDialog(telegram, settings, onDismiss = { forwarding = null }) { target ->
            PendingForward.start(target, message.chatId, listOf(message))
            forwarding = null
            onOpenChat?.invoke(target)
        }
    }
}

@Composable
internal fun CommentComposer(placeholder: String = "Comment", onSend: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    val send = {
        if (text.isNotBlank()) {
            onSend(text.trim())
            text = ""
        }
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        TextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text(placeholder) },
            visualTransformation = EmojiVisualTransformation,
            shape = MaterialTheme.shapes.extraLarge,
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            maxLines = 6,
            modifier = Modifier
                .weight(1f)
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && event.key == Key.Enter && !event.isShiftPressed) {
                        send()
                        true
                    } else {
                        false
                    }
                },
        )
        FilledIconButton(onClick = send, enabled = text.isNotBlank()) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
        }
    }
}
