package com.ttstream.plus.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ttstream.plus.core.ui.screens.OnboardingScreen
import com.ttstream.plus.core.ui.screens.SplashScreen
import com.ttstream.plus.presentation.favorites.FavoritesScreen
import com.ttstream.plus.presentation.home.HomeScreen
import com.ttstream.plus.presentation.livetv.EpgGridScreen
import com.ttstream.plus.presentation.livetv.LiveTvScreen
import com.ttstream.plus.presentation.livetv.PlayerScreen
import com.ttstream.plus.presentation.parental.ParentalControlScreen
import com.ttstream.plus.presentation.parental.PinEntryScreen
import com.ttstream.plus.presentation.search.SearchScreen
import com.ttstream.plus.presentation.series.SeriesDetailScreen
import com.ttstream.plus.presentation.series.SeriesScreen
import com.ttstream.plus.presentation.settings.SettingsScreen
import com.ttstream.plus.presentation.sources.AddSourceScreen
import com.ttstream.plus.presentation.sources.SourcesScreen
import com.ttstream.plus.presentation.vod.VodDetailScreen
import com.ttstream.plus.presentation.vod.VodScreen

// Uygulama geneli navigasyon grafiği
@Composable
fun TTStreamNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route
) {
    NavHost(
        navController    = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController = navController)
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(navController = navController)
        }

        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }

        composable(Screen.LiveTv.route) {
            LiveTvScreen(navController = navController)
        }

        composable(
            route = Screen.Player.route,
            arguments = listOf(navArgument("channelId") { type = NavType.LongType })
        ) { backStack ->
            val channelId = backStack.arguments?.getLong("channelId") ?: 0L
            PlayerScreen(channelId = channelId, navController = navController)
        }

        composable(
            route = Screen.EpgGrid.route,
            arguments = listOf(navArgument("channelId") { type = NavType.LongType })
        ) { backStack ->
            val channelId = backStack.arguments?.getLong("channelId") ?: 0L
            EpgGridScreen(channelId = channelId, navController = navController)
        }

        composable(Screen.Vod.route) {
            VodScreen(navController = navController)
        }

        composable(
            route = Screen.VodDetail.route,
            arguments = listOf(navArgument("vodId") { type = NavType.LongType })
        ) { backStack ->
            val vodId = backStack.arguments?.getLong("vodId") ?: 0L
            VodDetailScreen(vodId = vodId, navController = navController)
        }

        composable(Screen.Series.route) {
            SeriesScreen(navController = navController)
        }

        composable(
            route = Screen.SeriesDetail.route,
            arguments = listOf(navArgument("seriesId") { type = NavType.LongType })
        ) { backStack ->
            val seriesId = backStack.arguments?.getLong("seriesId") ?: 0L
            SeriesDetailScreen(seriesId = seriesId, navController = navController)
        }

        composable(Screen.Search.route) {
            SearchScreen(navController = navController)
        }

        composable(Screen.Favorites.route) {
            FavoritesScreen(navController = navController)
        }

        composable(Screen.Sources.route) {
            SourcesScreen(navController = navController)
        }

        composable(Screen.AddSource.route) {
            AddSourceScreen(navController = navController)
        }

        composable(Screen.ParentalControl.route) {
            ParentalControlScreen(navController = navController)
        }

        composable(
            route = Screen.PinEntry.route,
            arguments = listOf(navArgument("target") { type = NavType.StringType })
        ) { backStack ->
            val target = backStack.arguments?.getString("target") ?: ""
            PinEntryScreen(target = target, navController = navController)
        }

        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }
    }
}