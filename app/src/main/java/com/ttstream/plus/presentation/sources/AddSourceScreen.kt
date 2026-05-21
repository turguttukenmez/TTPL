package com.ttstream.plus.presentation.sources

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.ui.components.TTButton
import com.ttstream.plus.domain.model.Source

@Composable
fun AddSourceScreen(
    navController: NavController,
    viewModel: AddSourceViewModel = hiltViewModel()
) {
    var sourceType by remember { mutableStateOf("xtream") }
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var epgUrl by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TTColors.TitaniumBg),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(color = TTColors.EmeraldPrimary)
                Text(
                    "Loading channels...",
                    color = TTColors.TextSecondary,
                    fontSize = 16.sp
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TTColors.TitaniumBg)
            .padding(48.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Add Source",
            color = TTColors.TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf("m3u", "xtream", "stalker").forEach { type ->
                FilterChip(
                    selected = sourceType == type,
                    onClick = { sourceType = type },
                    label = { Text(type.uppercase()) }
                )
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Source Name", color = TTColors.TextSecondary) },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = {
                Text(
                    if (sourceType == "m3u") "M3U URL" else "Server URL",
                    color = TTColors.TextSecondary
                )
            },
            modifier = Modifier.fillMaxWidth()
        )

        if (sourceType != "m3u") {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username", color = TTColors.TextSecondary) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password", color = TTColors.TextSecondary) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        OutlinedTextField(
            value = epgUrl,
            onValueChange = { epgUrl = it },
            label = { Text("EPG URL (optional)", color = TTColors.TextSecondary) },
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = TTColors.ErrorRed,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TTButton(
                text = "Save",
                onClick = {
                    isLoading = true
                    errorMessage = null
                    viewModel.addSource(
                        Source(
                            name = name.ifBlank { "My Source" },
                            type = sourceType,
                            url = url,
                            username = username,
                            password = password,
                            epgUrl = epgUrl
                        ),
                        onSuccess = {
                            isLoading = false
                            navController.navigate("home") {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onError = { error ->
                            isLoading = false
                            errorMessage = error
                        }
                    )
                },
                enabled = url.isNotBlank() && !isLoading
            )
            TTButton(
                text = "Cancel",
                onClick = { navController.popBackStack() },
                backgroundColor = TTColors.TitaniumSurface2,
                textColor = TTColors.TextSecondary
            )
        }
    }
}
