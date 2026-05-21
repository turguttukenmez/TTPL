package com.ttstream.plus.domain.model

// İzleme geçmişi kaydı
data class WatchHistory(
    val id          : Long   = 0,
    val contentId   : Long,
    val contentType : String, // "channel", "vod", "episode"
    val contentName : String,
    val thumbnailUrl: String = "",
    val watchedAt   : Long   = System.currentTimeMillis(),
    val position    : Long   = 0L // ms cinsinden kaldığı yer
)