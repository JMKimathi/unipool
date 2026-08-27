package com.example.unipool.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.unipool.navigation.Routes

private const val DEV_SKIP_OTP = true

@Composable
fun RoleSelectionScreen(navController: NavController, email: String) {
    RoleSelectionContent(navController, email)
}

@Composable
fun RoleSelectionContent(navController: NavController, email: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Continue as", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (DEV_SKIP_OTP) {
                "Testing mode: OTP is temporarily disabled."
            } else {
                "Select your account role."
            },
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = email, style = MaterialTheme.typography.labelSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = {
                    navController.navigate(Routes.CUSTOMER_CREATE_PROFILE) {
                        popUpTo(Routes.LOGIN) { inclusive = false }
                    }
                },
                modifier = Modifier
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(text = "Customer", style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(modifier = Modifier.padding(8.dp))
            Button(
                onClick = {
                    navController.navigate(Routes.DRIVER_ADD_RIDE) {
                        popUpTo(Routes.LOGIN) { inclusive = false }
                    }
                },
                modifier = Modifier
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(text = "Driver", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
