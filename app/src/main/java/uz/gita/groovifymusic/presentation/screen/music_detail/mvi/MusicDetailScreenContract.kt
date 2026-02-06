package uz.gita.groovifymusic.presentation.screen.music_detail.mvi

import org.orbitmvi.orbit.ContainerHost
import uz.gita.groovifymusic.data.model.MusicData
import uz.gita.groovifymusic.presentation.service.AudioServiceHandler

interface MusicDetailScreenContract {
    interface ViewModel : ContainerHost<UIState, SideEffect> {
        fun onEventDispatcher(intent: Intent)
        val audioServiceHandler: AudioServiceHandler
    }

    data class UIState(
        val musicData: MusicData?,
        val progress: Long = 0,
        val isPlaying: Boolean = false,
        val duration: Long = 0
    )

    interface SideEffect

    interface Intent {
        data class LoadData(
            val index: Int
        ) : Intent

        data object PlayPause : Intent
        data object Next : Intent
        data object Prev : Intent
        data class SeekTo(val position: Long) : Intent
        data class UpdateProgress(val newPosition: Long) : Intent

    }
}