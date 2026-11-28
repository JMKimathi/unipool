package com.example.unipool.driver.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.unipool.driver.domain.DriverViewModel
import com.example.unipool.navigation.Routes
import com.example.unipool.rider.data.RiderRequest
import com.example.unipool.trip.TripStatus
import com.example.unipool.utils.LocationUtils
import com.example.unipool.utils.supabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverHomeScreen(navController: NavController) {
    val driverViewModel: DriverViewModel = viewModel()
    val riderRequests by driverViewModel.riderRequests.collectAsState()
    val context = LocalContext.current
    val currentDriver = driverViewModel.currentDriver.collectAsState()
    val scope = rememberCoroutineScope()
    val driverEmail = supabaseClient.auth.currentUserOrNull()?.email.orEmpty()
    var locationPermissionGranted by remember { mutableStateOf(false) }
    val permissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsMap ->
        locationPermissionGranted = permissionsMap.values.any { it }
    }

    LaunchedEffect(Unit) {
        val alreadyGranted = permissions.any {
            ActivityCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (alreadyGranted) locationPermissionGranted = true
        else permissionLauncher.launch(permissions)
    }

    LaunchedEffect(driverEmail) {
        if (driverEmail.isNotBlank()) {
            driverViewModel.fetchCurrentDriver(driverEmail)
            driverViewModel.fetchRiderRequests(driverEmail)
            driverViewModel.listenForRiderRequests(driverEmail)
        }
    }

    LaunchedEffect(locationPermissionGranted, driverEmail) {
        if (!locationPermissionGranted || driverEmail.isBlank()) return@LaunchedEffect
        while (true) {
            val location = LocationUtils.getCurrentLocation(context)
            if (location != null) {
                driverViewModel.updateDriverLocation(
                    location.latitude,
                    location.longitude,
                    driverEmail
                )
            }
            driverViewModel.fetchRiderRequests(driverEmail)
            delay(8_000)
        }
    }

    val driverAvailabilityColor =
        if (currentDriver.value?.isAvailable == true) Color.Green else Color.Red

    Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
        TopAppBar(
            title = { Text("Hello! ${currentDriver.value?.driverName ?: "Driver"}") },
            navigationIcon = {
                IconButton(onClick = { navController.navigate(Routes.profile(driverEmail)) }) {
                    Icon(Icons.Default.Person, contentDescription = null)
                }
            },
            actions = {
                IconButton(onClick = {
                    navController.navigate(Routes.tripHistory(driverEmail, asDriver = true))
                }) {
                    Icon(Icons.Default.History, contentDescription = "Trip history")
                }
                IconButton(onClick = {
                    scope.launch {
                        driverViewModel.updateIsAvailable(driverEmail, true)
                    }
                }) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = driverAvailabilityColor
                    )
                }
                FilledIconButton(
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Color(0xFFD32F2F),
                        contentColor = Color.White
                    ),
                    onClick = {
                        scope.launch {
                            supabaseClient.auth.signOut()
                            Toast.makeText(context, "Logout successful", Toast.LENGTH_SHORT).show()
                            navController.navigate(Routes.LOGIN)
                        }
                    }
                ) {
                    Icon(Icons.Default.Logout, contentDescription = "Logout")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = Color.White
            )
        )
    }) { innerPadding ->
        DriverHomeContent(
            modifier = Modifier.padding(innerPadding),
            riderRequests = riderRequests.filter { !it.rejectedRide },
            driverViewModel = driverViewModel,
            driverEmail = driverEmail,
            seatsLeft = currentDriver.value?.availableSeats ?: 0
        )
    }
}

@Composable
fun DriverHomeContent(
    modifier: Modifier = Modifier,
    riderRequests: List<RiderRequest>,
    driverViewModel: DriverViewModel,
    driverEmail: String,
    seatsLeft: Int
) {
    val pending = riderRequests.filter { it.status == TripStatus.PENDING }
    val active = riderRequests.filter {
        it.status == TripStatus.ACCEPTED || it.status == TripStatus.IN_PROGRESS
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Student pool desk  •  $seatsLeft seats open",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (riderRequests.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No ride requests yet",
                    style = MaterialTheme.typography.bodyLarge.copy(color = Color.Gray)
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (active.isNotEmpty()) {
                    item {
                        Text("Active trips", fontWeight = FontWeight.Bold)
                    }
                    items(active, key = { it.id }) { request ->
                        RiderRequestCard(
                            riderRequest = request,
                            onDecline = { driverViewModel.rejectRequest(request) },
                            onAccept = { driverViewModel.acceptRequest(request, driverEmail) },
                            onStart = { driverViewModel.startTrip(request, driverEmail) },
                            onComplete = { driverViewModel.completeTrip(request, driverEmail) }
                        )
                    }
                }
                if (pending.isNotEmpty()) {
                    item {
                        Text("Incoming requests", fontWeight = FontWeight.Bold)
                    }
                    items(pending, key = { it.id }) { request ->
                        RiderRequestCard(
                            riderRequest = request,
                            onDecline = { driverViewModel.rejectRequest(request) },
                            onAccept = { driverViewModel.acceptRequest(request, driverEmail) },
                            onStart = { driverViewModel.startTrip(request, driverEmail) },
                            onComplete = { driverViewModel.completeTrip(request, driverEmail) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RiderRequestCard(
    riderRequest: RiderRequest,
    onDecline: () -> Unit,
    onAccept: () -> Unit,
    onStart: () -> Unit,
    onComplete: () -> Unit
) {
    val expired = riderRequest.status == TripStatus.REJECTED || riderRequest.rejectedRide
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (expired) Color(0xFFFFEAEA)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = riderRequest.riderEmail,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text("Phone: ${riderRequest.riderPhoneNumber}")
            Text("Destination: ${riderRequest.riderDestination}")
            Text("Pickup ETA: ${riderRequest.etaMinutes} min  •  ${"%.1f".format(riderRequest.distanceKm)} km")
            Text("Student share: KES ${riderRequest.seatShareKes}  •  Pool: KES ${riderRequest.estimatedFareKes}")
            Text(
                text = TripStatus.label(riderRequest.status, riderRequest.rejectedRide),
                color = Color(0xFF1565C0),
                style = MaterialTheme.typography.labelLarge
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (riderRequest.status) {
                    TripStatus.PENDING -> {
                        OutlinedButton(
                            onClick = onDecline,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                        ) {
                            Icon(Icons.Default.Cancel, contentDescription = "Decline")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Decline")
                        }
                        Button(
                            onClick = onAccept,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                        ) {
                            Icon(Icons.Default.Navigation, contentDescription = "Accept")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Accept")
                        }
                    }
                    TripStatus.ACCEPTED -> {
                        Button(
                            onClick = onStart,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
                        ) {
                            Text("Start trip")
                        }
                    }
                    TripStatus.IN_PROGRESS -> {
                        Button(
                            onClick = onComplete,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                        ) {
                            Text("Complete trip")
                        }
                    }
                }
            }
        }
    }
}
