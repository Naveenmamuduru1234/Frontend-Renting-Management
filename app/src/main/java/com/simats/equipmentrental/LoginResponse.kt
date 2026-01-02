package com.simats.equipmentrental

data class LoginResponse(
    val status: String,
    val message: String,
    val data: User?
)

data class User(
    val id: String,
    val name: String,
    val email: String,
    val password: String
)
