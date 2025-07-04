package com.example.unipool.splash

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.unipool.auth.User
import com.example.unipool.utils.supabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SplashViewModel : ViewModel() {
    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user
    suspend fun checkUserRoleByEmail(email: String): User? {
        return try {
            val result = supabaseClient.postgrest["user"]
                .select {
                    filter { eq("email", email) }
                }
                .decodeSingle<User>() // Assumes you have a "role" column
            _user.value = result
            Log.d("SplashViewModel", "Fetched role: ${result.role}")
            result
        } catch (e: Exception) {
            Log.e("SplashViewModel", "Error fetching role: ${e.message}")
            null
        }
    }
}