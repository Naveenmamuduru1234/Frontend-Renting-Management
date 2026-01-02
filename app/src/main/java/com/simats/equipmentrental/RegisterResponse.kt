package com.simats.equipmentrental

data class RegisterResponse(
    val status: String,
    val message: String,
    val data: UserData?
)

data class UserData(
    val id: Int,
    val name: String,
    val email: String,
    val password: String
)
