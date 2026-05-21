package com.ttstream.plus.presentation.parental

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.ui.components.TTButton

@Composable
fun ParentalControlScreen(navController: NavController) {
    var pinEnabled by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TTColors.TitaniumBg)
            .padding(48.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            "Parental Control",
            color = TTColors.TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Enable PIN Lock",
                color = TTColors.TextPrimary,
                fontSize = 16.sp
            )
            Switch(
                checked = pinEnabled,
                onCheckedChange = { pinEnabled = it }
            )
        }

        if (pinEnabled) {
            Text(
                "Set a 4-digit PIN to protect adult content and settings.",
                color = TTColors.TextSecondary,
                fontSize = 14.sp
            )
            TTButton(
                text = "Set PIN",
                onClick = { }
            )
        }

        Text(
            "When enabled, locked categories and channels will require PIN to access.",
            color = TTColors.TextSecondary,
            fontSize = 13.sp
        )
    }
}
