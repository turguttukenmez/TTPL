package com.ttstream.plus.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.designsystem.TTShapes

// Kanal logosu — URL varsa göster, yoksa baş harfi göster
@Composable
fun ChannelLogo(
    logoUrl: String?,
    channelName: String,
    size: Dp = 60.dp,
    modifier: Modifier = Modifier
) {
    if (!logoUrl.isNullOrBlank()) {
        AsyncImage(
            model        = logoUrl,
            contentDescription = channelName,
            contentScale = ContentScale.Fit,
            modifier     = modifier
                .size(size)
                .clip(TTShapes.small)
                .background(TTColors.TitaniumSurface2)
        )
    } else {
        // Baş harf fallback
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(size)
                .clip(TTShapes.small)
                .background(TTColors.TitaniumCard)
        ) {
            Text(
                text       = channelName.take(2).uppercase(),
                color      = TTColors.EmeraldPrimary,
                fontWeight = FontWeight.Bold,
                fontSize   = (size.value * 0.3f).sp
            )
        }
    }
}