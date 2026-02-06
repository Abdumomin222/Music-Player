package uz.gita.groovifymusic.data.mapper

import android.annotation.SuppressLint
import okhttp3.internal.concurrent.formatDuration
import uz.gita.groovifymusic.data.model.MusicData
import uz.gita.groovifymusic.domain.models.MusicUiData

fun MusicData.toDomain(): MusicUiData =
    MusicUiData(
        title = this.title,
        artist = this.artist,
        imageUrl = this.imageUrl,
        currentPosition = 0,
        data = data,
        duration = this.duration.toIntOrNull() ?: 0,
        currentTime = "0:00",
        totalTime = formatDuration(this.duration.toLongOrNull() ?: 0L)
    )


@SuppressLint("DefaultLocale")
private fun formatDuration(durationMs: Long): String {
    val totalSeconds = durationMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%d:%02d", minutes, seconds)
}