package com.ttstream.plus.presentation.livetv

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.navigation.Screen
import com.ttstream.plus.core.ui.components.ChannelLogo
import com.ttstream.plus.core.ui.components.LoadingIndicator
import com.ttstream.plus.core.ui.components.TTButton
import com.ttstream.plus.core.ui.components.TTCard
import com.ttstream.plus.core.utils.toFormattedTime
import com.ttstream.plus.domain.model.Channel
import com.ttstream.plus.domain.model.EpgProgram

@Composable
fun LiveTvScreen(
    navController: NavController,
    viewModel: LiveTvViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoading) {
        LoadingIndicator()
        return
    }

    if (uiState.channels.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TTColors.TitaniumBg),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "No channels found",
                    color = TTColors.TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Add an M3U or Xtream Codes source to get started.",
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
        return
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(TTColors.TitaniumBg)
    ) {
        Column(
            modifier = Modifier
                .width(320.dp)
                .fillMaxHeight()
                .background(TTColors.TitaniumSurface)
                .padding(vertical = 16.dp)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                items(uiState.categories) { category ->
                    CategoryChip(
                        text = category,
                        isSelected = uiState.selectedCategory == category,
                        onClick = { viewModel.filterByCategory(category) }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(uiState.filteredChannels) { channel ->
                    ChannelListItem(
                        channel = channel,
                        isSelected = uiState.selectedChannel?.id == channel.id,
                        onClick = {
                            viewModel.selectChannel(channel)
                            navController.navigate(Screen.Player.createRoute(channel.id))
                        }
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(32.dp)
        ) {
            val channel = uiState.selectedChannel
            if (channel != null) {
                ChannelDetailPanel(
                    channel = channel,
                    currentProgram = uiState.currentProgram,
                    onPlayClick = {
                        navController.navigate(Screen.Player.createRoute(channel.id))
                    },
                    onEpgClick = {
                        navController.navigate(Screen.EpgGrid.createRoute(channel.id))
                    },
                    onFavoriteClick = {
                        viewModel.toggleFavorite(channel.id)
                    }
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Select a channel to watch",
                        color = TTColors.TextSecondary,
                        fontSize = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .background(
                if (isSelected) TTColors.EmeraldPrimary else TTColors.TitaniumSurface2,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            color = if (isSelected) TTColors.TitaniumBg else TTColors.TextSecondary,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun ChannelListItem(
    channel: Channel,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isSelected) TTColors.TitaniumCard else TTColors.TitaniumSurface,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ChannelLogo(
            logoUrl = channel.logoUrl,
            channelName = channel.name,
            size = 40.dp
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = channel.name,
                color = if (isSelected) TTColors.EmeraldLight else TTColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
            if (channel.groupTitle.isNotEmpty()) {
                Text(
                    text = channel.groupTitle,
                    color = TTColors.TextSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun ChannelDetailPanel(
    channel: Channel,
    currentProgram: EpgProgram?,
    onPlayClick: () -> Unit,
    onEpgClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChannelLogo(
                logoUrl = channel.logoUrl,
                channelName = channel.name,
                size = 80.dp
            )
            Spacer(modifier = Modifier.width(20.dp))
            Column {
                Text(
                    channel.name,
                    color = TTColors.TextPrimary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    channel.groupTitle,
                    color = TTColors.EmeraldPrimary,
                    fontSize = 14.sp
                )
            }
        }

        if (currentProgram != null) {
            TTCard {
                Column {
                    Text(
                        "NOW PLAYING",
                        color = TTColors.EmeraldPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        currentProgram.title,
                        color = TTColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "${currentProgram.startTime.toFormattedTime()} - ${currentProgram.endTime.toFormattedTime()}",
                        color = TTColors.TextSecondary,
                        fontSize = 13.sp
                    )
                    if (currentProgram.description.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            currentProgram.description,
                            color = TTColors.TextSecondary,
                            fontSize = 13.sp,
                            maxLines = 3
                        )
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TTButton(
                text = "Watch",
                onClick = onPlayClick
            )
            TTButton(
                text = "EPG",
                onClick = onEpgClick,
                backgroundColor = TTColors.TitaniumCard,
                textColor = TTColors.EmeraldPrimary
            )
            TTButton(
                text = if (channel.isFavorite) "Unfav" else "Favorite",
                onClick = onFavoriteClick,
                backgroundColor = TTColors.TitaniumSurface2,
                textColor = TTColors.TextPrimary
            )
        }
    }
}
