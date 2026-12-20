package com.tibhukebus.app.feature.auth

import android.content.Context
import android.credentials.CredentialManager
import android.credentials.GetCredentialException
import android.credentials.GetCredentialRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import timber.log.Timber

sealed class GoogleSignInResult {
    data class Success(val idToken: String, val rawNonce: String) : GoogleSignInResult()
    object Cancelled : GoogleSignInResult()
    object NoAccount : GoogleSignInResult()
    object Failed : GoogleSignInResult()
}

/** Asks Android's Credential Manager for a Google ID token. The caller passes it to Supabase. */
object GoogleSignIn {

    /** [context] must be an Activity context so the account picker can be shown. */
    suspend fun request(context: Context, webClientId: String): GoogleSignInResult {
        val rawNonce = GoogleNonce.generate()
        val option = GetSignInWithGoogleOption.Builder(webClientId)
            .setNonce(GoogleNonce.sha256Hex(rawNonce))
            .build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()

        return try {
            val credential = CredentialManager.create(context).getCredential(context, request).credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                GoogleSignInResult.Success(idToken = token, rawNonce = rawNonce)
            } else {
                GoogleSignInResult.Failed
            }
        } catch (e: GetCredentialCancellationException) {
            GoogleSignInResult.Cancelled
        } catch (e: NoCredentialException) {
            GoogleSignInResult.NoAccount
        } catch (e: GetCredentialException) {
            Timber.w(e, "Google sign-in failed")
            GoogleSignInResult.Failed
        } catch (e: GoogleIdTokenParsingException) {
            Timber.w(e, "Google returned a token that could not be read")
            GoogleSignInResult.Failed
        }
    }
}
