package com.ttstream.plus.presentation.livetv

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.ui.components.LoadingIndicator
import com.ttstream.plus.core.utils.toFormattedTime
import com.ttstream.plus.core.utils.toEpgProgress
import com.ttstream.plus.domain.model.EpgProgram

// EPG program rehberi ekranı
@Composable
fun EpgGridScreen(
    channelId    : Long,
    navController: NavController,
    viewModel    : LiveTvViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TTColors.TitaniumBg)
            .padding(32.dp)
    ) {
        Text(
            text       = "Program Guide",
            color      = TTColors.TextPrimary,
            fontSize   = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier   = Modifier.padding(bottom = 24.dp)
        )

        // EPG listesi — gerçek uygulamada channelId'ye göre filtrelenmiş EPG
        Text(
            text  = "EPG data will be shown here for channel #$channelId",
            color = TTColors.TextSecondary,
            fontSize = 16.sp
        )
    }
}

// EPG program satırı
@Composable
fun EpgProgramRow(program: EpgProgram) {
    val isLive = System.currentTimeMillis() in program.startTime..program.endTime
    val progress = program.startTime.toEpgProgress(program.startTime, program.endTime)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isLive) TTColors.TitaniumCard else TTColors.TitaniumSurface,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            )
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text       = "${program.startTime.toFormattedTime()} - ${program.endTime.toFormattedTime()}",
                color      = TTColors.TextSecondary,
                fontSize   = 12.sp
            )
            if (isLive) {
                Text("LIVE", color = TTColors.EmeraldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(program.title, color = TTColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        if (isLive && progress > 0f) {
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                color    = TTColors.EmeraldPrimary,
                modifier = Modifier.fillMaxWidth().height(2.dp)
            )
        }
    }
}