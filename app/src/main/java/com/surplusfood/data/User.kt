package com.surplusfood.data

data class User(
    val name: String,
    val userName: String,
    val email: String,
    val password: String,
    val confirmPassword: String,
    val role: String
)
