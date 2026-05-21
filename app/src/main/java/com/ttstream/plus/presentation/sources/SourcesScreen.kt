package com.ttstream.plus.presentation.sources

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.ttstream.plus.core.navigation.Screen
import com.ttstream.plus.core.ui.components.FocusableItem
import com.ttstream.plus.core.ui.components.LoadingIndicator
import com.ttstream.plus.core.ui.components.TTButton
import com.ttstream.plus.core.ui.components.TTCard

@Composable
fun SourcesScreen(navController: NavController, viewModel: SourcesViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    if (uiState.isLoading) { LoadingIndicator(); return }

    Column(
        modifier = Modifier.fillMaxSize().background(TTColors.TitaniumBg).padding(32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Sources", color = TTColors.TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            TTButton(text = "+ Add Source", onClick = { navController.navigate(Screen.AddSource.route) })
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(uiState.sources) { source ->
                TTCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(source.name, color = TTColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text(source.type.uppercase(), color = TTColors.EmeraldPrimary, fontSize = 12.sp)
                            Text(source.url, color = TTColors.TextSecondary, fontSize = 11.sp, maxLines = 1)
                        }
                        TTButton(
                            text = "↻ Refresh",
                            onClick = { viewModel.refresh(source.id) },
                            backgroundColor = TTColors.TitaniumSurface2,
                            textColor = TTColors.EmeraldLight
                        )
                    }
                }
            }
        }
    }
}