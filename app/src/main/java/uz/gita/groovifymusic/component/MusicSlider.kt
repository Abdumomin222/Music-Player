package uz.gita.groovifymusic.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.gita.groovifymusic.utils.formatTime

@Composable
fun MusicSlider(
    currentPosition: Long,
    duration: Long,
    sliderPosition: Float,
    onSeek: (Float) -> Unit
) {
    var localSliderPosition by remember { mutableStateOf(sliderPosition) }
    var isUserDragging by remember { mutableStateOf(false) }

    LaunchedEffect(currentPosition) {
        if (!isUserDragging) {
            localSliderPosition = currentPosition.toFloat()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp)
    ) {
        Slider(
            value = localSliderPosition,
            onValueChange = {
                isUserDragging = true
                localSliderPosition = it
            },
            onValueChangeFinished = {
                isUserDragging = false
                onSeek(localSliderPosition)
            },
            valueRange = 0f..if (duration > 0) duration.toFloat() else 1f,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color.Gray
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatTime(localSliderPosition.toLong()),
                color = Color.Gray,
                fontSize = 12.sp
            )
            Text(
                text = formatTime(duration.toLong()),
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
    }
}
