package com.pixelgram.desktop.core

import it.tdlight.jni.TdApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.jaredmdobson.concentus.OpusDecoder
import javazoom.jl.decoder.Bitstream
import javazoom.jl.decoder.Decoder
import javazoom.jl.decoder.SampleBuffer
import java.awt.EventQueue
import java.nio.ShortBuffer
import org.bytedeco.ffmpeg.global.avutil
import org.bytedeco.javacv.FFmpegFrameGrabber
import org.bytedeco.javacv.FrameGrabber
import java.io.ByteArrayOutputStream
import java.io.File
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem

object AudioPlayer {
    var current by mutableStateOf<Long?>(null)
        private set
    var playing by mutableStateOf(false)
        private set
    var loading by mutableStateOf(false)
        private set
    var position by mutableFloatStateOf(0f)
        private set
    var duration by mutableFloatStateOf(0f)
        private set
    var title by mutableStateOf("")
        private set
    var chatId by mutableStateOf(0L)
        private set
    var audio by mutableStateOf<TdApi.Audio?>(null)
        private set
    var repeat by mutableStateOf(false)
    var muted by mutableStateOf(false)
    var volume by mutableFloatStateOf(1f)
    var speed by mutableFloatStateOf(1f)
    var sampleRate by mutableStateOf(0)
        private set
    var scrubbing by mutableStateOf(0)
        private set
    @Volatile private var scrub = 0f

    var scrubRate by mutableStateOf(0)
        private set

    internal fun rateForHold(direction: Int, elapsedMs: Long): Int = when {
        direction < 0 -> if (elapsedMs >= 4000) -12 else if (elapsedMs >= 2000) -6 else -3
        direction > 0 -> if (elapsedMs >= 4000) 13 else if (elapsedMs >= 2000) 7 else 4
        else -> 0
    }

    fun scrub(direction: Int, elapsedMs: Long = 0) {
        scrubbing = direction
        scrubRate = rateForHold(direction, elapsedMs)
        scrub = scrubRate.toFloat()
    }
    var onFinished: ((Long) -> Unit)? = null
    private var path: String? = null

    @Volatile private var paused = false
    @Volatile private var seekTo: Float? = null
    @Volatile private var generation = 0

    fun toggle(key: Long, path: String, title: String, chatId: Long, audio: TdApi.Audio? = null, complete: (() -> Boolean)? = null) {
        if (key == current && !loading) {
            paused = playing
            playing = !playing
            return
        }
        play(key, path, title, chatId, audio, complete)
    }

    @Volatile private var growing: (() -> Boolean)? = null

    fun play(key: Long, path: String, title: String, chatId: Long, audio: TdApi.Audio? = null, complete: (() -> Boolean)? = null) {
        scrub(0)
        this.title = title
        this.chatId = chatId
        this.audio = audio
        growing = complete
        start(key, path, 0f)
    }

    fun pauseOrResume() {
        if (current == null || loading) return
        paused = playing
        playing = !playing
    }

    fun seekCurrent(fraction: Float) {
        val key = current ?: return
        seek(key, path ?: return, fraction)
    }

    fun stop() {
        scrub(0)
        generation++
        current = null
        playing = false
        loading = false
        position = 0f
    }

    fun nextSpeed() {
        speed = when (speed) {
            1f -> 1.5f
            1.5f -> 2f
            else -> 1f
        }
    }

    fun seek(key: Long, path: String, fraction: Float) {
        if (key == current) {
            val target = fraction.coerceIn(0f, 1f) * duration
            seekTo = target
            position = target
        } else {
            start(key, path, fraction)
        }
    }

    fun progress(key: Long): Float = if (key == current && duration > 0f) (position / duration).coerceIn(0f, 1f) else 0f

    private fun start(key: Long, path: String, fraction: Float) {
        this.path = path
        val run = ++generation
        current = key
        loading = true
        playing = true
        paused = false
        position = 0f
        seekTo = null
        Thread {
            runCatching { play(run, path, fraction) }.onFailure {
                AppLog.write("Audio playback failed", it)
                ui(run) {
                    playing = false
                    loading = false
                }
            }
        }.apply { isDaemon = true }.start()
    }

    private fun ui(run: Int, block: () -> Unit) = EventQueue.invokeLater { if (run == generation) block() }

    private fun play(run: Int, path: String, fraction: Float) {
        val unfinished = growing?.let { done -> !done() } == true
        if (unfinished || File(path).length() > StreamBytes) return stream(run, path, fraction)
        val pcm = decode(File(path))
        val frames = pcm.samples.size / pcm.channels
        val total = frames.toFloat() / pcm.rate
        ui(run) {
            duration = total
            loading = false
            sampleRate = pcm.rate
        }
        val format = AudioFormat(pcm.rate.toFloat(), 16, pcm.channels, true, false)
        val frameBytes = 2 * pcm.channels
        val line = runCatching {
            AudioDevices.sourceLine(format).apply {
                open(format, pcm.rate / 5 * frameBytes)
                start()
            }
        }.onFailure { AppLog.write("No audio output, playing silently", it) }.getOrNull()
        val sink = line?.let { Sink.Device(it) } ?: Sink.Silent(pcm.rate * frameBytes)
        var index = (fraction * frames).toInt()
        val chunk = pcm.rate / 25
        var bytes = ByteArray(chunk * frameBytes)
        val stretch = TimeStretch(pcm.channels, pcm.rate)
        var level = 0f
        var fadedFrames = 0
        val fadeOutStep = 1f / (pcm.rate * FadeOutMs / 1000f)
        val fadeInStep = 1f / (pcm.rate * FadeInMs / 1000f)
        try {
            while (run == generation) {
                seekTo?.let {
                    index = (it * pcm.rate).toInt().coerceIn(0, frames)
                    seekTo = null
                    stretch.reset()
                    sink.flush()
                }
                val holding = scrub != 0f
                if (paused && !holding && level <= 0f) {
                    if (fadedFrames > 0) {
                        index = (index - fadedFrames).coerceAtLeast(0)
                        fadedFrames = 0
                    }
                    Thread.sleep(25)
                    continue
                }
                val target = if (paused && !holding) 0f else 1f
                val levelStep = if (paused && !holding) fadeOutStep else fadeInStep
                if (index >= frames) {
                    if (repeat) {
                        index = 0
                        continue
                    }
                    sink.drain()
                    val finished = current
                    ui(run) {
                        playing = false
                        position = 0f
                        current = null
                        finished?.let { onFinished?.invoke(it) }
                    }
                    break
                }
                val back = scrub < 0f
                val step = if (scrub > 0f) scrub else speed
                val gain = if (muted) 0f else perceivedGain(volume)
                if (back) {
                    stretch.reset()
                    val count = minOf(chunk, index)
                    if (count <= 0) {
                        Thread.sleep(25)
                        continue
                    }
                    var o = 0
                    level = toward(level, target, levelStep * count)
                    for (frame in index - 1 downTo index - count) {
                        for (c in 0 until pcm.channels) {
                            val sample = (pcm.samples[frame * pcm.channels + c] * gain * level).toInt()
                            bytes[o++] = sample.toByte()
                            bytes[o++] = (sample shr 8).toByte()
                        }
                    }
                    sink.write(bytes, o)
                    index = (index - (count * -scrub).toInt()).coerceAtLeast(0)
                } else if (step == 1f) {
                    stretch.reset()
                    val count = minOf(chunk, frames - index)
                    var o = 0
                    for (frame in index until index + count) {
                        level = toward(level, target, levelStep)
                        for (c in 0 until pcm.channels) {
                            val sample = (pcm.samples[frame * pcm.channels + c] * gain * level).toInt()
                            bytes[o++] = sample.toByte()
                            bytes[o++] = (sample shr 8).toByte()
                        }
                    }
                    sink.write(bytes, o)
                    if (paused && !holding) fadedFrames += count
                    index += count
                } else {
                    val need = minOf((chunk * step).toInt(), frames - index)
                    val out = stretch.process(pcm.samples.copyOfRange(index * pcm.channels, (index + need) * pcm.channels), need, step)
                    level = toward(level, target, levelStep * need)
                    bytes = pack(out, gain * level, bytes)
                    if (paused && !holding) fadedFrames += need
                    sink.write(bytes, out.size * 2)
                    index += need
                }
                val queued = sink.queued() / frameBytes
                val now = (if (back) index.toFloat() else (index - queued * step)).coerceAtLeast(0f) / pcm.rate
                ui(run) { position = now }
            }
        } finally {
            sink.close()
        }
    }

    private fun stream(run: Int, path: String, fraction: Float) {
        val done = growing
        val grabber = FFmpegFrameGrabber(path).apply {
            sampleMode = FrameGrabber.SampleMode.SHORT
            sampleFormat = avutil.AV_SAMPLE_FMT_S16
        }
        var waited = 0L
        while (true) {
            val opened = runCatching { grabber.start() }
            if (opened.isSuccess && grabber.audioChannels > 0) break
            runCatching { grabber.stop() }
            val growingNow = done != null && !done()
            if ((!growingNow && waited > 0) || waited >= OpenWaitMs || run != generation) opened.getOrThrow()
            Thread.sleep(GrowWaitMs)
            waited += GrowWaitMs
        }
        val channels = grabber.audioChannels.coerceAtLeast(1)
        val rate = grabber.sampleRate.coerceAtLeast(1)
        val known = audio?.duration?.toFloat()?.takeIf { it > 0f }
        val total = if (done != null && !done() && known != null) known else (grabber.lengthInTime / MicrosPerSecond).takeIf { it > 0f } ?: (known ?: 0f)
        ui(run) {
            duration = total
            loading = false
            sampleRate = rate
        }
        if (fraction > 0f) grabber.setTimestamp((fraction * total * MicrosPerSecond).toLong())
        val format = AudioFormat(rate.toFloat(), 16, channels, true, false)
        val frameBytes = 2 * channels
        val line = runCatching {
            AudioDevices.sourceLine(format).apply {
                open(format, rate / 5 * frameBytes)
                start()
            }
        }.onFailure { AppLog.write("No audio output, playing silently", it) }.getOrNull()
        val sink = line?.let { Sink.Device(it) } ?: Sink.Silent(rate * frameBytes)
        var bytes = ByteArray(0)
        val stretch = TimeStretch(channels, rate)
        var stalled = 0
        var heard = false
        var reopens = 0
        try {
            while (run == generation) {
                seekTo?.let {
                    grabber.setTimestamp((it * MicrosPerSecond).toLong())
                    seekTo = null
                    stretch.reset()
                    sink.flush()
                }
                if (paused && scrub == 0f) {
                    Thread.sleep(25)
                    continue
                }
                if (scrub < 0f) {
                    val at = (position - RewindStep * -scrub).coerceAtLeast(0f)
                    grabber.setTimestamp((at * MicrosPerSecond).toLong())
                    stretch.reset()
                    val piece = grabber.grabSamples()?.let { interleaved(it) }
                    if (piece != null) {
                        val count = minOf(piece.size / channels, (rate * RewindStep).toInt())
                        val reversed = ShortArray(count * channels)
                        for (f in 0 until count) for (c in 0 until channels) reversed[f * channels + c] = piece[(count - 1 - f) * channels + c]
                        bytes = pack(reversed, if (muted) 0f else perceivedGain(volume), bytes)
                        sink.write(bytes, reversed.size * 2)
                    } else {
                        Thread.sleep(25)
                    }
                    ui(run) { position = at }
                    continue
                }
                val frame = grabber.grabSamples()
                if (frame != null) {
                    stalled = 0
                    heard = true
                }
                val expected = known ?: total
                if (frame == null && (done == null || done()) && reopens < MaxReopens && (!heard || (expected > 0f && position < expected - EndSlackSeconds))) {
                    reopens++
                    grabber.restart()
                    grabber.setTimestamp((position * MicrosPerSecond).toLong())
                    continue
                }
                if (frame == null && done != null && !done()) {
                    val nearEnd = known != null && position >= known - EndSlackSeconds
                    stalled++
                    if (!nearEnd && stalled * GrowWaitMs < StallLimitMs) {
                        Thread.sleep(GrowWaitMs)
                        grabber.restart()
                        grabber.setTimestamp((position * MicrosPerSecond).toLong())
                        continue
                    }
                }
                if (frame == null) {
                    if (repeat) {
                        grabber.setTimestamp(0)
                        continue
                    }
                    sink.drain()
                    val finished = current
                    ui(run) {
                        playing = false
                        position = 0f
                        current = null
                        finished?.let { onFinished?.invoke(it) }
                    }
                    break
                }
                val samples = interleaved(frame) ?: continue
                val count = samples.size / channels
                val step = if (scrub > 0f) scrub else speed
                val gain = if (muted) 0f else perceivedGain(volume)
                val out = if (step == 1f) {
                    stretch.reset()
                    samples
                } else {
                    stretch.process(samples, count, step)
                }
                bytes = pack(out, gain, bytes)
                sink.write(bytes, out.size * 2)
                val queued = sink.queued() / frameBytes
                val now = (frame.timestamp / MicrosPerSecond + count.toFloat() / rate - queued * step / rate).coerceAtLeast(0f)
                ui(run) { position = now }
            }
        } finally {
            sink.close()
            runCatching { grabber.stop() }
            runCatching { grabber.release() }
        }
    }

    private fun pack(samples: ShortArray, gain: Float, buffer: ByteArray): ByteArray {
        val bytes = if (buffer.size < samples.size * 2) ByteArray(samples.size * 2) else buffer
        var o = 0
        for (value in samples) {
            val sample = (value * gain).toInt()
            bytes[o++] = sample.toByte()
            bytes[o++] = (sample shr 8).toByte()
        }
        return bytes
    }

    private fun interleaved(frame: org.bytedeco.javacv.Frame): ShortArray? {
        val planes = frame.samples ?: return null
        val first = planes.firstOrNull() as? ShortBuffer ?: return null
        if (planes.size == 1) {
            val chunk = ShortArray(first.remaining())
            first.duplicate().get(chunk)
            return chunk
        }
        val count = first.remaining()
        val chunk = ShortArray(count * planes.size)
        planes.forEachIndexed { c, plane ->
            val buffer = (plane as ShortBuffer).duplicate()
            for (i in 0 until count) chunk[i * planes.size + c] = buffer.get()
        }
        return chunk
    }

    private sealed interface Sink {
        fun write(bytes: ByteArray, length: Int)
        fun queued(): Int
        fun flush()
        fun drain()
        fun close()

        class Device(private val line: javax.sound.sampled.SourceDataLine) : Sink {
            override fun write(bytes: ByteArray, length: Int) {
                line.write(bytes, 0, length)
            }
            override fun queued() = line.bufferSize - line.available()
            override fun flush() = line.flush()
            override fun drain() = line.drain()
            override fun close() {
                line.stop()
                line.close()
            }
        }

        class Silent(private val bytesPerSecond: Int) : Sink {
            override fun write(bytes: ByteArray, length: Int) = Thread.sleep(length * 1000L / bytesPerSecond)
            override fun queued() = 0
            override fun flush() = Unit
            override fun drain() = Unit
            override fun close() = Unit
        }
    }

    private class Pcm(val samples: ShortArray, val rate: Int, val channels: Int)

    private class Samples {
        var data = ShortArray(1 shl 16)
        var size = 0
        fun add(source: ShortArray, count: Int) {
            if (size + count > data.size) data = data.copyOf(maxOf(data.size * 2, size + count))
            System.arraycopy(source, 0, data, size, count)
            size += count
        }
    }

    private fun decode(file: File): Pcm {
        val bytes = file.readBytes()
        return when {
            bytes.size > 4 && String(bytes, 0, 4, Charsets.US_ASCII) == "OggS" -> runCatching { decodeOpus(bytes) }.getOrElse { decodeFfmpeg(file) }
            isMp3(bytes) -> decodeMp3(file).takeIf { it.samples.isNotEmpty() } ?: decodeFfmpeg(file)
            else -> decodeFfmpeg(file)
        }
    }

    private fun isMp3(bytes: ByteArray): Boolean = bytes.size > 3 && (
        String(bytes, 0, 3, Charsets.US_ASCII) == "ID3" ||
            ((bytes[0].toInt() and 0xFF) == 0xFF && (bytes[1].toInt() and 0xE0) == 0xE0)
        )

    private fun decodeFfmpeg(file: File): Pcm {
        val grabber = FFmpegFrameGrabber(file).apply {
            sampleMode = FrameGrabber.SampleMode.SHORT
            sampleFormat = avutil.AV_SAMPLE_FMT_S16
        }
        val samples = Samples()
        try {
            grabber.start()
            val channels = grabber.audioChannels.coerceAtLeast(1)
            while (true) {
                val frame = grabber.grabSamples() ?: break
                val planes = frame.samples ?: continue
                val first = planes.firstOrNull() as? ShortBuffer ?: continue
                if (planes.size == 1) {
                    val chunk = ShortArray(first.remaining())
                    first.duplicate().get(chunk)
                    samples.add(chunk, chunk.size)
                } else {
                    val count = first.remaining()
                    val chunk = ShortArray(count * planes.size)
                    planes.forEachIndexed { c, plane ->
                        val buffer = (plane as ShortBuffer).duplicate()
                        for (i in 0 until count) chunk[i * planes.size + c] = buffer.get()
                    }
                    samples.add(chunk, chunk.size)
                }
            }
            return Pcm(samples.data.copyOf(samples.size), grabber.sampleRate, channels)
        } finally {
            runCatching { grabber.stop() }
            runCatching { grabber.release() }
        }
    }

    private fun decodeOpus(bytes: ByteArray): Pcm {
        val packets = ArrayList<ByteArray>()
        val packet = ByteArrayOutputStream()
        var page = 0
        while (page + 27 <= bytes.size && bytes[page] == 'O'.code.toByte() && bytes[page + 1] == 'g'.code.toByte()) {
            val segments = bytes[page + 26].toInt() and 0xFF
            var data = page + 27 + segments
            for (i in 0 until segments) {
                val length = bytes[page + 27 + i].toInt() and 0xFF
                packet.write(bytes, data, length)
                data += length
                if (length < 255) {
                    packets += packet.toByteArray()
                    packet.reset()
                }
            }
            page = data
        }
        val head = packets.first()
        val channels = (head[9].toInt() and 0xFF).coerceIn(1, 2)
        val preSkip = (head[10].toInt() and 0xFF) or ((head[11].toInt() and 0xFF) shl 8)
        val decoder = OpusDecoder(OpusRate, channels)
        val out = ShortArray(MaxOpusFrame * channels)
        val samples = Samples()
        for (data in packets.drop(2)) {
            if (data.isEmpty()) continue
            val frames = decoder.decode(data, 0, data.size, out, 0, MaxOpusFrame, false)
            samples.add(out, frames * channels)
        }
        val skip = (preSkip * channels).coerceAtMost(samples.size)
        return Pcm(samples.data.copyOfRange(skip, samples.size), OpusRate, channels)
    }

    private fun decodeMp3(file: File): Pcm {
        val samples = Samples()
        var rate = 44_100
        var channels = 2
        file.inputStream().buffered().use { input ->
            val stream = Bitstream(input)
            val decoder = Decoder()
            while (true) {
                val header = stream.readFrame() ?: break
                val buffer = decoder.decodeFrame(header, stream) as SampleBuffer
                rate = decoder.outputFrequency
                channels = decoder.outputChannels
                samples.add(buffer.buffer, buffer.bufferLength)
                stream.closeFrame()
            }
        }
        return Pcm(samples.data.copyOf(samples.size), rate, channels)
    }

    private const val OpusRate = 48_000
    private const val StreamBytes = 512L * 1024
    private const val MicrosPerSecond = 1_000_000f
    private const val MaxOpusFrame = 5_760
}

private const val RewindStep = 0.08f
private const val GrowWaitMs = 250L

private fun toward(value: Float, target: Float, step: Float): Float =
    if (value < target) minOf(target, value + step) else maxOf(target, value - step)

private const val FadeOutMs = 180
private const val FadeInMs = 120
private const val EndSlackSeconds = 1.5f
private const val StallLimitMs = 8_000L
private const val OpenWaitMs = 20_000L
private const val MaxReopens = 3

fun perceivedGain(level: Float): Float {
    val v = level.coerceIn(0f, 1f)
    return v * v * v
}
