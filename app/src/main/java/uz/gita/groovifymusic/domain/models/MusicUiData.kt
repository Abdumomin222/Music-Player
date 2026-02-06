package uz.gita.groovifymusic.domain.models

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class MusicUiData(
    val title: String,
    val artist: String,
    val imageUrl: String,
    val currentPosition: Int,
    val data: String,
    val duration: Int,
    val currentTime: String,
    val totalTime: String
) : Parcelable

