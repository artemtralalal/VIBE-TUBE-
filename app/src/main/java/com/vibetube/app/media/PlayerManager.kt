package com.vibetube.app.media

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class NowPlayingType { NONE, VIDEO, MUSIC }

data class NowPlaying(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val coverUri: String? = null,
    val mediaUri: String = "",
    val type: NowPlayingType = NowPlayingType.NONE
)

class PlayerManager(private val context: Context) {
    val player: ExoPlayer = ExoPlayer.Builder(context).build()
    private var controller: MediaController? = null

    private val _nowPlaying = MutableStateFlow(NowPlaying())
    val nowPlaying = _nowPlaying.asStateFlow()
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()
    private val _position = MutableStateFlow(0L)
    val position = _position.asStateFlow()
    private val _duration = MutableStateFlow(0L)
    val duration = _duration.asStateFlow()

    init {
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) { _isPlaying.value = isPlaying }
            override fun onPlaybackStateChanged(playbackState: Int) { _duration.value = player.duration.coerceAtLeast(0L) }
            override fun onEvents(player: Player, events: Player.Events) {
                _isPlaying.value = player.isPlaying
                _duration.value = player.duration.coerceAtLeast(0L)
                _position.value = player.currentPosition.coerceAtLeast(0L)
            }
        })
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({ try { controller = future.get() } catch (_: Exception) {} }, MoreExecutors.directExecutor())
    }

    fun play(item: NowPlaying, autoPlay: Boolean = true) {
        val meta = MediaMetadata.Builder().setTitle(item.title).setArtist(item.subtitle)
            .setArtworkUri(item.coverUri?.let { Uri.parse(it) }).build()
        val media = MediaItem.Builder().setUri(item.mediaUri).setMediaId(item.id).setMediaMetadata(meta).build()
        player.setMediaItem(media)
        player.prepare()
        player.playWhenReady = autoPlay
        _nowPlaying.value = item
    }

    fun toggle() { if (player.isPlaying) player.pause() else player.play() }
    fun pause() = player.pause()
    fun resume() = player.play()
    fun seekTo(ms: Long) { player.seekTo(ms); _position.value = ms }
    fun stopAndClear() { player.stop(); player.clearMediaItems(); _nowPlaying.value = NowPlaying(); _isPlaying.value = false }
    fun tick() { _position.value = player.currentPosition.coerceAtLeast(0L); _duration.value = player.duration.coerceAtLeast(0L) }
    fun release() { controller?.release(); player.release() }
}
