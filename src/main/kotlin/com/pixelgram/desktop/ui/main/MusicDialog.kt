package com.pixelgram.desktop.ui.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pixelgram.desktop.telegram.Telegram
import com.pixelgram.desktop.telegram.UiMessage
import com.pixelgram.desktop.telegram.demoProfileAudios
import com.pixelgram.desktop.ui.OnEscape
import com.pixelgram.desktop.ui.components.MarqueeText
import com.pixelgram.desktop.ui.components.Text
import com.pixelgram.desktop.ui.components.expressive.Button
import com.pixelgram.desktop.ui.components.expressive.OutlinedButton
import com.pixelgram.desktop.ui.icons.Icons
import com.pixelgram.desktop.ui.icons.outlined.Folder
import com.pixelgram.desktop.ui.icons.outlined.Search
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openFilePicker
import it.tdlight.jni.TdApi
import kotlinx.coroutines.*
import org.bytedeco.javacv.FFmpegFrameGrabber
import java.io.File
import kotlin.coroutines.resume

private suspend fun Telegram.musicPage(request: TdApi.Function<*>): TdApi.Object =
    suspendCancellableCoroutine { continuation -> send(request) { continuation.resume(it) } }

internal fun musicSearch(query: String, cursor: String) = TdApi.SearchMessages().apply {
    this.query = query.trim()
    offset = cursor
    limit = 50
    filter = TdApi.SearchMessagesFilterAudio()
}

internal fun chatTracks(messages: Array<TdApi.Message>, allowed: (Long) -> Boolean) =
    messages.mapNotNull { message ->
        if (message.canBeSaved && allowed(message.chatId) && message.sendingState == null && message.selfDestructType == null)
            (message.content as? TdApi.MessageAudio)?.audio else null
    }

private fun readSong(file: File): TdApi.InputAudio {
    val reader = FFmpegFrameGrabber(file)
    try {
        reader.start()
        require(reader.audioChannels > 0)
        return TdApi.InputAudio().apply {
            audio = TdApi.InputFileLocal(file.absolutePath)
            duration = (reader.lengthInTime / 1_000_000L).toInt()
            title = reader.getMetadata("title").orEmpty().ifBlank { file.nameWithoutExtension }
            performer = reader.getMetadata("artist").orEmpty()
        }
    } finally { reader.release() }
}

@Composable
internal fun MusicDialog(telegram: Telegram, chatId: Long, reply: UiMessage?, onDismiss: () -> Unit, onSent: () -> Unit) {
    val demo = System.getProperty("pixelgram.demo") == "true"
    val scope = rememberCoroutineScope()
    val user = telegram.me?.id
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var profile by remember(user) { mutableStateOf(emptyList<TdApi.Audio>()) }
    var loadingProfile by remember(user) { mutableStateOf(true) }
    var profileRetry by remember { mutableIntStateOf(0) }
    var profileError by remember { mutableStateOf(false) }
    LaunchedEffect(user, profileRetry) {
        if (user == null) return@LaunchedEffect
        loadingProfile = true
        profileError = false
        if (demo) profile = telegram.demoProfileAudios(user)
        else {
            var offset = 0
            val tracks = mutableListOf<TdApi.Audio>()
            do {
                val page = telegram.musicPage(TdApi.GetUserProfileAudios(user, offset, 100)) as? TdApi.Audios
                if (page == null) { profileError = true; break }
                if (page.audios.isEmpty()) break
                tracks.addAll(page.audios)
                profile = tracks.toList()
                offset += page.audios.size
            } while (offset < page.totalCount)
        }
        loadingProfile = false
    }
    val term = query.trim()
    val saved = remember(profile, term) { profile.filter { AudioQueue.trackTitle(it).contains(term, true) || it.fileName.contains(term, true) } }
    var chats by remember(term, user) { mutableStateOf(emptyList<TdApi.Audio>()) }
    var cursor by remember(term, user) { mutableStateOf("") }
    var next by remember(term, user) { mutableStateOf("") }
    var retry by remember(term) { mutableIntStateOf(0) }
    var loading by remember(term) { mutableStateOf(true) }
    var failed by remember(term) { mutableStateOf(false) }
    val list = rememberLazyListState()
    LaunchedEffect(term) { list.scrollToItem(0) }
    LaunchedEffect(term, user, cursor, retry) {
        loading = true
        failed = false
        if (demo) {
            chats = telegram.chats.keys.filter { it !in telegram.hiddenChats }.flatMap { id ->
                telegram.messages(id).mapNotNull { (it.content as? TdApi.MessageAudio)?.audio }
            }.filter { AudioQueue.trackTitle(it).contains(term, true) }
        } else {
            if (term.isNotBlank() && cursor.isEmpty()) delay(300)
            val page = telegram.musicPage(musicSearch(term, cursor)) as? TdApi.FoundMessages
            if (page == null) failed = true else {
                val added = chatTracks(page.messages) { id -> id !in telegram.hiddenChats && telegram.chats[id]?.protectedContent != true }
                chats = (chats + added).distinctBy { it.audio.id }
                next = page.nextOffset.orEmpty().takeUnless { it == cursor }.orEmpty()
            }
        }
        loading = false
    }
    var file by remember(term, user) { mutableStateOf<TdApi.InputAudio?>(null) }
    var fileError by remember { mutableStateOf(false) }
    var picking by remember { mutableStateOf(false) }
    var selected by remember(term, user) { mutableStateOf<TdApi.Audio?>(null) }
    val select: (TdApi.Audio) -> Unit = { file = null; selected = it }
    OnEscape(overlay = true) { onDismiss(); true }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Music") },
        text = {
            Column(Modifier.width(420.dp)) {
                OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true,
                    leadingIcon = { Icon(Icons.Outlined.Search, null) }, placeholder = { Text("Search") })
                LazyColumn(state = list, modifier = Modifier.heightIn(max = 495.dp)) {
                    item {
                        TextButton(enabled = !picking, onClick = {
                            scope.launch {
                                picking = true
                                fileError = false
                                try {
                                    val source = FileKit.openFilePicker(type = FileKitType.File(listOf("mp3", "m4a", "aac", "flac", "wav", "ogg", "opus", "aiff", "alac", "wma")))?.file ?: return@launch
                                    val input = withContext(Dispatchers.IO) { readSong(source) }
                                    selected = null
                                    file = input
                                } catch (e: Exception) {
                                    if (e is CancellationException) throw e
                                    fileError = true
                                } finally { picking = false }
                            }
                        }) {
                            Icon(Icons.Outlined.Folder, null)
                            Spacer(Modifier.width(10.dp))
                            Text("Choose from files")
                        }
                        if (fileError) Text("Could not open this audio file", color = MaterialTheme.colorScheme.error)
                        file?.let { MarqueeText(it.title, color = MaterialTheme.colorScheme.primary) }
                        MusicSection("Profile music")
                    }
                    items(if (expanded || term.isNotBlank()) saved else saved.take(10)) { MusicItem(telegram, it, it === selected, select) }
                    item {
                        if (loadingProfile) LinearProgressIndicator(Modifier.fillMaxWidth())
                        else if (profileError) TextButton({ profileRetry++ }) { Text("Try again") }
                        else if (saved.isEmpty()) Text("No tracks found")
                        if (!expanded && term.isBlank() && saved.size > 10) TextButton({ expanded = true }) { Text("Show all") }
                        MusicSection("Your chats")
                    }
                    items(chats) { MusicItem(telegram, it, it === selected, select) }
                    item {
                        when {
                            loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
                            failed -> TextButton({ retry++ }) { Text("Try again") }
                            next.isNotEmpty() -> TextButton({ cursor = next }) { Text("Show more") }
                            chats.isEmpty() -> Text("No tracks found")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(enabled = !picking && (selected != null || file != null), onClick = {
                file?.let { telegram.sendAudio(chatId, it, reply) } ?: selected?.let { telegram.sendAudio(chatId, it, reply) }
                onSent()
            }) { Text("Send") }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun MusicSection(title: String) {
    Text(title, modifier = Modifier.padding(vertical = 10.dp), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun MusicItem(telegram: Telegram, audio: TdApi.Audio, selected: Boolean, select: (TdApi.Audio) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { select(audio) }.padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        val cover = audio.albumCoverThumbnail?.file ?: audio.externalAlbumCovers?.minByOrNull { it.width }?.file
        LaunchedEffect(cover?.id) { if (cover != null && !telegram.isDownloaded(cover)) telegram.download(cover) }
        PlayButton(audio.audio.id.toLong(), 0L, AudioQueue.trackTitle(audio), audio.audio, telegram, audio, cover?.takeIf { telegram.isDownloaded(it) })
        Column(Modifier.weight(1f)) {
            MarqueeText(audio.title.ifBlank { audio.fileName }, style = MaterialTheme.typography.bodyLarge)
            MarqueeText(listOf(audio.performer, formatDuration(audio.duration)).filter { it.isNotBlank() }.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        RadioButton(selected, onClick = null)
    }
}
