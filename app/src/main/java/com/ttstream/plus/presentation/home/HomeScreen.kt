package com.ttstream.plus.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.navigation.Screen
import com.ttstream.plus.core.ui.components.ChannelLogo
import com.ttstream.plus.core.ui.components.LoadingIndicator
import com.ttstream.plus.core.ui.components.TTButton
import com.ttstream.plus.core.ui.components.TTCard
import com.ttstream.plus.domain.model.Channel
import com.ttstream.plus.domain.model.Series
import com.ttstream.plus.domain.model.VodItem

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoading) {
        LoadingIndicator()
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(TTColors.TitaniumBg)
            .padding(horizontal = 48.dp),
        verticalArrangement = Arrangement.spacedBy(32.dp),
        contentPadding = PaddingValues(vertical = 32.dp)
    ) {
        if (uiState.featuredChannel != null) {
            item {
                HeroBanner(
                    channel = uiState.featuredChannel!!,
                    onClick = {
                        navController.navigate(
                            Screen.Player.createRoute(uiState.featuredChannel!!.id)
                        )
                    }
                )
            }
        }

        if (uiState.favoriteChannels.isNotEmpty()) {
            item {
                ContentRow(
                    title = "Favorites",
                    channels = uiState.favoriteChannels,
                    onChannelClick = { channel ->
                        navController.navigate(Screen.Player.createRoute(channel.id))
                    }
                )
            }
        }

        if (uiState.recentChannels.isNotEmpty()) {
            item {
                ContentRow(
                    title = "Live TV",
                    channels = uiState.recentChannels,
                    onChannelClick = { channel ->
                        navController.navigate(Screen.Player.createRoute(channel.id))
                    }
                )
            }
        }

        if (uiState.recentVod.isNotEmpty()) {
            item {
                VodRow(
                    title = "Movies",
                    vodItems = uiState.recentVod,
                    onVodClick = { vod ->
                        navController.navigate(Screen.VodDetail.createRoute(vod.id))
                    }
                )
            }
        }

        if (uiState.recentSeries.isNotEmpty()) {
            item {
                SeriesRow(
                    title = "Series",
                    seriesItems = uiState.recentSeries,
                    onSeriesClick = { series ->
                        navController.navigate(Screen.SeriesDetail.createRoute(series.id))
                    }
                )
            }
        }

        if (uiState.recentChannels.isEmpty() && uiState.recentVod.isEmpty() && uiState.recentSeries.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            "Welcome to TT Stream+",
                            color = TTColors.TextPrimary,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Add a source to start watching",
                            color = TTColors.TextSecondary,
                            fontSize = 16.sp
                        )
                        TTButton(
                            text = "Add Source",
                            onClick = {
                                navController.navigate(Screen.AddSource.route)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBanner(
    channel: Channel,
    onClick: () -> Unit
) {
    TTCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChannelLogo(
                logoUrl = channel.logoUrl,
                channelName = channel.name,
                size = 100.dp
            )
            Spacer(modifier = Modifier.width(24.dp))
            Column {
                Text(
                    text = "NOW LIVE",
                    color = TTColors.EmeraldPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = channel.name,
                    color = TTColors.TextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = channel.groupTitle,
                    color = TTColors.TextSecondary,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun ContentRow(
    title: String,
    channels: List<Channel>,
    onChannelClick: (Channel) -> Unit
) {
    Column {
        Text(
            text = title,
            color = TTColors.TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(channels) { channel ->
                TTCard(
                    modifier = Modifier
                        .width(140.dp)
                        .clickable { onChannelClick(channel) }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ChannelLogo(
                            logoUrl = channel.logoUrl,
                            channelName = channel.name,
                            size = 72.dp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = channel.name,
                            color = TTColors.TextPrimary,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VodRow(
    title: String,
    vodItems: List<VodItem>,
    onVodClick: (VodItem) -> Unit
) {
    Column {
        Text(
            text = title,
            color = TTColors.TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(vodItems) { vod ->
                TTCard(
                    modifier = Modifier
                        .width(120.dp)
                        .clickable { onVodClick(vod) }
                ) {
                    Column {
                        AsyncImage(
                            model = vod.posterUrl,
                            contentDescription = vod.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.67f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = vod.name,
                            color = TTColors.TextPrimary,
                            fontSize = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeriesRow(
    title: String,
    seriesItems: List<Series>,
    onSeriesClick: (Series) -> Unit
) {
    Column {
        Text(
            text = title,
            color = TTColors.TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(seriesItems) { series ->
                TTCard(
                    modifier = Modifier
                        .width(120.dp)
                        .clickable { onSeriesClick(series) }
                ) {
                    Column {
                        AsyncImage(
                            model = series.posterUrl,
                            contentDescription = series.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.67f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = series.name,
                            color = TTColors.TextPrimary,
                            fontSize = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
