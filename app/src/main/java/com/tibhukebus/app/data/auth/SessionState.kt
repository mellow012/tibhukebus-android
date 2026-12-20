package com.tibhukebus.app.data.auth


sealed class SessionState {
    /** Kept for the splash screen round; the session is now known synchronously at startup. */
    object Loading : SessionState()
    object Unauthenticated : SessionState()
    data class Authenticated(val session: AuthSession) : SessionState()
}

/** An auth failure whose message is safe to show to the user. */
open class AuthException(message: String) : Exception(message)

/** Sign-up worked, but the account must be confirmed from an email before signing in. */
class EmailConfirmationRequiredException :
    AuthException("Account created. Check your email to confirm it, then sign in.")
