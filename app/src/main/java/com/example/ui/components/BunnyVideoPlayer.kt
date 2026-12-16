package com.example.ui.components

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.remote.VideoUrlHelper
import com.example.ui.theme.LeafGreenContainer
import com.example.ui.theme.LeafGreenSuccess
import kotlinx.coroutines.delay

@Composable
fun BunnyVideoPlayer(
    videoUrl: String,
    videoCompleted: Boolean,
    onProgressUpdate: (watchedSec: Int, completed: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val youtubeVideoId = remember(videoUrl) {
        VideoUrlHelper.extractYouTubeVideoId(videoUrl)
    }

    if (youtubeVideoId != null) {
        YouTubeEmbeddedPlayer(
            youtubeVideoId = youtubeVideoId,
            originalUrl = videoUrl.trim(),
            videoCompleted = videoCompleted,
            onProgressUpdate = onProgressUpdate,
            modifier = modifier
        )
    } else {
        ExoVideoPlayerContent(
            videoUrl = videoUrl,
            videoCompleted = videoCompleted,
            onProgressUpdate = onProgressUpdate,
            modifier = modifier
        )
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun ExoVideoPlayerContent(
    videoUrl: String,
    videoCompleted: Boolean,
    onProgressUpdate: (watchedSec: Int, completed: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnProgress by rememberUpdatedState(onProgressUpdate)

    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var retryCounter by remember { mutableIntStateOf(0) }
    var isCompletedLocally by remember(videoUrl, videoCompleted) { mutableStateOf(videoCompleted) }
    var lastReportedSec by remember(videoUrl) { mutableIntStateOf(0) }

    val isValidUrl = videoUrl.startsWith("https://") && videoUrl.length >= 10

    val exoPlayer = remember(context, videoUrl, retryCounter) {
        ExoPlayer.Builder(context).build().apply {
            if (isValidUrl) {
                setMediaItem(MediaItem.fromUri(videoUrl))
                prepare()
            }
            playWhenReady = false
        }
    }

    // Listen for player errors & completion
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                playbackError = "Video belum dapat diputar (${error.errorCodeName}). Periksa koneksi internet atau URL streaming Bunny Stream / MP4."
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    playbackError = null
                } else if (playbackState == Player.STATE_ENDED && !isCompletedLocally) {
                    isCompletedLocally = true
                    val sec = (exoPlayer.duration / 1000L).toInt().coerceAtLeast(1)
                    latestOnProgress(sec, true)
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Pause automatically on background / lifecycle pause
    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                exoPlayer.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Apply playback speed
    LaunchedEffect(exoPlayer, playbackSpeed) {
        exoPlayer.playbackParameters = PlaybackParameters(playbackSpeed)
    }

    // Poll progress every 2 seconds while player is active; auto-complete at >= 80%
    LaunchedEffect(exoPlayer, videoUrl) {
        while (true) {
            delay(2_000L)
            val durationMs = exoPlayer.duration
            val posMs = exoPlayer.currentPosition
            if (durationMs > 0L && posMs > 0L) {
                val watchedSec = (posMs / 1000L).toInt()
                val reached80 = (posMs.toFloat() / durationMs.toFloat()) >= 0.80f
                if (reached80 && !isCompletedLocally) {
                    isCompletedLocally = true
                    lastReportedSec = watchedSec
                    latestOnProgress(watchedSec, true)
                } else if (watchedSec - lastReportedSec >= 10) {
                    lastReportedSec = watchedSec
                    latestOnProgress(watchedSec, isCompletedLocally)
                }
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF0E1B30))
                .semantics { contentDescription = "Pemutar video tutorial iCourse" }
                .testTag("bunny_video_player")
        ) {
            if (!isValidUrl) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "URL video tutorial belum tersedia untuk bab ini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            } else {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exoPlayer
                            useController = true
                            setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        }
                    },
                    update = { view ->
                        if (view.player != exoPlayer) {
                            view.player = exoPlayer
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (playbackError != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = playbackError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Button(
                        onClick = {
                            playbackError = null
                            retryCounter += 1
                        },
                        modifier = Modifier.testTag("video_retry_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Muat Ulang Video")
                    }
                }
            }
        }

        // Seek -10s / +10s controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    val nextPos = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                    exoPlayer.seekTo(nextPos)
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("video_seek_back_10")
            ) {
                Icon(Icons.Rounded.Replay10, contentDescription = "Mundur 10 detik", modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("-10 Detik")
            }
            OutlinedButton(
                onClick = {
                    val duration = exoPlayer.duration
                    val rawNext = exoPlayer.currentPosition + 10_000L
                    val nextPos = if (duration > 0L) rawNext.coerceAtMost(duration) else rawNext
                    exoPlayer.seekTo(nextPos)
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("video_seek_forward_10")
            ) {
                Icon(Icons.Rounded.Forward10, contentDescription = "Maju 10 detik", modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("+10 Detik")
            }
        }

        // Playback speed selector 0.5x - 2x
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Speed,
                contentDescription = "Kecepatan putar video",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            listOf(
                0.5f to "0.5x",
                0.75f to "0.75x",
                1.0f to "1x",
                1.25f to "1.25x",
                1.5f to "1.5x",
                2.0f to "2x"
            ).forEach { (speed, label) ->
                FilterChip(
                    selected = playbackSpeed == speed,
                    onClick = { playbackSpeed = speed },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("video_speed_$label")
                )
            }
        }

        if (isCompletedLocally) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = LeafGreenContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = LeafGreenSuccess,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Video selesai ditonton! Bintang belajar telah dicatat.",
                        style = MaterialTheme.typography.labelMedium,
                        color = LeafGreenSuccess
                    )
                }
            }
        }
    }
}
