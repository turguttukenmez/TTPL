package com.ttstream.plus.domain.model

// Kanal veri modeli
data class Channel(
    val id         : Long   = 0,
    val sourceId   : Long,
    val name       : String,
    val streamUrl  : String,
    val logoUrl    : String = "",
    val groupTitle : String = "",
    val tvgId      : String = "",
    val tvgName    : String = "",
    val isFavorite : Boolean = false,
    val isLocked   : Boolean = false, // Ebeveyn kilidi
    val sortOrder  : Int = 0
)