package com.tibhukebus.app.foundation.network

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeTokenStore(initial: String?) : AccessTokenStore {
    override var accessToken: String? = initial
    var cleared = false
    override fun clear() {
        cleared = true
        accessToken = null
    }
}

class AuthInterceptorTest {
    @Test
    fun `401 refreshes once and retries with refreshed token`() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(401))
        server.enqueue(MockResponse().setResponseCode(200).setBody("ok"))
        server.start()

        val store = FakeTokenStore("old-token")
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(store) { "new-token" })
            .build()

        val response = client.newCall(Request.Builder().url(server.url("/api/bookings")).build()).execute()

        assertEquals(200, response.code)
        assertEquals("Bearer old-token", server.takeRequest().headers["Authorization"])
        assertEquals("Bearer new-token", server.takeRequest().headers["Authorization"])
        assertTrue(!store.cleared)
        server.shutdown()
    }

    @Test
    fun `failed refresh signs out`() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(401))
        server.enqueue(MockResponse().setResponseCode(401))
        server.start()

        val store = FakeTokenStore("expired-token")
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(store) { null })
            .build()

        val response = client.newCall(Request.Builder().url(server.url("/api/bookings")).build()).execute()

        assertEquals(401, response.code)
        assertTrue(store.cleared)
        server.takeRequest()
        server.takeRequest()
        server.shutdown()
    }
}
