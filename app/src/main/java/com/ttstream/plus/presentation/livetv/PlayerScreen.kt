package com.ttstream.plus.presentation.livetv

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.ui.components.LoadingIndicator
import java.net.URLDecoder

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun PlayerScreen(
    streamUrl: String,
    channelName: String,
    navController: NavController
) {
    val context = LocalContext.current
    var isPlayerReady by remember { mutableStateOf(false) }

    val decodedUrl = remember(streamUrl) {
        URLDecoder.decode(streamUrl, "UTF-8")
    }
    val decodedName = remember(channelName) {
        URLDecoder.decode(channelName, "UTF-8")
    }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    if (state == Player.STATE_READY) isPlayerReady = true
                }
            })
        }
    }

    LaunchedEffect(decodedUrl) {
        exoPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(decodedUrl)))
        exoPlayer.prepare()
        exoPlayer.play()
    }

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(TTColors.TitaniumBg),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = true
                }
            },
            modifier = Modifier.fillMaxSize()
        )
        if (!isPlayerReady) LoadingIndicator()
    }
}
