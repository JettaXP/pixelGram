package com.pixelgram.desktop.ui.main

import com.pixelgram.desktop.ui.components.streamerBlur
import com.pixelgram.desktop.ui.components.ConfirmOnEnter
import com.pixelgram.desktop.ui.icons.outlined.AlternateEmail
import com.pixelgram.desktop.ui.icons.outlined.FavoriteBorder

import com.pixelgram.desktop.ui.theme.outgoingAccent

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.rememberUpdatedState
import com.pixelgram.desktop.ui.icons.automirrored.filled.ArrowBack
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.expandHorizontally
import com.pixelgram.desktop.ui.icons.outlined.KeyboardHide
import com.pixelgram.desktop.ui.icons.outlined.Keyboard
import com.pixelgram.desktop.ui.components.drawQuote
import com.pixelgram.desktop.ui.components.expressive.FilledTonalButton
import com.pixelgram.desktop.telegram.BotCommandItem
import com.pixelgram.desktop.ui.components.Avatar
import com.pixelgram.desktop.core.AvatarKind
import com.pixelgram.desktop.ui.toShape
import androidx.compose.ui.graphics.luminance
import com.materialkolor.hct.Hct
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import com.pixelgram.desktop.ui.icons.outlined.PushPin
import com.pixelgram.desktop.ui.icons.outlined.Visibility
import com.pixelgram.desktop.telegram.contentText
import com.pixelgram.desktop.core.DoubleClickAction
import androidx.compose.ui.unit.IntSize
import com.pixelgram.desktop.ui.icons.filled.MoreVert
import com.pixelgram.desktop.ui.icons.outlined.SideSheet
import com.pixelgram.desktop.ui.icons.automirrored.outlined.Forward
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.unit.DpOffset
import com.pixelgram.desktop.ui.components.FormattedText
import com.pixelgram.desktop.ui.components.endsWithQuote
import com.pixelgram.desktop.ui.icons.filled.Search
import com.pixelgram.desktop.ui.icons.filled.Videocam
import com.pixelgram.desktop.ui.icons.filled.Call
import com.pixelgram.desktop.telegram.isRich
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.animation.togetherWith
import androidx.compose.animation.AnimatedContent
import kotlinx.coroutines.delay
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.foundation.layout.IntrinsicSize
import com.pixelgram.desktop.ui.icons.automirrored.outlined.Reply
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.pixelgram.desktop.ui.icons.filled.Check
import com.pixelgram.desktop.ui.icons.filled.Close
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.expandVertically
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.layout.Layout
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import com.pixelgram.desktop.ui.icons.outlined.Edit
import com.pixelgram.desktop.telegram.MessageStatus
import com.pixelgram.desktop.ui.icons.outlined.ErrorOutline
import com.pixelgram.desktop.ui.icons.outlined.Schedule
import com.pixelgram.desktop.ui.icons.outlined.NotificationsOff
import com.pixelgram.desktop.ui.icons.outlined.InsertDriveFile
import com.pixelgram.desktop.ui.icons.outlined.Alarm
import com.pixelgram.desktop.ui.icons.outlined.CalendarMonth
import com.pixelgram.desktop.ui.icons.filled.DoneAll
import com.pixelgram.desktop.ui.icons.filled.Done
import androidx.compose.animation.Crossfade
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import com.pixelgram.desktop.ui.icons.outlined.Lock
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import com.pixelgram.desktop.ui.components.listScrollbar
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import com.pixelgram.desktop.ui.icons.Icons
import com.pixelgram.desktop.ui.icons.automirrored.filled.Send
import com.pixelgram.desktop.ui.icons.outlined.AttachFile
import com.pixelgram.desktop.ui.icons.outlined.EmojiEmotions
import com.pixelgram.desktop.ui.components.expressive.FilledIconButton
import androidx.compose.material3.Icon
import com.pixelgram.desktop.ui.components.expressive.IconButton
import com.pixelgram.desktop.ui.components.expressive.IconToggleButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.pixelgram.desktop.ui.components.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.layout
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import kotlin.math.roundToInt
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.telegram.ChatState
import com.pixelgram.desktop.telegram.RepliesUserId
import com.pixelgram.desktop.telegram.SourceMessageState
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.telegram.fullName
import com.pixelgram.desktop.ui.icons.automirrored.filled.KeyboardArrowRight
import com.pixelgram.desktop.ui.icons.automirrored.outlined.Chat
import com.pixelgram.desktop.ui.icons.filled.Groups
import com.pixelgram.desktop.telegram.UiMessage
import com.pixelgram.desktop.telegram.SenderTag
import com.pixelgram.desktop.telegram.SecretStatus
import com.pixelgram.desktop.telegram.openKeyboardWebApp
import com.pixelgram.desktop.telegram.secretStatus
import com.pixelgram.desktop.ui.components.ChatAvatar
import com.pixelgram.desktop.ui.components.loadImage
import com.pixelgram.desktop.ui.theme.EmojiText
import it.tdlight.jni.TdApi
import androidx.compose.material3.LocalContentColor
import java.io.File
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.math.abs
import com.pixelgram.desktop.ui.OnEscape
import androidx.compose.material3.toShape
import androidx.compose.material3.MaterialShapes
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.runtime.withFrameNanos
import androidx.compose.animation.scaleOut
import androidx.compose.animation.scaleIn
import com.pixelgram.desktop.ui.components.expressive.TextButton
import androidx.compose.material3.Checkbox
import com.pixelgram.desktop.ui.components.expressive.AlertDialog
import com.pixelgram.desktop.core.PowerSaving
import com.pixelgram.desktop.ui.components.OfficialBadge
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.positionInWindow
import com.pixelgram.desktop.ui.icons.filled.CheckCircle
import com.pixelgram.desktop.ui.icons.outlined.Circle

@Composable
fun ChatView(
    chat: ChatState,
    telegram: Telegram,
    settings: AppSettings,
    onOpenChat: (Long) -> Unit,
    onBack: (() -> Unit)? = null,
    forumSidebar: Boolean = true,
) {
    ChatThemeScope(chat, telegram, settings) { ChatViewContent(chat, telegram, settings, onOpenChat, onBack, forumSidebar) }
}

@Composable
private fun ChatViewContent(
    chat: ChatState,
    telegram: Telegram,
    settings: AppSettings,
    onOpenChat: (Long) -> Unit,
    onBack: (() -> Unit)?,
    forumSidebar: Boolean,
) {
    DisposableEffect(chat.id) {
        telegram.openChat(chat.id)
        onDispose { telegram.closeChat(chat.id) }
    }
    val guarded = chat.protectedContent
    DisposableEffect(chat.id, guarded) {
        if (guarded) com.pixelgram.desktop.core.ScreenProtection.acquire()
        onDispose { if (guarded) com.pixelgram.desktop.core.ScreenProtection.release() }
    }
    val messages = telegram.messages(chat.id)
    val isReplies = telegram.isRepliesChat(chat.id)
    val shown by remember(chat.id) { derivedStateOf { groupAlbums(messages.toList()) } }
    androidx.compose.runtime.SideEffect { ActiveChat.id = chat.id }
    val groupStarts by remember(chat.id) { derivedStateOf { messageGroupStarts(shown) } }
    val listState = rememberLazyListState()
    var jumping by remember(chat.id) { mutableStateOf(false) }
    var calendarAt by remember(chat.id) { mutableStateOf<Int?>(null) }
    val nearTop by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            info.totalItemsCount > 0 && last >= info.totalItemsCount - HistoryPrefetchItems
        }
    }
    LaunchedEffect(nearTop, messages.size, jumping) {
        if (nearTop && !jumping) telegram.loadMoreMessages(chat.id)
    }
    val nearBottom by remember { derivedStateOf { listState.firstVisibleItemIndex < NewerThreshold } }
    val detached = telegram.detached[chat.id] == true
    LaunchedEffect(nearBottom, detached, messages.size, jumping) {
        if (nearBottom && detached && !jumping) telegram.loadNewer(chat.id)
    }
    val openTopic = if (telegram.isForum(chat)) telegram.selectedTopic(chat.id) else null
    val openRevision = telegram.topicOpened(chat.id)
    val scope = rememberCoroutineScope()
    val openUnread = remember(chat.id, openTopic, openRevision) {
        if (telegram.isForum(chat) && openTopic == null) 0 else telegram.unreadNow(chat.id)
    }
    val openMarker = remember(chat.id, openTopic, openRevision) {
        if (telegram.isForum(chat) && openTopic == null) 0L else telegram.readMarker(chat.id)
    }
    var unreadHandled by remember(chat.id, openTopic) { mutableStateOf(false) }
    val unreadDivider = openUnread > 0 && openMarker > 0L
    val unreadPillAt = if (unreadDivider) shown.indexOfFirst { it.id > openMarker && !it.isOutgoing } else -1
    val unreadBelow by remember(chat.id, openTopic, openRevision) {
        derivedStateOf {
            if (!unreadDivider) 0
            else {
                val first = listState.firstVisibleItemIndex
                (0 until first).count { i -> shown.getOrNull(i)?.let { it.id > openMarker && !it.isOutgoing } == true }
            }
        }
    }
    LaunchedEffect(chat.id, openTopic, openRevision, shown.size, jumping) {
        if (unreadHandled || !unreadDivider || shown.isEmpty() || jumping) return@LaunchedEffect
        val unreadAt = shown.indexOfFirst { it.id > openMarker && !it.isOutgoing }
        if (unreadAt < 0) {
            unreadHandled = true
        } else if (shown.last().id > openMarker) {
            unreadHandled = true
            jumping = true
            telegram.jumpToMessage(chat.id, openMarker) {
                scope.launch {
                    try {
                        withFrameNanos { }
                        val at = shown.indexOfFirst { it.id > openMarker && !it.isOutgoing }
                        if (at >= 0) listState.scrollToItem(at)
                    } finally {
                        jumping = false
                    }
                }
            }
        } else {
            unreadHandled = true
            listState.scrollToItem(unreadAt)
        }
    }
    val newest = messages.firstOrNull()?.key
    val newestId = messages.firstOrNull()?.id ?: 0L
    val seenNewest = remember(chat.id) { arrayOf(newest) }
    val seenNewestId = remember(chat.id) { longArrayOf(newestId) }
    if (newest != seenNewest[0]) {
        seenNewest[0] = newest
        val newer = newestId >= seenNewestId[0] && !jumping
        seenNewestId[0] = newestId
        val own = newer && messages.firstOrNull()?.let { it.isOutgoing && !it.service } == true
        if (own && listState.firstVisibleItemIndex > 0) {
            scope.launch {
                if (listState.firstVisibleItemIndex > JumpCloserItems) listState.scrollToItem(JumpLandingItem)
                listState.animateScrollToItem(0)
            }
        } else if (!unreadHandled || !unreadDivider) {
            if (own || newer && listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < StickToBottomPx) {
                listState.requestScrollToItem(0)
            }
        }
    }
    val attachments = remember(chat.id) { DraftAttachments.list(chat.id) }
    var asFiles by remember(chat.id) { mutableStateOf(false) }
    var editPhoto by remember(chat.id) { mutableStateOf<File?>(null) }
    var editingPhoto by remember(chat.id) { mutableStateOf(false) }
    var spoiler by remember(chat.id) { mutableStateOf(false) }
    var sendWith by remember(chat.id) { mutableStateOf<AttachmentSend?>(null) }
    var sendRequested by remember(chat.id) { mutableStateOf(false) }
    var scheduledView by remember(chat.id) { mutableStateOf(false) }
    var schedulePick by remember(chat.id) { mutableStateOf<((TdApi.MessageSchedulingState) -> Unit)?>(null) }
    schedulePick?.let { pick ->
        ScheduleDialog(onDismiss = { schedulePick = null }) { date ->
            schedulePick = null
            pick(TdApi.MessageSchedulingStateSendAtDate(date, 0))
        }
    }
    val modal = LocalModalHost.current
    val editAttachment = { file: File ->
        modal?.editing = EditRequest(file, telegram, chat.id) { result ->
            val index = attachments.indexOf(file)
            if (index >= 0) attachments[index] = result
        }
    }
    val attach = { files: List<File> ->
        if (editingPhoto) {
            files.firstOrNull()?.let {
                attachments.clear()
                attachments.add(it)
            }
        } else {
            files.filter { it !in attachments }.let(attachments::addAll)
        }
        if (files.any { !Attachments.isMedia(it) }) asFiles = true
    }
    LaunchedEffect(chat.id) {
        com.pixelgram.desktop.telegram.demoAttachment()?.let { file ->
            attach(listOf(file))
            if (com.pixelgram.desktop.telegram.demoOpensEditor) editAttachment(file)
        }
    }
    val placement = androidx.compose.animation.core.spring<IntOffset>(dampingRatio = 1f, stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow)
    val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val slide = androidx.compose.animation.core.spring<Float>(dampingRatio = 1f, stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow)
    val slidIn = remember(chat.id) { mutableSetOf<Long>() }
    var editing by remember(chat.id) { mutableStateOf<UiMessage?>(null) }
    LaunchedEffect(chat.id) {
        snapshotFlow { Triple(attachments.toList(), editingPhoto, editing) }
            .collect { (files, photoEdit, messageEdit) ->
                if (!photoEdit && messageEdit == null) DraftAttachments.save(chat.id, files)
            }
    }
    var replyTo by remember(chat.id) { mutableStateOf<UiMessage?>(null) }
    var deleting by remember(chat.id) { mutableStateOf<UiMessage?>(null) }
    var forwarding by remember(chat.id) { mutableStateOf<UiMessage?>(null) }
    var profileChat by remember(chat.id) { mutableStateOf<ChatState?>(null) }
    val openSender = { message: UiMessage ->
        if (message.senderUserId != 0L) {
            telegram.openPrivateChat(message.senderUserId) { id -> profileChat = telegram.chats[id] }
        } else if (message.senderChatId != 0L) {
            telegram.chats[message.senderChatId]?.let { profileChat = it } ?: onOpenChat(message.senderChatId)
        }
    }
    var savedHub by remember(chat.id) { mutableStateOf(false) }
    val openOrigin = { origin: TdApi.MessageOrigin ->
        when (origin) {
            is TdApi.MessageOriginUser -> telegram.openPrivateChat(origin.senderUserId) { id -> profileChat = telegram.chats[id] }
            is TdApi.MessageOriginChannel -> onOpenChat(origin.chatId)
            is TdApi.MessageOriginChat -> onOpenChat(origin.senderChatId)
            else -> Unit
        }
    }
    var pillNotice by remember(chat.id) { mutableStateOf<String?>(null) }
    LaunchedEffect(pillNotice) {
        if (pillNotice != null) {
            delay(PillNoticeMs)
            pillNotice = null
        }
    }
    val openSourceMessage = { chatId: Long, messageId: Long ->
        telegram.openSourceMessage(chatId, messageId) { state ->
            when (state) {
                SourceMessageState.Ready -> {
                    MessageSearch.jump = chatId to messageId
                    onOpenChat(chatId)
                }
                SourceMessageState.Missing -> pillNotice = com.pixelgram.desktop.core.tr("Message doesn't exist")
                SourceMessageState.Inaccessible -> pillNotice = com.pixelgram.desktop.core.tr("Sorry, this channel is not accessible.")
            }
        }
    }
    var botAnswer by remember(chat.id) { mutableStateOf<Pair<String, Boolean>?>(null) }
    LaunchedEffect(editing?.key) {
        val message = editing
        if (message?.photo != null) {
            editingPhoto = true
            asFiles = false
            attachments.clear()
            editPhoto = telegram.photoPath(message)?.let(::File)?.also { attachments.add(it) }
        } else if (editingPhoto) {
            editingPhoto = false
            editPhoto = null
            attachments.clear()
        }
    }
    var highlight by remember(chat.id) { mutableStateOf<Pair<Long, Long>?>(null) }
    val returnStack = remember(chat.id) { androidx.compose.runtime.mutableStateListOf<Long>() }
    LaunchedEffect(chat.id, listState) {
        var wasAway = false
        androidx.compose.runtime.snapshotFlow { listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset <= BottomSlackPx }
            .collect { bottom ->
                if (!bottom) wasAway = true
                else if (wasAway && telegram.detached[chat.id] != true) {
                    returnStack.clear()
                    wasAway = false
                }
            }
    }
    var pinning by remember(chat.id) { mutableStateOf<UiMessage?>(null) }
    var commentsFor by remember(chat.id) { mutableStateOf<UiMessage?>(null) }
    val selected = remember(chat.id) { mutableStateListOf<Long>() }
    val selecting = selected.isNotEmpty()
    val selectingState = rememberUpdatedState(selecting)
    val selectScope = rememberCoroutineScope()
    var deletingSelected by remember(chat.id) { mutableStateOf(false) }
    var forwardingSelected by remember(chat.id) { mutableStateOf(false) }
    var shot by remember(chat.id) { mutableStateOf(false) }
    val selectedMessages = { shown.filter { it.key in selected } }
    val selectedIds = { selectedMessages().flatMap { message -> message.album.takeIf { it.isNotEmpty() }?.map { it.id } ?: listOf(message.id) }.toLongArray() }
    val itemBounds = remember(chat.id) { HashMap<Long, androidx.compose.ui.geometry.Rect>() }
    var listOrigin by remember(chat.id) { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    if (selecting) OnEscape {
        selected.clear()
        true
    }
    LaunchedEffect(chat.id) { telegram.loadPinned(chat.id) }
    var pinIndex by remember(chat.id) { mutableStateOf(0) }
    LaunchedEffect(chat.id) {
        androidx.compose.runtime.snapshotFlow {
            val pins = telegram.pinnedMessages[chat.id].orEmpty()
            val visible = shown.getOrNull(listState.firstVisibleItemIndex)?.id
            if (pins.isEmpty() || visible == null) null else pins.indexOfFirst { it.id <= visible }.let { if (it < 0) pins.lastIndex else it }
        }.collect { index -> if (index != null) pinIndex = index }
    }
    var translating by remember(chat.id) { mutableStateOf<UiMessage?>(null) }
    var reporting by remember(chat.id) { mutableStateOf<LongArray?>(null) }
    translating?.let { message -> TranslateDialog(telegram, message, settings.language.value) { translating = null } }
    reporting?.let { ids -> ReportDialog(telegram, chat.id, ids) { reporting = null } }
    val canReact = !telegram.isSavedMessages(chat.id) || telegram.me?.isPremium == true
    val actions = remember(chat.id, canReact, chat.protectedContent) {
        MessageActions(
            onReply = { editing = null; replyTo = AlbumHover.target(it) },
            onEdit = { replyTo = null; editing = it },
            onDelete = { deleting = it },
            onCopyPhoto = { message -> telegram.photoPath(message)?.let(Attachments::copyImage) },
            filePath = { message ->
                val file = when (val content = message.content) {
                    is TdApi.MessageDocument -> content.document.document
                    is TdApi.MessageAudio -> content.audio.audio
                    is TdApi.MessageVideo -> content.video.video
                    is TdApi.MessageAnimation -> content.animation.animation
                    is TdApi.MessageVoiceNote -> content.voiceNote.voice
                    else -> message.fullPhoto ?: message.photo
                }
                val path = telegram.localPath(file)
                val name = (message.content as? TdApi.MessageDocument)?.document?.fileName
                if (path != null && name != null) com.pixelgram.desktop.core.Downloads.exported(path, name) ?: path else path
            },
            onForward = { forwarding = it },
            onSaveGif = { message -> telegram.saveGif(message) },
            canEdit = { message, done -> telegram.canEdit(message, done) },
            properties = { message, done -> telegram.messageProperties(message, done) },
            protectedContent = chat.protectedContent,
            onTranslate = { translating = it },
            onResend = { message -> telegram.resend(message) },
            onCancelSending = { message -> telegram.cancelSending(message) },
            onReport = { message -> reporting = message.album.takeIf { it.isNotEmpty() }?.map { it.id }?.toLongArray() ?: longArrayOf(message.id) },
            onReact = { message, emoji -> telegram.toggleReaction(message, emoji) },
            loadReactions = { message, done -> telegram.availableReactions(message, done) },
            canReact = canReact,
            onPin = { message -> if (message.pinned) telegram.togglePin(message) else pinning = message },
            onSelect = { message -> if (selected.size < SelectionLimit && message.key !in selected) selected.add(message.key) },
            onDoubleClick = { message ->
                val action = if (message.isOutgoing) settings.doubleClickOwn.value else settings.doubleClickOther.value
                when (action) {
                    DoubleClickAction.Reply -> {
                        editing = null
                        replyTo = message
                    }
                    DoubleClickAction.Reaction -> if (canReact) telegram.toggleReaction(message, settings.doubleClickEmoji.value)
                    DoubleClickAction.Edit -> if (message.isOutgoing && message.editable) {
                        telegram.canEdit(message) { allowed ->
                            if (allowed) {
                                replyTo = null
                                editing = message
                            }
                        }
                    }
                    DoubleClickAction.Nothing -> Unit
                }
            },
            onQuoteClick = { id ->
                listState.layoutInfo.visibleItemsInfo.firstOrNull()?.let { item -> shown.getOrNull(item.index)?.id }?.let { from -> if (from != id) returnStack.add(from) }
                MessageSearch.jump = chat.id to id
            },
        )
    }
    LaunchedEffect(chat.id) { MessageSearch.lastChat = chat.id }
    LaunchedEffect(MessageSearch.jump, chat.id) {
        val (jumpChat, jumpId) = MessageSearch.jump ?: return@LaunchedEffect
        if (jumpChat != chat.id) return@LaunchedEffect
        MessageSearch.jump = null
        fun indexOf() = shown.indexOfFirst { it.id == jumpId || it.album.any { member -> member.id == jumpId } }
        try {
            if (indexOf() < 0) {
                jumping = true
                suspendCancellableCoroutine { continuation ->
                    telegram.jumpToMessage(chat.id, jumpId) { if (continuation.isActive) continuation.resume(Unit) }
                }
                withFrameNanos { }
            }
            val index = indexOf()
            if (index < 0) return@LaunchedEffect
            revealMessage(listState, index)
            highlight = jumpId to System.nanoTime()
        } finally {
            jumping = false
        }
    }
    forwarding?.let { message ->
        ForwardDialog(telegram, settings, onDismiss = { forwarding = null }) { target ->
            PendingForward.start(target, message.chatId, listOf(message))
            forwarding = null
            onOpenChat(target)
        }
    }
    pinning?.let { message ->
        val saved = telegram.isSavedMessages(chat.id)
        val private = chat.privateUserId != 0L && !saved
        var also by remember(message.key) { mutableStateOf(true) }
        val pin = {
            if (private) telegram.togglePin(message, notify = true, onlyForSelf = !also) else telegram.togglePin(message, notify = also)
            pinning = null
        }
        AlertDialog(
            onDismissRequest = { pinning = null },
            icon = { Icon(Icons.Outlined.PushPin, contentDescription = null) },
            title = { Text("Pin message") },
            text = {
                ConfirmOnEnter(pin) { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Would you like to pin this message?")
                    if (!saved) {
                        val label = when {
                            private -> "Also pin for ${telegram.chatTitle(chat)}"
                            chat.isChannel -> "Notify all subscribers"
                            else -> "Notify all members"
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable { also = !also },
                        ) {
                            Checkbox(checked = also, onCheckedChange = { also = it })
                            EmojiText(label, modifier = Modifier.padding(end = 12.dp))
                        }
                    }
                } }
            },
            confirmButton = { TextButton(onClick = pin) { Text("Pin") } },
            dismissButton = { TextButton(onClick = { pinning = null }) { Text("Cancel") } },
        )
    }
    if (forwardingSelected) {
        ForwardDialog(telegram, settings, onDismiss = { forwardingSelected = false }) { target ->
            PendingForward.start(target, chat.id, selectedMessages())
            forwardingSelected = false
            selected.clear()
            onOpenChat(target)
        }
    }
    if (deletingSelected) {
        val private = chat.privateUserId != 0L && !telegram.isSavedMessages(chat.id)
        DeleteMessageDialog(
            canRevoke = private || (selectedMessages().all { it.isOutgoing } && !telegram.isSavedMessages(chat.id)),
            revokeLabel = if (private) "Also delete for ${telegram.chatTitle(chat)}" else "Delete for everyone",
            onDismiss = { deletingSelected = false },
            onConfirm = { revoke ->
                telegram.deleteMessages(chat.id, selectedIds(), revoke)
                deletingSelected = false
                selected.clear()
            },
        )
    }
    if (shot) {
        ShotDialog(selectedMessages().reversed(), chat, telegram, settings, onDismiss = { shot = false })
    }
    PluginViewer.path?.let { path -> PluginDialog(path, telegram) { PluginViewer.path = null } }
    BackupViewer.path?.let { path -> BackupImportDialog(java.io.File(path), settings) { BackupViewer.path = null } }
    EmojiPreviewHost()
    ThemeImport.request?.let { request -> ThemeImportDialog(request, settings) { ThemeImport.request = null } }
    MarkdownViewer.path?.let { path -> MarkdownDialog(path) { MarkdownViewer.path = null } }
    deleting?.let { message ->
        val private = chat.privateUserId != 0L && !telegram.isSavedMessages(chat.id)
        DeleteMessageDialog(
            canRevoke = private || (message.isOutgoing && !telegram.isSavedMessages(chat.id)),
            revokeLabel = if (private) "Also delete for ${telegram.chatTitle(chat)}" else "Delete for everyone",
            onDismiss = { deleting = null },
            onConfirm = { revoke ->
                telegram.deleteMessages(chat.id, longArrayOf(message.id), revoke)
                if (editing?.id == message.id) editing = null
                if (replyTo?.id == message.id) replyTo = null
                deleting = null
            },
        )
    }

    val dropped = DroppedFiles.pending
    LaunchedEffect(chat.id, dropped) {
        if (dropped == null || dropped.chatId != chat.id) return@LaunchedEffect
        DroppedFiles.pending = null
        attach(dropped.files)
        asFiles = dropped.files.any { !Attachments.isMedia(it) }
    }
    FileDropArea(onDrop = { files, asDocuments ->
        if (!isReplies) {
            attach(files)
            asFiles = asDocuments || files.any { !Attachments.isMedia(it) }
        }
    }) {
    androidx.compose.runtime.CompositionLocalProvider(LocalProtectedContent provides chat.protectedContent) {
    Box(Modifier.fillMaxSize()) {
    Row(Modifier.fillMaxSize()) {
    if (forumSidebar && telegram.isForum(chat)) ForumSidebar(chat, telegram, Modifier.fillMaxHeight())
    Column(Modifier.weight(1f).fillMaxHeight()) {
        MiniPlayer(telegram)
        if (scheduledView) {
            ScheduledPane(chat, telegram, settings, Modifier.weight(1f).fillMaxWidth()) { scheduledView = false }
        } else {
        var headerWidth by remember { mutableStateOf(Int.MAX_VALUE) }
        val canCall = chat.privateUserId != 0L && com.pixelgram.desktop.calls.Calls.canCall(telegram, chat.privateUserId)
        val headerButtons = if (canCall) 4 else 2
        val headerNeeded = with(LocalDensity.current) {
            (HeaderTitleMin + HeaderButton * (headerButtons + 1) + HeaderAvatar + 12.dp * (headerButtons + 2) + 32.dp + if (onBack != null) HeaderButton + 12.dp else 0.dp).roundToPx()
        }
        val collapsed = headerWidth < headerNeeded
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { headerWidth = it.width }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AnimatedVisibility(
                visible = onBack != null,
                enter = expandHorizontally(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeIn(com.pixelgram.desktop.ui.components.Motion.effects()),
                exit = shrinkHorizontally(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(com.pixelgram.desktop.ui.components.Motion.fastEffects()),
            ) {
                IconButton(onClick = { onBack?.invoke() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .clickable { if (telegram.isSavedMessages(chat.id)) savedHub = true else profileChat = chat }
                    .padding(end = 8.dp),
            ) {
            ChatAvatar(chat, telegram, settings, size = 40.dp)
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SecretLock(chat, telegram, 18.dp)
                    EmojiText(
                        telegram.chatTitle(chat),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false).streamerBlur(),
                    )
                    if (!telegram.isSavedMessages(chat.id)) com.pixelgram.desktop.ui.components.ChatBadges(chat, telegram, 22.dp)
                }
                val topicName = if (telegram.isForum(chat)) telegram.selectedTopicName(chat.id) else null
                val status = telegram.activity(chat) ?: telegram.presence(chat)?.let { presence ->
                    if (topicName != null) presence.copy(label = topicName + " · " + presence.label) else presence
                }
                AnimatedContent(status, transitionSpec = { fadeIn(com.pixelgram.desktop.ui.components.Motion.effects()) togetherWith fadeOut(com.pixelgram.desktop.ui.components.Motion.fastEffects()) }) { text ->
                    if (text != null) {
                        EmojiText(
                            text.label,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (text.online) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            }
            AnimatedVisibility(
                visible = !collapsed,
                enter = expandHorizontally(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(com.pixelgram.desktop.ui.components.Motion.effects()),
                exit = shrinkHorizontally(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(com.pixelgram.desktop.ui.components.Motion.fastEffects()),
            ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (canCall) {
                IconButton(onClick = { com.pixelgram.desktop.calls.Calls.start(telegram, chat.privateUserId, video = false) }) {
                    Icon(Icons.Filled.Call, contentDescription = "Call")
                }
                IconButton(onClick = { com.pixelgram.desktop.calls.Calls.start(telegram, chat.privateUserId, video = true) }) {
                    Icon(Icons.Filled.Videocam, contentDescription = "Video call")
                }
            }
            IconButton(onClick = { MessageSearch.start(chat.id) }) {
                Icon(Icons.Filled.Search, contentDescription = "Search in chat")
            }
            IconToggleButton(
                checked = SidePanel.showing(SideContent.Profile),
                onCheckedChange = { SidePanel.toggle(SideContent.Profile) },
            ) {
                Icon(Icons.Outlined.SideSheet, contentDescription = "Profile panel")
            }
            }
            }
            Box {
                var headerMenu by remember(chat.id) { mutableStateOf<DpOffset?>(null) }
                IconButton(onClick = { headerMenu = DpOffset(0.dp, 0.dp) }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Chat menu")
                }
                ChatActions(
                    chat,
                    telegram,
                    settings,
                    headerMenu,
                    onDismiss = { headerMenu = null },
                    onOpenChat = onOpenChat,
                    onSearch = { MessageSearch.start(chat.id) },
                    overflow = if (!collapsed) emptyList() else buildList {
                        if (canCall) {
                            add(com.pixelgram.desktop.ui.components.MenuEntry(Icons.Filled.Call, "Call") { com.pixelgram.desktop.calls.Calls.start(telegram, chat.privateUserId, video = false) })
                            add(com.pixelgram.desktop.ui.components.MenuEntry(Icons.Filled.Videocam, "Video call") { com.pixelgram.desktop.calls.Calls.start(telegram, chat.privateUserId, video = true) })
                        }
                        add(com.pixelgram.desktop.ui.components.MenuEntry(Icons.Filled.Search, "Search in chat") { MessageSearch.start(chat.id) })
                        add(com.pixelgram.desktop.ui.components.MenuEntry(Icons.Outlined.SideSheet, if (SidePanel.showing(SideContent.Profile)) "Hide profile panel" else "Profile panel") { SidePanel.toggle(SideContent.Profile) })
                    },
                    onToBeginning = {
                        jumping = true
                        telegram.jumpToStart(chat.id) {
                            scope.launch {
                                try {
                                    withFrameNanos { }
                                    if (shown.isNotEmpty()) listState.scrollToItem(shown.lastIndex)
                                    withFrameNanos { }
                                } finally {
                                    jumping = false
                                }
                            }
                        }
                    },
                )
            }
        }
        VideoChatBar(chat, telegram, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp))
        JoinRequestsBar(chat, telegram, settings, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp))
        val pins = telegram.pinnedMessages[chat.id].orEmpty()
        AnimatedVisibility(
            visible = pins.isNotEmpty(),
            enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(com.pixelgram.desktop.ui.components.Motion.effects()),
            exit = shrinkVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeOut(com.pixelgram.desktop.ui.components.Motion.fastEffects()),
        ) {
            val index = pinIndex.coerceIn(0, (pins.size - 1).coerceAtLeast(0))
            PinnedBar(
                pins,
                index,
                onClick = {
                    pins.getOrNull(index)?.let { actions.onQuoteClick(it.id) }
                    pinIndex = if (pins.isEmpty()) 0 else (index + 1) % pins.size
                },
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            )
        }
        val lastPress = remember(chat.id) { longArrayOf(0L) }
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .onGloballyPositioned { listOrigin = it.positionInWindow() }
                .pointerInput(chat.id) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
                        if (!currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture
                        val pressedAt = down.uptimeMillis
                        lastPress[0] = pressedAt
                        var moved = false
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Final)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if ((change.position - down.position).getDistance() > viewConfiguration.touchSlop) moved = true
                            if (!change.pressed) break
                        }
                        if (moved || selectingState.value) return@awaitEachGesture
                        scope.launch {
                            delay(FocusAfterClickMs)
                            if (lastPress[0] == pressedAt) ComposerFocus.request = chat.id to System.nanoTime()
                        }
                    }
                }
                .pointerInput(Unit) {
                    val keyAt = { position: androidx.compose.ui.geometry.Offset ->
                        val point = position + listOrigin
                        shown.firstOrNull { message -> !message.service && itemBounds[message.key]?.let { point.y >= it.top && point.y < it.bottom } == true }?.key
                    }
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        if (!currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture
                        val start = keyAt(down.position) ?: return@awaitEachGesture
                        val wasSelecting = selectingState.value
                        if (wasSelecting) down.consume()
                        val base = selected.toList()
                        val wasSelected = start in base
                        var moved = false
                        var pointer = down.position
                        var edgeJob: kotlinx.coroutines.Job? = null
                        val verticalPull = {
                            val delta = pointer - down.position
                            kotlin.math.abs(delta.y) >= SelectPullDp.toPx() && kotlin.math.abs(delta.y) > kotlin.math.abs(delta.x) * SelectPullRatio
                        }
                        val extend = extend@{
                            val current = keyAt(pointer) ?: return@extend
                            if (current == start && !moved && !verticalPull()) return@extend
                            moved = true
                            val from = shown.indexOfFirst { it.key == start }
                            val to = shown.indexOfFirst { it.key == current }
                            if (from < 0 || to < 0) return@extend
                            val range = shown.subList(minOf(from, to), maxOf(from, to) + 1).filter { !it.service }.map { it.key }
                            selected.clear()
                            selected.addAll((base + range).distinct().take(SelectionLimit))
                        }
                        try {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull() ?: break
                                if (!change.pressed) {
                                    if (wasSelecting || moved) change.consume()
                                    break
                                }
                                pointer = change.position
                                if (!moved && (pointer - down.position).getDistance() < viewConfiguration.touchSlop) continue
                                if (!wasSelecting && !moved) {
                                    val current = keyAt(pointer)
                                    if (current == null || current == start && !verticalPull()) continue
                                }
                                change.consume()
                                extend()
                                if (edgeJob == null && moved) {
                                    edgeJob = selectScope.launch {
                                        while (true) {
                                            withFrameNanos { }
                                            val y = pointer.y
                                            val speed = when {
                                                y < SelectEdgePx -> (SelectEdgePx - y) / SelectEdgePx
                                                y > size.height - SelectEdgePx -> -(y - (size.height - SelectEdgePx)) / SelectEdgePx
                                                else -> 0f
                                            }.coerceIn(-1f, 1f)
                                            if (speed != 0f) {
                                                listState.dispatchRawDelta(speed * SelectScrollPxPerFrame)
                                                extend()
                                            }
                                        }
                                    }
                                }
                            }
                        } finally {
                            edgeJob?.cancel()
                        }
                        if (wasSelecting && !moved) {
                            if (wasSelected) {
                                selected.remove(start)
                            } else if (selected.size < SelectionLimit) {
                                selected.add(start)
                            }
                        }
                    }
                },
        ) {
            ChatWallpaper(chat, telegram, settings, com.pixelgram.desktop.ui.theme.isDarkTheme(settings))
            BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = when (settings.messageSides.value) {
                com.pixelgram.desktop.core.MessageSides.OneSide -> true
                com.pixelgram.desktop.core.MessageSides.BothSides -> false
                com.pixelgram.desktop.core.MessageSides.Auto -> maxWidth >= WideChatWidth
            }
            val wideAnim = remember { androidx.compose.animation.core.Animatable(if (wide) 1f else 0f) }
            val wideSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
            LaunchedEffect(wide) { wideAnim.animateTo(if (wide) 1f else 0f, wideSpec) }
            val wideProgress = remember(wideAnim) { { wideAnim.value } }
            val entrance = remember(chat.id) { Animatable(if (PowerSaving.messageAnimations) 0f else 1f) }
            LaunchedEffect(chat.id, PowerSaving.messageAnimations) {
                if (PowerSaving.messageAnimations) {
                    entrance.snapTo(0f)
                    entrance.animateTo(1f, tween(MessageEntranceMs, easing = androidx.compose.animation.core.FastOutSlowInEasing))
                } else {
                    entrance.snapTo(1f)
                }
            }
            androidx.compose.runtime.CompositionLocalProvider(LocalWideChat provides wide, LocalWideProgress provides wideProgress) {
            LazyColumn(
                state = listState,
                reverseLayout = true,
                modifier = Modifier.fillMaxSize().then(with(com.pixelgram.desktop.ui.components.SmoothWheelScope) { Modifier.glide(listState, reverse = true) }).then(Modifier.listScrollbar(listState, reverse = true)),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(GroupInnerGap, Alignment.Bottom),
            ) {
                if (shown.isEmpty()) item(key = TypingKey) { TypingBubble(chat, telegram) }
                itemsIndexed(shown, key = { _, message -> message.key }, contentType = { _, message -> messageContentType(message) }) { index, message ->
                    val newDay = index == shown.lastIndex || !sameDay(message.date, shown[index + 1].date)
                    val firstInRun = groupStarts.getOrElse(index) { true }
                    val typingJoins = index == 0 && (chat.isGroup || wide) && typingSameSender(chat, telegram, message, settings)
                    val lastInRun = !typingJoins && (index == 0 || groupStarts.getOrElse(index - 1) { true })
                    val rise = remember { Animatable(if (PowerSaving.messageAnimations && message.fresh && slidIn.add(message.key)) 1f else 0f) }
                    if (rise.value != 0f || rise.isRunning) LaunchedEffect(Unit) { rise.animateTo(0f, slide) }
                    val flash = remember { Animatable(0f) }
                    val flashed = highlight?.takeIf { it.first == message.id }
                    if (flashed != null) {
                        LaunchedEffect(flashed) {
                            flash.snapTo(0f)
                            flash.animateTo(1f, tween(PulseInMs, easing = androidx.compose.animation.core.FastOutSlowInEasing))
                            kotlinx.coroutines.delay(PulseHoldMs)
                            flash.animateTo(0f, tween(PulseOutMs, easing = androidx.compose.animation.core.LinearOutSlowInEasing))
                        }
                    }
                    val itemModifier = Modifier
                        .padding(top = if (firstInRun && !newDay) GroupOuterGap else 0.dp)
                        .graphicsLayer { translationY = rise.value * size.height }
                    val source = message.replySource?.takeIf { isReplies && message.crossReplyId != 0L }
                    val sourceGone = if (source == null) false else {
                        telegram.replyPreview(source.chatId, source.messageId)
                        telegram.replyDeleted(source.chatId, source.messageId)
                    }
                    val deletedBody = if (!sourceGone) null else {
                        val label = com.pixelgram.desktop.core.tr("Message was deleted")
                        val italic = TdApi.TextEntity(0, label.length, TdApi.TextEntityTypeItalic())
                        message.copy(
                            text = label,
                            entities = listOf(italic),
                            content = TdApi.MessageText(TdApi.FormattedText(label, arrayOf(italic)), null, null),
                            photo = null,
                            fullPhoto = null,
                            captionAbove = false,
                            album = emptyList(),
                            albumId = 0,
                        )
                    }
                    val bubbleMessage = when {
                        deletedBody != null -> deletedBody
                        chat.isChannel && message.isOutgoing -> message.copy(isOutgoing = false)
                        else -> message
                    }
                    val quote: (@Composable () -> Unit)? = when {
                        isReplies && message.crossReplyId != 0L -> {
                            {
                                RepliesQuote(telegram, message) { openSourceMessage(message.crossReplyChatId, message.crossReplyId) }
                            }
                        }
                        message.replyToId != 0L -> {
                        {
                            val replied = telegram.replyPreview(chat.id, message.replyToId)
                            val gone = replied == null && telegram.replyDeleted(chat.id, message.replyToId)
                            ReplyQuote(
                                name = when {
                                    gone -> "Deleted message"
                                    replied == null -> "Message"
                                    replied.isOutgoing -> telegram.senderName(replied).ifBlank { com.pixelgram.desktop.core.tr("You") }
                                    else -> telegram.senderName(replied)
                                },
                                text = if (gone) "" else replied?.text?.takeIf { it.isNotEmpty() } ?: if (replied?.photo != null) "Photo" else replied?.let { contentText(it.content) }?.ifBlank { null } ?: "…",
                                onClick = { actions.onQuoteClick(message.replyToId) },
                                replied = replied,
                                telegram = telegram,
                            )
                        }
                        }
                        else -> null
                    }
                    androidx.compose.runtime.CompositionLocalProvider(LocalBubblePulse provides { flash.value }, LocalBubbleGroup provides BubbleGroup(top = firstInRun || newDay, bottom = lastInRun || (index > 0 && !sameDay(message.date, shown[index - 1].date)))) {
                    Column(
                        Modifier.graphicsLayer {
                            alpha = entrance.value
                            translationX = (if (message.isOutgoing && !wide) 1f else -1f) * MessageEntranceShift.toPx() * (1f - entrance.value)
                        }.then(
                            if (PowerSaving.messageAnimations) {
                                Modifier.animateItem(fadeInSpec = if (message.fresh || jumping) null else fade, placementSpec = if (listState.isScrollInProgress || jumping) null else placement, fadeOutSpec = if (jumping) null else fade)
                            } else {
                                Modifier
                            },
                        ),
                    ) {
                        if (newDay) DateDivider(message.date) { calendarAt = message.date }
                        if (index == unreadPillAt) UnreadDivider()
                        if (message.service) {
                            val pin = message.content as? TdApi.MessagePinMessage
                            if (pin != null) {
                                val target = telegram.replyPreview(chat.id, pin.messageId)
                                val who = if (message.isOutgoing) com.pixelgram.desktop.core.tr("You") else telegram.senderName(message)
                                val what = target?.let { "\"${pinPreview(it)}\"" } ?: "a message"
                                MessageBubble(
                                    message = message.copy(text = "$who pinned $what"),
                                    senderName = null,
                                    settings = settings,
                                    modifier = itemModifier
                                        .pointerHoverIcon(PointerIcon.Hand)
                                        .clickable { actions.onQuoteClick(pin.messageId) },
                                )
                            } else {
                                MessageBubble(message = message, senderName = null, settings = settings, modifier = itemModifier)
                            }
                        } else {
                            val isSelected = message.key in selected
                            val selectTint = MaterialTheme.colorScheme.primary
                            val flashTint = MaterialTheme.colorScheme.secondaryContainer
                            val highlight by animateFloatAsState(if (isSelected) SelectedAlpha else 0f, MaterialTheme.motionScheme.defaultEffectsSpec())
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .onGloballyPositioned { itemBounds[message.key] = it.boundsInWindow() }
                                    .drawBehind {
                                        val corner = CornerRadius(HighlightRadius.toPx())
                                        if (highlight > 0f) drawRoundRect(selectTint.copy(alpha = highlight), cornerRadius = corner)
                                        val glow = flash.value
                                        if (glow > 0f) drawRoundRect(flashTint.copy(alpha = HighlightAlpha * glow), cornerRadius = corner)
                                    },
                            ) {
                            AnimatedVisibility(
                                visible = selecting,
                                enter = expandHorizontally(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeIn(com.pixelgram.desktop.ui.components.Motion.effects()),
                                exit = shrinkHorizontally(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(com.pixelgram.desktop.ui.components.Motion.fastEffects()),
                            ) {
                                val pop by animateFloatAsState(if (isSelected) 1f else 0.85f, MaterialTheme.motionScheme.fastSpatialSpec())
