package com.surplusfood.data

data class LoginRequest(
    val userName: String,
    val password: String,
    val role: String
)
