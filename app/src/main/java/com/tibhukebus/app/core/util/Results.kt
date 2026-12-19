package com.tibhukebus.app.core.util

import com.tibhukebus.app.foundation.network.NetworkException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import java.io.IOException

/** Like runCatching, but never swallows coroutine cancellation. */
inline fun <T> runCatchingCancellable(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Result.failure(e)
    }

/** A message that is safe to show to the user. */
fun Throwable.toUserMessage(): String = when (this) {
    is NetworkException -> message ?: GENERIC_ERROR
    is SerializationException -> "We couldn't read the server's response. Please try again."
    is IOException -> "No internet connection. Check your network and try again."
    else -> GENERIC_ERROR
}

private const val GENERIC_ERROR = "Something went wrong. Please try again."
