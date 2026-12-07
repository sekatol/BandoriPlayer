package org.sekatol.bandoriplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import org.sekatol.bandoriplayer.ui.theme.BandoriPlayerTheme
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BandoriPlayerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AudioPlaybackScreen(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.background)
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun AudioPlaybackScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val pool = remember {
        MediaPlayerPool(context.applicationContext)
    }
    var speed by rememberSaveable { mutableFloatStateOf(1f) }
    var pitch by rememberSaveable { mutableFloatStateOf(1f) }

    DisposableEffect(Unit) {
        onDispose { pool.release() }
    }

    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(AudioLibrary.tracks, key = { it.id }) { track ->
                AudioCard(
                    audioTrack = track,
                    onPlayMs = { offsetMs, repeat -> pool.play(track.resId, offsetMs, repeat, speed, pitch) }
                )
            }
        }
        SpeedSlider(speed, { speed = it })
        PitchSlider(pitch, { pitch = it })
        Button(
            onClick = {
                pool.stopAll()
            },
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text("■ 停止所有")
        }
    }
}

private const val SPEED_MIN = 0.1f
private const val SPEED_MAX = 5.0f
private const val SPEED_STEP = 0.1f
private val SPEED_STEPS = ((SPEED_MAX - SPEED_MIN) / SPEED_STEP).roundToInt() - 1

/** 把任意浮点值吸附到 0.1 的整数倍，避免 0.30000004 这种毛刺 */
private fun snapDecimal(v: Float): Float =
    ((v * 10f).roundToInt() / 10f).coerceIn(SPEED_MIN, SPEED_MAX)

@Composable
fun SpeedSlider(speed: Float, onSpeedChange: (Float) -> Unit) {
    Row(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "速率 ${String.format(Locale.US, "%.1f", snapDecimal(speed))}",
            modifier = Modifier
                .widthIn(min = 72.dp)        // 固定宽度，防止 0.1 ↔ 10.0 让滑块左右跳
                .padding(end = 16.dp)
        )
        Slider(
            value = snapDecimal(speed),
            onValueChange = { onSpeedChange(snapDecimal(it)) },   // 存进去的就是 x.x
            valueRange = SPEED_MIN..SPEED_MAX,
            steps = SPEED_STEPS,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent,
            )
        )
    }
}

@Composable
fun PitchSlider(pitch: Float, onPitchChange: (Float) -> Unit) {
    Row(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "音调 ${String.format(Locale.US, "%.1f", snapDecimal(pitch))}",
            modifier = Modifier
                .widthIn(min = 72.dp)        // 固定宽度，防止 0.1 ↔ 10.0 让滑块左右跳
                .padding(end = 16.dp)
        )
        Slider(
            value = snapDecimal(pitch),
            onValueChange = { onPitchChange(snapDecimal(it)) },   // 存进去的就是 x.x
            valueRange = SPEED_MIN..SPEED_MAX,
            steps = SPEED_STEPS,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent,
            )
        )
    }
}

@Composable
fun AudioCard(audioTrack: AudioTrack, onPlayMs: (Long, Boolean) -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(16.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(audioTrack.title, style = MaterialTheme.typography.titleLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        modifier = Modifier.padding(start = 8.dp),
                        onClick = {
                            onPlayMs(0L, false)
                        }
                    ) {
                        Text("▶")
                    }
                    Button(
                        modifier = Modifier.padding(start = 8.dp),
                        onClick = {
                            onPlayMs(0L, true)
                        }
                    ) {
                        Text("∞")
                    }
                }
            }
            HorizontalDivider()
            Text("定位到...", modifier = Modifier.padding(top = 8.dp), fontStyle = FontStyle.Italic, style = MaterialTheme.typography.labelSmall)
            FlowRow(modifier = Modifier.padding(top = 8.dp)) {
                audioTrack.bookmarks.forEach { bookmark ->
                    Button(
                        onClick = {
                            onPlayMs(bookmark.positionMs, false)
                        },
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Text(bookmark.label)
                    }
                }
            }
        }
    }
}
