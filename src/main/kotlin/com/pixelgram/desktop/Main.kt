package com.pixelgram.desktop

import androidx.compose.ui.window.MenuBar
import com.pixelgram.desktop.ui.components.expressive.OutlinedButton
import com.pixelgram.desktop.ui.BackSwipeIndicator
import com.pixelgram.desktop.core.AppLock
import com.pixelgram.desktop.ui.LockScreen
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import com.pixelgram.desktop.ui.EasterEgg
import com.pixelgram.desktop.ui.EasterEggOverlay
import com.pixelgram.desktop.ui.main.BotAnswer
import com.pixelgram.desktop.ui.main.TopNotice
import com.pixelgram.desktop.ui.main.AudioQueueEffects
import com.pixelgram.desktop.core.Updater
import androidx.compose.ui.graphics.toArgb
import androidx.compose.runtime.DisposableEffect
import com.pixelgram.desktop.core.UrlScheme
import com.pixelgram.desktop.ui.main.Links
import com.pixelgram.desktop.core.InstanceState
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.Key
import com.pixelgram.desktop.ui.EscapeStack
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.pixelgram.desktop.ui.main.VideoPlayerWindow
import com.pixelgram.desktop.ui.main.VideoPlayer
import androidx.compose.ui.ExperimentalComposeUiApi
import javax.swing.JOptionPane
import com.pixelgram.desktop.ui.CrashHandler
import com.pixelgram.desktop.ui.components.Text
import com.pixelgram.desktop.core.SingleInstance
import androidx.compose.ui.window.LocalWindowExceptionHandlerFactory
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.runtime.CompositionLocalProvider
import com.pixelgram.desktop.ui.main.ChatView
import com.pixelgram.desktop.ui.main.ChatWindows
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.runtime.mutableIntStateOf
import io.github.vinceglb.filekit.FileKit
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.pixelgram.desktop.core.AppPaths
import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.core.MacSystem
import com.pixelgram.desktop.core.NotificationStyle
import com.pixelgram.desktop.core.Sounds
import com.pixelgram.desktop.core.SystemNotifications
import com.pixelgram.desktop.telegram.Accounts
import com.pixelgram.desktop.telegram.AuthState
import com.pixelgram.desktop.telegram.Notifications
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.telegram.loadDemo
import com.pixelgram.desktop.ui.AppIcons
import com.pixelgram.desktop.ui.PixelTray
import com.pixelgram.desktop.ui.ResizeHandles
import com.pixelgram.desktop.ui.Screen
import com.pixelgram.desktop.ui.MacTitleBar
import com.pixelgram.desktop.ui.TitleBar
import com.pixelgram.desktop.ui.rememberWindowChrome
import com.pixelgram.desktop.ui.auth.AuthScreen
import com.pixelgram.desktop.ui.main.Attachments
import com.pixelgram.desktop.ui.main.PhotoViewer
import com.pixelgram.desktop.ui.main.PhotoViewerOverlay
import com.pixelgram.desktop.ui.main.MainScreen
import com.pixelgram.desktop.ui.notify.ToastData
import com.pixelgram.desktop.ui.notify.ToastStack
import com.pixelgram.desktop.ui.notify.ToastWindow
import com.pixelgram.desktop.ui.notify.testToast
import com.pixelgram.desktop.ui.notify.toastFor
import com.pixelgram.desktop.ui.people.CallsScreen
import com.pixelgram.desktop.ui.people.ContactsScreen
import com.pixelgram.desktop.ui.profile.ProfileScreen
import com.pixelgram.desktop.ui.settings.SettingsScreen
import com.pixelgram.desktop.ui.theme.Emoji3D
import com.pixelgram.desktop.ui.theme.EmojiFonts
import com.pixelgram.desktop.ui.theme.PixelTheme
import com.pixelgram.desktop.ui.theme.appColorScheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.SystemTray
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import kotlinx.coroutines.MainScope

private val trainingRun = java.lang.Boolean.getBoolean("compose.aot.training-run")

@OptIn(ExperimentalComposeUiApi::class)
fun main(args: Array<String>) {
    if (trainingRun) {
        kotlin.concurrent.thread(isDaemon = true, name = "aot-timeout") {
            Thread.sleep(90_000)
            System.err.println("AOT training did not finish in 90 seconds")
            kotlin.system.exitProcess(1)
        }
    }
    if (trainingRun || "--test" in args) {
        System.setProperty("pixelgram.demo", "true")
        System.setProperty(AppPaths.DataDirProperty, java.nio.file.Files.createTempDirectory("pixelgram-demo-").toString())
    }
    System.setProperty("sun.awt.noerasebackground", "true")
    if (System.getProperty("prism.order") == null) System.setProperty("prism.order", "sw")
    if (AppPaths.isMac) {
        System.setProperty("apple.awt.application.name", "pixelGram")
        System.setProperty("apple.laf.useScreenMenuBar", "true")
    }
    com.pixelgram.desktop.core.ApplyUpdate.parse(args)?.let { job ->
        System.setProperty(AppPaths.DataDirProperty, job.dataDir.absolutePath)
        com.pixelgram.desktop.core.ApplyUpdate.signalReady(job)
        com.pixelgram.desktop.ui.runUpdateWindow(job)
        return
    }
    com.pixelgram.desktop.core.Autostart.launchedAtLogin = com.pixelgram.desktop.core.Autostart.Flag in args
    val link = args.firstOrNull { Links.isTelegram(it) }
    when (SingleInstance.acquire(link)) {
        InstanceState.Primary -> Unit
        InstanceState.Forwarded -> return
        InstanceState.Stuck -> {
            JOptionPane.showMessageDialog(
            null,
            "pixelGram is already running but does not respond.\nEnd the pixelGram process in the task manager and start it again.",
            "pixelGram",
            JOptionPane.WARNING_MESSAGE,
            )
            return
        }
    }
    com.pixelgram.desktop.core.AppLog.start()
    chooseRenderApi()
    Updater.cleanUp()
    link?.takeIf(Links::isTelegram)?.let { Links.pending = it }
    SingleInstance.onOpen = { if (Links.isTelegram(it)) Links.pending = it }
    if (!trainingRun) UrlScheme.register()
    if (AppPaths.isMac) {
        MacSystem.openLink = { url ->
            SingleInstance.onOpen?.invoke(url)
            MacSystem.openWindow?.invoke()
        }
        MacSystem.install()
    }
    application {
        CompositionLocalProvider(LocalWindowExceptionHandlerFactory provides CrashHandler) {
            PixelApp()
        }
    }
}

private fun chooseRenderApi() {
    val choice = runCatching { AppSettings.load(readOnly = true).renderApi.value }.getOrDefault("Auto")
    val api = when {
        choice == "Software" -> "SOFTWARE_FAST"
        choice == "OpenGL" -> "OPENGL"
        choice == "DirectX" && AppPaths.isWindows -> "DIRECT3D"
        choice == "Auto" && AppPaths.isWindows && com.pixelgram.desktop.core.AppLog.uncleanStreak >= CrashesBeforeFallback -> "OPENGL"
        else -> return
    }
    System.setProperty("skiko.renderApi", api)
    com.pixelgram.desktop.core.AppLog.write("Render API forced to $api ($choice, unclean exits in a row: ${com.pixelgram.desktop.core.AppLog.uncleanStreak})")
}

private const val CrashesBeforeFallback = 2

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun ApplicationScope.PixelApp() {
    val settings = remember {
        com.pixelgram.desktop.ui.theme.removeOldEmojiFont()
        Attachments.cleanTemp()
        runCatching { FileKit.init("com.pixelgram.desktop") }
        Sounds.warmUp()
        com.pixelgram.desktop.core.VideoNoteRecorder.warmUp()
        AppSettings.load().also {
            if (AppPaths.isMac) System.setProperty("apple.awt.enableTemplateImages", it.trayMonochrome.value.toString())
            EmojiFonts.settings = it
            com.pixelgram.desktop.core.StreamerMode.start(it)
            com.pixelgram.desktop.core.Tweaks.settings = it
            com.pixelgram.desktop.core.AudioPlayer.volume = it.playerVolume.value.coerceIn(0, 100) / 100f
            com.pixelgram.desktop.core.AudioPlayer.muted = it.playerMuted.value
            com.pixelgram.desktop.ui.icons.IconPacks.settings = it
        }
    }
    LaunchedEffect(settings) {
        androidx.compose.runtime.snapshotFlow { com.pixelgram.desktop.core.AudioPlayer.volume to com.pixelgram.desktop.core.AudioPlayer.muted }.collectLatest { (volume, muted) ->
            kotlinx.coroutines.delay(400)
            settings.playerVolume.value = (volume * 100).toInt()
            settings.playerMuted.value = muted
        }
    }
    val accounts = remember {
        Accounts(settings, MainScope()).apply { onDuplicate = { TopNotice.text = "This account is already added to pixelGram" } }
    }
    LaunchedEffect(Unit) {
        Updater.shutdown = {
            accounts.closeAll()
            Thread.sleep(ShutdownGraceMs)
        }
        if (System.getProperty("pixelgram.demo") == "true") {
            accounts.active.loadDemo()
            accounts.active.authState = AuthState.Ready
            return@LaunchedEffect
        }
        if (settings.checkUpdates.value) Updater.check()
        if (settings.wallpaperColors.value) com.pixelgram.desktop.ui.main.Wallpapers.applyColors(settings)
        if (settings.notificationStyle.value == NotificationStyle.System) SystemNotifications.prepare()
        com.pixelgram.desktop.core.Supporters.start()
        com.pixelgram.desktop.core.CustomBadges.start()
        com.pixelgram.desktop.core.Banners.start()
        accounts.start()
    }

    val exitScope = rememberCoroutineScope()
    var quitting by remember { mutableStateOf(false) }
    val quit: () -> Unit = {
        if (!quitting) {
            quitting = true
            accounts.closeAll()
            exitScope.launch {
                kotlinx.coroutines.withTimeoutOrNull(QuitGraceMs) {
                    while (!accounts.allClosed) delay(QuitPollMs)
                }
                exitApplication()
            }
        }
    }
    val hasTray = remember {
        SystemTray.isSupported() && !(AppPaths.isLinux && System.getenv("WAYLAND_DISPLAY") != null)
    }
    val trayOn = hasTray && settings.trayIcon.value
    var visible by remember {
        mutableStateOf(!(com.pixelgram.desktop.core.Autostart.launchedAtLogin && settings.launchMinimized.value && trayOn))
    }
    val scheme = appColorScheme(settings)
    EasterEgg.settings = settings
    val israel = EasterEgg.israel
    val iconVariant = if (settings.dynamicAppIcon.value) null else settings.appIconVariant.value
    val icon = remember(scheme.primaryContainer, scheme.onPrimaryContainer, israel, iconVariant) { AppIcons.painter(scheme, iconVariant) }
    LaunchedEffect(scheme.primaryContainer, scheme.onPrimaryContainer, israel, iconVariant) {
        withContext(Dispatchers.IO) {
            SystemNotifications.updateIcon(scheme, iconVariant)
            AppIcons.installForSystem(scheme, iconVariant)
        }
    }
    if (trayOn) {
        val mono = settings.trayMonochrome.value
        val trayImages = remember(scheme.primaryContainer, scheme.onPrimaryContainer, israel, mono, iconVariant) {
            if (mono) AppIcons.monochromeSizes() else AppIcons.sizes(scheme, iconVariant)
        }
        PixelTray(trayImages, settings, onOpen = { visible = true }, onQuit = quit)
    }
    if (!hasTray && settings.trayIcon.value && com.pixelgram.desktop.core.LinuxTray.needed) {
        val nativeIcon = remember(scheme, iconVariant) { AppIcons.sizes(scheme, iconVariant).maxByOrNull { it.width } }
        val reopen by androidx.compose.runtime.rememberUpdatedState({ visible = true })
        val leave by androidx.compose.runtime.rememberUpdatedState(quit)
        LaunchedEffect(Unit) {
            val image = nativeIcon ?: return@LaunchedEffect
            withContext(Dispatchers.IO) {
                com.pixelgram.desktop.core.LinuxTray.start(
                    image,
                    com.pixelgram.desktop.core.tr("Open pixelGram"),
                    com.pixelgram.desktop.core.tr("Quit pixelGram"),
                    onOpen = { reopen() },
                    onQuit = { leave() },
                )
            }
        }
        androidx.compose.runtime.DisposableEffect(Unit) {
            com.pixelgram.desktop.core.LinuxTray.show()
            onDispose { com.pixelgram.desktop.core.LinuxTray.hide() }
        }
    }

    run {
        val reopenPlayer by androidx.compose.runtime.rememberUpdatedState({ visible = true })
        val leavePlayer by androidx.compose.runtime.rememberUpdatedState(quit)
        LaunchedEffect(Unit) {
            val mpris = com.pixelgram.desktop.core.Mpris
            mpris.onRaise = { reopenPlayer() }
            mpris.onQuit = { leavePlayer() }
            mpris.onMove = { direction ->
                val client = com.pixelgram.desktop.ui.main.Links.active?.invoke()
                val key = com.pixelgram.desktop.core.AudioPlayer.current
                if (client != null && key != null) com.pixelgram.desktop.ui.main.AudioQueue.move(client, key, direction)
            }
            mpris.coverPath = {
                val audio = com.pixelgram.desktop.core.AudioPlayer.audio
                com.pixelgram.desktop.core.CoverArt.path(audio)
                    ?: com.pixelgram.desktop.ui.main.Links.active?.invoke()?.localPath(audio?.albumCoverThumbnail?.file ?: audio?.externalAlbumCovers?.maxByOrNull { it.width }?.file)
            }
            if (mpris.supported) withContext(Dispatchers.IO) { mpris.start() }
        }
    }

    val toasts = remember { ToastStack() }
    val soundedAlbums = remember { LinkedHashMap<Triple<Int, Long, Long>, Long>() }
    var raise by remember { mutableIntStateOf(0) }
    DisposableEffect(Unit) {
        MacSystem.quit = quit
        MacSystem.openWindow = {
            visible = true
            raise++
        }
        onDispose {
            MacSystem.quit = null
            MacSystem.openWindow = null
        }
    }
    val openFromNotification = { card: ToastData ->
        visible = true
        raise++
        if (card.chat.id != 0L) {
            accounts.switchTo(card.telegram)
            Notifications.openRequest = card.telegram.account to card.chat.id
        }
    }
    LaunchedEffect(Unit) {
        SingleInstance.onShow = {
            visible = true
            raise++
        }
        Notifications.onMessage = { telegram, message ->
            val allowed = (settings.notifyAllAccounts.value || telegram == accounts.active) &&
                !(settings.respectFocus.value && com.pixelgram.desktop.core.FocusMode.supported && com.pixelgram.desktop.core.FocusMode.active())
            val sound = allowed && settings.notificationSound.value && (
                message.mediaAlbumId == 0L || synchronized(soundedAlbums) {
                    val now = System.currentTimeMillis()
                    soundedAlbums.entries.removeIf { now - it.value > 60_000L }
                    val key = Triple(telegram.account, message.chatId, message.mediaAlbumId)
                    if (key in soundedAlbums) false else {
                        soundedAlbums[key] = now
                        while (soundedAlbums.size > 512) soundedAlbums.remove(soundedAlbums.keys.first())
                        true
                    }
                }
            )
            if (allowed && settings.flashTaskbar.value) Notifications.flash()
            val card = (if (allowed && settings.notificationPopups.value) toastFor(telegram, message) else null)
                ?.let { if (AppLock.locked || !settings.notifyShowText.value) it.copy(text = "", thumb = null, thumbs = emptyList()) else it }
                ?.let { if (settings.notifyShowName.value) it else it.copy(title = "pixelGram", sender = null, appIcon = true) }
            when {
                card == null -> if (sound) com.pixelgram.desktop.core.Sounds.newMessage(settings.notificationVolume.value)
                SystemNotifications.enabled(settings) -> {
                    if (sound) com.pixelgram.desktop.core.Sounds.newMessage(settings.notificationVolume.value)
                    val showSystem = { mediaPath: String? ->
                        SystemNotifications.show(
                            title = card.sender?.let { "$it · ${card.title}" } ?: card.title,
                            body = card.text.ifEmpty { LockedBody },
                            icon = if (card.appIcon) null else telegram.localPath(card.chat.photo),
                            mediaPath = mediaPath,
                            onClick = { openFromNotification(card) },
                        )
                    }
                    val media = card.thumbs.firstOrNull()
                    if (media == null) showSystem(null)
                    else exitScope.launch { showSystem(telegram.downloaded(media)) }
                }
                else -> if (toasts.push(card) && sound) com.pixelgram.desktop.core.Sounds.newMessage(settings.notificationVolume.value)
            }
        }
        Notifications.showTest = {
            toasts.push(testToast(accounts.active))
            if (settings.notificationSound.value) com.pixelgram.desktop.core.Sounds.newMessage(settings.notificationVolume.value)
        }
        if (System.getProperty("pixelgram.demo.toasts") == "true") {
            kotlinx.coroutines.delay(DemoToastStartMs)
            com.pixelgram.desktop.core.ToastSide.entries.forEach { side ->
                settings.notificationSide.value = side
                Notifications.showTest?.invoke()
                kotlinx.coroutines.delay(DemoToastStepMs)
            }
        }
    }
    ChatWindows.open.toList().forEach { (owner, chatId) ->
        key(owner.account, chatId) {
            var shownId by remember { mutableStateOf(chatId) }
            val chat = owner.chats[shownId]
            Window(
                onCloseRequest = { ChatWindows.open.remove(owner to chatId) },
                title = chat?.let { owner.chatTitle(it) } ?: "pixelGram",
                icon = icon,
                state = rememberWindowState(size = DpSize(520.dp, 720.dp)),
            ) {
                val windowKey = "chat-${owner.account}-$chatId"
                val chatFocused = LocalWindowInfo.current.isWindowFocused
                LaunchedEffect(chatFocused) { FocusedWindows.set(windowKey, chatFocused) }
                if (com.pixelgram.desktop.core.TsfInput.supported() && settings.tsfInput.value) {
                    LaunchedEffect(window) { com.pixelgram.desktop.core.TsfInput.attach(window) }
                }
                DisposableEffect(windowKey) { onDispose { FocusedWindows.set(windowKey, false) } }
                PixelTheme(settings) {
                    Surface(color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxSize()) {
                        if (chat != null) com.pixelgram.desktop.ui.components.ChatRatesHost(owner, settings) {
                            com.pixelgram.desktop.ui.main.ModalBlurHost { key(shownId) { ChatView(chat, owner, settings, onOpenChat = { shownId = it }) } }
                        }
                    }
                }
            }
        }
    }
    VideoPlayer.current?.let { video ->
        key(video) { VideoPlayerWindow(video, settings) }
    }
    ToastWindow(toasts, settings, onOpen = openFromNotification)
    com.pixelgram.desktop.calls.Calls.settings = settings
    com.pixelgram.desktop.ui.main.CallWindow(settings, icon)
    com.pixelgram.desktop.ui.main.VideoChatWindow(settings, icon)
    com.pixelgram.desktop.ui.webapp.MiniAppHost(settings, icon)

    val backgroundOnClose = !hasTray && AppPaths.isLinux && settings.trayIcon.value
    val close = { if (trayOn || backgroundOnClose) visible = false else quit() }
    val ownTitleBar = remember { settings.customTitleBar.value }
    val macNativeWindow = AppPaths.isMac
    val savedBounds = remember { com.pixelgram.desktop.core.WindowBounds.load(settings) }
    val windowState = rememberWindowState(
        size = savedBounds?.size ?: defaultWindowSize(),
        position = savedBounds?.position ?: androidx.compose.ui.window.WindowPosition.Aligned(androidx.compose.ui.Alignment.Center),
    )
    Window(
        onCloseRequest = close,
        undecorated = ownTitleBar && !macNativeWindow,
        visible = visible && !quitting,
        title = com.pixelgram.desktop.core.WindowTitle.text(settings),
        icon = icon,
        state = windowState,
        onKeyEvent = { event -> event.type == KeyEventType.KeyDown && event.key == Key.Escape && EscapeStack.dispatch() },
    ) {
        window.minimumSize = java.awt.Dimension(800, 520)
        if (com.pixelgram.desktop.core.WindowsMedia.supported) {
            LaunchedEffect(window) { com.pixelgram.desktop.core.WindowsMedia.start(com.sun.jna.Native.getComponentID(window)) }
        }
        if (com.pixelgram.desktop.core.TsfInput.supported() && settings.tsfInput.value) {
            LaunchedEffect(window) { com.pixelgram.desktop.core.TsfInput.attach(window) }
        }
        DisposableEffect(window) {
            Notifications.window = window
            onDispose { if (Notifications.window == window) Notifications.window = null }
        }

        LaunchedEffect(Unit) {
            delay(RenderApiLogDelayMs)
            com.pixelgram.desktop.core.AppLog.write("Render API: ${window.renderApi}")
        }
        LaunchedEffect(scheme.surfaceContainer) {
            val background = java.awt.Color(scheme.surfaceContainer.toArgb())
            window.background = background
            window.contentPane.background = background
        }
        LaunchedEffect(scheme.primaryContainer, scheme.onPrimaryContainer, israel, iconVariant, settings.dynamicAppIcon.value, settings.appIconVariant.value) {
            val images = withContext(Dispatchers.IO) { AppIcons.sizes(scheme, iconVariant) }
            if (images.isNotEmpty()) window.iconImages = images
        }
        LaunchedEffect(visible, raise) {
            if (!visible) return@LaunchedEffect
            if (window.extendedState and java.awt.Frame.ICONIFIED != 0) window.extendedState = java.awt.Frame.NORMAL
            if (window.opacity < 1f) window.opacity = 1f
            window.isAlwaysOnTop = true
            window.toFront()
            window.requestFocus()
            delay(RaiseHoldMs)
            window.isAlwaysOnTop = false
            if (raise > 0 && !window.isFocused) com.pixelgram.desktop.core.CompositorFocus.focus(window.title)
            if (raise > 0 && !window.isFocused) {
                window.extendedState = window.extendedState or java.awt.Frame.ICONIFIED
                delay(RaiseRetryMs)
                window.extendedState = window.extendedState and java.awt.Frame.ICONIFIED.inv()
                window.toFront()
                window.requestFocus()
            }
        }
        val focused = LocalWindowInfo.current.isWindowFocused
        LaunchedEffect(focused) { FocusedWindows.set("main", focused) }
        LaunchedEffect(visible, windowState.isMinimized, FocusedWindows.any, focused) {
            com.pixelgram.desktop.core.PowerSaving.background.value = !visible || windowState.isMinimized || (!focused && !FocusedWindows.any)
        }
        LaunchedEffect(FocusedWindows.any) { accounts.list.forEach { it.windowFocused = FocusedWindows.any } }
        val chrome = rememberWindowChrome()
        LaunchedEffect(settings.emojiStyle.value) {
            if (!EmojiFonts.use3D) return@LaunchedEffect
            delay(EmojiPrefetchDelayMs)
            EmojiFonts.images.prefetch(com.pixelgram.desktop.ui.main.EmojiGroups.flatMap { it.emoji })
        }
        LaunchedEffect(Unit) {
            androidx.compose.runtime.snapshotFlow {
                Triple(windowState.position, windowState.size, chrome.maximized || windowState.placement != androidx.compose.ui.window.WindowPlacement.Floating)
            }.collectLatest { (_, _, maximized) ->
                delay(BoundsSaveDelayMs)
                if (maximized || window.extendedState and java.awt.Frame.MAXIMIZED_BOTH != 0) return@collectLatest
                com.pixelgram.desktop.core.WindowBounds.save(settings, window.x, window.y, window.width, window.height)
            }
        }
        var fullscreenNow by remember { mutableStateOf(false) }
        if (macNativeWindow) {
            MenuBar {
                Menu(com.pixelgram.desktop.core.tr("Window")) {
                    Item(com.pixelgram.desktop.core.tr("Fill"), enabled = !fullscreenNow, onClick = chrome::toggleMaximized)
                    Item(com.pixelgram.desktop.core.tr("Center"), enabled = !fullscreenNow, onClick = chrome::centerInWorkArea)
                    Item(com.pixelgram.desktop.core.tr("Full screen"), onClick = { fullscreenNow = !fullscreenNow })
                }
            }
        }
        LaunchedEffect(settings.fullscreen.value) { if (!settings.fullscreen.value) fullscreenNow = false }
        LaunchedEffect(fullscreenNow) {
            val want = fullscreenNow
            if (!want && !chrome.fullscreen && windowState.placement != androidx.compose.ui.window.WindowPlacement.Fullscreen) return@LaunchedEffect
            if (ownTitleBar && !macNativeWindow) {
                if (chrome.fullscreen != want) chrome.toggleFullscreen()
            } else {
                windowState.placement = if (want) androidx.compose.ui.window.WindowPlacement.Fullscreen else androidx.compose.ui.window.WindowPlacement.Floating
            }
        }
        val rootFocus = remember { FocusRequester() }
        var focusInside by remember { mutableStateOf(false) }
        val focusScope = rememberCoroutineScope()
        LaunchedEffect(Unit) { rootFocus.requestFocus() }
        PixelTheme(settings) {
            val backSwipe = com.pixelgram.desktop.ui.rememberBackSwipe()
            Box(
                Modifier
                    .fillMaxSize()
                    .then(
                        with(com.pixelgram.desktop.ui.BackSwipeHolder) {
                            Modifier.backSwipeOf(backSwipe)
                        },
                    )
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                if (event.type == PointerEventType.Press && !focusInside) rootFocus.requestFocus()
                            }
                        }
                    }
                    .focusRequester(rootFocus)
                    .onFocusChanged {
                        focusInside = it.hasFocus
                        if (!it.hasFocus) focusScope.launch { runCatching { rootFocus.requestFocus() } }
                    }
                    .focusable()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                                if (event.type == androidx.compose.ui.input.pointer.PointerEventType.Press) com.pixelgram.desktop.ui.main.PlayerKeys.armed = false
                            }
                        }
                    }
                    .onPreviewKeyEvent { event ->
                        if (!macNativeWindow || event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        val globe = com.pixelgram.desktop.core.MacObjC.globePressed()
                        val arrange = event.isCtrlPressed && (globe || event.isAltPressed) && !fullscreenNow
                        when {
                            arrange && event.key == Key.C -> chrome.centerInWorkArea()
                            arrange && (event.key == Key.Enter || event.key == Key.F) -> chrome.toggleMaximized()
                            event.key == Key.F && (globe || (event.isMetaPressed && event.isCtrlPressed)) -> fullscreenNow = !fullscreenNow
                            else -> return@onPreviewKeyEvent false
                        }
                        true
                    }
                    .onPreviewKeyEvent { event ->
                        val keys = com.pixelgram.desktop.ui.main.PlayerKeys
                        if (event.type != KeyEventType.KeyDown || !keys.armed) return@onPreviewKeyEvent false
                        when (event.key) {
                            Key.Spacebar -> {
                                com.pixelgram.desktop.core.AudioPlayer.pauseOrResume()
                                true
                            }
                            Key.Enter, Key.NumPadEnter -> {
                                keys.armed = false
                                com.pixelgram.desktop.ui.main.ComposerSend.request = com.pixelgram.desktop.ui.main.ActiveChat.id to System.nanoTime()
                                true
                            }
                            else -> {
                                keys.armed = false
                                false
                            }
                        }
                    }
                    .onKeyEvent { event ->
                        when {
                            event.type != KeyEventType.KeyDown -> false
                            !macNativeWindow && event.key == Key.F11 && settings.fullscreen.value -> {
                                fullscreenNow = !fullscreenNow
                                true
                            }
                            else -> false
                        }
                    },
            ) {
                Column {
                    when {
                        macNativeWindow -> Unit
                        ownTitleBar && !chrome.fullscreen -> TitleBar(chrome, onClose = close)
                    }
                    key(accounts.active) {
                        com.pixelgram.desktop.ui.components.ChatRatesHost(accounts.active, settings) {
                            com.pixelgram.desktop.ui.main.ModalBlurHost { App(accounts, accounts.active, settings, ::exitApplication) }
                        }
                    }
                }
                if (ownTitleBar && !macNativeWindow) ResizeHandles(chrome)
                BackSwipeIndicator(backSwipe)
                if (!settings.backgroundSnow.value) {
                    com.pixelgram.desktop.ui.Snowfall(enabled = settings.snow.value, modifier = Modifier.fillMaxSize())
                }
                PhotoViewer.current?.let { photo ->
                    key(photo) { PhotoViewerOverlay(photo, settings) }
                }
                var changelog by remember { mutableStateOf<String?>(null) }
                LaunchedEffect(Unit) {
                    if (System.getProperty("pixelgram.demo") != "true" && settings.lastSeenVersion.value != BuildConfig.VERSION) {
                        val section = com.pixelgram.desktop.core.Changelog.section(BuildConfig.VERSION)
                        if (section.isNullOrBlank()) settings.lastSeenVersion.value = BuildConfig.VERSION else changelog = section
                    }
                }
                changelog?.let { section ->
                    val closeChangelog = {
                        changelog = null
                        settings.lastSeenVersion.value = BuildConfig.VERSION
                    }
                    com.pixelgram.desktop.ui.components.expressive.AlertDialog(
                        onDismissRequest = closeChangelog,
                        title = {
                            com.pixelgram.desktop.ui.components.Text(
                                "${com.pixelgram.desktop.core.tr("pixelGram updated to")} ${BuildConfig.VERSION}",
                                translate = false,
                            )
                        },
                        text = {
                            Box(
                                Modifier
                                    .heightIn(max = 320.dp)
                                    .verticalScroll(rememberScrollState()),
                            ) {
                                com.pixelgram.desktop.ui.components.Text(section, translate = false)
                            }
                        },
                        confirmButton = {
                            com.pixelgram.desktop.ui.components.expressive.TextButton(onClick = closeChangelog) {
                                com.pixelgram.desktop.ui.components.Text("Close")
                            }
                        },
                    )
                }
            }
            CrashReport()
        }
    }
}

@Composable
private fun CrashReport() {
    val file = remember { AppPaths.lastCrashFile }
    var text by remember { mutableStateOf(runCatching { file.takeIf { it.isFile }?.readText() }.getOrNull()) }
    val shown = text ?: return
    val close = {
        file.delete()
        text = null
    }
    AlertDialog(
        onDismissRequest = close,
        title = { Text("pixelGram Crashed last time") },
        text = {
            Box(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState())) {
                Text(shown, translate = false, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(shown), null)
                    close()
                },
            ) { Text("Copy") }
        },
        dismissButton = { OutlinedButton(onClick = close) { Text("Close") } },
    )
}

private val devScreen: String? = System.getProperty("pixelgram.screen")
private const val ShutdownGraceMs = 800L
private const val QuitGraceMs = 2_000L
private const val QuitPollMs = 50L
private const val ScreenScaleFrom = 0.94f
private const val ScreenScaleTo = 1.03f

@Composable
private fun App(accounts: Accounts, telegram: Telegram, settings: AppSettings, finishTraining: () -> Unit) {
    var screen by remember {
        mutableStateOf<Screen>(if (devScreen == "settings") Screen.Settings() else Screen.Chats)
    }
    val history = remember { mutableStateListOf<Screen>() }
    val navigate = { to: Screen ->
        history.add(screen)
        screen = to
    }
    val back = { screen = history.removeLastOrNull() ?: Screen.Chats }
    var openChatId by remember { mutableStateOf<Long?>(null) }
    val titleChat = openChatId?.let { id -> telegram.chats[id]?.let(telegram::chatTitle) }
    val titleAccount = telegram.me?.let { listOf(it.firstName, it.lastName).filter(String::isNotBlank).joinToString(" ") }
    val titleCounts = if (settings.badgeCountMessages.value) telegram.unreadMessages else telegram.unread
    val titleUnread = titleCounts[com.pixelgram.desktop.telegram.ChatListKey.Main]?.let { if (settings.badgeIncludeMuted.value) it.chats else it.unmuted } ?: 0
    androidx.compose.runtime.SideEffect {
        com.pixelgram.desktop.core.WindowTitle.chat = titleChat
        com.pixelgram.desktop.core.WindowTitle.account = titleAccount
        com.pixelgram.desktop.core.WindowTitle.unread = titleUnread
    }
    AudioQueueEffects(telegram)
    val chatTrail = remember { mutableStateListOf<Long>() }
    val openChat = { id: Long ->
        chatTrail.clear()
        openChatId = id
        history.clear()
        screen = Screen.Chats
    }
    val openChatInside = { id: Long ->
        openChatId?.takeIf { it != id }?.let { chatTrail.add(it) }
        openChatId = id
        history.clear()
        screen = Screen.Chats
    }
    val chatBack = { openChatId = chatTrail.removeLastOrNull() }
    DisposableEffect(telegram) {
        Links.active = { telegram.takeIf { it.authState == AuthState.Ready } }
        Links.openOwnProfile = { navigate(Screen.Profile) }
        Links.openPreferences = { navigate(Screen.Settings(preferences = true)) }
        Links.navigate = { owner, chatId ->
            if (owner != telegram) accounts.switchTo(owner)
            openChatInside(chatId)
        }
        onDispose {}
    }
    LaunchedEffect(Links.pending, telegram.authState) {
        val link = Links.pending ?: return@LaunchedEffect
        if (telegram.authState != AuthState.Ready) return@LaunchedEffect
        Links.pending = null
        Links.open(link)
    }
    val saved = rememberSaveableStateHolder()
    LaunchedEffect(Notifications.openRequest) {
        val request = Notifications.openRequest ?: return@LaunchedEffect
        if (request.first == telegram.account) {
            Notifications.openRequest = null
            openChat(request.second)
        }
    }
    val ready = telegram.authState == AuthState.Ready || devScreen != null
    if (trainingRun && ready) {
        LaunchedEffect(telegram) {
            suspend fun awaitContent() {
                repeat(3) { androidx.compose.runtime.withFrameNanos { } }
            }
            awaitContent()
            openChat(telegram.chats.keys.first())
            awaitContent()
            navigate(Screen.Settings())
            awaitContent()
            finishTraining()
        }
    }
    DisposableEffect(ready) {
        MacSystem.openSettings = if (ready) {
            { if (screen !is Screen.Settings) navigate(Screen.Settings()) }
        } else {
            null
        }
        onDispose { MacSystem.openSettings = null }
    }
    AppLock.start(settings)
    LaunchedEffect(Unit) {
        while (true) {
            delay(LockCheckMs)
            AppLock.tick()
        }
    }
    LaunchedEffect(ready) {
        if (!ready) return@LaunchedEffect
        val updated = Updater.consumeUpdated()
        val failure = Updater.consumeFailure()
        if (updated || failure != null) {
            delay(UpdatedNoticeDelayMs)
            TopNotice.text = if (updated) com.pixelgram.desktop.core.tr("pixelGram Updated!") else "${com.pixelgram.desktop.core.tr("Update failed")}: $failure"
        }
    }
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxSize()) {
      Box(Modifier.fillMaxSize()) {
        val enter = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        val exit = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
        val grow = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
        com.pixelgram.desktop.ui.auth.Welcome(
            ready, accounts.list.size == 1 && (telegram.authState == AuthState.WaitPhone || telegram.authState == AuthState.NeedApiCredentials),
            com.pixelgram.desktop.core.I18n.code == "ru",
        ) {
        AnimatedContent(
            targetState = Triple(ready, if (AppPaths.isMac && screen == Screen.Contacts) Screen.Chats else screen, telegram.authState),
            contentKey = { it.first to it.second },
            transitionSpec = {
                (fadeIn(enter) + androidx.compose.animation.scaleIn(grow, initialScale = ScreenScaleFrom)) togetherWith
                    (fadeOut(exit) + androidx.compose.animation.scaleOut(grow, targetScale = ScreenScaleTo))
            },
        ) { (isReady, current, authState) ->
            saved.SaveableStateProvider(if (isReady) current.toString() else "auth") {
                when {
                    !isReady -> AuthScreen(
                        telegram,
                        onCancel = if (accounts.list.size > 1 && accounts.isAdding(telegram)) {
                            { accounts.cancelAdding(telegram) }
                        } else {
                            null
                        },
                        authState = authState,
                    )
                    current is Screen.Settings -> SettingsScreen(
                        telegram,
                        settings,
                        startInPreferences = current.preferences,
                        onOpenProfile = { navigate(Screen.Profile) },
                        onOpenChat = openChat,
                        onBack = back,
                        onAddAccount = if (accounts.canAdd) accounts::add else null,
                    )
                    current == Screen.Profile -> ProfileScreen(telegram, settings, openChat, onBack = back)
                    current == Screen.Contacts -> ContactsScreen(telegram, settings, openChat, onBack = back)
                    current == Screen.Calls -> CallsScreen(telegram, settings, openChat, onBack = back)
                    else -> MainScreen(
                        accounts,
                        telegram,
                        settings,
                        openChatId,
                        openChat,
                        onNavigate = navigate,
                        onCloseChat = {
                            chatTrail.clear()
                            openChatId = null
                        },
                        onOpenChatInside = openChatInside,
                        onChatBack = chatBack,
                    )
                }
            }
        }
        }
        if (ready && AppPaths.isMac && screen == Screen.Contacts && !AppLock.locked) {
            androidx.compose.ui.window.Dialog(
                onDismissRequest = back,
                properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Surface(
                    modifier = Modifier.widthIn(max = 480.dp).heightIn(max = 660.dp).fillMaxSize(),
                    shape = MaterialTheme.shapes.extraLarge,
                ) { ContactsScreen(telegram, settings, openChat, onBack = back) }
            }
        }
        if (ready) com.pixelgram.desktop.ui.SupportOverlay { telegram.openPublicChat(com.pixelgram.desktop.ui.SupportProject.Contact, openChat) { com.pixelgram.desktop.ui.main.Links.openBrowser("https://t.me/" + com.pixelgram.desktop.ui.SupportProject.Contact) } }
        androidx.compose.animation.AnimatedVisibility(
            visible = AppLock.locked,
            enter = androidx.compose.animation.fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                androidx.compose.animation.scaleIn(MaterialTheme.motionScheme.defaultSpatialSpec(), initialScale = LockScaleFrom),
            exit = androidx.compose.animation.fadeOut(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                androidx.compose.animation.scaleOut(MaterialTheme.motionScheme.defaultSpatialSpec(), targetScale = LockScaleFrom),
        ) { LockScreen() }
        EasterEggOverlay()
        BotAnswer(
            TopNotice.text?.let { it to false },
            onDismiss = { TopNotice.text = null },
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp),
        )
      }
    }
}

private const val BoundsSaveDelayMs = 600L
private const val RaiseRetryMs = 120L
private const val RaiseHoldMs = 150L
private const val RenderApiLogDelayMs = 3_000L
private const val UpdatedNoticeDelayMs = 1500L
private const val LockCheckMs = 10_000L
private const val LockScaleFrom = 1.08f

private const val LockedBody = " "

private object FocusedWindows {
    private val focused = androidx.compose.runtime.mutableStateMapOf<String, Boolean>()
    val any: Boolean get() = focused.values.any { it }

    fun set(key: String, value: Boolean) {
        if (value) focused[key] = true else focused.remove(key)
    }
}

private const val DemoToastStartMs = 20_000L
private const val DemoToastStepMs = 4_000L

private const val EmojiPrefetchDelayMs = 3_000L

private fun defaultWindowSize(): DpSize {
    val screen = runCatching {
        val env = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
        val bounds = env.maximumWindowBounds
        val scale = env.defaultScreenDevice.defaultConfiguration.defaultTransform.scaleX.toFloat().coerceAtLeast(1f)
        bounds.width / scale to bounds.height / scale
    }.getOrNull()
    val width = screen?.let { minOf(DefaultWindowWidth, it.first * ScreenShare) } ?: DefaultWindowWidth
    val height = screen?.let { minOf(DefaultWindowHeight, it.second * ScreenShare) } ?: DefaultWindowHeight
    return DpSize(width.dp, height.dp)
}

private const val DefaultWindowWidth = 1180f
private const val DefaultWindowHeight = 760f
private const val ScreenShare = 0.92f
