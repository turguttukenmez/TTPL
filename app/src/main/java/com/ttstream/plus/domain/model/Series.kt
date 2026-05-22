package com.ttstream.plus.domain.model

data class Series(
    val id          : Long         = 0,
    val sourceId    : Long,
    val name        : String,
    val posterUrl   : String       = "",
    val backdropUrl : String       = "",
    val description : String       = "",
    val genre       : String       = "",
    val year        : String       = "",
    val rating      : String       = "",
    val director    : String       = "",
    val cast        : String       = "",
    val language    : String       = "",
    val country     : String       = "",
    val seasons     : List<Season> = emptyList()
)

data class Season(
    val number    : Int,
    val name      : String       = "Season",
    val episodes  : List<Episode>= emptyList()
)

data class Episode(
    val id           : Long    = 0,
    val seriesId     : Long,
    val season       : Int,
    val episode      : Int,
    val title        : String,
    val description  : String  = "",
    val streamUrl    : String,
    val thumbnailUrl : String  = "",
    val duration     : Int     = 0,
    val watchPosition: Long    = 0L,
    val isWatched    : Boolean = false
)