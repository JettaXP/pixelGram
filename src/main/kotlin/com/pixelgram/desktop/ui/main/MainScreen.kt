package com.pixelgram.desktop.ui.main

import androidx.compose.ui.input.key.*

import com.pixelgram.desktop.ui.icons.outlined.Videocam
import com.pixelgram.desktop.core.BatterySaver
import com.pixelgram.desktop.ui.PixelgramLogo
import androidx.compose.material3.Switch
import com.pixelgram.desktop.ui.components.streamerBlur
import com.pixelgram.desktop.ui.noBackSwipe
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.toShape
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import com.pixelgram.desktop.ui.icons.filled.Edit
import com.pixelgram.desktop.ui.icons.filled.Close
import com.pixelgram.desktop.ui.components.groupShapes
import com.pixelgram.desktop.ui.OnEscape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.pixelgram.desktop.ui.icons.outlined.Diamond
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.PlainTooltip
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.hoverable
import androidx.compose.ui.text.withLink
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import com.pixelgram.desktop.ui.components.PhoneText
import com.pixelgram.desktop.telegram.UnreadCount
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.BadgedBox
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import com.pixelgram.desktop.ui.components.returnClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.pixelgram.desktop.ui.icons.Icons
import com.pixelgram.desktop.ui.icons.automirrored.filled.MenuOpen
import com.pixelgram.desktop.ui.icons.filled.Check
import com.pixelgram.desktop.ui.icons.filled.KeyboardArrowDown
import com.pixelgram.desktop.ui.icons.filled.Menu
import com.pixelgram.desktop.ui.icons.outlined.AccountCircle
import com.pixelgram.desktop.ui.icons.outlined.Bookmark
import com.pixelgram.desktop.ui.icons.outlined.Call
import com.pixelgram.desktop.ui.icons.outlined.Campaign
import com.pixelgram.desktop.ui.icons.outlined.Contacts
import com.pixelgram.desktop.ui.icons.outlined.DarkMode
import com.pixelgram.desktop.ui.icons.outlined.LightMode
import com.pixelgram.desktop.ui.icons.outlined.Groups
import com.pixelgram.desktop.ui.icons.outlined.PersonAdd
import com.pixelgram.desktop.ui.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.pixelgram.desktop.ui.components.expressive.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.material3.NavigationItemIconPosition
import com.pixelgram.desktop.ui.components.expressive.PressListItem
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Surface
import com.pixelgram.desktop.ui.components.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailState
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.desktop.core.AppPaths
import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.core.ThemeMode
import com.pixelgram.desktop.telegram.Accounts
import com.pixelgram.desktop.telegram.ChatListKey
import com.pixelgram.desktop.telegram.SavedMessagesTitle
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.telegram.fullName
import com.pixelgram.desktop.ui.Screen
import com.pixelgram.desktop.ui.components.Avatar
import com.pixelgram.desktop.ui.settings.PixelSwitch
import com.pixelgram.desktop.ui.theme.EmojiText
import com.pixelgram.desktop.ui.theme.isDarkTheme
import java.awt.Cursor
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

internal data class FolderTab(
    val key: ChatListKey,
    val title: String,
    val icon: String = "",
    val unread: UnreadCount? = null,
)

@Composable
internal fun FolderIcon(tab: FolderTab, selected: Boolean, tint: Color = LocalContentColor.current) {
    BadgedBox(badge = { FolderBadge(tab) }) {
        Icon(folderIcon(tab.icon, selected), contentDescription = tab.title, tint = tint)
    }
}

@Composable
internal fun FolderBadge(tab: FolderTab) {
    val unread = tab.unread?.takeIf { it.chats > 0 } ?: return
    Badge(
        containerColor = if (unread.unmuted > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        contentColor = if (unread.unmuted > 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.surface,
    ) {
        Text(if (unread.chats > 999) "999+" else unread.chats.toString())
    }
}

@Composable
internal fun FolderName(tab: FolderTab, tint: Color = LocalContentColor.current) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        EmojiText(tab.title, color = tint, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        FolderBadge(tab)
    }
}

@Composable
fun MainScreen(
    accounts: Accounts,
    telegram: Telegram,
    settings: AppSettings,
    openChatId: Long?,
    onOpenChat: (Long) -> Unit,
    onNavigate: (Screen) -> Unit,
    onCloseChat: () -> Unit = {},
    onOpenChatInside: (Long) -> Unit = onOpenChat,
    onChatBack: (() -> Unit)? = null,
) {
    WalletHost()
    com.pixelgram.desktop.ui.CreditsOverlay()
    com.pixelgram.desktop.ui.premium.PaymentOverlay()
    com.pixelgram.desktop.ui.premium.EmojiStatusOverlay()
    com.pixelgram.desktop.ui.premium.PremiumOverlay()
    LinkDialogs(settings, onOpenChat)
    TagDialogHost(telegram)
    val tabs = FolderLayout.tabs(telegram, settings)
    var selectedKey by rememberSaveable { mutableStateOf<ChatListKey>(ChatListKey.Main) }
    if (selectedKey != ChatListKey.Archive && tabs.none { it.key == selectedKey } && tabs.isNotEmpty()) {
        selectedKey = tabs.first().key
    }
    var newChat by remember { mutableStateOf<Boolean?>(null) }
    val railState = rememberWideNavigationRailState()
    val scope = rememberCoroutineScope()
    val menuOpen = railState.targetValue == WideNavigationRailValue.Expanded
    val toggleMenu: () -> Unit = { scope.launch { if (railState.targetValue == WideNavigationRailValue.Expanded) railState.collapse() else railState.expand() } }
    com.pixelgram.desktop.ui.BackZones.onList = {
        val index = tabs.indexOfFirst { it.key == selectedKey }
        when {
            selectedKey == ChatListKey.Archive -> selectedKey = tabs.firstOrNull()?.key ?: ChatListKey.Main
            index > 0 -> selectedKey = tabs[index - 1].key
            else -> scope.launch { railState.expand() }
        }
    }
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            com.pixelgram.desktop.ui.BackZones.list = null
            com.pixelgram.desktop.ui.BackZones.onList = null
        }
    }
    val closeMenuAnd: (() -> Unit) -> Unit = { action ->
        scope.launch { railState.collapse() }
        action()
    }

    LaunchedEffect(telegram, openChatId, telegram.hiddenChats) {
        if (openChatId != null && openChatId in telegram.hiddenChats) onCloseChat()
    }
    LaunchedEffect(selectedKey) { telegram.loadChats(selectedKey) }
    var searchFolder by remember { mutableStateOf(selectedKey) }
    LaunchedEffect(selectedKey) {
        if (selectedKey != searchFolder) {
            searchFolder = selectedKey
            MessageSearch.open = false
        }
    }
    LaunchedEffect(Unit) { telegram.loadChats(ChatListKey.Archive) }

    val foldersLeftPref = settings.materialFolders.value && !settings.capsuleFolders.value && tabs.size > 1
    val compactWidth = (maxOf(64, settings.listAvatarSize.value + 16) + 16).dp
    val motionScheme = MaterialTheme.motionScheme
    val railSpec = motionScheme.fastSpatialSpec<IntSize>()
    val fade = motionScheme.defaultEffectsSpec<Float>()
    val railScheme = remember(motionScheme) {
        object : MotionScheme by motionScheme {
            override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = motionScheme.fastSpatialSpec()
        }
    }
    val density = LocalDensity.current
    var dragWidth by remember { mutableStateOf(settings.chatListWidth.value.toFloat()) }
    var railWidthPx by remember { androidx.compose.runtime.mutableIntStateOf(0) }

    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        BoxWithConstraints(Modifier.fillMaxSize().onPreviewKeyEvent { event ->
            if (!event.isCtrlPressed || event.isAltPressed || event.isShiftPressed || event.isMetaPressed) return@onPreviewKeyEvent false
            val index = when (event.key) {
                Key.One, Key.NumPad1 -> 0
                Key.Two, Key.NumPad2 -> 1
                Key.Three, Key.NumPad3 -> 2
                Key.Four, Key.NumPad4 -> 3
                Key.Five, Key.NumPad5 -> 4
                Key.Six, Key.NumPad6 -> 5
                Key.Seven, Key.NumPad7 -> 6
                Key.Eight, Key.NumPad8 -> 7
                Key.Nine, Key.NumPad9 -> 8
                else -> return@onPreviewKeyEvent false
            }
            val tab = tabs.getOrNull(index) ?: return@onPreviewKeyEvent false
            if (event.type == KeyEventType.KeyDown) {
                MessageSearch.open = false
                selectedKey = tab.key
            }
            true
        }) {
            val sideChat = openChatId?.let { telegram.chats[it] }
            val sideKind = when {
                SidePanel.playerUp -> SideKind.Player
                sideChat == null -> null
                SidePanel.content == SideContent.Media && SidePanel.media != null -> SideKind.Media
                SidePanel.content == SideContent.Profile -> SideKind.Profile
                else -> null
            }
            val playerSpace = if (sideKind != null) FullPlayerWidth else 0.dp
            val pushedRail = if (settings.sideMenuStyle.value == com.pixelgram.desktop.core.SideMenuStyle.Push) with(density) { railWidthPx.toDp() } else 0.dp
            val forum = openChatId?.let { telegram.chats[it] }?.takeIf { telegram.isForum(it) }
            val forumSpace = if (forum != null) SidebarWidth + 8.dp else 0.dp
            val room = (maxWidth - MinChatWidth - RailWidth - playerSpace - pushedRail - forumSpace).value
            val maxListWidth = minOf(room, maxWidth.value * MaxListShare).coerceAtLeast(compactWidth.value)
            val compact = ((dragWidth < CompactThreshold.value || room < CompactThreshold.value || com.pixelgram.desktop.core.StreamerMode.compactList) && !MessageSearch.open)
            val foldersLeft = foldersLeftPref || (compact && tabs.size > 1)
            val listWidth by androidx.compose.animation.core.animateDpAsState(
                if (compact) compactWidth else dragWidth.coerceAtMost(maxListWidth).coerceAtLeast(if (MessageSearch.open) CompactThreshold.value else 0f).dp,
                MaterialTheme.motionScheme.defaultSpatialSpec(),
            )
            val expandedWidth = maxOf(listWidth, maxOf(dragWidth.coerceAtMost(maxListWidth), CompactThreshold.value).dp)
            val push = settings.sideMenuStyle.value == com.pixelgram.desktop.core.SideMenuStyle.Push
            AnimatedVisibility(
                visible = foldersLeft || menuOpen,
                modifier = Modifier.zIndex(1f).onSizeChanged { railWidthPx = it.width },
                enter = expandHorizontally(railSpec) + fadeIn(fade),
                exit = shrinkHorizontally(railSpec) + fadeOut(fade),
            ) {
                Box(Modifier.fillMaxHeight()) {
                    MaterialTheme(motionScheme = railScheme) {
                        PixelRail(
                            accounts = accounts,
                            state = railState,
                            expanded = menuOpen,
                            showFolders = foldersLeft,
                            showMenuButton = foldersLeft,
                            telegram = telegram,
                            settings = settings,
                            tabs = tabs,
                            selected = selectedKey,
                            onToggleMenu = toggleMenu,
                            onSelect = { key -> closeMenuAnd { MessageSearch.open = false; if (key == selectedKey) ChatListScroll.request++ else selectedKey = key } },
                            onNavigate = { screen -> closeMenuAnd { onNavigate(screen) } },
                            onOpenSaved = {
                                closeMenuAnd { telegram.openSavedMessages(onOpenChat) }
                            },
                            onNewChat = { channel -> closeMenuAnd { newChat = channel } },
                        )
                    }
                    Box(Modifier.matchParentSize().clipToBounds()) {
                        androidx.compose.animation.AnimatedVisibility(
                            menuOpen,
                            enter = fadeIn(fade),
                            exit = fadeOut(fade),
                            modifier = Modifier.align(Alignment.BottomStart).wrapContentWidth(Alignment.Start, unbounded = true),
                        ) { MenuFooter() }
                    }
                }
            }
            Row(Modifier.fillMaxSize()) {
                when {
                    push -> Spacer(
                        Modifier.layout { measurable, _ ->
                            val base = if (foldersLeft) RailWidth.roundToPx() else 0
                            val width = railWidthPx.coerceAtLeast(base)
                            val placeable = measurable.measure(androidx.compose.ui.unit.Constraints.fixed(width, 0))
                            layout(width, 0) { placeable.place(0, 0) }
                        },
                    )
                    foldersLeft -> Spacer(Modifier.width(RailWidth))
                }
                Column(
                    Modifier
                        .width(listWidth + if (compact) 0.dp else 4.dp)
                        .fillMaxHeight()
                        .clipToBounds()
                        .padding(vertical = if (AppPaths.isMac) 0.dp else 8.dp),
                ) {
                    val topFolders = @Composable {
                        if (!foldersLeft && selectedKey != ChatListKey.Archive) {
                            if (settings.capsuleFolders.value) {
                                CapsuleFolders(tabs, selectedKey, settings, onSelect = { MessageSearch.open = false; if (it == selectedKey) ChatListScroll.request++ else selectedKey = it })
                            } else if (settings.pillFolders.value) {
                                PillFolders(tabs, selectedKey, settings.folderTitle.value, onSelect = { MessageSearch.open = false; if (it == selectedKey) ChatListScroll.request++ else selectedKey = it })
                            } else {
                                TopFolders(tabs, selectedKey, com.pixelgram.desktop.core.FolderTitle.NamesAndIcons, onSelect = { MessageSearch.open = false; if (it == selectedKey) ChatListScroll.request++ else selectedKey = it })
                            }
                        }
                    }
                    val searchSlide = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
                    AnimatedContent(
                        targetState = MessageSearch.open && !compact,
                        transitionSpec = {
                            (fadeIn(fade) + slideInVertically(searchSlide) { it / SearchSlideDivisor }) togetherWith
                                (fadeOut(fade) + slideOutVertically(searchSlide) { -it / SearchSlideDivisor })
                        },
                        modifier = Modifier.weight(1f),
                    ) { searching ->
                        if (searching) {
                            Column {
                                topFolders()
                                MessageSearchPanel(telegram, settings, onOpen = onOpenChat)
                            }
                        } else {
                            Box(Modifier.fillMaxSize().onGloballyPositioned { com.pixelgram.desktop.ui.BackZones.list = it.boundsInWindow() }) {
                                ChatList(
                                    listKey = selectedKey,
                                    title = when {
                                        selectedKey == ChatListKey.Archive -> com.pixelgram.desktop.core.tr("Archived chats")
                                        settings.folderTitle.value == com.pixelgram.desktop.core.FolderTitle.Icons && !foldersLeft && settings.pillFolders.value && selectedKey != ChatListKey.Main ->
                                            tabs.firstOrNull { it.key == selectedKey }?.title ?: listTitle(telegram, settings)
                                        else -> listTitle(telegram, settings)
                                    },
                                    chatsFor = telegram::chatList,
                                    order = { key -> if (key == ChatListKey.Archive) -1 else tabs.indexOfFirst { it.key == key } },
                                    vertical = foldersLeft,
                                    compact = compact,
                                    selectedChatId = openChatId,
                                    telegram = telegram,
                                    settings = settings,
                                    onOpen = onOpenChat,
                                    archivedCount = telegram.chatCount(ChatListKey.Archive),
                                    onOpenArchive = { selectedKey = ChatListKey.Archive },
                                    onMenu = if (foldersLeft) null else toggleMenu,
                                    onSearch = { MessageSearch.start(null) },
                                    menuOpen = menuOpen,
                                    belowHeader = topFolders,
                                    compactWidth = compactWidth,
                                    expandedWidth = expandedWidth + 4.dp,
                                    archiveOn = if (tabs.any { it.key == ChatListKey.Main }) ChatListKey.Main else tabs.firstOrNull()?.key ?: ChatListKey.Main,
                                    onBack = if (selectedKey == ChatListKey.Archive) {
                                        { selectedKey = tabs.firstOrNull()?.key ?: ChatListKey.Main }
                                    } else {
                                        null
                                    },
                                )
                                Box(Modifier.wrapContentWidth(Alignment.Start, unbounded = true).width(expandedWidth).fillMaxHeight()) {
                                    androidx.compose.animation.AnimatedVisibility(
                                        visible = !compact && selectedKey != ChatListKey.Archive,
                                        modifier = Modifier.align(Alignment.BottomEnd),
                                        enter = scaleIn(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(fade),
                                        exit = scaleOut(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(fade),
                                    ) {
                                        NewChatFab(
                                            onNewChat = { channel -> newChat = channel },
                                            onContacts = { onNavigate(Screen.Contacts) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Box(
                    Modifier
                        .width(if (compact) DividerWidth else 4.dp)
                        .fillMaxHeight()
                        .pointerHoverIcon(PointerIcon(Cursor(Cursor.E_RESIZE_CURSOR)))
                        .draggable(
                            orientation = Orientation.Horizontal,
                            state = rememberDraggableState { delta ->
                                dragWidth = (dragWidth + with(density) { delta.toDp() }.value)
                                    .coerceIn(compactWidth.value, maxListWidth)
                            },
                            onDragStopped = {
                                if (dragWidth < CompactThreshold.value) dragWidth = compactWidth.value
                                settings.chatListWidth.value = dragWidth.roundToInt()
                            },
                        ),
                )
                androidx.compose.animation.AnimatedVisibility(
                    visible = forum != null,
                    enter = fadeIn(fade) + expandHorizontally(MaterialTheme.motionScheme.defaultSpatialSpec(), expandFrom = Alignment.Start),
                    exit = fadeOut(fade) + shrinkHorizontally(MaterialTheme.motionScheme.defaultSpatialSpec(), shrinkTowards = Alignment.Start),
                ) {
                    var shownForum by remember { mutableStateOf(forum) }
                    if (forum != null) shownForum = forum
                    shownForum?.let { chat ->
                        androidx.compose.runtime.key(chat.id) { ForumSidebar(chat, telegram, settings, Modifier.fillMaxHeight().padding(end = 8.dp), onClose = onCloseChat) }
                    }
                }
                var archiveOnTop by remember { mutableStateOf(false) }
                LaunchedEffect(selectedKey) { archiveOnTop = selectedKey == ChatListKey.Archive }
                LaunchedEffect(openChatId) { if (openChatId != null) archiveOnTop = false }
                OnEscape {
                    when {
                        railState.targetValue == WideNavigationRailValue.Expanded -> scope.launch { railState.collapse() }
                        MessageSearch.open -> MessageSearch.open = false
                        archiveOnTop && selectedKey == ChatListKey.Archive -> selectedKey = tabs.firstOrNull()?.key ?: ChatListKey.Main
                        onChatBack != null -> onChatBack()
                        openChatId != null -> onCloseChat()
                        selectedKey == ChatListKey.Archive -> selectedKey = tabs.firstOrNull()?.key ?: ChatListKey.Main
                        else -> return@OnEscape false
                    }
                    true
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(
                            top = if (AppPaths.isMac) 0.dp else 8.dp,
                            end = if (AppPaths.isMac) 0.dp else 8.dp,
                            bottom = if (AppPaths.isMac) 0.dp else 8.dp,
                        ),
                    shape = if (AppPaths.isMac) {
                        RoundedCornerShape(topStart = MacPaneCornerRadius, bottomStart = MacPaneCornerRadius)
                    } else {
                        MaterialTheme.shapes.extraLarge
                    },
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    val chat = openChatId?.let { telegram.chats[it] }
                    androidx.compose.runtime.key(chat?.id) {
                        val shown = chat
                        if (shown != null) {
                            ChatView(shown, telegram, settings, onOpenChatInside, onChatBack, forumSidebar = false)
                        } else {
                            androidx.compose.foundation.layout.Column(Modifier.fillMaxSize()) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().weight(1f)) {
                                var promptHeight by remember { mutableStateOf(36.dp) }
                                androidx.compose.animation.AnimatedVisibility(
                                    settings.emptyShapes.value,
                                    enter = fadeIn(com.pixelgram.desktop.ui.components.Motion.effects()),
                                    exit = fadeOut(com.pixelgram.desktop.ui.components.Motion.fastEffects()),
                                    modifier = Modifier.matchParentSize(),
                                ) {
                                    EmptyShapes(
                                        spin = settings.emptyShapesMotion.value && settings.interfaceAnimations.value && !BatterySaver.saving,
                                        scale = 1.35f,
                                        centerHeight = promptHeight,
                                    )
                                }
                                Surface(
                                    modifier = Modifier.onSizeChanged { promptHeight = with(density) { it.height.toDp() } },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ) {
                                    Text(
                                        "Select a chat to start messaging",
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    )
                                }
                            }
                            }
                        }
                    }
                }
                androidx.compose.animation.AnimatedVisibility(
                    visible = sideKind != null,
                    enter = androidx.compose.animation.slideInHorizontally(MaterialTheme.motionScheme.defaultSpatialSpec()) { it / 3 } + fadeIn(fade),
                    exit = androidx.compose.animation.slideOutHorizontally(MaterialTheme.motionScheme.fastSpatialSpec()) { it / 3 } + fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
                ) {
                    var lastKind by remember { mutableStateOf(SideKind.Player) }
                    if (sideKind != null) lastKind = sideKind
                    AnimatedContent(
                        targetState = lastKind,
                        transitionSpec = { com.pixelgram.desktop.ui.components.Motion.content() },
                        modifier = Modifier
                            .width(FullPlayerWidth)
                            .fillMaxHeight()
                            .padding(top = 8.dp, end = 8.dp, bottom = 8.dp),
                    ) { kind ->
                        when (kind) {
                            SideKind.Player -> FullPlayerPanel(telegram, Modifier.fillMaxSize())
                            SideKind.Media -> Box(Modifier.fillMaxSize()) { SidePanel.media?.invoke() }
                            SideKind.Profile -> Surface(
                                shape = MaterialTheme.shapes.extraLarge,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                val current = sideChat
                                if (current != null) {
                                    AnimatedContent(
                                        targetState = current,
                                        contentKey = { it.id },
                                        transitionSpec = { com.pixelgram.desktop.ui.components.Motion.content() },
                                    ) { profile ->
                                        if (telegram.isSavedMessages(profile.id)) {
                                            SavedMessagesContent(profile, telegram, settings, onOpenChatInside, onDismiss = { SidePanel.content = null })
                                        } else {
                                            ChatInfoContent(profile, telegram, settings, onOpenChatInside, onDismiss = { SidePanel.content = null }, inline = true)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            val scrim by animateFloatAsState(if (menuOpen && !push) RailScrimAlpha else 0f, fade)
            if (scrim > 0f) {
                Box(
                    Modifier
                        .zIndex(ScrimZ)
                        .fillMaxSize()
                        .graphicsLayer { alpha = scrim }
                        .background(Color.Black)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { scope.launch { railState.collapse() } },
                )
            }
        }
    }
    newChat?.let { channel ->
        NewChatDialog(
            telegram = telegram,
            channel = channel,
            onCreated = {
                newChat = null
                onOpenChat(it)
            },
            onDismiss = { newChat = null },
        )
    }
}

@Composable
private fun PixelRail(
    accounts: Accounts,
    state: WideNavigationRailState,
    expanded: Boolean,
    showFolders: Boolean,
    showMenuButton: Boolean,
    telegram: Telegram,
    settings: AppSettings,
    tabs: List<FolderTab>,
    selected: ChatListKey,
    onToggleMenu: () -> Unit,
    onSelect: (ChatListKey) -> Unit,
    onNavigate: (Screen) -> Unit,
    onOpenSaved: () -> Unit,
    onNewChat: (channel: Boolean) -> Unit,
) {
    WideNavigationRail(
        state = state,
        colors = WideNavigationRailDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        header = if (showMenuButton) {
            {
                IconButton(onClick = onToggleMenu, modifier = Modifier.padding(start = 24.dp)) {
                    Icon(
                        if (expanded) Icons.AutoMirrored.Filled.MenuOpen else Icons.Filled.Menu,
                        contentDescription = "Menu",
                    )
                }
            }
        } else {
            null
        },
    ) {
        AnimatedContent(
            targetState = expanded,
            transitionSpec = {
                fadeIn(tween(RailFadeInMs, delayMillis = RailResizeMs)) togetherWith
                    fadeOut(tween(RailFadeOutMs)) using SizeTransform(clip = true) { _, _ ->
                    tween(RailResizeMs, easing = FastOutSlowInEasing)
                }
            },
            contentAlignment = Alignment.TopStart,
            modifier = Modifier.fillMaxHeight().clipToBounds(),
        ) { showMenu ->
            when {
                showMenu -> MainMenu(accounts, telegram, settings, onNavigate, onOpenSaved, onNewChat)
                showFolders -> Column {
                    tabs.forEach { tab ->
                        FolderRailItem(tab, tab.key == selected) { onSelect(tab.key) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun FolderRailItem(tab: FolderTab, selected: Boolean, onClick: () -> Unit) {
    val feedback = com.pixelgram.desktop.ui.components.rememberImmediatePress()
    WideNavigationRailItem(
        selected = selected,
        onClick = onClick,
        interactionSource = feedback,
        modifier = feedback.track(Modifier, true, onClick),
        icon = { FolderIcon(tab, selected) },
        label = { EmojiText(tab.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        railExpanded = false,
    )
}

@Composable
private fun MainMenu(
    accounts: Accounts,
    telegram: Telegram,
    settings: AppSettings,
    onNavigate: (Screen) -> Unit,
    onOpenSaved: () -> Unit,
    onNewChat: (channel: Boolean) -> Unit,
) {
    var accountsOpen by remember(accounts.list.size) { mutableStateOf(accounts.list.size > 1) }
    Column(Modifier.fillMaxHeight()) {
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = 72.dp)) {
        AccountHeader(telegram, settings, accountsOpen) { accountsOpen = !accountsOpen }
        val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
        val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        AnimatedVisibility(
            visible = accountsOpen,
            enter = expandVertically(spatial) + fadeIn(fade),
            exit = shrinkVertically(spatial) + fadeOut(fade),
        ) {
            AccountsList(accounts, settings)
        }
        val dark = isDarkTheme(settings)
        val layout = com.pixelgram.desktop.core.SideMenuLayout.read(settings)
        val moneyReady = telegram.tonWallet?.address?.isNotBlank() == true
        fun available(item: com.pixelgram.desktop.core.SideItem) = item != com.pixelgram.desktop.core.SideItem.Money || moneyReady
        val action = { item: com.pixelgram.desktop.core.SideItem ->
            when (item) {
                com.pixelgram.desktop.core.SideItem.Theme -> settings.themeMode.value = if (dark) ThemeMode.Light else ThemeMode.Dark
                com.pixelgram.desktop.core.SideItem.Saved -> onOpenSaved()
                com.pixelgram.desktop.core.SideItem.Profile -> onNavigate(Screen.Profile)
                com.pixelgram.desktop.core.SideItem.Contacts -> onNavigate(Screen.Contacts)
                com.pixelgram.desktop.core.SideItem.Calls -> onNavigate(Screen.Calls)
                com.pixelgram.desktop.core.SideItem.Money -> WalletWindow.open = telegram
                com.pixelgram.desktop.core.SideItem.NewGroup -> onNewChat(false)
                com.pixelgram.desktop.core.SideItem.NewChannel -> onNewChat(true)
                com.pixelgram.desktop.core.SideItem.Settings -> onNavigate(Screen.Settings())
                com.pixelgram.desktop.core.SideItem.PixelSettings -> onNavigate(Screen.Settings(preferences = true))
            }
        }
        val tiles = layout.tiles.filter(::available)
        if (tiles.isNotEmpty()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.width(AccountsWidth).padding(start = 12.dp, end = 4.dp).padding(bottom = 12.dp),
            ) {
                tiles.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { item ->
                            val theme = item == com.pixelgram.desktop.core.SideItem.Theme
                            QuickTile(
                                sideIcon(item, dark),
                                if (theme) (if (dark) "Night" else "Day") else item.title,
                                theme && dark,
                                Modifier.weight(1f),
                            ) { action(item) }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        val listed = layout.list.filter(::available)
        val groups = buildList<List<Triple<ImageVector, String, () -> Unit>>> {
            var current = mutableListOf<Triple<ImageVector, String, () -> Unit>>()
            listed.forEach { item ->
                current += Triple(sideIcon(item, dark), if (item == com.pixelgram.desktop.core.SideItem.Theme) (if (dark) "Night" else "Day") else item.title) { action(item) }
            }
            if (current.isNotEmpty()) add(current)
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.width(AccountsWidth).padding(start = 12.dp, end = 4.dp),
        ) {
            groups.forEach { group ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    group.forEachIndexed { index, (icon, label, action) ->
                        PressListItem(
                            onClick = action,
                            shapes = groupShapes(index, group.size),
                            colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                            leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(label, style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
            }
            if (settings.streamerRailToggle.value) {
                PressListItem(
                    onClick = { com.pixelgram.desktop.core.StreamerMode.toggle(!settings.streamerMode.value) },
                    shapes = groupShapes(0, 1),
                    colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    leadingContent = { Icon(Icons.Outlined.Videocam, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    trailingContent = { com.pixelgram.desktop.ui.settings.PixelSwitch(checked = settings.streamerMode.value, onCheckedChange = null) },
                ) { Text("Streamer mode", style = MaterialTheme.typography.titleSmall) }
            }
        }
    }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NewChatFab(onNewChat: (Boolean) -> Unit, onContacts: () -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    androidx.compose.material3.FloatingActionButtonMenu(
        expanded = expanded,
        button = {
            androidx.compose.material3.ToggleFloatingActionButton(
                checked = expanded,
                onCheckedChange = { expanded = it },
            ) {
                val progress = checkedProgress
                Icon(
                    if (progress > 0.5f) Icons.Filled.Close else Icons.Filled.Edit,
                    contentDescription = if (expanded) "Close" else "New chat",
                    modifier = Modifier.animateIcon({ progress }),
                )
            }
        },
        modifier = modifier,
    ) {
        listOf(
            Triple(Icons.Outlined.Contacts, "New message") { onContacts() },
            Triple(Icons.Outlined.Groups, "New group") { onNewChat(false) },
            Triple(Icons.Outlined.Campaign, "New channel") { onNewChat(true) },
        ).forEach { (icon, label, action) ->
            FloatingActionButtonMenuItem(
                onClick = {
                    expanded = false
                    action()
                },
                icon = { Icon(icon, contentDescription = null) },
                text = { Text(label) },
            )
        }
    }
}

@Composable
private fun QuickTile(icon: ImageVector, label: String, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val interaction = com.pixelgram.desktop.ui.components.rememberImmediatePress()
    val pressed by interaction.collectIsPressedAsState()
    val corner by animateDpAsState(
        when {
            pressed -> TilePressedCorner
            active -> TileActiveCorner
            else -> TileCorner
        },
        MaterialTheme.motionScheme.fastSpatialSpec(),
    )
    val container by animateColorAsState(if (active) colors.primary else colors.surfaceContainerHighest, MaterialTheme.motionScheme.defaultEffectsSpec())
    val content by animateColorAsState(if (active) colors.onPrimary else colors.onSurface, MaterialTheme.motionScheme.defaultEffectsSpec())
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(corner),
        color = container,
        contentColor = content,
        modifier = interaction.track(modifier.height(TileHeight), true, onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 14.dp),
        ) {
            Icon(icon, contentDescription = null)
            val style = MaterialTheme.typography.titleSmall
            androidx.compose.foundation.text.BasicText(
                com.pixelgram.desktop.core.tr(label),
                style = style.copy(color = LocalContentColor.current),
                maxLines = 1,
                autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = TileMinLabel, maxFontSize = style.fontSize),
            )
        }
    }
}

private val TileHeight = 64.dp
private val TileMinLabel = 10.sp
private val DrawerBannerHeight = 120.dp
private val TileCorner = 20.dp
private val TileActiveCorner = 32.dp
private val TilePressedCorner = 12.dp

@Composable
private fun AccountsList(accounts: Accounts, settings: AppSettings) {
    val count = accounts.list.size + 1
    Column(
        modifier = Modifier.width(AccountsWidth).padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(AccountsGap),
    ) {
        accounts.list.forEachIndexed { index, account ->
            val me = account.me
            val name = me?.fullName() ?: "Signing in…"
            val active = account == accounts.active
            val unread = account.chatList(ChatListKey.Main).sumOf { it.unreadCount }
            PressListItem(
                selected = active,
                onClick = { accounts.switchTo(account) },
                shapes = groupShapes(index, count),
                leadingContent = { Avatar(name, me?.profilePhoto?.small, account, settings, size = 32.dp) },
                trailingContent = when {
                    active -> {
                        { Icon(Icons.Filled.Check, contentDescription = "Current account") }
                    }
                    unread > 0 -> {
                        { Badge { Text(unread.toString()) } }
                    }
                    else -> null
                },
            ) {
                EmojiText(name, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.streamerBlur(clickable = false))
            }
        }
        PressListItem(
            onClick = accounts::add,
            enabled = accounts.canAdd,
            shapes = groupShapes(count - 1, count),
            leadingContent = { Icon(Icons.Outlined.PersonAdd, contentDescription = null) },
        ) {
            Text("Add Account")
        }
    }
}

private val AccountsWidth = 280.dp
private val AccountsGap = 6.dp

@Composable
private fun AccountHeader(
    telegram: Telegram,
    settings: AppSettings,
    accountsOpen: Boolean,
    onToggle: () -> Unit,
) {
    val me = telegram.me ?: return
    val name = me.fullName()
    val colors = MaterialTheme.colorScheme
    val feedback = com.pixelgram.desktop.ui.components.rememberImmediatePress()
    Surface(
        onClick = onToggle,
        interactionSource = feedback,
        shape = MaterialTheme.shapes.large,
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        modifier = feedback.track(Modifier.width(AccountsWidth).padding(start = 12.dp, end = 12.dp, bottom = 12.dp), true, onToggle),
    ) {
      Box {
        if (com.pixelgram.desktop.core.Banners.banner(me.id) != null) {
            com.pixelgram.desktop.ui.profile.ProfileBanner(
                me.id,
                telegram,
                DrawerBannerHeight,
                RoundedCornerShape(topStart = com.pixelgram.desktop.ui.components.LocalCorners.current.cards, topEnd = com.pixelgram.desktop.ui.components.LocalCorners.current.cards),
                colors.primaryContainer,
            )
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box {
                    Avatar(name, me.profilePhoto?.small, telegram, settings, size = 68.dp)
                }
                Spacer(Modifier.weight(1f))
                val turn by animateFloatAsState(
                    if (accountsOpen) 180f else 0f,
                    MaterialTheme.motionScheme.defaultSpatialSpec(),
                )
                Surface(shape = CircleShape, color = colors.surface.copy(alpha = 0.35f)) {
                    Icon(
                        Icons.Filled.KeyboardArrowDown,
                        contentDescription = "Accounts",
                        modifier = Modifier.padding(6.dp).rotate(turn),
                    )
                }
            }
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EmojiText(
                        name,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false).streamerBlur(),
                    )
                    telegram.chats[me.id]?.let { own -> com.pixelgram.desktop.ui.components.ChatBadges(own, telegram, 22.dp) }
                        ?: com.pixelgram.desktop.ui.components.UserBadge.of(me.id)?.let { com.pixelgram.desktop.ui.components.UserBadgeView(it, telegram, 22.dp) }
                        ?: com.pixelgram.desktop.ui.components.SupporterBadge(me.id, "", telegram, 22.dp)
                }
                me.phoneNumber?.takeIf { it.isNotEmpty() }?.let {
                    PhoneText(
                        it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onPrimaryContainer.copy(alpha = 0.75f),
                    )
                }
            }
        }
      }
    }
}

@Composable
internal fun TopFolders(
    tabs: List<FolderTab>,
    selected: ChatListKey,
    mode: com.pixelgram.desktop.core.FolderTitle,
    onSelect: (ChatListKey) -> Unit,
) {
    if (tabs.size < 2) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .noBackSwipe()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        tabs.forEach { tab ->
            val isSelected = tab.key == selected
            val feedback = com.pixelgram.desktop.ui.components.rememberImmediatePress()
            val select = { onSelect(tab.key) }
            ShortNavigationBarItem(
                selected = isSelected,
                onClick = select,
                interactionSource = feedback,
                icon = { if (mode == com.pixelgram.desktop.core.FolderTitle.Names) FolderName(tab) else FolderIcon(tab, isSelected) },
                label = if (mode == com.pixelgram.desktop.core.FolderTitle.NamesAndIcons || mode == com.pixelgram.desktop.core.FolderTitle.ActiveName && isSelected) {
                    { EmojiText(tab.title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                } else {
                    null
                },
                iconPosition = NavigationItemIconPosition.Top,
                modifier = feedback.track(if (mode == com.pixelgram.desktop.core.FolderTitle.Names) Modifier else Modifier.width(TopFolderWidth), true, select),
            )
        }
    }
}

private val TopFolderWidth = 80.dp

@OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PillFolders(
    tabs: List<FolderTab>,
    selected: ChatListKey,
    mode: com.pixelgram.desktop.core.FolderTitle,
    onSelect: (ChatListKey) -> Unit,
) {
    if (tabs.size < 2) return
    val colors = MaterialTheme.colorScheme
    val chipColors = androidx.compose.material3.ToggleButtonDefaults.toggleButtonColors(
        containerColor = colors.secondaryContainer.copy(alpha = ChipIdleAlpha),
        contentColor = colors.onSecondaryContainer,
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(androidx.compose.material3.ButtonGroupDefaults.ConnectedSpaceBetween),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .noBackSwipe()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        tabs.forEachIndexed { position, tab ->
            val isSelected = tab.key == selected
            val showIcon = mode != com.pixelgram.desktop.core.FolderTitle.Names
            val showName = mode == com.pixelgram.desktop.core.FolderTitle.NamesAndIcons || mode == com.pixelgram.desktop.core.FolderTitle.Names ||
                mode == com.pixelgram.desktop.core.FolderTitle.ActiveName && isSelected
            val feedback = com.pixelgram.desktop.ui.components.rememberImmediatePress()
            val select = { onSelect(tab.key) }
            androidx.compose.material3.ToggleButton(
                checked = isSelected,
                onCheckedChange = { select() },
                interactionSource = feedback,
                shapes = when (position) {
                    0 -> androidx.compose.material3.ButtonGroupDefaults.connectedLeadingButtonShapes()
                    tabs.lastIndex -> androidx.compose.material3.ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> androidx.compose.material3.ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                colors = chipColors,
                modifier = feedback.track(Modifier.height(PillHeight), true, select),
            ) {
                if (showIcon) {
                    Icon(folderIcon(tab.icon, isSelected), contentDescription = tab.title, modifier = Modifier.size(androidx.compose.material3.ButtonDefaults.IconSize))
                }
                if (showIcon && showName) Spacer(Modifier.width(androidx.compose.material3.ButtonDefaults.IconSpacing))
                if (showName) EmojiText(tab.title, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                val unread = tab.unread?.takeIf { it.chats > 0 }
                if (unread != null) {
                    Spacer(Modifier.width(androidx.compose.material3.ButtonDefaults.IconSpacing))
                    Surface(
                        shape = CircleShape,
                        color = when {
                            isSelected -> colors.onPrimary
                            unread.unmuted > 0 -> colors.primary
                            else -> colors.outline
                        },
                        contentColor = when {
                            isSelected -> colors.primary
                            unread.unmuted > 0 -> colors.onPrimary
                            else -> colors.surface
                        },
                        modifier = Modifier.defaultMinSize(minWidth = ChipBadgeHeight, minHeight = ChipBadgeHeight),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                            Text(if (unread.chats > 999) "999+" else unread.chats.toString(), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

private val PillHeight = 40.dp
private const val ChipIdleAlpha = 0.55f
private val ChipBadgeHeight = 20.dp
private const val RailFadeOutMs = 70
private const val RailFadeInMs = 180
private const val RailResizeMs = 280
private val MinChatWidth = 380.dp
private const val ScrimZ = 0.5f
private val RailWidth = 96.dp
private const val RailScrimAlpha = 0.32f
private val CompactThreshold = 220.dp
private val DividerWidth = 8.dp

private const val SearchSlideDivisor = 12

private const val MaxListShare = 0.45f
private val MacPaneCornerRadius = 28.dp

@OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun EmptyShapes(spin: Boolean = false, scale: Float = 1f, centerHeight: androidx.compose.ui.unit.Dp = 0.dp) {
    val scheme = MaterialTheme.colorScheme
    val transition = if (spin) androidx.compose.animation.core.rememberInfiniteTransition() else null
    val shapes = remember(scheme.primaryContainer, scheme.secondaryContainer, scheme.tertiaryContainer) {
        listOf(
            EmptyShape(androidx.compose.material3.MaterialShapes.Cookie12Sided, scheme.primaryContainer, -0.28f, -0.24f, 120.dp, 12f, 0.34f),
            EmptyShape(androidx.compose.material3.MaterialShapes.Flower, scheme.tertiaryContainer, 0.3f, -0.26f, 96.dp, -18f, -0.62f),
            EmptyShape(androidx.compose.material3.MaterialShapes.Pill, scheme.secondaryContainer, 0.28f, 0.24f, 110.dp, 35f, 0.88f),
            EmptyShape(androidx.compose.material3.MaterialShapes.Sunny, scheme.primaryContainer, -0.3f, 0.26f, 84.dp, 0f, -0.46f),
            EmptyShape(androidx.compose.material3.MaterialShapes.Cookie4Sided, scheme.tertiaryContainer, 0.02f, -0.36f, 56.dp, 20f, 1.12f),
            EmptyShape(androidx.compose.material3.MaterialShapes.SoftBurst, scheme.secondaryContainer, -0.02f, 0.36f, 64.dp, -10f, -0.74f),
        )
    }
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
        val fit = shapes.fittedScale(maxWidth.value, maxHeight.value, centerHeight.value, scale)
        shapes.forEach { item ->
            val turn = transition?.animateFloat(
                initialValue = item.rotation,
                targetValue = item.rotation + if (item.speed > 0f) 360f else -360f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                    tween((EmptySpinMs / kotlin.math.abs(item.speed)).roundToInt(), easing = androidx.compose.animation.core.LinearEasing),
                ),
            )
            Box(
                Modifier
                    .align(Alignment.Center)
                    .offset(maxWidth * item.x, maxHeight * item.y)
                    .size(item.size * fit)
                    .graphicsLayer {
                        rotationZ = turn?.value ?: item.rotation
                        alpha = EmptyShapeAlpha
                    }
                    .background(item.color, item.shape.toShape()),
            )
        }
    }
}

private class EmptyShape(
    val shape: androidx.graphics.shapes.RoundedPolygon,
    val color: androidx.compose.ui.graphics.Color,
    val x: Float,
    val y: Float,
    val size: androidx.compose.ui.unit.Dp,
    val rotation: Float,
    val speed: Float,
) {
    val radius = size.value * 0.55f
}

private fun List<EmptyShape>.fittedScale(width: Float, height: Float, centerHeight: Float, requested: Float): Float {
    var scale = requested
    forEachIndexed { i, shape ->
        val x = kotlin.math.abs(shape.x) * width
        val y = kotlin.math.abs(shape.y) * height
        val clearance = minOf(width / 2 - x, height / 2 - y, y - centerHeight / 2)
        scale = minOf(scale, (clearance - EmptyShapeGap) / shape.radius)
        for (j in 0 until i) {
            val other = this[j]
            val distance = kotlin.math.hypot((shape.x - other.x) * width, (shape.y - other.y) * height)
            scale = minOf(scale, (distance - EmptyShapeGap) / (shape.radius + other.radius))
        }
    }
    return scale.coerceAtLeast(0f)
}

private const val EmptyShapeGap = 12f
private const val EmptyShapeAlpha = 0.55f
private const val EmptySpinMs = 24_000

private fun listTitle(telegram: Telegram, settings: AppSettings): String = when (settings.titleText.value) {
    com.pixelgram.desktop.core.TitleText.App -> AppTitle
    com.pixelgram.desktop.core.TitleText.Username -> telegram.me?.let { me ->
        me.usernames?.activeUsernames?.firstOrNull()?.removePrefix("@")?.takeIf { it.isNotBlank() } ?: me.firstName
    }?.takeIf { it.isNotBlank() } ?: AppTitle
    com.pixelgram.desktop.core.TitleText.FirstName -> telegram.me?.firstName?.takeIf { it.isNotBlank() } ?: AppTitle
    com.pixelgram.desktop.core.TitleText.Chats -> com.pixelgram.desktop.core.tr("Chats")
    com.pixelgram.desktop.core.TitleText.Custom -> settings.titleCustom.value.trim().ifEmpty { AppTitle }
}

private const val AppTitle = "pixelGram"

private val FullPlayerWidth = 380.dp

private enum class SideKind { Player, Media, Profile }

internal fun sideIcon(item: com.pixelgram.desktop.core.SideItem, dark: Boolean): ImageVector = when (item) {
    com.pixelgram.desktop.core.SideItem.Theme -> if (dark) Icons.Outlined.DarkMode else Icons.Outlined.LightMode
    com.pixelgram.desktop.core.SideItem.Saved -> Icons.Outlined.Bookmark
    com.pixelgram.desktop.core.SideItem.Profile -> Icons.Outlined.AccountCircle
    com.pixelgram.desktop.core.SideItem.Contacts -> Icons.Outlined.Contacts
    com.pixelgram.desktop.core.SideItem.Calls -> Icons.Outlined.Call
    com.pixelgram.desktop.core.SideItem.Money -> Icons.Outlined.Diamond
    com.pixelgram.desktop.core.SideItem.NewGroup -> Icons.Outlined.Groups
    com.pixelgram.desktop.core.SideItem.NewChannel -> Icons.Outlined.Campaign
    com.pixelgram.desktop.core.SideItem.Settings -> Icons.Outlined.Settings
    com.pixelgram.desktop.core.SideItem.PixelSettings -> PixelgramLogo
}

@Composable
private fun MenuFooter() {
    var about by remember { mutableStateOf(false) }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val channel = { com.pixelgram.desktop.ui.main.Links.open(ChannelLink) }
    Column(Modifier.width(AccountsWidth).background(MaterialTheme.colorScheme.surfaceContainer).padding(start = 24.dp, end = 12.dp, top = 12.dp, bottom = 16.dp)) {
        FooterLink("pixelGram Desktop", muted, onClick = channel)
        Row(verticalAlignment = Alignment.CenterVertically) {
            BuildTooltip { FooterLink(com.pixelgram.desktop.core.tr("Version") + " " + com.pixelgram.desktop.BuildConfig.VERSION, muted, onClick = channel) }
            Text(" – ", style = MaterialTheme.typography.bodyMedium, color = muted)
            BuildTooltip { FooterLink(com.pixelgram.desktop.core.tr("About"), muted) { about = true } }
        }
    }
    if (about) AboutDialog { about = false }
}

@Composable
private fun FooterLink(text: String, color: Color, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    androidx.compose.material3.Text(
        text,
        style = MaterialTheme.typography.bodyMedium.copy(textDecoration = if (hovered) androidx.compose.ui.text.style.TextDecoration.Underline else null),
        color = color,
        modifier = Modifier
            .hoverable(interaction)
            .returnClickable(source = interaction, onClick = onClick)
            .pointerHoverIcon(androidx.compose.ui.input.pointer.PointerIcon.Hand),
    )
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun BuildTooltip(content: @Composable () -> Unit) {
    val build = com.pixelgram.desktop.BuildConfig.BUILD
    val lines = listOfNotNull(
        com.pixelgram.desktop.core.tr("Build date") + ": " + com.pixelgram.desktop.BuildConfig.BUILD_DATE,
        (com.pixelgram.desktop.core.tr("Build number") + ": " + build).takeIf { build > 0 },
        com.pixelgram.desktop.core.tr("Codename") + ": " + com.pixelgram.desktop.BuildConfig.CODENAME,
        "Java: " + System.getProperty("java.version"),
    )
    androidx.compose.material3.TooltipBox(
        positionProvider = androidx.compose.material3.TooltipDefaults.rememberTooltipPositionProvider(androidx.compose.material3.TooltipAnchorPosition.Above),
        tooltip = { PlainTooltip { androidx.compose.material3.Text(lines.joinToString("\n")) } },
        state = androidx.compose.material3.rememberTooltipState(),
    ) { content() }
}

@Composable
private fun AboutDialog(onDismiss: () -> Unit) {
    com.pixelgram.desktop.ui.components.expressive.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("pixelGram Desktop")
                Text(
                    com.pixelgram.desktop.core.tr("version") + " " + com.pixelgram.desktop.BuildConfig.VERSION + " " + com.pixelgram.desktop.BuildConfig.CODENAME,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AboutLine("Unofficial Telegram client with Material 3 Expressive, built on the ", "Telegram API", "https://core.telegram.org/api", ".")
                AboutLine("This software is licensed under ", "GNU GPL version 3", "https://www.gnu.org/licenses/gpl-3.0.html", ".")
                AboutLine("Source code is available on ", "GitHub", "https://github.com/JettaXP/pixelGram", ".")
                AboutLine("News and updates are posted in ", "@pixelgramclient", ChannelLink, ".")
            }
        },
        confirmButton = { androidx.compose.material3.Button(onClick = onDismiss) { Text("Close") } },
    )
}

@Composable
private fun AboutLine(before: String, link: String, url: String, after: String) {
    val color = MaterialTheme.colorScheme.primary
    androidx.compose.material3.Text(
        androidx.compose.ui.text.buildAnnotatedString {
            append(com.pixelgram.desktop.core.tr(before))
            withLink(androidx.compose.ui.text.LinkAnnotation.Url(url, androidx.compose.ui.text.TextLinkStyles(androidx.compose.ui.text.SpanStyle(color = color)))) { append(com.pixelgram.desktop.core.tr(link)) }
            append(after)
        },
        style = MaterialTheme.typography.bodyLarge,
    )
}

private const val ChannelLink = "https://t.me/pixelgramclient"
