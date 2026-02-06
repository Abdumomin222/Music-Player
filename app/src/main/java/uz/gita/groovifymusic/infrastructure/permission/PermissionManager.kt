package com.android.musicplayerapp.infrastructure.permission

import android.Manifest
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import uz.gita.groovifymusic.infrastructure.notification.AppNotificationManager
import javax.inject.Inject

class PermissionManager @Inject constructor(
    activity: ComponentActivity,
    private val appNotificationManager: AppNotificationManager
) {

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private val permissionLauncher = activity.registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        handlePermissionResult(result)
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun requestPermissions() {
        val permissions = arrayOf(
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.POST_NOTIFICATIONS
            )

        permissionLauncher.launch(permissions)
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun handlePermissionResult(result: Map<String, Boolean>) {
        val notificationGranted = result[Manifest.permission.POST_NOTIFICATIONS] ?: false
        val mediaGranted =
            result[Manifest.permission.READ_MEDIA_AUDIO] ?: false

        when {
            notificationGranted && mediaGranted -> {
                appNotificationManager.showPermissionGrantedNotification()
            }
            !mediaGranted -> {
                appNotificationManager.showMediaPermissionDeniedNotification()
            }
            else -> {
                appNotificationManager.showPermissionDeniedNotification()
            }
        }
    }
}
