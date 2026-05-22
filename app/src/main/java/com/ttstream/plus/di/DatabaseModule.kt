package com.ttstream.plus.di

import android.content.Context
import androidx.room.Room
import com.ttstream.plus.core.utils.Constants
import com.ttstream.plus.data.local.database.TTStreamDatabase
import com.ttstream.plus.data.local.database.dao.*
import com.ttstream.plus.data.repository.VodRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): TTStreamDatabase =
        Room.databaseBuilder(ctx, TTStreamDatabase::class.java, Constants.DB_NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideSourceDao(db: TTStreamDatabase): SourceDao = db.sourceDao()
    @Provides fun provideChannelDao(db: TTStreamDatabase): ChannelDao = db.channelDao()
    @Provides fun provideFavoriteDao(db: TTStreamDatabase): FavoriteDao = db.favoriteDao()
    @Provides fun provideEpgDao(db: TTStreamDatabase): EpgDao = db.epgDao()
    @Provides fun provideWatchHistoryDao(db: TTStreamDatabase): WatchHistoryDao = db.watchHistoryDao()
    @Provides fun provideVodDao(db: TTStreamDatabase): VodDao = db.vodDao()
    @Provides fun provideSeriesDao(db: TTStreamDatabase): SeriesDao = db.seriesDao()

    @Provides
    @Singleton
    fun provideVodRepositoryImpl(
        vodDao: VodDao,
        seriesDao: SeriesDao
    ): VodRepositoryImpl = VodRepositoryImpl(vodDao, seriesDao)
}
