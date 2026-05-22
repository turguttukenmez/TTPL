package com.ttstream.plus.presentation.series

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.ttstream.plus.core.ui.components.LoadingIndicator
import com.ttstream.plus.domain.model.Episode
import com.ttstream.plus.domain.model.Season
import com.ttstream.plus.domain.model.Series

@Composable
fun SeriesDetailScreen(
    seriesId     : Long,
    navController: NavController,
    viewModel    : SeriesDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    when {
        uiState.isLoading -> LoadingIndicator()
        uiState.series == null -> SeriesNotFound(navController)
        else -> SeriesDetailContent(
            series        = uiState.series!!,
            seasons       = uiState.seasons,
            selectedSeason= uiState.selectedSeason,
            onSeasonSelect= { viewModel.selectSeason(it) },
            navController = navController
        )
    }
}

@Composable
private fun SeriesDetailContent(
    series        : Series,
    seasons       : List<Season>,
    selectedSeason: Int,
    onSeasonSelect: (Int) -> Unit,
    navController : NavController
) {
    val currentSeasonEps = seasons.find { it.number == selectedSeason }?.episodes ?: emptyList()

    Row(modifier = Modifier.fillMaxSize().background(TTColors.TitaniumBg)) {
        // Sol panel — poster + meta
        Box(
            modifier = Modifier
                .width(320.dp)
                .fillMaxHeight()
                .background(TTColors.TitaniumSurface)
        ) {
            // Backdrop
            if (series.backdropUrl.isNotBlank() || series.posterUrl.isNotBlank()) {
                AsyncImage(
                    model              = series.backdropUrl.ifBlank { series.posterUrl },
                    contentDescription = null,
                    contentScale       = ContentScale.Crop,
                    modifier           = Modifier.fillMaxWidth().height(280.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, TTColors.TitaniumSurface)
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(Modifier.height(180.dp))

                // Poster küçük
                Row(verticalAlignment = Alignment.Bottom) {
                    Box(
                        modifier = Modifier
                            .size(80.dp, 110.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(TTColors.TitaniumSurface2)
                    ) {
                        if (series.posterUrl.isNotBlank()) {
                            AsyncImage(
                                model              = series.posterUrl,
                                contentDescription = series.name,
                                contentScale       = ContentScale.Crop,
                                modifier           = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(series.name, color = TTColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                        if (series.year.isNotBlank()) {
                            Text(series.year, color = TTColors.TextSecondary, fontSize = 13.sp)
                        }
                        if (series.rating.isNotBlank()) {
                            Text("★ ${series.rating}", color = TTColors.WarningAmber, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // Genre chips
                if (series.genre.isNotBlank()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(series.genre.split(",").map { it.trim() }.filter { it.isNotBlank() }) { g ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(TTColors.EmeraldDark.copy(alpha = 0.3f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(g, color = TTColors.EmeraldLight, fontSize = 11.sp)
                            }
                        }
                    }
                }

                Divider(color = TTColors.TitaniumBorder, thickness = 0.5.dp)

                // Açıklama
                if (series.description.isNotBlank()) {
                    Text(
                        series.description,
                        color     = TTColors.TextSecondary,
                        fontSize  = 13.sp,
                        lineHeight= 20.sp,
                        maxLines  = 5,
                        overflow  = TextOverflow.Ellipsis
                    )
                }

                // Detaylar
                if (series.director.isNotBlank()) {
                    SeriesInfoRow("Director", series.director)
                }
                if (series.cast.isNotBlank()) {
                    SeriesInfoRow("Cast", series.cast, maxLines = 3)
                }
                if (series.country.isNotBlank()) {
                    SeriesInfoRow("Country", series.country)
                }
                if (series.language.isNotBlank()) {
                    SeriesInfoRow("Language", series.language)
                }

                Spacer(Modifier.weight(1f))

                // Toplam sezon/bölüm
                if (seasons.isNotEmpty()) {
                    Text(
                        "${seasons.size} season${if (seasons.size > 1) "s" else ""} · " +
                                "${seasons.sumOf { it.episodes.size }} episodes",
                        color    = TTColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            // Geri butonu
            IconButton(
                onClick  = { navController.popBackStack() },
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
            ) {
                Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }

        // Sağ panel — sezonlar + bölümler
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(TTColors.TitaniumBg)
        ) {
            // Sezon seçici
            if (seasons.isNotEmpty()) {
                LazyRow(
                    contentPadding        = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(seasons) { season ->
                        val isSelected = season.number == selectedSeason
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) TTColors.EmeraldPrimary else TTColors.TitaniumSurface)
                                .clickable { onSeasonSelect(season.number) }
                                .padding(horizontal = 20.dp, vertical = 10.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "Season ${season.number}",
                                    color      = if (isSelected) TTColors.TitaniumBg else TTColors.TextPrimary,
                                    fontSize   = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "${season.episodes.size} ep",
                                    color    = if (isSelected) TTColors.TitaniumBg.copy(0.7f) else TTColors.TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                Divider(color = TTColors.TitaniumBorder, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 24.dp))
            }

            // Bölüm listesi
            if (currentSeasonEps.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📭", fontSize = 40.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("No episodes available", color = TTColors.TextSecondary, fontSize = 15.sp)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding      = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(currentSeasonEps, key = { it.id }) { episode ->
                        EpisodeRow(
                            episode = episode,
                            onClick = {
                                navController.navigate(
                                    Screen.Player.createRoute(episode.streamUrl, episode.title)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EpisodeRow(episode: Episode, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(TTColors.TitaniumSurface)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Thumbnail veya numara
        Box(
            modifier         = Modifier
                .size(100.dp, 60.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(TTColors.TitaniumSurface2),
            contentAlignment = Alignment.Center
        ) {
            if (episode.thumbnailUrl.isNotBlank()) {
                AsyncImage(
                    model              = episode.thumbnailUrl,
                    contentDescription = null,
                    contentScale       = ContentScale.Crop,
                    modifier           = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    "E${episode.episode}",
                    color      = TTColors.EmeraldPrimary,
                    fontSize   = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            // İzlendi işareti
            if (episode.isWatched) {
                Box(
                    modifier         = Modifier.fillMaxSize().background(TTColors.TitaniumBg.copy(0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.CheckCircle, "Watched", tint = TTColors.EmeraldPrimary, modifier = Modifier.size(24.dp))
                }
            }
            // Kaldığı yer progress
            if (episode.watchPosition > 0 && episode.duration > 0 && !episode.isWatched) {
                val progress = (episode.watchPosition / 1000f) / (episode.duration * 60f)
                LinearProgressIndicator(
                    progress   = { progress.coerceIn(0f, 1f) },
                    modifier   = Modifier.fillMaxWidth().height(3.dp).align(Alignment.BottomCenter),
                    color      = TTColors.EmeraldPrimary,
                    trackColor = Color.Transparent
                )
            }
        }

        // Bölüm bilgisi
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text       = "${episode.episode}. ${episode.title}",
                color      = TTColors.TextPrimary,
                fontSize   = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines   = 2,
                overflow   = TextOverflow.Ellipsis
            )
            if (episode.description.isNotBlank()) {
                Text(
                    episode.description,
                    color    = TTColors.TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp
                )
            }
            if (episode.duration > 0) {
                Text(
                    "${episode.duration / 60}h ${episode.duration % 60}m",
                    color    = TTColors.TextDisabled,
                    fontSize = 11.sp
                )
            }
        }

        // Play ikonu
        Icon(
            Icons.Filled.PlayCircleOutline, "Play",
            tint     = TTColors.EmeraldPrimary,
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
private fun SeriesInfoRow(label: String, value: String, maxLines: Int = 1) {
    Row {
        Text("$label: ", color = TTColors.TextSecondary, fontSize = 12.sp)
        Text(value, color = TTColors.TextPrimary, fontSize = 12.sp, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SeriesNotFound(navController: NavController) {
    Box(Modifier.fillMaxSize().background(TTColors.TitaniumBg), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("📺", fontSize = 48.sp)
            Text("Series not found", color = TTColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(TTColors.TitaniumSurface2)
                    .clickable { navController.popBackStack() }
                    .padding(horizontal = 24.dp, vertical = 10.dp)
            ) {
                Text("Go Back", color = TTColors.TextPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}