package com.example.unipool.auth

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.unipool.splash.SplashViewModel
import kotlinx.coroutines.launch

@Composable
fun OtpScreen(navController: NavController, email: String) {
    val authViewModel: AuthViewModel = viewModel()
    OtpScreenContent(authViewModel, email, navController)
}

@Composable
fun OtpScreenContent(authViewModel: AuthViewModel, email: String, navController: NavController) {
    val authUiState by authViewModel.authUiState.collectAsState()
    val splashViewModel: SplashViewModel = viewModel()
    val scope = rememberCoroutineScope()
    val otp by authViewModel.otp.collectAsState()
    val context = LocalContext.current
    Log.e("OtpScreenContent", "email: $email")
    LaunchedEffect(authUiState) {
        if (authUiState is AuthUiState.Success) {
            scope.launch {
                val user = splashViewModel.checkUserRoleByEmail(email)
                if (user != null) {
                    when (user.role) {
                        Role.RIDER.name -> {
                            navController.navigate("rider_home_screen")
                        }

                        Role.DRIVER.name -> {
                            navController.navigate("driver_home_screen")
                        }

                        else -> {

                        }
                    }
                }
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Enter OTP", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = otp,
            onValueChange = { authViewModel.onOtpChange(it) },
            label = { Text("OTP") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                authViewModel.verifyOtp(email, otp)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(text = "Continue")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Continue as ", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(8.dp))
        when (authUiState) {
            is AuthUiState.Error -> {

                Text(
                    text = (authUiState as AuthUiState.Error).message,
                    color = Color.Red.copy(.7f)
                )
            }

            is AuthUiState.Success -> {
                Toast.makeText(context, "OTP Verified Successfully", Toast.LENGTH_SHORT).show()
                Row(
                    modifier = Modifier
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = {
                            navController.navigate("rider_create_profile")
                        },
                        modifier = Modifier
                            .height(50.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "Rider", style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(modifier = Modifier.padding(8.dp))
                    Button(
                        onClick = {
                            navController.navigate("driver_add_ride")
                        },
                        modifier = Modifier
                            .height(50.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "Driver", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            else -> {}
        }
    }
}