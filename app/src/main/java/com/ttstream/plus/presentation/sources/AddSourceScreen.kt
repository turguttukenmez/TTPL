package com.ttstream.plus.presentation.sources

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.utils.Constants
import com.ttstream.plus.domain.model.Source

@Composable
fun AddSourceScreen(
    navController: NavController,
    viewModel    : AddSourceViewModel = hiltViewModel()
) {
    val uiState    by viewModel.uiState.collectAsState()
    val focusMgr   = LocalFocusManager.current
    val scrollState = rememberScrollState()

    var sourceType   by remember { mutableStateOf(Constants.SOURCE_M3U) }
    var name         by remember { mutableStateOf("") }
    var url          by remember { mutableStateOf("") }
    var username     by remember { mutableStateOf("") }
    var password     by remember { mutableStateOf("") }
    var epgUrl       by remember { mutableStateOf("") }
    var macAddress   by remember { mutableStateOf("00:1A:79:") }
    var showPassword by remember { mutableStateOf(false) }
    var nameError    by remember { mutableStateOf(false) }
    var urlError     by remember { mutableStateOf(false) }

    // Kaydetme başarılıysa geri dön
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) navController.popBackStack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TTColors.TitaniumBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 48.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Başlık
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = TTColors.TextSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Add IPTV Source",
                    color      = TTColors.TextPrimary,
                    fontSize   = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Kaynak tipi seçimi
            Text("Source Type", color = TTColors.TextSecondary, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SourceTypeCard(
                    icon     = Icons.Filled.List,
                    label    = "M3U",
                    subtitle = "Playlist URL or file",
                    selected = sourceType == Constants.SOURCE_M3U,
                    onClick  = { sourceType = Constants.SOURCE_M3U }
                )
                SourceTypeCard(
                    icon     = Icons.Filled.Api,
                    label    = "Xtream",
                    subtitle = "Xtream Codes API",
                    selected = sourceType == Constants.SOURCE_XTREAM,
                    onClick  = { sourceType = Constants.SOURCE_XTREAM }
                )
                SourceTypeCard(
                    icon     = Icons.Filled.Router,
                    label    = "Stalker",
                    subtitle = "MAG/Stalker Portal",
                    selected = sourceType == Constants.SOURCE_STALKER,
                    onClick  = { sourceType = Constants.SOURCE_STALKER }
                )
            }

            Divider(color = TTColors.TitaniumBorder, thickness = 0.5.dp)

            // Kaynak adı (ortak)
            TTTextField(
                value        = name,
                onValueChange = {
                    name      = it
                    nameError = false
                },
                label        = "Source Name *",
                placeholder  = "e.g. My IPTV",
                isError      = nameError,
                errorMessage = "Name is required",
                leadingIcon  = Icons.Filled.Label,
                imeAction    = ImeAction.Next,
                onNext       = { focusMgr.moveFocus(FocusDirection.Down) }
            )

            // M3U alanları
            AnimatedVisibility(
                visible = sourceType == Constants.SOURCE_M3U,
                enter   = expandVertically(),
                exit    = shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    TTTextField(
                        value         = url,
                        onValueChange = { url = it; urlError = false },
                        label         = "M3U URL *",
                        placeholder   = "http://example.com/playlist.m3u",
                        isError       = urlError,
                        errorMessage  = "Valid URL required",
                        leadingIcon   = Icons.Filled.Link,
                        keyboardType  = KeyboardType.Uri,
                        imeAction     = ImeAction.Next,
                        onNext        = { focusMgr.moveFocus(FocusDirection.Down) }
                    )
                    TTTextField(
                        value         = epgUrl,
                        onValueChange = { epgUrl = it },
                        label         = "EPG URL (optional)",
                        placeholder   = "http://example.com/epg.xml.gz",
                        leadingIcon   = Icons.Filled.CalendarToday,
                        keyboardType  = KeyboardType.Uri,
                        imeAction     = ImeAction.Done,
                        onNext        = { focusMgr.clearFocus() }
                    )
                    // Birden fazla M3U birleştirme ipucu
                    InfoBox("💡 Tip: Add multiple M3U sources and they will be merged into one channel list automatically.")
                }
            }

            // Xtream alanları
            AnimatedVisibility(
                visible = sourceType == Constants.SOURCE_XTREAM,
                enter   = expandVertically(),
                exit    = shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    TTTextField(
                        value         = url,
                        onValueChange = { url = it; urlError = false },
                        label         = "Server URL *",
                        placeholder   = "http://your-server.com:8080",
                        isError       = urlError,
                        errorMessage  = "Valid server URL required",
                        leadingIcon   = Icons.Filled.Dns,
                        keyboardType  = KeyboardType.Uri,
                        imeAction     = ImeAction.Next,
                        onNext        = { focusMgr.moveFocus(FocusDirection.Down) }
                    )
                    TTTextField(
                        value         = username,
                        onValueChange = { username = it },
                        label         = "Username *",
                        placeholder   = "your_username",
                        leadingIcon   = Icons.Filled.Person,
                        imeAction     = ImeAction.Next,
                        onNext        = { focusMgr.moveFocus(FocusDirection.Down) }
                    )
                    TTTextField(
                        value              = password,
                        onValueChange      = { password = it },
                        label              = "Password *",
                        placeholder        = "your_password",
                        leadingIcon        = Icons.Filled.Lock,
                        keyboardType       = KeyboardType.Password,
                        isPassword         = true,
                        showPassword       = showPassword,
                        onTogglePassword   = { showPassword = !showPassword },
                        imeAction          = ImeAction.Next,
                        onNext             = { focusMgr.moveFocus(FocusDirection.Down) }
                    )
                    TTTextField(
                        value         = epgUrl,
                        onValueChange = { epgUrl = it },
                        label         = "Custom EPG URL (optional)",
                        placeholder   = "Leave blank to use server EPG",
                        leadingIcon   = Icons.Filled.CalendarToday,
                        keyboardType  = KeyboardType.Uri,
                        imeAction     = ImeAction.Done,
                        onNext        = { focusMgr.clearFocus() }
                    )
                    InfoBox("ℹ️ Xtream: Channels, VOD and Series will be loaded automatically from the server.")
                }
            }

            // Stalker alanları
            AnimatedVisibility(
                visible = sourceType == Constants.SOURCE_STALKER,
                enter   = expandVertically(),
                exit    = shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    TTTextField(
                        value         = url,
                        onValueChange = { url = it; urlError = false },
                        label         = "Portal URL *",
                        placeholder   = "http://your-portal.com/c",
                        isError       = urlError,
                        errorMessage  = "Valid portal URL required",
                        leadingIcon   = Icons.Filled.Dns,
                        keyboardType  = KeyboardType.Uri,
                        imeAction     = ImeAction.Next,
                        onNext        = { focusMgr.moveFocus(FocusDirection.Down) }
                    )
                    TTTextField(
                        value         = macAddress,
                        onValueChange = { macAddress = it },
                        label         = "MAC Address *",
                        placeholder   = "00:1A:79:XX:XX:XX",
                        leadingIcon   = Icons.Filled.Memory,
                        imeAction     = ImeAction.Done,
                        onNext        = { focusMgr.clearFocus() }
                    )
                    InfoBox("⚠️ Stalker: MAC address must be registered in your portal. Username field stores the MAC.")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Hata mesajı
            if (uiState.error != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(TTColors.ErrorRed.copy(alpha = 0.15f))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Error, "Error", tint = TTColors.ErrorRed, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(uiState.error!!, color = TTColors.ErrorRed, fontSize = 14.sp)
                    }
                }
            }

            // Yükleme + Kaydet butonu
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Kaydet butonu
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (uiState.isLoading) TTColors.TitaniumSurface2
                            else TTColors.EmeraldPrimary
                        )
                        .clickable(enabled = !uiState.isLoading) {
                            // Validasyon
                            var valid = true
                            if (name.isBlank()) { nameError = true; valid = false }
                            if (url.isBlank())  { urlError  = true; valid = false }

                            if (valid) {
                                val macOrUsername = if (sourceType == Constants.SOURCE_STALKER)
                                    macAddress else username

                                viewModel.addSource(
                                    Source(
                                        name     = name.trim(),
                                        type     = sourceType,
                                        url      = url.trim(),
                                        username = macOrUsername.trim(),
                                        password = password.trim(),
                                        epgUrl   = epgUrl.trim()
                                    )
                                )
                            }
                        }
                        .padding(horizontal = 32.dp)
                ) {
                    if (uiState.isLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                color     = TTColors.EmeraldPrimary,
                                modifier  = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Loading channels...", color = TTColors.TextSecondary, fontSize = 14.sp)
                        }
                    } else {
                        Text("Save & Load", color = TTColors.TitaniumBg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }

                // İptal
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(TTColors.TitaniumSurface2)
                        .clickable { navController.popBackStack() }
                        .padding(horizontal = 24.dp)
                ) {
                    Text("Cancel", color = TTColors.TextSecondary, fontSize = 15.sp)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// Kaynak tipi seçim kartı
@Composable
private fun SourceTypeCard(
    icon    : ImageVector,
    label   : String,
    subtitle: String,
    selected: Boolean,
    onClick : () -> Unit
) {
    Box(
        modifier = Modifier
            .width(160.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) TTColors.TitaniumCard else TTColors.TitaniumSurface)
            .border(
                width = if (selected) 2.dp else 0.5.dp,
                color = if (selected) TTColors.EmeraldPrimary else TTColors.TitaniumBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Column {
            Icon(
                imageVector        = icon,
                contentDescription = label,
                tint               = if (selected) TTColors.EmeraldPrimary else TTColors.TextSecondary,
                modifier           = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text       = label,
                color      = if (selected) TTColors.EmeraldPrimary else TTColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize   = 15.sp
            )
            Text(
                text     = subtitle,
                color    = TTColors.TextSecondary,
                fontSize = 11.sp
            )
        }
    }
}

// Özel metin alanı
@Composable
private fun TTTextField(
    value            : String,
    onValueChange    : (String) -> Unit,
    label            : String,
    placeholder      : String       = "",
    isError          : Boolean      = false,
    errorMessage     : String       = "",
    leadingIcon      : ImageVector? = null,
    keyboardType     : KeyboardType = KeyboardType.Text,
    imeAction        : ImeAction    = ImeAction.Next,
    isPassword       : Boolean      = false,
    showPassword     : Boolean      = false,
    onTogglePassword : () -> Unit   = {},
    onNext           : () -> Unit   = {}
) {
    Column {
        OutlinedTextField(
            value         = value,
            onValueChange = onValueChange,
            label         = { Text(label, color = if (isError) TTColors.ErrorRed else TTColors.TextSecondary, fontSize = 13.sp) },
            placeholder   = { Text(placeholder, color = TTColors.TextDisabled, fontSize = 13.sp) },
            isError       = isError,
            singleLine    = true,
            modifier      = Modifier.fillMaxWidth(),
            colors        = OutlinedTextFieldDefaults.colors(
                focusedBorderColor   = TTColors.EmeraldPrimary,
                unfocusedBorderColor = TTColors.TitaniumBorder,
                focusedTextColor     = TTColors.TextPrimary,
                unfocusedTextColor   = TTColors.TextPrimary,
                cursorColor          = TTColors.EmeraldPrimary,
                errorBorderColor     = TTColors.ErrorRed
            ),
            leadingIcon = leadingIcon?.let { icon ->
                {
                    Icon(icon, label,
                        tint     = if (isError) TTColors.ErrorRed else TTColors.TextSecondary,
                        modifier = Modifier.size(20.dp))
                }
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = onTogglePassword) {
                        Icon(
                            imageVector        = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = "Toggle password",
                            tint               = TTColors.TextSecondary
                        )
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !showPassword)
                PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction    = imeAction
            ),
            keyboardActions = KeyboardActions(
                onNext = { onNext() },
                onDone = { onNext() }
            )
        )
        if (isError && errorMessage.isNotEmpty()) {
            Text(
                text     = errorMessage,
                color    = TTColors.ErrorRed,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 16.dp, top = 2.dp)
            )
        }
    }
}

// Bilgi kutusu
@Composable
private fun InfoBox(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(TTColors.EmeraldGlow)
            .padding(12.dp)
    ) {
        Text(text, color = TTColors.EmeraldLight, fontSize = 12.sp)
    }
}