package com.vibetube.app.data.local

import androidx.room.*
import com.vibetube.app.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<UserEntity?>
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): UserEntity?
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getByUsername(username: String): UserEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)
    @Query("SELECT * FROM users")
    suspend fun getAll(): List<UserEntity>
}

@Dao
interface VideoDao {
    @Query("SELECT * FROM videos ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<VideoEntity>>
    @Query("SELECT * FROM videos WHERE isShort = 1 ORDER BY createdAt DESC")
    fun observeShorts(): Flow<List<VideoEntity>>
    @Query("SELECT * FROM videos WHERE ownerId = :ownerId ORDER BY createdAt DESC")
    fun observeByOwner(ownerId: String): Flow<List<VideoEntity>>
    @Query("SELECT * FROM videos WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): VideoEntity?
    @Query("SELECT * FROM videos WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<VideoEntity?>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(video: VideoEntity)
    @Query("UPDATE videos SET views = views + 1 WHERE id = :id")
    suspend fun incrementViews(id: String)
    @Query("DELETE FROM videos WHERE id = :id")
    suspend fun delete(id: String)
    @Query("SELECT * FROM videos WHERE title LIKE '%' || :q || '%' OR description LIKE '%' || :q || '%' ORDER BY createdAt DESC")
    fun search(q: String): Flow<List<VideoEntity>>
}

@Dao
interface CommentDao {
    @Query("SELECT * FROM comments WHERE videoId = :videoId ORDER BY createdAt DESC")
    fun observeByVideo(videoId: String): Flow<List<CommentEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(comment: CommentEntity)
    @Query("DELETE FROM comments WHERE id = :id AND authorId = :authorId")
    suspend fun deleteOwn(id: String, authorId: String)
    @Query("SELECT COUNT(*) FROM comments WHERE videoId = :videoId")
    fun observeCount(videoId: String): Flow<Int>
}

@Dao
interface LikeDao {
    @Query("SELECT COUNT(*) FROM likes WHERE videoId = :videoId")
    fun observeCount(videoId: String): Flow<Int>
    @Query("SELECT EXISTS(SELECT 1 FROM likes WHERE videoId = :videoId AND userId = :userId)")
    fun observeLiked(videoId: String, userId: String): Flow<Boolean>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun like(entity: LikeEntity)
    @Query("DELETE FROM likes WHERE videoId = :videoId AND userId = :userId")
    suspend fun unlike(videoId: String, userId: String)
}

@Dao
interface SubscriptionDao {
    @Query("SELECT EXISTS(SELECT 1 FROM subscriptions WHERE followerId = :followerId AND authorId = :authorId)")
    fun observeSubscribed(followerId: String, authorId: String): Flow<Boolean>
    @Query("SELECT COUNT(*) FROM subscriptions WHERE authorId = :authorId")
    fun observeFollowers(authorId: String): Flow<Int>
    @Query("SELECT COUNT(*) FROM subscriptions WHERE followerId = :followerId")
    fun observeFollowing(followerId: String): Flow<Int>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun subscribe(entity: SubscriptionEntity)
    @Query("DELETE FROM subscriptions WHERE followerId = :followerId AND authorId = :authorId")
    suspend fun unsubscribe(followerId: String, authorId: String)
    @Query("SELECT authorId FROM subscriptions WHERE followerId = :followerId")
    fun observeFollowingIds(followerId: String): Flow<List<String>>
}

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists WHERE ownerId = :ownerId ORDER BY createdAt DESC")
    fun observeByOwner(ownerId: String): Flow<List<PlaylistEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(playlist: PlaylistEntity)
    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface MusicDao {
    @Query("SELECT * FROM music_tracks WHERE ownerId = :ownerId ORDER BY createdAt DESC")
    fun observeByOwner(ownerId: String): Flow<List<MusicTrackEntity>>
    @Query("SELECT * FROM music_tracks WHERE playlistId = :playlistId ORDER BY createdAt DESC")
    fun observeByPlaylist(playlistId: String): Flow<List<MusicTrackEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(track: MusicTrackEntity)
    @Query("DELETE FROM music_tracks WHERE id = :id")
    suspend fun delete(id: String)
    @Query("UPDATE music_tracks SET playlistId = :playlistId WHERE id = :trackId")
    suspend fun moveToPlaylist(trackId: String, playlistId: String?)
}
