package com.ttstream.plus.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "series")
data class SeriesEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceId    : Long,
    val name        : String,
    val posterUrl   : String = "",
    val backdropUrl : String = "",
    val description : String = "",
    val genre       : String = "",
    val year        : String = "",
    val rating      : String = "",
    val director    : String = "",
    val cast        : String = "",
    val language    : String = "",
    val country     : String = ""
)