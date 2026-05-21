package com.ttstream.plus.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "epg_programs")
data class EpgEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val channelId   : String,
    val title       : String,
    val description : String = "",
    val startTime   : Long,
    val endTime     : Long,
    val category    : String = "",
    val rating      : String = ""
)