package com.example.icewarp.data.model

data class LoginResponse(
    val authorized: Boolean,
    val token: String,
    val host: String,
    val email: String,
    val ok: Boolean
)
