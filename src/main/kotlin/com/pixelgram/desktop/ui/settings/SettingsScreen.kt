package com.pixelgram.desktop.ui.settings

import com.pixelgram.desktop.ui.icons.outlined.Videocam
import androidx.compose.foundation.layout.heightIn
import kotlin.math.roundToInt
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.focus.focusRequester
import com.pixelgram.desktop.ui.icons.outlined.Edit
import com.pixelgram.desktop.ui.icons.outlined.Event
import com.pixelgram.desktop.ui.icons.outlined.Verified
import com.pixelgram.desktop.ui.icons.outlined.Star
import com.pixelgram.desktop.ui.icons.outlined.WorkspacePremium
import com.pixelgram.desktop.ui.icons.outlined.Payments
import com.pixelgram.desktop.ui.icons.outlined.ContentCopy
import com.pixelgram.desktop.ui.icons.outlined.PushPin
import com.pixelgram.desktop.ui.icons.outlined.Delete
import com.pixelgram.desktop.ui.icons.automirrored.outlined.Reply
import com.pixelgram.desktop.ui.icons.outlined.Settings
import com.pixelgram.desktop.core.PythonRunner
import com.pixelgram.desktop.ui.icons.outlined.DataObject
import com.pixelgram.desktop.ui.icons.outlined.Computer
import com.pixelgram.desktop.ui.icons.outlined.Category
import com.pixelgram.desktop.ui.icons.outlined.FormatListBulleted
import com.pixelgram.desktop.ui.icons.outlined.Keyboard
import com.pixelgram.desktop.ui.icons.outlined.ArrowForward
import com.pixelgram.desktop.ui.icons.outlined.Language
import com.pixelgram.desktop.ui.icons.automirrored.outlined.Chat
import com.pixelgram.desktop.ui.icons.outlined.Person
import com.pixelgram.desktop.ui.icons.outlined.PersonAdd
import com.pixelgram.desktop.ui.icons.outlined.RestartAlt
import io.github.vinceglb.filekit.dialogs.openFilePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import com.pixelgram.desktop.ui.components.expressive.BasicAlertDialog
import com.pixelgram.desktop.ui.components.groupShapes
import com.pixelgram.desktop.ui.UpdatePanel
import com.pixelgram.desktop.ui.theme.EmojiVisualTransformation
import com.pixelgram.desktop.ui.OnEscape
import kotlinx.coroutines.launch
import java.io.File
import com.pixelgram.desktop.ui.main.BackupImportDialog
import com.pixelgram.desktop.ui.main.Attachments
import com.pixelgram.desktop.ui.main.ForwardDialog
import com.pixelgram.desktop.core.Backup
import com.pixelgram.desktop.ui.icons.outlined.Download
import com.pixelgram.desktop.ui.icons.outlined.Upload
import com.pixelgram.desktop.ui.icons.outlined.Code
import com.pixelgram.desktop.ui.icons.outlined.Info
import androidx.compose.material3.FilterChip
import com.pixelgram.desktop.core.AvatarKind
import androidx.compose.foundation.shape.RoundedCornerShape
import com.pixelgram.desktop.core.DoubleClickAction
import com.pixelgram.desktop.core.SwipeAction
import com.pixelgram.desktop.ui.main.icon
import com.pixelgram.desktop.ui.icons.outlined.SwipeLeft
import com.pixelgram.desktop.ui.icons.outlined.SwipeRight
import com.pixelgram.desktop.ui.components.PhoneText
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import com.pixelgram.desktop.ui.icons.Icons
import com.pixelgram.desktop.ui.icons.outlined.VpnKey
import com.pixelgram.desktop.ui.icons.automirrored.filled.ArrowBack
import com.pixelgram.desktop.ui.icons.automirrored.filled.KeyboardArrowRight
import com.pixelgram.desktop.ui.icons.automirrored.outlined.Logout
import com.pixelgram.desktop.ui.icons.automirrored.outlined.OpenInNew
import com.pixelgram.desktop.ui.icons.filled.Check
import com.pixelgram.desktop.ui.icons.filled.Close
import com.pixelgram.desktop.ui.icons.filled.MoreVert
import com.pixelgram.desktop.ui.icons.filled.AutoAwesome
import com.pixelgram.desktop.ui.icons.filled.BatterySaver
import com.pixelgram.desktop.ui.icons.filled.Category
import com.pixelgram.desktop.ui.icons.filled.ChatBubble
import com.pixelgram.desktop.ui.icons.filled.Computer
import com.pixelgram.desktop.ui.icons.filled.DataObject
import com.pixelgram.desktop.ui.icons.filled.Face
import com.pixelgram.desktop.ui.icons.filled.Folder
import com.pixelgram.desktop.ui.icons.filled.FormatListBulleted
import com.pixelgram.desktop.ui.icons.filled.Headphones
import com.pixelgram.desktop.ui.icons.filled.Info
import com.pixelgram.desktop.ui.icons.filled.Keyboard
import com.pixelgram.desktop.ui.icons.filled.Lock
import com.pixelgram.desktop.ui.icons.filled.Notifications
import com.pixelgram.desktop.ui.icons.filled.Palette
import com.pixelgram.desktop.ui.icons.filled.Person
import com.pixelgram.desktop.ui.icons.filled.RoundedCorner
import com.pixelgram.desktop.ui.icons.filled.Settings
import com.pixelgram.desktop.ui.icons.filled.Star
import com.pixelgram.desktop.ui.icons.filled.SwipeRight
import com.pixelgram.desktop.ui.icons.filled.TextFields
import com.pixelgram.desktop.ui.icons.filled.Translate
import com.pixelgram.desktop.ui.icons.filled.Tune
import com.pixelgram.desktop.ui.icons.filled.Videocam
import com.pixelgram.desktop.ui.icons.filled.VpnKey
import com.pixelgram.desktop.ui.icons.filled.WorkspacePremium
import com.pixelgram.desktop.ui.icons.automirrored.filled.Chat
import com.pixelgram.desktop.ui.icons.outlined.AccountCircle
import com.pixelgram.desktop.ui.icons.outlined.AlternateEmail
import com.pixelgram.desktop.ui.icons.outlined.AutoAwesome
import com.pixelgram.desktop.ui.icons.outlined.BatterySaver
import com.pixelgram.desktop.ui.icons.outlined.Campaign
import com.pixelgram.desktop.ui.icons.outlined.ChatBubbleOutline
import com.pixelgram.desktop.ui.icons.outlined.Devices
import com.pixelgram.desktop.ui.icons.outlined.Face
import com.pixelgram.desktop.ui.icons.outlined.RoundedCorner
import com.pixelgram.desktop.ui.icons.outlined.TextFields
import com.pixelgram.desktop.ui.icons.outlined.Folder
import com.pixelgram.desktop.ui.icons.outlined.Headphones
import com.pixelgram.desktop.ui.icons.outlined.Lock
import com.pixelgram.desktop.ui.icons.outlined.Notifications
import com.pixelgram.desktop.ui.icons.outlined.Numbers
import com.pixelgram.desktop.ui.icons.outlined.Palette
import com.pixelgram.desktop.ui.icons.outlined.Phone
import com.pixelgram.desktop.ui.icons.outlined.QrCode
import com.pixelgram.desktop.ui.icons.outlined.Search
import com.pixelgram.desktop.ui.icons.outlined.Translate
import com.pixelgram.desktop.ui.icons.outlined.Tune
import com.pixelgram.desktop.ui.components.expressive.AlertDialog
import com.pixelgram.desktop.ui.components.expressive.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import com.pixelgram.desktop.ui.components.expressive.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import com.pixelgram.desktop.ui.components.expressive.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedListItem
import com.pixelgram.desktop.ui.components.expressive.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import com.pixelgram.desktop.ui.components.Text
import com.pixelgram.desktop.ui.components.expressive.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.desktop.BuildConfig
import com.pixelgram.desktop.core.AppPaths
import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.core.EmojiStyle
import com.pixelgram.desktop.core.NotificationStyle
import com.pixelgram.desktop.core.Sounds
import com.pixelgram.desktop.core.SystemNotifications
import com.pixelgram.desktop.core.ThemeMode
import com.pixelgram.desktop.core.ToastSide
import com.pixelgram.desktop.telegram.ChatListKey
import com.pixelgram.desktop.telegram.Notifications
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.telegram.UiMessage
import com.pixelgram.desktop.telegram.fullName
import com.pixelgram.desktop.ui.AvatarShape
import com.pixelgram.desktop.ui.auth.QrCode
import com.pixelgram.desktop.ui.EasterEgg
import com.pixelgram.desktop.ui.PixelgramLogo
import com.pixelgram.desktop.ui.IsraelBlue
import com.pixelgram.desktop.ui.IsraelWhite
import com.pixelgram.desktop.ui.currentAppIconVariant
import com.pixelgram.desktop.ui.components.UsernameQrDialog
import com.pixelgram.desktop.ui.components.Avatar
import com.pixelgram.desktop.ui.components.AvatarImage
import com.pixelgram.desktop.ui.components.InfoGroup
import com.pixelgram.desktop.ui.components.InfoRow
import com.pixelgram.desktop.ui.components.ShapePreview
import com.pixelgram.desktop.ui.main.MessageBubble
import com.pixelgram.desktop.ui.main.formatChatDate
import com.pixelgram.desktop.ui.storage.MemoryContent
import com.pixelgram.desktop.ui.theme.EmojiText
import com.pixelgram.desktop.ui.theme.Matugen
import com.pixelgram.desktop.ui.theme.SeedColors
import com.pixelgram.desktop.ui.themedAppIcon
import com.pixelgram.desktop.ui.toShape
import it.tdlight.jni.TdApi
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

private enum class Section(val title: String, val icon: ImageVector, val filled: ImageVector? = null, val pixel: Boolean = false, val parent: Section? = null, val inline: Boolean = false) {
    Profile("My Profile", Icons.Outlined.Person, Icons.Filled.Person),
    Notifications("Notifications and Sounds", Icons.Outlined.Notifications, Icons.Filled.Notifications),
    Privacy("Privacy and Security", Icons.Outlined.Lock, Icons.Filled.Lock),
    ChatSettings("Chat Settings", Icons.Outlined.ChatBubbleOutline, Icons.Filled.ChatBubble),
    Folders("Folders", Icons.Outlined.Folder, Icons.Filled.Folder),
    Advanced("Advanced", Icons.Outlined.Tune, Icons.Filled.Tune),
    Proxy("Proxy", Icons.Outlined.VpnKey, Icons.Filled.VpnKey),
    SpeakersCamera("Speakers and Camera", Icons.Outlined.Headphones, Icons.Filled.Headphones),
    Battery("Battery and Animations", Icons.Outlined.BatterySaver, Icons.Filled.BatterySaver),
    Language("Language", Icons.Outlined.Translate, Icons.Filled.Translate),
    Premium("Telegram Premium", Icons.Outlined.WorkspacePremium, Icons.Filled.WorkspacePremium),
    Stars("Telegram Stars", Icons.Outlined.Star, Icons.Filled.Star),
    General("General", Icons.Outlined.Settings, Icons.Filled.Settings, pixel = true),
    Appearance("Appearance", Icons.Outlined.Palette, Icons.Filled.Palette, pixel = true),
    Chats("Chats", Icons.AutoMirrored.Outlined.Chat, Icons.AutoMirrored.Filled.Chat, pixel = true),
    Actions("Message actions", Icons.Outlined.SwipeRight, Icons.Filled.SwipeRight, pixel = true),
    Window("Window and system", Icons.Outlined.Computer, Icons.Filled.Computer, pixel = true),
    Streamer("Streamer mode", Icons.Outlined.Videocam, Icons.Filled.Videocam, pixel = true),
    Experimental("Experimental", Icons.Outlined.DataObject, Icons.Filled.DataObject, pixel = true),
    Other("Other", Icons.Outlined.Category, Icons.Filled.Category, pixel = true),
    Fonts("Fonts", Icons.Outlined.TextFields, Icons.Filled.TextFields, pixel = true, parent = Appearance),
    Avatars("Avatars", Icons.Outlined.Face, Icons.Filled.Face, pixel = true, parent = Appearance),
    AppIcon("App icon", Icons.Outlined.AutoAwesome, Icons.Filled.AutoAwesome, pixel = true, parent = Appearance),
    Bubbles("Message bubbles", Icons.Outlined.ChatBubbleOutline, Icons.Filled.ChatBubble, pixel = true, parent = Appearance, inline = true),
    Corners("Corners", Icons.Outlined.RoundedCorner, Icons.Filled.RoundedCorner, pixel = true, parent = Appearance, inline = true),
    FolderStyle("Chat folders", Icons.Outlined.Folder, Icons.Filled.Folder, pixel = true, parent = Appearance, inline = true),
    Navigation("Side menu and settings", Icons.Outlined.FormatListBulleted, Icons.Filled.FormatListBulleted, pixel = true, parent = Appearance, inline = true),
    Cursor("Cursor", Icons.Outlined.Keyboard, Icons.Filled.Keyboard, pixel = true, parent = Chats),
    About("About", Icons.Outlined.Info, Icons.Filled.Info, pixel = true, parent = Other, inline = true),
}

private val Section.activeIcon: ImageVector get() = filled ?: icon

private val Section.subsections: List<Section> get() = Section.entries.filter { it.parent == this && !it.inline }

private val Section.shownAs: Section get() = if (inline) parent ?: this else this

private val QrAvatarSize = 80.dp
private const val DisabledAlpha = 0.38f

private const val ScaleStep = 5f

private const val PixelPreferencesTitle = "pixelGram Preferences"
private const val TitleDotsMs = 450L
private const val HighlightHoldMs = 2_500L
private val SettingsMenuWidth = 220.dp

private fun searchSettings(raw: String): List<Pair<Section, String?>> {
    val query = raw.trim()
    if (query.isEmpty()) return emptyList()
    fun matches(text: String) = text.contains(query, ignoreCase = true) || com.pixelgram.desktop.core.tr(text).contains(query, ignoreCase = true)
    val sections = Section.entries.filter { matches(it.title) }.map { it to null as String? }
    val items = SettingsIndex.mapNotNull { (name, title) ->
        val target = Section.entries.firstOrNull { it.name == name } ?: return@mapNotNull null
        if (matches(title)) target to title else null
    }
    return (sections + items).distinct().take(SearchLimit)
}

private const val SearchLimit = 40

@Composable
private fun SearchResultRow(index: Int, count: Int, target: Section, title: String?, onClick: () -> Unit) {
    val path = buildList {
        add(com.pixelgram.desktop.core.tr("Settings"))
        if (target.pixel) add(com.pixelgram.desktop.core.tr(PixelPreferencesTitle))
        target.parent?.let { add(com.pixelgram.desktop.core.tr(it.title)) }
        if (title != null) add(com.pixelgram.desktop.core.tr(target.title))
    }.joinToString(" › ")
    androidx.compose.material3.SegmentedListItem(
        colors = com.pixelgram.desktop.ui.components.rowColors(),
        onClick = onClick,
        shapes = com.pixelgram.desktop.ui.components.groupShapes(index, count),
        leadingContent = { Icon(target.icon, contentDescription = null) },
        supportingContent = {
            androidx.compose.material3.Text(path, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        },
    ) {
        Text(title ?: target.title, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
    }
}
private const val ChannelUsername = "pixelgramclient"
private const val ChannelUrl = "https://t.me/$ChannelUsername"
private const val GitHubUrl = "https://github.com/JettaXP/pixelGram"
private const val WebsiteHost = "pixelgram.jettax.xyz"

@Composable
fun SettingsScreen(
    telegram: Telegram,
    settings: AppSettings,
    startInPreferences: Boolean = false,
    onOpenProfile: () -> Unit,
    onOpenChat: (Long) -> Unit,
    onBack: () -> Unit,
    onAddAccount: (() -> Unit)? = null,
) {
    com.pixelgram.desktop.ui.main.WalletHost()
    var section by rememberSaveable {
        val initial = System.getProperty("pixelgram.section")
        mutableStateOf(
            Section.entries.firstOrNull { it.name == initial }
                ?: if (startInPreferences) Section.General else Section.Profile
        )
    }
    var inPreferences by rememberSaveable { mutableStateOf(section.pixel) }
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    var highlight by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(highlight) {
        if (highlight != null) {
            kotlinx.coroutines.delay(HighlightHoldMs)
            highlight = null
        }
    }
    val openResult = { target: Section, title: String? ->
        inPreferences = target.pixel
        section = target
        highlight = title
        searching = false
        query = ""
    }
    val linkRequest = SettingsLink.request
    LaunchedEffect(linkRequest) {
        val key = linkRequest ?: return@LaunchedEffect
        SettingsLink.request = null
        val found = SettingsLink.resolve(key)
        if (found != null) {
            val target = Section.entries.firstOrNull { it.name == found.first }
            if (target != null) openResult(target, found.second)
        } else {
            openResult(Section.General, null)
        }
    }
    OnEscape {
        val parent = section.parent
        if (searching) {
            searching = false
            query = ""
        } else if (parent != null) {
            section = parent
        } else if (inPreferences) {
            inPreferences = false
            section = Section.Profile
        } else {
            onBack()
        }
        true
    }
    val materialYou = settings.settingsStyle.value == com.pixelgram.desktop.core.SettingsStyle.MaterialYou
    SettingsLinkHost {
    Surface(color = if (materialYou) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxSize()) {
        Row {
            Column(
                Modifier
                    .width(320.dp)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        if (inPreferences) {
                            inPreferences = false
                            section = Section.Profile
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    var titleDots by remember { mutableStateOf(false) }
                    LaunchedEffect(inPreferences) {
                        if (inPreferences) {
                            titleDots = true
                            kotlinx.coroutines.delay(TitleDotsMs)
                            titleDots = false
                        } else {
                            titleDots = false
                        }
                    }
                    val titleFx = effects<Float>()
                    val titleSlide = MaterialTheme.motionScheme.fastSpatialSpec<IntOffset>()
                    AnimatedContent(
                        targetState = when {
                            !inPreferences -> "Settings"
                            titleDots -> "•••"
                            else -> PixelPreferencesTitle
                        },
                        transitionSpec = {
                            val involved = targetState == "•••" || initialState == "•••"
                            (if (involved) slideInHorizontally(titleSlide) { it / 10 } + fadeIn(titleFx) else fadeIn(titleFx)) togetherWith
                                (if (involved) slideOutHorizontally(titleSlide) { -it / 10 } + fadeOut(titleFx) else fadeOut(titleFx))
                        },
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier.weight(1f),
                    ) { title ->
                        Text(
                            title,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            softWrap = false,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        )
                    }
                    AnimatedVisibility(
                        visible = !inPreferences,
                        enter = fadeIn(effects()) + scaleIn(MaterialTheme.motionScheme.fastSpatialSpec()),
                        exit = fadeOut(effects()) + scaleOut(MaterialTheme.motionScheme.fastSpatialSpec()),
                    ) {
                      Row {
                        IconButton(onClick = {
                            searching = !searching
                            query = ""
                        }) {
                            Icon(Icons.Outlined.Search, contentDescription = "Search")
                        }
                        Box {
                            IconButton(onClick = { menuOpen = true }) {
                                Icon(Icons.Filled.MoreVert, contentDescription = "More")
                            }
                            com.pixelgram.desktop.ui.components.GroupedMenu(expanded = menuOpen, onDismiss = { menuOpen = false }) {
                                com.pixelgram.desktop.ui.components.MenuGroups(
                                    listOf(
                                        listOfNotNull(
                                            onAddAccount?.let { add ->
                                                com.pixelgram.desktop.ui.components.MenuEntry(Icons.Outlined.PersonAdd, "Add Account") {
                                                    menuOpen = false
                                                    add()
                                                }
                                            },
                                            com.pixelgram.desktop.ui.components.MenuEntry(Icons.Outlined.Edit, "Edit profile") {
                                                menuOpen = false
                                                section = Section.Profile
                                            },
                                        ),
                                        listOf(
                                            com.pixelgram.desktop.ui.components.MenuEntry(
                                                Icons.AutoMirrored.Outlined.Logout,
                                                "Log out",
                                                MaterialTheme.colorScheme.error,
                                            ) {
                                                menuOpen = false
                                                telegram.logOut()
                                            },
                                        ),
                                    ),
                                    width = SettingsMenuWidth,
                                )
                            }
                        }
                      }
                    }
                }
                Spacer(Modifier.height(8.dp))
                val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
                val paneFx = effects<Float>()
                AnimatedContent(
                    targetState = inPreferences,
                    transitionSpec = {
                        val direction = if (targetState) 1 else -1
                        (slideInHorizontally(spatial) { it / 4 * direction } + fadeIn(paneFx)) togetherWith
                            (slideOutHorizontally(spatial) { -it / 4 * direction } + fadeOut(paneFx))
                    },
                ) { preferencesPane ->
                  Column {
                if (preferencesPane) {
                    PreferencesHeader(telegram, settings)
                    val flatNav = settings.settingsStyle.value == com.pixelgram.desktop.core.SettingsStyle.MaterialYou
                    Box(Modifier.padding(start = if (flatNav) 16.dp else 0.dp)) { Header("Categories") }
                    val items = Section.entries.filter { it.pixel && it.parent == null }
                    SegmentedGroup {
                        items.forEachIndexed { index, item ->
                            NavItem(index, items.size, item.title, item.icon, item.activeIcon, item == section || item == section.parent, settings.settingsStyle.value == com.pixelgram.desktop.core.SettingsStyle.MaterialYou) {
                                section = item
                            }
                        }
                    }
                } else {
                    val searchFocus = remember { androidx.compose.ui.focus.FocusRequester() }
                    LaunchedEffect(searching) {
                        if (searching) {
                            withFrameNanos { }
                            runCatching { searchFocus.requestFocus() }
                        }
                    }
                    Reveal(searching) {
                        OutlinedTextField(
                            value = query,
                            visualTransformation = EmojiVisualTransformation,
                            onValueChange = { query = it },
                            label = { Text("Search settings") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).focusRequester(searchFocus),
                        )
                    }
                    val items = if (query.isBlank()) Section.entries.filter { !it.pixel && it != Section.Profile } else emptyList()
                    val results = remember(query, com.pixelgram.desktop.core.I18n.code) { searchSettings(query) }
                    if (query.isNotBlank()) {
                        if (results.isEmpty()) {
                            Text("No results", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(8.dp))
                        }
                        SegmentedGroup {
                            results.forEachIndexed { index, (target, title) ->
                                SearchResultRow(index, results.size, target, title) { openResult(target, title) }
                            }
                        }
                    }
                    Reveal(query.isBlank()) {
                        Column {
                            ProfileCard(telegram, settings, selected = section == Section.Profile) { section = Section.Profile }
                            Spacer(Modifier.height(12.dp))
                            PreferencesEntry {
                                inPreferences = true
                                section = Section.General
                            }
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
                        modifier = Modifier.animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()),
                    ) {
                        items.forEachIndexed { index, item ->
                            key(item) {
                                NavItem(index, items.size, item.title, item.icon, item.activeIcon, item == section, settings.settingsStyle.value == com.pixelgram.desktop.core.SettingsStyle.MaterialYou) {
                                    section = item
                                }
                            }
                        }
                    }
                }
                  }
                }
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(top = 8.dp, end = 8.dp, bottom = 8.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = if (materialYou) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surface,
            ) {
                val sectionSpatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
                val sectionIn = effects<Float>()
                val sectionOut = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
                AnimatedContent(
                    targetState = section.shownAs,
                    transitionSpec = {
                        val direction = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                        (slideInVertically(sectionSpatial) { it / 12 * direction } + fadeIn(sectionIn)) togetherWith
                            fadeOut(sectionOut)
                    },
                ) { shown ->
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp)
                        .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (shown.pixel) {
                        Text(
                            listOfNotNull(PixelPreferencesTitle, shown.parent?.title).joinToString(" › ") { com.pixelgram.desktop.core.tr(it) },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        shown.parent?.let { parent ->
                            IconButton(onClick = { section = parent }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        }
                        Text(shown.title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                        if (shown == Section.Profile) AccountMenuButton(telegram, onAddAccount)
                    }
                    Spacer(Modifier.height(8.dp))
                    androidx.compose.runtime.CompositionLocalProvider(com.pixelgram.desktop.ui.components.LocalHighlightText provides highlight) {
                    when (shown) {
                        Section.General -> GeneralSection(settings)
                        Section.Appearance, Section.Bubbles, Section.Corners, Section.FolderStyle, Section.Navigation -> AppearanceSection(settings) { section = it }
                        Section.Chats -> ChatsSection(settings) { section = it }
                        Section.Window -> WindowSection(settings)
                        Section.Streamer -> StreamerSection(settings)
                        Section.Experimental -> ExperimentalSection(settings)
                        Section.Other, Section.About -> OtherSection(telegram, settings, onOpenChat) { section = it }
                        Section.Fonts -> FontsSection(settings)
                        Section.Actions -> ActionsSection(settings)
                        Section.Avatars -> AvatarsSection(settings)
                        Section.AppIcon -> AppIconSection(settings)
                        Section.Cursor -> CursorSection(settings)
                        Section.Privacy -> PrivacySection(telegram, settings)
                        Section.ChatSettings -> ChatSettingsSection(settings)
                        Section.Folders -> FoldersSection(telegram, settings)
                        Section.Advanced -> AdvancedSection(telegram, settings)
                        Section.Proxy -> ProxySection(telegram, settings)
                        Section.Language -> LanguageSection(settings)
                        Section.Premium -> com.pixelgram.desktop.ui.premium.PremiumSection(telegram)
                        Section.Stars -> com.pixelgram.desktop.ui.premium.StarsSection(telegram)
                        Section.Profile -> com.pixelgram.desktop.ui.profile.ProfileContent(telegram, settings, onOpenChat)
                        Section.Notifications -> NotificationsSection(telegram, settings)
                        Section.Battery -> BatterySection(settings)
                        Section.SpeakersCamera -> DevicesSection(settings)
                    }
                    }
                }
                }
            }
        }
    }
    }
}

@Composable
private fun ProfileCard(telegram: Telegram, settings: AppSettings, selected: Boolean, onClick: () -> Unit) {
    val me = telegram.me ?: return
    val activeUsernames = me.usernames?.activeUsernames?.toList().orEmpty()
    val username = activeUsernames.firstOrNull()
    var showQr by remember { mutableStateOf(false) }
    val container by androidx.compose.animation.animateColorAsState(
        if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        MaterialTheme.motionScheme.defaultEffectsSpec(),
    )
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.extraLarge,
        color = container,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Avatar(me.fullName(), me.profilePhoto?.small, telegram, settings, size = 64.dp)
            Column(Modifier.weight(1f)) {
                EmojiText(me.fullName(), style = MaterialTheme.typography.titleLargeEmphasized, maxLines = 1)
                me.phoneNumber?.takeIf { it.isNotEmpty() }?.let {
                    PhoneText(it, style = MaterialTheme.typography.bodyMedium)
                }
                if (activeUsernames.isNotEmpty()) {
                    Text(
                        activeUsernames.joinToString(" · ") { "@$it" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            if (username != null) {
                IconButton(onClick = { showQr = true }) {
                    Icon(Icons.Outlined.QrCode, contentDescription = "QR code")
                }
            }
        }
    }
    if (showQr && username != null) {
        UsernameQrDialog(username, me.fullName(), me.profilePhoto, telegram) { showQr = false }
    }
}

@Composable
private fun PreferencesHeader(telegram: Telegram, settings: AppSettings) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
    ) {
        Crossfade(targetState = currentAppIconVariant(settings), animationSpec = com.pixelgram.desktop.ui.components.Motion.effects()) { variant ->
            themedAppIcon(variant)?.let { Image(it, contentDescription = null, modifier = Modifier.size(96.dp)) }
        }
        Text("pixelGram Desktop", style = MaterialTheme.typography.titleLargeEmphasized)
        Surface(
            onClick = { EasterEgg.tap(telegram) },
            shape = CircleShape,
            color = if (EasterEgg.israel) IsraelWhite else MaterialTheme.colorScheme.secondaryContainer,
            contentColor = if (EasterEgg.israel) IsraelBlue else MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(top = 6.dp),
        ) {
            Text(
                listOf("v${BuildConfig.VERSION}", BuildConfig.CODENAME).filter { it.isNotBlank() }.joinToString(" · "),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
internal fun SegmentedGroup(content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        content()
    }
}

@Composable
private fun AccountMenuButton(telegram: Telegram, onAddAccount: (() -> Unit)?) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "More")
        }
        com.pixelgram.desktop.ui.components.GroupedMenu(expanded = open, onDismiss = { open = false }) {
            com.pixelgram.desktop.ui.components.MenuGroups(
                listOf(
                    listOfNotNull(
                        onAddAccount?.let { add ->
                            com.pixelgram.desktop.ui.components.MenuEntry(Icons.Outlined.PersonAdd, "Add Account") {
                                open = false
                                add()
                            }
                        },
                    ),
                    listOf(
                        com.pixelgram.desktop.ui.components.MenuEntry(Icons.AutoMirrored.Outlined.Logout, "Log out", MaterialTheme.colorScheme.error) {
                            open = false
                            telegram.logOut()
                        },
                    ),
                ),
                width = SettingsMenuWidth,
            )
        }
    }
}

@Composable
private fun NavItem(
    index: Int,
    count: Int,
    title: String,
    icon: ImageVector,
    activeIcon: ImageVector,
    selected: Boolean,
    flat: Boolean,
    onClick: () -> Unit,
) {
    val shown = if (selected) activeIcon else icon
    if (!flat) {
        SegmentedListItem(
            colors = com.pixelgram.desktop.ui.components.rowColors(),
            selected = selected,
            onClick = onClick,
            shapes = groupShapes(index, count),
            leadingContent = { Icon(shown, contentDescription = null) },
        ) {
            Text(title)
        }
        return
    }
    val colors = MaterialTheme.colorScheme
    val background by androidx.compose.animation.animateColorAsState(
        if (selected) colors.primary else Color.Transparent,
        MaterialTheme.motionScheme.defaultEffectsSpec(),
    )
    val content = if (selected) colors.onPrimary else colors.onSurface
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(FlatNavHeight)
            .clip(CircleShape)
            .background(background)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
    ) {
        Icon(shown, contentDescription = null, tint = if (selected) colors.onPrimary else colors.onSurfaceVariant)
        Text(title, style = MaterialTheme.typography.titleMedium, color = content, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
    }
}

private val FlatNavHeight = 56.dp

@Composable
private fun SettingsStyleChoice(settings: AppSettings) {
    ConnectedChoice(
        listOf(com.pixelgram.desktop.core.SettingsStyle.Expressive to "Expressive", com.pixelgram.desktop.core.SettingsStyle.MaterialYou to "Material You"),
        settings.settingsStyle.value,
        { settings.settingsStyle.value = it },
        translate = false,
        separate = true,
    )
}

private val SeparateGap = 8.dp

@Composable
fun PixelSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    interactionSource: MutableInteractionSource? = null,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        interactionSource = interactionSource,
        thumbContent = {
            Icon(
                imageVector = if (checked) Icons.Filled.Check else Icons.Filled.Close,
                contentDescription = null,
                modifier = Modifier.size(SwitchDefaults.IconSize),
            )
        },
    )
}

@Composable
private fun PreferencesEntry(onClick: () -> Unit) {
    ListItem(
        modifier = Modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .clickable(onClick = onClick),
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            headlineColor = MaterialTheme.colorScheme.onPrimaryContainer,
            supportingColor = MaterialTheme.colorScheme.onPrimaryContainer,
            leadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            trailingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        leadingContent = { Icon(PixelgramLogo, contentDescription = null) },
        headlineContent = { Text(PixelPreferencesTitle) },
        supportingContent = { Text("Appearance, avatars, bubbles") },
        trailingContent = {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        },
    )
}

@Composable
internal fun Header(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
    )
}

@Composable
internal fun <T> effects() = MaterialTheme.motionScheme.defaultEffectsSpec<T>()

@Composable
internal fun Reveal(visible: Boolean, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(effects()),
        exit = shrinkVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeOut(effects()),
    ) {
        content()
    }
}

@Composable
internal fun AnimatedDescription(text: String) {
    val fx = effects<Float>()
    val size = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            fadeIn(fx) togetherWith fadeOut(fx) using SizeTransform(sizeAnimationSpec = { _, _ -> size })
        },
    ) {
        Description(it)
    }
}

@Composable
internal fun Description(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
internal fun SwitchRow(
    index: Int,
    count: Int,
    title: String,
    subtitle: String?,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    SegmentedListItem(
        colors = com.pixelgram.desktop.ui.components.rowColors(),
        onClick = { onChange(!checked) },
        shapes = groupShapes(index, count),
        supportingContent = subtitle?.let { { Text(it) } },
        trailingContent = {
            PixelSwitch(checked = checked, onCheckedChange = null, interactionSource = interaction)
        },
        interactionSource = interaction,
    ) {
        Text(title)
    }
}

@Composable
private fun GeneralSection(settings: AppSettings) {
    Header("Messages")
    SegmentedGroup {
        SwitchRow(
            index = 0,
            count = 2,
            title = "Seconds in message time",
            subtitle = "Show 18:52:33 instead of 18:52 under messages.",
            checked = settings.messageSeconds.value,
            onChange = { settings.messageSeconds.value = it },
        )
        SwitchRow(
            index = 1,
            count = 2,
            title = "Disable number rounding",
            subtitle = "Show 1,234 views instead of 1.2K.",
            checked = settings.exactNumbers.value,
            onChange = { settings.exactNumbers.value = it },
        )
    }
    Header("Text")
    SwitchRow(
        index = 0,
        count = 1,
        title = "Filter Zalgo",
        subtitle = "Removes stacked Zalgo symbols from names and messages.",
        checked = settings.zalgoFilter.value,
        onChange = { settings.zalgoFilter.value = it },
    )
    Header("Privacy")
    SwitchRow(
        index = 0,
        count = 1,
        title = "Hide my phone number",
        subtitle = "Cover your number with Material shapes in your profile and settings. Click it to peek.",
        checked = settings.hidePhone.value,
        onChange = { settings.hidePhone.value = it },
    )
    Header("Mini apps")
    SwitchRow(0, 1, "Spoof client as Android", "Mini apps see pixelGram as Telegram for Android. Some apps unlock mobile-only features.", settings.miniAppsAndroid.value) {
        settings.miniAppsAndroid.value = it
    }
}

@Composable
private fun AppearanceSection(settings: AppSettings, onOpen: (Section) -> Unit) {
    Header("Icons")
    ConnectedChoice(
        listOf(
            com.pixelgram.desktop.core.IconPack.Material to "Material",
            com.pixelgram.desktop.core.IconPack.Solar to "Solar",
            com.pixelgram.desktop.core.IconPack.Telegram to "Telegram",
            com.pixelgram.desktop.core.IconPack.Remix to "Remix",
        ),
        settings.iconPack.value,
        { settings.iconPack.value = it },
    )
    androidx.compose.animation.AnimatedVisibility(settings.iconPack.value == com.pixelgram.desktop.core.IconPack.Material, enter = com.pixelgram.desktop.ui.components.Motion.appear(), exit = com.pixelgram.desktop.ui.components.Motion.disappear()) {
        SegmentedGroup {
            SwitchRow(0, 1, "Rounded icons", "Material Symbols Rounded instead of the sharp outlined style", settings.roundedIcons.value) { settings.roundedIcons.value = it }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(vertical = 4.dp)) {
        listOf(
            Icons.Outlined.Search, Icons.Outlined.Settings, Icons.AutoMirrored.Outlined.Reply, Icons.Outlined.ContentCopy,
            Icons.Outlined.PushPin, Icons.Outlined.Delete, Icons.Outlined.Notifications, Icons.Outlined.Lock,
        ).forEach { Icon(it, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
    AnimatedDescription(
        when (settings.iconPack.value) {
            com.pixelgram.desktop.core.IconPack.Material -> "Material Symbols by Google."
            com.pixelgram.desktop.core.IconPack.Solar -> "Solar Icon Set by 480 Design."
            com.pixelgram.desktop.core.IconPack.Telegram -> "Icons from Telegram Desktop."
            com.pixelgram.desktop.core.IconPack.Remix -> "Remix Icon by Remix Design."
        },
    )
    SegmentedGroup {
        SwitchRow(0, 2, "Scrollbars", "Thin scrollbars in the chat list and the player", settings.scrollbars.value) { settings.scrollbars.value = it }
        SwitchRow(1, 2, "Snow", "Snowflakes slowly drift down across the window.", settings.snow.value) { settings.snow.value = it }
    }
    Header("Emoji")
    EmojiStyleChoice(settings)
    Header("Chat list title")
    Description("The text above the chat list. Your username updates when you change it.")
    ConnectedChoice(
        listOf(
            com.pixelgram.desktop.core.TitleText.App to "pixelGram",
            com.pixelgram.desktop.core.TitleText.Username to "Username",
            com.pixelgram.desktop.core.TitleText.Custom to "Custom text",
        ),
        settings.titleText.value,
        { settings.titleText.value = it },
    )
    Reveal(settings.titleText.value == com.pixelgram.desktop.core.TitleText.Custom) {
        OutlinedTextField(
            value = settings.titleCustom.value,
            visualTransformation = EmojiVisualTransformation,
            onValueChange = { settings.titleCustom.value = it.replace("\n", "").take(TitleLimit) },
            label = { Text("Title text") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
    SubsectionLinks(Section.Appearance, onOpen)
    InlineSection(Section.Bubbles) { BubblesSection(settings) }
    InlineSection(Section.Corners) { CornersSection(settings) }
    InlineSection(Section.FolderStyle) { FolderStyleSection(settings) }
    InlineSection(Section.Navigation) { NavigationSection(settings) }
}

@Composable
private fun InlineSection(section: Section, content: @Composable () -> Unit) {
    Spacer(Modifier.height(12.dp))
    Text(section.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 4.dp))
    content()
}

@Composable
private fun AppIconSection(settings: AppSettings) {
    SwitchRow(
        index = 0,
        count = 1,
        title = "Dynamic app icon",
        subtitle = "Recolor the app icon to match your Material 3 palette.",
        checked = settings.dynamicAppIcon.value,
        onChange = { settings.dynamicAppIcon.value = it },
    )
    AnimatedVisibility(
        visible = !settings.dynamicAppIcon.value,
        enter = com.pixelgram.desktop.ui.components.Motion.appear(),
        exit = com.pixelgram.desktop.ui.components.Motion.disappear(),
    ) {
        AppIconPicker(settings)
    }
}

@Composable
private fun AppIconPicker(settings: AppSettings) {
    val active = settings.appIconVariant.value.let { if (it == "Google 12") "Google" else it }
    val defaultPicked = com.pixelgram.desktop.ui.AppIcons.variants.firstOrNull { it.name == active }?.name
        ?: com.pixelgram.desktop.ui.AppIcons.variants.first().name
    var picked by remember(active) { mutableStateOf(defaultPicked) }
    if (remember(picked) { com.pixelgram.desktop.ui.AppIcons.variantPainter(picked) } == null) return

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                com.pixelgram.desktop.ui.AppIcons.variants.forEach { variant ->
                    val selected = picked == variant.name
                    val tile by animateColorAsState(
                        if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        MaterialTheme.motionScheme.defaultEffectsSpec(),
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(AppIconCardWidth)
                            .clip(MaterialTheme.shapes.large)
                            .background(tile)
                            .clickable { picked = variant.name }
                            .padding(12.dp),
                    ) {
                        Box {
                            val icon = remember(variant.name) { com.pixelgram.desktop.ui.AppIcons.variantPainter(variant.name) }
                            icon?.let { Image(it, contentDescription = null, modifier = Modifier.size(AppIconTileSize).clip(CircleShape)) }
                            androidx.compose.animation.AnimatedVisibility(
                                selected,
                                enter = scaleIn(com.pixelgram.desktop.ui.components.Motion.spatial()) + fadeIn(com.pixelgram.desktop.ui.components.Motion.effects()),
                                exit = scaleOut(com.pixelgram.desktop.ui.components.Motion.fastSpatial()) + fadeOut(com.pixelgram.desktop.ui.components.Motion.fastEffects()),
                                modifier = Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = 6.dp),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(AppIconBadgeSize),
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(4.dp))
                                }
                            }
                        }
                        Text(variant.name, style = MaterialTheme.typography.labelMedium, maxLines = 1, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(onClick = { settings.appIconVariant.value = picked }, shape = CircleShape, enabled = picked != active) {
                    Text("Apply")
                }
            }
        }
    }
}

private val AppIconPreviewSize = 128.dp
private val AppIconTileSize = 56.dp
private val AppIconBadgeSize = 22.dp
private val AppIconCardWidth = 104.dp

@Composable
private fun ColorsSection(settings: AppSettings) {
    Header("Your colors")
    Description("Pick a style. Expressive, Vibrant and the others are the bright Material 3 Expressive schemes from Google's Material color utilities.")
    ColorStyleRow(settings)

    Header("Select a color")
    Description("Slide to pick any hue, or use one of the presets below.")
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { HueSlider(settings) }
        ResetButton(settings.seedColor)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(vertical = 8.dp)) {
        SeedColors.forEach { seed ->
            val selected = settings.seedColor.value == seed
            val ring by animateDpAsState(if (selected) 3.dp else 0.dp, MaterialTheme.motionScheme.fastSpatialSpec())
            val scale by animateFloatAsState(if (selected) 1f else 0.88f, MaterialTheme.motionScheme.fastSpatialSpec())
            Box(
                Modifier
                    .size(40.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(CircleShape)
                    .background(Color(seed))
                    .then(
                        if (ring > 0.dp) {
                            Modifier.border(ring, MaterialTheme.colorScheme.onSurface, CircleShape)
                        } else {
                            Modifier
                        }
                    )
                    .graphicsLayer { alpha = if (settings.israelLogo.value) DisabledAlpha else 1f }
                    .clickable(enabled = !settings.israelLogo.value) { settings.seedColor.value = seed },
            )
        }
    }

    if (AppPaths.isLinux) {
        Header("Material You (matugen)")
        SwitchRow(
            index = 0,
            count = 1,
            title = "Dynamic colors from matugen",
            subtitle = "Colors follow your wallpaper. Overrides the accent color.",
            checked = settings.matugen.value,
            onChange = {
                if (!settings.israelLogo.value) {
                    settings.matugen.value = it
                    if (it) Matugen.exportTemplate()
                }
            },
        )
        val configured by androidx.compose.runtime.produceState(Matugen.configured()) {
            while (true) {
                value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { Matugen.configured() }
                kotlinx.coroutines.delay(ConfigCheckMs)
            }
        }
        Reveal(!configured) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Description(
                    "Add these lines to ~/.config/matugen/config.toml, then run matugen. " +
                        "pixelGram applies new colors automatically."
                )
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        Matugen.configSnippet,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                    )
                }
                OutlinedButton(onClick = {
                    Matugen.exportTemplate()
                    Toolkit.getDefaultToolkit().systemClipboard
                        .setContents(StringSelection(Matugen.configSnippet), null)
                }) {
                    Text("Copy config")
                }
            }
        }
    }
}

private const val ConfigCheckMs = 3000L

@Composable
private fun NavigationSection(settings: AppSettings) {
    Header("Side menu")
    Description("Over the chats keeps the window still and dims it. Push aside moves the chats to make room for the menu.")
    ConnectedChoice(
        listOf(com.pixelgram.desktop.core.SideMenuStyle.Overlay to "Over the chats", com.pixelgram.desktop.core.SideMenuStyle.Push to "Push aside"),
        settings.sideMenuStyle.value,
        { settings.sideMenuStyle.value = it },
    )

    SegmentedGroup {
