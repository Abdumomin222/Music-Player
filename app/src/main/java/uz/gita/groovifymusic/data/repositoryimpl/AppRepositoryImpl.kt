package uz.gita.groovifymusic.data.repositoryimpl

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import uz.gita.groovifymusic.R
import uz.gita.groovifymusic.data.mapper.toDomain
import uz.gita.groovifymusic.data.model.MusicData
import uz.gita.groovifymusic.domain.models.MusicUiData
import uz.gita.groovifymusic.domain.repository.AppRepository
import uz.gita.groovifymusic.utils._audioListFlow
import javax.inject.Inject

class AppRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : AppRepository {

    override suspend fun loadMusics(): List<MusicUiData> {
        val readPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            android.Manifest.permission.READ_MEDIA_AUDIO
        } else {
            android.Manifest.permission.READ_EXTERNAL_STORAGE
        }
        if (ContextCompat.checkSelfPermission(context, readPermission) != PackageManager.PERMISSION_GRANTED) {
            Log.e("AppRepository", "Ruxsat yo'q – bo'sh ro'yxat qaytarilmoqda")
            return emptyList()
        }

        val musicList = mutableListOf<MusicData>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.IS_RINGTONE // Rington filtr
        )
        // Kuchaytirilgan selection: musiqa, katta o'lcham, rington emas, rington/notif papkasi emas
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 " +
                "AND ${MediaStore.Audio.Media.SIZE} > 1000000 " + // 1MB dan katta (kichik ringtonlarni chiqarish)
                "AND ${MediaStore.Audio.Media.IS_RINGTONE} = 0 " +
                "AND ${MediaStore.Audio.Media.DATA} NOT LIKE '%/ringtones/%' " +
                "AND ${MediaStore.Audio.Media.DATA} NOT LIKE '%/notifications/%' " +
                "AND ${MediaStore.Audio.Media.DATA} NOT LIKE '%/alarms/%'" // Alarm ham chiqarish uchun
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

        queryAndAddMusic(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, projection, selection, sortOrder, musicList)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            queryAndAddMusic(
                MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_INTERNAL),
                projection, selection, sortOrder, musicList
            )
        }

        val musics = musicList.map { it.toDomain() }
        _audioListFlow.emit(musicList)
        Log.d("AppRepository", "Jami yuklandi: ${musicList.size} ta musiqa (ringtone/notif/alarms chiqarildi)")
        return musics
    }

    private fun queryAndAddMusic(
        uri: Uri,
        projection: Array<String>,
        selection: String,
        sortOrder: String,
        musicList: MutableList<MusicData>
    ) {
        context.contentResolver.query(uri, projection, selection, null, sortOrder)?.use { cursor ->
            Log.d("AppRepository", "Jami natijalar $uri: ${cursor.count} ta (filtrlangan)")
            if (cursor.count == 0) return

            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            val imgColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val ringtoneColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.IS_RINGTONE)

            var ringtonCount = 0 // Debug uchun
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val title = cursor.getString(titleColumn) ?: "Noma'lum"
                val artist = cursor.getString(artistColumn) ?: "Noma'lum"
                val data = cursor.getString(dataColumn) ?: ""
                val duration = cursor.getString(durationColumn) ?: "0"
                val size = cursor.getLong(sizeColumn)
                val img = cursor.getLong(imgColumn)
                val isRingtone = cursor.getInt(ringtoneColumn)

                // Qo'shimcha filtr: papka va o'lcham bo'yicha
                if (size > 1000000 && isRingtone == 0 && !data.contains("/ringtones/") && !data.contains("/notifications/") && !data.contains("/alarms/")) {
                    val albumArtUri: Uri = Uri.parse("content://media/external/audio/albumart/$img")

                    musicList.add(
                        MusicData(
                            id = id,
                            title = title,
                            artist = artist,
                            data = data,
                            duration = duration,
                            imageUrl = albumArtUri.toString()
                        )
                    )
                    Log.d("AppRepository", "Yuklandi: $title (o'lcham: ${size / 1000000}MB, papka: ${data.substringAfterLast('/')})")
                } else {
                    ringtonCount++
                    Log.w("AppRepository", "Chiqarildi: $title (ringtone=$isRingtone, o'lcham=$size, papka=$data)")
                }
            }
            Log.d("AppRepository", "$uri dan chiqarilgan rington/alarms: $ringtonCount ta")
        } ?: Log.e("AppRepository", "Cursor null for $uri")
    }
}