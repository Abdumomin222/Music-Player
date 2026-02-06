package uz.gita.groovifymusic.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.SeekBar
import kotlinx.coroutines.flow.MutableStateFlow
import uz.gita.groovifymusic.data.model.MusicData
import java.util.concurrent.TimeUnit

val defaultAudioModel = MusicData(
    0, "", "", "", "", ""
)

val hasNext = MutableStateFlow(false)
val hasPrev = MutableStateFlow(false)
val _audioListFlow = MutableStateFlow(emptyList<MusicData>())
val _durationFlow = MutableStateFlow(0L)
val _progressFlow = MutableStateFlow(0L)
val _progressStringFlow = MutableStateFlow("00:00")
val _isAudioPlayingFlow = MutableStateFlow(false)
val _currentAudioFlow = MutableStateFlow(defaultAudioModel)


fun Context.getAlbumArt(audioUri: Uri): Bitmap?{
    val retriever = MediaMetadataRetriever()
    retriever.setDataSource(this, audioUri)
    val art = retriever.embeddedPicture
    var bitmap = if (art != null) BitmapFactory.decodeByteArray(art, 0, art.size) else null
    retriever.release()
//     if (bitmap!=null){
//         val px = dpToPx(8, this)
//         val croppedBitmap = getRoundedCornerBitmap(bitmap,80)
//         return croppedBitmap
//     }
    return bitmap
}

fun <T> T.myApply(block: T.() -> Unit) {
    block(this)
}

fun ViewGroup.myInflate(resId: Int) = LayoutInflater.from(this.context).inflate(resId, this, false)

fun SeekBar.setChangeProgress(block: (Int) -> Unit) {
    this.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(p0: SeekBar?, p1: Int, p2: Boolean) {

        }

        override fun onStartTrackingTouch(p0: SeekBar?) {

        }

        override fun onStopTrackingTouch(p0: SeekBar?) {
            p0?.let {
                block.invoke(it.progress)
            }
        }
    })
}

fun Long.convertToMMSS(): String {
    return String.format(
        "%02d:%02d", TimeUnit.MILLISECONDS.toMinutes(this) % TimeUnit.HOURS.toMinutes(1),
        TimeUnit.MILLISECONDS.toSeconds(this) % TimeUnit.MINUTES.toSeconds(1)
    )
}
