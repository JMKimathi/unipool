package com.example.unipool.rider.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.unipool.auth.Role
import com.example.unipool.auth.User
import com.example.unipool.navigation.Routes
import com.example.unipool.rider.domain.RideState
import com.example.unipool.rider.domain.RiderViewModel
import com.example.unipool.rider.data.Rider
import com.example.unipool.utils.supabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch


@Composable
fun RiderCreateProfile(navController: NavController) {
    val riderViewModel: RiderViewModel = viewModel()
    RiderCreateProfileContent(navController, riderViewModel)
}

@Composable
fun RiderCreateProfileContent(navController: NavController, riderViewModel: RiderViewModel) {
    val context = LocalContext.current
    val riderState = riderViewModel.rideState.collectAsState()
    val riderName = riderViewModel.riderName.collectAsState()
    val riderPhoneNumber = riderViewModel.riderPhoneNumber.collectAsState()
    val riderEmail = riderViewModel.riderEmail.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            val phoneNumber =
                supabaseClient.auth.currentUserOrNull()?.userMetadata?.get("phoneNumber")
                    ?.toString()?.replace("\"", "") ?: ""
            riderViewModel.onRiderPhoneNumberChange(phoneNumber)

            val email = supabaseClient.auth.currentUserOrNull()?.email?.toString() ?: ""
            riderViewModel.onRiderEmailChange(email)
        }
    }

    val rider = Rider(
        name = riderName.value,
        phoneNumber = riderPhoneNumber.value,
        email = riderEmail.value
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Create Customer Profile",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = riderEmail.value,
            onValueChange = { riderViewModel.onRiderEmailChange(it) },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = riderName.value,
            onValueChange = { riderViewModel.onRiderNameChange(it) },
            label = { Text("Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = riderPhoneNumber.value,
            onValueChange = { riderViewModel.onRiderPhoneNumberChange(it) },
            label = { Text("Phone Number") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                riderViewModel.createRiderProfile(rider)
                val user = User(
                    name = riderName.value,
                    email = riderEmail.value,
                    phoneNumber = riderPhoneNumber.value,
                    role = Role.RIDER.name
                )
                riderViewModel.createUserRider(user)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            when (riderState.value) {
                is RideState.Loading -> Text("Creating Profile...")
                else -> Text("Create Profile")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (val state = riderState.value) {
            is RideState.Success -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                navController.navigate(Routes.CUSTOMER_HOME) {
                    popUpTo(Routes.CUSTOMER_CREATE_PROFILE) { inclusive = true }
                }
            }

            is RideState.Error -> {
                Text(
                    text = state.message,
                    color = Color.Red.copy(alpha = 0.7f)
                )
            }

            else -> {}
        }
    }
}

