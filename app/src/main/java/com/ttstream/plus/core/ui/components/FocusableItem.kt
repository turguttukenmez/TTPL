package com.ttstream.plus.core.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.designsystem.TTShapes

@Composable
fun FocusableItem(
    modifier           : Modifier = Modifier,
    focusedBorderColor : Color    = TTColors.EmeraldPrimary,
    onFocusChange      : (Boolean) -> Unit = {},
    content            : @Composable (isFocused: Boolean) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale     by animateFloatAsState(
        targetValue   = if (isFocused) 1.04f else 1.0f,
        animationSpec = tween(150),
        label         = "focus_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .onFocusChanged { state ->
                isFocused = state.isFocused
                onFocusChange(state.isFocused)
            }
            .focusable()
            .then(
                if (isFocused)
                    Modifier.border(2.dp, focusedBorderColor, TTShapes.medium)
                else
                    Modifier
            )
    ) {
        content(isFocused)
    }
}