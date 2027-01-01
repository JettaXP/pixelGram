package com.pixelgram.desktop.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import com.pixelgram.desktop.ui.components.expressive.PressListItem
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.pixelgram.desktop.core.AvatarKind
import com.pixelgram.desktop.core.I18n
import com.pixelgram.desktop.core.LocalNames
import com.pixelgram.desktop.core.LocalPhotos
import com.pixelgram.desktop.core.Tweaks
import com.pixelgram.desktop.core.tr
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.telegram.fullName
import com.pixelgram.desktop.ui.components.Avatar
import com.pixelgram.desktop.ui.components.AvatarImage
import com.pixelgram.desktop.ui.components.ChatAvatar
import com.pixelgram.desktop.ui.components.Text
import com.pixelgram.desktop.ui.components.expressive.BasicAlertDialog
import com.pixelgram.desktop.ui.components.expressive.FilledTonalButton
import com.pixelgram.desktop.ui.components.expressive.OutlinedButton
import com.pixelgram.desktop.ui.components.expressive.TextButton
import com.pixelgram.desktop.ui.icons.Icons
import com.pixelgram.desktop.ui.icons.outlined.AutoAwesome
import com.pixelgram.desktop.ui.icons.outlined.CalendarMonth
import com.pixelgram.desktop.ui.icons.outlined.Close
import com.pixelgram.desktop.ui.icons.outlined.ContentCopy
import com.pixelgram.desktop.ui.icons.outlined.Diamond
import com.pixelgram.desktop.ui.icons.outlined.Star
import com.pixelgram.desktop.ui.theme.LocalAppSettings
import it.tdlight.jni.TdApi
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.math.BigDecimal
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume

internal fun normalizeUsername(name: String): String = name.trim().trimStart('@')

internal fun usernameLink(name: String): String = "https://t.me/${normalizeUsername(name)}"

internal sealed interface UsernameCollectibleLookup {
    data class Collectible(val info: TdApi.CollectibleItemInfo) : UsernameCollectibleLookup
    data object Plain : UsernameCollectibleLookup
    data object Unavailable : UsernameCollectibleLookup
}

internal fun classifyUsernameCollectibleResult(result: TdApi.Object): UsernameCollectibleLookup = when (result) {
    is TdApi.CollectibleItemInfo -> UsernameCollectibleLookup.Collectible(result)
    is TdApi.Error -> if (
        result.code == 400 && result.message in setOf("COLLECTIBLE_NOT_FOUND", "COLLECTIBLE_INVALID")
    ) UsernameCollectibleLookup.Plain else UsernameCollectibleLookup.Unavailable
    else -> UsernameCollectibleLookup.Unavailable
}

internal suspend fun loadUsernameCollectible(telegram: Telegram, name: String): UsernameCollectibleLookup {
    val username = normalizeUsername(name)
    if (username.isBlank() || telegram.isClosed) return UsernameCollectibleLookup.Unavailable
    return try {
        withTimeoutOrNull(15_000L) {
            suspendCancellableCoroutine { continuation ->
                telegram.send(TdApi.GetCollectibleItemInfo(TdApi.CollectibleItemTypeUsername(username))) {
                    if (continuation.isActive) continuation.resume(classifyUsernameCollectibleResult(it))
                }
            }
        } ?: UsernameCollectibleLookup.Unavailable
    } catch (error: kotlinx.coroutines.CancellationException) {
        throw error
    } catch (_: Exception) {
        UsernameCollectibleLookup.Unavailable
    }
}

@Composable
internal fun CollectibleUsername(
    telegram: Telegram,
    name: String,
    names: List<String>,
    choose: (String) -> Unit,
    close: () -> Unit,
    owner: TdApi.MessageSender? = null,
) = key(telegram, normalizeUsername(name)) {
    val username = normalizeUsername(name)
    var lookup by remember { mutableStateOf<UsernameCollectibleLookup?>(null) }
    var retryCount by remember { mutableIntStateOf(0) }
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(telegram, username, retryCount) {
        lookup = null
        lookup = loadUsernameCollectible(telegram, username)
    }
    val clipboard = LocalClipboardManager.current
    val uri = LocalUriHandler.current
    val user = (owner as? TdApi.MessageSenderUser)?.userId?.let { id ->
        telegram.users[id] ?: telegram.me?.takeIf { it.id == id }
    }
    val chat = (owner as? TdApi.MessageSenderChat)?.chatId?.let { telegram.chats[it] }
    val ownerName = when (owner) {
        is TdApi.MessageSenderUser -> LocalNames.get(owner.userId) ?: Tweaks.name(user?.fullName().orEmpty())
        is TdApi.MessageSenderChat -> chat?.let(telegram::chatTitle).orEmpty()
        else -> ""
    }
    val settings = LocalAppSettings.current
    val windowSize = LocalWindowInfo.current.containerSize
    val density = LocalDensity.current
    val width = with(density) { (windowSize.width.toDp() - 32.dp).coerceIn(0.dp, 420.dp) }
    val height = with(density) { (windowSize.height.toDp() - 32.dp).coerceAtLeast(0.dp) }
    BasicAlertDialog(
        onDismissRequest = close,
        modifier = Modifier.width(width).heightIn(max = height),
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        UsernameCardContent(
            name = username,
            names = names,
            info = (lookup as? UsernameCollectibleLookup.Collectible)?.info,
            loading = lookup == null,
            unavailable = lookup == UsernameCollectibleLookup.Unavailable,
            ownerName = ownerName,
            copied = copied,
            choose = choose,
            copy = {
                clipboard.setText(AnnotatedString(usernameLink(username)))
                copied = true
            },
            close = close,
            retry = { retryCount++ },
            openFragment = { uri.openUri(it) },
            ownerAvatar = {
                when {
                    chat != null && settings != null -> ChatAvatar(chat, telegram, settings, 34.dp)
                    user != null && settings != null -> Avatar(
                        ownerName,
                        user.profilePhoto?.small,
                        telegram,
                        settings,
                        34.dp,
                        kind = if (user.type is TdApi.UserTypeBot) AvatarKind.Bot else AvatarKind.Private,
                        localPath = LocalPhotos.get(user.id)?.takeIf { File(it).isFile },
                    )
                    else -> AvatarImage(ownerName, user?.profilePhoto?.small ?: chat?.photo, telegram, CircleShape, 34.dp)
                }
            },
        )
    }
}

@Composable
internal fun UsernameCardContent(
    name: String,
    names: List<String>,
    info: TdApi.CollectibleItemInfo?,
    loading: Boolean,
    ownerName: String,
    copied: Boolean,
    choose: (String) -> Unit,
    copy: () -> Unit,
    close: () -> Unit,
    openFragment: (String) -> Unit,
    modifier: Modifier = Modifier,
    ownerAvatar: @Composable () -> Unit = {},
    unavailable: Boolean = false,
    retry: () -> Unit = {},
) {
    val username = normalizeUsername(name)
    val palette = usernamePalette(username)
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier,
    ) {
        Box {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    Box(
                        Modifier.fillMaxWidth()
                            .heightIn(min = (maxWidth * 0.76f).coerceIn(220.dp, 320.dp))
                            .background(Brush.radialGradient(listOf(palette.center, palette.edge))),
                        contentAlignment = Alignment.Center,
                    ) {
                        UsernamePattern(palette, Modifier.matchParentSize())
                        Text(
                            "#${usernamePaletteIndex(username)} ${palette.name}",
                            Modifier.align(Alignment.BottomStart).padding(12.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.label,
                            translate = false,
                        )
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 64.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                "@$username",
                                Modifier.fillMaxWidth(),
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                translate = false,
                            )
                            Text(
                                when {
                                    info != null -> "Collectible username"
                                    loading -> "Loading…"
                                    unavailable -> "Details unavailable"
                                    else -> "Username"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.label,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (ownerName.isNotBlank()) {
                        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                            Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ownerAvatar()
                                Text(ownerName, Modifier.weight(1f, fill = false).padding(end = 6.dp), style = MaterialTheme.typography.labelLarge, translate = false)
                            }
                        }
                    }
                    if (loading) {
                        CircularProgressIndicator(Modifier.size(28.dp))
                    } else if (info != null) {
                        UsernamePurchaseInfo(info)
                    } else if (unavailable) {
                        UsernameLookupUnavailable(retry)
                    }
                    val others = names.map(::normalizeUsername).filter { it.isNotBlank() && !it.equals(username, ignoreCase = true) }.distinctBy { it.lowercase(Locale.ROOT) }
                    if (others.isNotEmpty()) {
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Other usernames", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            others.forEach { other ->
                                TextButton(onClick = { choose(other) }, modifier = Modifier.fillMaxWidth()) {
                                    Text("@$other", textAlign = TextAlign.Center, translate = false)
                                }
                            }
                        }
                    }
                    FilledTonalButton(onClick = copy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                        Icon(Icons.Outlined.ContentCopy, null, Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (copied) "Link copied" else "Copy link", textAlign = TextAlign.Center)
                    }
                    info?.url?.takeIf { it.startsWith("https://fragment.com/") }?.let { url ->
                        OutlinedButton(onClick = { openFragment(url) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                            Text("Open on Fragment", textAlign = TextAlign.Center)
                        }
                    }
                }
            }
            FilledIconButton(
                onClick = close,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.Black.copy(alpha = 0.18f), contentColor = Color.White),
            ) {
                Icon(Icons.Outlined.Close, tr("Close"))
            }
        }
    }
}

@Composable
private fun UsernameLookupUnavailable(retry: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Username details are unavailable", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        OutlinedButton(onClick = retry) { Text("Retry") }
    }
}

internal fun usernamePurchasePrice(info: TdApi.CollectibleItemInfo): String? {
    val crypto = if (info.cryptocurrencyAmount >= 0 && !info.cryptocurrency.isNullOrBlank()) {
        "${BigDecimal.valueOf(info.cryptocurrencyAmount, 9).stripTrailingZeros().toPlainString()} ${info.cryptocurrency}"
    } else null
    val fiat = if (info.amount >= 0 && !info.currency.isNullOrBlank()) formatPrice(info.amount, info.currency) else null
    return listOfNotNull(crypto, fiat?.let { if (crypto != null) "($it)" else it }).joinToString(" ").takeIf { it.isNotEmpty() }
}

@Composable
private fun UsernamePurchaseInfo(info: TdApi.CollectibleItemInfo) {
    val date = info.purchaseDate.takeIf { it > 0 }?.let {
        DateFormat.getDateInstance(DateFormat.LONG, Locale.forLanguageTag(I18n.code)).format(Date(it * 1000L))
    }
    val price = usernamePurchasePrice(info)
    if (date == null && price == null) return
    val rows = buildList {
        if (date != null) add(Triple(Icons.Outlined.CalendarMonth, "Purchased", date))
        if (price != null) add(Triple(Icons.Outlined.Diamond, "Bought for", price))
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        rows.forEachIndexed { index, (icon, label, value) ->
            PressListItem(
                onClick = {},
                shapes = ListItemDefaults.segmentedShapes(index, rows.size),
                colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
                leadingContent = { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) },
                supportingContent = { Text(value, translate = false) },
            ) { Text(label) }
        }
    }
}

@Composable
private fun UsernamePattern(palette: UsernamePalette, modifier: Modifier = Modifier) {
    val symbols = listOf(UsernameCrown, Icons.Outlined.Diamond, UsernamePlane, Icons.Outlined.Star, Icons.Outlined.AutoAwesome)
    BoxWithConstraints(modifier) {
        UsernamePatternPositions.forEachIndexed { index, (x, y) ->
            val size = if (index % 4 == 0) 22.dp else 16.dp
            Icon(
                symbols[index % symbols.size],
                null,
                Modifier.absoluteOffset(x = (maxWidth - size) * x, y = (maxHeight - size) * y)
                    .size(size).rotate(((index * 23) % 70 - 35).toFloat()),
                tint = if (index % 5 == 4) palette.label.copy(alpha = 0.82f) else palette.pattern.copy(alpha = if (index % 3 == 0) 0.64f else 0.48f),
            )
        }
    }
}

private val UsernamePatternPositions = listOf(
    0.09f to 0.12f, 0.30f to 0.08f, 0.52f to 0.15f, 0.74f to 0.10f, 0.93f to 0.26f,
    0.18f to 0.31f, 0.67f to 0.28f, 0.03f to 0.48f, 0.96f to 0.53f, 0.09f to 0.72f,
    0.30f to 0.77f, 0.55f to 0.73f, 0.77f to 0.76f, 0.93f to 0.89f, 0.15f to 0.94f,
    0.41f to 0.93f, 0.67f to 0.95f, 0.02f to 0.91f, 0.87f to 0.05f, 0.40f to 0.28f,
)

private val UsernameCrown by lazy {
    ImageVector.Builder("UsernameCrown", 24.dp, 24.dp, 24f, 24f)
        .addPath(addPathNodes("M4 19H20V21H4ZM2 5L7.5 9.5L12 2L16.5 9.5L22 5L19.5 17H4.5ZM5.1 10.1L6.2 15H17.8L18.9 10.1L16 12.5L12 5.9L8 12.5Z"), fill = SolidColor(Color.White))
        .build()
}

private val UsernamePlane by lazy {
    ImageVector.Builder("UsernamePlane", 24.dp, 24.dp, 24f, 24f)
        .addPath(addPathNodes("M21.5 3.2L18.2 20.1C18 21.3 17.3 21.6 16.3 21L11.3 17.3L8.9 19.6C8.6 19.9 8.4 20.1 7.9 20.1L8.3 14.9L17.8 6.3C18.2 5.9 17.7 5.7 17.2 6L5.5 13.4L0.5 11.8C-0.6 11.5-0.6 10.7 0.7 10.2L20.2 2.7C21.1 2.4 21.8 2.9 21.5 3.2Z"), fill = SolidColor(Color.White))
        .build()
}
