package com.ttstream.plus.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ttstream.plus.data.local.database.dao.*
import com.ttstream.plus.data.local.database.entity.*

// Room veritabanı tanımı
@Database(
    entities = [
        SourceEntity::class,
        ChannelEntity::class,
        FavoriteEntity::class,
        EpgEntity::class,
        WatchHistoryEntity::class
    ],
    version  = 1,
    exportSchema = false
)
abstract class TTStreamDatabase : RoomDatabase() {
    abstract fun sourceDao(): SourceDao
    abstract fun channelDao(): ChannelDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun epgDao(): EpgDao
    abstract fun watchHistoryDao(): WatchHistoryDao
}