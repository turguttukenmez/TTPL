package com.ttstream.plus.presentation.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.ttstream.plus.core.designsystem.TTColors
import com.ttstream.plus.core.navigation.Screen

data class NavItem(
    val screen : Screen,
    val icon   : ImageVector,
    val label  : String
)

val navItems = listOf(
    NavItem(Screen.Home,      Icons.Filled.Home,        "Home"),
    NavItem(Screen.LiveTv,    Icons.Filled.Tv,          "Live TV"),
    NavItem(Screen.Vod,       Icons.Filled.Movie,       "Movies"),
    NavItem(Screen.Series,    Icons.Filled.VideoLibrary,"Series"),
    NavItem(Screen.Search,    Icons.Filled.Search,      "Search"),
    NavItem(Screen.Favorites, Icons.Filled.Star,        "Favorites"),
    NavItem(Screen.Sources,   Icons.Filled.Source,      "Sources"),
    NavItem(Screen.Settings,  Icons.Filled.Settings,    "Settings"),
)

// TV için sol kenar navigasyon menüsü
// Odak alınca genişler, kaybedince daralır
@Composable
fun AppShell(
    navController: NavController,
    content: @Composable () -> Unit
) {
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route

    // PlayerScreen'de menüyü gizle
    val isFullscreen = currentRoute?.startsWith("player/") == true

    if (isFullscreen) {
        content()
        return
    }

    var menuExpanded by remember { mutableStateOf(false) }
    val menuWidth by animateDpAsState(
        targetValue    = if (menuExpanded) 220.dp else 72.dp,
        animationSpec  = tween(200),
        label          = "menu_width"
    )

    Row(modifier = Modifier.fillMaxSize().background(TTColors.TitaniumBg)) {
        // Sol kenar menü
        Column(
            modifier = Modifier
                .width(menuWidth)
                .fillMaxHeight()
                .background(TTColors.TitaniumSurface)
                .onFocusChanged { menuExpanded = it.hasFocus }
                .focusable(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.padding(top = 24.dp)) {
                // Logo
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(TTColors.EmeraldPrimary)
                    ) {
                        Text("TT+", color = TTColors.TitaniumBg, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    AnimatedVisibility(
                        visible = menuExpanded,
                        enter   = expandHorizontally(),
                        exit    = shrinkHorizontally()
                    ) {
                        Text(
                            text       = "TT Stream+",
                            color      = TTColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 14.sp,
                            modifier   = Modifier.padding(start = 10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Nav öğeleri
                navItems.forEach { item ->
                    val isSelected = currentRoute == item.screen.route
                    SideNavItem(
                        item       = item,
                        isSelected = isSelected,
                        expanded   = menuExpanded,
                        onClick    = {
                            if (currentRoute != item.screen.route) {
                                navController.navigate(item.screen.route) {
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState    = true
                                }
                            }
                        },
                        onFocus = { menuExpanded = true }
                    )
                }
            }
        }

        // Ana içerik alanı
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            content()
        }
    }
}

@Composable
private fun SideNavItem(
    item      : NavItem,
    isSelected: Boolean,
    expanded  : Boolean,
    onClick   : () -> Unit,
    onFocus   : () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    val bgColor = when {
        isSelected -> TTColors.EmeraldPrimary.copy(alpha = 0.15f)
        isFocused  -> TTColors.TitaniumSurface2
        else       -> TTColors.TitaniumSurface
    }

    val iconColor = when {
        isSelected -> TTColors.EmeraldPrimary
        isFocused  -> TTColors.EmeraldLight
        else       -> TTColors.TextSecondary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .focusRequester(focusRequester)
            .onFocusChanged {
                isFocused = it.isFocused
                if (it.isFocused) onFocus()
            }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector        = item.icon,
            contentDescription = item.label,
            tint               = iconColor,
            modifier           = Modifier.size(22.dp)
        )

        AnimatedVisibility(
            visible = expanded,
            enter   = expandHorizontally(tween(150)),
            exit    = shrinkHorizontally(tween(150))
        ) {
            Text(
                text       = item.label,
                color      = if (isSelected) TTColors.EmeraldPrimary else TTColors.TextPrimary,
                fontSize   = 14.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                modifier   = Modifier.padding(start = 12.dp)
            )
        }
    }
}