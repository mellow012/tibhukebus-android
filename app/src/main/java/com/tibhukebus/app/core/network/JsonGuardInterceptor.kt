package com.tibhukebus.app.core.network

import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber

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
