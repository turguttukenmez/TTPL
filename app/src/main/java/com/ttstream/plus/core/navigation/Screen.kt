package com.ttstream.plus.core.navigation

// Uygulama içi tüm ekran rotalarını tanımlar
sealed class Screen(val route: String) {
    object Splash          : Screen("splash")
    object Onboarding      : Screen("onboarding")
    object Home            : Screen("home")
    object LiveTv          : Screen("live_tv")
    object Player          : Screen("player/{channelId}") {
        fun createRoute(channelId: Long) = "player/$channelId"
    }
    object EpgGrid         : Screen("epg_grid/{channelId}") {
        fun createRoute(channelId: Long) = "epg_grid/$channelId"
    }
    object Vod             : Screen("vod")
    object VodDetail       : Screen("vod_detail/{vodId}") {
        fun createRoute(vodId: Long) = "vod_detail/$vodId"
    }
    object Series          : Screen("series")
    object SeriesDetail    : Screen("series_detail/{seriesId}") {
        fun createRoute(seriesId: Long) = "series_detail/$seriesId"
    }
    object Search          : Screen("search")
    object Favorites       : Screen("favorites")
    object Sources         : Screen("sources")
    object AddSource       : Screen("add_source")
    object ParentalControl : Screen("parental_control")
    object PinEntry        : Screen("pin_entry/{target}") {
        fun createRoute(target: String) = "pin_entry/$target"
    }
    object Settings        : Screen("settings")
}