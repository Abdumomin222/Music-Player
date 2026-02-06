package uz.gita.groovifymusic.infrastructure.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import uz.gita.groovifymusic.R
import javax.inject.Inject

class AppNotificationManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val systemNotificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    fun showPermissionGrantedNotification() {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_sound)
            .setContentTitle("Permissions Granted")
            .setContentText("You can now access your music files.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

            systemNotificationManager.notify(NOTIFICATION_ID, notification)
    }
    fun showPermissionDeniedNotification() {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_sound)
            .setContentTitle("Permissions Denied")
            .setContentText("Some features may not work without required permissions.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        systemNotificationManager.notify(NOTIFICATION_ID, notification)
    }
    fun showMediaPermissionDeniedNotification() {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_sound)
            .setContentTitle("Media Access Denied")
            .setContentText("Please allow access to your music files in settings.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        systemNotificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESCRIPTION
            }
            systemNotificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        private const val CHANNEL_ID = "permission_channel"
        private const val CHANNEL_NAME = "Permission Notifications"
        private const val CHANNEL_DESCRIPTION = "Notifications about permission status and access"
        private const val NOTIFICATION_ID = 1001
    }
}