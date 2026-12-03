package com.vibetube.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val username: String,
    val nickname: String,
    val description: String = "",
    val avatarUri: String? = null,
    val password: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val title: String,
    val description: String = "",
    val videoUri: String,
    val coverUri: String? = null,
    val category: String = "Общее",
    val isShort: Boolean = false,
    val views: Long = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey val id: String,
    val videoId: String,
    val authorId: String,
    val text: String,
    val parentId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "likes", primaryKeys = ["videoId", "userId"])
data class LikeEntity(
    val videoId: String,
    val userId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "subscriptions", primaryKeys = ["followerId", "authorId"])
data class SubscriptionEntity(
    val followerId: String,
    val authorId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val name: String,
    val coverUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "music_tracks")
data class MusicTrackEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val playlistId: String? = null,
    val title: String,
    val artist: String = "Неизвестный исполнитель",
    val uri: String,
    val coverUri: String? = null,
    val durationMs: Long = 0,
    val createdAt: Long = System.currentTimeMillis()
)

data class VideoCard(
    val video: VideoEntity,
    val author: UserEntity?,
    val likes: Int = 0,
    val comments: Int = 0,
    val likedByMe: Boolean = false
)

data class CommentCard(
    val comment: CommentEntity,
    val author: UserEntity?
)
