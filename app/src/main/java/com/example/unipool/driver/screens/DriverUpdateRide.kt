package com.example.unipool.driver.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.unipool.auth.Role
import com.example.unipool.auth.User
import com.example.unipool.driver.data.Driver
import com.example.unipool.driver.domain.DriverSate
import com.example.unipool.driver.domain.DriverViewModel
import com.example.unipool.profile.ProfileDetailRow
import com.example.unipool.splash.SplashViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverUpdateRide(navController: NavController) {
    val driverViewModel: DriverViewModel = viewModel()
    val driverState by driverViewModel.driverState.collectAsState()
    val context = LocalContext.current
    val carModel by driverViewModel.carModel.collectAsState()
    val carColor by driverViewModel.carColor.collectAsState()
    val carNumberPlate by driverViewModel.carNumberPlate.collectAsState()
    val driverName by driverViewModel.driverName.collectAsState()
    val driverEmail by driverViewModel.driverEmail.collectAsState()
    val driverPhoneNumber by driverViewModel.driverPhoneNumber.collectAsState()
    val splashViewModel: SplashViewModel = viewModel()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ProfileDetailRow(
            label = "Car Model",
            value = carModel,
            icon = Icons.Default.DirectionsCar,
            onTextChange = driverViewModel.onCarModelChange
        )
        ProfileDetailRow(
            label = "Car Color",
            value = carColor,
            icon = Icons.Default.ColorLens,
            onTextChange = driverViewModel.onCarColorChange
        )
        ProfileDetailRow(
            label = "Car Number Plate",
            value = carNumberPlate,
            icon = Icons.Default.ConfirmationNumber,
            onTextChange = driverViewModel.onCarNumberPlateChange
        )
        ProfileDetailRow(
            label = "Driver Name",
            value = driverName,
            icon = Icons.Default.Person,
            onTextChange = driverViewModel.onDriverNameChange
        )
        ProfileDetailRow(
            label = "Driver Email",
            value = driverEmail,
            icon = Icons.Default.Email,
            onTextChange = driverViewModel.onDriverEmailChange
        )
        ProfileDetailRow(
            label = "Phone Number",
            value = driverPhoneNumber,
            icon = Icons.Default.Phone,
            onTextChange = driverViewModel.onDriverPhoneNumberChange
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (carModel.isBlank() || carColor.isBlank() ||
                    carNumberPlate.isBlank() || driverName.isBlank() ||
                    driverPhoneNumber.isBlank() || driverEmail.isBlank()
                ) {
                    Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val ride = Driver(
                    carModel = carModel,
                    carColor = carColor,
                    carNumberPlate = carNumberPlate,
                    driverName = driverName,
                    driverPhoneNumber = driverPhoneNumber,
                    driverEmail = driverEmail
                )

                val user = User(
                    name = driverName,
                    email = driverEmail,
                    phoneNumber = driverPhoneNumber,
                    role = Role.DRIVER.name
                )
                driverViewModel.updateDriverRide(ride)
                splashViewModel.updateUserData(user)

                Toast.makeText(context, "Ride Updated", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            if (driverState is DriverSate.Loading) {
                Text(text = "Updating Ride...")
            } else {
                Text(text = "Update Ride")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (driverState is DriverSate.Error) {
            Text(
                text = (driverState as DriverSate.Error).message,
                color = Color.Red.copy(alpha = 0.7f)
            )
        }
    }
}