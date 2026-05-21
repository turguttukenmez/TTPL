package com.ttstream.plus.presentation.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ttstream.plus.BuildConfig
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.navigation.Screen
import com.ttstream.plus.core.utils.Constants

@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val language by viewModel.language.collectAsState()
    val isPinEnabled by viewModel.isPinEnabled.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TTColors.TitaniumBg)
            .padding(48.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            "Settings",
            color = TTColors.TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(24.dp))

        SettingsRow(
            title = "Dark Theme",
            subtitle = "Toggle light/dark appearance"
        ) {
            Switch(
                checked = isDarkTheme,
                onCheckedChange = { viewModel.setDarkTheme(it) }
            )
        }

        SettingsDivider()

        SettingsRow(
            title = "Language",
            subtitle = if (language == "tr") "Turkce" else "English"
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("en", "tr").forEach { lang ->
                    FilterChip(
                        selected = language == lang,
                        onClick = { viewModel.setLanguage(lang) },
                        label = {
                            Text(if (lang == "en") "EN" else "TR")
                        }
                    )
                }
            }
        }

        SettingsDivider()

        SettingsRow(
            title = "Parental Control",
            subtitle = "Manage PIN protection"
        ) {
            TextButton(
                onClick = {
                    navController.navigate(Screen.ParentalControl.route)
                }
            ) {
                Text("Manage", color = TTColors.EmeraldPrimary)
            }
        }

        SettingsDivider()

        SettingsRow(
            title = "Subscription",
            subtitle = "Manage your TT Stream+ plan"
        ) {
            TextButton(onClick = { }) {
                Text("View Plans", color = TTColors.EmeraldPrimary)
            }
        }

        SettingsDivider()

        SettingsClickRow(
            title = "Privacy Policy",
            subtitle = Constants.PRIVACY_URL
        ) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(Constants.PRIVACY_URL))
            context.startActivity(intent)
        }

        SettingsDivider()

        SettingsClickRow(
            title = "Terms of Service",
            subtitle = Constants.TERMS_URL
        ) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(Constants.TERMS_URL))
            context.startActivity(intent)
        }

        SettingsDivider()

        SettingsRow(
            title = "About",
            subtitle = "TT Stream+ v${BuildConfig.VERSION_NAME}"
        ) { }
    }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                title,
                color = TTColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            if (subtitle.isNotEmpty()) {
                Text(
                    subtitle,
                    color = TTColors.TextSecondary,
                    fontSize = 13.sp
                )
            }
        }
        trailing()
    }
}

@Composable
private fun SettingsClickRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                title,
                color = TTColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                subtitle,
                color = TTColors.TextSecondary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun SettingsDivider() {
    Divider(
        color = TTColors.TitaniumBorder,
        thickness = 0.5.dp
    )
}
