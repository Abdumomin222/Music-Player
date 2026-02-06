package uz.gita.groovifymusic.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class MusicData(
    val id: Long,
    val title: String,
    val artist: String,
    val data: String,
    val duration: String,
    val imageUrl: String
) : Parcelable