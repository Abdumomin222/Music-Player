package uz.gita.groovifymusic.activity

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.transitions.SlideTransition
import dagger.hilt.android.AndroidEntryPoint
import uz.gita.groovifymusic.R
import uz.gita.groovifymusic.activity.navigation.NavigationHandler
import uz.gita.groovifymusic.presentation.screen.home.MainScreen
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var navigationHandler: NavigationHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val pm = getSystemService(PowerManager::class.java)
        if (!pm.isIgnoringBatteryOptimizations(packageName)) {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
            intent.data = "package:$packageName".toUri()
            startActivity(intent)
        }
        setContent {
            Navigator(MainScreen()) { navigator ->
                LaunchedEffect(navigator) {
                    navigationHandler.screenState.collect { it(navigator) }
                }
                SlideTransition(navigator)
            }
        }
        requestPermissions()
    }

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ uchun
            val notificationGranted = result[Manifest.permission.POST_NOTIFICATIONS] ?: false
            val mediaGranted = result[Manifest.permission.READ_MEDIA_AUDIO] ?: false

            if (notificationGranted && mediaGranted) {
//                showNotification("Ruxsatlar berildi", "Endi musiqa fayllaringizga kirishingiz mumkin")
                Log.d("TAG", "onCreate: Ruxsatlar berildi")
            } else if (notificationGranted) {
//                showNotification("Media ruxsati rad etildi", "Iltimos, musiqa fayllariga kirishga ruxsat bering")
                Log.d("TAG", "onCreate: Media ruxsati rad etildi")
            } else if (mediaGranted) {
//                showNotification("Bildirishnoma ruxsati rad etildi", "Bildirishnomalar ko'rsatilmaydi")
                Log.d("TAG", "onCreate: Bildirishnoma ruxsati rad etildi")
            } else {
//                showNotification("Ruxsatlar rad etildi", "Media yoki bildirishnomalarga kirib bo'lmaydi")
                Log.d("TAG", "onCreate: Ruxsatlar rad etildi")
            }
        } else {
            // Android 12 va pastroq uchun (faqat media ruxsati)
            val mediaGranted = result[Manifest.permission.READ_EXTERNAL_STORAGE] ?: false
            if (mediaGranted) {
//                showNotification("Ruxsat berildi", "Endi musiqa fayllaringizga kirishingiz mumkin")
                Log.d("TAG", "onCreate: Ruxsat berildi")
            } else {
//                showNotification("Media ruxsati rad etildi", "Iltimos, musiqa fayllariga kirishga ruxsat bering")
                Log.d("TAG", "onCreate: Media ruxsati rad etildi")
            }
        }
    }

    private fun requestPermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ uchun
            arrayOf(
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.POST_NOTIFICATIONS
            )
        } else {
            // Android 12 va pastroq uchun
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        permissionLauncher.launch(permissions)
    }

     fun showNotification(title: String, message: String) {
        val channelId = "permission_channel"
        val notificationId = 1
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                channelId,
                "Ruxsat bildirishnomalari",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            channel.description = "Ruxsat natijalari uchun bildirishnomalar"
            notificationManager.createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.groovify_logo)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        notificationManager.notify(notificationId, notification)
    }
}