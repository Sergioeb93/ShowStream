package com.example.showstream.data

import com.example.showstream.BuildConfig
import com.example.showstream.data.local.SessionManager
import com.example.showstream.data.remote.AuthApi
import com.example.showstream.data.remote.LoginRequest
import java.io.IOException

sealed interface LoginResult {
    data object Success : LoginResult
    data object InvalidCredentials : LoginResult
    data object Error : LoginResult
}

class AuthRepository(
    private val api: AuthApi,
    private val session: SessionManager
) {
    suspend fun login(email: String, password: String): LoginResult =
        try {
            val response = api.login(BuildConfig.AUTH_API_KEY, LoginRequest(email, password))
            when {
                response.isSuccessful && response.body()?.ok == true -> {
                    session.saveToken(response.body()?.token ?: "session")
                    LoginResult.Success
                }
                response.code() == 401 -> LoginResult.InvalidCredentials
                else -> LoginResult.Error
            }
        } catch (e: IOException) {
            LoginResult.Error
        }
}