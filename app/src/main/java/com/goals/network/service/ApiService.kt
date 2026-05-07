package com.goals.network.service

import com.goals.network.data.ApiResponse
import com.goals.network.data.LoginRequest
import com.goals.network.data.LoginResponse
import com.goals.network.data.User
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @GET("users")
    suspend fun getUsers(): ApiResponse<List<User>>

    @GET("users/{id}")
    suspend fun getUserById(@Path("id") userId: Int): ApiResponse<User>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<LoginResponse>

    @POST("users")
    suspend fun createUser(@Body user: User): ApiResponse<User>
}
