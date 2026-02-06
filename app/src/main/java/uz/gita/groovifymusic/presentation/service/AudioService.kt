package uz.gita.groovifymusic.presentation.service

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.media3.common.Player
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import uz.gita.groovifymusic.presentation.notification.AudioNotificationManager
import dagger.hilt.android.AndroidEntryPoint
import uz.gita.groovifymusic.R
import javax.inject.Inject

@AndroidEntryPoint
class AudioService : MediaSessionService() {

    @Inject
    lateinit var mediaSession: MediaSession

    @Inject
    lateinit var notificationManager: AudioNotificationManager

    private var stateMus = 0
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notificationManager.startNotificationService(mediaSession, mediaSessionService = this)
        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onGetSession(p0: MediaSession.ControllerInfo): MediaSession = mediaSession


    override fun onDestroy() {
        super.onDestroy()
        mediaSession.apply {
            release()
            if (player.playbackState != Player.STATE_IDLE) {
                player.seekTo(0)
                player.playWhenReady = false
                player.stop()
            }
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val restartServiceIntent = Intent(applicationContext, AudioService::class.java)
        restartServiceIntent.putExtra("stateMusic", stateMus)

        val restartServicePendingIntent = PendingIntent.getService(
            applicationContext, 1, restartServiceIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = getSystemService(ALARM_SERVICE) as android.app.AlarmManager
        alarmManager.set(
            android.app.AlarmManager.ELAPSED_REALTIME_WAKEUP,
            System.currentTimeMillis() + 1000,
            restartServicePendingIntent
        )
    }

}