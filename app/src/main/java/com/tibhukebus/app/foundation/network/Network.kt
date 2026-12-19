package com.tibhukebus.app.foundation.network

import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import timber.log.Timber

fun foundationJson() = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = true
    coerceInputValues = true
}

/** Where the interceptor reads the current access token from. */
interface AccessTokenStore {
    val accessToken: String?

    /** True when the token is about to expire and should be refreshed before use. */
    fun isExpiringSoon(): Boolean = false

    fun clear()
}

/**
 * Adds the bearer token, refreshes it shortly before it expires, and retries once on a 401.
 * [refresh] is blocking and returns the new access token, or null if refreshing failed.
 */
class AuthInterceptor(
    private val tokens: AccessTokenStore,
    private val refresh: () -> String?
) : Interceptor {
    private val lock = Any()

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        var token = tokens.accessToken
        if (token != null && tokens.isExpiringSoon()) {
            token = refreshOnce(token) ?: token
        }

        val response = chain.proceed(original.withBearer(token))
        if (response.code != 401 || token == null) return response

        val fresh = refreshOnce(token)
        if (fresh == null) {
            tokens.clear()
            return response
        }
        response.close()
        return chain.proceed(original.withBearer(fresh))
    }

    /** Only one thread refreshes; the others reuse the token it produced. */
    private fun refreshOnce(stale: String): String? = synchronized(lock) {
        val current = tokens.accessToken
        if (current != null && current != stale) current else refresh()
    }

    private fun Request.withBearer(token: String?): Request =
        if (token == null) this else newBuilder().header("Authorization", "Bearer $token").build()
}

/**
 * Turns redirects and non-JSON bodies (login pages, error pages) into a friendly error
 * instead of letting the JSON parser fail on HTML. Add [ALLOW_NON_JSON] to a request
 * for endpoints that legitimately return files.
 */
class JsonGuardInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val allowNonJson = request.header(ALLOW_NON_JSON) != null
        val outgoing = if (allowNonJson) request.newBuilder().removeHeader(ALLOW_NON_JSON).build() else request

        val response = chain.proceed(outgoing)
        if (allowNonJson) return response

        val contentType = response.header("Content-Type").orEmpty()
        val isJson = contentType.contains("json", ignoreCase = true)
        val isEmpty = contentType.isBlank() && response.body.contentLength() == 0L
        if (response.isRedirect || !(isJson || isEmpty)) {
            Timber.w("Unexpected API response: %d '%s' for %s", response.code, contentType, request.url.encodedPath)
            response.close()
            throw NetworkException(UNREACHABLE_MESSAGE)
        }
        return response
    }

    companion object {
        const val ALLOW_NON_JSON = "X-Allow-Non-Json"
        const val UNREACHABLE_MESSAGE = "Could not reach the server, try again"
    }
}
