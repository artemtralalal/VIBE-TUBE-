package com.vibetube.app

import android.app.Application
import com.vibetube.app.data.local.AppDatabase
import com.vibetube.app.data.local.SessionStore
import com.vibetube.app.data.repository.VibeRepository
import com.vibetube.app.media.PlayerManager

class VibeTubeApp : Application() {
    lateinit var db: AppDatabase; private set
    lateinit var repository: VibeRepository; private set
    lateinit var session: SessionStore; private set
    lateinit var playerManager: PlayerManager; private set

    override fun onCreate() {
        super.onCreate()
        db = AppDatabase.get(this)
        repository = VibeRepository(db)
        session = SessionStore(this)
        playerManager = PlayerManager(this)
    }
}
