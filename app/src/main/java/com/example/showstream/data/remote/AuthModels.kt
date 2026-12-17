package com.example.showstream.data.remote

data class LoginRequest(val email: String, val password: String)

data class LoginResponse(
    val ok: Boolean,
    val message: String? = null,
    val token: String? = null,
    val error: String? = null
)

