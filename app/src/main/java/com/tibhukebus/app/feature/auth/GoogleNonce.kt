package com.tibhukebus.app.feature.auth

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Google signs a hash of this nonce into the ID token, and Supabase checks it against the raw value,
 * so a token captured from one sign-in cannot be replayed for another.
 */
object GoogleNonce {
    fun generate(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    fun sha256Hex(value: String): String =
        MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8)).toHex()

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}
