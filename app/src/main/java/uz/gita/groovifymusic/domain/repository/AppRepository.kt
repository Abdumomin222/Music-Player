package uz.gita.groovifymusic.domain.repository

import uz.gita.groovifymusic.domain.models.MusicUiData


interface AppRepository {
    suspend fun loadMusics(): List<MusicUiData>
}