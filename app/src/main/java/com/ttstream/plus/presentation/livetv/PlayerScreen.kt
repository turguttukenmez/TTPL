package com.ttstream.plus.presentation.livetv

import android.app.PictureInPictureParams
import android.net.Uri
import android.os.Build
import android.util.Rational
import android.view.KeyEvent
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.ui.components.ChannelLogo
import com.ttstream.plus.core.utils.toFormattedTime
import com.ttstream.plus.domain.model.Channel
import kotlinx.coroutines.delay
import java.net.URLDecoder

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    streamUrl   : String,
    channelName : String = "",
    onBack      : () -> Unit = {},
    viewModel   : LiveTvViewModel = hiltViewModel()
) {
    val context     = LocalContext.current
    val decodedUrl  = remember(streamUrl)   { URLDecoder.decode(streamUrl,   "UTF-8") }
    val decodedName = remember(channelName) { URLDecoder.decode(channelName, "UTF-8") }

    val uiState     by viewModel.uiState.collectAsState()
    val allChannels  = uiState.filteredChannels

    // Şu an oynatılan kanalın index'i
    var currentIndex by remember(decodedUrl, allChannels) {
        mutableStateOf(allChannels.indexOfFirst { it.streamUrl == decodedUrl }.coerceAtLeast(0))
    }
    val currentChannel: Channel? = allChannels.getOrNull(currentIndex)

    // Aktif oynatılacak URL (kanal değişince güncellenir)
    var activeUrl  by remember { mutableStateOf(decodedUrl) }
    var activeName by remember { mutableStateOf(decodedName) }

    // ExoPlayer
    val exoPlayer = remember {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("TT Stream+ / Android TV")
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(20_000)
            .setAllowCrossProtocolRedirects(true)
        val dsFactory = DefaultDataSource.Factory(context, httpFactory)
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dsFactory))
            .build()
    }

    var isPlaying    by remember { mutableStateOf(true) }
    var isBuffering  by remember { mutableStateOf(true) }
    var isError      by remember { mutableStateOf(false) }
    var errorMsg     by remember { mutableStateOf("") }
    var showControls by remember { mutableStateOf(true) }
    var showChannelList by remember { mutableStateOf(false) }
    var position     by remember { mutableStateOf(0L) }
    var duration     by remember { mutableStateOf(0L) }
    var isLive       by remember { mutableStateOf(false) }

    // Kontrol otomatik gizleme
    LaunchedEffect(showControls) {
        if (showControls && !showChannelList) {
            delay(4_000)
            showControls = false
        }
    }

    // Pozisyon güncelleme
    LaunchedEffect(exoPlayer) {
        while (true) {
            position = exoPlayer.currentPosition
            duration = exoPlayer.duration.coerceAtLeast(0L)
            isLive   = exoPlayer.isCurrentMediaItemDynamic
            delay(500)
        }
    }

    // Player listener
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = state == Player.STATE_BUFFERING
            }
            override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
            override fun onPlayerError(error: PlaybackException) {
                isError  = true
                errorMsg = error.message ?: "Playback error"
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    // URL değişince yükle
    LaunchedEffect(activeUrl) {
        isError     = false
        isBuffering = true
        try {
            exoPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(activeUrl)))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        } catch (e: Exception) {
            isError  = true
            errorMsg = e.message ?: "Invalid URL"
        }
    }

    // Kanal değiştirme fonksiyonları
    fun switchToIndex(index: Int) {
        val ch = allChannels.getOrNull(index) ?: return
        currentIndex = index
        activeUrl    = ch.streamUrl
        activeName   = ch.name
        showChannelList = false
        showControls    = true
    }

    fun previousChannel() { if (currentIndex > 0) switchToIndex(currentIndex - 1) }
    fun nextChannel()     { if (currentIndex < allChannels.lastIndex) switchToIndex(currentIndex + 1) }

    // PiP fonksiyonu
    fun enterPip() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val activity = context as? android.app.Activity ?: return
            val params   = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            activity.enterPictureInPictureMode(params)
        }
    }

    DisposableEffect(Unit) { onDispose { exoPlayer.release() } }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    val listState = rememberLazyListState()
    // Kanal listesi açılınca mevcut kanala scroll et
    LaunchedEffect(showChannelList, currentIndex) {
        if (showChannelList && allChannels.isNotEmpty()) {
            listState.animateScrollToItem(currentIndex.coerceAtLeast(0))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (event.nativeKeyEvent.action != KeyEvent.ACTION_DOWN) return@onKeyEvent false
                when (event.nativeKeyEvent.keyCode) {
                    KeyEvent.KEYCODE_DPAD_CENTER,
                    KeyEvent.KEYCODE_ENTER -> {
                        showControls = !showControls
                        true
                    }
                    KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                        showControls = true; true
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        if (!isLive) exoPlayer.seekTo(exoPlayer.currentPosition + 10_000)
                        showControls = true; true
                    }
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        if (!isLive) exoPlayer.seekTo((exoPlayer.currentPosition - 10_000).coerceAtLeast(0))
                        showControls = true; true
                    }
                    KeyEvent.KEYCODE_DPAD_UP -> {
                        previousChannel(); true
                    }
                    KeyEvent.KEYCODE_DPAD_DOWN -> {
                        nextChannel(); true
                    }
                    KeyEvent.KEYCODE_BACK,
                    KeyEvent.KEYCODE_ESCAPE -> {
                        when {
                            showChannelList -> { showChannelList = false; true }
                            else            -> { onBack(); true }
                        }
                    }
                    else -> false
                }
            }
    ) {
        // Video yüzeyi
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player        = exoPlayer
                    useController = false
                    resizeMode    = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    layoutParams  = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Buffering
        if (isBuffering && !isError) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = TTColors.EmeraldPrimary, strokeWidth = 3.dp, modifier = Modifier.size(52.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(activeName.ifEmpty { "Loading..." }, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Hata
        if (isError) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Filled.ErrorOutline, "Error", tint = TTColors.ErrorRed, modifier = Modifier.size(52.dp))
                    Text("Playback Error", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(errorMsg, color = TTColors.TextSecondary, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PlayerChip("↻ Retry") { isError = false; exoPlayer.prepare(); exoPlayer.play() }
                        PlayerChip("◀ Previous", TTColors.TitaniumCard) { previousChannel() }
                        PlayerChip("Next ▶", TTColors.TitaniumCard)     { nextChannel() }
                        PlayerChip("✕ Back", TTColors.TitaniumSurface2)  { onBack() }
                    }
                }
            }
        }

        // Kontrol overlay
        AnimatedVisibility(
            visible  = showControls && !isError,
            enter    = fadeIn(),
            exit     = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(
                            Color.Black.copy(0.75f), Color.Transparent,
                            Color.Transparent, Color.Black.copy(0.9f)
                        ))
                    )
            ) {
                // Üst bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    currentChannel?.let {
                        ChannelLogo(logoUrl = it.logoUrl, channelName = it.name, size = 36.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            activeName.ifEmpty { "Live TV" },
                            color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1
                        )
                        if (isLive) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(7.dp).clip(CircleShape).background(TTColors.ErrorRed))
                                Spacer(Modifier.width(5.dp))
                                Text("LIVE", color = TTColors.ErrorRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    // Kanal numarası
                    if (allChannels.isNotEmpty()) {
                        Text(
                            "${currentIndex + 1} / ${allChannels.size}",
                            color = Color.White.copy(0.6f), fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                    }
                    // PiP butonu
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        IconButton(onClick = { enterPip() }) {
                            Icon(Icons.Filled.PictureInPicture, "PiP", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                    // Kanal listesi butonu
                    IconButton(onClick = { showChannelList = !showChannelList }) {
                        Icon(Icons.Filled.List, "Channel List", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(System.currentTimeMillis().toFormattedTime(), color = Color.White.copy(0.7f), fontSize = 13.sp)
                }

                // Alt bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                ) {
                    if (!isLive && duration > 0) {
                        LinearProgressIndicator(
                            progress    = { (position.toFloat() / duration).coerceIn(0f, 1f) },
                            modifier    = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
                            color       = TTColors.EmeraldPrimary,
                            trackColor  = Color.White.copy(0.25f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(formatMs(position), color = Color.White, fontSize = 12.sp)
                            Text(formatMs(duration), color = Color.White.copy(0.55f), fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Kontrol butonları
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        // Önceki kanal
                        IconButton(
                            onClick  = { previousChannel() },
                            enabled  = currentIndex > 0,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.SkipPrevious, "Previous",
                                tint     = if (currentIndex > 0) Color.White else Color.White.copy(0.3f),
                                modifier = Modifier.size(30.dp))
                        }

                        Spacer(Modifier.width(8.dp))

                        if (!isLive) {
                            IconButton(
                                onClick  = { exoPlayer.seekTo((position - 10_000).coerceAtLeast(0)) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.Replay10, "Rewind", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                        }

                        // Play / Pause
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(TTColors.EmeraldPrimary)
                        ) {
                            IconButton(onClick = {
                                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            }) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint     = TTColors.TitaniumBg,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }

                        if (!isLive) {
                            Spacer(Modifier.width(8.dp))
                            IconButton(
                                onClick  = { exoPlayer.seekTo(position + 10_000) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.Forward10, "Forward", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        // Sonraki kanal
                        IconButton(
                            onClick  = { nextChannel() },
                            enabled  = currentIndex < allChannels.lastIndex,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.SkipNext, "Next",
                                tint     = if (currentIndex < allChannels.lastIndex) Color.White else Color.White.copy(0.3f),
                                modifier = Modifier.size(30.dp))
                        }

                        Spacer(Modifier.width(24.dp))

                        // Ses
                        IconButton(onClick = { exoPlayer.volume = if (exoPlayer.volume > 0) 0f else 1f }) {
                            Icon(
                                imageVector = if (exoPlayer.volume > 0) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                                contentDescription = "Volume",
                                tint     = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        // Kanal listesi side panel
        AnimatedVisibility(
            visible  = showChannelList,
            enter    = fadeIn(),
            exit     = fadeOut(),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Box(
                modifier = Modifier
                    .width(280.dp)
                    .fillMaxHeight()
                    .background(Color.Black.copy(0.92f))
            ) {
                Column {
                    // Başlık
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(TTColors.TitaniumSurface)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text("Channels", color = TTColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        IconButton(onClick = { showChannelList = false }) {
                            Icon(Icons.Filled.Close, "Close", tint = TTColors.TextSecondary, modifier = Modifier.size(20.dp))
                        }
                    }

                    // Kanal listesi
                    LazyColumn(
                        state           = listState,
                        contentPadding  = PaddingValues(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        itemsIndexed(allChannels, key = { _, ch -> ch.id }) { index, ch ->
                            val isCurrentChannel = index == currentIndex
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (isCurrentChannel) TTColors.EmeraldPrimary.copy(0.2f)
                                        else Color.Transparent
                                    )
                                    .clickable { switchToIndex(index) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${index + 1}",
                                    color    = TTColors.TextDisabled,
                                    fontSize = 11.sp,
                                    modifier = Modifier.width(28.dp)
                                )
                                ChannelLogo(logoUrl = ch.logoUrl, channelName = ch.name, size = 30.dp)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text     = ch.name,
                                    color    = if (isCurrentChannel) TTColors.EmeraldLight else TTColors.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = if (isCurrentChannel) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isCurrentChannel) {
                                    Icon(Icons.Filled.PlayArrow, "Playing",
                                        tint = TTColors.EmeraldPrimary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatMs(ms: Long): String {
    val s = ms / 1000
    val h = s / 3600; val m = (s % 3600) / 60; val sec = s % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, sec) else "%d:%02d".format(m, sec)
}

@Composable
private fun PlayerChip(
    text  : String,
    bg    : androidx.compose.ui.graphics.Color = TTColors.EmeraldPrimary,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Text(text, color = if (bg == TTColors.EmeraldPrimary) TTColors.TitaniumBg else TTColors.TextPrimary,
            fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}