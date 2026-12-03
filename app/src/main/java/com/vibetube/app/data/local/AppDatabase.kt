package com.vibetube.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.vibetube.app.data.model.*

@Database(
    entities = [UserEntity::class, VideoEntity::class, CommentEntity::class, LikeEntity::class,
        SubscriptionEntity::class, PlaylistEntity::class, MusicTrackEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun users(): UserDao
    abstract fun videos(): VideoDao
    abstract fun comments(): CommentDao
    abstract fun likes(): LikeDao
    abstract fun subscriptions(): SubscriptionDao
    abstract fun playlists(): PlaylistDao
    abstract fun music(): MusicDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun get(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "vibetube.db")
                .fallbackToDestructiveMigration()
                .build().also { INSTANCE = it }
        }
    }
}
