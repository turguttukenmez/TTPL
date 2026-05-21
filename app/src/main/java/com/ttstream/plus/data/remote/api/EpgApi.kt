package com.ttstream.plus.data.remote.api

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Url

// EPG XMLTV dosyasını indirme arayüzü
interface EpgApi {
    @GET
    suspend fun getEpgXml(@Url url: String): ResponseBody
}