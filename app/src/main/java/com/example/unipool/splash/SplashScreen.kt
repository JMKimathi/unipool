package com.example.unipool.splash

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.unipool.auth.Role
import com.example.unipool.navigation.Routes
import com.example.unipool.utils.supabaseClient
import io.github.jan.supabase.auth.auth

@Composable
fun SplashScreen(navController: NavController) {
    val viewModel: SplashViewModel = viewModel()

    LaunchedEffect(Unit) {
        val user = supabaseClient.auth.currentUserOrNull()
        val email = user?.email
        Log.e("SplashScreen", "Role: $email")

        if (email == null) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(Routes.SPLASH) { inclusive = true }
            }
        } else {
            val role = viewModel.checkUserRoleByEmail(email)
            Log.e("SplashScreen", "Role: $role")
            when (role?.role) {
                Role.RIDER.name -> navController.navigate(Routes.CUSTOMER_HOME) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }

                Role.DRIVER.name -> navController.navigate(Routes.DRIVER_HOME) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }

                else -> {
                    supabaseClient.auth.signOut()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            }
        }
    }

    // Show loading
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}