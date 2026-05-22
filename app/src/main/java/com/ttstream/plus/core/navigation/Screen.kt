package com.ttstream.plus.core.navigation

import java.net.URLDecoder
import java.net.URLEncoder

sealed class Screen(val route: String) {
    object Splash          : Screen("splash")
    object Onboarding      : Screen("onboarding")
    object Home            : Screen("home")
    object LiveTv          : Screen("live_tv")

    // Player: streamUrl ve channelName URL-encoded geçiyor
    object Player : Screen("player/{streamUrl}/{channelName}") {
        fun createRoute(streamUrl: String, channelName: String = ""): String {
            val encodedUrl  = URLEncoder.encode(streamUrl, "UTF-8")
            val encodedName = URLEncoder.encode(channelName, "UTF-8")
            return "player/$encodedUrl/$encodedName"
        }
    }

    object EpgGrid : Screen("epg_grid/{channelId}") {
        fun createRoute(channelId: Long) = "epg_grid/$channelId"
    }

    object Vod          : Screen("vod")
    object VodDetail    : Screen("vod_detail/{vodId}") {
        fun createRoute(vodId: Long) = "vod_detail/$vodId"
    }
    object Series       : Screen("series")
    object SeriesDetail : Screen("series_detail/{seriesId}") {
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
    object Settings : Screen("settings")
}