package com.ttstream.plus.core.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ttstream.plus.R
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.navigation.Screen
import com.ttstream.plus.core.ui.components.TTButton

// İlk kurulum / hoş geldin ekranı
@Composable
fun OnboardingScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TTColors.TitaniumBg)
            .padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text       = stringResource(R.string.onboarding_title),
            color      = TTColors.TextPrimary,
            fontSize   = 36.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text     = stringResource(R.string.onboarding_subtitle),
            color    = TTColors.TextSecondary,
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(48.dp))

        TTButton(
            text    = stringResource(R.string.get_started),
            onClick = {
                navController.navigate(Screen.AddSource.route) {
                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                }
            }
        )
    }
}