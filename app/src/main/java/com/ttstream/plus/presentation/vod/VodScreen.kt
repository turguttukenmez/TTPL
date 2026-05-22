package com.ttstream.plus.presentation.vod

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.navigation.Screen
import com.ttstream.plus.core.ui.components.FocusableItem
import com.ttstream.plus.core.ui.components.LoadingIndicator
import com.ttstream.plus.domain.model.VodItem

@Composable
fun VodScreen(
    navController: NavController,
    viewModel    : VodViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchActive by remember { mutableStateOf(false) }

    if (uiState.isLoading) { LoadingIndicator(); return }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TTColors.TitaniumBg)
    ) {
        // Üst bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Text("Movies", color = TTColors.TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)

            // Arama kutusu
            if (searchActive) {
                OutlinedTextField(
                    value         = uiState.searchQuery,
                    onValueChange = { viewModel.search(it) },
                    placeholder   = { Text("Search movies...", color = TTColors.TextDisabled, fontSize = 14.sp) },
                    singleLine    = true,
                    modifier      = Modifier.width(320.dp).height(48.dp),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = TTColors.EmeraldPrimary,
                        unfocusedBorderColor = TTColors.TitaniumBorder,
                        focusedTextColor     = TTColors.TextPrimary,
                        unfocusedTextColor   = TTColors.TextPrimary
                    ),
                    trailingIcon = {
                        IconButton(onClick = { searchActive = false; viewModel.search("") }) {
                            Icon(Icons.Filled.Search, null, tint = TTColors.EmeraldPrimary)
                        }
                    }
                )
            } else {
                IconButton(onClick = { searchActive = true }) {
                    Icon(Icons.Filled.Search, "Search", tint = TTColors.TextSecondary, modifier = Modifier.size(24.dp))
                }
            }
        }

        // Kategori filtresi
        if (uiState.categories.isNotEmpty()) {
            LazyRow(
                contentPadding        = PaddingValues(horizontal = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier              = Modifier.padding(bottom = 16.dp)
            ) {
                items(uiState.categories) { cat ->
                    val selected = uiState.selectedCategory == cat
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) TTColors.EmeraldPrimary else TTColors.TitaniumSurface)
                            .clickable { viewModel.filterByCategory(cat) }
                            .padding(horizontal = 16.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text       = cat,
                            color      = if (selected) TTColors.TitaniumBg else TTColors.TextSecondary,
                            fontSize   = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        // İçerik
        if (uiState.filteredItems.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎬", fontSize = 48.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (uiState.searchQuery.isNotEmpty()) "No results for \"${uiState.searchQuery}\""
                        else "No movies available",
                        color = TTColors.TextSecondary, fontSize = 16.sp
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns               = GridCells.Adaptive(160.dp),
                contentPadding        = PaddingValues(horizontal = 32.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement   = Arrangement.spacedBy(16.dp)
            ) {
                items(uiState.filteredItems, key = { it.id }) { vod ->
                    VodPosterCard(
                        vod     = vod,
                        onClick = { navController.navigate(Screen.VodDetail.createRoute(vod.id)) }
                    )
                }
            }
        }
    }
}

@Composable
fun VodPosterCard(vod: VodItem, onClick: () -> Unit) {
    FocusableItem { isFocused ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(TTColors.TitaniumSurface)
                .clickable(onClick = onClick)
        ) {
            // Poster
            Box(
                modifier         = Modifier.fillMaxWidth().aspectRatio(2f / 3f),
                contentAlignment = Alignment.Center
            ) {
                if (vod.posterUrl.isNotBlank()) {
                    AsyncImage(
                        model              = vod.posterUrl,
                        contentDescription = vod.name,
                        contentScale       = ContentScale.Crop,
                        modifier           = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier         = Modifier.fillMaxSize().background(TTColors.TitaniumSurface2),
                        contentAlignment = Alignment.Center
                    ) { Text("🎬", fontSize = 32.sp) }
                }

                // Rating badge
                if (vod.rating.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(TTColors.TitaniumBg.copy(alpha = 0.85f))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text("★ ${vod.rating}", color = TTColors.WarningAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Kaldığı yerden — progress bar
                if (vod.watchPosition > 0 && vod.duration > 0) {
                    val progress = (vod.watchPosition / 1000f) / (vod.duration * 60f)
                    LinearProgressIndicator(
                        progress  = { progress.coerceIn(0f, 1f) },
                        modifier  = Modifier.fillMaxWidth().height(3.dp).align(Alignment.BottomCenter),
                        color     = TTColors.EmeraldPrimary,
                        trackColor= TTColors.TitaniumBorder
                    )
                }

                // Odak overlay
                if (isFocused) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(TTColors.EmeraldGlow)
                    )
                }
            }

            // Başlık + yıl
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text       = vod.name,
                    color      = TTColors.TextPrimary,
                    fontSize   = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines   = 2,
                    overflow   = TextOverflow.Ellipsis
                )
                if (vod.year.isNotBlank() || vod.genre.isNotBlank()) {
                    Text(
                        text     = listOf(vod.year, vod.genre).filter { it.isNotBlank() }.joinToString(" · "),
                        color    = TTColors.TextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}