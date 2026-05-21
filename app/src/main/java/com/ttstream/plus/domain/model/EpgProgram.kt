package com.ttstream.plus.domain.model

// EPG program bilgisi
data class EpgProgram(
    val id          : Long   = 0,
    val channelId   : String,
    val title       : String,
    val description : String = "",
    val startTime   : Long,
    val endTime     : Long,
    val category    : String = "",
    val rating      : String = ""
)