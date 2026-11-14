package app.kyoku.viewer

import android.content.Context
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import java.io.IOException

class VideoPlayback(private val context: Context, private val url: String) : TextureView.SurfaceTextureListener {
    var isRendering by mutableStateOf(false)
        private set

    var isActive = false
        set(value) {
            if (field == value) return
            field = value
            sync()
        }

    var isMuted = true
        set(value) {
            field = value
            player?.setVolume(volume, volume)
        }

    private var surface: Surface? = null
    private var player: MediaPlayer? = null

    private val volume: Float
        get() = if (isMuted) 0f else 1f

    override fun onSurfaceTextureAvailable(texture: SurfaceTexture, width: Int, height: Int) {
        surface = Surface(texture)
        sync()
    }

    override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
        release()
        surface?.release()
        surface = null
        return true
    }

    override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, width: Int, height: Int) = Unit

    override fun onSurfaceTextureUpdated(texture: SurfaceTexture) = Unit

    private fun sync() {
        val target = surface
        if (isActive && target != null) {
            if (player == null) player = createPlayer(target)
        } else {
            release()
        }
    }

    private fun createPlayer(target: Surface): MediaPlayer? {
        val mediaPlayer = MediaPlayer()
        return try {
            mediaPlayer.apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                        .build(),
                )
                setSurface(target)
                setDataSource(context, url.toUri(), MediaHeaders)
                isLooping = true
                setVolume(volume, volume)
                setOnPreparedListener { it.start() }
                setOnInfoListener { _, what, _ ->
                    val firstFrame = what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START
                    if (firstFrame) isRendering = true
                    firstFrame
                }
                setOnErrorListener { _, _, _ ->
                    release()
                    true
                }
                prepareAsync()
            }
        } catch (error: IOException) {
            mediaPlayer.release()
            null
        }
    }

    private fun release() {
        player?.release()
        player = null
        isRendering = false
    }
}
