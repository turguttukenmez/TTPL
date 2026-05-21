package com.ttstream.plus.data.remote.dto

// XMLTV EPG parse edilmiş program veri nesnesi
data class EpgProgramDto(
    val channelId  : String,
    val title      : String,
    val description: String,
    val startTime  : Long,
    val endTime    : Long,
    val category   : String = "",
    val rating     : String = ""
)