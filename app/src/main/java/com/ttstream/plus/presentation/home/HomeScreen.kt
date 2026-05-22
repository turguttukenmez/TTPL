package com.ttstream.plus.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.navigation.Screen
import com.ttstream.plus.core.ui.components.ChannelLogo
import com.ttstream.plus.core.ui.components.FocusableItem
import com.ttstream.plus.core.ui.components.LoadingIndicator
import com.ttstream.plus.core.ui.components.TTCard
import com.ttstream.plus.domain.model.Channel
import com.ttstream.plus.domain.model.VodItem

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel    : HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoading) {
        LoadingIndicator()
        return
    }

    // Kaynak yoksa onboarding'e yönlendir
    if (uiState.recentChannels.isEmpty() && uiState.recentVod.isEmpty()) {
        EmptyHomeView(navController)
        return
    }

    LazyColumn(
        modifier            = Modifier.fillMaxSize().background(TTColors.TitaniumBg),
        contentPadding      = PaddingValues(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        // Hero banner
        uiState.featuredChannel?.let { ch ->
            item {
                HeroBanner(
                    channel  = ch,
                    onClick  = {
                        navController.navigate(
                            Screen.Player.createRoute(ch.streamUrl, ch.name)
                        )
                    }
                )
            }
        }

        // Favoriler
        if (uiState.favoriteChannels.isNotEmpty()) {
            item {
                ChannelRow(
                    title    = "⭐ Favorites",
                    channels = uiState.favoriteChannels,
                    onClick  = { ch ->
                        navController.navigate(Screen.Player.createRoute(ch.streamUrl, ch.name))
                    }
                )
            }
        }

        // Canlı kanallar
        if (uiState.recentChannels.isNotEmpty()) {
            item {
                ChannelRow(
                    title    = "📺 Live TV",
                    channels = uiState.recentChannels,
                    onClick  = { ch ->
                        navController.navigate(Screen.Player.createRoute(ch.streamUrl, ch.name))
                    }
                )
            }
        }

        // VOD
        if (uiState.recentVod.isNotEmpty()) {
            item {
                VodRow(
                    title  = "🎬 Movies",
                    items  = uiState.recentVod,
                    onClick = { vod ->
                        navController.navigate(Screen.VodDetail.createRoute(vod.id))
                    }
                )
            }
        }
    }
}

@Composable
private fun EmptyHomeView(navController: NavController) {
    Box(
        modifier         = Modifier.fillMaxSize().background(TTColors.TitaniumBg),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("📡", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text("No sources added yet", color = TTColors.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Add an IPTV source to start watching", color = TTColors.TextSecondary, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(24.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(TTColors.EmeraldPrimary)
                    .clickable { navController.navigate(Screen.AddSource.route) }
                    .padding(horizontal = 28.dp, vertical = 12.dp)
            ) {
                Text("Add Source", color = TTColors.TitaniumBg, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun HeroBanner(channel: Channel, onClick: () -> Unit) {
    FocusableItem(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp)
    ) { isFocused ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(TTColors.TitaniumCard)
                .clickable(onClick = onClick)
                .padding(24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ChannelLogo(logoUrl = channel.logoUrl, channelName = channel.name, size = 96.dp)
                Spacer(modifier = Modifier.width(24.dp))
                Column {
                    Text(
                        "● LIVE",
                        color      = TTColors.ErrorRed,
                        fontSize   = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(channel.name, color = TTColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Text(channel.groupTitle.ifEmpty { "Live TV" }, color = TTColors.TextSecondary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(TTColors.EmeraldPrimary)
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text("▶  Watch Now", color = TTColors.TitaniumBg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
            // Odak ışıması
            if (isFocused) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(TTColors.EmeraldGlow)
                )
            }
        }
    }
}

@Composable
private fun ChannelRow(title: String, channels: List<Channel>, onClick: (Channel) -> Unit) {
    Column {
        Text(
            text     = title,
            color    = TTColors.TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 0.dp).padding(bottom = 12.dp)
        )
        LazyRow(
            contentPadding      = PaddingValues(horizontal = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(channels, key = { it.id }) { ch ->
                ChannelCard(channel = ch, onClick = { onClick(ch) })
            }
        }
    }
}

@Composable
private fun ChannelCard(channel: Channel, onClick: () -> Unit) {
    FocusableItem { isFocused ->
        Column(
            modifier = Modifier
                .width(120.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isFocused) TTColors.TitaniumCard else TTColors.TitaniumSurface)
                .clickable(onClick = onClick)
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ChannelLogo(logoUrl = channel.logoUrl, channelName = channel.name, size = 60.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text     = channel.name,
                color    = TTColors.TextPrimary,
                fontSize = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun VodRow(title: String, items: List<VodItem>, onClick: (VodItem) -> Unit) {
    Column {
        Text(
            text       = title,
            color      = TTColors.TextPrimary,
            fontSize   = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier   = Modifier.padding(horizontal = 32.dp).padding(bottom = 12.dp)
        )
        LazyRow(
            contentPadding        = PaddingValues(horizontal = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { it.id }) { vod ->
                VodCard(vod = vod, onClick = { onClick(vod) })
            }
        }
    }
}

@Composable
private fun VodCard(vod: VodItem, onClick: () -> Unit) {
    FocusableItem { _ ->
        Column(
            modifier = Modifier
                .width(140.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(TTColors.TitaniumSurface)
                .clickable(onClick = onClick)
        ) {
            // Poster
            Box(
                modifier         = Modifier.fillMaxWidth().height(190.dp).background(TTColors.TitaniumSurface2),
                contentAlignment = Alignment.Center
            ) {
                if (vod.posterUrl.isNotEmpty()) {
                    coil.compose.AsyncImage(
                        model              = vod.posterUrl,
                        contentDescription = vod.name,
                        contentScale       = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier           = Modifier.fillMaxSize()
                    )
                } else {
                    Text("🎬", fontSize = 28.sp)
                }
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text(vod.name, color = TTColors.TextPrimary, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (vod.year.isNotEmpty()) {
                    Text(vod.year, color = TTColors.TextSecondary, fontSize = 10.sp)
                }
            }
        }
    }
}