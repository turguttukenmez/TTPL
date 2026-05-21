package com.ttstream.plus.presentation.parental

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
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
fun PinEntryScreen(
    target: String,
    navController: NavController
) {
    var pin by remember { mutableStateOf("") }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(TTColors.TitaniumBg)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Parental Control",
                color = TTColors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Enter your 4-digit PIN to continue",
                color = TTColors.TextSecondary,
                fontSize = 14.sp
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(4) { i ->
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(
                                if (i < pin.length) {
                                    TTColors.EmeraldPrimary
                                } else {
                                    TTColors.TitaniumCard
                                },
                                shape = CircleShape
                            )
                    )
                }
            }

            val digits = listOf(
                "1", "2", "3",
                "4", "5", "6",
                "7", "8", "9",
                "del", "0", "ok"
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.size(240.dp, 320.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(digits) { digit ->
                    TTButton(
                        text = digit,
                        onClick = {
                            when (digit) {
                                "del" -> {
                                    if (pin.isNotEmpty()) {
                                        pin = pin.dropLast(1)
                                    }
                                }
                                "ok" -> {
                                    navController.popBackStack()
                                }
                                else -> {
                                    if (pin.length < 4) {
                                        pin += digit
                                    }
                                }
                            }
                        },
                        backgroundColor = TTColors.TitaniumCard,
                        textColor = TTColors.TextPrimary
                    )
                }
            }

            TTButton(
                text = "Cancel",
                onClick = { navController.popBackStack() },
                backgroundColor = TTColors.TitaniumSurface2,
                textColor = TTColors.TextSecondary
            )
        }
    }
}
