package uz.gita.groovifymusic.presentation.service

import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import uz.gita.groovifymusic.domain.models.AudioState
import uz.gita.groovifymusic.domain.models.PlayerEvent
import uz.gita.groovifymusic.utils._audioListFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioServiceHandler @Inject constructor(
    val exoPlayer: ExoPlayer,
) : Player.Listener {

    private var isToggling = false
    private var previousIsPlaying = false
    private val _audioState: MutableStateFlow<AudioState> = MutableStateFlow(AudioState.Initial)

    val audioState: StateFlow<AudioState> = _audioState.asStateFlow()

    private val _isPlayingFlow = MutableStateFlow(false)
    val isPlayingFlow: StateFlow<Boolean> = _isPlayingFlow.asStateFlow()

    private var job: Job? = null

    private val scope = CoroutineScope(Dispatchers.Main + Job())

    init {
        exoPlayer.addListener(this)
        _audioListFlow.onEach { list ->
            exoPlayer.setMediaItems(list.map {
                MediaItem.Builder()
                    .setUri(it.data)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setAlbumArtist(it.artist)
                            .setDisplayTitle(it.title)
                            .setSubtitle(it.title)
                            .build()
                    ).build()
            })
            exoPlayer.prepare()
        }.launchIn(scope)
    }

    fun onPlayerEvents(
        playerEvent: PlayerEvent, selectAudiIndex: Int = -1,
        seekPosition: Long = 0,
    ) {
        scope.launch {
            when (playerEvent) {
                PlayerEvent.Backward -> exoPlayer.seekBack()
                PlayerEvent.Forward -> exoPlayer.seekForward()
                PlayerEvent.PlayPause -> playOrPause()
                PlayerEvent.SeekTo -> {
                    exoPlayer.seekTo(seekPosition)
                }

                PlayerEvent.SeekToNext -> exoPlayer.seekToNext()
                PlayerEvent.SeekToPrev -> exoPlayer.seekToPrevious()
                PlayerEvent.SelectedAudioChange -> {
                    when (selectAudiIndex) {
                        exoPlayer.currentMediaItemIndex -> {
                            playOrPause()
                        }

                        else -> {
                            exoPlayer.seekToDefaultPosition(selectAudiIndex)
                            _isPlayingFlow.value = true  // Yangi: Alohida set
                            _audioState.value = AudioState.Playing(isPlaying = true)
                            exoPlayer.playWhenReady = true
                            startProgressUpdate()
                        }
                    }
                }

                PlayerEvent.Stop -> stopProgressUpdate()
                is PlayerEvent.UpdateProgress -> {
                    exoPlayer.seekTo((exoPlayer.duration * playerEvent.newProgress).toLong())
                }
            }
        }
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        when (playbackState) {
            ExoPlayer.STATE_BUFFERING -> _audioState.value =
                AudioState.Buffering(exoPlayer.currentPosition)

            ExoPlayer.STATE_READY -> _audioState.value =
                AudioState.Ready(exoPlayer.duration)
        }
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        Log.d(
            "AudioHandler",
            "Listener: onIsPlayingChanged called with $isPlaying, exoPlayer.isPlaying: ${exoPlayer.isPlaying}"
        )

        if (isPlaying != previousIsPlaying) {
            previousIsPlaying = isPlaying
            _isPlayingFlow.value = isPlaying  // Yangi: Alohida flow set
            _audioState.value = AudioState.PlayingWithIndex(
                isPlaying = isPlaying,
                mediaItemIndex = exoPlayer.currentMediaItemIndex
            )
            Log.d("AudioHandler", "State updated to PlayingWithIndex($isPlaying)")
        } else {
            Log.d("AudioHandler", "State not updated – no change from previous: $previousIsPlaying")
        }

        if (isPlaying) {
            scope.launch {
                startProgressUpdate()
            }
        } else {
            stopProgressUpdate()
        }
        super.onIsPlayingChanged(isPlaying)
    }

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        val newIndex = exoPlayer.currentMediaItemIndex
        _audioState.value = AudioState.CurrentPlaying(newIndex)
        _isPlayingFlow.value = exoPlayer.isPlaying

        if (exoPlayer.isPlaying) {
            scope.launch {
                startProgressUpdate()
            }
        }
        super.onMediaItemTransition(mediaItem, reason)
    }


    private suspend fun playOrPause() {
        if (isToggling) return
        isToggling = true

        try {
            if (exoPlayer.isPlaying) {
                exoPlayer.pause()
                stopProgressUpdate()
                _isPlayingFlow.value = false  // Yangi: Alohida set
                _audioState.value = AudioState.PlayingWithIndex(
                    isPlaying = false,
                    mediaItemIndex = exoPlayer.currentMediaItemIndex
                )

            } else {
                exoPlayer.playWhenReady = true
                exoPlayer.play()
                _isPlayingFlow.value = true  // Yangi: Alohida set
                _audioState.value = AudioState.PlayingWithIndex(
                    isPlaying = true,
                    mediaItemIndex = exoPlayer.currentMediaItemIndex
                )
                startProgressUpdate()
            }
        } finally {
            isToggling = false
        }
    }

    private suspend fun startProgressUpdate() = job.run {
        job = scope.launch {
            while (true) {
                delay(500)
                _audioState.value = AudioState.Progress(exoPlayer.currentPosition)
            }
        }
    }

    private fun stopProgressUpdate() {
        job?.cancel()
        job = null
        _isPlayingFlow.value = false
        _audioState.value = AudioState.Playing(isPlaying = false)
    }

}