package com.ttstream.plus.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contentId   : Long,
    val contentType : String,
    val contentName : String,
    val thumbnailUrl: String = "",
    val watchedAt   : Long = System.currentTimeMillis(),
    val position    : Long = 0L
)