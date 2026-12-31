package com.pixelgram.desktop.ui.auth
import kotlinx.coroutines.isActive
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
internal fun Welcome(ready: Boolean, start: Boolean, ru: Boolean, content: @Composable () -> Unit) {
    var running by rememberSaveable { mutableStateOf(false) }
    var muted by rememberSaveable { mutableStateOf(false) }
    var page by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(start, ready) {
        if (start) running = true
        if (ready) {
            delay(1800)
            running = false
            page = 0
        }
    }
    val gain by animateFloatAsState(if (ready || muted) 0f else .46f, tween(if (ready) 1600 else 240))
    if (running) WelcomeMusic(gain)
    if (ready || !running && !start) {
        content()
        return
    }
    val login = if (ru) "Войти" else "Sign in"
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("pixelGram", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { muted = !muted }) {
                    Text(if (muted) (if (ru) "Включить звук" else "Unmute") else (if (ru) "Без звука" else "Mute"))
                }
                if (page < 3) TextButton(onClick = { page = 3 }) { Text(login) }
            }
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (page == 3) content()
                else Intro(page, ru, login) { page++ }
            }
        }
    }
}

@Composable
internal fun Intro(page: Int, ru: Boolean, login: String, next: () -> Unit) {
    Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        AnimatedContent(page) { index ->
            val (title, body) = when (index) {
                0 -> if (ru) "Цены без калькулятора" to "Выберите свою валюту. pixelGram покажет пересчёт прямо в переписке и поймёт даже «1к»."
                    else "Prices in your currency" to "Choose your currency and see conversions inside the chat. Even “1k” works."
                1 -> if (ru) "Музыка в цвете" to "Включите обложки TouchWiz. Даже у трека без картинки появится своя узнаваемая обложка."
                    else "Give music a face" to "Turn on TouchWiz artwork to give tracks without cover art a consistent, recognizable image."
                else -> if (ru) "Пишите без счёта" to "После 4 096 символов выберите отправку одним файлом или оставьте автоматическое разделение на сообщения."
                    else "Keep writing" to "Beyond 4,096 characters, send a single text file or let pixelGram split your draft into messages."
            }
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Artwork(index)
                Spacer(Modifier.height(32.dp))
                Text(title, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                Text(body, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(Modifier.padding(vertical = 32.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(3) { i ->
                val width by animateDpAsState(if (page == i) 32.dp else 8.dp)
                Surface(Modifier.size(width, 8.dp), CircleShape,
                    if (page == i) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest) {}
            }
        }
        Button(onClick = next, Modifier.fillMaxWidth().height(56.dp)) {
            Text(if (page == 2) login else if (ru) "Дальше" else "Continue", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun Artwork(page: Int) {
    val colors = MaterialTheme.colorScheme
    val background = when (page) { 0 -> colors.primaryContainer; 1 -> colors.tertiaryContainer; else -> colors.secondaryContainer }
    Surface(Modifier.fillMaxWidth().height(220.dp), RoundedCornerShape(42.dp), background) {
        Box(contentAlignment = Alignment.Center) {
            when (page) {
                1 -> {
                    Cover(0, -62, -14f)
                    Cover(1, 62, 14f)
                    Cover(2, 0, 0f)
                }
                else -> Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Badge(if (page == 0) "1k USD" else "4 097", colors.surface)
                    Badge(if (page == 0) "≈ 920 EUR" else "message.txt", colors.primary, Modifier.padding(start = 36.dp))
                }
            }
        }
    }
}

@Composable
private fun Cover(index: Int, x: Int, angle: Float) {
    val modifier = Modifier.offset(x.dp).rotate(angle).size(if (index == 2) 146.dp else 118.dp)
        .clip(RoundedCornerShape(26.dp))
    val bitmap = remember(index) {
        val number = listOf(1, 5, 3)[index]
        val data = checkNotNull(object {}.javaClass.getResourceAsStream("/touchwiz/music_player_thumb_0$number.png")).use { it.readBytes() }
        org.jetbrains.skia.Image.makeFromEncoded(data).use { it.toComposeImageBitmap() }
    }
    Image(bitmap, null, modifier)
}

@Composable
private fun Badge(label: String, color: Color, modifier: Modifier = Modifier) {
    Surface(modifier, RoundedCornerShape(24.dp, 24.dp, 24.dp, 6.dp), color) {
        Text(label, Modifier.padding(horizontal = 24.dp, vertical = 10.dp), style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
private fun WelcomeMusic(gain: Float) {
    val volume by rememberUpdatedState(gain)
    LaunchedEffect(Unit) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { playWelcome { volume } }
        }
    }
}

private suspend fun playWelcome(volume: () -> Float) {
    val audio = object {}.javaClass.getResourceAsStream("/fq.ogg")?.use { it.readBytes() } ?: return
    val format = javax.sound.sampled.AudioFormat(44100f, 16, 2, true, false)
    com.pixelgram.desktop.core.AudioDevices.sourceLine(format).use { line ->
        line.open(format, 17640)
        line.start()
        while (kotlinx.coroutines.currentCoroutineContext().isActive) {
            org.bytedeco.javacv.FFmpegFrameGrabber(audio.inputStream()).use { decoder ->
                decoder.sampleMode = org.bytedeco.javacv.FrameGrabber.SampleMode.SHORT
                decoder.sampleFormat = org.bytedeco.ffmpeg.global.avutil.AV_SAMPLE_FMT_S16
                decoder.audioChannels = 2
                decoder.sampleRate = 44100
                decoder.start()
                var frames = 0
                val data = java.nio.ByteBuffer.allocate(8192).order(java.nio.ByteOrder.LITTLE_ENDIAN)
                while (kotlinx.coroutines.currentCoroutineContext().isActive) {
                    val samples = decoder.grabSamples()?.samples?.firstOrNull() as? java.nio.ShortBuffer ?: break
                    frames++
                    while (samples.hasRemaining()) {
                        val gain = volume()
                        data.clear()
                        while (data.hasRemaining() && samples.hasRemaining()) data.putShort((samples.get() * gain).toInt().toShort())
                        line.write(data.array(), 0, data.position())
                    }
                }
                if (frames == 0) return
            }
        }
    }
}
