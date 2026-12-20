package com.tibhukebus.app.feature.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GoogleNonceTest {

    @Test
    fun `sha256 of a known value matches the standard test vector`() {
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            GoogleNonce.sha256Hex("abc")
        )
    }

    @Test
    fun `generated nonces are 32 hex characters and differ each time`() {
        val a = GoogleNonce.generate()
        val b = GoogleNonce.generate()
        assertEquals(32, a.length)
        assertTrue(a.all { it in '0'..'9' || it in 'a'..'f' })
        assertFalse(a == b)
    }
}
