package com.pixelgram.desktop.ui.main

import com.pixelgram.desktop.ui.icons.outlined.Star
import com.pixelgram.desktop.ui.icons.outlined.CardGiftcard
import com.pixelgram.desktop.ui.icons.outlined.Call
import com.pixelgram.desktop.ui.icons.outlined.PushPin
import com.pixelgram.desktop.ui.icons.outlined.BarChart
import com.pixelgram.desktop.ui.icons.outlined.Place
import com.pixelgram.desktop.ui.icons.outlined.Person
import com.pixelgram.desktop.ui.icons.outlined.Videocam
import com.pixelgram.desktop.ui.icons.outlined.Mic
import com.pixelgram.desktop.ui.icons.outlined.MusicNote
import com.pixelgram.desktop.ui.icons.outlined.Description
import com.pixelgram.desktop.ui.icons.outlined.Gif
import com.pixelgram.desktop.ui.icons.outlined.Movie
import com.pixelgram.desktop.ui.icons.outlined.Image
import androidx.compose.ui.draw.blur
import com.pixelgram.desktop.ui.components.streamerBlur
import androidx.compose.ui.input.pointer.isPrimaryPressed
import kotlinx.coroutines.withTimeoutOrNull
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import it.tdlight.jni.TdApi
import com.pixelgram.desktop.telegram.isService
import androidx.compose.runtime.mutableIntStateOf
import com.pixelgram.desktop.ui.components.itemMotion
import com.pixelgram.desktop.ui.components.groupShapes
import com.pixelgram.desktop.ui.components.expressive.FilledTonalIconButton
import com.pixelgram.desktop.ui.icons.outlined.SystemUpdate
import com.pixelgram.desktop.ui.UpdateDialog
import com.pixelgram.desktop.core.UpdateState
import com.pixelgram.desktop.core.Updater
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpOffset
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import com.pixelgram.desktop.ui.icons.filled.Search
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.pixelgram.desktop.ui.icons.outlined.AlternateEmail
import com.pixelgram.desktop.ui.icons.filled.Favorite
import androidx.compose.foundation.border
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.unit.isSpecified
import com.pixelgram.desktop.telegram.MessageStatus
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.widthIn
import com.pixelgram.desktop.telegram.request
import com.pixelgram.desktop.ui.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import com.pixelgram.desktop.ui.icons.filled.PlayArrow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.pixelgram.desktop.ui.icons.outlined.Lock
import com.pixelgram.desktop.ui.icons.outlined.LockOpen
import androidx.compose.foundation.lazy.LazyColumn
import com.pixelgram.desktop.ui.components.listScrollbar
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import com.pixelgram.desktop.ui.icons.Icons
import com.pixelgram.desktop.ui.icons.automirrored.filled.ArrowBack
import com.pixelgram.desktop.ui.icons.automirrored.filled.MenuOpen
import com.pixelgram.desktop.ui.icons.filled.Menu
import com.pixelgram.desktop.ui.icons.outlined.Archive
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import com.pixelgram.desktop.ui.components.expressive.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import com.pixelgram.desktop.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.pixelgram.desktop.ui.icons.outlined.ExpandMore
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.telegram.ChatListKey
import com.pixelgram.desktop.telegram.ChatState
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.telegram.contentText
import com.pixelgram.desktop.ui.components.ChatAvatar
import com.pixelgram.desktop.ui.components.chatAvatarShape
import com.pixelgram.desktop.ui.theme.EmojiText
import com.pixelgram.desktop.ui.toShape
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun ChatList(
    listKey: ChatListKey,
    title: String,
    chatsFor: (ChatListKey) -> List<ChatState>,
    order: (ChatListKey) -> Int,
    vertical: Boolean,
    compact: Boolean,
    selectedChatId: Long?,
    telegram: Telegram,
    settings: AppSettings,
    onOpen: (Long) -> Unit,
    archivedCount: Int,
    onOpenArchive: () -> Unit,
    onMenu: (() -> Unit)?,
    onBack: (() -> Unit)?,
    menuOpen: Boolean = false,
    onSearch: (() -> Unit)? = null,
    belowHeader: @Composable () -> Unit = {},
    archiveOn: ChatListKey = ChatListKey.Main,
    compactWidth: Dp = Dp.Unspecified,
    expandedWidth: Dp = Dp.Unspecified,
) {
    Box(Modifier.fillMaxSize()) {
        val enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec())
        val exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec())
        AnimatedVisibility(compact, Modifier.width(compactWidth).fillMaxHeight(), enter, exit) {
            CompactChatList(
                listKey, chatsFor, selectedChatId, telegram, settings,
                onOpen, archivedCount, onOpenArchive, onMenu, onBack, menuOpen, archiveOn, onSearch,
            )
        }
        val expanded = if (expandedWidth.isSpecified) Modifier.wrapContentWidth(Alignment.Start, unbounded = true).width(expandedWidth) else Modifier
        AnimatedVisibility(!compact, expanded.fillMaxHeight(), enter, exit) {
            ChatListBody(
                listKey, title, chatsFor, order, vertical, selectedChatId, telegram, settings,
                onOpen, archivedCount, onOpenArchive, onMenu, onBack, menuOpen, onSearch, belowHeader, archiveOn,
            )
        }
        ConnectionPill(
            status = telegram.connection,
            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
        )
    }
}

@Composable
private fun ChatListBody(
    listKey: ChatListKey,
    title: String,
    chatsFor: (ChatListKey) -> List<ChatState>,
    order: (ChatListKey) -> Int,
    vertical: Boolean,
    selectedChatId: Long?,
    telegram: Telegram,
    settings: AppSettings,
    onOpen: (Long) -> Unit,
    archivedCount: Int,
    onOpenArchive: () -> Unit,
    onMenu: (() -> Unit)?,
    onBack: (() -> Unit)?,
    menuOpen: Boolean = false,
    onSearch: (() -> Unit)? = null,
    belowHeader: @Composable () -> Unit = {},
    archiveOn: ChatListKey = ChatListKey.Main,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when {
                onBack != null -> IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                onMenu != null -> IconButton(onClick = onMenu) {
                    Icon(menuIcon(menuOpen), contentDescription = "Menu")
                }
            }
            val titleBias by androidx.compose.animation.core.animateFloatAsState(
                if (settings.centerTitle.value) 0f else -1f,
                MaterialTheme.motionScheme.defaultSpatialSpec(),
                label = "title alignment",
            )
            Box(Modifier.weight(1f).padding(start = 4.dp), contentAlignment = androidx.compose.ui.BiasAlignment(titleBias, 0f)) {
                AnimatedContent(title, label = "chat title") { value ->
                    Text(
                        value, translate = false, style = MaterialTheme.typography.titleLarge,
                        maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    )
                }
            }
            if (Updater.state is UpdateState.Available || Updater.state is UpdateState.Ready || Updater.state is UpdateState.Downloading) {
                var updateOpen by remember { mutableStateOf(false) }
                FilledTonalIconButton(onClick = { updateOpen = true }) {
                    Icon(Icons.Outlined.SystemUpdate, contentDescription = "Update available")
                }
                if (updateOpen) UpdateDialog(onBeforeExit = {}, onDismiss = { updateOpen = false })
            }
            if (onSearch != null) {
                if (com.pixelgram.desktop.core.AppLock.enabled) LockButton()
                if (!settings.hideListSearch.value) IconButton(onClick = onSearch) { Icon(Icons.Filled.Search, contentDescription = "Search messages") }
            }
        }
        MiniPlayer(telegram)
        belowHeader()
        val forward = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
        val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        AnimatedContent(
            targetState = listKey,
            transitionSpec = {
                val direction = if (order(targetState) >= order(initialState)) 1 else -1
                if (vertical) {
                    (slideInVertically(forward) { it / 6 * direction } + fadeIn(fade)) togetherWith
                        (slideOutVertically(forward) { -it / 6 * direction } + fadeOut(fade))
                } else {
                    (slideInHorizontally(forward) { it / 4 * direction } + fadeIn(fade)) togetherWith
                        (slideOutHorizontally(forward) { -it / 4 * direction } + fadeOut(fade))
                }
            },
        ) { key ->
            val (pinned, rest) = chatsFor(key).partition { it.pinned[key] == true }
            val listState = rememberLazyListState()
            val placement = com.pixelgram.desktop.ui.components.rememberScrollAwarePlacement { listState.isScrollInProgress }
            LoadMoreChats(listState, key, pinned.size + rest.size, telegram)
            val scrollRequest = ChatListScroll.request
            val seenRequest = remember { intArrayOf(scrollRequest) }
            LaunchedEffect(scrollRequest) {
                if (scrollRequest == seenRequest[0]) return@LaunchedEffect
                seenRequest[0] = scrollRequest
                if (listState.firstVisibleItemIndex > ScrollJumpItems) listState.scrollToItem(ScrollJumpItems)
                listState.animateScrollToItem(0)
            }
            FollowOwnSend(listState, rest)
            val topChat = rest.firstOrNull()?.id
            LaunchedEffect(topChat) {
                withFrameNanos { }
                if (listState.firstVisibleItemIndex in 1..FollowTopItems) listState.animateScrollToItem(0)
            }
            LazyColumn(
                state = listState,
                modifier = with(com.pixelgram.desktop.ui.components.SmoothWheelScope) { Modifier.glide(listState) }.listScrollbar(listState, centerInset = 4.dp),
                contentPadding = PaddingValues(start = 8.dp, end = 12.dp, top = 4.dp, bottom = FabClearance),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            ) {
                if (archivedCount > 0 && key == archiveOn) {
                    item(key = "archive") {
                        SegmentedListItem(
                            onClick = onOpenArchive,
                            shapes = ListItemDefaults.shapes(shape = MaterialTheme.shapes.large),
                            leadingContent = {
                                Box(
                                    Modifier
                                        .size(48.dp)
                                        .clip(settings.avatarShape.value.toShape(settings.avatarCorner.value))
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Outlined.Archive,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            },
                            supportingContent = { Text("$archivedCount chats") },
                        ) {
                            Text("Archived chats")
                        }
                    }
                    item(key = "archive-gap") { Spacer(Modifier.height(GroupGap)) }
                }
                itemsIndexed(pinned, key = { _, chat -> chat.id }, contentType = { _, _ -> ChatRowType }) { index, chat ->
                    ChatRow(chat, index, pinned.size, chat.id == selectedChatId, telegram, settings, key, itemMotion(placement)) {
                        onOpen(chat.id)
                    }
                }
                if (pinned.isNotEmpty() && rest.isNotEmpty()) {
                    item(key = "pinned-gap") { Spacer(Modifier.height(GroupGap)) }
                }
                itemsIndexed(rest, key = { _, chat -> chat.id }, contentType = { _, _ -> ChatRowType }) { index, chat ->
                    ChatRow(chat, index, rest.size, chat.id == selectedChatId, telegram, settings, key, itemMotion(placement)) {
                        onOpen(chat.id)
                    }
                }
            }
        }
    }
}

private val GroupGap = 8.dp
private const val FollowTopItems = 4
private const val LoadMoreAhead = 15

@Composable
private fun LoadMoreChats(listState: androidx.compose.foundation.lazy.LazyListState, key: ChatListKey, count: Int, telegram: Telegram) {
    val nearEnd by remember(listState) {
        derivedStateOf {
            val info = listState.layoutInfo
            info.totalItemsCount == 0 || (info.visibleItemsInfo.lastOrNull()?.index ?: 0) >= info.totalItemsCount - LoadMoreAhead
        }
    }
    LaunchedEffect(key, nearEnd, count) {
        if (nearEnd) telegram.loadChats(key)
    }
}

@Composable
private fun OnlineAvatar(chat: ChatState, telegram: Telegram, settings: AppSettings, size: Dp) {
    val online = telegram.isOnline(chat)
    val dot by animateFloatAsState(if (online) 1f else 0f, MaterialTheme.motionScheme.fastSpatialSpec())
    Box {
        ChatAvatar(chat, telegram, settings, size = size)
        if (dot > 0f) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(OnlineDot)
                    .graphicsLayer {
                        scaleX = dot
                        scaleY = dot
                    }
                    .border(OnlineRing, MaterialTheme.colorScheme.surfaceContainerLow, CircleShape)
                    .padding(OnlineRing)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
            )
        }
        val community = telegram.communityOf(chat)
        if (community != null) {
            var open by remember(chat.id) { mutableStateOf(false) }
            Box(Modifier.matchParentSize().clip(CircleShape).clickable { open = true })
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(CommunityBadge)
                    .border(OnlineRing, MaterialTheme.colorScheme.surfaceContainerLow, CircleShape)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .clickable { open = true },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.ExpandMore, contentDescription = community.name, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(14.dp))
            }
            if (open) CommunityDialog(community, telegram, settings, onOpen = { id -> open = false; com.pixelgram.desktop.ui.main.Links.navigate?.invoke(telegram, id) }) { open = false }
        }
    }
}

private val CommunityBadge = 20.dp
private val OnlineDot = 15.dp
private val OnlineRing = 2.5.dp

private fun menuIcon(open: Boolean) = if (open) Icons.AutoMirrored.Filled.MenuOpen else Icons.Filled.Menu

@Composable
private fun CompactChatList(
    listKey: ChatListKey,
    chatsFor: (ChatListKey) -> List<ChatState>,
    selectedChatId: Long?,
    telegram: Telegram,
    settings: AppSettings,
    onOpen: (Long) -> Unit,
    archivedCount: Int,
    onOpenArchive: () -> Unit,
    onMenu: (() -> Unit)?,
    onBack: (() -> Unit)?,
    menuOpen: Boolean,
    archiveOn: ChatListKey,
    onSearch: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val shape = settings.avatarShape.value.toShape(settings.avatarCorner.value)
    val item = maxOf(CompactItemSize, settings.listAvatarSize.value.dp + 16.dp)
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        when {
            onBack != null -> IconButton(onClick = onBack, modifier = Modifier.padding(top = 8.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            onMenu != null -> IconButton(onClick = onMenu, modifier = Modifier.padding(top = 8.dp)) {
                Icon(menuIcon(menuOpen), contentDescription = "Menu")
            }
        }
        if (onSearch != null && !settings.hideListSearch.value) IconButton(onClick = onSearch, modifier = Modifier.padding(top = if (onBack == null && onMenu == null) 8.dp else 0.dp)) {
            Icon(Icons.Filled.Search, contentDescription = "Search")
        }
        MiniPlayer(telegram, compact = true)
        val compactState = rememberLazyListState()
        LoadMoreChats(compactState, listKey, chatsFor(listKey).size, telegram)
        FollowOwnSend(compactState, chatsFor(listKey).filter { it.pinned[listKey] != true })
        LazyColumn(
            state = compactState,
            modifier = Modifier.fillMaxWidth().listScrollbar(compactState, edge = -4f),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (archivedCount > 0 && listKey == archiveOn) {
                item(key = "archive") {
                    Box(
                        Modifier
                            .size(item)
                            .clip(shape)
                            .clickable(onClick = onOpenArchive),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier.size(settings.listAvatarSize.value.dp).clip(shape).background(colors.secondaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Outlined.Archive, contentDescription = "Archived chats", tint = colors.onSecondaryContainer)
                        }
                    }
                }
            }
            items(chatsFor(listKey), key = { it.id }) { chat ->
                Box(itemMotion().size(item), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .clip(chatAvatarShape(chat, telegram, settings))
                            .background(if (chat.id == selectedChatId) colors.secondaryContainer else Color.Transparent)
                            .clickable { onOpen(chat.id) },
                    )
                    OnlineAvatar(chat, telegram, settings, settings.listAvatarSize.value.dp)
                    if (chat.unreadCount > 0) {
                        Badge(
                            modifier = Modifier.align(Alignment.TopEnd).padding(top = 4.dp, end = 4.dp),
                            containerColor = if (settings.secondaryBadges.value) colors.secondary else colors.primary,
                            contentColor = if (settings.secondaryBadges.value) colors.onSecondary else colors.onPrimary,
                        ) {
                            Text(if (chat.unreadCount > 99) "99+" else chat.unreadCount.toString())
                        }
                    }
                }
            }
        }
    }
}

private val CompactItemSize = 64.dp
private val MarkBadge = 18.dp
private val PreviewThumb = 18.dp
private const val AlbumThumbs = 3

private fun mediaThumb(content: TdApi.MessageContent?): Pair<TdApi.File?, Boolean> = when (content) {
    is TdApi.MessagePhoto -> content.photo.sizes.minByOrNull { it.width }?.photo to false
    is TdApi.MessageVideo -> content.video.thumbnail?.file to true
    is TdApi.MessageDocument -> content.document.thumbnail?.file to false
    is TdApi.MessageAudio -> content.audio.albumCoverThumbnail?.file to false
    else -> null to false
}

private fun captionOf(content: TdApi.MessageContent?): String? = when (content) {
    is TdApi.MessagePhoto -> content.caption.text
    is TdApi.MessageVideo -> content.caption.text
    is TdApi.MessageDocument -> content.caption.text
    is TdApi.MessageAudio -> content.caption.text
    else -> null
}

private fun albumLabel(group: List<TdApi.Message>): String {
    val tr = { key: String -> com.pixelgram.desktop.core.tr(key) }
    val count = group.size
    return when {
        group.all { it.content is TdApi.MessagePhoto } -> tr("%d photos").format(count)
        group.all { it.content is TdApi.MessageVideo } -> tr("%d videos").format(count)
        group.all { it.content is TdApi.MessageDocument } -> tr("%d files").format(count)
        group.all { it.content is TdApi.MessageAudio } -> tr("%d audio files").format(count)
        else -> tr("%d media").format(count)
    }
}
private const val ScrollJumpItems = 12

@Composable
private fun FollowOwnSend(state: androidx.compose.foundation.lazy.LazyListState, rest: List<ChatState>) {
    val top = rest.firstOrNull()
    val sent = top?.lastMessage?.takeIf { it.isOutgoing && System.currentTimeMillis() / 1000 - it.date <= OwnSendWindowSec }
    val mark = sent?.let { top.id to it.date }
    val seen = remember { arrayOf<Pair<Long, Int>?>(mark) }
    LaunchedEffect(mark) {
        if (mark == null || mark == seen[0]) return@LaunchedEffect
        seen[0] = mark
        withFrameNanos { }
        if (state.firstVisibleItemIndex == 0 && state.firstVisibleItemScrollOffset == 0) return@LaunchedEffect
        if (state.firstVisibleItemIndex > ScrollJumpItems) state.scrollToItem(ScrollJumpItems)
        state.animateScrollToItem(0)
    }
}

private const val OwnSendWindowSec = 30

object ChatListScroll {
    var request by mutableIntStateOf(0)
}

internal fun unreadForumPreview(message: TdApi.Message, topic: TdApi.ForumTopic): Boolean =
    !message.isOutgoing && topic.unreadCount > 0 && message.id > topic.lastReadInboxMessageId &&
        (message.topicId as? TdApi.MessageTopicForum)?.forumTopicId == topic.info.forumTopicId

@Composable
private fun ChatPreviewLine(
    telegram: Telegram,
    chat: ChatState,
    selected: Boolean,
    onOpen: () -> Unit,
    content: @Composable () -> Unit,
) {
    val message = chat.lastMessage
    val id = (message?.topicId as? TdApi.MessageTopicForum)?.forumTopicId
    if (message == null || id == null || !telegram.isForum(chat)) {
        content()
        return
    }
    var loaded by remember(telegram, chat.id, id) { mutableStateOf<TdApi.ForumTopic?>(null) }
    LaunchedEffect(telegram, chat.id, id, message.id, telegram.topicsVersion(chat.id)) {
        loaded = if (System.getProperty("pixelgram.demo") == "true") {
            com.pixelgram.desktop.telegram.demoTopics(chat.id).firstOrNull { it.info.forumTopicId == id }
        } else runCatching { telegram.request(TdApi.GetForumTopic(chat.id, id)) }.getOrNull()
    }
    val topic = loaded
    if (topic == null) {
        content()
        return
    }
    val jump = !selected && chat.unreadCount > 0 && unreadForumPreview(message, topic)
    val highlight = if (jump) Modifier.clip(RoundedCornerShape(10.dp))
        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
        .clickable {
            telegram.selectTopic(chat.id, id, topic.info.name, topic.unreadCount, topic.lastReadInboxMessageId, reopen = true)
            onOpen()
        }.padding(horizontal = 6.dp, vertical = 2.dp)
    else Modifier
    Row(highlight, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(Modifier.weight(1f, fill = false), verticalAlignment = Alignment.CenterVertically) {
            EmojiText(topic.info.name + " · ", maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 90.dp))
            Box(Modifier.weight(1f, fill = false)) { content() }
        }
        if (jump) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun ChatMessagePreview(chat: ChatState, telegram: Telegram, last: TdApi.Message?) {
    val colors = MaterialTheme.colorScheme
    val sender = last?.takeIf { (chat.isGroup && !chat.isChannel || it.guestBotCallerId != null) && !isService(it.content) }?.let { message ->
        val id = (message.senderId as? TdApi.MessageSenderUser)?.userId
        if (message.isOutgoing) com.pixelgram.desktop.core.tr("You") else id?.let { telegram.users[it]?.firstName?.ifBlank { null } } ?: telegram.senderTitle(message.senderId)
    }
        ?: last?.takeIf { chat.isChannel && !isService(it.content) }?.let { message ->
            val id = (message.senderId as? TdApi.MessageSenderUser)?.userId
            val name = id?.let { telegram.users[it]?.firstName?.ifBlank { null } ?: telegram.userName(it) } ?: message.authorSignature
            name.trim().split(Regex("\\s+")).firstOrNull()?.takeIf { it.isNotBlank() }
        }
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (!sender.isNullOrBlank()) EmojiText("$sender: ", color = colors.primary, maxLines = 1, modifier = Modifier.streamerBlur(clickable = false))
        val album = last?.mediaAlbumId?.takeIf { it != 0L }
        if (album != null && last != null) androidx.compose.runtime.LaunchedEffect(last.id) { telegram.loadAlbum(last) }
        val group = album?.let { telegram.albums[it] }?.takeIf { it.size > 1 }
        if (group != null) {
            group.take(AlbumThumbs).forEach { part ->
                val (partThumb, partVideo) = mediaThumb(part.content)
                if (partThumb != null) {
                    Box(Modifier.padding(end = 3.dp), contentAlignment = Alignment.Center) {
                        ThumbImage(partThumb, null, telegram, Modifier.size(PreviewThumb).clip(RoundedCornerShape(4.dp)))
                        if (partVideo) Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(PreviewThumb * 0.7f))
                    }
                }
            }
            val caption = group.firstNotNullOfOrNull { part -> previewFormatted(part.content) }
            com.pixelgram.desktop.ui.theme.CustomEmojiLine(
                (caption?.text ?: albumLabel(group)).replace('\n', ' '),
                caption?.entities?.toList().orEmpty(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 1.dp),
            )
            return@Row
        }
        val (thumb, video) = when (val content = last?.content) {
            is TdApi.MessagePhoto -> content.photo.sizes.minByOrNull { it.width }?.photo to false
            is TdApi.MessageVideo -> content.video.thumbnail?.file to true
            is TdApi.MessageAnimation -> content.animation.thumbnail?.file to false
            is TdApi.MessageRichMessage -> richThumb(content.message) ?: (null to false)
            else -> null to false
        }
        if (thumb != null) {
            Box(Modifier.padding(end = 4.dp), contentAlignment = Alignment.Center) {
                ThumbImage(thumb, null, telegram, Modifier.size(PreviewThumb).clip(RoundedCornerShape(4.dp)))
                if (video) {
                    Icon(
                        Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.size(PreviewThumb * 0.7f),
                    )
                }
            }
        }
        val formatted = previewFormatted(last?.content)
        if (formatted != null) {
            com.pixelgram.desktop.ui.theme.CustomEmojiLine(
                formatted.text.replace('\n', ' '),
                formatted.entities.toList(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            if (thumb == null) previewIcon(last?.content)?.let { icon ->
                Icon(icon, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.padding(end = 4.dp).size(16.dp))
            }
            val showMediaText = when (last?.content) {
                is TdApi.MessagePhoto, is TdApi.MessageVideo, is TdApi.MessageAnimation -> thumb == null
                else -> true
            }
            if (showMediaText) EmojiText(
                last?.let { message -> telegram.membershipText(message) ?: contentText(message.content, message.isOutgoing).replace('\n', ' ') } ?: "",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ChatRow(
    chat: ChatState,
    index: Int,
    count: Int,
    selected: Boolean,
    telegram: Telegram,
    settings: AppSettings,
    listKey: ChatListKey,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val last = chat.lastMessage
    val today by remember(telegram) { derivedStateOf { telegram.clockMinute.let { LocalDate.now() } } }
    var menuAt by remember { mutableStateOf<DpOffset?>(null) }
    val feedback = com.pixelgram.desktop.ui.components.rememberImmediatePress()
    var preview by remember { mutableStateOf(false) }
    var dropping by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    Box(
        modifier.chatDropTarget(chat.id, onHover = { dropping = it }, onOpen = onClick).pointerInput(chat.id) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                if (!currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture
                val released = withTimeoutOrNull(PreviewHoldMs) { waitForUpOrCancellation(PointerEventPass.Initial); true }
                if (released != null) return@awaitEachGesture
                preview = true
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    event.changes.forEach { it.consume() }
                    if (event.changes.none { it.pressed }) break
                }
            }
        }.pointerInput(chat.id) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                        val change = event.changes.first()
                        change.consume()
                        menuAt = with(density) { DpOffset(change.position.x.toDp(), change.position.y.toDp()) }
                    }
                }
            }
        },
    ) {
        var actionsUsed by remember { mutableStateOf(false) }
        if (menuAt != null) actionsUsed = true
        if (actionsUsed) ChatActions(chat, telegram, settings, menuAt, onDismiss = { menuAt = null }, listKey = listKey)
        if (preview) ChatPreview(chat, telegram, settings, onOpen = onClick) { preview = false }
        SegmentedListItem(
            selected = selected || dropping,
            interactionSource = feedback,
            onClick = onClick,
            shapes = groupShapes(index, count),
            leadingContent = {
                OnlineAvatar(chat, telegram, settings, settings.listAvatarSize.value.dp)
            },
            modifier = feedback.track(Modifier.height(maxOf(72.dp, settings.listAvatarSize.value.dp + 16.dp)), true, onClick),
            supportingContent = {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.weight(1f).streamerBlur(clickable = false, enabled = com.pixelgram.desktop.core.StreamerMode.hidePreviews)) {
                        val draft = chat.draft.takeIf { it.isNotBlank() && !selected }
                        val activity = telegram.activity(chat)
                        androidx.compose.animation.Crossfade(activity, animationSpec = com.pixelgram.desktop.ui.components.Motion.effects()) { typing ->
                            if (typing != null) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TypingDots(colors.primary, Modifier)
                                    EmojiText(typing.label.removeSuffix("…"), color = colors.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            } else if (draft != null) {
                                Row {
                                    Text("Draft: ", color = colors.error, maxLines = 1)
                                    EmojiText(draft.replace('\n', ' '), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            } else {
                                ChatPreviewLine(telegram, chat, selected, onClick) {
                                    ChatMessagePreview(chat, telegram, last)
                                }
                            }
                        }
                    }
                    val muted = telegram.isMuted(chat)
                    val accent = if (muted) colors.outline else if (settings.secondaryBadges.value) colors.secondary else colors.primary
                    val onAccent = if (muted) colors.surface else if (settings.secondaryBadges.value) colors.onSecondary else colors.onPrimary
                    if (chat.unreadReactions > 0 || chat.unreadMentions > 0 || chat.unreadCount > 0) Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (chat.unreadMentions > 0) {
                            Box(Modifier.size(MarkBadge).clip(CircleShape).background(accent), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.AlternateEmail, contentDescription = "Mention", tint = onAccent, modifier = Modifier.size(12.dp))
                            }
                        }
                        if (chat.unreadReactions > 0) {
                            Box(Modifier.size(MarkBadge).clip(CircleShape).background(colors.error), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Favorite, contentDescription = "Reaction", tint = colors.onError, modifier = Modifier.size(11.dp))
                            }
                        }
                        if (chat.unreadCount > 0) {
                            Badge(
                                modifier = Modifier,
                                containerColor = accent,
                                contentColor = onAccent,
                            ) {
                                Text(if (chat.unreadCount > 999) "999+" else chat.unreadCount.toString(), maxLines = 1)
                            }
                        }
                    }
                }
            },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    SecretLock(chat, telegram, 16.dp)
                    EmojiText(telegram.chatTitle(chat), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false).streamerBlur(clickable = false))
                    if (!telegram.isSavedMessages(chat.id)) com.pixelgram.desktop.ui.components.ChatBadges(chat, telegram, 18.dp)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    if (last != null && last.isOutgoing && !chat.isChannel) {
                        val status = telegram.status(chat, last)
                        MessageStatusIcon(
                            status,
                            color = if (status == MessageStatus.Read) colors.primary else colors.onSurfaceVariant,
                            size = 16.dp,
                        )
                    }
                    Text(
                        text = last?.let { message -> remember(message.date, today) { formatChatDate(message.date) } } ?: "",
                        style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false,
                    )
                }
            }
        }
    }
}

private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")
private val dateFormat = DateTimeFormatter.ofPattern("dd.MM.yy")

fun formatMessageTime(unixSeconds: Int, seconds: Boolean): String =
    Instant.ofEpochSecond(unixSeconds.toLong()).atZone(ZoneId.systemDefault())
        .format(if (seconds) messageTimeFormat else timeFormat)

private val messageTimeFormat = DateTimeFormatter.ofPattern("HH:mm:ss")

fun formatTime(unixSeconds: Int): String =
    Instant.ofEpochSecond(unixSeconds.toLong()).atZone(ZoneId.systemDefault()).format(timeFormat)

fun formatChatDate(unixSeconds: Int): String {
    val time = Instant.ofEpochSecond(unixSeconds.toLong()).atZone(ZoneId.systemDefault())
    return if (time.toLocalDate() == LocalDate.now()) time.format(timeFormat) else time.format(dateFormat)
}

@Composable
private fun LockButton() {
    var closing by remember { mutableStateOf(false) }
    LaunchedEffect(closing) {
        if (closing) {
            kotlinx.coroutines.delay(LockAnimationMs)
            com.pixelgram.desktop.core.AppLock.lock()
            closing = false
        }
    }
    IconButton(onClick = { closing = true }) {
        androidx.compose.animation.AnimatedContent(
            targetState = closing,
            transitionSpec = {
                (androidx.compose.animation.fadeIn(com.pixelgram.desktop.ui.components.Motion.effects()) + androidx.compose.animation.scaleIn(initialScale = 0.6f)) togetherWith
                    (androidx.compose.animation.fadeOut(com.pixelgram.desktop.ui.components.Motion.fastEffects()) + androidx.compose.animation.scaleOut(targetScale = 1.3f))
            },
        ) { locked ->
            Icon(
                if (locked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                contentDescription = "Lock pixelGram",
            )
        }
    }
}

private const val LockAnimationMs = 260L

private const val ChatRowType = "chat"

private const val PreviewHoldMs = 675L

private val FabClearance = 88.dp

private fun previewIcon(content: TdApi.MessageContent?): androidx.compose.ui.graphics.vector.ImageVector? = when (content) {
    is TdApi.MessagePhoto -> Icons.Outlined.Image
    is TdApi.MessageVideo -> Icons.Outlined.Movie
    is TdApi.MessageAnimation -> Icons.Outlined.Gif
    is TdApi.MessageDocument -> Icons.Outlined.Description
    is TdApi.MessageAudio -> Icons.Outlined.MusicNote
    is TdApi.MessageVoiceNote -> Icons.Outlined.Mic
    is TdApi.MessageVideoNote -> Icons.Outlined.Videocam
    is TdApi.MessageContact -> Icons.Outlined.Person
    is TdApi.MessageLocation, is TdApi.MessageLiveLocation, is TdApi.MessageVenue -> Icons.Outlined.Place
    is TdApi.MessagePoll -> Icons.Outlined.BarChart
    is TdApi.MessagePinMessage -> Icons.Outlined.PushPin
    is TdApi.MessageCall -> if (content.isVideo) Icons.Outlined.Videocam else Icons.Outlined.Call
    is TdApi.MessageGift, is TdApi.MessageUpgradedGift -> Icons.Outlined.CardGiftcard
    is TdApi.MessagePaidMedia, is TdApi.MessageGiftedStars, is TdApi.MessageGiftedPremium -> Icons.Outlined.Star
    else -> null
}

private fun previewFormatted(content: TdApi.MessageContent?): TdApi.FormattedText? = when (content) {
    is TdApi.MessageText -> content.text
    is TdApi.MessagePhoto -> content.caption
    is TdApi.MessageVideo -> content.caption
    is TdApi.MessageDocument -> content.caption
    is TdApi.MessageAudio -> content.caption
    is TdApi.MessageAnimation -> content.caption
    is TdApi.MessagePaidMedia -> content.caption
    else -> null
}?.takeIf { it.text.isNotBlank() }
