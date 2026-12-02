package app.kyoku.viewer

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import com.bumptech.glide.gifdecoder.GifDecoder
import com.bumptech.glide.gifdecoder.GifHeaderParser
import com.bumptech.glide.gifdecoder.StandardGifDecoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import java.nio.ByteBuffer

private const val MIN_FRAME_DELAY_MILLIS = 20
private const val DEFAULT_FRAME_DELAY_MILLIS = 100
private const val SHOWN_FRAMES_KEPT = 2

@OptIn(ExperimentalCoroutinesApi::class)
private val GifThread = Dispatchers.Default.limitedParallelism(1)

private sealed interface GifCommand {
    data object Wake : GifCommand
    data class Seek(val fraction: Float) : GifCommand
}

@Stable
class GifPlayback {
    var frame by mutableStateOf<ImageBitmap?>(null)
        private set

    var isPaused by mutableStateOf(false)
        private set

    var positionMillis by mutableLongStateOf(0)
        private set

    var durationMillis by mutableLongStateOf(0)
        private set

    @Volatile
    var isActive = false
        set(value) {
            if (field == value) return
            field = value
            commands.trySend(GifCommand.Wake)
        }

    private val commands = Channel<GifCommand>(Channel.UNLIMITED)

    fun togglePause() {
        isPaused = !isPaused
        commands.trySend(GifCommand.Wake)
    }

    fun seekTo(fraction: Float) {
        commands.trySend(GifCommand.Seek(fraction.coerceIn(0f, 1f)))
    }

    suspend fun play(bytes: ByteArray, targetWidth: Int, targetHeight: Int): Unit = withContext(GifThread) {
        val header = GifHeaderParser().setData(bytes).parseHeader()
        if (header.status != GifDecoder.STATUS_OK || header.numFrames <= 0) throw IOException("Unreadable GIF")
        val pool = FramePool()
        val decoder = StandardGifDecoder(pool)
        decoder.setData(header, ByteBuffer.wrap(bytes), sampleSizeFor(header.width, header.height, targetWidth, targetHeight))
        val starts = LongArray(decoder.frameCount)
        var total = 0L
        for (index in starts.indices) {
            starts[index] = total
            total += frameDelay(decoder.getDelay(index))
        }
        durationMillis = total
        val shown = ArrayDeque<Bitmap>()

        fun show(bitmap: Bitmap?) {
            if (bitmap == null) return
            frame = bitmap.asImageBitmap()
            positionMillis = starts[decoder.currentFrameIndex]
            shown.addLast(bitmap)
            if (shown.size > SHOWN_FRAMES_KEPT) pool.release(shown.removeFirst())
        }

        fun decodeNext() {
            decoder.advance()
            show(decoder.nextFrame)
        }

        fun seek(fraction: Float) {
            val target = starts.indexOfLast { it <= fraction * total }.coerceAtLeast(0)
            if (target == decoder.currentFrameIndex) return
            if (target < decoder.currentFrameIndex) decoder.resetFrameIndex()
            while (decoder.currentFrameIndex < target - 1) {
                decoder.advance()
                decoder.nextFrame?.let(pool::release)
            }
            decodeNext()
        }

        try {
            decodeNext()
            var shownAt = SystemClock.uptimeMillis()
            while (true) {
                val canAdvance = isActive && !isPaused && decoder.frameCount > 1
                val wait = if (canAdvance) {
                    (frameDelay(decoder.nextDelay) - (SystemClock.uptimeMillis() - shownAt)).coerceAtLeast(0)
                } else {
                    Long.MAX_VALUE
                }
                when (val command = withTimeoutOrNull(wait) { commands.receive() }) {
                    null -> {
                        decodeNext()
                        shownAt = SystemClock.uptimeMillis()
                    }
                    is GifCommand.Seek -> {
                        var latest = command
                        while (true) latest = commands.tryReceive().getOrNull() as? GifCommand.Seek ?: break
                        seek(latest.fraction)
                        shownAt = SystemClock.uptimeMillis()
                    }
                    GifCommand.Wake -> Unit
                }
            }
        } finally {
            frame = null
            positionMillis = 0
            decoder.clear()
            pool.clear()
        }
    }
}

private fun frameDelay(delay: Int): Long = (if (delay < MIN_FRAME_DELAY_MILLIS) DEFAULT_FRAME_DELAY_MILLIS else delay).toLong()

private fun sampleSizeFor(width: Int, height: Int, targetWidth: Int, targetHeight: Int): Int {
    var sample = 1
    while (width / (sample * 2) >= targetWidth && height / (sample * 2) >= targetHeight) sample *= 2
    return sample
}

private class FramePool : GifDecoder.BitmapProvider {
    private val bitmaps = ArrayDeque<Bitmap>()

    override fun obtain(width: Int, height: Int, config: Bitmap.Config): Bitmap {
        val index = bitmaps.indexOfFirst { it.width == width && it.height == height && it.config == config }
        return if (index >= 0) bitmaps.removeAt(index) else createBitmap(width, height, config)
    }

    override fun release(bitmap: Bitmap) {
        bitmaps.addLast(bitmap)
    }

    override fun obtainByteArray(size: Int): ByteArray = ByteArray(size)

    override fun release(bytes: ByteArray) = Unit

    override fun obtainIntArray(size: Int): IntArray = IntArray(size)

    override fun release(array: IntArray) = Unit

    fun clear() {
        bitmaps.forEach(Bitmap::recycle)
        bitmaps.clear()
    }
}
