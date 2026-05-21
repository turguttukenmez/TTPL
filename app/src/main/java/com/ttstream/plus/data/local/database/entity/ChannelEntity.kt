package com.ttstream.plus.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "channels")
data class ChannelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceId   : Long,
    val name       : String,
    val streamUrl  : String,
    val logoUrl    : String = "",
    val groupTitle : String = "",
    val tvgId      : String = "",
    val tvgName    : String = "",
    val isFavorite : Boolean = false,
    val isLocked   : Boolean = false,
    val sortOrder  : Int = 0
)