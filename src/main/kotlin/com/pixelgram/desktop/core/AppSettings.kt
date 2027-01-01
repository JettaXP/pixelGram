package com.pixelgram.desktop.core

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import com.pixelgram.desktop.ui.AvatarShape
import java.util.Properties

enum class ThemeMode { System, Light, Dark }

enum class EmojiStyle { Noto, Noto3D, Apple }

enum class ToastSide(val top: Boolean, val column: Int) {
    TopLeft(true, 0), TopCenter(true, 1), TopRight(true, 2),
    BottomLeft(false, 0), BottomCenter(false, 1), BottomRight(false, 2),
}

enum class NotificationStyle { System, PixelGram }

enum class DoubleClickAction { Nothing, Reply, Reaction, Edit }

enum class SwipeAction { Reply, React, Pin, Forward, Copy, Select, Off }

enum class CursorStyle { Liquid, Kitty }

enum class SettingsStyle { Expressive, MaterialYou }

enum class SideMenuStyle { Overlay, Push }

enum class TitleText { App, Username, FirstName, Chats, Custom }

enum class FolderTitle { NamesAndIcons, Names, Icons, ActiveName }

enum class MessageSides { Auto, OneSide, BothSides }

enum class IconPack { Material, Solar, Telegram, Remix }

enum class AvatarKind(val title: String) {
    Private("Private chats"),
    Bot("Bots"),
    Group("Groups"),
    Forum("Forums"),
    Channel("Channels"),
}

class Setting<T>(
    private val owner: AppSettings,
    val key: String,
    initial: T,
    val default: T = initial,
) {
    private val state: MutableState<T> = mutableStateOf(initial)

    fun reset() {
        value = default
    }

    var value: T
        get() = state.value
        set(value) {
            if (state.value != value) {
                state.value = value
                owner.save()
            }
        }

    @Suppress("UNCHECKED_CAST")
    fun load(raw: String) {
        val parsed: Any? = when (val current = value) {
            is Boolean -> raw.toBooleanStrictOrNull()
            is Int -> raw.toIntOrNull()
            is String -> raw
            is Enum<*> -> current.declaringJavaClass.enumConstants.firstOrNull { it.name == raw }
            else -> null
        }
        if (parsed != null) value = parsed as T
    }
}

internal val cacheLimitRange = 3..25

class AppSettings private constructor(private val props: Properties, private val readOnly: Boolean = false) {
    private fun string(key: String, default: String) =
        Setting(this, key, props.getProperty(key) ?: default, default)

    private fun int(key: String, default: Int) =
        Setting(this, key, props.getProperty(key)?.toIntOrNull() ?: default, default)

    private fun bool(key: String, default: Boolean) =
        Setting(this, key, props.getProperty(key)?.toBooleanStrictOrNull() ?: default, default)

    private inline fun <reified E : Enum<E>> enum(key: String, default: E) =
        Setting(this, key, props.getProperty(key)?.let { name ->
            enumValues<E>().firstOrNull { it.name == name }
        } ?: default, default)

    val themeMode = enum("themeMode", ThemeMode.System)
    val cloudTheme = string("cloudTheme", "")
    val cloudLight = int("cloudLight", 0)
    val cloudDark = int("cloudDark", 0)
    val seedColor = int("seedColor", 0xFF6750A4.toInt())
    val cloudSeed = int("cloudSeed", 0)
    val activeTheme: String get() = if (cloudSeed.value == seedColor.value) cloudTheme.value else ""
    val colorStyle = enum("colorStyle", com.pixelgram.desktop.ui.theme.ColorStyle.TonalSpot)
    val matugen = bool("matugen", false)

    val systemAccent = bool("systemAccent", false)
    val tsfInput = bool("tsfInput", true)
    val emojiStyle = enum("emojiStyle", EmojiStyle.Noto)
    val notificationSound = bool("notificationSound", true)
    val notificationsMuted = bool("notificationsMuted", false)
    val notificationPopups = bool("notificationPopups", true)
    val notificationSide = enum("notificationCorner", ToastSide.BottomRight)
    val notificationScreen = string("notificationScreen", "")
    val notificationCount = int("notificationCount", 3)
    val notificationVolume = int("notificationVolume", 100)
    val notifyAllAccounts = bool("notifyAllAccounts", true)
    val flashTaskbar = bool("flashTaskbar", true)
    val notifyShowName = bool("notifyShowName", true)
    val notifyShowText = bool("notifyShowText", true)
    val badgeIncludeMuted = bool("badgeIncludeMuted", true)
    val folderIncludeMuted = bool("folderIncludeMuted", true)
    val badgeCountMessages = bool("badgeCountMessages", true)
    val respectFocus = bool("respectFocus", true)
    val notificationStyle = enum("notificationStyle", NotificationStyle.System)

    val materialFolders = bool("materialFolders", true)
    val hideAllChats = bool("hideAllChats", false)
    val capsuleFolders = bool("capsuleFolders", false)
    val pillFolders = bool("pillFolders", false)
    val folderOrder = string("folderOrder", "")
    val folderIcons = string("folderIcons", "")
    val unreadFolder = bool("unreadFolder", false)
    val unreadFolderName = string("unreadFolderName", "Unread")
    val unreadFolderIcon = string("unreadFolderIcon", "Unread")
    val mentionsFolder = bool("mentionsFolder", false)
    val mentionsFolderName = string("mentionsFolderName", "Mentions")
    val mentionsFolderIcon = string("mentionsFolderIcon", "Mention")
    val chatListWidth = int("chatListWidth", 360)
    val customTitleBar = bool("customTitleBar", !AppPaths.isLinux)
    val messageSeconds = bool("messageSeconds", false)
    val hidePhone = bool("hidePhone", false)
    val streamerMode = bool("streamerMode", false)
    val streamerOnStartup = bool("streamerOnStartup", false)
    val streamerWithObs = bool("streamerWithObs", false)
    val streamerWithObsOutput = bool("streamerWithObsOutput", false)
    val obsPort = int("obsPort", 4455)
    val obsPassword = string("obsPassword", "")
    val streamerCompactList = bool("streamerCompactList", true)
    val streamerAvatars = enum("streamerAvatars", StreamerAvatars.Solid)
    val streamerHideNames = bool("streamerHideNames", true)
    val streamerHidePhones = bool("streamerHidePhones", true)
    val streamerHidePreviews = bool("streamerHidePreviews", false)
    val streamerRailToggle = bool("streamerRailToggle", true)
    val exactNumbers = bool("exactNumbers", false)
    val listAvatarSize = int("listAvatarSize", 48)
    val fullscreen = bool("fullscreenKey", true)
    val windowsToasts = bool("windowsToasts", false)
    val defaultScale = bool("defaultScale", true)
    val interfaceScale = int("interfaceScale", 100)
    val secondaryBadges = bool("secondaryBadges", false)
    val zalgoFilter = bool("zalgoFilter", false)
    val pythonMessages = bool("pythonMessages", false)
    val inlineMath = bool("inlineMath", true)
    val themeReplies = bool("themeReplies", false)
    val cacheLimitGb = int("cacheLimitGb", 0)
    val conversions = string("conversions", "")
    val chatRates = bool("chatRates", true)
    val hiddenPins = string("hiddenPins", "")
    val channelPostWidth = int("channelPostWidth", 520)
    val themeWallpapers = bool("themeWallpapers", false)
    val inlineRates = bool("inlineRates", true)
    val centerTitle = bool("centerTitle", false)
    val hideListSearch = bool("hideListSearch", false)
    val titleText = enum("titleText", TitleText.App)
    val titleCustom = string("titleCustom", "")
    val folderTitle = enum("folderTitle", FolderTitle.NamesAndIcons)
    val messageSides = enum("messageSides", MessageSides.Auto)
    val iconPack = enum("iconPack", IconPack.Material)
    val roundedIcons = bool("roundedIcons", false)
    val cookiePlay = bool("cookiePlay", false)
    val lyricsBlur = bool("lyricsBlur", true)
    val touchWizArtworks = bool("touchWizArtworks", true)
    val scrollbars = bool("scrollbars", true)
    val backSwipe = bool("backSwipe", false)
    val saveOnLowBattery = bool("saveOnLowBattery", true)
    val sideMenuLayout = string("sideMenuLayout", "")
    val checkUpdates = bool("checkUpdates", true)
    val lastSeenVersion = string("lastSeenVersion", "")
    val doubleClickOwn = enum("doubleClickOwn", DoubleClickAction.Reaction)
    val settingsStyle = enum("settingsStyle", SettingsStyle.Expressive)
    val sideMenuStyle = enum("sideMenuStyle", SideMenuStyle.Overlay)
    val doubleClickOther = enum("doubleClickOther", DoubleClickAction.Reaction)
    val doubleClickEmoji = string("doubleClickEmoji", "❤")
    val swipeLeft = enum("swipeLeft", SwipeAction.Reply)
    val swipeRight = enum("swipeRight", SwipeAction.Off)
    val typingBubble = bool("typingBubble", true)
    val autoCapitalize = bool("autoCapitalize", false)
    val capsuleSpacing = int("capsuleSpacing", 4)
    val capsuleHeight = int("capsuleContainerHeight", 64)

    val avatarShape = enum("avatarShape", AvatarShape.Circle)
    val avatarCorner = int("avatarCorner", 50)
    val avatarKindShapes = AvatarKind.entries.associateWith { string("avatarShape${it.name}", "") }

    fun kindShape(kind: AvatarKind): AvatarShape? =
        avatarKindShapes[kind]?.value?.let { name -> AvatarShape.entries.firstOrNull { it.name == name } }

    fun avatarShapeFor(kind: AvatarKind?): AvatarShape = kind?.let(::kindShape) ?: avatarShape.value

    val playerVolume = int("playerVolume", 100)
    val playerMuted = bool("playerMuted", false)
    val deviceName = string("deviceName", "")
    val israelLogo = bool("israelLogo", false)
    val outputDevice = string("outputDevice", "")
    val inputDevice = string("inputDevice", "")
    val cameraDevice = string("cameraDevice", "")
    val callsSameDevices = bool("callsSameDevices", true)
    val acceptCalls = bool("acceptCalls", true)
    val passcodeHash = string("passcodeHash", "")
    val passcodeSalt = string("passcodeSalt", "")
    val autoLockMinutes = int("autoLockMinutes", 0)

    val stickersInPanel = bool("stickersInPanel", true)
    val stickersInChat = bool("stickersInChat", true)
    val emojiInMessages = bool("emojiInMessages", true)
    val spoilerEffect = bool("spoilerEffect", true)
    val messageAnimations = bool("messageAnimations", true)
    val interfaceAnimations = bool("interfaceAnimations", true)
    val language = string("language", "en")
    val bigReactions = bool("bigReactions", false)
    val localNames = string("localNames", "")
    val localPhotos = string("localPhotos", "")
    val recentEmoji = string("recentEmoji", "")
    val originalNames = string("originalNames", "")
    val serverNameDisplay = string("serverNameDisplay", "")
    val liquidCursor = bool("liquidCursor", true)
    val cursorStyle = enum("cursorStyle", CursorStyle.Liquid)
    val trailFast = int("trailFast", 100)
    val trailSlow = int("trailSlow", 400)
    val trailThreshold = int("trailThreshold", 2)
    val cursorStretch = int("cursorStretch", 40)
    val handleStretch = int("handleStretch", 60)
    val sidePull = int("sidePull", 45)
    val smoothCursor = bool("smoothCursor", true)
    val cursorSpeed = int("cursorSpeed", 25)
    val cursorWidth = int("cursorWidth", 2)
    val cursorBlink = bool("cursorBlink", true)
    val blinkCycle = int("blinkCycle", 1000)
    val blinkSmoothness = int("blinkSmoothness", 100)
    val titleChatName = bool("titleChatName", true)
    val titleAccount = bool("titleAccount", true)
    val titleUnread = bool("titleUnread", true)
    val trayIcon = bool("trayIcon", true)
    val trayMonochrome = bool("trayMonochrome", false)
    val dynamicAppIcon = bool("dynamicAppIcon", true)
    val appIconVariant = string("appIconVariant", "Default")
    val autostart = bool("autostart", false)
    val launchMinimized = bool("launchMinimized", false)
    val restoreWindow = bool("restoreWindow", true)
    val emptyShapes = bool("emptyShapes", true)
    val emptyShapesMotion = bool("emptyShapesMotion", true)
    val snow = bool("snow", false)
    val backgroundSnow = bool("backgroundSnow", false)
    val windowBounds = string("windowBounds", "")
    val autoplayGifs = bool("autoplayGifs", true)
    val autoplayVideos = bool("autoplayVideos", true)

    val bubbleRadius = int("bubbleRadius", 18)
    val bubbleTailRadius = int("bubbleTailRadius", 4)

    val messageFont = string("messageFont", "")
    val messageFontSize = int("messageFontSize", 16)
    val fontEverywhere = bool("fontEverywhere", true)
    val wallpaper = string("wallpaper", "")
    val wallpaperDim = int("wallpaperDim", 20)
    val wallpaperColors = bool("wallpaperColors", true)

    val cornerLists = int("cornerLists", 20)
    val cornerCards = int("cornerCards", 24)
    val cornerDialogs = int("cornerDialogs", 28)
    val cornerMenus = int("cornerMenus", 16)

    val miniAppsAndroid = bool("miniAppsAndroid", false)

    val proxies = string("proxies", "")
    val proxySelected = int("proxySelected", 0)
    val proxyOn = bool("proxyOn", false)
    val renderApi = string("renderApi", "Auto")

    val apiId = int("apiId", 0)
    val apiHash = string("apiHash", "")

    val hiddenChats = string("hiddenChats", "")
    val accounts = string("accounts", "0")
    val activeAccount = int("activeAccount", 0)

    private val all: List<Setting<*>> = listOf(
        cloudTheme, cloudLight, cloudDark, cloudSeed,
        themeMode, seedColor, colorStyle, matugen, systemAccent, tsfInput, emojiStyle, notificationSound, notificationsMuted,
        notificationPopups, notificationSide, notificationStyle, notificationScreen, notificationCount, notificationVolume,
        notifyAllAccounts, flashTaskbar, notifyShowName, notifyShowText, badgeIncludeMuted, folderIncludeMuted, badgeCountMessages, respectFocus,
        materialFolders, hideAllChats, folderOrder, folderIcons,
        unreadFolder, unreadFolderName, unreadFolderIcon, mentionsFolder, mentionsFolderName, mentionsFolderIcon,
        capsuleFolders, pillFolders, capsuleSpacing, capsuleHeight, chatListWidth, customTitleBar, messageSeconds, hidePhone, streamerMode, streamerOnStartup, streamerWithObs, streamerWithObsOutput, obsPort, obsPassword, streamerCompactList, streamerAvatars, streamerHideNames, streamerHidePhones, streamerHidePreviews, streamerRailToggle, exactNumbers, zalgoFilter, pythonMessages, inlineMath, centerTitle, hideListSearch, titleText, titleCustom, folderTitle, iconPack, roundedIcons, lyricsBlur, touchWizArtworks, cookiePlay, scrollbars, backSwipe, saveOnLowBattery, sideMenuLayout, checkUpdates,
        listAvatarSize, fullscreen, windowsToasts, defaultScale, interfaceScale, secondaryBadges, messageSides,
        doubleClickOwn, doubleClickOther, doubleClickEmoji, swipeLeft, swipeRight, typingBubble, autoCapitalize, settingsStyle, sideMenuStyle, lastSeenVersion,
        avatarShape, avatarCorner, dynamicAppIcon, appIconVariant,
        bubbleRadius, bubbleTailRadius, cornerLists, cornerCards, cornerDialogs, cornerMenus,
        wallpaper, wallpaperDim, wallpaperColors, messageFont, messageFontSize, fontEverywhere,
        deviceName, israelLogo, outputDevice, inputDevice, cameraDevice, callsSameDevices, acceptCalls, passcodeHash, passcodeSalt, autoLockMinutes,
        stickersInPanel, stickersInChat, emojiInMessages, spoilerEffect, messageAnimations, interfaceAnimations, autoplayGifs, autoplayVideos, titleChatName, titleAccount, titleUnread, trayIcon, trayMonochrome, restoreWindow, windowBounds, emptyShapes, emptyShapesMotion, snow, backgroundSnow, autostart, launchMinimized, language, localNames, localPhotos, originalNames, serverNameDisplay, recentEmoji, bigReactions, liquidCursor, cursorStyle, trailFast, trailSlow, trailThreshold, cursorStretch, handleStretch, sidePull, smoothCursor, cursorSpeed, cursorWidth, cursorBlink, blinkCycle, blinkSmoothness,
        miniAppsAndroid, proxies, proxySelected, proxyOn, renderApi,
        apiId, apiHash,
        cacheLimitGb, conversions, chatRates, inlineRates, hiddenChats, accounts, activeAccount,
    ) + avatarKindShapes.values

    private val localOnly = setOf(apiId, apiHash, hiddenChats, accounts, activeAccount, proxies, proxySelected, proxyOn, renderApi, outputDevice, inputDevice, cameraDevice, windowBounds, autostart, launchMinimized)

    fun resetAll() {
        val keep = localOnly + setOf(passcodeHash, passcodeSalt, autoLockMinutes, deviceName, lastSeenVersion)
        all.filter { it !in keep }.forEach { it.reset() }
    }

    private val personal get() = localOnly + setOf(passcodeHash, passcodeSalt, autoLockMinutes, localNames, localPhotos, originalNames, serverNameDisplay, deviceName)

    private val paths get() = setOf(wallpaper, messageFont)

    fun snapshot(): Properties = Properties().apply {
        for (setting in all) {
            if (setting in personal) continue
            val value = setting.value
            setProperty(setting.key, if (value is Enum<*>) value.name else value.toString())
        }
    }

    fun restore(props: Properties): Boolean {
        val hidden = personal
        val shared = all.filter { it !in hidden && props.getProperty(it.key) != null }
            .filter { it !in paths || props.getProperty(it.key).let { path -> path.isBlank() || java.io.File(path).isFile } }
        shared.forEach { it.load(props.getProperty(it.key)) }
        return shared.isNotEmpty()
    }

    fun save() {
        if (readOnly) return
        val out = Properties()
        for (setting in all) {
            val value = setting.value
            out.setProperty(setting.key, if (value is Enum<*>) value.name else value.toString())
        }
        Writer.schedule(out)
    }

    private object Writer {
        private val executor = java.util.concurrent.Executors.newSingleThreadScheduledExecutor { task ->
            Thread(task, "pixelgram-settings").apply { isDaemon = true }
        }
        private var pending: Properties? = null
        private var job: java.util.concurrent.ScheduledFuture<*>? = null

        init {
            Runtime.getRuntime().addShutdownHook(Thread { flush() })
        }

        @Synchronized
        fun schedule(props: Properties) {
            pending = props
            job?.cancel(false)
            job = executor.schedule({ flush() }, SaveDelayMs, java.util.concurrent.TimeUnit.MILLISECONDS)
        }

        @Synchronized
        fun flush() {
            val props = pending ?: return
            pending = null
            runCatching {
                val target = AppPaths.settingsFile
                val temp = java.io.File(target.parentFile, target.name + ".tmp")
                java.io.FileOutputStream(temp).use { stream ->
                    props.store(stream, "pixelGram settings")
                    stream.fd.sync()
                }
                runCatching {
                    java.nio.file.Files.move(temp.toPath(), target.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE)
                }.getOrElse {
                    java.nio.file.Files.move(temp.toPath(), target.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING)
                }
            }.onFailure { AppLog.write("Settings save failed", it) }
        }
    }

    companion object {
        fun load(readOnly: Boolean = false): AppSettings {
            val props = Properties()
            runCatching {
                val file = AppPaths.settingsFile
                if (file.exists()) file.inputStream().use(props::load)
            }
            return AppSettings(props, readOnly)
        }
    }
}

private const val SaveDelayMs = 250L

enum class StreamerAvatars(val title: String) { Solid("Solid color"), Initials("Initials"), Keep("Keep photos") }
