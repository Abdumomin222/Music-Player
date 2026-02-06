package uz.gita.groovifymusic.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import uz.gita.groovifymusic.R
import uz.gita.groovifymusic.data.model.MusicData

@Composable
@Preview(showBackground = true)
fun NowPlayingBarPreview() {
    NowPlayingBar(
        music = MusicData(
            id = 1,
            title = "Example Song",
            artist = "Artist Name",
            data = "https://example.com/song.mp3",
            duration = "3:45",
            imageUrl = "R.drawable.img"
        )
    )
}

@Composable
fun NowPlayingBar(
    music: MusicData,
    isPlaying: Boolean = false,
    onItemClick: () -> Unit = {},
    onPrevClick: () -> Unit = {},
    onPlayPauseClick: () -> Unit = {},
    onNextClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(Color(0xFF27CDC2))
                .padding(8.dp)
                .clickable(
                    onClick = onItemClick
                ),
            verticalAlignment = Alignment.CenterVertically
        )
        {
            val listOf = listOf(
                R.drawable.img_1,
                R.drawable.img_6,
                R.drawable.img_3,
                R.drawable.img_4,
                R.drawable.img_5,
            )
            val image = listOf.random()
            AsyncImage(
                model = ImageRequest.Builder(context = LocalContext.current)
                    .data(music.imageUrl)
                    .crossfade(true)
                    .error(image)
                    .placeholder(image)
                    .build(),
                contentDescription = music.title,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    music.title, color = Color.White, fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(music.artist, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            }

            IconButton(onClick = onPrevClick) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    painter = painterResource(id = R.drawable.left),
                    contentDescription = null,
                    tint = Color.White
                )
            }
            IconButton(onClick = onPlayPauseClick) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    painter = if (isPlaying) painterResource(id = R.drawable.pause) else painterResource(
                        id = R.drawable.play_button
                    ),
                    contentDescription = null,
                    tint = Color.White
                )
            }

            IconButton(onClick = onNextClick) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    painter = painterResource(id = R.drawable.next),
                    contentDescription = null,
                    tint = Color.White
                )
            }
        }
    }
}