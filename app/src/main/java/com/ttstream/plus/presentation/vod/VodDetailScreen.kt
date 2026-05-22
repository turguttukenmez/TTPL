package com.ttstream.plus.presentation.vod

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.ttstream.plus.domain.model.VodItem

@Composable
fun VodDetailScreen(
    vodId        : Long,
    navController: NavController,
    viewModel    : VodDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    when {
        uiState.isLoading -> LoadingIndicator()
        uiState.vod == null -> VodNotFound(navController)
        else -> VodDetailContent(
            vod           = uiState.vod!!,
            navController = navController,
            onPlayClick   = { resumePos ->
                navController.navigate(
                    Screen.Player.createRoute(uiState.vod!!.streamUrl, uiState.vod!!.name)
                )
            }
        )
    }
}

@Composable
private fun VodDetailContent(
    vod          : VodItem,
    navController: NavController,
    onPlayClick  : (Long) -> Unit
) {
    val scrollState = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize().background(TTColors.TitaniumBg)) {
        // Backdrop (arka plan resmi)
        if (vod.backdropUrl.isNotBlank() || vod.posterUrl.isNotBlank()) {
            AsyncImage(
                model              = vod.backdropUrl.ifBlank { vod.posterUrl },
                contentDescription = null,
                contentScale       = ContentScale.Crop,
                modifier           = Modifier.fillMaxWidth().height(400.dp)
            )
            // Gradient overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                TTColors.TitaniumBg.copy(alpha = 0.6f),
                                TTColors.TitaniumBg
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(220.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp),
                horizontalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                // Poster
                Box(
                    modifier = Modifier
                        .width(160.dp)
                        .height(240.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(TTColors.TitaniumSurface2)
                ) {
                    if (vod.posterUrl.isNotBlank()) {
                        AsyncImage(
                            model              = vod.posterUrl,
                            contentDescription = vod.name,
                            contentScale       = ContentScale.Crop,
                            modifier           = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("🎬", fontSize = 40.sp)
                        }
                    }
                }

                // Sağ: Bilgiler + butonlar
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Spacer(modifier = Modifier.height(80.dp))

                    // Başlık
                    Text(
                        text       = vod.name,
                        color      = TTColors.TextPrimary,
                        fontSize   = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 38.sp
                    )

                    // Meta bilgiler
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        if (vod.year.isNotBlank())
                            MetaBadge(vod.year)
                        if (vod.rating.isNotBlank())
                            MetaBadge("★ ${vod.rating}", TTColors.WarningAmber)
                        if (vod.duration > 0)
                            MetaBadge("${vod.duration / 60}h ${vod.duration % 60}m")
                        if (vod.genre.isNotBlank())
                            MetaBadge(vod.genre, TTColors.EmeraldDark)
                        if (vod.language.isNotBlank())
                            MetaBadge(vod.language.uppercase())
                    }

                    // Kaldığı yerden bilgisi
                    if (vod.watchPosition > 0 && vod.duration > 0) {
                        val progress   = (vod.watchPosition / 1000f) / (vod.duration * 60f)
                        val remaining  = vod.duration - (vod.watchPosition / 60_000).toInt()
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LinearProgressIndicator(
                                progress   = { progress.coerceIn(0f, 1f) },
                                modifier   = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                                color      = TTColors.EmeraldPrimary,
                                trackColor = TTColors.TitaniumBorder
                            )
                            Text(
                                "${remaining}m remaining",
                                color    = TTColors.TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Aksiyon butonları
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Ana oynat butonu
                        ActionButton(
                            icon       = if (vod.watchPosition > 0) Icons.Filled.PlayArrow else Icons.Filled.PlayArrow,
                            label      = if (vod.watchPosition > 0) "Continue" else "Play",
                            primary    = true,
                            onClick    = { onPlayClick(vod.watchPosition) }
                        )

                        // Baştan oynat (daha önce izlendiyse)
                        if (vod.watchPosition > 0) {
                            ActionButton(
                                icon    = Icons.Filled.Replay,
                                label   = "Restart",
                                onClick = { onPlayClick(0L) }
                            )
                        }

                        // Favori
                        ActionButton(
                            icon    = Icons.Filled.BookmarkBorder,
                            label   = "Watchlist",
                            onClick = { /* TODO: watchlist */ }
                        )
                    }
                }
            }

            // Açıklama ve detaylar
            Column(
                modifier = Modifier.padding(horizontal = 40.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Açıklama
                if (vod.description.isNotBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionTitle("Description")
                        ExpandableText(text = vod.description)
                    }
                }

                // Cast & Crew
                if (vod.director.isNotBlank() || vod.cast.isNotBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionTitle("Cast & Crew")
                        if (vod.director.isNotBlank()) {
                            InfoRow("Director", vod.director)
                        }
                        if (vod.cast.isNotBlank()) {
                            InfoRow("Cast", vod.cast)
                        }
                    }
                }

                // Ek bilgiler
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle("Details")
                    DetailGrid(
                        listOfNotNull(
                            if (vod.genre.isNotBlank())    "Genre"    to vod.genre    else null,
                            if (vod.year.isNotBlank())     "Year"     to vod.year     else null,
                            if (vod.country.isNotBlank())  "Country"  to vod.country  else null,
                            if (vod.language.isNotBlank()) "Language" to vod.language else null,
                            if (vod.duration > 0) "Duration" to "${vod.duration}m"   else null,
                            if (vod.rating.isNotBlank())   "Rating"   to vod.rating   else null
                        )
                    )
                }

                Spacer(modifier = Modifier.height(48.dp))
            }
        }

        // Geri butonu
        IconButton(
            onClick  = { navController.popBackStack() },
            modifier = Modifier.align(Alignment.TopStart).padding(16.dp)
        ) {
            Icon(
                Icons.Filled.ArrowBack, "Back",
                tint     = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun VodNotFound(navController: NavController) {
    Box(Modifier.fillMaxSize().background(TTColors.TitaniumBg), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("🎬", fontSize = 48.sp)
            Text("Movie not found", color = TTColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            ActionButton(icon = Icons.Filled.ArrowBack, label = "Go Back", onClick = { navController.popBackStack() })
        }
    }
}

// Genişletilebilir metin
@Composable
private fun ExpandableText(text: String, maxLines: Int = 4) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(
            text       = text,
            color      = TTColors.TextSecondary,
            fontSize   = 14.sp,
            lineHeight = 22.sp,
            maxLines   = if (expanded) Int.MAX_VALUE else maxLines,
            overflow   = if (expanded) TextOverflow.Visible else TextOverflow.Ellipsis
        )
        if (text.length > 200) {
            Text(
                text       = if (expanded) "Show less" else "Show more",
                color      = TTColors.EmeraldPrimary,
                fontSize   = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier   = Modifier
                    .clickable { expanded = !expanded }
                    .padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text       = text,
        color      = TTColors.TextPrimary,
        fontSize   = 18.sp,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row {
        Text("$label: ", color = TTColors.TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Text(value, color = TTColors.TextPrimary, fontSize = 14.sp, maxLines = 2)
    }
}

@Composable
private fun MetaBadge(text: String, color: Color = TTColors.TitaniumSurface2) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, color = TTColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun DetailGrid(items: List<Pair<String, String>>) {
    val rows = items.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                row.forEach { (label, value) ->
                    Column(modifier = Modifier.weight(1f)) {
                        Text(label, color = TTColors.TextSecondary, fontSize = 12.sp)
                        Text(value, color = TTColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ActionButton(
    icon   : androidx.compose.ui.graphics.vector.ImageVector,
    label  : String,
    primary: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(46.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (primary) TTColors.EmeraldPrimary else TTColors.TitaniumSurface2)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(
                imageVector        = icon,
                contentDescription = null,
                tint               = if (primary) TTColors.TitaniumBg else TTColors.TextPrimary,
                modifier           = Modifier.size(18.dp)
            )
            Text(
                text       = label,
                color      = if (primary) TTColors.TitaniumBg else TTColors.TextPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize   = 14.sp
            )
        }
    }
}