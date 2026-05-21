package com.ttstream.plus.data.remote.api

import com.ttstream.plus.data.remote.dto.*
import retrofit2.http.GET
import retrofit2.http.Query

// Xtream Codes REST API arayüzü
interface XtreamApi {

    // Kimlik doğrulama
    @GET("player_api.php")
    suspend fun authenticate(
        @Query("username") username: String,
        @Query("password") password: String
    ): XtreamAuthResponse

    // Canlı kategoriler
    @GET("player_api.php")
    suspend fun getLiveCategories(
        @Query("username") username: String,
        @Query("password") password: String,
        @Query("action")   action  : String = "get_live_categories"
    ): List<XtreamCategory>

    // Canlı kanallar
    @GET("player_api.php")
    suspend fun getLiveStreams(
        @Query("username")    username   : String,
        @Query("password")    password   : String,
        @Query("action")      action     : String = "get_live_streams",
        @Query("category_id") categoryId : String = ""
    ): List<XtreamLiveStream>

    // VOD kategoriler
    @GET("player_api.php")
    suspend fun getVodCategories(
        @Query("username") username: String,
        @Query("password") password: String,
        @Query("action")   action  : String = "get_vod_categories"
    ): List<XtreamCategory>

    // VOD içerikler
    @GET("player_api.php")
    suspend fun getVodStreams(
        @Query("username")    username  : String,
        @Query("password")    password  : String,
        @Query("action")      action    : String = "get_vod_streams",
        @Query("category_id") categoryId: String = ""
    ): List<XtreamVod>

    // Diziler
    @GET("player_api.php")
    suspend fun getSeries(
        @Query("username")    username  : String,
        @Query("password")    password  : String,
        @Query("action")      action    : String = "get_series",
        @Query("category_id") categoryId: String = ""
    ): List<XtreamSeries>
}