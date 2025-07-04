package com.example.unipool.driver.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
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
import com.example.unipool.rider.data.RiderRequest
import com.example.unipool.utils.supabaseClient
import com.example.unipool.utils.LocationUtils
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch
import org.osmdroid.util.GeoPoint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverHomeScreen(navController: NavController) {
    val driverViewModel: DriverViewModel = viewModel()
    val riderRequests by driverViewModel.riderRequests.collectAsState()
    val email = supabaseClient.auth.currentUserOrNull()?.email.toString()
    val context = LocalContext.current
    val currentDriver = driverViewModel.currentDriver.collectAsState()
    val scope = rememberCoroutineScope()
    val driverEmail = supabaseClient.auth.currentUserOrNull()?.email.toString()
    LaunchedEffect(Unit) {
        driverViewModel.fetchCurrentDriver(email)
    }
    var locationPermissionGranted by remember { mutableStateOf(false) }

    val permissions = buildList {
        add(Manifest.permission.ACCESS_FINE_LOCATION)
        add(Manifest.permission.ACCESS_COARSE_LOCATION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            add(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        }
    }.toTypedArray()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsMap ->
        locationPermissionGranted = permissionsMap.values.all { it }
    }
    // Set current location on first launch
    LaunchedEffect(Unit) {
        val location = LocationUtils.getCurrentLocation(context)
        if (location != null) {
            driverViewModel.updateDriverLocation(
                location.latitude,
                location.longitude,
                email
            )
            Log.e("RiderHomeScreenContent", "Location updated: $location")
        }
    }

    // Check if permissions already granted
    LaunchedEffect(Unit) {
        val alreadyGranted = permissions.all {
            ActivityCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }

        if (alreadyGranted) {
            locationPermissionGranted = true
        } else {
            permissionLauncher.launch(permissions)
        }
    }
    LaunchedEffect(Unit) {
        driverViewModel.fetchRiderRequests(email)
    }
    Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
        TopAppBar(
            title = { Text("Hello! ${currentDriver.value?.driverName ?: "Driver"}") },
            navigationIcon = {
                IconButton(onClick = { navController.navigate("profile_screen/$driverEmail") }) {
                    Icon(Icons.Default.Person, contentDescription = null)
                }
            },
            actions = {
                IconButton(onClick = {
                    scope.launch {
                        supabaseClient.auth.signOut()
                        Toast.makeText(context, "Logout successful", Toast.LENGTH_SHORT).show()
                        navController.navigate("login_screen")
                    }
                }) {
                    Icon(Icons.Default.Logout, contentDescription = null)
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
            riderRequests = riderRequests,
            driverViewModel,
        )
    }
}


@Composable
fun DriverHomeContent(
    modifier: Modifier = Modifier,
    riderRequests: List<RiderRequest>,
    driverViewModel: DriverViewModel
) {
    val email = supabaseClient.auth.currentUserOrNull()?.email
    var selectedRiderRequest by remember { mutableStateOf<RiderRequest?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Incoming Ride Requests",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (riderRequests.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No ride requests available",
                    style = MaterialTheme.typography.bodyLarge.copy(color = Color.Gray)
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(riderRequests) { request ->
                    selectedRiderRequest = request
                    RiderRequestCard(
                        riderRequest = request,
                        onDecline = {
                            selectedRiderRequest?.let {
                                driverViewModel.rejectRequest(it)
                            }
                        },
                        onAccept = {
                            selectedRiderRequest?.let {
                                if (email != null) {
                                    driverViewModel.updateIsOnTheWay(email)
                                    driverViewModel.updateIsAvailable(email)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}


@Composable
fun RiderRequestCard(
    riderRequest: RiderRequest,
    onDecline: () -> Unit,
    onAccept: () -> Unit
) {
    val riderLocation = GeoPoint(riderRequest.riderLatitude, riderRequest.riderLongitude)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (riderRequest.rejectedRide) Color(0xFFFFEAEA)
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
                text = "RiderEmail:${riderRequest.riderEmail}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Text(
                text = "Rider PhoneNumber:${riderRequest.riderPhoneNumber}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Text(
                text = "Pickup: (${riderLocation.latitude}, ${riderLocation.longitude})",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Destination: ${riderRequest.riderDestination}",
                style = MaterialTheme.typography.bodyMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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

            if (riderRequest.rejectedRide) {
                Text(
                    text = "You rejected this ride",
                    color = Color.Red,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}