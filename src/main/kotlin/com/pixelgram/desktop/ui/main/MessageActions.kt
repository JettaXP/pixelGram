package com.pixelgram.desktop.ui.main

import com.pixelgram.desktop.ui.components.streamerBlur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.wrapContentHeight

import com.pixelgram.desktop.ui.components.ConfirmOnEnter
import com.pixelgram.desktop.ui.theme.outgoingAccent

import com.pixelgram.desktop.ui.icons.outlined.Refresh
import com.pixelgram.desktop.ui.icons.outlined.Close
import com.pixelgram.desktop.ui.icons.outlined.Gif
import com.pixelgram.desktop.ui.icons.outlined.FolderOpen
import androidx.compose.foundation.layout.ColumnScope
import com.pixelgram.desktop.ui.components.GroupedMenu
import com.pixelgram.desktop.ui.components.MenuEntry
import com.pixelgram.desktop.ui.components.MenuGroups
import com.pixelgram.desktop.ui.icons.outlined.Lock
import com.pixelgram.desktop.ui.icons.outlined.PushPin
import com.pixelgram.desktop.ui.icons.outlined.AddReaction
import com.pixelgram.desktop.ui.icons.outlined.Block
import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.core.SwipeAction
import com.pixelgram.desktop.ui.theme.LocalAppSettings
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.foundation.layout.absoluteOffset
import com.pixelgram.desktop.ui.icons.outlined.Link
import com.pixelgram.desktop.ui.icons.outlined.DataObject
import com.pixelgram.desktop.ui.icons.outlined.CheckCircle
import androidx.compose.ui.graphics.vector.ImageVector
import com.pixelgram.desktop.ui.components.HoverTarget
import it.tdlight.jni.TdApi
import androidx.compose.ui.input.pointer.areAnyPressed
import kotlin.math.ln
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import com.pixelgram.desktop.telegram.Telegram
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.geometry.Offset
import com.pixelgram.desktop.ui.icons.automirrored.outlined.Forward
import com.pixelgram.desktop.ui.icons.outlined.Image
import com.pixelgram.desktop.ui.icons.outlined.Download
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.pixelgram.desktop.ui.icons.Icons
import com.pixelgram.desktop.ui.icons.outlined.Flag
import com.pixelgram.desktop.ui.icons.outlined.Translate
import com.pixelgram.desktop.ui.icons.automirrored.outlined.Reply
import com.pixelgram.desktop.ui.icons.outlined.ContentCopy
import com.pixelgram.desktop.ui.icons.outlined.Delete
import com.pixelgram.desktop.ui.icons.outlined.Edit
import com.pixelgram.desktop.ui.components.expressive.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.pixelgram.desktop.ui.components.Text
import com.pixelgram.desktop.ui.components.expressive.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.pixelgram.desktop.telegram.UiMessage
import com.pixelgram.desktop.ui.theme.EmojiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import kotlin.math.abs
import kotlin.math.roundToInt

private const val DoubleClickMs = 350L

class MessageActions(
    val onReply: (UiMessage) -> Unit,
    val onEdit: (UiMessage) -> Unit,
    val onDelete: (UiMessage) -> Unit,
    val onQuoteClick: (Long) -> Unit,
    val onCopyPhoto: (UiMessage) -> Unit,
    val onForward: (UiMessage) -> Unit,
    val onReact: (UiMessage, String) -> Unit,
    val loadReactions: (UiMessage, (List<String>) -> Unit) -> Unit,
    val onDoubleClick: (UiMessage) -> Unit = {},
    val canReact: Boolean = true,
    val onPin: ((UiMessage) -> Unit)? = null,
    val onSelect: ((UiMessage) -> Unit)? = null,
    val filePath: (UiMessage) -> String? = { null },
    val onSaveGif: ((UiMessage) -> Unit)? = null,
    val onSaveVoice: ((UiMessage) -> Unit)? = null,
    val canEdit: (UiMessage, (Boolean) -> Unit) -> Unit = { message, done -> done(message.editable) },
    val properties: ((UiMessage, (TdApi.MessageProperties?) -> Unit) -> Unit)? = null,
    val protectedContent: Boolean = false,
    val onTranslate: ((UiMessage) -> Unit)? = null,
    val onReport: ((UiMessage) -> Unit)? = null,
    val onResend: ((UiMessage) -> Unit)? = null,
    val onCancelSending: ((UiMessage) -> Unit)? = null,
    val onQuote: ((UiMessage) -> Unit)? = null,
    val quoteLengthMax: Int = 1024,
)

private class MenuTarget(val at: DpOffset, val link: String?, val button: TdApi.InlineKeyboardButton?)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MessageGestures(
    message: UiMessage,
    actions: MessageActions,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val shift = remember { Animatable(0f) }
    val threshold = with(LocalDensity.current) { SwipeThreshold.toPx() }
    val step = with(LocalDensity.current) { ScrollUnit.toPx() * SwipeSlow }
    var settle by remember { mutableStateOf<Job?>(null) }
    val selection = remember(message.key, message.text) { MessageTextSelection() }
    var selectedText by remember(message.key, message.text) { mutableStateOf<TdApi.InputTextQuote?>(null) }
    var menuAt by remember { mutableStateOf<MenuTarget?>(null) }
    var menuShown by remember { mutableStateOf(false) }
    var lastPress by remember { mutableStateOf(0L to Offset.Zero) }
    val density = LocalDensity.current
    val slop = LocalViewConfiguration.current.touchSlop
    val reach = remember { Animatable(0f) }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val swipe = remember { ReplySwipe() }
    val drag = remember { MouseSwipe() }
    val settings = LocalAppSettings.current
    val current by rememberUpdatedState(message)
    val guarded by rememberUpdatedState(actions.protectedContent || LocalProtectedContent.current)
    var revealed by remember { mutableStateOf(SwipeAction.Reply) }
    var properties by remember(message.key) { mutableStateOf<TdApi.MessageProperties?>(null) }
    val springBack = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val loadProperties = { actions.properties?.invoke(current) { properties = it } }
    val actionFor = { left: Boolean ->
        val chosen = if (left) settings?.swipeLeft?.value ?: SwipeAction.Reply else settings?.swipeRight?.value ?: SwipeAction.Off
        chosen.takeIf { swipeAllowed(it, current, actions, guarded, properties) } ?: SwipeAction.Off
    }
    val show = { pull: Float ->
        val action = actionFor(pull > 0f)
        if (action != SwipeAction.Off) revealed = action
        val ratio = if (action == SwipeAction.Off) 0f else abs(pull) / threshold
        val over = (ratio - 1f).coerceAtLeast(0f) * threshold
        val pixels = minOf(ratio, 1f) * threshold + with(density) { dampedOverswipe(over.toDp().value).dp.toPx() }
        scope.launch { shift.snapTo(if (pull > 0f) -pixels else pixels) }
        if (!swipe.reached && ratio >= 1f) {
            swipe.reached = true
            com.pixelgram.desktop.core.MacMenus.swipeFeedback()
            scope.launch {
                reach.snapTo(0f)
                reach.animateTo(1f, tween(ReachBounceMs))
            }
        } else if (swipe.reached && ratio < ResetReachedOn) {
            swipe.reached = false
        }
    }
    val finish = { pull: Float, horizontal: Boolean ->
        if (horizontal && abs(pull) >= threshold) performSwipe(actionFor(pull > 0f), current, actions, settings)
        swipe.reset()
        scope.launch { shift.animateTo(0f, springBack) }
    }
    Box(
        modifier
            .fillMaxWidth()
            .pointerInput(message.key, selection) {
                awaitPointerEventScope {
                    var lastMove = 0L
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull() ?: continue
                        if (event.type == PointerEventType.Move || event.type == PointerEventType.Enter) lastMove = change.uptimeMillis
                        val pressAt = drag.pressAt
                        if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                            change.consume()
                            AlbumHover.picked = AlbumHover.part
                            selectedText = selection.quote(current)
                            settle?.cancel()
                            if (swipe.active) finish(swipe.pull, false)
                            drag.start(
                                change.position,
                                MenuTarget(
                                    with(density) { DpOffset(change.position.x.toDp(), change.position.y.toDp()) },
                                    HoverTarget.link,
                                    HoverTarget.button?.takeIf { HoverTarget.buttonSeenAt >= lastMove },
                                ),
                            )
                            loadProperties()
                        } else if (pressAt != null && event.type == PointerEventType.Move) {
                            val delta = change.position - pressAt
                            if (!drag.dragging && !drag.vertical) {
                                if (abs(delta.x) > slop && abs(delta.x) > abs(delta.y)) drag.dragging = true
                                else if (abs(delta.y) > slop) drag.vertical = true
                            }
                            if (drag.dragging) {
                                change.consume()
                                drag.pull = -delta.x
                                show(drag.pull)
                            }
                        } else if (pressAt != null && event.type == PointerEventType.Release && !event.buttons.isSecondaryPressed) {
                            change.consume()
                            if (drag.dragging) {
                                finish(drag.pull, true)
                            } else {
                                menuShown = true
                                menuAt = drag.target
                            }
                            drag.reset()
                        } else if (event.type == PointerEventType.Press && event.buttons.isPrimaryPressed) {
                            val (time, at) = lastPress
                            val now = change.uptimeMillis
                            if (now - time < DoubleClickMs && (change.position - at).getDistance() < slop) {
                                lastPress = 0L to Offset.Zero
                                if (!HoverTarget.text) actions.onDoubleClick(message)
                            } else {
                                lastPress = now to change.position
                            }
                        } else if (event.type == PointerEventType.Move && swipe.horizontal) {
                            if (abs(change.position.y - swipe.startY) > slop) {
                                settle?.cancel()
                                finish(swipe.pull, false)
                            }
                        } else if (event.type == PointerEventType.Scroll) {
                            val delta = change.scrollDelta
                            if (event.buttons.areAnyPressed || change.isConsumed) continue
                            if (!swipe.active) {
                                swipe.active = true
                                swipe.startY = change.position.y
                                loadProperties()
                            }
                            swipe.add(delta.x * step * (if (rtl) -1 else 1), delta.y * step)
                            if (swipe.horizontal && actionFor(swipe.pull > 0f) != SwipeAction.Off) {
                                change.consume()
                                show(swipe.pull)
                            }
                            settle?.cancel()
                            settle = scope.launch {
                                delay(SettleMs)
                                finish(swipe.pull, swipe.horizontal)
                            }
                        }
                    }
                }
            },
    ) {
        val progress = (abs(shift.value) / threshold).coerceIn(0f, 1f)
        Box(Modifier.matchParentSize()) {
        Box(
            Modifier
                .align(if (shift.value <= 0f) AbsoluteAlignment.CenterRight else AbsoluteAlignment.CenterLeft)
                .wrapContentHeight(unbounded = true)
                .padding(horizontal = 8.dp)
                .size(40.dp)
                .graphicsLayer {
                    val bounce = reach.value.let { value -> if (value > BouncePart) BouncePart * 2 - value else value }.coerceIn(0f, 1f)
                    alpha = (progress * 2).coerceAtMost(1f)
                    scaleX = 0.6f + progress * 0.4f + bounce * BounceScale
                    scaleY = 0.6f + progress * 0.4f + bounce * BounceScale
                },
            contentAlignment = Alignment.Center,
        ) {
            CircularWavyProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxSize(),
            )
            Icon(
                revealed.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
        }
        Box(Modifier.absoluteOffset { IntOffset(shift.value.roundToInt(), 0) }) {
            androidx.compose.runtime.CompositionLocalProvider(LocalMessageSelection provides selection, content = content)
        }
        menuAt?.let { target ->
            Box(Modifier.offset(target.at.x, target.at.y)) {
                MessageMenu(message, actions, target.link, target.button, menuShown, selectedText, onDismiss = { menuShown = false })
            }
        }
    }
}

val SwipeAction.icon: ImageVector
    get() = when (this) {
        SwipeAction.Reply -> Icons.AutoMirrored.Outlined.Reply
        SwipeAction.React -> Icons.Outlined.AddReaction
        SwipeAction.Pin -> Icons.Outlined.PushPin
        SwipeAction.Forward -> Icons.AutoMirrored.Outlined.Forward
        SwipeAction.Copy -> Icons.Outlined.ContentCopy
        SwipeAction.Select -> Icons.Outlined.CheckCircle
        SwipeAction.Off -> Icons.Outlined.Block
    }

private fun copyable(message: UiMessage): String? =
    message.text.ifEmpty { (message.content as? TdApi.MessageAnimatedEmoji)?.emoji.orEmpty() }.ifEmpty { null }

private fun swipeAllowed(
    action: SwipeAction,
    message: UiMessage,
    actions: MessageActions,
    guarded: Boolean,
    known: TdApi.MessageProperties?,
): Boolean = when (action) {
    SwipeAction.Off -> false
    SwipeAction.Reply -> true
    SwipeAction.React -> !message.service && actions.canReact
    SwipeAction.Pin -> actions.onPin != null && !message.service && (actions.properties == null || known?.canBePinned == true)
    SwipeAction.Forward -> !message.service && !guarded && known?.canBeForwarded != false
    SwipeAction.Copy -> !guarded && known?.canBeSaved != false && (copyable(message) != null || message.photo != null)
    SwipeAction.Select -> actions.onSelect != null && !message.service
}

private fun performSwipe(action: SwipeAction, message: UiMessage, actions: MessageActions, settings: AppSettings?) {
    when (action) {
        SwipeAction.Reply -> actions.onReply(message)
        SwipeAction.React -> actions.onReact(message, settings?.doubleClickEmoji?.value ?: QuickReaction)
        SwipeAction.Pin -> actions.onPin?.invoke(message)
        SwipeAction.Forward -> actions.onForward(message)
        SwipeAction.Copy -> copyable(message)?.let { text ->
            Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null)
        } ?: actions.onCopyPhoto(message)
        SwipeAction.Select -> actions.onSelect?.invoke(message)
        SwipeAction.Off -> Unit
    }
}

private const val QuickReaction = "❤"

@Composable
private fun MessageMenu(
    message: UiMessage,
    actions: MessageActions,
    link: String?,
    button: TdApi.InlineKeyboardButton?,
    expanded: Boolean,
    selectedText: TdApi.InputTextQuote?,
    onDismiss: () -> Unit,
) {
    val act = { action: () -> Unit -> { onDismiss(); action() } }
    val copy = { value: String -> Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(value), null) }
    val buttonUrl = (button?.type as? TdApi.InlineKeyboardButtonTypeUrl)?.url
        ?: (button?.type as? TdApi.InlineKeyboardButtonTypeLoginUrl)?.url
    val copyLink = link ?: buttonUrl
    var canEdit by remember(message.key) { mutableStateOf(false) }
    var properties by remember(message.key) { mutableStateOf<TdApi.MessageProperties?>(null) }
    androidx.compose.runtime.LaunchedEffect(message.key) {
        if (message.isOutgoing && message.editable) actions.canEdit(message) { canEdit = it }
        actions.properties?.invoke(message) { properties = it }
    }
    val known = properties
    val checked = actions.properties != null
    val canSave = known?.canBeSaved ?: !actions.protectedContent
    val canForward = known?.canBeForwarded ?: !actions.protectedContent
    val canPin = if (checked) known?.canBePinned == true else true
    val canDelete = if (checked) known != null && (known.canBeDeletedOnlyForSelf || known.canBeDeletedForAllUsers) else true
    val pending = message.failed || message.sending
    val retry = buildList {
        if (message.failed) actions.onResend?.let { resend -> add(MenuEntry(Icons.Outlined.Refresh, "Retry sending", onClick = act { resend(message) })) }
        if (pending) actions.onCancelSending?.let { cancel ->
            add(MenuEntry(Icons.Outlined.Close, "Cancel sending", color = MaterialTheme.colorScheme.error, onClick = act { cancel(message) }))
        }
    }
    val reply = if (pending) emptyList() else buildList {
        if (selectedText != null && canSave && !actions.protectedContent && (!checked || known != null)) {
            add(MenuEntry(Icons.Outlined.ContentCopy, "Copy", onClick = act { copy(selectedText.text.text) }))
            actions.onQuote?.let { quote ->
                add(MenuEntry(Icons.AutoMirrored.Outlined.Reply, "Quote", enabled = (!checked || known?.canBeReplied == true) && selectedText.text.text.length <= actions.quoteLengthMax, onClick = act {
                    val source = message.album.firstOrNull { it.text == message.text } ?: message
                    quote(source.copy(selectedQuote = selectedText))
                }))
            }
        }
        add(MenuEntry(Icons.AutoMirrored.Outlined.Reply, "Reply", onClick = act { actions.onReply(message) }))
        add(MenuEntry(Icons.AutoMirrored.Outlined.Forward, "Forward", enabled = canForward, onClick = act { actions.onForward(message) }))
        if (canEdit) add(MenuEntry(Icons.Outlined.Edit, "Edit", onClick = act { actions.onEdit(message) }))
        actions.onPin?.takeIf { !message.service && canPin }?.let { pin ->
            add(MenuEntry(Icons.Outlined.PushPin, if (message.pinned) "Unpin" else "Pin", onClick = act { pin(message) }))
        }
        val poll = (message.content as? TdApi.MessagePoll)?.poll
        if (poll != null && !poll.isClosed && (known?.canBeEdited ?: message.isOutgoing)) {
            Links.active?.invoke()?.let { owner -> add(MenuEntry(Icons.Outlined.Lock, "Stop poll", onClick = act { owner.stopPoll(message) })) }
        }
    }
    val copies = buildList {
        if (message.text.isNotEmpty()) add(MenuEntry(Icons.Outlined.ContentCopy, "Copy text", enabled = canSave, onClick = act { copy(message.text) }))
        actions.onTranslate?.takeIf { message.text.isNotBlank() }?.let { translate ->
            add(MenuEntry(Icons.Outlined.Translate, "Translate", onClick = act { translate(message) }))
        }
        (message.content as? TdApi.MessageAnimatedEmoji)?.emoji?.takeIf { message.text.isEmpty() }?.let { emoji ->
            add(MenuEntry(Icons.Outlined.ContentCopy, "Copy emoji", onClick = act { copy(emoji) }))
        }
        val saveVoice = actions.onSaveVoice
        if (saveVoice != null && !pending && message.content is TdApi.MessageVoiceNote) {
            add(MenuEntry(Icons.Outlined.Download, "Save as…", enabled = known?.canBeSaved == true, onClick = act { saveVoice(message) }))
        }
        actions.filePath(message)?.let { path ->
            add(MenuEntry(Icons.Outlined.FolderOpen, "Show in folder", enabled = canSave, onClick = act { showInFolder(path) }))
            add(MenuEntry(Icons.Outlined.Link, "Copy file path", enabled = canSave, onClick = act { copy(path) }))
        }
        if (message.photo != null) add(MenuEntry(Icons.Outlined.Image, "Copy photo", enabled = canSave, onClick = act { actions.onCopyPhoto(message) }))
        val saveGif = actions.onSaveGif
        if (saveGif != null && message.content is TdApi.MessageAnimation) {
            add(MenuEntry(Icons.Outlined.Gif, "Save to GIFs", enabled = canSave, onClick = act { saveGif(message) }))
        }
        if (copyLink != null) add(MenuEntry(Icons.Outlined.Link, "Copy Link", onClick = act { copy(copyLink) }))
        (button?.type as? TdApi.InlineKeyboardButtonTypeCallback)?.let { callback ->
            add(MenuEntry(Icons.Outlined.DataObject, "Copy Callback Data", onClick = act { copy(String(callback.data, Charsets.UTF_8)) }))
        }
    }
    val manage = buildList {
        actions.onSelect?.takeIf { !message.service }?.let { select ->
            add(MenuEntry(Icons.Outlined.CheckCircle, "Select", onClick = act { select(message) }))
        }
        actions.onReport?.takeIf { !message.isOutgoing && !message.service }?.let { report ->
            add(MenuEntry(Icons.Outlined.Flag, "Report", onClick = act { report(message) }))
        }
        if (canDelete && !pending) add(MenuEntry(Icons.Outlined.Delete, "Delete", color = MaterialTheme.colorScheme.error, onClick = act { actions.onDelete(message) }))
    }
    GroupedMenu(expanded = expanded, onDismiss = onDismiss) {
        var reactHover by remember { mutableStateOf(false) }
        var reactExpanded by remember { mutableStateOf(false) }
        val menuWidth by androidx.compose.animation.core.animateDpAsState(
            if (reactHover || reactExpanded) ReactionMenuWidth else 240.dp,
            MaterialTheme.motionScheme.defaultSpatialSpec(),
        )
        val reactions: (@Composable ColumnScope.() -> Unit)? = if (!message.service && actions.canReact) {
            {
                var available by remember(message.key) { mutableStateOf(emptyList<String>()) }
                androidx.compose.runtime.LaunchedEffect(message.key) { actions.loadReactions(message) { available = it } }
                val scope = androidx.compose.runtime.rememberCoroutineScope()
                ReactionPicker(available, menuWidth - 4.dp, showMore = reactHover, onHover = { reactHover = it }, onExpanded = { reactExpanded = it }) { emoji ->
                    scope.launch {
                        onDismiss()
                        actions.onReact(message, emoji)
                    }
                }
            }
        } else null
        val client = Links.active?.invoke()
        val packIds = remember(message.key, message.text, message.entities) {
            com.pixelgram.desktop.core.LocalPremiumEmoji.incoming(message.text, message.entities.toTypedArray())
                .mapNotNull { (it.type as? TdApi.TextEntityTypeCustomEmoji)?.customEmojiId }
                .distinct()
        }.mapNotNull { id -> client?.customEmoji(id)?.setId?.takeIf { it != 0L } }.distinct()
        val packs: (@Composable ColumnScope.() -> Unit)? = if (client != null && packIds.isNotEmpty()) {
            {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        if (packIds.size == 1) "This message contains emoji from this pack:" else "This message contains emoji from these packs:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    packIds.forEach { setId ->
                        Text(
                            client.stickerSetTitle(setId) ?: "…",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable {
                                onDismiss()
                                StickerPack.current = StickerPackRequest(client, message.chatId, setId)
                            }.padding(vertical = 4.dp),
                        )
                    }
                }
            }
        } else null
        val seenChat = client?.chats?.get(message.chatId)
        MenuGroups(
            listOf(retry, reply, copies, manage).filter { it.isNotEmpty() },
            width = menuWidth,
            leading = reactions.takeIf { !pending },
            trailing = packs,
            footer = if (client != null && !pending) {
                { SeenFooter(message, client, seenChat) }
            } else null,
        )
    }
}

@Composable
fun DeleteMessageDialog(
    canRevoke: Boolean,
    revokeLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (revoke: Boolean) -> Unit,
) {
    var revoke by remember { mutableStateOf(true) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.Delete, contentDescription = null) },
        title = { Text("Delete message?") },
        text = {
            ConfirmOnEnter({ onConfirm(canRevoke && revoke) }) {
                if (canRevoke) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable { revoke = !revoke },
                    ) {
                        Checkbox(checked = revoke, onCheckedChange = { revoke = it })
                        EmojiText(revokeLabel, modifier = Modifier.padding(end = 12.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(canRevoke && revoke) }) {
                Text("Delete", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

val LocalQuoteCorner = androidx.compose.runtime.staticCompositionLocalOf { 10.dp }

@Composable
fun ReplyQuote(
    name: String,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    replied: UiMessage? = null,
    telegram: Telegram? = null,
    accent: androidx.compose.ui.graphics.Color? = null,
) {
    val colors = MaterialTheme.colorScheme
    val inOutgoing = androidx.compose.material3.LocalContentColor.current == colors.onPrimaryContainer
    val dark = colors.surface.luminance() < 0.5f
    val sender = replied?.senderUserId?.takeIf { it != 0L }?.let { telegram?.users?.get(it) }
    val themed = com.pixelgram.desktop.ui.theme.LocalAppSettings.current?.themeReplies?.value == true && sender?.isPremium == true
    val palette = sender?.takeUnless { themed }?.let { com.pixelgram.desktop.telegram.AccentColors.colors(it.accentColorId, dark) }
    val pattern = sender?.backgroundCustomEmojiId ?: 0L
    val tint = accent?.takeUnless { themed || inOutgoing && colors.outgoingAccent != colors.primary } ?: palette?.first() ?: if (inOutgoing) colors.outgoingAccent else colors.primary
    val stripes = palette?.takeIf { it.size > 1 }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(LocalQuoteCorner.current),
        color = tint.copy(alpha = 0.14f),
        modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min),
    ) {
        Box {
            if (pattern != 0L) {
                Row(Modifier.align(Alignment.CenterEnd).padding(end = 6.dp).graphicsLayer { alpha = 0.22f }, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.size(14.dp)) { CustomEmojiView(pattern, "") }
                    Box(Modifier.size(18.dp)) { CustomEmojiView(pattern, "") }
                }
            }
            Row {
                Box(
                    Modifier.width(3.dp).fillMaxHeight().drawBehind {
                        if (stripes == null) drawRect(tint) else {
                            val step = 6.dp.toPx()
                            var y = 0f
                            var i = 0
                            while (y < size.height) {
                                drawRect(stripes[i % stripes.size], topLeft = Offset(0f, y), size = androidx.compose.ui.geometry.Size(size.width, minOf(step, size.height - y)))
                                y += step
                                i++
                            }
                        }
                    },
                )
                if (telegram != null && replied?.let(::replyThumb) != null) {
                    Box(Modifier.padding(start = 6.dp).align(Alignment.CenterVertically)) {
                        ReplyThumb(replied, telegram, ReplyThumbSize)
                    }
                }
                Column(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                    EmojiText(
                        name,
                        style = MaterialTheme.typography.labelLarge,
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.streamerBlur(clickable = false),
                    )
                    if (text.isNotEmpty()) {
                        EmojiText(
                            text.replace('\n', ' '),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

private val ReplyThumbSize = 32.dp
private class MouseSwipe {
    var pressAt: Offset? = null
    var target: MenuTarget? = null
    var dragging = false
    var vertical = false
    var pull = 0f

    fun start(at: Offset, menu: MenuTarget) {
        pressAt = at
        target = menu
        dragging = false
        vertical = false
        pull = 0f
    }

    fun reset() {
        pressAt = null
        dragging = false
        vertical = false
        pull = 0f
    }
}

private class ReplySwipe {
    var active = false
    var startY = 0f
    var reached = false
    private var orientation = 0
    private var x = 0f
    private var y = 0f
    val horizontal: Boolean get() = orientation == Horizontal

    fun add(dx: Float, dy: Float) {
        if (orientation == Vertical) return
        x += dx
        y += abs(dy)
        if (y > OrientationThreshold && y * 1.6f >= abs(x)) orientation = Vertical
        else if (orientation == 0 && abs(x) > OrientationThreshold && abs(x) > y * 2.4f) orientation = Horizontal
    }

    val pull: Float get() = x

    fun reset() {
        active = false
        reached = false
        orientation = 0
        x = 0f
        y = 0f
    }
}

private fun dampedOverswipe(dp: Float): Float = if (dp <= 0f) 0f else OverswipeLogA * ln(1f + dp / OverswipeLogB)

private const val Horizontal = 1
private const val Vertical = 2
private val SwipeThreshold = 50.dp
private val ScrollUnit = 64.dp
private const val SwipeSlow = 0.2f
private const val SettleMs = 180L
private const val OrientationThreshold = 5f
private const val MaxSwipeRatio = 1.5f
private const val ResetReachedOn = 0.95f
private const val ReachBounceMs = 500
private const val BouncePart = 0.25f
private const val BounceScale = 0.6f
private const val OverswipeLogA = 16f
private const val OverswipeLogB = 10f

private val ReactionMenuWidth = 300.dp
