package com.tibhukebus.app.foundation.network

import retrofit2.Response
import java.io.IOException

/** An error whose message is safe to show to the user. */
class NetworkException(message: String) : IOException(message)

/** Returns the body of a successful response, or throws a [NetworkException] with a friendly message. */
fun <T> Response<T>.bodyOrThrow(): T {
    if (isSuccessful) return body() ?: throw NetworkException("The server sent an empty response")
    throw NetworkException(
        when (code()) {
            401 -> "Your session has expired. Please sign in again."
            403 -> "You don't have access to this."
            404 -> "We couldn't find what you asked for."
            in 500..599 -> "The server had a problem. Please try again shortly."
            else -> "Something went wrong (${code()})."
        }
    )
}
