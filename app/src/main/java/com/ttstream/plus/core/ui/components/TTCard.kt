package com.ttstream.plus.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.designsystem.TTShapes

// Titanium × Emerald temalı standart içerik kartı
@Composable
fun TTCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(TTShapes.large)
            .background(TTColors.TitaniumCard)
            .padding(12.dp)
    ) {
        content()
    }
}