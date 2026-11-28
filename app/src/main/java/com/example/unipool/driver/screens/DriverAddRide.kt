package com.example.unipool.driver.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.unipool.auth.Role
import com.example.unipool.auth.User
import com.example.unipool.driver.domain.DriverSate
import com.example.unipool.driver.domain.DriverViewModel
import com.example.unipool.driver.data.Driver
import com.example.unipool.navigation.Routes
import com.example.unipool.utils.supabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun DriverAddRide(navController: NavController) {
    val driverViewModel: DriverViewModel = viewModel()
    DriverAddRideContent(driverViewModel, navController)
}

@Composable
fun DriverAddRideContent(
    driverViewModel: DriverViewModel,
    navController: NavController
) {
    val context = LocalContext.current
    val driverState by driverViewModel.driverState.collectAsState()
    val carModel by driverViewModel.carModel.collectAsState()
    val carColor by driverViewModel.carColor.collectAsState()
    val carNumberPlate by driverViewModel.carNumberPlate.collectAsState()
    val driverName by driverViewModel.driverName.collectAsState()
    val driverEmail by driverViewModel.driverEmail.collectAsState()
    val driverPhoneNumber by driverViewModel.driverPhoneNumber.collectAsState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        scope.launch {
            val phoneNumber =
                supabaseClient.auth.currentUserOrNull()?.userMetadata?.get("phoneNumber")
                    ?.toString()?.replace("\"", "") ?: ""
            driverViewModel.onDriverPhoneNumberChange(phoneNumber)

            val email = supabaseClient.auth.currentUserOrNull()?.email?.toString() ?: ""
            driverViewModel.onDriverEmailChange(email)
        }
    }
    LaunchedEffect(driverState) {
        if (driverState is DriverSate.Success) {
            navController.navigate(Routes.DRIVER_HOME) {
                popUpTo(Routes.DRIVER_ADD_RIDE) { inclusive = true }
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
        Text(text = "Create Ride", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = driverEmail,
            onValueChange = { driverViewModel.onDriverEmailChange(it) },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = driverName,
            onValueChange = { driverViewModel.onDriverNameChange(it) },
            label = { Text("Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = driverPhoneNumber,
            onValueChange = { driverViewModel.onDriverPhoneNumberChange(it) },
            label = { Text("PhoneNumber") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = carModel,
            onValueChange = { driverViewModel.onCarModelChange(it) },
            label = { Text("CarModel") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = carColor,
            onValueChange = { driverViewModel.onCarColorChange(it) },
            label = { Text("CarColor") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = carNumberPlate,
            onValueChange = { driverViewModel.onCarNumberPlateChange(it) },
            label = { Text("NumberPlate") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(16.dp))
        val ride = Driver(
            carModel = carModel,
            carColor = carColor,
            carNumberPlate = carNumberPlate,
            driverName = driverName,
            driverPhoneNumber = driverPhoneNumber,
            driverEmail = driverEmail,
            maxSeats = 4,
            availableSeats = 4
        )
        Button(
            onClick = {
                if (
                    carModel.isBlank() || carColor.isBlank() ||
                    carNumberPlate.isBlank() || driverName.isBlank() ||
                    driverPhoneNumber.isBlank() || driverEmail.isBlank()
                ) {
                    Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val ride = try {
                    Driver(
                        carModel = carModel,
                        carColor = carColor,
                        carNumberPlate = carNumberPlate,
                        driverName = driverName,
                        driverPhoneNumber = driverPhoneNumber,
                        driverEmail = driverEmail,
                        maxSeats = 4,
                        availableSeats = 4
                    )
                } catch (e: NumberFormatException) {
                    Toast.makeText(
                        context,
                        "Number plate and phone number must be valid numbers",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@Button
                }
                val user = User(
                    name = driverName,
                    email = driverEmail,
                    phoneNumber = driverPhoneNumber,
                    role = Role.DRIVER.name
                )

                driverViewModel.createRide(ride)
                driverViewModel.createUserDriver(user)
                Toast.makeText(context, "Ride Created", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            if (driverState is DriverSate.Loading) {
                Text(text = "Creating Ride...")
            } else {
                Text(text = "Save driver profile")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        when (driverState) {
            is DriverSate.Error -> {
                Text(
                    text = (driverState as DriverSate.Error).message,
                    color = Color.Red.copy(.7f)
                )
            }

            else -> {}
        }

    }
}