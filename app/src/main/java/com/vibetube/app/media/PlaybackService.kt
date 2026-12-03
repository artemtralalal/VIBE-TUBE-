package com.vibetube.app.media

import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.vibetube.app.VibeTubeApp

class PlaybackService : MediaSessionService() {
    private var session: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val player = (application as VibeTubeApp).playerManager.player
        session = MediaSession.Builder(this, player).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onDestroy() {
        session?.release()
        session = null
        super.onDestroy()
    }
}
