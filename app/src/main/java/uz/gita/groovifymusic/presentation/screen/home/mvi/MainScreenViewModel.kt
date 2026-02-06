package uz.gita.groovifymusic.presentation.screen.home.mvi

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import org.orbitmvi.orbit.viewmodel.container
import uz.gita.groovifymusic.data.repositoryimpl.AppRepositoryImpl
import uz.gita.groovifymusic.domain.models.AudioState
import uz.gita.groovifymusic.domain.models.PlayerEvent
import uz.gita.groovifymusic.presentation.service.AudioService
import uz.gita.groovifymusic.presentation.service.AudioServiceHandler
import uz.gita.groovifymusic.utils._audioListFlow
import uz.gita.groovifymusic.utils._currentAudioFlow
import javax.inject.Inject

@HiltViewModel
class MainScreenViewModel @Inject constructor(
    private val appRepositoryImpl: AppRepositoryImpl,
    override val handler: AudioServiceHandler,
    @ApplicationContext val context: Context
) : ViewModel(), MainScreenContract.ViewModel {
    init {
        viewModelScope.launch {
            appRepositoryImpl.loadMusics()

            handler.audioState.collect {
                when (it) {
                    is AudioState.Buffering -> { }
                    is AudioState.CurrentPlaying -> {
                        _currentAudioFlow.emit(_audioListFlow.value[it.mediaItemIndex])
                    }
                    AudioState.Initial -> { }
                    is AudioState.Playing -> { }
                    is AudioState.Progress -> { }
                    is AudioState.Ready -> { }
                    is AudioState.PlayingWithIndex -> {
                        _currentAudioFlow.emit(_audioListFlow.value[it.mediaItemIndex])
                    }                }
            }
        }
    }

    override fun onEventDispatcher(intent: MainScreenContract.Intent) {
        when (intent) {
            is MainScreenContract.Intent.LoadData -> {
                intent {
                    _audioListFlow.collect { musicList ->
                        reduce {
                            state.copy(musicList = musicList)
                        }
                    }
                }
            }
            is MainScreenContract.Intent.PlayMusic -> {
                handler.onPlayerEvents(PlayerEvent.SelectedAudioChange, intent.index)
                handler.onPlayerEvents(PlayerEvent.PlayPause)
            }
            MainScreenContract.Intent.PlayPause -> {
                startService()
                handler.onPlayerEvents(PlayerEvent.PlayPause)
            }
            MainScreenContract.Intent.Next -> {
                handler.onPlayerEvents(PlayerEvent.SeekToNext)
            }
            MainScreenContract.Intent.Prev -> {
                handler.onPlayerEvents(PlayerEvent.SeekToPrev)
            }
        }
    }

    override val container = container<MainScreenContract.UIState, MainScreenContract.SideEffect>(
        MainScreenContract.UIState(emptyList())
    )

    private var isServiceRunning: Boolean = false

    private fun startService() {
        if (!isServiceRunning) {
            val intent = Intent(context, AudioService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
            isServiceRunning = true
        }
    }
}