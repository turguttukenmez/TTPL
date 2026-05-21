package com.ttstream.plus.presentation.vod

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.ui.components.TTButton

@Composable
fun VodDetailScreen(
    vodId: Long,
    navController: NavController
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TTColors.TitaniumBg)
            .padding(48.dp)
    ) {
        Text(
            "Movie Detail #$vodId",
            color = TTColors.TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Full detail view with poster, description, rating and play button.",
            color = TTColors.TextSecondary,
            fontSize = 16.sp
        )
        Spacer(modifier = Modifier.height(32.dp))
        TTButton(
            text = "Play",
            onClick = { }
        )
    }
}
