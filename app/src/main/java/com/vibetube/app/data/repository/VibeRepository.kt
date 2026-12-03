package com.vibetube.app.data.repository

import com.vibetube.app.data.local.AppDatabase
import com.vibetube.app.data.model.*
import kotlinx.coroutines.flow.*
import java.util.UUID

class VibeRepository(private val db: AppDatabase) {
    fun observeVideos() = db.videos().observeAll()
    fun observeShorts() = db.videos().observeShorts()
    fun observeVideosByOwner(ownerId: String) = db.videos().observeByOwner(ownerId)
    fun observeVideo(id: String) = db.videos().observeById(id)
    fun searchVideos(q: String) = db.videos().search(q)
    fun observeUser(id: String) = db.users().observeById(id)
    suspend fun getUser(id: String) = db.users().getById(id)
    suspend fun getUserByUsername(username: String) = db.users().getByUsername(username)
    fun observeComments(videoId: String) = db.comments().observeByVideo(videoId)
    fun observeLikeCount(videoId: String) = db.likes().observeCount(videoId)
    fun observeLiked(videoId: String, userId: String) = db.likes().observeLiked(videoId, userId)
    fun observeCommentCount(videoId: String) = db.comments().observeCount(videoId)
    fun observeSubscribed(followerId: String, authorId: String) = db.subscriptions().observeSubscribed(followerId, authorId)
    fun observeFollowers(authorId: String) = db.subscriptions().observeFollowers(authorId)
    fun observeFollowing(followerId: String) = db.subscriptions().observeFollowing(followerId)
    fun observeFollowingIds(followerId: String) = db.subscriptions().observeFollowingIds(followerId)
    fun observePlaylists(ownerId: String) = db.playlists().observeByOwner(ownerId)
    fun observeMusic(ownerId: String) = db.music().observeByOwner(ownerId)
    fun observeMusicByPlaylist(playlistId: String) = db.music().observeByPlaylist(playlistId)

    suspend fun upsertUser(user: UserEntity) = db.users().upsert(user)
    suspend fun addVideo(video: VideoEntity) = db.videos().upsert(video)
    suspend fun deleteVideo(id: String) = db.videos().delete(id)
    suspend fun incrementViews(id: String) = db.videos().incrementViews(id)

    suspend fun toggleLike(videoId: String, userId: String, liked: Boolean) {
        if (liked) db.likes().unlike(videoId, userId) else db.likes().like(LikeEntity(videoId, userId))
    }
    suspend fun toggleSubscribe(followerId: String, authorId: String, subscribed: Boolean) {
        if (subscribed) db.subscriptions().unsubscribe(followerId, authorId)
        else db.subscriptions().subscribe(SubscriptionEntity(followerId, authorId))
    }
    suspend fun addComment(videoId: String, authorId: String, text: String, parentId: String? = null) {
        db.comments().upsert(CommentEntity(UUID.randomUUID().toString(), videoId, authorId, text, parentId))
    }
    suspend fun deleteOwnComment(id: String, authorId: String) = db.comments().deleteOwn(id, authorId)
    suspend fun addPlaylist(ownerId: String, name: String, coverUri: String? = null): PlaylistEntity {
        val p = PlaylistEntity(UUID.randomUUID().toString(), ownerId, name, coverUri)
        db.playlists().upsert(p); return p
    }
    suspend fun renamePlaylist(p: PlaylistEntity, name: String) = db.playlists().upsert(p.copy(name = name))
    suspend fun deletePlaylist(id: String) = db.playlists().delete(id)
    suspend fun addMusic(track: MusicTrackEntity) = db.music().upsert(track)
    suspend fun deleteMusic(id: String) = db.music().delete(id)

    fun observeVideoCards(videos: Flow<List<VideoEntity>>, me: String?): Flow<List<VideoCard>> = videos.flatMapLatest { list ->
        if (list.isEmpty()) flowOf(emptyList())
        else combine(list.map { v -> observeCard(v, me) }) { it.toList() }
    }
    fun observeCard(v: VideoEntity, me: String?): Flow<VideoCard> {
        val author = observeUser(v.ownerId)
        val likes = observeLikeCount(v.id)
        val comments = observeCommentCount(v.id)
        val liked = if (me != null) observeLiked(v.id, me) else flowOf(false)
        return combine(author, likes, comments, liked) { a, l, c, lk -> VideoCard(v, a, l, c, lk) }
    }
}
