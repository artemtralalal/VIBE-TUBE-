package com.vibetube.app.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vibetube.app.VibeTubeApp
import com.vibetube.app.data.model.*
import com.vibetube.app.media.NowPlaying
import com.vibetube.app.media.NowPlayingType
import com.vibetube.app.util.FileStore
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val vibeApp = app as VibeTubeApp
    val repo = vibeApp.repository
    val session = vibeApp.session
    val player = vibeApp.playerManager

    val userId = session.userId.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val darkTheme = session.darkTheme.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val autoplay = session.autoplay.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val quality = session.quality.stateIn(viewModelScope, SharingStarted.Eagerly, "Auto")
    val notifications = session.notifications.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val shuffle = session.shuffle.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val repeat = session.repeat.stateIn(viewModelScope, SharingStarted.Eagerly, "off")
    val eqPreset = session.eqPreset.stateIn(viewModelScope, SharingStarted.Eagerly, "Custom")
    val eqBands = session.eqBands.stateIn(viewModelScope, SharingStarted.Eagerly, "")

    val currentUser = userId.flatMapLatest { id -> if (id == null) flowOf(null) else repo.observeUser(id) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val allVideos = repo.observeVideos().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val shorts = repo.observeShorts().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val myVideos = userId.flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repo.observeVideosByOwner(id) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val myPlaylists = userId.flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repo.observePlaylists(id) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val myMusic = userId.flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repo.observeMusic(id) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun signIn(username: String, password: String, onResult: (Boolean, String) -> Unit) = viewModelScope.launch {
        val u = repo.getUserByUsername(username.trim())
        if (u == null) { onResult(false, "Пользователь не найден"); return@launch }
        if (u.password != password) { onResult(false, "Неверный пароль"); return@launch }
        session.setUserId(u.id); onResult(true, "Добро пожаловать")
    }

    fun register(username: String, nickname: String, password: String, avatar: Uri?, onResult: (Boolean, String) -> Unit) = viewModelScope.launch {
        val uname = username.trim()
        if (uname.length < 3 || password.length < 4) { onResult(false, "Имя от 3 символов, пароль от 4"); return@launch }
        if (repo.getUserByUsername(uname) != null) { onResult(false, "Такой никнейм уже занят"); return@launch }
        val avatarUri = avatar?.let { FileStore.importMedia(getApplication(), it, "avatars") }
        val user = UserEntity(UUID.randomUUID().toString(), uname, nickname.ifBlank { uname }, "", avatarUri, password)
        repo.upsertUser(user)
        session.setUserId(user.id)
        onResult(true, "Аккаунт создан")
    }

    fun logout() = viewModelScope.launch { session.setUserId(null); player.stopAndClear() }

    fun updateProfile(nickname: String, desc: String, avatar: Uri?) = viewModelScope.launch {
        val u = currentUser.value ?: return@launch
        val avatarUri = avatar?.let { FileStore.importMedia(getApplication(), it, "avatars") } ?: u.avatarUri
        repo.upsertUser(u.copy(nickname = nickname, description = desc, avatarUri = avatarUri))
    }

    fun publishVideo(title: String, desc: String, category: String, isShort: Boolean, videoUri: Uri, coverUri: Uri?) = viewModelScope.launch {
        val uid = userId.value ?: return@launch
        val storedVideo = FileStore.importMedia(getApplication(), videoUri, "videos")
        val storedCover = coverUri?.let { FileStore.importMedia(getApplication(), it, "covers") }
        repo.addVideo(VideoEntity(UUID.randomUUID().toString(), uid, title, desc, storedVideo, storedCover, category, isShort))
    }

    fun playVideo(card: VideoCard) {
        val uri = card.video.videoUri
        player.play(NowPlaying(card.video.id, card.video.title, card.author?.nickname ?: "VibeTube", card.video.coverUri, uri, NowPlayingType.VIDEO), autoPlay = true)
        viewModelScope.launch { repo.incrementViews(card.video.id) }
    }

    fun playMusic(track: MusicTrackEntity) {
        player.play(NowPlaying(track.id, track.title, track.artist, track.coverUri, track.uri, NowPlayingType.MUSIC), true)
    }

    fun toggleLike(video: VideoEntity, liked: Boolean) = viewModelScope.launch {
        val uid = userId.value ?: return@launch
        repo.toggleLike(video.id, uid, liked)
    }
    fun toggleSubscribe(authorId: String, subscribed: Boolean) = viewModelScope.launch {
        val uid = userId.value ?: return@launch
        if (uid != authorId) repo.toggleSubscribe(uid, authorId, subscribed)
    }
    fun addComment(videoId: String, text: String) = viewModelScope.launch {
        val uid = userId.value ?: return@launch
        if (text.isNotBlank()) repo.addComment(videoId, uid, text.trim())
    }
    fun deleteComment(id: String) = viewModelScope.launch { userId.value?.let { repo.deleteOwnComment(id, it) } }

    fun addMusicFromUri(uri: Uri, title: String) = viewModelScope.launch {
        val uid = userId.value ?: return@launch
        val stored = FileStore.importMedia(getApplication(), uri, "music")
        repo.addMusic(MusicTrackEntity(UUID.randomUUID().toString(), uid, null, title.ifBlank { "Трек" }, "Мой файл", stored))
    }
    fun addPlaylist(name: String) = viewModelScope.launch { userId.value?.let { repo.addPlaylist(it, name) } }
    fun removePlaylist(id: String) = viewModelScope.launch { repo.deletePlaylist(id) }
    fun removeMusic(id: String) = viewModelScope.launch { repo.deleteMusic(id) }

    fun setDark(v: Boolean) = viewModelScope.launch { session.setDark(v) }
    fun setAutoplay(v: Boolean) = viewModelScope.launch { session.setAutoplay(v) }
    fun setQuality(v: String) = viewModelScope.launch { session.setQuality(v) }
    fun setNotifications(v: Boolean) = viewModelScope.launch { session.setNotifications(v) }
    fun setShuffle(v: Boolean) = viewModelScope.launch { session.setShuffle(v) }
    fun setRepeat(v: String) = viewModelScope.launch { session.setRepeat(v) }
    fun setEqPreset(v: String) = viewModelScope.launch { session.setEqPreset(v) }
    fun setEqBands(v: String) = viewModelScope.launch { session.setEqBands(v) }
}
