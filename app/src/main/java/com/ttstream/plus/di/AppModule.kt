package com.ttstream.plus.di

import com.ttstream.plus.data.repository.EpgCacheManager
import com.ttstream.plus.data.repository.PlaylistMerger
import com.ttstream.plus.data.repository.PlayerStateManager
import com.ttstream.plus.data.local.database.dao.EpgDao
import com.ttstream.plus.data.remote.parser.XmltvParser
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun providePlaylistMerger(): PlaylistMerger = PlaylistMerger()

    @Provides
    @Singleton
    fun providePlayerStateManager(): PlayerStateManager = PlayerStateManager()

    @Provides
    @Singleton
    fun provideEpgCacheManager(
        epgDao: EpgDao,
        xmltvParser: XmltvParser,
        okHttpClient: OkHttpClient
    ): EpgCacheManager = EpgCacheManager(epgDao, xmltvParser, okHttpClient)
}
