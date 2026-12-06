package com.pixelgram.desktop.telegram

import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import com.pixelgram.desktop.core.AvatarKind
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.pixelgram.desktop.BuildConfig
import com.pixelgram.desktop.core.AppLog
import com.pixelgram.desktop.core.ProxyEntry
import com.pixelgram.desktop.core.AppPaths
import com.pixelgram.desktop.core.AppSettings
import com.pixelgram.desktop.core.Sounds
import com.pixelgram.desktop.core.describe
import com.pixelgram.desktop.core.diskFull
import it.tdlight.ClientFactory
import it.tdlight.ExceptionHandler
import it.tdlight.Init
import it.tdlight.ResultHandler
import it.tdlight.TelegramClient
import it.tdlight.jni.TdApi
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

data class CodeInfo(
    val phoneNumber: String,
    val type: TdApi.AuthenticationCodeType?,
    val nextType: TdApi.AuthenticationCodeType?,
    val timeoutSeconds: Int,
    val receivedAt: Long = System.currentTimeMillis(),
) {
    val length: Int
        get() = when (val t = type) {
            is TdApi.AuthenticationCodeTypeTelegramMessage -> t.length
            is TdApi.AuthenticationCodeTypeSms -> t.length
            is TdApi.AuthenticationCodeTypeCall -> t.length
            is TdApi.AuthenticationCodeTypeMissedCall -> t.length
            is TdApi.AuthenticationCodeTypeFragment -> t.length
            else -> 0
        }
}

data class Country(
    val code: String,
    val name: String,
    val flag: String,
    val callingCode: String,
)

sealed interface AuthState {
    data object Starting : AuthState
    data object NeedApiCredentials : AuthState
    data object WaitPhone : AuthState
    data class WaitQr(val link: String) : AuthState
    data class WaitCode(val info: CodeInfo) : AuthState
    data class WaitPassword(val hint: String) : AuthState
    data object Ready : AuthState
    data object Closing : AuthState
    data class Unsupported(val name: String) : AuthState
    data class Failed(val reason: String) : AuthState
}

sealed interface ChatListKey {
    data object Main : ChatListKey
    data object Archive : ChatListKey
    data class Folder(val id: Int) : ChatListKey
    data object Unread : ChatListKey
    data object Mentions : ChatListKey

    fun toTd(): TdApi.ChatList = when (this) {
        Main, Unread, Mentions -> TdApi.ChatListMain()
        Archive -> TdApi.ChatListArchive()
        is Folder -> TdApi.ChatListFolder(id)
    }

    companion object {
        fun of(list: TdApi.ChatList?): ChatListKey? = when (list) {
            is TdApi.ChatListMain -> Main
            is TdApi.ChatListArchive -> Archive
            is TdApi.ChatListFolder -> Folder(list.chatFolderId)
            else -> null
        }
    }
}

class ChatState(val id: Long) {
    var title by mutableStateOf("")
    var photo by mutableStateOf<TdApi.File?>(null)
    var bigPhoto: TdApi.File? = null
    var lastMessage by mutableStateOf<TdApi.Message?>(null)
    var unreadCount by mutableStateOf(0)
    var unreadMentions by mutableStateOf(0)
    var unreadReactions by mutableStateOf(0)
    var joinRequests by mutableStateOf(0)
    var protectedContent by mutableStateOf(false)
    var autoDelete by mutableStateOf(0)
    var secretChatId = 0
    var markedUnread by mutableStateOf(false)
    var hasScheduled by mutableStateOf(false)
    var lastReadOutbox by mutableStateOf(0L)
    var lastReadInbox by mutableStateOf(0L)
    var isGroup by mutableStateOf(false)
    var privateUserId = 0L
    var isChannel = false
    var supergroupId = 0L
    var basicGroupId = 0L
    var draft by mutableStateOf("")
    var replyMarkupMessageId = 0L
    var keyboard by mutableStateOf<TdApi.ReplyMarkupShowKeyboard?>(null)
    var notifications by mutableStateOf<TdApi.ChatNotificationSettings?>(null)
    var background by mutableStateOf<TdApi.ChatBackground?>(null)
    var theme by mutableStateOf<TdApi.ChatTheme?>(null)
    var permissions by mutableStateOf<TdApi.ChatPermissions?>(null)
    var videoChat by mutableStateOf<TdApi.VideoChat?>(null)
    val positions = mutableStateMapOf<ChatListKey, Long>()
    val pinned = mutableStateMapOf<ChatListKey, Boolean>()
}

const val SavedMessagesTitle = "Saved Messages"
const val DeletedAccountTitle = "Deleted Account"
const val RepliesUserId = 708513L

enum class ConnectionStatus(val label: String?) {
    WaitingForNetwork("Waiting for network…"),
    ConnectingToProxy("Connecting to proxy…"),
    Connecting("Connecting…"),
    Updating("Updating…"),
    Ready(null),
}

enum class SourceMessageState { Ready, Missing, Inaccessible }

data class Presence(val label: String, val online: Boolean)

data class BotCommandItem(val botId: Long, val command: String, val description: String)

data class UnreadCount(val chats: Int, val unmuted: Int)

data class FolderInfo(val id: Int, val title: String, val icon: String)

data class UiMessage(
    val id: Long,
    val chatId: Long,
    val senderUserId: Long,
    val senderChatId: Long,
    val isOutgoing: Boolean,
    val date: Int,
    val text: String,
    val key: Long = id,
    val fresh: Boolean = false,
    val photo: TdApi.File? = null,
    val photoWidth: Int = 0,
    val photoHeight: Int = 0,
    val fullPhoto: TdApi.File? = null,
    val sending: Boolean = false,
    val failed: Boolean = false,
    val edited: Boolean = false,
    val service: Boolean = false,
    val editable: Boolean = true,
    val replyToId: Long = 0,
    val content: TdApi.MessageContent? = null,
    val entities: List<TdApi.TextEntity> = emptyList(),
    val forwardOrigin: TdApi.MessageOrigin? = null,
    val reactions: List<TdApi.MessageReaction> = emptyList(),
    val keyboard: List<List<TdApi.InlineKeyboardButton>> = emptyList(),
    val viaBot: Long = 0,
    val album: List<UiMessage> = emptyList(),
    val signature: String = "",
    val captionAbove: Boolean = false,
    val views: Int = 0,
    val pinned: Boolean = false,
    val albumId: Long = 0,
    val comments: Int = -1,
    val commenters: List<TdApi.MessageSender> = emptyList(),
    val scheduledAt: Int = 0,
    val senderTag: String = "",
    val crossReplyChatId: Long = 0,
    val crossReplyId: Long = 0,
    val crossReplyPreview: UiMessage? = null,
    val replySource: TdApi.ForwardSource? = null,
)

enum class MemberRank { Member, Admin, Owner }

data class SenderTag(val text: String, val rank: MemberRank)

data class MemberRole(val rank: MemberRank, val tag: String)

enum class MessageStatus { Sending, Sent, Read, Failed }

private const val AUTH_TIMEOUT_MS = 30_000L
private const val PinnedLimit = 100
private const val MissedNotificationSeconds = 300
private const val StoryViewersPage = 50
const val StoryLike = "\u2764"
private const val JumpPageSize = 60
private const val ChatSearchLimit = 20
private const val PreviewPage = 40
private const val StickerSearchLimit = 100
private const val TrendingStickerSetLimit = 30

enum class StickerSetNameState { Checking, Ok, Occupied, Invalid }
private val StreamingExtensions = setOf("mp4", "m4v", "mov")
private const val ProfileGiftsLimit = 100
private const val StoryPage = 100
private const val MinPublicSearch = 3
private const val MembersLimit = 200
private const val ThumbnailSide = 320
private const val StoryLimit = 1000
private const val JumpMinMessages = 20
private const val JumpAttempts = 3
private const val SavedTopicsPage = 100
private const val CommonGroupsLimit = 100
private const val ThreadPageSize = 100
private const val CustomEmojiBatchMs = 40L
private const val CustomEmojiChunk = 200
private const val OfficialChannel = "pixelgramclient"
private const val DemoOfficialChat = 100L
private const val ListsInterval = 100L
private const val ClockTickMs = 20_000L
private const val SearchLimit = 100
private const val ReactionRow = 8
private const val MentionLimit = 30
private const val NotFoundCode = 404
private const val MuteForever = 366 * 24 * 3600
private const val AlbumSize = 10
private const val HistoryPageSize = 100
private const val ProfilePhotosLimit = 100
private const val ProfileAudiosLimit = 50
private const val DownloadWaitSteps = 600
private const val DownloadWaitMs = 200L
private const val MentionResolveMin = 4
private const val HistoryPagesMax = 300
private const val DrainBudgetNs = 8_000_000L
private const val ChatPage = 100
private const val RetryAfterMs = 60_000L

private object Tdlib {
    private var factory: ClientFactory? = null
    private var error: Throwable? = null

    @Synchronized
    fun factory(): Result<ClientFactory> {
        error?.let { return Result.failure(it) }
        factory?.let { return Result.success(it) }
        return runCatching {
            NativeLibraries.preload()
            Init.init()
            ClientFactory.create()
        }.onSuccess { factory = it }.onFailure { error = it }
    }

    @Synchronized
    fun retry(): Result<ClientFactory> {
        error = null
        return factory()
    }
}

class Telegram(
    val account: Int,
    private val settings: AppSettings,
    private val scope: CoroutineScope,
    private val onLoggedOut: (Telegram) -> Boolean = { false },
) {
    var authState by mutableStateOf<AuthState>(AuthState.Starting)
        internal set
    var authError by mutableStateOf<String?>(null)
    var authRetryAt by mutableStateOf(0L)
    var authBusy by mutableStateOf(false)
        private set
    private var authRequest = 0

    val chats = mutableStateMapOf<Long, ChatState>()
    var scheduledVersion by mutableIntStateOf(0)
    val profileAccents = mutableStateMapOf<Int, TdApi.ProfileAccentColor>()
    val users = KeyedState<Long, TdApi.User>()
    val unread = mutableStateMapOf<ChatListKey, UnreadCount>()
    val unreadMessages = mutableStateMapOf<ChatListKey, UnreadCount>()
    private val listTotals = KeyedState<ChatListKey, Int>()

    fun chatCount(key: ChatListKey): Int = maxOf(listTotals[key] ?: 0, chatList(key).size)
    val statuses = KeyedState<Long, TdApi.UserStatus>()
    val secretChats = KeyedState<Int, TdApi.SecretChat>()
    var emojiThemes by mutableStateOf<List<TdApi.EmojiChatTheme>>(emptyList())
    private val chatActions = mutableStateMapOf<Long, List<Pair<TdApi.MessageSender, TdApi.ChatAction>>>()
    val emojiClicks = KeyedState<Pair<Long, Long>, TdApi.Sticker>()
    var clockMinute by mutableStateOf(System.currentTimeMillis() / 60_000)
        private set

    init {
        scope.launch(Dispatchers.Main) {
            while (true) {
                delay(ClockTickMs)
                clockMinute = System.currentTimeMillis() / 60_000
            }
        }
    }
    var connection by mutableStateOf(ConnectionStatus.Ready)
        internal set
    val folders = mutableStateListOf<FolderInfo>()
    private val filePaths = KeyedState<Int, String>()
    private val transfers = KeyedState<Int, Float>()

    fun progress(file: TdApi.File?): Float? = file?.let { transfers[it.id] }

    fun cancelDownload(file: TdApi.File?) {
        file ?: return
        send(TdApi.CancelDownloadFile(file.id, false))
        transfers.remove(file.id)
        requestedFiles.remove(file.id)
    }

    fun resend(message: UiMessage) {
        val ids = message.album.takeIf { it.isNotEmpty() }?.map { it.id }?.toLongArray() ?: longArrayOf(message.id)
        send(TdApi.ResendMessages(message.chatId, ids, null, 0)) { result ->
            if (result is TdApi.Error) AppLog.write("Resend failed ${result.code}: ${result.message}")
        }
    }

    fun cancelSending(message: UiMessage) = deleteMessages(message.chatId, longArrayOf(message.id), true)
    private val messages = mutableMapOf<Long, SnapshotStateList<UiMessage>>()
    private val requestedFiles = mutableSetOf<Int>()

    private var factory: ClientFactory? = null
    private var client: TelegramClient? = null
    private var myUserId = 0L

    var me by mutableStateOf<TdApi.User?>(null)
        internal set
    var tonWallet by mutableStateOf<TdApi.TonWalletState?>(null)

    fun tonTransactions(offset: String, onResult: (TdApi.TonWalletTransactions?) -> Unit) =
        send(TdApi.GetTonWalletTransactions(null, offset, TonPage)) { onResult(it as? TdApi.TonWalletTransactions) }

    fun tonNfts(offset: String, onResult: (TdApi.TonNfts?) -> Unit) =
        send(TdApi.GetTonWalletNfts(offset, TonPage)) { onResult(it as? TdApi.TonNfts) }

    fun start() {
        scope.launch(Dispatchers.Main) {
            withContext(Dispatchers.IO) {
                Tdlib.factory().recoverCatching { error ->
                    if (!error.diskFull()) throw error
                    com.pixelgram.desktop.core.Updater.clearDownloads()
                    Tdlib.retry().getOrThrow()
                }
            }
                .onSuccess {
                    factory = it
                    createClient()
                }
                .onFailure { e ->
                    AppLog.write("TDLib native library failed to load", e)
                    authState = AuthState.Failed(
                        if (e.diskFull()) com.pixelgram.desktop.core.tr("There isn't enough free space on the disk for pixelGram to start. Free up some space and restart pixelGram.")
                        else "TDLib native library failed to load: ${e.describe()}\n\nLog: ${AppLog.file.absolutePath}"
                    )
                }
        }
    }

    private fun createClient() {
        val client = factory?.createClient() ?: return
        this.client = client
        client.execute(TdApi.SetLogVerbosityLevel(2))
        client.execute(TdApi.SetLogStream(TdApi.LogStreamFile(
            File(AppPaths.logsDir, "tdlib.log").absolutePath,
            10L * 1024 * 1024,
            false,
        )))
        client.initialize(
            ResultHandler<TdApi.Update> { update -> onMain { handleUpdate(update) } },
            ExceptionHandler { AppLog.write("TDLib update error", it) },
            ExceptionHandler { AppLog.write("TDLib error", it) },
        )
        applyProxy()
        if (proxyWatch == null) {
            proxyWatch = scope.launch(Dispatchers.Main) {
                androidx.compose.runtime.snapshotFlow { Triple(settings.proxies.value, settings.proxySelected.value, settings.proxyOn.value) }
                    .drop(1)
                    .collect { applyProxy() }
            }
        }
        loadCountries()
    }

    private var proxyWatch: kotlinx.coroutines.Job? = null

    private fun applyProxy() {
        val wanted = if (settings.proxyOn.value) ProxyEntry.decode(settings.proxies.value).getOrNull(settings.proxySelected.value) else null
        send(TdApi.GetProxies()) { result ->
            val added = (result as? TdApi.AddedProxies)?.proxies.orEmpty()
            val current = added.firstOrNull { it.isEnabled }
            if (wanted != null && current != null && ProxyEntry.from(current.proxy) == wanted) return@send
            if (wanted == null && current == null) return@send
            added.forEach { send(TdApi.RemoveProxy(it.id)) }
            if (wanted != null) {
                send(TdApi.AddProxy(wanted.toTd(), true, "")) { added ->
                    if (added is TdApi.Error) AppLog.write("Proxy was not accepted: ${added.message}")
                }
            }
        }
    }

    fun pingProxy(proxy: ProxyEntry, onResult: (Double?) -> Unit) {
        if (client == null) return onResult(null)
        send(TdApi.PingProxy(proxy.toTd())) { result -> onResult((result as? TdApi.Seconds)?.seconds) }
    }

    var countries by mutableStateOf<List<Country>>(emptyList())
        private set

    private fun loadCountries() {
        send(TdApi.GetCountries()) { result ->
            if (result !is TdApi.Countries) return@send
            countries = result.countries.orEmpty()
                .filter { !it.isHidden }
                .flatMap { info ->
                    info.callingCodes.orEmpty().map { code ->
                        Country(info.countryCode, info.name, info.flagEmoji ?: "", code)
                    }
                }
                .sortedBy { it.name }
        }
    }

    fun phoneInfo(fullNumber: String): TdApi.PhoneNumberInfo? {
        val client = client ?: return null
        val result = client.execute(TdApi.GetPhoneNumberInfoSync(
            System.getProperty("user.language") ?: "en",
            fullNumber.filter(Char::isDigit),
        ))
        return result as? TdApi.PhoneNumberInfo
    }

    fun resendCode() = sendAuth(TdApi.ResendAuthenticationCode().apply {
        reason = TdApi.ResendCodeReasonUserRequest()
    })

    private var exiting = false
    private var loggingOut = false
    private var closed = false

    val isClosed: Boolean get() = closed || client == null

    fun close() {
        exiting = true
        flushDrafts()
        send(TdApi.Close())
    }

    private val inbox = java.util.concurrent.ConcurrentLinkedQueue<() -> Unit>()
    private val draining = java.util.concurrent.atomic.AtomicBoolean(false)

    private fun onMain(block: () -> Unit) {
        inbox.add(block)
        if (draining.compareAndSet(false, true)) scheduleDrain()
    }

    private fun scheduleDrain() {
        scope.launch(Dispatchers.Main) { drain() }
    }

    private fun drain() {
        val started = System.nanoTime()
        while (System.nanoTime() - started < DrainBudgetNs) {
            val block = inbox.poll() ?: break
            runCatching(block).onFailure { AppLog.write("TDLib result handling failed", it) }
        }
        if (inbox.isNotEmpty()) return scheduleDrain()
        draining.set(false)
        if (inbox.isNotEmpty() && draining.compareAndSet(false, true)) scheduleDrain()
    }

    fun <R : TdApi.Object> send(
        function: TdApi.Function<R>,
        onResult: (TdApi.Object) -> Unit = {},
    ) {
        val client = client ?: return
        client.send(
            function,
            ResultHandler<R> { result -> onMain { onResult(result) } },
            ExceptionHandler { it.printStackTrace() },
        )
    }

    private fun sendAuth(function: TdApi.Function<TdApi.Ok>) {
        if (authBusy) return
        authError = null
        authBusy = true
        val request = ++authRequest
        scope.launch(Dispatchers.Main) {
            delay(AUTH_TIMEOUT_MS)
            if (authBusy && authRequest == request) {
                authBusy = false
                authError = "Telegram is taking too long to respond. Try again."
            }
        }
        send(function) { result ->
            if (authRequest == request) authBusy = false
            if (result is TdApi.Error) {
                AppLog.write("Auth error ${result.code}: ${result.message}")
                if (result.message != "Another authorization query has started"
                    && result.message != "Request aborted"
                ) {
                    authError = friendlyError(result.message)
                    floodSeconds(result.message)?.let { authRetryAt = System.currentTimeMillis() + it * 1000L }
                }
            }
        }
    }

    private val apiId: Int
        get() = if (BuildConfig.API_ID != 0) BuildConfig.API_ID else settings.apiId.value

    private val apiHash: String
        get() = BuildConfig.API_HASH.ifEmpty { settings.apiHash.value }

    fun setApiCredentials(id: Int, hash: String) {
        settings.apiId.value = id
        settings.apiHash.value = hash.trim()
        sendTdlibParameters()
    }

    private fun sendTdlibParameters() {
        if (apiId == 0 || apiHash.isEmpty()) {
            authState = AuthState.NeedApiCredentials
            return
        }
        val parameters = TdApi.SetTdlibParameters().apply {
            useTestDc = false
            databaseDirectory = File(AppPaths.accountDir(account), "database").absolutePath
            filesDirectory = File(AppPaths.accountDir(account), "files").absolutePath
            databaseEncryptionKey = ByteArray(0)
            useFileDatabase = true
            useChatInfoDatabase = true
            useMessageDatabase = true
            useSecretChats = true
            apiId = this@Telegram.apiId
            apiHash = this@Telegram.apiHash
            systemLanguageCode = System.getProperty("user.language") ?: "en"
            deviceModel = settings.deviceName.value.ifBlank { com.pixelgram.desktop.core.DeviceInfo.model }
            systemVersion = "${System.getProperty("os.name")} ${System.getProperty("os.version")}"
            applicationVersion = BuildConfig.VERSION
        }
        send(parameters) { result ->
            if (result is TdApi.Error) {
                AppLog.write("TDLib parameters error ${result.code}: ${result.message}")
                authError = friendlyError(result.message)
            }
        }
    }

    var findDuplicate: (phone: String?, userId: Long) -> Telegram? = { _, _ -> null }
    var onDuplicate: (existing: Telegram) -> Unit = {}

    fun sendPhone(phone: String) {
        val digits = phone.filter { it.isDigit() }
        findDuplicate(digits, 0L)?.let { existing ->
            onDuplicate(existing)
            return
        }
        sendAuth(TdApi.SetAuthenticationPhoneNumber().apply {
            phoneNumber = phone.filter { it.isDigit() || it == '+' }
        })
    }

    fun requestQr() = sendAuth(TdApi.RequestQrCodeAuthentication().apply {
        otherUserIds = LongArray(0)
    })

    fun sendCode(code: String) = sendAuth(TdApi.CheckAuthenticationCode().apply {
        this.code = code.trim()
    })

    fun sendPassword(password: String) = sendAuth(TdApi.CheckAuthenticationPassword().apply {
        this.password = password
    })

    fun logOut() = send(TdApi.LogOut())

    fun isSavedMessages(chatId: Long): Boolean = me?.id == chatId

    fun isRepliesChat(chatId: Long): Boolean = chatId == RepliesUserId

    fun status(chat: ChatState, id: Long, sending: Boolean, failed: Boolean): MessageStatus = when {
        failed -> MessageStatus.Failed
        sending -> MessageStatus.Sending
        id <= chat.lastReadOutbox || isSavedMessages(chat.id) -> MessageStatus.Read
        else -> MessageStatus.Sent
    }

    fun status(chat: ChatState, message: UiMessage) = status(chat, message.id, message.sending, message.failed)

    fun status(chat: ChatState, message: TdApi.Message) = status(
        chat,
        message.id,
        message.sendingState is TdApi.MessageSendingStatePending,
        message.sendingState is TdApi.MessageSendingStateFailed,
    )

    fun chatTitle(chat: ChatState): String = when {
        isSavedMessages(chat.id) -> SavedMessagesTitle
        isRepliesChat(chat.id) -> com.pixelgram.desktop.core.tr("Replies")
        chat.privateUserId != 0L -> com.pixelgram.desktop.core.LocalNames.get(chat.privateUserId) ?: com.pixelgram.desktop.core.Tweaks.name(chat.title)
        else -> com.pixelgram.desktop.core.LocalNames.get(chat.id) ?: com.pixelgram.desktop.core.Tweaks.name(chat.title)
    }

    fun openSavedMessages(onChat: (Long) -> Unit) {
        if (myUserId != 0L) openPrivateChat(myUserId, onChat = onChat)
    }

    fun openPublicChat(username: String, onChat: (Long) -> Unit, onFail: () -> Unit) {
        send(TdApi.SearchPublicChat().apply { this.username = username }) { result ->
            if (result is TdApi.Chat) onChat(result.id) else onFail()
        }
    }

    fun openSourceMessage(chatId: Long, messageId: Long, done: (SourceMessageState) -> Unit) {
        val check = {
            if (messages[chatId]?.any { it.id == messageId } == true) {
                done(SourceMessageState.Ready)
            } else {
                send(TdApi.GetMessage(chatId, messageId)) { result ->
                    if (result is TdApi.Message) done(SourceMessageState.Ready) else done(SourceMessageState.Missing)
                }
            }
        }
        if (chatId in chats) {
            check()
        } else {
            send(TdApi.GetChat().apply { this.chatId = chatId }) { result ->
                when (result) {
                    is TdApi.Chat -> {
                        addChat(result)
                        check()
                    }
                    else -> done(SourceMessageState.Inaccessible)
                }
            }
        }
    }

    val botStarts = mutableStateMapOf<Long, String>()

    fun startBot(username: String, parameter: String, onChat: (Long) -> Unit, onFail: () -> Unit) {
        send(TdApi.SearchPublicChat().apply { this.username = username }) { result ->
            val chat = result as? TdApi.Chat ?: return@send onFail()
            if (chat.type !is TdApi.ChatTypePrivate) return@send onFail()
            botStarts[chat.id] = parameter
            onChat(chat.id)
        }
    }

    fun needsStart(chat: ChatState): Boolean =
        isBot(chat) && !isBlocked(chat) && (botStarts.containsKey(chat.id) || (chat.lastMessage == null && messages(chat.id).isEmpty()))

    fun sendStart(chat: ChatState) {
        val parameter = botStarts.remove(chat.id).orEmpty()
        if (parameter.isNotEmpty()) {
            send(TdApi.SendBotStartMessage(chat.privateUserId, chat.id, parameter)) { sent ->
                if (sent is TdApi.Error) AppLog.write("Bot start failed ${sent.code}: ${sent.message}")
            }
        } else {
            sendText(chat.id, "/start")
        }
    }

    fun sendBanner(path: String?, done: (String?) -> Unit) {
        if (System.getProperty("pixelgram.demo") == "true") return done(null)
        send(TdApi.SearchPublicChat().apply { username = com.pixelgram.desktop.core.Banners.Bot }) { chat ->
            if (chat !is TdApi.Chat) return@send done("Couldn't reach @${com.pixelgram.desktop.core.Banners.Bot}")
            val content: TdApi.InputMessageContent = if (path != null) {
                TdApi.InputMessageDocument().apply {
                    document = TdApi.InputDocument(TdApi.InputFileLocal(path), null, true)
                    caption = TdApi.FormattedText("/banner", emptyArray())
                }
            } else {
                TdApi.InputMessageText().apply { text = TdApi.FormattedText("/remove", emptyArray()) }
            }
            send(TdApi.SendMessage().apply {
                chatId = chat.id
                inputMessageContent = content
            }) { result ->
                done((result as? TdApi.Error)?.message?.let(::friendlyError))
                tidyServiceBot(chat.id)
            }
        }
    }

    @Volatile private var serviceBotChat = 0L

    private fun isServiceBot(chat: ChatState): Boolean {
        if (chat.privateUserId == 0L) return false
        val names = users[chat.privateUserId]?.usernames?.activeUsernames ?: return false
        return names.any { it.equals(com.pixelgram.desktop.core.Banners.Bot, ignoreCase = true) }
    }

    private fun tidyServiceBot(chatId: Long) {
        if (serviceBotChat != chatId) {
            serviceBotChat = chatId
            listCache.clear()
            listsVersion++
        }
        send(TdApi.SetChatNotificationSettings(chatId, TdApi.ChatNotificationSettings().apply {
            useDefaultMuteFor = false
            muteFor = Int.MAX_VALUE
            useDefaultSound = true
            useDefaultShowPreview = true
            useDefaultMuteStories = true
            useDefaultStorySound = true
            useDefaultShowStoryPoster = true
            useDefaultDisablePinnedMessageNotifications = true
            useDefaultDisableMentionNotifications = true
        })) {}
        send(TdApi.AddChatToList(chatId, TdApi.ChatListArchive())) {}
        Thread {
            Thread.sleep(ServiceBotCleanupMs)
            send(TdApi.DeleteChatHistory(chatId, true, false)) {}
        }.apply { isDaemon = true }.start()
    }

    fun sendBadge(badge: com.pixelgram.desktop.core.CustomBadge?, done: (String?) -> Unit) {
        if (System.getProperty("pixelgram.demo") == "true") return done(null)
        send(TdApi.SearchPublicChat().apply { username = com.pixelgram.desktop.core.Banners.Bot }) { chat ->
            if (chat !is TdApi.Chat) return@send done("Couldn't reach @${com.pixelgram.desktop.core.Banners.Bot}")
            send(TdApi.SendMessage().apply {
                chatId = chat.id
                inputMessageContent = TdApi.InputMessageText().apply { text = TdApi.FormattedText(badge?.command() ?: "/badge", emptyArray()) }
            }) { result ->
                done((result as? TdApi.Error)?.message?.let(::friendlyError))
                tidyServiceBot(chat.id)
            }
        }
    }

    fun internalLinkType(url: String, onResult: (TdApi.InternalLinkType?) -> Unit) {
        send(TdApi.GetInternalLinkType(url)) { result -> onResult(result as? TdApi.InternalLinkType) }
    }

    fun messageLinkInfo(url: String, onResult: (Long, Long) -> Unit) {
        send(TdApi.GetMessageLinkInfo(url)) { result ->
            val info = result as? TdApi.MessageLinkInfo
            onResult(info?.chatId ?: 0L, info?.message?.id ?: 0L)
        }
    }

    fun checkInvite(link: String, done: (TdApi.ChatInviteLinkInfo?) -> Unit) {
        send(TdApi.CheckChatInviteLink(link)) { result -> done(result as? TdApi.ChatInviteLinkInfo) }
    }

    fun joinByInvite(link: String, onChat: (Long) -> Unit) {
        send(TdApi.JoinChatByInviteLink(link)) { joined -> onChat((joined as? TdApi.Chat)?.id ?: 0L) }
    }

    fun searchStickerSet(name: String, onResult: (TdApi.StickerSet?) -> Unit) {
        send(TdApi.SearchStickerSet(name, false)) { result -> onResult(result as? TdApi.StickerSet) }
    }

    fun openPrivateChat(userId: Long, onFail: () -> Unit = {}, onChat: (Long) -> Unit) {
        if (System.getProperty("pixelgram.demo") == "true") {
            chats.values.firstOrNull { it.privateUserId == userId && it.secretChatId == 0 }?.let { onChat(it.id) }
            return
        }
        send(TdApi.CreatePrivateChat().apply {
            this.userId = userId
            force = false
        }) { result ->
            if (result is TdApi.Chat) onChat(result.id) else onFail()
        }
    }

    fun createChat(
        title: String,
        description: String,
        channel: Boolean,
        onResult: (chatId: Long?, error: String?) -> Unit,
    ) {
        send(TdApi.CreateNewSupergroupChat().apply {
            this.title = title.trim()
            this.description = description.trim()
            isChannel = channel
            isForum = false
            forImport = false
        }) { result ->
            when (result) {
                is TdApi.Chat -> onResult(result.id, null)
                is TdApi.Error -> onResult(null, friendlyError(result.message))
                else -> onResult(null, null)
            }
        }
    }

    var contactIds by mutableStateOf<List<Long>?>(null)
        private set

    fun contacts(onResult: (List<Long>) -> Unit) {
        contactIds?.let(onResult)
        send(TdApi.GetContacts()) { result ->
            val ids = (result as? TdApi.Users)?.userIds?.toList().orEmpty()
            contactIds = ids
            onResult(ids)
        }
    }

    fun recentCalls(onResult: (List<TdApi.Message>) -> Unit) {
        send(TdApi.SearchCallMessages().apply {
            offset = ""
            limit = 100
            onlyMissed = false
        }) { result ->
            onResult((result as? TdApi.FoundMessages)?.messages?.toList().orEmpty())
        }
    }

    fun privacyRules(setting: TdApi.UserPrivacySetting, onResult: (TdApi.UserPrivacySettingRules?) -> Unit) {
        send(TdApi.GetUserPrivacySettingRules(setting)) { result -> onResult(result as? TdApi.UserPrivacySettingRules) }
    }

    fun setPrivacyRules(setting: TdApi.UserPrivacySetting, rules: TdApi.UserPrivacySettingRules, done: (String?) -> Unit) {
        send(TdApi.SetUserPrivacySettingRules(setting, rules)) { result -> done((result as? TdApi.Error)?.message?.let(::friendlyError)) }
    }

    fun newChatPrivacy(onResult: (TdApi.NewChatPrivacySettings?) -> Unit) {
        send(TdApi.GetNewChatPrivacySettings()) { result -> onResult(result as? TdApi.NewChatPrivacySettings) }
    }

    fun setNewChatPrivacy(value: TdApi.NewChatPrivacySettings, done: (String?) -> Unit) {
        send(TdApi.SetNewChatPrivacySettings(value)) { result -> done((result as? TdApi.Error)?.message?.let(::friendlyError)) }
    }

    fun terminateSession(id: Long, done: (String?) -> Unit) {
        send(TdApi.TerminateSession(id)) { result -> done((result as? TdApi.Error)?.message?.let(::friendlyError)) }
    }

    fun terminateOtherSessions(done: (String?) -> Unit) {
        send(TdApi.TerminateAllOtherSessions()) { result -> done((result as? TdApi.Error)?.message?.let(::friendlyError)) }
    }

    fun activeSessions(onResult: (List<TdApi.Session>) -> Unit) {
        if (System.getProperty("pixelgram.demo") == "true") return onResult(demoSessions())
        send(TdApi.GetActiveSessions()) { result ->
            onResult((result as? TdApi.Sessions)?.sessions?.toList().orEmpty())
        }
    }

    fun isOnline(chat: ChatState): Boolean {
        val userId = chat.privateUserId
        if (userId == 0L || isSavedMessages(chat.id) || users[userId]?.type is TdApi.UserTypeBot) return false
        return statuses[userId] is TdApi.UserStatusOnline
    }

    private val supergroupMembers = KeyedState<Long, Int>()
    private val basicGroupMembers = KeyedState<Long, Int>()
    private val memberRequests = mutableSetOf<Long>()

    val communities = mutableStateMapOf<Long, TdApi.Community>()
    private val supergroupCommunity = mutableStateMapOf<Long, Long>()
    private val communityRequests = HashSet<Long>()

    fun communityOf(chat: ChatState): TdApi.Community? {
        if (chat.supergroupId == 0L) return null
        val id = supergroupCommunity[chat.supergroupId] ?: run {
            if (communityRequests.add(chat.supergroupId)) {
                val supergroup = chat.supergroupId
                send(TdApi.GetSupergroupFullInfo(supergroup)) { result ->
                    if (result is TdApi.SupergroupFullInfo) supergroupCommunity[supergroup] = result.communityId
                }
            }
            return null
        }
        if (id == 0L) return null
        return communities[id]
    }

    val communityInfo = mutableStateMapOf<Long, TdApi.CommunityFullInfo>()

    fun isMember(chat: ChatState): Boolean = chat.positions.isNotEmpty()

    fun communityChats(id: Long, onResult: (List<TdApi.CommunityChat>) -> Unit) {
        communityInfo[id]?.let { info -> onResult(info.chats.filterNotNull()) }
        send(TdApi.GetCommunityFullInfo(id)) { result ->
            when (result) {
                is TdApi.CommunityFullInfo -> {
                    communityInfo[id] = result
                    val list = result.chats.filterNotNull()
                    list.forEach { loadChat(it.chatId) }
                    onResult(list)
                }
                is TdApi.Error -> {
                    AppLog.write("Community $id: ${result.code} ${result.message}")
                    if (communityInfo[id] == null) onResult(emptyList())
                }
            }
        }
    }

    private fun memberCount(chat: ChatState): Int? = when {
        chat.basicGroupId != 0L -> basicGroupMembers[chat.basicGroupId]
        chat.supergroupId != 0L -> supergroupMembers[chat.supergroupId] ?: run {
            if (memberRequests.add(chat.supergroupId)) {
                val id = chat.supergroupId
                send(TdApi.GetSupergroupFullInfo(id)) { result ->
                    if (result is TdApi.SupergroupFullInfo) {
                        if (result.memberCount > 0) supergroupMembers[id] = result.memberCount
                        supergroupCommunity[id] = result.communityId
                    } else {
                        retryLater { memberRequests.remove(id) }
                    }
                }
            }
            null
        }
        else -> null
    }

    private fun membersLabel(chat: ChatState): String? {
        val count = memberCount(chat) ?: return null
        val noun = if (chat.isChannel) "subscriber" else "member"
        val grouped = "%,d".format(java.util.Locale.US, count).replace(',', ' ')
        return com.pixelgram.desktop.core.tr("$count $noun${if (count == 1) "" else "s"}").replaceFirst(count.toString(), grouped)
    }

    internal fun demoAction(chatId: Long, sender: TdApi.MessageSender, action: TdApi.ChatAction) {
        chatActions[chatId] = listOf(sender to action)
    }

    internal fun demoUpdate(update: TdApi.Update) = handleUpdate(update)

    fun typing(chatId: Long): List<TdApi.MessageSender> =
        chatActions[chatId].orEmpty().filter { (sender, action) ->
            action is TdApi.ChatActionTyping && !(sender is TdApi.MessageSenderUser && sender.userId == myUserId)
        }.map { it.first }

    fun activity(chat: ChatState): Presence? {
        val (sender, action) = chatActions[chat.id]?.lastOrNull() ?: return null
        val label = actionLabel(action) ?: return null
        if (chat.privateUserId != 0L) return Presence(label, true)
        return Presence(senderTitle(sender).substringBefore(' ') + ": " + label, true)
    }

    private fun actionLabel(action: TdApi.ChatAction): String? {
        val tr = com.pixelgram.desktop.core.I18n::tr
        return when (action) {
            is TdApi.ChatActionTyping -> tr("typing…")
            is TdApi.ChatActionRecordingVoiceNote -> tr("recording a voice message")
            is TdApi.ChatActionUploadingVoiceNote -> tr("sending a voice message")
            is TdApi.ChatActionRecordingVideoNote -> tr("recording a video message")
            is TdApi.ChatActionUploadingVideoNote -> tr("sending a video message")
            is TdApi.ChatActionRecordingVideo -> tr("recording a video")
            is TdApi.ChatActionUploadingVideo -> tr("sending a video")
            is TdApi.ChatActionUploadingPhoto -> tr("sending a photo")
            is TdApi.ChatActionUploadingDocument -> tr("sending a file")
            is TdApi.ChatActionChoosingSticker -> tr("choosing a sticker")
            is TdApi.ChatActionChoosingLocation -> tr("choosing a location")
            is TdApi.ChatActionChoosingContact -> tr("choosing a contact")
            is TdApi.ChatActionStartPlayingGame -> tr("playing a game")
            is TdApi.ChatActionWatchingAnimations -> tr("watching") + " " + action.emoji
            else -> null
        }
    }

    private fun sameSender(a: TdApi.MessageSender, b: TdApi.MessageSender) = when {
        a is TdApi.MessageSenderUser && b is TdApi.MessageSenderUser -> a.userId == b.userId
        a is TdApi.MessageSenderChat && b is TdApi.MessageSenderChat -> a.chatId == b.chatId
        else -> false
    }

    fun presence(chat: ChatState): Presence? {
        val userId = chat.privateUserId
        if (isSavedMessages(chat.id)) return null
        if (isRepliesChat(chat.id)) return null
        if (userId == 0L) return membersLabel(chat)?.let { Presence(it, false) }
        if (users[userId]?.type is TdApi.UserTypeBot) return Presence(com.pixelgram.desktop.core.I18n.tr("bot"), false)
        clockMinute
        val tr = com.pixelgram.desktop.core.I18n::tr
        return when (val status = statuses[userId]) {
            is TdApi.UserStatusOnline -> Presence(tr("online"), true)
            is TdApi.UserStatusOffline -> Presence(tr(lastSeen(status.wasOnline)), false)
            is TdApi.UserStatusRecently -> Presence(tr("last seen recently"), false)
            is TdApi.UserStatusLastWeek -> Presence(tr("last seen within a week"), false)
            is TdApi.UserStatusLastMonth -> Presence(tr("last seen within a month"), false)
            else -> Presence(tr("last seen a long time ago"), false)
        }
    }

    private fun lastSeen(wasOnline: Int): String {
        val minutes = (System.currentTimeMillis() / 1000 - wasOnline) / 60
        val zone = java.time.ZoneId.systemDefault()
        val then = java.time.Instant.ofEpochSecond(wasOnline.toLong()).atZone(zone)
        val time = then.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
        val today = java.time.LocalDate.now(zone)
        return when {
            minutes < 1 -> "last seen just now"
            minutes < 60 -> "last seen $minutes min ago"
            then.toLocalDate() == today -> "last seen today at $time"
            then.toLocalDate() == today.minusDays(1) -> "last seen yesterday at $time"
            else -> "last seen " + then.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yy")) + " at $time"
        }
    }

    private val userRequests = mutableSetOf<Long>()

    fun ensureUser(userId: Long) {
        if (userId == 0L || users[userId] != null || !userRequests.add(userId)) return
        send(TdApi.GetUser(userId)) { result ->
            if (result is TdApi.User) users[userId] = result else retryLater { userRequests.remove(userId) }
        }
    }

    private fun retryLater(action: () -> Unit) {
        scope.launch(Dispatchers.Main) {
            delay(RetryAfterMs)
            action()
        }
    }

    fun userName(userId: Long): String {
        ensureUser(userId)
        com.pixelgram.desktop.core.LocalNames.get(userId)?.let { return it }
        val user = users[userId]
        if (user != null && (user.type is TdApi.UserTypeDeleted || user.fullName().isBlank())) return DeletedAccountTitle
        return com.pixelgram.desktop.core.Tweaks.name(user?.fullName() ?: "")
    }

    fun myFullInfo(onResult: (TdApi.UserFullInfo?) -> Unit) {
        if (myUserId == 0L) return onResult(null)
        userFullInfo(myUserId, onResult)
    }

    private fun okOrError(done: (String?) -> Unit): (TdApi.Object) -> Unit = { result ->
        done((result as? TdApi.Error)?.message?.let(::friendlyError))
    }

    fun setName(first: String, last: String, done: (String?) -> Unit) =
        send(TdApi.SetName(first.trim(), last.trim()), okOrError(done))

    fun setUsername(username: String, done: (String?) -> Unit) =
        send(TdApi.SetUsername(username.trim().removePrefix("@")), okOrError(done))

    fun toggleUsername(username: String, active: Boolean, done: (String?) -> Unit) =
        send(TdApi.ToggleUsernameIsActive(username.trim().removePrefix("@"), active), okOrError(done))

    fun reorderUsernames(usernames: List<String>, done: (String?) -> Unit) =
        send(TdApi.ReorderActiveUsernames(usernames.map { it.trim().removePrefix("@") }.toTypedArray()), okOrError(done))

    fun setBio(bio: String, done: (String?) -> Unit) = send(TdApi.SetBio(bio.trim()), okOrError(done))

    fun setBirthdate(day: Int, month: Int, year: Int, done: (String?) -> Unit) {
        val date = if (day == 0 || month == 0) null else TdApi.Birthdate(day, month, year)
        send(TdApi.SetBirthdate(date), okOrError(done))
    }

    fun greetingStickers(onResult: (List<TdApi.Sticker>) -> Unit) {
        if (System.getProperty("pixelgram.demo") == "true") return onResult(demoStickers())
        send(TdApi.GetGreetingStickers()) { result -> onResult((result as? TdApi.Stickers)?.stickers?.toList().orEmpty()) }
    }

    fun setStartPage(title: String, message: String, sticker: TdApi.Sticker?, done: (String?) -> Unit) {
        val page = if (title.isBlank() && message.isBlank() && sticker == null) null else TdApi.InputBusinessStartPage(
            title.trim(),
            message.trim(),
            sticker?.sticker?.let { file -> file.remote?.id?.takeIf { it.isNotEmpty() }?.let { TdApi.InputFileRemote(it) } ?: TdApi.InputFileId(file.id) },
        )
        send(TdApi.SetBusinessStartPage(page), okOrError(done))
    }

    fun setProfilePhoto(path: String, done: (String?) -> Unit) =
        send(TdApi.SetProfilePhoto(TdApi.InputChatPhotoStatic(TdApi.InputFileLocal(path)), false), okOrError(done))

    val messageSenders = androidx.compose.runtime.mutableStateMapOf<Long, TdApi.MessageSender>()

    fun loadMessageSender(chatId: Long) {
        send(TdApi.GetChat(chatId)) { result ->
            (result as? TdApi.Chat)?.messageSenderId?.let { sender -> scope.launch(Dispatchers.Main) { messageSenders[chatId] = sender } }
        }
    }

    fun availableSenders(chatId: Long, done: (List<TdApi.ChatMessageSender>) -> Unit) {
        send(TdApi.GetChatAvailableMessageSenders(chatId)) { result ->
            val list = (result as? TdApi.ChatMessageSenders)?.senders?.toList().orEmpty()
            scope.launch(Dispatchers.Main) { done(list) }
        }
    }

    fun setMessageSender(chatId: Long, sender: TdApi.MessageSender) {
        send(TdApi.SetChatMessageSender(chatId, sender)) { result ->
            if (result !is TdApi.Error) scope.launch(Dispatchers.Main) { messageSenders[chatId] = sender }
        }
    }

    fun setPersonalPhoto(userId: Long, path: String?, done: (String?) -> Unit) =
        send(TdApi.SetUserPersonalProfilePhoto(userId, path?.let { TdApi.InputChatPhotoStatic(TdApi.InputFileLocal(it)) }), okOrError(done))

    fun suggestPhoto(userId: Long, path: String, done: (String?) -> Unit) =
        send(TdApi.SuggestUserProfilePhoto(userId, TdApi.InputChatPhotoStatic(TdApi.InputFileLocal(path))), okOrError(done))

    fun moveProfileAudio(fileId: Int, afterFileId: Int) {
        send(TdApi.SetProfileAudioPosition(fileId, afterFileId)) { loadMyProfileAudios() }
    }

    var giftSellPeriod = DefaultGiftSellPeriod

    fun canSellGift(gift: TdApi.ReceivedGift): Boolean =
        gift.sellStarCount > 0 && (gift.date == 0 || gift.date.toLong() + giftSellPeriod > System.currentTimeMillis() / 1000)

    val isPremium: Boolean get() = me?.isPremium == true

    fun sendContent(chatId: Long, content: TdApi.InputMessageContent, replyToId: Long = 0, done: (String?) -> Unit = {}) {
        send(TdApi.SendMessage().apply {
            this.chatId = chatId
            topicId = topicOf(chatId)
            replyTo = replyInput(replyToId)
            inputMessageContent = content
        }) { result -> done((result as? TdApi.Error)?.message) }
    }

    fun toggleChecklistTask(message: UiMessage, taskId: Int, done: Boolean) {
        send(TdApi.MarkChecklistTasksAsDone(message.chatId, message.id, if (done) intArrayOf(taskId) else IntArray(0), if (done) IntArray(0) else intArrayOf(taskId)))
    }

    fun composeArticle(prompt: String, done: (TdApi.RichMessage?, String?) -> Unit) {
        send(TdApi.CreateRichMessageWithAi(prompt, com.pixelgram.desktop.core.I18n.code, false)) { result ->
            done(result as? TdApi.RichMessage, (result as? TdApi.Error)?.message)
        }
    }

    fun fullRichMessage(message: UiMessage, done: (TdApi.RichMessage?) -> Unit) {
        send(TdApi.GetFullRichMessage(message.chatId, message.id)) { result -> done(result as? TdApi.RichMessage) }
    }

    fun sendAudio(chatId: Long, audio: TdApi.Audio) {
        send(TdApi.SendMessage().apply {
            this.chatId = chatId
            topicId = topicOf(chatId)
            inputMessageContent = TdApi.InputMessageAudio().apply {
                this.audio = TdApi.InputAudio().apply {
                    this.audio = remoteInput(audio.audio)
                    duration = audio.duration
                    title = audio.title
                    performer = audio.performer
                }
            }
        })
    }

    suspend fun downloaded(file: TdApi.File): String? {
        download(file)
        repeat(DownloadWaitSteps) {
            localPath(file)?.let { return it }
            kotlinx.coroutines.delay(DownloadWaitMs)
        }
        return localPath(file)
    }

    fun setProfileVideo(path: String, done: (String?) -> Unit) =
        send(TdApi.SetProfilePhoto(TdApi.InputChatPhotoAnimation(TdApi.InputFileLocal(path), 0.0), false), okOrError(done))

    fun setPreviousProfilePhoto(photoId: Long, done: (String?) -> Unit) =
        send(TdApi.SetProfilePhoto(TdApi.InputChatPhotoPrevious(photoId), false), okOrError(done))

    fun deleteProfilePhoto(photoId: Long, done: (String?) -> Unit) =
        send(TdApi.DeleteProfilePhoto(photoId), okOrError(done))

    fun profilePhotos(userId: Long, onResult: (List<TdApi.ChatPhoto>) -> Unit) {
        send(TdApi.GetUserProfilePhotos(userId, 0, ProfilePhotosLimit)) { result ->
            onResult((result as? TdApi.ChatPhotos)?.photos?.toList().orEmpty())
        }
    }

    fun userFullInfo(userId: Long, onResult: (TdApi.UserFullInfo?) -> Unit) {
        if (System.getProperty("pixelgram.demo.startpage") == "true") return onResult(TdApi.UserFullInfo().apply {
            businessInfo = TdApi.BusinessInfo().apply { startPage = TdApi.BusinessStartPage("Hey, it's Bob!", "Tap the sticker to say hi", demoStickers().firstOrNull()) }
        })
        send(TdApi.GetUserFullInfo().apply { this.userId = userId }) { result ->
            (result as? TdApi.UserFullInfo)?.let { blockedUsers[userId] = it.blockList != null }
            onResult(result as? TdApi.UserFullInfo)
        }
    }

    fun loadChat(chatId: Long) {
        if (chatId != 0L && chatId !in chats) send(TdApi.GetChat().apply { this.chatId = chatId })
    }

    fun suitablePersonalChats(onResult: (List<Long>) -> Unit) {
        send(TdApi.GetSuitablePersonalChats()) { result ->
            onResult((result as? TdApi.Chats)?.chatIds?.toList().orEmpty())
        }
    }

    fun setPersonalChat(chatId: Long, onResult: (error: String?) -> Unit) {
        send(TdApi.SetPersonalChat().apply { this.chatId = chatId }) { result ->
            onResult((result as? TdApi.Error)?.let { friendlyError(it.message) })
        }
    }

    fun storageStatistics(onResult: (TdApi.StorageStatisticsFast?) -> Unit) {
        send(TdApi.GetStorageStatisticsFast()) { result ->
            onResult(result as? TdApi.StorageStatisticsFast)
        }
    }

    fun clearCache(onDone: () -> Unit) {
        send(TdApi.OptimizeStorage().apply {
            size = 0
            ttl = 0
            count = 0
            immunityDelay = 0
            returnDeletedFileStatistics = false
            chatLimit = 0
        }) { onDone() }
    }

    private fun handleUpdate(update: TdApi.Object) {
        when (update) {
            is TdApi.UpdateAuthorizationState -> handleAuthState(update.authorizationState)
            is TdApi.UpdateNewChat -> addChat(update.chat)
            is TdApi.UpdateChatTitle -> chats[update.chatId]?.title = update.title
            is TdApi.UpdateOption -> if (update.name == "gift_sell_period") {
                (update.value as? TdApi.OptionValueInteger)?.value?.toInt()?.let { giftSellPeriod = it }
            }
            is TdApi.UpdateChatMessageSender -> scope.launch(Dispatchers.Main) {
                val sender = update.messageSenderId
                if (sender != null) messageSenders[update.chatId] = sender else messageSenders.remove(update.chatId)
            }
            is TdApi.UpdateChatPhoto -> chats[update.chatId]?.let { state ->
                state.photo = update.photo?.small
                state.bigPhoto = update.photo?.big
            }
            is TdApi.UpdateChatLastMessage -> chats[update.chatId]?.let { chat ->
                chat.lastMessage = update.lastMessage
                update.positions?.forEach { applyPosition(chat, it) }
            }
            is TdApi.UpdateChatReplyMarkup -> chats[update.chatId]?.let { chat ->
                chat.replyMarkupMessageId = update.replyMarkupMessage?.id ?: 0L
                chat.keyboard = update.replyMarkupMessage?.replyMarkup as? TdApi.ReplyMarkupShowKeyboard
            }
            is TdApi.UpdateChatDraftMessage -> chats[update.chatId]?.let { chat ->
                val date = update.draftMessage?.date
                val echo = date != null && date <= (localDraftDates[update.chatId] ?: 0)
                if (!echo) chat.draft = draftText(update.draftMessage)
                update.positions?.forEach { applyPosition(chat, it) }
            }
            is TdApi.UpdateChatPosition -> chats[update.chatId]?.let { applyPosition(it, update.position) }
            is TdApi.UpdateChatBackground -> chats[update.chatId]?.background = update.background
            is TdApi.UpdateChatTheme -> chats[update.chatId]?.theme = update.theme
            is TdApi.UpdateEmojiChatThemes -> emojiThemes = update.chatThemes.filterNotNull()
            is TdApi.UpdateChatPermissions -> chats[update.chatId]?.permissions = update.permissions
            is TdApi.UpdateChatMember -> chats[update.chatId]?.takeIf { chatRoles[it.id] != null }?.let(::refreshRoles)
            is TdApi.UpdateForumTopic -> {
                topicsVersion[update.chatId] = (topicsVersion[update.chatId] ?: 0) + 1
                topicReadInbox[update.chatId to update.forumTopicId] = update.lastReadInboxMessageId
            }
            is TdApi.UpdateForumTopicInfo -> topicsVersion[update.info.chatId] = (topicsVersion[update.info.chatId] ?: 0) + 1
            is TdApi.UpdateSavedMessagesTopic -> savedTopics[update.topic.id] = update.topic
            is TdApi.UpdateChatBlockList -> chats[update.chatId]?.privateUserId?.takeIf { it != 0L }?.let { userId ->
                blockedUsers[userId] = update.blockList != null
            }
            is TdApi.UpdateChatReadInbox -> chats[update.chatId]?.let { chat ->
                chat.unreadCount = update.unreadCount
                chat.lastReadInbox = update.lastReadInboxMessageId
                chatListsChanged()
            }
            is TdApi.UpdateChatUnreadMentionCount -> chats[update.chatId]?.let { chat ->
                chat.unreadMentions = update.unreadMentionCount
                chatListsChanged()
            }
            is TdApi.UpdateMessageMentionRead -> chats[update.chatId]?.let { chat ->
                chat.unreadMentions = update.unreadMentionCount
                chatListsChanged()
            }
            is TdApi.UpdateChatMessageAutoDeleteTime -> chats[update.chatId]?.autoDelete = update.messageAutoDeleteTime
            is TdApi.UpdateSecretChat -> secretChats[update.secretChat.id] = update.secretChat
            is TdApi.UpdateChatHasProtectedContent -> chats[update.chatId]?.protectedContent = update.hasProtectedContent
            is TdApi.UpdateChatPendingJoinRequests -> chats[update.chatId]?.joinRequests = update.pendingJoinRequests?.totalCount ?: 0
            is TdApi.UpdateChatUnreadReactionCount -> chats[update.chatId]?.unreadReactions = update.unreadReactionCount
            is TdApi.UpdateMessageUnreadReactions -> {
                chats[update.chatId]?.unreadReactions = update.unreadReactionCount
                if (update.chatId in openChats && update.unreadReactions?.isNotEmpty() == true) {
                    val list = liveReactions.getOrPut(update.chatId) { androidx.compose.runtime.mutableStateListOf() }
                    if (update.messageId !in list) list.add(update.messageId)
                }
            }
            is TdApi.UpdateProfileAccentColors -> update.colors.forEach { profileAccents[it.id] = it }
            is TdApi.UpdateChatHasScheduledMessages -> {
                chats[update.chatId]?.hasScheduled = update.hasScheduledMessages
                scheduledVersion++
            }
            is TdApi.UpdateChatIsMarkedAsUnread -> chats[update.chatId]?.let { chat ->
                chat.markedUnread = update.isMarkedAsUnread
                chatListsChanged()
            }
            is TdApi.UpdateConnectionState -> {
                connection = when (update.state) {
                    is TdApi.ConnectionStateWaitingForNetwork -> ConnectionStatus.WaitingForNetwork
                    is TdApi.ConnectionStateConnectingToProxy -> ConnectionStatus.ConnectingToProxy
                    is TdApi.ConnectionStateConnecting -> ConnectionStatus.Connecting
                    is TdApi.ConnectionStateUpdating -> ConnectionStatus.Updating
                    else -> ConnectionStatus.Ready
                }
                if (connection == ConnectionStatus.Ready) synced = true
            }
            is TdApi.UpdateUnreadChatCount -> ChatListKey.of(update.chatList)?.let { key ->
                unread[key] = UnreadCount(update.unreadCount, update.unreadUnmutedCount)
                listTotals[key] = update.totalCount
            }
            is TdApi.UpdateUnreadMessageCount -> ChatListKey.of(update.chatList)?.let { key ->
                unreadMessages[key] = UnreadCount(update.unreadCount, update.unreadUnmutedCount)
            }
            is TdApi.UpdateReactionNotificationSettings -> reactionNotifications = update.notificationSettings
            is TdApi.UpdateChatReadOutbox -> chats[update.chatId]?.lastReadOutbox = update.lastReadOutboxMessageId
            is TdApi.UpdateMessageSendFailed -> messages[update.message.chatId]?.let { list ->
                val index = list.indexOfFirst { it.id == update.oldMessageId }
                if (index >= 0) list[index] = update.message.toUi().copy(key = list[index].key)
            }
            is TdApi.UpdateUserStatus -> statuses[update.userId] = update.status
            is TdApi.UpdateChatAction -> {
                val others = chatActions[update.chatId].orEmpty().filterNot { sameSender(it.first, update.senderId) }
                chatActions[update.chatId] = if (update.action is TdApi.ChatActionCancel) others else others + (update.senderId to update.action)
            }
            is TdApi.UpdateAnimatedEmojiMessageClicked -> emojiClicks[update.chatId to update.messageId] = update.sticker
            is TdApi.UpdateTonWalletState -> tonWallet = update.state
            is TdApi.UpdateAccentColors -> AccentColors.update(update.colors)
            is TdApi.UpdateUser -> {
                users[update.user.id] = update.user
                update.user.status?.let { statuses[update.user.id] = it }
                if (update.user.id == myUserId) me = update.user
            }
            is TdApi.UpdateFile -> {
                val file = update.file
                val local = file.local
                if (local != null && local.isDownloadingCompleted) {
                    filePaths[file.id] = local.path
                } else if (filePaths.remove(file.id) != null) {
                    requestedFiles.remove(file.id)
                }
                if (local != null && local.isDownloadingActive && local.path.isNotEmpty()) {
                    partialFiles[file.id] = local.path to local.downloadedPrefixSize
                } else if (local?.isDownloadingCompleted == true || local?.isDownloadingActive == false) {
                    partialFiles.remove(file.id)
                }
                val total = maxOf(file.size, file.expectedSize).toFloat()
                when {
                    total > 0 && local?.isDownloadingActive == true -> transfers[file.id] = local.downloadedSize / total
                    total > 0 && file.remote?.isUploadingActive == true -> transfers[file.id] = file.remote.uploadedSize / total
                    else -> transfers.remove(file.id)
                }
            }
            is TdApi.UpdateChatFolders -> {
                folders.clear()
                update.chatFolders?.forEach { info ->
