package com.example.musicapp.data.api

import com.example.musicapp.data.model.DeezerResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface DeezerApi {
    @GET("chart/0/tracks")
    suspend fun getChart(): DeezerResponse

    @GET("search")
    suspend fun searchTracks(@Query("q") query: String): DeezerResponse
}