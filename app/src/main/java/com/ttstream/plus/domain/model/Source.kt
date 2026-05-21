package com.ttstream.plus.domain.model

// IPTV kaynak veri modeli
data class Source(
    val id         : Long   = 0,
    val name       : String,
    val type       : String, // "m3u", "xtream", "stalker"
    val url        : String,
    val username   : String = "",
    val password   : String = "",
    val epgUrl     : String = "",
    val isActive   : Boolean = true,
    val lastUpdated: Long   = 0L
)