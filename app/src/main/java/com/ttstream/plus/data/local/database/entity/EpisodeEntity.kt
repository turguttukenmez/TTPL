package com.ttstream.plus.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "episodes")
data class EpisodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val seriesId     : Long,
    val season       : Int,
    val episode      : Int,
    val title        : String,
    val description  : String = "",
    val streamUrl    : String,
    val thumbnailUrl : String = "",
    val duration     : Int    = 0,
    val watchPosition: Long   = 0L,
    val isWatched    : Boolean= false
)