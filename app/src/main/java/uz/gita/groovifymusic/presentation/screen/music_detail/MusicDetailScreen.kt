package uz.gita.groovifymusic.presentation.screen.music_detail

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.hilt.getViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import org.orbitmvi.orbit.compose.collectAsState
import uz.gita.groovifymusic.R
import uz.gita.groovifymusic.activity.ui.theme.GroovifyMusicTheme
import uz.gita.groovifymusic.data.model.MusicData
import uz.gita.groovifymusic.domain.models.AudioState
import uz.gita.groovifymusic.presentation.screen.music_detail.mvi.MusicDetailScreenContract
import uz.gita.groovifymusic.presentation.screen.music_detail.mvi.MusicDetailScreenViewModel

class MusicDetailScreen(private val index: Int) : Screen {
    @Composable
    override fun Content() {
        val viewModel: MusicDetailScreenContract.ViewModel =
            getViewModel<MusicDetailScreenViewModel>()
        val uiState = viewModel.collectAsState().value

        val audioState = viewModel.audioServiceHandler.audioState.collectAsState().value
        val isPlayingState = viewModel.audioServiceHandler.isPlayingFlow.collectAsState().value


        LaunchedEffect(Unit) {
            viewModel.onEventDispatcher(MusicDetailScreenContract.Intent.LoadData(index = index))
        }

        GroovifyMusicTheme {
            uiState.musicData?.let { musicData ->
                MusicDetailScreenContent(
                    musicData = musicData,
                    audioState = audioState,
                    isPlaying = isPlayingState,
                    state = uiState,
                    onEventDispatcher = viewModel::onEventDispatcher
                )
            }
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MusicDetailScreenContent(
    musicData: MusicData,
    audioState: AudioState,
    isPlaying: Boolean,
    state: MusicDetailScreenContract.UIState,
    onEventDispatcher: (MusicDetailScreenContract.Intent) -> Unit = {}
) {

    val context = LocalContext.current


    val stateDuration = (audioState as? AudioState.Ready)?.duration ?: 0L
    val fallbackDuration = try {

        val msFromString = musicData.duration.toLongOrNull() ?: 0L
        if (msFromString > 0) msFromString
        else {
            val parts = musicData.duration.split(":")
            if (parts.size == 2) {
                val mins = parts[0].toIntOrNull() ?: 0
                val secs = parts[1].toIntOrNull() ?: 0
                (mins * 60 + secs) * 1000L
            } else 0L
        }
    } catch (e: Exception) {
        Log.e("MusicDetail", "Fallback error: ${e.message}")
        0L
    }
    val duration = if (stateDuration > 0) stateDuration else fallbackDuration

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFD7E1E8), Color(0xFF27CDC2))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            val listOf = listOf(
                R.drawable.img_1,
                R.drawable.img_6,
                R.drawable.img_3,
                R.drawable.img_4,
                R.drawable.img_5,
            )
            val image = listOf.random()
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(musicData.imageUrl)
                    .crossfade(true)
                    .error(image)
                    .placeholder(image)
                    .build(),
                contentDescription = null,
                modifier = Modifier
                    .size(180.dp)
                    .clip(RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = musicData.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = musicData.artist,
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.weight(1f))


            var localProgress by remember { mutableFloatStateOf(state.progress.toFloat()) }

            LaunchedEffect(musicData.id) {
                localProgress = 0f
            }
            LaunchedEffect(state.progress) {
                localProgress = state.progress.toFloat()
            }

            Slider(
                value = if (state.duration > 0) localProgress / state.duration.toFloat() else 0f,
                onValueChange = { newValue ->
                    localProgress = (newValue * state.duration).toFloat()
                },
                onValueChangeFinished = {
                    onEventDispatcher(
                        MusicDetailScreenContract.Intent.UpdateProgress(localProgress.toLong())
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 0.dp),
                colors = androidx.compose.material3.SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.White,
                    inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                ),
                thumb = {
                    Box(
                        modifier = Modifier
                            .size(15.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White)
                    )
                },
                track = { sliderPositions ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color.White, Color(0xFF989898))
                                )
                            )
                    )
                }
            )


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = formatTime(state.progress), color = Color.Gray, fontSize = 12.sp)
                Text(text = formatTime(duration), color = Color.Gray, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(28.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            )
            {
//                IconButton(onClick = { /* shuffle */ }) {
//                    Icon(
//                        imageVector = Icons.Default.PlayArrow,
//                        contentDescription = "Shuffle",
//                        tint = Color.White
//                    )
//                }

                IconButton(onClick = { onEventDispatcher(MusicDetailScreenContract.Intent.Prev) }) {
                    Icon(
                        painter = painterResource(R.drawable.next),
                        contentDescription = "Previous",
                        tint = Color.White,
                        modifier = Modifier
                            .size(24.dp)
                            .rotate(180f)
                    )
                }

                IconButton(
                    onClick = {
                        Log.d("BBB", "PlayPause clicked – current isPlaying: $isPlaying")
                        onEventDispatcher(
                            MusicDetailScreenContract.Intent.PlayPause
                        )
                    },
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    Icon(
                        painter = if (state.isPlaying) painterResource(R.drawable.pause) else painterResource(
                            R.drawable.play_button
                        ),
                        contentDescription = "Play",
                        tint = Color(0xFF27CDC2),
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(onClick = { onEventDispatcher(MusicDetailScreenContract.Intent.Next) }) {
                    Icon(
                        painter = painterResource(R.drawable.next),
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

internal fun formatTime(ms: Long): String {
    val seconds = (ms / 1000).toInt()
    val minutes = seconds / 60
    val secs = seconds % 60
    return String.format("%d:%02d", minutes, secs)
}
