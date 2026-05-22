package com.ttstream.plus.data.remote.api

import com.ttstream.plus.data.remote.dto.*
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

interface XtreamApi {

    @GET
    suspend fun authenticate(
        @Url url: String
    ): XtreamAuthResponse

    @GET
    suspend fun getLiveCategories(@Url url: String): List<XtreamCategory>

    @GET
    suspend fun getLiveStreams(@Url url: String): List<XtreamLiveStream>

    @GET
    suspend fun getVodCategories(@Url url: String): List<XtreamCategory>

    @GET
    suspend fun getVodStreams(@Url url: String): List<XtreamVod>

    @GET
    suspend fun getSeries(@Url url: String): List<XtreamSeries>
}