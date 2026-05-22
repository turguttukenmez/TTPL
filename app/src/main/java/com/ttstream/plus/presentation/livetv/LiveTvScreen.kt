package com.ttstream.plus.presentation.livetv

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
import com.ttstream.plus.core.utils.toFormattedTime
import com.ttstream.plus.domain.model.Channel

@Composable
fun LiveTvScreen(
    navController: NavController,
    viewModel    : LiveTvViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoading) { LoadingIndicator(); return }

    Row(modifier = Modifier.fillMaxSize().background(TTColors.TitaniumBg)) {
        // Sol panel: Kategoriler + Kanal listesi
        Column(
            modifier = Modifier
                .width(300.dp)
                .fillMaxHeight()
                .background(TTColors.TitaniumSurface)
        ) {
            // Kategori şeridi
            if (uiState.categories.isNotEmpty()) {
                LazyRow(
                    contentPadding        = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier              = Modifier.padding(vertical = 8.dp)
                ) {
                    items(uiState.categories) { cat ->
                        val selected = uiState.selectedCategory == cat
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) TTColors.EmeraldPrimary else TTColors.TitaniumSurface2)
                                .clickable { viewModel.filterByCategory(cat) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text     = cat,
                                color    = if (selected) TTColors.TitaniumBg else TTColors.TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // Kanal listesi
            if (uiState.filteredChannels.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No channels", color = TTColors.TextSecondary)
                }
            } else {
                LazyColumn(
                    contentPadding      = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(uiState.filteredChannels, key = { it.id }) { ch ->
                        ChannelListRow(
                            channel    = ch,
                            isSelected = uiState.selectedChannel?.id == ch.id,
                            onClick    = {
                                viewModel.selectChannel(ch)
                            }
                        )
                    }
                }
            }
        }

        // Sağ panel: Seçili kanal detay + Watch butonu
        val selected = uiState.selectedChannel
        if (selected != null) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Kanal başlığı
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ChannelLogo(logoUrl = selected.logoUrl, channelName = selected.name, size = 72.dp)
                    Spacer(modifier = Modifier.width(20.dp))
                    Column {
                        Text(selected.name, color = TTColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        if (selected.groupTitle.isNotEmpty()) {
                            Text(selected.groupTitle, color = TTColors.EmeraldPrimary, fontSize = 14.sp)
                        }
                    }
                }

                // Şu anki program
                val currentProgram = uiState.currentProgram
                if (currentProgram != null) {
                    TTCard(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(TTColors.ErrorRed)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("LIVE", color = TTColors.TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "${currentProgram.startTime.toFormattedTime()} – ${currentProgram.endTime.toFormattedTime()}",
                                    color = TTColors.TextSecondary, fontSize = 12.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(currentProgram.title, color = TTColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                            if (currentProgram.description.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(currentProgram.description, color = TTColors.TextSecondary, fontSize = 13.sp, maxLines = 3)
                            }
                        }
                    }
                }

                // Aksiyon butonları
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Watch butonu
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(TTColors.EmeraldPrimary)
                            .clickable {
                                navController.navigate(
                                    Screen.Player.createRoute(selected.streamUrl, selected.name)
                                )
                            }
                            .padding(horizontal = 28.dp, vertical = 12.dp)
                    ) {
                        Text("▶  Watch", color = TTColors.TitaniumBg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    // EPG butonu
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(TTColors.TitaniumCard)
                            .clickable {
                                navController.navigate(Screen.EpgGrid.createRoute(selected.id))
                            }
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Text("📅 EPG", color = TTColors.EmeraldPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }

                    // Favori butonu
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(TTColors.TitaniumSurface2)
                            .clickable { viewModel.toggleFavorite(selected.id) }
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Text(
                            if (selected.isFavorite) "★ Unfav" else "☆ Favorite",
                            color = if (selected.isFavorite) TTColors.WarningAmber else TTColors.TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        } else {
            Box(
                modifier         = Modifier.weight(1f).fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📺", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Select a channel to watch", color = TTColors.TextSecondary, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun ChannelListRow(channel: Channel, isSelected: Boolean, onClick: () -> Unit) {
    FocusableItem { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(
                    when {
                        isSelected -> TTColors.EmeraldPrimary.copy(alpha = 0.2f)
                        isFocused  -> TTColors.TitaniumSurface2
                        else       -> TTColors.TitaniumSurface
                    }
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChannelLogo(logoUrl = channel.logoUrl, channelName = channel.name, size = 36.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = channel.name,
                    color      = if (isSelected) TTColors.EmeraldLight else TTColors.TextPrimary,
                    fontSize   = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines   = 1
                )
                if (channel.groupTitle.isNotEmpty()) {
                    Text(channel.groupTitle, color = TTColors.TextDisabled, fontSize = 11.sp)
                }
            }
            if (channel.isFavorite) {
                Text("★", color = TTColors.WarningAmber, fontSize = 12.sp)
            }
        }
    }
}