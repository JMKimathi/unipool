package com.example.unipool.rider.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.unipool.auth.Role
import com.example.unipool.auth.User
import com.example.unipool.profile.ProfileDetailRow
import com.example.unipool.rider.data.Rider
import com.example.unipool.rider.domain.RideState
import com.example.unipool.rider.domain.RiderViewModel
import com.example.unipool.splash.SplashViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateRide(navController: NavController) {
    val riderViewModel: RiderViewModel = viewModel()
    val splashViewModel: SplashViewModel = viewModel()
    val context = LocalContext.current

    val riderState = riderViewModel.rideState.collectAsState()
    val riderName = riderViewModel.riderName.collectAsState()
    val riderPhoneNumber = riderViewModel.riderPhoneNumber.collectAsState()
    val riderEmail = riderViewModel.riderEmail.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Update Customer Profile") },
                navigationIcon = {
                    // Replace with IconButton if needed
                    Text(
                        text = "< Back",
                        modifier = Modifier
                            .padding(start = 16.dp)
                            .clickable { navController.popBackStack() },
                        color = Color.White
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProfileDetailRow(
                label = "Name",
                value = riderName.value,
                icon = Icons.Default.Person,
                onTextChange = { riderViewModel.onRiderNameChange(it) }
            )

            ProfileDetailRow(
                label = "Email",
                value = riderEmail.value,
                icon = Icons.Default.Email,
                onTextChange = { riderViewModel.onRiderEmailChange(it) }
            )

            ProfileDetailRow(
                label = "Phone Number",
                value = riderPhoneNumber.value,
                icon = Icons.Default.Phone,
                onTextChange = { riderViewModel.onRiderPhoneNumberChange(it) }
            )

            Spacer(modifier = Modifier.height(24.dp))
            val rider = Rider(
                name = riderName.value,
                email = riderEmail.value,
                phoneNumber = riderPhoneNumber.value
            )
            val user = User(
                name = riderName.value,
                email = riderEmail.value,
                phoneNumber = riderPhoneNumber.value,
                role = Role.RIDER.name
            )

            Button(
                onClick = {
                    if (riderName.value.isBlank() || riderPhoneNumber.value.isBlank() ||
                        riderEmail.value.isBlank()
                    ) {
                        Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    riderViewModel.updateRide(rider)
                    splashViewModel.updateUserData(user)
                    Toast.makeText(context, "Profile updated", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (riderState.value is RideState.Loading) {
                    Text(text = "Updating...")
                } else {
                    Text(text = "Update Profile")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (riderState.value is RideState.Error) {
                Text(
                    text = (riderState.value as RideState.Error).message,
                    color = Color.Red.copy(alpha = 0.8f)
                )
            }
        }
    }
}