package com.tibhukebus.app.foundation.auth

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.tibhukebus.app.foundation.network.AccessTokenStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber

class SessionStore(private val context: Context) : AccessTokenStore {

    private val prefs: SharedPreferences = openPrefs()

    private val _session = MutableStateFlow(readSession())
    val session: StateFlow<AuthSession?> = _session.asStateFlow()

    override val accessToken: String?
        get() = _session.value?.accessToken

    override fun isExpiringSoon(): Boolean {
        val expiresAt = _session.value?.expiresAt ?: return false
        return System.currentTimeMillis() / 1000 >= expiresAt - EXPIRY_SKEW_SECONDS
    }

    fun save(session: AuthSession) {
        val expiresAt = session.expiresAt ?: (System.currentTimeMillis() / 1000 + session.expiresIn)
        prefs.edit()
            .putString(KEY_ACCESS, session.accessToken)
            .putString(KEY_REFRESH, session.refreshToken)
            .putLong(KEY_EXPIRES_AT, expiresAt)
            .putString(KEY_USER_ID, session.user?.id)
            .putString(KEY_EMAIL, session.user?.email)
            .apply()
        _session.value = session.copy(expiresAt = expiresAt)
    }

    override fun clear() {
        prefs.edit().clear().apply()
        _session.value = null
    }

    fun refreshToken(): String? = prefs.getString(KEY_REFRESH, null)

    /** The encrypted file can become unreadable (for example after a restore); start clean instead of crashing. */
    private fun openPrefs(): SharedPreferences =
        try {
            createPrefs()
        } catch (e: Exception) {
            Timber.w(e, "Secure session storage was unreadable and has been reset")
            context.deleteSharedPreferences(FILE_NAME)
            createPrefs()
        }

    private fun createPrefs(): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context,
            FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    private fun readSession(): AuthSession? {
        val access = prefs.getString(KEY_ACCESS, null) ?: return null
        val refresh = prefs.getString(KEY_REFRESH, null) ?: return null
        val id = prefs.getString(KEY_USER_ID, null)
        val user = if (id != null) AuthUser(id = id, email = prefs.getString(KEY_EMAIL, null)) else null
        return AuthSession(
            accessToken = access,
            refreshToken = refresh,
            expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0L).takeIf { it > 0 },
            user = user
        )
    }

    companion object {
        const val FILE_NAME = "tibhukebus_secure_session"
        private const val EXPIRY_SKEW_SECONDS = 60L
        private const val KEY_ACCESS = "access"
        private const val KEY_REFRESH = "refresh"
        private const val KEY_EXPIRES_AT = "expires_at"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_EMAIL = "email"
    }
}
