package uz.gita.groovifymusic.presentation.screen.music_detail.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.time.delay
import kotlinx.coroutines.withContext
import org.orbitmvi.orbit.viewmodel.container
import uz.gita.groovifymusic.domain.models.AudioState
import uz.gita.groovifymusic.domain.models.PlayerEvent
import uz.gita.groovifymusic.presentation.service.AudioServiceHandler
import uz.gita.groovifymusic.utils._currentAudioFlow
import javax.inject.Inject

@HiltViewModel
class MusicDetailScreenViewModel @Inject constructor(
    override val audioServiceHandler: AudioServiceHandler,
) : ViewModel(), MusicDetailScreenContract.ViewModel {

    override val container =
        container<MusicDetailScreenContract.UIState, MusicDetailScreenContract.SideEffect>(
            MusicDetailScreenContract.UIState(null, isPlaying = false)
        )

    init {
        intent {
            _currentAudioFlow.collect {
                reduce {
                    state.copy(musicData = it)
                }
            }
        }
        intent {
            audioServiceHandler.audioState.collect { audioState ->
                when (audioState) {
                    is AudioState.Ready ->
                        reduce {
                            state.copy(
                                duration = audioState.duration,
                                isPlaying = audioServiceHandler.isPlayingFlow.value
                            )
                        }

                    is AudioState.Progress -> reduce {
                        state.copy(
                            progress = audioState.progress,
                            isPlaying = audioServiceHandler.isPlayingFlow.value
                        )
                    }

                    is AudioState.Buffering -> {
                        reduce {
                            state.copy(
                                progress = audioState.progress,
                                isPlaying = audioServiceHandler.isPlayingFlow.value
                            )
                        }
                    }

                    else -> Unit
                }
            }

            viewModelScope.launch {
                while (true) {
                    delay(500)  // 500ms interval
                    if (audioServiceHandler.isPlayingFlow.value && container.stateFlow.value.isPlaying) {
                        val currentProgress =
                            audioServiceHandler.exoPlayer.currentPosition  // ExoPlayer'dan oling
                        reduce {
                            state.copy(progress = currentProgress)
                        }
                    }
                }
            }
        }
    }


    override fun onEventDispatcher(intent: MusicDetailScreenContract.Intent) {
        when (intent) {
            is MusicDetailScreenContract.Intent.LoadData -> {
                intent {
                    val currentIndex = withContext(Dispatchers.Main) {
                        audioServiceHandler.exoPlayer.currentMediaItemIndex
                    }
                    val isCurrentlyPlaying = withContext(Dispatchers.Main) {
                        audioServiceHandler.exoPlayer.isPlaying
                    }

                    if (intent.index != currentIndex) {
                        audioServiceHandler.onPlayerEvents(
                            PlayerEvent.SelectedAudioChange,
                            intent.index
                        )
                    }
                    if (!isCurrentlyPlaying) {
                        audioServiceHandler.onPlayerEvents(PlayerEvent.PlayPause)
                    }
                }
            }

            MusicDetailScreenContract.Intent.PlayPause -> {
                audioServiceHandler.onPlayerEvents(PlayerEvent.PlayPause)
            }

            MusicDetailScreenContract.Intent.Next -> {
                audioServiceHandler.onPlayerEvents(PlayerEvent.SeekToNext)
            }

            MusicDetailScreenContract.Intent.Prev -> {
                audioServiceHandler.onPlayerEvents(PlayerEvent.SeekToPrev)
            }

            is MusicDetailScreenContract.Intent.SeekTo -> {
                audioServiceHandler.onPlayerEvents(
                    PlayerEvent.SeekTo,
                    seekPosition = intent.position
                )
            }

            is MusicDetailScreenContract.Intent.UpdateProgress -> {
                audioServiceHandler.onPlayerEvents(
                    PlayerEvent.SeekTo,
                    seekPosition = intent.newPosition
                )
            }
        }
    }
}