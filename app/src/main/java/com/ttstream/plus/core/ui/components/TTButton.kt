package com.ttstream.plus.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.designsystem.TTShapes

// Emerald vurgulu standart buton
@Composable
fun TTButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backgroundColor: Color = TTColors.EmeraldPrimary,
    textColor: Color = TTColors.TitaniumBg
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(TTShapes.medium)
            .background(if (enabled) backgroundColor else TTColors.TitaniumSurface2)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Text(
            text       = text,
            color      = if (enabled) textColor else TTColors.TextDisabled,
            fontWeight = FontWeight.SemiBold,
            fontSize   = 16.sp
        )
    }
}