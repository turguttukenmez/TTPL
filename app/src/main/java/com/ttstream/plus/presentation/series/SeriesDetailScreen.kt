package com.ttstream.plus.presentation.series

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ttstream.plus.core.designsystem.TTColors

@Composable
fun SeriesDetailScreen(
    seriesId: Long,
    navController: NavController
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TTColors.TitaniumBg)
            .padding(48.dp)
    ) {
        Text(
            "Series Detail #$seriesId",
            color = TTColors.TextPrimary,
            fontSize = 24.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Season and episode list will appear here.",
            color = TTColors.TextSecondary,
            fontSize = 16.sp
        )
    }
}
