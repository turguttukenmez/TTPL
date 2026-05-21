package com.ttstream.plus.domain.model

// Video on demand içerik modeli
data class VodItem(
    val id          : Long   = 0,
    val sourceId    : Long,
    val name        : String,
    val streamUrl   : String,
    val posterUrl   : String = "",
    val description : String = "",
    val genre       : String = "",
    val year        : String = "",
    val rating      : String = "",
    val duration    : Int    = 0, // dakika
    val watchPosition: Long  = 0L // kaldığı yer (ms)
)