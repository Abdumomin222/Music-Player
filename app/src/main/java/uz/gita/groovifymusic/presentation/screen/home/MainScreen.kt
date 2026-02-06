package uz.gita.groovifymusic.presentation.screen.home

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.hilt.getViewModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import org.orbitmvi.orbit.compose.collectAsState
import uz.gita.groovifymusic.activity.ui.theme.GroovifyMusicTheme
import uz.gita.groovifymusic.component.MusicItem
import uz.gita.groovifymusic.component.NowPlayingBar
import uz.gita.groovifymusic.data.model.MusicData
import uz.gita.groovifymusic.presentation.screen.home.mvi.MainScreenContract
import uz.gita.groovifymusic.presentation.screen.home.mvi.MainScreenViewModel
import uz.gita.groovifymusic.presentation.screen.music_detail.MusicDetailScreen
import uz.gita.groovifymusic.utils._currentAudioFlow

class MainScreen : Screen {

    @Composable
    override fun Content() {
        val viewModel: MainScreenContract.ViewModel = getViewModel<MainScreenViewModel>()
        val uiState = viewModel.collectAsState().value
        val currentAudio = _currentAudioFlow.collectAsState().value

        val isPlayingState = viewModel.handler.isPlayingFlow.collectAsState().value



        LaunchedEffect(Unit) {
            viewModel.onEventDispatcher(MainScreenContract.Intent.LoadData)
        }
        GroovifyMusicTheme {
            MainScreenContent(
                musicList = uiState.musicList,
                currentAudio = currentAudio,
                viewModel = viewModel,
                isPlaying = isPlayingState,
                onPlayClick = { music ->
                    val index = uiState.musicList.indexOf(music)
                    if (index != -1) {
                        viewModel.onEventDispatcher(MainScreenContract.Intent.PlayMusic(index))
                    }
                },

                )
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun HomeScreenContentPreview() {
    MainScreenContent(
        musicList = emptyList(),
        currentAudio = null,
        viewModel = null,
        isPlaying = false,
        onPlayClick = {}
    )
}


@Composable
private fun MainScreenContent(
    musicList: List<MusicData>,
    currentAudio: MusicData?,
    viewModel: MainScreenContract.ViewModel?,
    isPlaying: Boolean,
    onPlayClick: (MusicData) -> Unit,
) {
    val navigator = LocalNavigator.currentOrThrow

    Log.d("TAG", "MainScreenContent: ${musicList.firstOrNull()?.duration}")
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFD7E1E8), Color(0xFF27CDC2))
                )
            )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Groovify Music", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                        color = Color(0xFF27CDC2)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val scrollState = rememberScrollState()
                }
            },
            bottomBar = {
                currentAudio?.let { audio ->
                    val currentIndex = musicList.indexOf(audio)
                    NowPlayingBar(
                        music = audio,
                        isPlaying = isPlaying,
                        onItemClick = { navigator.push(MusicDetailScreen(currentIndex)) },
                        onPrevClick = {
                            viewModel?.onEventDispatcher(MainScreenContract.Intent.Prev)
                        },
                        onPlayPauseClick = {
                            viewModel?.onEventDispatcher(MainScreenContract.Intent.PlayPause)
                        },
                        onNextClick = {
                            viewModel?.onEventDispatcher(MainScreenContract.Intent.Next)
                        }
                    )
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(Color.White),
            ) {
                items(musicList) { music ->
                    MusicItem(music = music, onClick = { onPlayClick(music) })
                }
            }
        }
    }
}


