package com.example.myapplication.auth

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.example.myapplication.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

class GoogleSignInCancelledException(message: String = "Google Sign-In was cancelled by the user.") : Exception(message)
class GoogleConfigMissingException(message: String) : Exception(message)

object GoogleAuthManager {
    private const val TAG = "AlgoQuestGoogleAuth"

    fun getGoogleWebClientId(context: Context): String {
        return try {
            val resId = context.resources.getIdentifier("google_web_client_id", "string", context.packageName)
            if (resId != 0) context.getString(resId).trim() else ""
        } catch (_: Exception) {
            ""
        }
    }

    fun isConfigured(context: Context): Boolean {
        val clientId = getGoogleWebClientId(context)
        return clientId.isNotEmpty() && !clientId.startsWith("YOUR_GOOGLE_WEB_CLIENT_ID")
    }

    suspend fun signInWithGoogle(context: Context): Result<String> {
        val clientId = getGoogleWebClientId(context)
        if (!isConfigured(context)) {
            Log.w(TAG, "Google Web Client ID is not configured: '$clientId'")
            return Result.failure(
                GoogleConfigMissingException(
                    "Google Sign-In is not configured yet. Please set your Google OAuth Web Client ID in res/values/google_auth.xml."
                )
            )
        }

        return try {
            val credentialManager = CredentialManager.create(context)

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(clientId)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            Log.i(TAG, "Launching CredentialManager account picker with clientId=$clientId...")
            val result = credentialManager.getCredential(context, request)

            when (val credential = result.credential) {
                is CustomCredential -> {
                    if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                        val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                        val idToken = googleIdTokenCredential.idToken
                        Log.i(TAG, "Google ID token retrieved successfully (length=${idToken.length})")
                        Result.success(idToken)
                    } else {
                        Log.e(TAG, "Unexpected CustomCredential type: ${credential.type}")
                        Result.failure(Exception("Unexpected credential type: ${credential.type}"))
                    }
                }
                else -> {
                    Log.e(TAG, "Unexpected credential instance: ${credential::class.java.name}")
                    Result.failure(Exception("Unsupported credential returned."))
                }
            }
        } catch (e: GetCredentialCancellationException) {
            Log.d(TAG, "Google sign-in cancelled by user.")
            Result.failure(GoogleSignInCancelledException())
        } catch (e: GetCredentialException) {
            Log.e(TAG, "CredentialManager error: ${e.message}")
            Result.failure(Exception(e.message ?: "Failed to sign in with Google."))
        } catch (e: Exception) {
            Log.e(TAG, "Google sign-in exception: ${e.message}", e)
            Result.failure(e)
        }
    }
}
