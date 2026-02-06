package uz.gita.groovifymusic.presentation.screen.home.mvi

import org.orbitmvi.orbit.ContainerHost
import uz.gita.groovifymusic.data.model.MusicData
import uz.gita.groovifymusic.presentation.service.AudioServiceHandler  // Import qo'shing

interface MainScreenContract {
    interface ViewModel : ContainerHost<UIState, SideEffect> {
        fun onEventDispatcher(intent: Intent)
        val handler: AudioServiceHandler  // Yangi: Handler getter (public)
    }

    data class UIState(
        val musicList: List<MusicData>
    )

    interface SideEffect

    interface Intent {
        data object LoadData : Intent
        data class PlayMusic(val index: Int) : Intent
        data object PlayPause : Intent
        data object Next : Intent
        data object Prev : Intent
    }
}