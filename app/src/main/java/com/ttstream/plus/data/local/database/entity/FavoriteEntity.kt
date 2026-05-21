package com.ttstream.plus.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val channelId: Long,
    val addedAt: Long = System.currentTimeMillis()
)