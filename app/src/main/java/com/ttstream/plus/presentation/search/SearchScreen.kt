package com.ttstream.plus.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.ui.components.ChannelLogo

@Composable
fun SearchScreen(
    navController: NavController,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var query by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TTColors.TitaniumBg)
            .padding(32.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                viewModel.search(it)
            },
            placeholder = {
                Text(
                    "Search channels, movies, series...",
                    color = TTColors.TextSecondary
                )
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (uiState.channels.isNotEmpty()) {
                item {
                    Text(
                        "Channels",
                        color = TTColors.EmeraldPrimary,
                        fontSize = 14.sp
                    )
                }
                items(uiState.channels) { ch ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        ChannelLogo(
                            logoUrl = ch.logoUrl,
                            channelName = ch.name,
                            size = 36.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            ch.name,
                            color = TTColors.TextPrimary
                        )
                    }
                }
            }
            if (uiState.vod.isNotEmpty()) {
                item {
                    Text(
                        "Movies",
                        color = TTColors.EmeraldPrimary,
                        fontSize = 14.sp
                    )
                }
                items(uiState.vod) { vod ->
                    Text(
                        vod.name,
                        color = TTColors.TextPrimary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}
