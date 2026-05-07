package com.goals.network.repository

import com.goals.network.client.RetrofitClient
import com.goals.network.data.ApiResponse
import com.goals.network.data.LoginRequest
import com.goals.network.data.LoginResponse
import com.goals.network.data.User
import com.goals.network.exception.NetworkException
import com.goals.network.service.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NetworkRepository {

    private val apiService = RetrofitClient.instance.create(ApiService::class.java)

    suspend fun <T> safeApiCall(apiCall: suspend () -> ApiResponse<T>): Result<T> {
        return try {
            // 1. 网络请求在 IO 线程执行
            val response = withContext(Dispatchers.IO) {
                // 步骤2：切换到 IO 线程，执行网络请求（耗时）
                apiCall()
            }

            // 步骤3：网络请求完成后，自动切回 Main 线程
            // 步骤4：在 Main 线程执行判断逻辑（快速）
            //✅ 这只是简单的内存判断
            //✅ 不涉及网络、文件、数据库等耗时操作
            //✅ 执行速度极快（纳秒级别）
            //✅ 在主线程执行完全没问题
            if (response.code in 200..299 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(NetworkException.ApiError(response.code, response.message))
            }
        } catch (e: Exception) {
            Result.failure(NetworkException.fromThrowable(e))
        }
    }

    suspend fun getUsers(): Result<List<User>> {
        return safeApiCall { apiService.getUsers() }
    }

    suspend fun getUserById(userId: Int): Result<User> {
        return safeApiCall { apiService.getUserById(userId) }
    }

    suspend fun login(username: String, password: String): Result<LoginResponse> {
        return safeApiCall {
            apiService.login(LoginRequest(username, password))
        }
    }

    suspend fun createUser(user: User): Result<User> {
        return safeApiCall { apiService.createUser(user) }
    }
}
