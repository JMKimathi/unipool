package com.example.unipool.auth

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.unipool.navigation.Routes
import com.example.unipool.R

private const val DEV_SKIP_OTP = true


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SignUpScreen(navController: NavController) {
    val authViewModel: AuthViewModel = viewModel()
    SignUpContent(
        authViewModel,
        navController
    )
}

@Composable
fun SignUpContent(
    authViewModel: AuthViewModel,
    navController: NavController
) {
    val authUiState by authViewModel.authUiState.collectAsState()
    val email by authViewModel.email.collectAsState()
    val phoneNumber by authViewModel.phoneNumber.collectAsState()
    val password by authViewModel.password.collectAsState()

    LaunchedEffect(authUiState) {
        if (authUiState is AuthUiState.Success) {
            val nextRoute = if (DEV_SKIP_OTP) Routes.roleSelection(email) else Routes.otpAlias(email)
            navController.navigate(nextRoute) {
                popUpTo(Routes.SIGN_UP) { inclusive = true }
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.caricon),
                contentDescription = "Car Logo",
                modifier = Modifier
                    .size(100.dp)
                    .shadow(8.dp, RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "UniPool", style = MaterialTheme.typography.displayLarge)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Sign Up", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { authViewModel.onEmailChange(it) },
                label = { Text("Strathmore email") },
                placeholder = { Text("name@strathmore.edu") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { authViewModel.onPhoneNumberChange(it) },
                label = { Text("Phone Number") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { authViewModel.onPasswordChange(it) },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    authViewModel.signUpUserWithEmailAndPassword(
                        email = email,
                        password = password,
                        phoneNumber = phoneNumber
                    )
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                if (authUiState is AuthUiState.Loading) {
                    Text(text = "Loading...")
                } else {
                    Text(text = "Continue")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(text = "Already have an account?")
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = { navController.navigate(Routes.LOGIN) }) {
                    Text(text = "Sign In")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            when (authUiState) {
                is AuthUiState.Error -> {
                    Text(
                        text = (authUiState as AuthUiState.Error).message,
                        color = Color.Red.copy(.7f)
                    )
                }

                else -> {}
            }
        }
    }
}