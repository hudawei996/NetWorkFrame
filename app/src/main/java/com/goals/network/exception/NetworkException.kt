package com.goals.network.exception

import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed class NetworkException : Exception() {
    object NoInternet : NetworkException()
    object Timeout : NetworkException()
    data class ServerError(val code: Int, override val message: String) : NetworkException()
    data class ApiError(val code: Int, override val message: String) : NetworkException()
    data class Unknown(val throwable: Throwable) : NetworkException()

    override val message: String
        get() = when (this) {
            is NoInternet -> "网络连接失败，请检查网络设置"
            is Timeout -> "请求超时，请稍后重试"
            is ServerError -> "服务器错误: $code - $message"
            is ApiError -> "接口错误: $code - $message"
            is Unknown -> "未知错误: ${throwable.message}"
        }

    companion object {
        fun fromThrowable(throwable: Throwable): NetworkException {
            //
            return when (throwable) {
                is UnknownHostException -> NoInternet
                is SocketTimeoutException -> Timeout
                is IOException -> NoInternet
                is NetworkException -> this
                else -> Unknown(throwable)
            } as NetworkException
        }
    }
}
