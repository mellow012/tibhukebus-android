package com.tibhukebus.app.foundation.network

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeTokenStore(initial: String?, private val expiring: Boolean = false) : AccessTokenStore {
    override var accessToken: String? = initial
    var cleared = false
    override fun isExpiringSoon() = expiring
    override fun clear() {
        cleared = true
        accessToken = null
    }
}

class AuthInterceptorTest {

    private fun client(store: AccessTokenStore, refresh: () -> String?) = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(store, refresh))
        .build()

    private fun MockWebServer.get() = Request.Builder().url(url("/api/bookings")).build()

    @Test
    fun `401 refreshes once and retries with the new token`() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(401))
        server.enqueue(MockResponse().setResponseCode(200).setBody("ok"))
        server.start()
        val store = FakeTokenStore("old-token")

        val response = client(store) { "new-token" }.newCall(server.get()).execute()

        assertEquals(200, response.code)
        assertEquals("Bearer old-token", server.takeRequest().headers["Authorization"])
        assertEquals("Bearer new-token", server.takeRequest().headers["Authorization"])
        assertFalse(store.cleared)
        server.shutdown()
    }

    @Test
    fun `failed refresh signs out and returns the 401`() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(401))
        server.start()
        val store = FakeTokenStore("expired-token")

        val response = client(store) { null }.newCall(server.get()).execute()

        assertEquals(401, response.code)
        assertTrue(store.cleared)
        assertEquals(1, server.requestCount)
        server.shutdown()
    }

    @Test
    fun `a token that is about to expire is refreshed before the request`() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(200).setBody("ok"))
        server.start()
        val store = FakeTokenStore("old-token", expiring = true)

        client(store) { "fresh-token" }.newCall(server.get()).execute()

        assertEquals("Bearer fresh-token", server.takeRequest().headers["Authorization"])
        server.shutdown()
    }

    @Test
    fun `requests without a session are sent without an Authorization header`() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(200).setBody("ok"))
        server.start()

        client(FakeTokenStore(null)) { null }.newCall(server.get()).execute()

        assertEquals(null, server.takeRequest().headers["Authorization"])
        server.shutdown()
    }
}
