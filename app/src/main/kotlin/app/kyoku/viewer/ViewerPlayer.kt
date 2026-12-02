package app.kyoku.viewer

import android.content.Context
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.preload.DefaultPreloadManager
import androidx.media3.exoplayer.source.preload.DefaultPreloadManager.PreloadStatus
import app.kyoku.booru.Post
import kotlin.math.abs

private const val PRELOAD_RADIUS = 2
private const val PRELOAD_MILLIS = 3_000L
private const val MIN_BUFFER_MILLIS = 15_000
private const val MAX_BUFFER_MILLIS = 50_000
private const val START_BUFFER_MILLIS = 500
private const val REBUFFER_MILLIS = 1_500

@OptIn(UnstableApi::class)
@Stable
class ViewerPlayer(context: Context, videoData: DataSource.Factory) {
    @Volatile
    private var currentIndex = 0

    private val preloadBuilder = DefaultPreloadManager.Builder(context, ::targetStatus)
        .setDataSourceFactory(videoData)
        .setRenderersFactory(DefaultRenderersFactory(context).setEnableDecoderFallback(true))
        .setLoadControl(
            DefaultLoadControl.Builder()
                .setBufferDurationsMs(MIN_BUFFER_MILLIS, MAX_BUFFER_MILLIS, START_BUFFER_MILLIS, REBUFFER_MILLIS)
                .build(),
        )
    private val preloads = preloadBuilder.build()
    private val items = HashMap<Long, MediaItem>()

    val player: ExoPlayer = preloadBuilder.buildExoPlayer()

    var postId by mutableStateOf<Long?>(null)
        private set

    var isBuffering by mutableStateOf(false)
        private set

    var hasError by mutableStateOf(false)
        private set

    var isPaused by mutableStateOf(false)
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
            applyVolume()
        }

    init {
        player.repeatMode = Player.REPEAT_MODE_ONE
        player.setHandleAudioBecomingNoisy(true)
        applyVolume()
        player.addListener(
            object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    isBuffering = playbackState == Player.STATE_BUFFERING
                }

                override fun onPlayerError(error: PlaybackException) {
                    hasError = true
                    isBuffering = false
                }

                override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                    if (!playWhenReady && reason != Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST) isPaused = true
                }
            },
        )
    }

    fun focus(posts: List<Post>, index: Int, autoplay: Boolean) {
        currentIndex = index
        val post = posts.getOrNull(index)?.takeIf { it.isPlayableVideo }
        if (post?.id != postId) show(post, autoplay)
        preloadAround(posts, index)
    }

    fun togglePause() {
        isPaused = !isPaused
        sync()
    }

    fun retry() {
        hasError = false
        player.prepare()
        sync()
    }

    fun seekBy(deltaMillis: Long) {
        val duration = player.duration
        if (duration == C.TIME_UNSET) return
        player.seekTo((player.currentPosition + deltaMillis).coerceIn(0, duration))
    }

    fun startScrub() {
        player.setScrubbingModeEnabled(true)
    }

    fun scrubTo(fraction: Float) {
        val duration = player.duration
        if (duration != C.TIME_UNSET) player.seekTo((duration * fraction).toLong())
    }

    fun endScrub() {
        player.setScrubbingModeEnabled(false)
    }

    fun release() {
        preloads.release()
        player.release()
    }

    private fun show(post: Post?, autoplay: Boolean) {
        postId = post?.id
        hasError = false
        isPaused = !autoplay
        if (post == null) {
            player.stop()
            player.clearMediaItems()
            return
        }
        val item = items[post.id]
        val preloaded = item?.let(preloads::getMediaSource)
        if (preloaded != null) player.setMediaSource(preloaded) else player.setMediaItem(item ?: mediaItemOf(post))
        player.prepare()
        sync()
    }

    private fun preloadAround(posts: List<Post>, index: Int) {
        val nearby = (index - PRELOAD_RADIUS..index + PRELOAD_RADIUS).mapNotNull { position ->
            posts.getOrNull(position)?.takeIf { it.isPlayableVideo }?.let { position to it }
        }
        val wanted = nearby.mapTo(HashSet()) { (_, post) -> post.id }
        (items.keys - wanted).forEach { id -> items.remove(id)?.let { preloads.remove(it) } }
        nearby.forEach { (position, post) ->
            if (post.id !in items) {
                val item = mediaItemOf(post)
                items[post.id] = item
                preloads.add(item, position)
            }
        }
        preloads.setCurrentPlayingIndex(index)
        preloads.invalidate()
    }

    private fun targetStatus(rank: Int): PreloadStatus = when (abs(rank - currentIndex)) {
        1 -> PreloadStatus.specifiedRangeLoaded(PRELOAD_MILLIS)
        2 -> PreloadStatus.PRELOAD_STATUS_SOURCE_PREPARED
        else -> PreloadStatus.PRELOAD_STATUS_NOT_PRELOADED
    }

    private fun sync() {
        player.playWhenReady = isActive && !isPaused && !hasError
    }

    private fun applyVolume() {
        player.volume = if (isMuted) 0f else 1f
        player.setAudioAttributes(MovieAudio, !isMuted)
    }

    private fun mediaItemOf(post: Post): MediaItem =
        MediaItem.Builder().setMediaId(post.id.toString()).setUri(post.originalUrl).build()
}

private val MovieAudio: AudioAttributes = AudioAttributes.Builder()
    .setUsage(C.USAGE_MEDIA)
    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
    .build()

@Composable
fun rememberViewerPlayer(): ViewerPlayer {
    val context = LocalContext.current.applicationContext
    val sources = LocalMediaSources.current
    val playback = remember(context, sources) { ViewerPlayer(context, sources.videoData) }
    DisposableEffect(playback) {
        onDispose { playback.release() }
    }
    return playback
}
