package com.pixelgram.desktop.ui.main

import com.pixelgram.desktop.ui.components.expressive.Button
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.ui.components.Text
import com.pixelgram.desktop.ui.icons.Icons
import com.pixelgram.desktop.ui.icons.filled.KeyboardArrowDown
import com.pixelgram.desktop.core.tr
import it.tdlight.jni.TdApi
import com.pixelgram.desktop.telegram.reactionKey
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

internal const val PaidStar = "paid:star"
internal const val ChooseStars = "paid:choose"

@Composable
internal fun StarChip(count: Int?, pick: (String) -> Unit) {
    Surface(shape = CircleShape, color = if (count == null) androidx.compose.ui.graphics.Color.Transparent else MaterialTheme.colorScheme.secondaryContainer) {
        Row(Modifier.combinedClickable(onClick = { pick(PaidStar) }, onLongClick = { pick(ChooseStars) })
            .then(if (count == null) Modifier.size(36.dp) else Modifier.padding(horizontal = 8.dp, vertical = 4.dp)),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            StarMark(Modifier.size(if (count == null) 24.dp else 20.dp))
            if (count != null) Text(count.toString(), Modifier.padding(start = 4.dp), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun StarMark(modifier: Modifier) {
    Image(com.pixelgram.desktop.ui.icons.TelegramStar, tr("Star Reaction"), modifier)
}

@Composable
internal fun StarWave(version: Int) {
    if (version == 0) return
    val progress = remember(version) { Animatable(0f) }
    LaunchedEffect(version) { progress.animateTo(1f, tween(780)) }
    if (progress.value < 1f) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(160.dp).graphicsLayer {
            scaleX = 0.2f + progress.value * 12f
            scaleY = scaleX
            alpha = (1f - progress.value) * 0.24f
        }) {}
        StarMark(Modifier.size(86.dp).graphicsLayer {
            scaleX = 0.6f + progress.value
            scaleY = scaleX
            rotationZ = 40f * (progress.value - 0.5f)
            alpha = 1f - progress.value * progress.value
        })
    }
}

internal data class StarLeader(val sender: TdApi.MessageSender?, val stars: Long, val mine: Boolean, val anonymous: Boolean)

internal fun starLeaders(reactors: List<TdApi.PaidReactor>, sender: TdApi.MessageSender, count: Long, show: Boolean): List<StarLeader> {
    val previous = reactors.firstOrNull { it.isMe }?.starCount ?: 0L
    val others = reactors.filterNot { it.isMe }.map { StarLeader(it.senderId, it.starCount, false, it.isAnonymous) }
    return (others + StarLeader(sender, previous + count, true, !show)).sortedByDescending { it.stars }.take(3)
}

@OptIn(androidx.compose.animation.ExperimentalSharedTransitionApi::class)
@Composable
internal fun StarDialog(telegram: Telegram, chatId: Long, messageId: Long, close: () -> Unit, send: (Long, TdApi.PaidReactionType) -> Unit) {
    val title = tr("Star Reaction")
    val anonymous = tr("Anonymous")
    val me = telegram.me?.id ?: 0L
    val self = remember(me) { TdApi.MessageSenderUser(me) }
    var reactors by remember { mutableStateOf(emptyList<TdApi.PaidReactor>()) }
    var channels by remember { mutableStateOf(emptyList<TdApi.MessageSenderChat>()) }
    var sender by remember(self) { mutableStateOf<TdApi.MessageSender>(self) }
    var expanded by remember { mutableStateOf(false) }
    var amount by remember { mutableIntStateOf(1) }
    var show by remember { mutableStateOf(true) }
    var allowed by remember { mutableStateOf(false) }
    var limit by remember { mutableIntStateOf(10000) }
    var senderLoaded by remember { mutableStateOf(false) }
    var limitLoaded by remember { mutableStateOf(false) }
    LaunchedEffect(chatId, messageId) {
        telegram.send(TdApi.GetMessageAvailableReactions(chatId, messageId, 5)) { result ->
            val available = result as? TdApi.AvailableReactions
            allowed = available?.unavailabilityReason == null && available != null &&
                (available.topReactions + available.recentReactions + available.popularReactions).any { it.type.reactionKey() == PaidStar }
        }
        telegram.send(TdApi.GetOption("paid_reaction_star_count_max")) {
            limit = (it as? TdApi.OptionValueInteger)?.value?.coerceIn(1L, 10000L)?.toInt() ?: 10000
            amount = amount.coerceAtMost(limit)
            limitLoaded = true
        }
        telegram.send(TdApi.GetMessage(chatId, messageId)) {
            reactors = (it as? TdApi.Message)?.interactionInfo?.reactions?.paidReactors?.toList().orEmpty()
            reactors.firstOrNull { it.isMe }?.let { own ->
                show = !own.isAnonymous
                sender = own.senderId ?: self
            }
            senderLoaded = true
        }
        telegram.send(TdApi.GetChatAvailablePaidMessageReactionSenders(chatId)) {
            channels = (it as? TdApi.MessageSenders)?.senders?.filterIsInstance<TdApi.MessageSenderChat>().orEmpty()
        }
    }
    fun label(id: TdApi.MessageSender?): String = telegram.senderTitle(id)
    @Composable fun face(id: TdApi.MessageSender?, hidden: Boolean, large: Boolean) {
        val size = if (large) 44.dp else 28.dp
        if (hidden || id == null) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(size)) {
                val icon = remember { org.jetbrains.skia.Image.makeFromEncoded(requireNotNull(StarLeader::class.java.getResourceAsStream("/tg_anonymous.webp")).use { it.readBytes() }).toComposeImageBitmap() }
                Image(icon, anonymous, Modifier.padding(5.dp))
            }
        } else {
            val photo = when (id) {
                is TdApi.MessageSenderUser -> telegram.users[id.userId]?.profilePhoto?.small
                is TdApi.MessageSenderChat -> telegram.chats[id.chatId]?.photo
                else -> null
            }
            com.pixelgram.desktop.ui.components.AvatarImage(label(id), photo, telegram, CircleShape, size)
        }
    }
    AlertDialog(onDismissRequest = close, title = {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(title, Modifier.padding(horizontal = 52.dp), style = MaterialTheme.typography.titleMedium, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Box(Modifier.align(Alignment.CenterStart)) {
                Surface(onClick = { expanded = true }, enabled = channels.isNotEmpty(), shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                    Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        face(sender, false, false)
                        if (channels.isNotEmpty()) Icon(Icons.Filled.KeyboardArrowDown, null, Modifier.size(16.dp))
                    }
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    (listOf<TdApi.MessageSender>(self) + channels).forEach { option ->
                        DropdownMenuItem(text = { Text(label(option)) }, leadingIcon = { face(option, false, false) },
                            onClick = { sender = option; expanded = false; show = true })
                    }
                }
            }
        }
    }, text = {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StarMark(Modifier.size(28.dp))
                Text(amount.toString(), style = MaterialTheme.typography.headlineMedium)
            }
            Slider(value = amount.toFloat(), onValueChange = { amount = it.roundToInt().coerceIn(1, limit) }, valueRange = 1f..maxOf(2, limit).toFloat(), enabled = allowed && senderLoaded && limitLoaded && limit > 1)
            BoxWithConstraints(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                val leaders = starLeaders(reactors, sender, amount.toLong(), show)
                val leaderWidth = maxWidth / maxOf(1, leaders.size)
                LazyRow(userScrollEnabled = false) {
                    itemsIndexed(leaders, key = { index, leader -> if (leader.mine) "mine" else when (val id = leader.sender) {
                        is TdApi.MessageSenderUser -> "user:${id.userId}"
                        is TdApi.MessageSenderChat -> "chat:${id.chatId}"
                        else -> "anonymous:$index"
                    } }) { _, leader ->
                            Column(Modifier.width(leaderWidth).animateItem(), horizontalAlignment = Alignment.CenterHorizontally) {
                                face(leader.sender, leader.anonymous, true)
                                Text(if (leader.anonymous) anonymous else label(leader.sender), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    StarMark(Modifier.size(16.dp))
                                    Text(leader.stars.toString(), style = MaterialTheme.typography.labelMedium)
                                }
                            }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(show, { show = it })
                Text("Show me in Top Senders")
            }
        }
    }, confirmButton = {
        Button(modifier = Modifier.fillMaxWidth(), enabled = allowed && senderLoaded && limitLoaded, onClick = {
            val channel = sender as? TdApi.MessageSenderChat
            val type = when {
                !show -> TdApi.PaidReactionTypeAnonymous()
                channel != null -> TdApi.PaidReactionTypeChat(channel.chatId)
                else -> TdApi.PaidReactionTypeRegular()
            }
            close()
            send(amount.toLong(), type)
        }) {
            Text("Send")
            StarMark(Modifier.padding(horizontal = 6.dp).size(20.dp))
            Text(amount.toString())
        }
    })
}
