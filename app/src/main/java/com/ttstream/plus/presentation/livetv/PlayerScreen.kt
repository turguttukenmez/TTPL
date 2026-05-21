package com.ttstream.plus.presentation.livetv

import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController
import com.ttstream.plus.core.designsystem.TTColors

// ExoPlayer tabanlı video oynatıcı ekranı
@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    channelId    : Long,
    navController: NavController
) {
    val context = LocalContext.current

    // ExoPlayer örneği oluştur
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build()
    }

    // channelId ile URL'yi gerçek uygulamada ViewModel'den alın
    // Şimdilik placeholder URL
    LaunchedEffect(channelId) {
        val placeholderUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
        exoPlayer.setMediaItem(MediaItem.fromUri(placeholderUrl))
        exoPlayer.prepare()
        exoPlayer.play()
    }

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TTColors.TitaniumBg),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player          = exoPlayer
                    layoutParams    = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    useController   = true
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}