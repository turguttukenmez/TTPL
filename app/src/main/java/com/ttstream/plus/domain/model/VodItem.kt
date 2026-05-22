package com.ttstream.plus.domain.model

data class VodItem(
    val id           : Long    = 0,
    val sourceId     : Long,
    val name         : String,
    val streamUrl    : String,
    val posterUrl    : String  = "",
    val backdropUrl  : String  = "",
    val description  : String  = "",
    val genre        : String  = "",
    val year         : String  = "",
    val rating       : String  = "",
    val duration     : Int     = 0,      // dakika
    val director     : String  = "",
    val cast         : String  = "",
    val language     : String  = "",
    val country      : String  = "",
    val watchPosition: Long    = 0L,     // ms — kaldığı yer
    val isWatched    : Boolean = false
)