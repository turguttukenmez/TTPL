package com.ttstream.plus.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vod_items")
data class VodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceId     : Long,
    val name         : String,
    val streamUrl    : String,
    val posterUrl    : String  = "",
    val backdropUrl  : String  = "",
    val description  : String  = "",
    val genre        : String  = "",
    val year         : String  = "",
    val rating       : String  = "",
    val duration     : Int     = 0,
    val director     : String  = "",
    val cast         : String  = "",
    val language     : String  = "",
    val country      : String  = "",
    val watchPosition: Long    = 0L,
    val isWatched    : Boolean = false
)