package com.ttstream.plus.data.remote

import com.google.gson.Gson
import com.google.gson.JsonObject
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

// Stalker Portal (MAG box) API istemcisi
@Singleton
class StalkerClient @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val gson        : Gson
) {
    private var token    = ""
    private var cookie   = ""

    // Stalker'da önce token alınır, sonra kanallar çekilir
    suspend fun authenticate(
        portalUrl: String,
        macAddress: String
    ): Result<String> = runCatching {
        val tokenUrl = "${portalUrl.trimEnd('/')}/portal.php?action=handshake&type=stb&token="
        val request  = Request.Builder()
            .url(tokenUrl)
            .addHeader("Cookie", "mac=$macAddress; stb_lang=en; timezone=Europe/Istanbul")
            .addHeader("X-User-Agent", "Model: MAG250; Link: WiFi")
            .build()
        val response = okHttpClient.newCall(request).execute()
        cookie       = "mac=$macAddress; stb_lang=en; timezone=Europe/Istanbul"
        val body     = response.body?.string() ?: error("Empty handshake response")
        val json     = gson.fromJson(body, JsonObject::class.java)
        token        = json.getAsJsonObject("js")?.get("token")?.asString ?: error("No token")
        token
    }

    suspend fun getChannels(
        portalUrl : String,
        macAddress: String
    ): Result<List<StalkerChannel>> = runCatching {
        val url = "${portalUrl.trimEnd('/')}/portal.php" +
                "?action=get_ordered_list&type=itv&action=get_ordered_list" +
                "&genre=*&from=0&to=9999&sortby=number&JsHttpRequest=1-xml"
        val request = Request.Builder()
            .url(url)
            .addHeader("Cookie", cookie)
            .addHeader("Authorization", "Bearer $token")
            .addHeader("X-User-Agent", "Model: MAG250; Link: WiFi")
            .build()
        val response = okHttpClient.newCall(request).execute()
        val body     = response.body?.string() ?: error("Empty channel response")
        parseStalkerChannels(body, portalUrl, macAddress)
    }

    // Stalker JSON yanıtını parse et
    private fun parseStalkerChannels(
        json      : String,
        portalUrl : String,
        macAddress: String
    ): List<StalkerChannel> {
        return try {
            val obj  = gson.fromJson(json, JsonObject::class.java)
            val data = obj.getAsJsonObject("js")
                ?.getAsJsonArray("data") ?: return emptyList()
            data.mapNotNull { el ->
                val o = el.asJsonObject
                StalkerChannel(
                    id       = o.get("id")?.asString ?: return@mapNotNull null,
                    name     = o.get("name")?.asString ?: "",
                    logoUrl  = o.get("logo")?.asString ?: "",
                    cmdUrl   = o.get("cmd")?.asString ?: "",
                    category = o.get("genre_title")?.asString ?: ""
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Stalker stream linkini çöz (cmd'den gerçek URL al)
    suspend fun resolveStreamUrl(
        portalUrl: String,
        cmd      : String
    ): Result<String> = runCatching {
        val encodedCmd = java.net.URLEncoder.encode(cmd, "UTF-8")
        val url        = "${portalUrl.trimEnd('/')}/portal.php" +
                "?action=create_link&type=itv&cmd=$encodedCmd&JsHttpRequest=1-xml"
        val request    = Request.Builder()
            .url(url)
            .addHeader("Cookie", cookie)
            .addHeader("Authorization", "Bearer $token")
            .build()
        val response   = okHttpClient.newCall(request).execute()
        val body       = response.body?.string() ?: error("Empty link response")
        val obj        = gson.fromJson(body, JsonObject::class.java)
        obj.getAsJsonObject("js")?.get("cmd")?.asString ?: error("No stream URL")
    }
}

data class StalkerChannel(
    val id      : String,
    val name    : String,
    val logoUrl : String,
    val cmdUrl  : String,
    val category: String
)