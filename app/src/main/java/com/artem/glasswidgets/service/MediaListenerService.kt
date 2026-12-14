package com.artem.glasswidgets.service

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import com.artem.glasswidgets.refreshAllWidgets

data class MediaSnapshot(
    val title: String = "No Track Playing",
    val artist: String = "Open a music app",
    val isPlaying: Boolean = false
)

class MediaListenerService : NotificationListenerService() {

    companion object {
        @Volatile
        private var activeController: MediaController? = null

        @Volatile
        private var currentSnapshot: MediaSnapshot = MediaSnapshot()

        fun getSnapshot(): MediaSnapshot = currentSnapshot

        fun togglePlayPause(context: Context) {
            val controller = activeController ?: return
            val state = controller.playbackState?.state
            if (state == PlaybackState.STATE_PLAYING) {
                controller.transportControls.pause()
            } else {
                controller.transportControls.play()
            }
            refreshAllWidgets(context)
        }

        fun skipNext(context: Context) {
            activeController?.transportControls?.skipToNext()
            refreshAllWidgets(context)
        }

        fun skipPrevious(context: Context) {
            activeController?.transportControls?.skipToPrevious()
            refreshAllWidgets(context)
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        bindSessions()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        activeController = null
    }

    private fun bindSessions() {
        val manager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager ?: return
        val component = ComponentName(this, MediaListenerService::class.java)
        val controllers = runCatching { manager.getActiveSessions(component) }.getOrElse { emptyList() }
        if (controllers.isNotEmpty()) {
            attachController(controllers.first())
        }
        runCatching {
            manager.addOnActiveSessionsChangedListener({ list ->
                if (!list.isNullOrEmpty()) {
                    attachController(list.first())
                }
            }, component)
        }
    }

    private fun attachController(controller: MediaController) {
        activeController = controller
        updateFromController(controller)
        controller.registerCallback(object : MediaController.Callback() {
            override fun onPlaybackStateChanged(state: PlaybackState?) {
                updateFromController(controller)
            }

            override fun onMetadataChanged(metadata: MediaMetadata?) {
                updateFromController(controller)
            }
        })
    }

    private fun updateFromController(controller: MediaController) {
        val meta = controller.metadata
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: "Unknown Track"
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: "Unknown Artist"
        val playing = controller.playbackState?.state == PlaybackState.STATE_PLAYING

        currentSnapshot = MediaSnapshot(
            title = title,
            artist = artist,
            isPlaying = playing
        )
        refreshAllWidgets(this)
    }
}

