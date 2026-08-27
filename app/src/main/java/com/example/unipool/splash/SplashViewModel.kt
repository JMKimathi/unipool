package com.example.unipool.splash

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unipool.auth.User
import com.example.unipool.driver.domain.DriverSate
import com.example.unipool.utils.supabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SplashViewModel : ViewModel() {
    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName
    private val _userEmail = MutableStateFlow("")
    val userEmail: StateFlow<String> = _userEmail
    private val _userPhoneNumber = MutableStateFlow("")
    val userPhoneNumber: StateFlow<String> = _userPhoneNumber

    fun onEmailChange(newEmail: String) {
        _userEmail.value = newEmail
    }

    fun onNameChange(newName: String) {
        _userName.value = newName
    }

    fun onPhoneNumberChange(newPhoneNumber: String) {
        _userPhoneNumber.value = newPhoneNumber
    }

    fun updateUserData(user: User) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["user"].update(user) {
                    filter { eq("email", user.email) }
                }
                _user.value = user
            } catch (e: Exception) {
                Log.e("SplashViewModel", "Error updating user data: ${e.message}")
            }
        }
    }

    suspend fun checkUserRoleByEmail(email: String): User? {
        return try {
            val result = supabaseClient.postgrest["user"]
                .select {
                    filter { eq("email", email) }
                }
                .decodeSingle<User>() // Assumes you have a "role" column
            _user.value = result
            populateFormFiled(result)
            Log.d("SplashViewModel", "Fetched role: ${result.role}")
            result
        } catch (e: Exception) {
            Log.e("SplashViewModel", "Error fetching role: ${e.message}")
            null
        }
    }

    fun populateFormFiled(user: User) {
        _userName.value = user.name
        _userEmail.value = user.email
        _userPhoneNumber.value = user.phoneNumber
    }
}