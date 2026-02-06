package uz.gita.groovifymusic.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.HorizontalDivider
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
fun MusicItemPreview() {
    MusicItem(
        music = MusicData(
            id = 1,
            title = "Example Song",
            artist = "Artist Name",
            data = "https://example.com/song.mp3",
            imageUrl = "https://example.com/image.jpg",
            duration = "3:45",
        ),
        onClick = {}
    )
}

@Composable
fun MusicItem(music: MusicData, onClick: () -> Unit) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.LightGray, shape = RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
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
                        .size(64.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(   
                    text = music.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(music.artist, fontSize = 12.sp, color = Color.Gray)
            }

            IconButton(modifier = Modifier
                .padding(bottom = 24.dp),
                onClick = { /* menu */ }) {
                Icon(Icons.Default.MoreVert, contentDescription = null)
            }
        }

        HorizontalDivider(
            modifier = Modifier
                .height(2.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(Color(0xFF27CDC2))
        )
    }
}
