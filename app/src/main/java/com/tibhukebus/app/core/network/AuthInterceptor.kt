package com.tibhukebus.app.core.network

import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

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
