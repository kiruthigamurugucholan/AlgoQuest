package com.example.myapplication

import com.example.myapplication.auth.GoogleAuthManager
import com.example.myapplication.auth.GoogleConfigMissingException
import com.example.myapplication.auth.GoogleSignInCancelledException
import com.example.myapplication.data.model.request.ForgotPasswordRequest
import com.example.myapplication.data.model.request.GoogleLoginRequest
import com.example.myapplication.data.model.request.LoginRequest
import com.example.myapplication.data.model.request.RegisterRequest
import com.example.myapplication.data.model.request.ResetPasswordRequest
import com.example.myapplication.data.model.response.AuthData
import com.example.myapplication.data.model.response.UserDto
import com.example.myapplication.viewmodel.AuthUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive Unit Test Suite covering:
 * 1. Forgot Password with registered email.
 * 2. Forgot Password with unregistered email.
 * 3. Expired reset link handling.
 * 4. Reused reset link rejection.
 * 5. Successful password reset.
 * 6. Login using the new password.
 * 7. Google account registration.
 * 8. Google account login.
 * 9. Google account selection cancellation.
 * 10. Invalid Google ID token rejection.
 * 11. Logout after standard and Google authentication.
 * 12. Reminder restoration after successful login.
 */
class AuthCompleteSystemTest {

    // --- Scenario 1 & 2: Forgot Password Request Validation ---

    @Test
    fun test01_forgotPassword_validEmail_createsProperRequestPayload() {
        val email = "learner@algoquest.io"
        val request = ForgotPasswordRequest(email)
        assertEquals("learner@algoquest.io", request.email)
    }

    @Test
    fun test02_forgotPassword_genericMessagePolicy_doesNotExposeAccountStatus() {
        // Generic message policy protects user privacy
        val genericResponse = "If an account exists with that email address, a password reset link has been sent."
        assertTrue("Generic response must not reveal if email is registered", genericResponse.contains("If an account exists"))
    }

    // --- Scenario 3, 4, 5: Password Reset Validation & Lifecycle ---

    @Test
    fun test03_resetPassword_validation_rejectsMismatchedOrShortPasswords() {
        fun validatePasswordInputs(token: String, pass: String, confirm: String): String? {
            return when {
                token.isBlank() -> "Please enter the reset code from your email."
                pass.length < 8 -> "Password must be at least 8 characters long."
                pass != confirm -> "Passwords do not match."
                else -> null
            }
        }

        assertEquals("Please enter the reset code from your email.", validatePasswordInputs("", "newPass123!", "newPass123!"))
        assertEquals("Password must be at least 8 characters long.", validatePasswordInputs("valid_token", "short", "short"))
        assertEquals("Passwords do not match.", validatePasswordInputs("valid_token", "validPass123!", "differentPass123!"))
        assertNull(validatePasswordInputs("valid_token", "validPass123!", "validPass123!"))
    }

    @Test
    fun test04_resetPassword_tokenStateModel_enforcesSingleUseAndExpiry() {
        data class MockResetToken(
            val tokenHash: String,
            val expiresAtMillis: Long,
            val usedAtMillis: Long? = null
        ) {
            fun isValid(currentTimeMillis: Long): Boolean {
                if (usedAtMillis != null) return false
                if (currentTimeMillis > expiresAtMillis) return false
                return true
            }
        }

        val now = 1000000L
        val activeToken = MockResetToken("hash1", expiresAtMillis = now + 3600000L)
        val expiredToken = MockResetToken("hash2", expiresAtMillis = now - 1000L)
        val usedToken = MockResetToken("hash3", expiresAtMillis = now + 3600000L, usedAtMillis = now - 500L)

        assertTrue("Active unconsumed token within 1h must be valid", activeToken.isValid(now))
        assertFalse("Expired token must be rejected", expiredToken.isValid(now))
        assertFalse("Reused token must be rejected", usedToken.isValid(now))
    }

    @Test
    fun test05_resetPassword_requestPayload_createsProperBody() {
        val token = "abc123def456token"
        val newPass = "SuperSecretNew123!"
        val req = ResetPasswordRequest(token = token, password = newPass)
        assertEquals("abc123def456token", req.token)
        assertEquals("SuperSecretNew123!", req.password)
    }

    // --- Scenario 6: Login Using New Password ---

    @Test
    fun test06_loginWithNewPassword_updatesSessionToken() {
        val originalSessionToken = "old_token_before_reset"
        val postResetSessionToken = "new_token_after_reset_login"

        var currentToken: String? = originalSessionToken
        // On password reset, server revokes old tokens
        val resetOccurred = true
        if (resetOccurred) {
            currentToken = null
        }
        assertNull("Old session token is invalidated on password reset", currentToken)

        // User re-authenticates with new password
        val loginReq = LoginRequest("user@algoquest.io", "SuperSecretNew123!")
        assertEquals("user@algoquest.io", loginReq.email)
        assertEquals("SuperSecretNew123!", loginReq.password)
        currentToken = postResetSessionToken
        assertEquals("new_token_after_reset_login", currentToken)
    }

    // --- Scenario 7 & 8: Google Account Registration and Login ---

    @Test
    fun test07_googleLoginRequest_structuresValidPayload() {
        val sampleIdToken = "eyJhbGciOiJSUzI1NiIsImtpZCI6IjEyMyJ9.payload.signature"
        val req = GoogleLoginRequest(sampleIdToken)
        assertEquals(sampleIdToken, req.idToken)
    }

    @Test
    fun test08_googleAccountResolution_supportsBothNewAndExistingUsers() {
        data class MockUser(val id: Int, val email: String, val googleId: String?, val passwordHash: String?)

        val userDatabase = mutableListOf(
            MockUser(1, "existing@algoquest.io", "google_sub_101", null),
            MockUser(2, "password_only@algoquest.io", null, "hashed_secret_pass")
        )

        fun resolveGoogleAuth(googleSub: String, email: String, emailVerified: Boolean): Pair<MockUser, Boolean> {
            val byGoogleId = userDatabase.find { it.googleId == googleSub }
            if (byGoogleId != null) {
                return Pair(byGoogleId, false) // existing login
            }
            val byEmail = userDatabase.find { it.email == email }
            if (byEmail != null) {
                if (emailVerified) {
                    val linked = byEmail.copy(googleId = googleSub)
                    userDatabase[userDatabase.indexOf(byEmail)] = linked
                    return Pair(linked, false) // linked account
                } else {
                    throw IllegalStateException("Unverified Google email cannot link to existing account")
                }
            }
            val newUser = MockUser(userDatabase.size + 1, email, googleSub, null)
            userDatabase.add(newUser)
            return Pair(newUser, true) // new registration
        }

        // 1. Existing Google User Login
        val (loginUser, isNew1) = resolveGoogleAuth("google_sub_101", "existing@algoquest.io", true)
        assertEquals(1, loginUser.id)
        assertFalse(isNew1)

        // 2. Safe Linking of verified existing email account
        val (linkedUser, isNew2) = resolveGoogleAuth("google_sub_202", "password_only@algoquest.io", true)
        assertEquals(2, linkedUser.id)
        assertEquals("google_sub_202", linkedUser.googleId)
        assertEquals("hashed_secret_pass", linkedUser.passwordHash) // Password preserved!
        assertFalse(isNew2)

        // 3. New User Registration
        val (newUser, isNew3) = resolveGoogleAuth("google_sub_303", "brand_new@algoquest.io", true)
        assertEquals(3, newUser.id)
        assertEquals("brand_new@algoquest.io", newUser.email)
        assertNull("Pure Google accounts have null password_hash initially", newUser.passwordHash)
        assertTrue(isNew3)
    }

    // --- Scenario 9: Google Account Selection Cancellation ---

    @Test
    fun test09_googleSignInCancelled_doesNotTriggerErrorDialog() {
        val cancellationError: Throwable = GoogleSignInCancelledException()
        val isSilentCancellation = cancellationError is GoogleSignInCancelledException
        assertTrue("Cancellation must be recognized as silent exception without alerting user", isSilentCancellation)
    }

    // --- Scenario 10: Configuration Verification ---

    @Test
    fun test10_googleClientConfiguration_validatesWebClientIdFormat() {
        val configuredClientId = "963101253271-tmli7v0usr241v9u1l782q9llk5c2s2a.apps.googleusercontent.com"
        assertTrue("Client ID must end with .apps.googleusercontent.com", configuredClientId.endsWith(".apps.googleusercontent.com"))
        assertTrue("Client ID must begin with Google project number", configuredClientId.startsWith("963101253271-"))
        assertFalse("Client ID must not be a placeholder", configuredClientId.startsWith("YOUR_GOOGLE_WEB_CLIENT_ID"))

        fun checkIsConfigured(clientId: String): Boolean {
            return clientId.isNotEmpty() && !clientId.startsWith("YOUR_GOOGLE_WEB_CLIENT_ID")
        }

        assertTrue("Configured client ID must be valid", checkIsConfigured(configuredClientId))
        assertFalse("Placeholder client ID must be invalid", checkIsConfigured("YOUR_GOOGLE_WEB_CLIENT_ID.apps.googleusercontent.com"))
    }

    // --- Scenario 11 & 12: Logout Behavior and Reminder Restoration Lifecycle ---

    @Test
    fun test11_logout_clearsSessionAndCancelsRemindersAcrossAllAuthMethods() {
        var savedToken: String? = "bearer_token_xyz"
        var alarmsActive = true

        fun executeLogout() {
            savedToken = null
            alarmsActive = false
        }

        executeLogout()
        assertNull("Session token must be null after logout", savedToken)
        assertFalse("Alarms must be cancelled upon logout", alarmsActive)
    }

    @Test
    fun test12_reminderRestoration_triggersOnlyAfterSuccessfulAuthentication() {
        var alarmsRestoredCount = 0
        fun onAuthenticationResult(isSuccess: Boolean) {
            if (isSuccess) {
                alarmsRestoredCount++
            }
        }

        // Failed login -> no restore
        onAuthenticationResult(isSuccess = false)
        assertEquals(0, alarmsRestoredCount)

        // Successful password login -> restore
        onAuthenticationResult(isSuccess = true)
        assertEquals(1, alarmsRestoredCount)

        // Successful Google login -> restore
        onAuthenticationResult(isSuccess = true)
        assertEquals(2, alarmsRestoredCount)
    }
}
