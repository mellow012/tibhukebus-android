package com.tibhukebus.app.foundation.network

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class JsonGuardInterceptorTest {

    private val client = OkHttpClient.Builder()
        .followRedirects(false)
        .addInterceptor(JsonGuardInterceptor())
        .build()

    private fun MockWebServer.request() = Request.Builder().url(url("/api/search/schedules")).build()

    @Test
    fun `json responses pass through`() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setHeader("Content-Type", "application/json").setBody("""{"success":true}"""))
        server.start()

        val response = client.newCall(server.request()).execute()

        assertEquals(200, response.code)
        server.shutdown()
    }

    @Test
    fun `an html page is turned into a friendly error`() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setHeader("Content-Type", "text/html").setBody("<!DOCTYPE html><html></html>"))
        server.start()

        val error = assertThrows(NetworkException::class.java) { client.newCall(server.request()).execute() }

        assertEquals(JsonGuardInterceptor.UNREACHABLE_MESSAGE, error.message)
        server.shutdown()
    }

    @Test
    fun `a redirect is not followed and becomes a friendly error`() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(307).setHeader("Location", server.url("/login").toString()))
        server.start()

        assertThrows(NetworkException::class.java) { client.newCall(server.request()).execute() }

        assertEquals(1, server.requestCount)
        server.shutdown()
    }

    @Test
    fun `requests marked as allowing files keep non-json bodies and lose the marker header`() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setHeader("Content-Type", "application/pdf").setBody("pdf"))
        server.start()
        val request = server.request().newBuilder().header(JsonGuardInterceptor.ALLOW_NON_JSON, "1").build()

        val response = client.newCall(request).execute()

        assertEquals(200, response.code)
        assertNull(server.takeRequest().headers[JsonGuardInterceptor.ALLOW_NON_JSON])
        server.shutdown()
    }
}
