package com.ttstream.plus.data.remote.dto

import com.google.gson.annotations.SerializedName

data class XtreamCategory(
    @SerializedName("category_id") val categoryId: String = "",
    @SerializedName("category_name") val categoryName: String = "",
    @SerializedName("parent_id") val parentId: Int = 0
)

data class XtreamLiveStream(
    @SerializedName("stream_id") val streamId: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("stream_icon") val streamIcon: String? = null,
    @SerializedName("epg_channel_id") val epgChannelId: String? = null,
    @SerializedName("category_id") val categoryId: String = ""
)

data class XtreamVod(
    @SerializedName("stream_id") val streamId: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("stream_icon") val streamIcon: String? = null,
    @SerializedName("category_id") val categoryId: String = "",
    @SerializedName("rating") val rating: String? = null,
    @SerializedName("plot") val plot: String? = null
)

data class XtreamSeries(
    @SerializedName("series_id") val seriesId: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("cover") val cover: String? = null,
    @SerializedName("category_id") val categoryId: String = "",
    @SerializedName("rating") val rating: String? = null,
    @SerializedName("plot") val plot: String? = null
)
