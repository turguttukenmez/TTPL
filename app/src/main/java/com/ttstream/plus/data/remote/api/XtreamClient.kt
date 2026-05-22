package com.ttstream.plus.data.remote.api

import com.ttstream.plus.data.remote.dto.XtreamCategory
import com.ttstream.plus.data.remote.dto.XtreamLiveStream
import com.ttstream.plus.data.remote.dto.XtreamSeries
import com.ttstream.plus.data.remote.dto.XtreamVod
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class XtreamClient @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val gson: Gson
) {
    suspend fun getLiveCategories(
        serverUrl: String,
        username: String,
        password: String
    ): Result<List<XtreamCategory>> = runCatching {
        val url = buildUrl(serverUrl, username, password, "get_live_categories")
        fetch<List<XtreamCategory>>(url)
    }

    suspend fun getLiveStreams(
        serverUrl: String,
        username: String,
        password: String,
        categoryId: String = ""
    ): Result<List<XtreamLiveStream>> = runCatching {
        val url = buildUrl(serverUrl, username, password, "get_live_streams") +
                if (categoryId.isNotEmpty()) "&category_id=$categoryId" else ""
        fetch<List<XtreamLiveStream>>(url)
    }

    suspend fun getVodCategories(
        serverUrl: String,
        username: String,
        password: String
    ): Result<List<XtreamCategory>> = runCatching {
        val url = buildUrl(serverUrl, username, password, "get_vod_categories")
        fetch<List<XtreamCategory>>(url)
    }

    suspend fun getVodStreams(
        serverUrl: String,
        username: String,
        password: String,
        categoryId: String = ""
    ): Result<List<XtreamVod>> = runCatching {
        val url = buildUrl(serverUrl, username, password, "get_vod_streams") +
                if (categoryId.isNotEmpty()) "&category_id=$categoryId" else ""
        fetch<List<XtreamVod>>(url)
    }

    suspend fun getSeriesCategories(
        serverUrl: String,
        username: String,
        password: String
    ): Result<List<XtreamCategory>> = runCatching {
        val url = buildUrl(serverUrl, username, password, "get_series_categories")
        fetch<List<XtreamCategory>>(url)
    }

    suspend fun getSeries(
        serverUrl: String,
        username: String,
        password: String,
        categoryId: String = ""
    ): Result<List<XtreamSeries>> = runCatching {
        val url = buildUrl(serverUrl, username, password, "get_series") +
                if (categoryId.isNotEmpty()) "&category_id=$categoryId" else ""
        fetch<List<XtreamSeries>>(url)
    }

    fun buildStreamUrl(
        serverUrl: String,
        username: String,
        password: String,
        streamId: Int,
        extension: String = "ts"
    ): String = "${serverUrl.trimEnd('/')}/live/$username/$password/$streamId.$extension"

    fun buildVodUrl(
        serverUrl: String,
        username: String,
        password: String,
        streamId: Int,
        extension: String = "mp4"
    ): String = "${serverUrl.trimEnd('/')}/movie/$username/$password/$streamId.$extension"

    private fun buildUrl(
        serverUrl: String,
        username: String,
        password: String,
        action: String
    ): String {
        val base = "${serverUrl.trimEnd('/')}/player_api.php?username=$username&password=$password"
        return if (action.isNotEmpty()) "$base&action=$action" else base
    }

    private inline fun <reified T> fetch(url: String): T {
        val response = okHttpClient.newCall(Request.Builder().url(url).build()).execute()
        val body = response.body?.string() ?: error("Empty body")
        val type = object : TypeToken<T>() {}.type
        return gson.fromJson(body, type)
    }
}
