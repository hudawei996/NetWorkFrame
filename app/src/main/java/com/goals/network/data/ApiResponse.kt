package com.goals.network.data

data class ApiResponse<T>(
    val code: Int,
    val message: String,
    val data: T?
)

data class User(
    val id: Int,
    val username: String,
    val email: String
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val user: User
)
