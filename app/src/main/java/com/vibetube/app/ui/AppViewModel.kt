package com.vibetube.app.ui

import android.app.Application
import android.content.ContentUris
import android.net.Uri
import android.provider.MediaStore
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
    val themeMode = session.themeMode.stateIn(viewModelScope, SharingStarted.Eagerly, "system")
    val bgColor = session.bgColor.stateIn(viewModelScope, SharingStarted.Eagerly, "#080412")
    val accentColor = session.accentColor.stateIn(viewModelScope, SharingStarted.Eagerly, "#7B61FF")
    val aurora = session.aurora.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val showLabels = session.showLabels.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val navPosition = session.navPosition.stateIn(viewModelScope, SharingStarted.Eagerly, "center")
    val playerStyle = session.playerStyle.stateIn(viewModelScope, SharingStarted.Eagerly, "vibe")
    val bgPlay = session.bgPlay.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val dislikes = session.dislikes.stateIn(viewModelScope, SharingStarted.Eagerly, "")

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
    fun setThemeMode(v: String) = viewModelScope.launch { session.setThemeMode(v) }
    fun setBgColor(v: String) = viewModelScope.launch { session.setBgColor(v) }
    fun setAccentColor(v: String) = viewModelScope.launch { session.setAccentColor(v) }
    fun setAurora(v: Boolean) = viewModelScope.launch { session.setAurora(v) }
    fun setShowLabels(v: Boolean) = viewModelScope.launch { session.setShowLabels(v) }
    fun setNavPosition(v: String) = viewModelScope.launch { session.setNavPosition(v) }
    fun setPlayerStyle(v: String) = viewModelScope.launch { session.setPlayerStyle(v) }
    fun setBgPlay(v: Boolean) = viewModelScope.launch { session.setBgPlay(v) }
    fun setDislike(videoId: String, disliked: Boolean) = viewModelScope.launch {
        val map = dislikes.value.split(",").filter { it.contains(":") }.associate { it.split(":")[0] to it.split(":")[1] }.toMutableMap()
        if (disliked) map[videoId] = "1" else map.remove(videoId)
        session.setDislikes(map.entries.joinToString(",") { "${it.key}:${it.value}" })
    }
    fun isDisliked(videoId: String): Boolean = dislikes.value.split(",").any { it == "$videoId:1" }

    /** Однократный импорт Video1.mp4 из загрузок и создание демо-канала. */
    fun importSeedVideo() = viewModelScope.launch {
        var owner = repo.getUserByUsername("vibetube")
        if (owner == null) {
            owner = UserEntity("seed-vibetube", "vibetube", "VibeTube", "Официальный канал VibeTube", null, "")
            repo.upsertUser(owner)
        }
        if (repo.observeVideos().first().any { it.title.equals("Video1", true) }) return@launch
        val cr = getApplication<Application>().contentResolver
        val cursor = cr.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Video.Media._ID),
            "${MediaStore.Video.Media.DISPLAY_NAME} LIKE ?",
            arrayOf("%video1%"),
            null
        )
        cursor?.use { c ->
            if (c.moveToFirst()) {
                val id = c.getLong(c.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                val uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)
                try {
                    val stored = FileStore.importMedia(getApplication(), uri, "videos")
                    repo.addVideo(
                        VideoEntity(UUID.randomUUID().toString(), owner.id, "Video1", "Видео с устройства", stored, null, "Развлечения", false)
                    )
                } catch (_: Exception) {}
            }
        }
    }
}
