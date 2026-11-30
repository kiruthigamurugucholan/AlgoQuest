package com.example.myapplication.data.repository

import android.content.Context
import android.util.Log
import com.example.myapplication.data.model.request.ForgotPasswordRequest
import com.example.myapplication.data.model.request.GoogleLoginRequest
import com.example.myapplication.data.model.request.LoginRequest
import com.example.myapplication.data.model.request.PersonalizeRequest
import com.example.myapplication.data.model.request.RegisterRequest
import com.example.myapplication.data.model.request.ResetPasswordRequest
import com.example.myapplication.data.model.response.ApiResponse
import com.example.myapplication.data.model.response.AuthData
import com.example.myapplication.data.model.response.UserDto
import com.example.myapplication.data.remote.ApiService
import com.example.myapplication.data.remote.RetrofitClient
import com.example.myapplication.data.remote.TokenManager
import com.example.myapplication.reminder.ReminderScheduler
import com.google.gson.JsonParser
import retrofit2.Response

class AuthRepository(context: Context) {
    private val appContext: Context = context.applicationContext
    private val api: ApiService get() = RetrofitClient.getApiService(appContext)
    private val tokenManager: TokenManager = TokenManager.getInstance(appContext)

    suspend fun register(name: String, email: String, pass: String): Result<AuthData> {
        return try {
            val response = api.register(RegisterRequest(name, email, pass))
            if (response.isSuccessful && response.body()?.success == true && response.body()?.data != null) {
                val authData = response.body()!!.data!!
                tokenManager.saveAuth(authData.token, authData.user)
                Log.i("AlgoQuestReminder", "AuthRepository: Login success for ${authData.user.email}. Restoring reminders...")
                ReminderScheduler.restoreEnabledReminders(appContext)
                Result.success(authData)
            } else {
                val errorMsg = parseErrorMessage(response)
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            val friendlyMsg = when (e) {
                is java.net.ConnectException -> "Cannot connect to server. Ensure Apache and MySQL are running in XAMPP."
                is java.net.SocketTimeoutException -> "Server connection timed out. Please check your network."
                else -> e.localizedMessage ?: "Network error. Please try again."
            }
            Result.failure(Exception(friendlyMsg))
        }
    }

    suspend fun login(email: String, pass: String): Result<AuthData> {
        return try {
            val response = api.login(LoginRequest(email, pass))
            if (response.isSuccessful && response.body()?.success == true && response.body()?.data != null) {
                val authData = response.body()!!.data!!
                tokenManager.saveAuth(authData.token, authData.user)
                Log.i("AlgoQuestReminder", "AuthRepository: Login success for ${authData.user.email}. Restoring reminders...")
                ReminderScheduler.restoreEnabledReminders(appContext)
                Result.success(authData)
            } else {
                val errorMsg = parseErrorMessage(response)
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            val friendlyMsg = when (e) {
                is java.net.ConnectException -> "Cannot connect to server. Ensure Apache and MySQL are running in XAMPP."
                is java.net.SocketTimeoutException -> "Server connection timed out. Please check your network."
                else -> e.localizedMessage ?: "Network error. Please try again."
            }
            Result.failure(Exception(friendlyMsg))
        }
    }

    suspend fun loginWithGoogle(idToken: String): Result<AuthData> {
        return try {
            val response = api.loginWithGoogle(GoogleLoginRequest(idToken))
            if (response.isSuccessful && response.body()?.success == true && response.body()?.data != null) {
                val authData = response.body()!!.data!!
                tokenManager.saveAuth(authData.token, authData.user)
                Log.i("AlgoQuestReminder", "AuthRepository: Google login success for ${authData.user.email}. Restoring reminders...")
                ReminderScheduler.restoreEnabledReminders(appContext)
                Result.success(authData)
            } else {
                val errorMsg = parseErrorMessage(response)
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            val friendlyMsg = when (e) {
                is java.net.ConnectException -> "Cannot connect to server. Ensure Apache and MySQL are running in XAMPP."
                is java.net.SocketTimeoutException -> "Server connection timed out. Please check your network."
                else -> e.localizedMessage ?: "Google authentication error."
            }
            Result.failure(Exception(friendlyMsg))
        }
    }

    suspend fun loginWithGoogle(): Result<AuthData> {
        return Result.failure(Exception("Google Sign-In requires a Google ID token."))
    }

    suspend fun forgotPassword(email: String): Result<String> {
        return try {
            val response = api.forgotPassword(ForgotPasswordRequest(email))
            if (response.isSuccessful && response.body()?.success == true) {
                val msg = response.body()?.message ?: "If an account exists with that email address, a password reset link has been sent."
                Result.success(msg)
            } else {
                val errorMsg = parseErrorMessage(response)
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            val friendlyMsg = when (e) {
                is java.net.ConnectException -> "Cannot connect to server. Ensure Apache and MySQL are running in XAMPP."
                is java.net.SocketTimeoutException -> "Server connection timed out. Please check your network."
                else -> e.localizedMessage ?: "Failed to send reset email. Please try again."
            }
            Result.failure(Exception(friendlyMsg))
        }
    }

    suspend fun resetPassword(token: String, newPass: String): Result<String> {
        return try {
            val response = api.resetPassword(ResetPasswordRequest(token, newPass))
            if (response.isSuccessful && response.body()?.success == true) {
                val msg = response.body()?.message ?: "Password reset successfully. Please log in with your new password."
                Result.success(msg)
            } else {
                val errorMsg = parseErrorMessage(response)
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            val friendlyMsg = when (e) {
                is java.net.ConnectException -> "Cannot connect to server. Ensure Apache and MySQL are running in XAMPP."
                is java.net.SocketTimeoutException -> "Server connection timed out. Please check your network."
                else -> e.localizedMessage ?: "Failed to reset password. Please try again."
            }
            Result.failure(Exception(friendlyMsg))
        }
    }

    suspend fun personalize(goal: String, level: String, dailyMinutes: Int): Result<Unit> {
        return try {
            val response = api.personalize(PersonalizeRequest(goal, level, dailyMinutes))
            if (response.isSuccessful && response.body()?.success == true) {
                tokenManager.getUser()?.let { current ->
                    val updated = current.copy(goal = goal, skillLevel = level, dailyMinutes = dailyMinutes)
                    tokenManager.saveAuth(tokenManager.getToken() ?: "bearer_token", updated)
                }
                Result.success(Unit)
            } else {
                val errorMsg = parseErrorMessage(response)
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val errString = response.errorBody()?.string()
            if (!errString.isNullOrBlank()) {
                val element = JsonParser.parseString(errString)
                if (element.isJsonObject) {
                    val obj = element.asJsonObject
                    if (obj.has("message") && !obj.get("message").isJsonNull) {
                        return obj.get("message").asString
                    }
                }
            }
            val body = response.body() as? ApiResponse<*>
            if (body?.message?.isNotBlank() == true) {
                return body.message
            }
            "Server error (${response.code()})"
        } catch (_: Exception) {
            "Server error (${response.code()})"
        }
    }

    suspend fun logout() {
        Log.i("AlgoQuestReminder", "AuthRepository: User logout initiated.")
        try {
            api.logout()
        } catch (_: Exception) {}
        tokenManager.clear()
        RetrofitClient.resetSession()
        ReminderScheduler.cancelAllReminders(appContext)
        Log.i("AlgoQuestReminder", "AuthRepository: Logout completed. Reminders cancelled.")
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    fun getSavedUser(): UserDto? = tokenManager.getUser()
}
