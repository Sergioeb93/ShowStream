package com.example.showstream.data.remote

import retrofit2.http.GET

interface TvMazeApi {
    @GET("shows")
    suspend fun getShows(): List<ShowDto>
}