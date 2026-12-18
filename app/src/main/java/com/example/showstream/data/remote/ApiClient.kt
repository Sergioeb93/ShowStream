package com.example.showstream.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient{
    private const val AUTH_BASE_URL = "https://authfunction-vqjksimkta-ew.a.run.app/"
    private const val TVMAZE_BASE_URL ="https://api.tvmaze.com/"

    private fun retrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    val authApi: AuthApi by lazy { retrofit(AUTH_BASE_URL).create(AuthApi::class.java) }

    val tvMazeApi: TvMazeApi by lazy { retrofit(TVMAZE_BASE_URL).create(TvMazeApi::class.java) }
}

