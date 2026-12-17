package com.example.showstream.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {
    @POST("login")
    suspend fun login(
        @Header("X-Api-Key") apiKey: String,
        @Body request: LoginRequest
    ): Response<LoginResponse>
}

