package com.ttstream.plus.data.remote.dto

import com.google.gson.annotations.SerializedName

// Xtream Codes API yanıt modelleri
data class XtreamUserInfo(
    @SerializedName("username")    val username   : String = "",
    @SerializedName("password")    val password   : String = "",
    @SerializedName("status")      val status     : String = "",
    @SerializedName("exp_date")    val expDate    : String = "",
    @SerializedName("max_connections") val maxConnections: String = "1"
)

data class XtreamServerInfo(
    @SerializedName("url")      val url      : String = "",
    @SerializedName("port")     val port     : String = "",
    @SerializedName("https_port") val httpsPort: String = "",
    @SerializedName("server_protocol") val protocol: String = "http"
)

data class XtreamAuthResponse(
    @SerializedName("user_info")   val userInfo  : XtreamUserInfo   = XtreamUserInfo(),
    @SerializedName("server_info") val serverInfo: XtreamServerInfo = XtreamServerInfo()
)

data class XtreamLiveStream(
    @SerializedName("stream_id")   val streamId  : Int    = 0,
    @SerializedName("name")        val name      : String = "",
    @SerializedName("stream_icon") val streamIcon: String = "",
    @SerializedName("epg_channel_id") val epgChannelId: String = "",
    @SerializedName("category_id") val categoryId: String = ""
)

data class XtreamCategory(
    @SerializedName("category_id")   val categoryId  : String = "",
    @SerializedName("category_name") val categoryName: String = "",
    @SerializedName("parent_id")     val parentId    : Int    = 0
)

data class XtreamVod(
    @SerializedName("stream_id")    val streamId  : Int    = 0,
    @SerializedName("name")         val name      : String = "",
    @SerializedName("stream_icon")  val streamIcon: String = "",
    @SerializedName("category_id")  val categoryId: String = "",
    @SerializedName("rating")       val rating    : String = "",
    @SerializedName("plot")         val plot      : String = ""
)

data class XtreamSeries(
    @SerializedName("series_id")   val seriesId : Int    = 0,
    @SerializedName("name")        val name     : String = "",
    @SerializedName("cover")       val cover    : String = "",
    @SerializedName("category_id") val categoryId: String = "",
    @SerializedName("rating")      val rating   : String = "",
    @SerializedName("plot")        val plot     : String = ""
)