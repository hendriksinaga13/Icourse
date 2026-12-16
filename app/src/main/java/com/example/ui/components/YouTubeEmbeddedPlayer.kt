package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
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
import com.example.ui.theme.LeafGreenContainer
import com.example.ui.theme.LeafGreenSuccess

private const val YOUTUBE_EMBED_ORIGIN = "https://gen-lang-client-0926446594.firebaseapp.com"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeEmbeddedPlayer(
    youtubeVideoId: String,
    originalUrl: String,
    videoCompleted: Boolean,
    onProgressUpdate: (watchedSec: Int, completed: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnProgress by rememberUpdatedState(onProgressUpdate)

    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var playerErrorCode by remember { mutableStateOf<Int?>(null) }
    var reloadCounter by remember { mutableIntStateOf(0) }
    var isPlayerReady by remember(youtubeVideoId, reloadCounter) { mutableStateOf(false) }
    var isCompletedLocally by remember(youtubeVideoId, videoCompleted) { mutableStateOf(videoCompleted) }
    var lastReportedSec by remember(youtubeVideoId) { mutableIntStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val embedHtml = remember(youtubeVideoId) {
        buildYouTubeIframeHtml(youtubeVideoId)
    }

    val bridge = remember(youtubeVideoId, reloadCounter) {
        object {
            @JavascriptInterface
            fun onProgress(currentSec: Int, durationSec: Int) {
                if (durationSec <= 0 || currentSec <= 0) return
                val ratio = currentSec.toFloat() / durationSec.toFloat()
                if (ratio >= 0.80f && !isCompletedLocally) {
                    isCompletedLocally = true
                    lastReportedSec = currentSec
                    latestOnProgress(currentSec, true)
                } else if (currentSec - lastReportedSec >= 10) {
                    lastReportedSec = currentSec
                    latestOnProgress(currentSec, isCompletedLocally)
                }
            }

            @JavascriptInterface
            fun onEnded(durationSec: Int) {
                val safeSec = durationSec.coerceAtLeast(lastReportedSec).coerceAtLeast(1)
                if (!isCompletedLocally) {
                    isCompletedLocally = true
                    lastReportedSec = safeSec
                    latestOnProgress(safeSec, true)
                }
            }

            @JavascriptInterface
            fun onPlayerError(code: Int) {
                playerErrorCode = code
            }

            @JavascriptInterface
            fun onPlayerReady() {
                playerErrorCode = null
                isPlayerReady = true
            }
        }
    }

    LaunchedEffect(webViewRef, playbackSpeed, isPlayerReady) {
        webViewRef?.evaluateJavascript(
            "if (window.setIcourseYtRate) window.setIcourseYtRate($playbackSpeed);",
            null
        )
    }

    DisposableEffect(lifecycleOwner, webViewRef) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                webViewRef?.evaluateJavascript(
                    "if (window.pauseIcourseYt) window.pauseIcourseYt();",
                    null
                )
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(youtubeVideoId, reloadCounter) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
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
                .semantics { contentDescription = "Pemutar video YouTube iCourse" }
                .testTag("youtube_video_player")
        ) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(android.graphics.Color.parseColor("#0E1B30"))
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        webChromeClient = WebChromeClient()
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val target = request?.url ?: return false
                                val host = target.host?.lowercase().orEmpty()
                                val isAllowedEmbed =
                                    host.endsWith("youtube.com") ||
                                        host.endsWith("youtube-nocookie.com") ||
                                        host.endsWith("firebaseapp.com") ||
                                        host.endsWith("googlevideo.com") ||
                                        host.endsWith("ytimg.com")
                                if (!isAllowedEmbed && target.scheme == "https") {
                                    runCatching {
                                        ctx.startActivity(Intent(Intent.ACTION_VIEW, target))
                                    }
                                    return true
                                }
                                return false
                            }
                        }
                        addJavascriptInterface(bridge, "IcourseYtBridge")
                        loadDataWithBaseURL(
                            "$YOUTUBE_EMBED_ORIGIN/",
                            embedHtml,
                            "text/html",
                            "UTF-8",
                            null
                        )
                        webViewRef = this
                    }
                },
                update = { view ->
                    if (view.tag != "$youtubeVideoId:$reloadCounter") {
                        view.tag = "$youtubeVideoId:$reloadCounter"
                        view.loadDataWithBaseURL(
                            "$YOUTUBE_EMBED_ORIGIN/",
                            embedHtml,
                            "text/html",
                            "UTF-8",
                            null
                        )
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (playerErrorCode != null) {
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
                        text = "Video YouTube tidak dapat disematkan di pemutar (kode $playerErrorCode) atau koneksi sedang terganggu. Anda tetap dapat membukanya di aplikasi YouTube.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                playerErrorCode = null
                                reloadCounter += 1
                            },
                            modifier = Modifier.testTag("youtube_retry_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Muat Ulang")
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(originalUrl))
                                    )
                                }
                            },
                            modifier = Modifier.testTag("youtube_open_external_error_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Buka di YouTube")
                        }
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
                    webViewRef?.evaluateJavascript(
                        "if (window.seekIcourseYt) window.seekIcourseYt(-10);",
                        null
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("youtube_seek_back_10")
            ) {
                Icon(Icons.Rounded.Replay10, contentDescription = "Mundur 10 detik", modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("-10 Detik")
            }
            OutlinedButton(
                onClick = {
                    webViewRef?.evaluateJavascript(
                        "if (window.seekIcourseYt) window.seekIcourseYt(10);",
                        null
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("youtube_seek_forward_10")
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
                    onClick = {
                        playbackSpeed = speed
                        webViewRef?.evaluateJavascript(
                            "if (window.setIcourseYtRate) window.setIcourseYtRate($speed);",
                            null
                        )
                    },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("youtube_speed_$label")
                )
            }
        }

        OutlinedButton(
            onClick = {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(originalUrl)))
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("youtube_open_external_button")
        ) {
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Buka Video di YouTube")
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

private fun buildYouTubeIframeHtml(videoId: String): String {
    val safeId = videoId.replace("[^a-zA-Z0-9_-]".toRegex(), "")
    return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
          <style>
            html, body { margin: 0; padding: 0; width: 100%; height: 100%; background: #0E1B30; overflow: hidden; }
            #player { width: 100%; height: 100%; }
          </style>
        </head>
        <body>
          <div id="player"></div>
          <script src="https://www.youtube.com/iframe_api"></script>
          <script>
            var ytPlayer = null;
            var pollTimer = null;
            var pendingRate = 1.0;

            function applyPendingRate() {
              if (ytPlayer && ytPlayer.setPlaybackRate) {
                try {
                  ytPlayer.setPlaybackRate(Number(pendingRate) || 1.0);
                } catch (err) {}
              }
            }

            function onYouTubeIframeAPIReady() {
              ytPlayer = new YT.Player('player', {
                width: '100%',
                height: '100%',
                videoId: '$safeId',
                playerVars: {
                  playsinline: 1,
                  rel: 0,
                  modestbranding: 1,
                  origin: '$YOUTUBE_EMBED_ORIGIN'
                },
                events: {
                  onReady: function() {
                    applyPendingRate();
                    if (window.IcourseYtBridge) window.IcourseYtBridge.onPlayerReady();
                  },
                  onStateChange: function(e) {
                    if (e.data === YT.PlayerState.PLAYING) {
                      applyPendingRate();
                      if (!pollTimer) {
                        pollTimer = setInterval(function() {
                          if (ytPlayer && ytPlayer.getCurrentTime && ytPlayer.getDuration && window.IcourseYtBridge) {
                            var cur = Math.floor(ytPlayer.getCurrentTime() || 0);
                            var dur = Math.floor(ytPlayer.getDuration() || 0);
                            window.IcourseYtBridge.onProgress(cur, dur);
                          }
                        }, 2000);
                      }
                    } else {
                      if (pollTimer) { clearInterval(pollTimer); pollTimer = null; }
                      if (e.data === YT.PlayerState.ENDED && ytPlayer && ytPlayer.getDuration && window.IcourseYtBridge) {
                        window.IcourseYtBridge.onEnded(Math.floor(ytPlayer.getDuration() || 1));
                      }
                    }
                  },
                  onError: function(e) {
                    if (window.IcourseYtBridge) window.IcourseYtBridge.onPlayerError(e.data || -1);
                  }
                }
              });
            }
            window.pauseIcourseYt = function() {
              if (ytPlayer && ytPlayer.pauseVideo) ytPlayer.pauseVideo();
            };
            window.setIcourseYtRate = function(rate) {
              pendingRate = Number(rate) || 1.0;
              applyPendingRate();
            };
            window.seekIcourseYt = function(deltaSec) {
              if (ytPlayer && ytPlayer.getCurrentTime && ytPlayer.seekTo) {
                var cur = Number(ytPlayer.getCurrentTime() || 0);
                var dur = Number((ytPlayer.getDuration && ytPlayer.getDuration()) || 0);
                var next = Math.max(0, cur + Number(deltaSec || 0));
                if (dur > 0) next = Math.min(dur, next);
                ytPlayer.seekTo(next, true);
              }
            };
          </script>
        </body>
        </html>
    """.trimIndent()
}
