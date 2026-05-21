package com.ttstream.plus.domain.model

// Dizi ve bölüm modeli
data class Series(
    val id          : Long   = 0,
    val sourceId    : Long,
    val name        : String,
    val posterUrl   : String = "",
    val description : String = "",
    val genre       : String = "",
    val year        : String = "",
    val rating      : String = "",
    val seasons     : List<Season> = emptyList()
)

data class Season(
    val number   : Int,
    val episodes : List<Episode>
)

data class Episode(
    val id           : Long = 0,
    val seriesId     : Long,
    val season       : Int,
    val episode      : Int,
    val title        : String,
    val streamUrl    : String,
    val duration     : Int  = 0,
    val watchPosition: Long = 0L
)