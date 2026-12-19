package com.tibhukebus.app.foundation.network

import okhttp3.ResponseBody
import retrofit2.Converter
import retrofit2.Response
import retrofit2.Retrofit
import java.io.IOException
import java.lang.reflect.Type

sealed class NetworkResponse<out T> {
    data class Success<T>(val data: T) : NetworkResponse<T>()
    data class Error(val message: String, val code: Int? = null) : NetworkResponse<Nothing>()
}

class NetworkException(val errorMessage: String) : IOException(errorMessage)

fun <T> Response<T>.toNetworkResponse(): T {
    if (isSuccessful) {
        return body() ?: throw NetworkException("Empty response body")
    } else {
        val contentType = errorBody()?.contentType()?.toString() ?: ""
        if (!contentType.contains("application/json", ignoreCase = true)) {
            throw NetworkException("Could not reach the server, try again")
        }
        // Handle JSON errors if needed, otherwise generic
        throw NetworkException("Server error: ${code()}")
    }
}
