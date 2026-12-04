package com.example.unipool.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unipool.driver.data.Driver
import com.example.unipool.rider.data.Rider
import com.example.unipool.utils.supabaseClient
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.OTP
import io.github.jan.supabase.postgrest.postgrest
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

class AuthViewModel : ViewModel() {

    private val _authUiState = MutableStateFlow<AuthUiState>(AuthUiState.Uninitialized)
    val authUiState: StateFlow<AuthUiState> get() = _authUiState

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password

    private val _passwordVisibility = MutableStateFlow(false)
    val passwordVisibility: StateFlow<Boolean> = _passwordVisibility

    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber: StateFlow<String> = _phoneNumber

    private val _otp = MutableStateFlow("")
    val otp: StateFlow<String> = _otp

    val togglePasswordVisibility: () -> Unit = {
        _passwordVisibility.value = !_passwordVisibility.value
    }

    val onPasswordChange: (String) -> Unit = { newPassword ->
        _password.value = newPassword
    }
    val onEmailChange: (String) -> Unit = { newEmail ->
        _email.value = newEmail
    }
    val onPhoneNumberChange: (String) -> Unit = { newPhoneNumber ->
        _phoneNumber.value = newPhoneNumber
    }

    fun showError(message: String) {
        _authUiState.value = AuthUiState.Error(message)
    }

    val onOtpChange: (String) -> Unit = { newOtp ->
        _otp.value = newOtp
    }

    //Store Driver Data
    fun storeDriverData(driver: Driver) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["driver"].insert(driver)
                _authUiState.value = AuthUiState.Success
            } catch (e: Exception) {
                _authUiState.value = AuthUiState.Error(mapErrorMessage(e.message))
                mapErrorMessage(e.message)
            }
        }
    }

    //Sign up user with email and password


    fun signUpUserWithEmailAndPassword(
        email: String,
        password: String,
        phoneNumber: String
    ) {
        val cleanEmail = email.trim().lowercase()
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _authUiState.value = AuthUiState.Error("Enter a valid email address.")
            return
        }
        PasswordPolicy.problem(password)?.let {
            _authUiState.value = AuthUiState.Error(it)
            return
        }
        _authUiState.value = AuthUiState.Loading
        viewModelScope.launch {
            try {
                supabaseClient.auth.signUpWith(Email) {
                    this.email = cleanEmail
                    this.password = password

                    // ✅ Store phone number in metadata
                    this.data = buildJsonObject {
                        put("phoneNumber", JsonPrimitive(phoneNumber))
                    }
                }
                _authUiState.value = AuthUiState.Success
            } catch (e: Exception) {
                Log.e("AuthViewModel", "signUpUserWithEmailAndPassword failed", e)
                _authUiState.value = AuthUiState.Error(mapErrorMessage(e))
            }
        }
    }
    //sign in user with email and password
    fun signInUserWithEmailAndPassword(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authUiState.value = AuthUiState.Error("Enter your email and password.")
            return
        }
        _authUiState.value = AuthUiState.Loading
        viewModelScope.launch {
            try {
                supabaseClient.auth.signInWith(Email) {
                    this.email = email.trim()
                    this.password = password
                }
                _authUiState.value = AuthUiState.Success
            } catch (e: Exception) {
                Log.e("AuthViewModel", "signInUserWithEmailAndPassword failed", e)
                _authUiState.value = AuthUiState.Error(mapErrorMessage(e))
            }
        }
    }

    //sign in rider with otp
    fun signUpUser(email: String, phoneNumber: Int) {
        viewModelScope.launch {
            try {
                supabaseClient.auth.signInWith(OTP) {
                    this.email = email
                    this.data = buildJsonObject {
                        put("phoneNumber", JsonPrimitive(phoneNumber))
                    }
                }
                _authUiState.value = AuthUiState.Success
            } catch (e: Exception) {
                _authUiState.value = AuthUiState.Error(mapErrorMessage(e.message))
                mapErrorMessage(e.message)
            }
        }
    }

    //Verify OTP
    fun verifyOtp(email: String, otp: String) {
        viewModelScope.launch {
            try {
                supabaseClient.auth.verifyEmailOtp(
                    type = OtpType.Email.EMAIL,
                    email = email,
                    token = otp
                )
                _authUiState.value = AuthUiState.Success
            } catch (e: Exception) {
                _authUiState.value = AuthUiState.Error(mapErrorMessage(e.message))
                mapErrorMessage(e.message)
            }
        }
    }

    // sign up rider with OTP
    fun signInUser(email: String) {
        viewModelScope.launch {
            try {
                supabaseClient.auth.signInWith(OTP) {
                    this.email = email
                }
                _authUiState.value = AuthUiState.Success
            } catch (e: Exception) {
                _authUiState.value = AuthUiState.Error(mapErrorMessage(e.message))
                mapErrorMessage(e.message)
            }
        }
    }

    //Sign out user
    fun signOutUser() {
        viewModelScope.launch {
            try {
                supabaseClient.auth.signOut()
                _authUiState.value = AuthUiState.Success
            } catch (e: Exception) {
                _authUiState.value = AuthUiState.Error(mapErrorMessage(e.message))
                mapErrorMessage(e.message)
            }
        }
    }

    private fun mapErrorMessage(error: Throwable): String {
        val msg = generateSequence(error) { it.cause }
            .mapNotNull { it.message }
            .joinToString(" | ")
            .ifBlank { "unknown error occurred" }
        return mapErrorMessage(msg)
    }

    private fun mapErrorMessage(message: String?): String {
        val msg = message ?: "unknown error occurred"
        return when {
            msg.contains("http request", ignoreCase = true) ||
                    msg.contains("failed to connect", ignoreCase = true) ||
                    msg.contains("unable to resolve host", ignoreCase = true) ||
                    msg.contains("network is unreachable", ignoreCase = true) ->
                "Could not reach Supabase (not a Wi‑Fi problem in the app). Rebuild and retry. If this is an emulator, use a device with internet or a Google Play emulator image."

            msg.contains("signup is disabled", ignoreCase = true) ->
                "Email signup is disabled in Supabase Auth settings."

            msg.contains("password", ignoreCase = true) &&
                    msg.contains("least", ignoreCase = true) ->
                "Password is too weak. Use at least 6 characters."

            msg.contains("user already registered", ignoreCase = true) ->
                "This email is already registered. Please sign in."

            msg.contains("email not confirmed", ignoreCase = true) ->
                "Confirm your email first. Check your inbox for the link from Supabase."

            msg.contains("invalid login credentials", ignoreCase = true) ->
                "Invalid email or password."

            msg.contains("unauthorized", ignoreCase = true) ->
                "You are not logged in. Please sign in."

            msg.contains("forbidden", ignoreCase = true) ->
                "You don't have permission to perform this action."

            msg.contains("timeout", ignoreCase = true) ||
                    msg.contains("unreachable", ignoreCase = true) ->
                "Network issue. Please try again later."

            msg.contains("internal Server Error", ignoreCase = true) ->
                "A server error occurred. Try again later."

            else -> "An unexpected error occurred: $msg"
        }
    }
}