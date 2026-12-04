package com.example.unipool.rider.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import com.example.unipool.components.LocationNeeded
import com.example.unipool.components.TripSafetyButtons
import com.example.unipool.trip.GeoCoord
import com.example.unipool.trip.GeoMath
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.unipool.components.RideMap
import com.example.unipool.driver.data.Driver
import com.example.unipool.navigation.Routes
import com.example.unipool.rider.data.Rider
import com.example.unipool.rider.data.RiderRequest
import com.example.unipool.rider.domain.RideState
import com.example.unipool.rider.domain.RiderViewModel
import com.example.unipool.trip.DriverMatch
import com.example.unipool.trip.TripStatus
import com.example.unipool.utils.LocationUtils
import com.example.unipool.utils.supabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun RiderHomeScreen(navController: NavController) {
    val context = LocalContext.current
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
        if (alreadyGranted) {
            locationPermissionGranted = true
        } else {
            permissionLauncher.launch(permissions)
        }
    }

    if (locationPermissionGranted) {
        val riderViewModel: RiderViewModel = viewModel()
        RiderHomeScreenContent(navController, riderViewModel)
    } else {
        LocationNeeded(onAskAgain = { permissionLauncher.launch(permissions) })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiderHomeScreenContent(navController: NavController, riderViewModel: RiderViewModel) {
    val riderState = riderViewModel.rideState.collectAsState()
    val listOfAvailableRides = riderViewModel.listOfAvailableRides.collectAsState()
    var mapLocation by remember { mutableStateOf<GeoCoord?>(null) }
    var selectedRide by remember { mutableStateOf<Driver?>(null) }
    val myRequest by riderViewModel.myRequest.collectAsState()
    val context = LocalContext.current
    val riderEmail = supabaseClient.auth.currentUserOrNull()?.email.orEmpty()
    val currentRider = riderViewModel.currentRider.collectAsState()
    val scope = rememberCoroutineScope()
    val trackingBottomSheet = remember { mutableStateOf(false) }
    val farePreview by riderViewModel.farePreview.collectAsState()
    val routePoints by riderViewModel.routePoints.collectAsState()
    val destinationCoord by riderViewModel.destinationCoord.collectAsState()
    val bookingBusy by riderViewModel.bookingBusy.collectAsState()
    val previewError by riderViewModel.previewError.collectAsState()
    val activeRequest = myRequest.filterNotNull()
        .firstOrNull { it.status != TripStatus.COMPLETED && !it.rejectedRide }
    val trackedDriver by riderViewModel.trackedDriver.collectAsState()
    val trackingEmail = activeRequest
        ?.takeIf { it.status == TripStatus.ACCEPTED || it.status == TripStatus.IN_PROGRESS }
        ?.driverEmail

    LaunchedEffect(trackingEmail) {
        riderViewModel.trackDriver(trackingEmail)
    }

    LaunchedEffect(riderEmail) {
        riderViewModel.viewAvailableRides()
        riderViewModel.viewMyRideRequest(riderEmail)
        riderViewModel.fetchCurrentRider(riderEmail)
        riderViewModel.listenForUpdates(riderEmail)
    }

    LaunchedEffect(Unit) {
        while (true) {
            val location = LocationUtils.getCurrentLocation(context)
            location?.let {
                mapLocation = GeoCoord(it.latitude, it.longitude)
                if (riderEmail.isNotBlank()) {
                    riderViewModel.updateRiderLocation(it.latitude, it.longitude, riderEmail)
                }
            }
            riderViewModel.viewAvailableRides()
            riderViewModel.viewMyRideRequest(riderEmail)
            delay(8_000)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hello! ${currentRider.value?.name ?: "Student"}") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigate(Routes.profile(riderEmail)) }) {
                        Icon(Icons.Default.Person, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        navController.navigate(Routes.tripHistory(riderEmail, asDriver = false))
                    }) {
                        Icon(Icons.Default.History, contentDescription = "Trip history", tint = Color.White)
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
                        Icon(Icons.Default.Logout, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { trackingBottomSheet.value = true }) {
                Icon(Icons.Default.TrackChanges, contentDescription = null)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            activeRequest?.let { request ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Your trip", style = MaterialTheme.typography.titleMedium)
                        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
                        Text("Status: ${TripStatus.label(request.status, request.rejectedRide)}")
                        trackedDriver?.let { d ->
                            if (request.status == TripStatus.ACCEPTED &&
                                d.driverLatitude != 0.0 && request.riderLatitude != 0.0
                            ) {
                                val km = GeoMath.haversineKm(
                                    d.driverLatitude, d.driverLongitude,
                                    request.riderLatitude, request.riderLongitude
                                )
                                Text(
                                    "${d.driverName} is ${"%.1f".format(km)} km away • about ${GeoMath.etaMinutes(km)} min",
                                    color = Color(0xFF2E7D32)
                                )
                                Text("${d.carColor} ${d.carModel} • ${d.carNumberPlate}")
                            }
                        }
                        Text("To: ${request.riderDestination}")
                        Text("Pickup ETA: ${request.etaMinutes} min")
                        Text("Distance: ${"%.1f".format(request.distanceKm)} km")
                        Text("Your share: KES ${request.seatShareKes}  •  Full pool: KES ${request.estimatedFareKes}")
                        if (request.status == TripStatus.ACCEPTED || request.status == TripStatus.IN_PROGRESS) {
                            Spacer(Modifier.height(8.dp))
                            TripSafetyButtons(request, trackedDriver)
                        }
                    }
                }
            }
            if (listOfAvailableRides.value.isEmpty() && activeRequest == null) {
                Text(
                    text = "No drivers online right now. This page updates by itself when one comes online.",
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
            RideMap(
                modifier = Modifier.weight(1f),
                myLocation = mapLocation,
                rides = if (trackedDriver != null) emptyList() else listOfAvailableRides.value,
                trackedDriver = trackedDriver,
                routePoints = routePoints,
                destination = destinationCoord,
                onRideClick = {
                    selectedRide = it
                    riderViewModel.clearPreview()
                }
            )

            if (trackingBottomSheet.value) {
                ModalBottomSheet(onDismissRequest = { trackingBottomSheet.value = false }) {
                    val request = myRequest.filterNotNull().lastOrNull()
                    if (request != null) TrackingCard(request, navController)
                    else Text("You have no ride request currently", modifier = Modifier.padding(24.dp))
                }
            }

            selectedRide?.let { driver ->
                ModalBottomSheet(
                    onDismissRequest = {
                        selectedRide = null
                        riderViewModel.clearPreview()
                    }
                ) {
                    RideCard(
                        driver = driver,
                        riderViewModel = riderViewModel,
                        rider = currentRider.value,
                        isSearching = bookingBusy,
                        farePreview = farePreview,
                        previewError = previewError,
                        onDestinationReady = { dest ->
                            currentRider.value?.let { rider ->
                                riderViewModel.previewRide(driver, rider, dest)
                            }
                        },
                        onBookRide = { dest ->
                            val rider = currentRider.value
                            if (rider == null) {
                                Toast.makeText(context, "Profile still loading", Toast.LENGTH_SHORT).show()
                            } else {
                                riderViewModel.bookOptimizedRide(
                                    rider,
                                    driver,
                                    dest,
                                    listOfAvailableRides.value
                                )
                                selectedRide = null
                            }
                        }
                    )
                }
            }

            if (riderState.value is RideState.Loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            if (riderState.value is RideState.Error) {
                Text(
                    text = (riderState.value as RideState.Error).message,
                    color = Color.Red,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
fun RideCard(
    driver: Driver,
    riderViewModel: RiderViewModel,
    rider: Rider?,
    isSearching: Boolean,
    farePreview: DriverMatch?,
    previewError: String?,
    onDestinationReady: (String) -> Unit,
    onBookRide: (String) -> Unit
) {
    val riderDestination by riderViewModel.riderDestination.collectAsState()

    LaunchedEffect(riderDestination, driver.driverEmail) {
        if (riderDestination.length < 3 || rider == null) return@LaunchedEffect
        delay(700)
        onDestinationReady(riderDestination)
    }

    Column(
        modifier = Modifier
            .padding(24.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Student pool ride", style = MaterialTheme.typography.titleLarge)
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)

        val averageRatings = if (driver.numberOfRatings > 0) {
            driver.driverRating / driver.numberOfRatings
        } else {
            0
        }
        InfoRow("Driver", driver.driverName)
        InfoRow("Contact", driver.driverPhoneNumber)
        InfoRow("Car", "${driver.carModel} (${driver.carColor})")
        InfoRow("Plate", driver.carNumberPlate)
        InfoRow("Seats left", "${driver.availableSeats}/${driver.maxSeats}")
        InfoRow("Rating", "⭐ $averageRatings/5")

        OutlinedTextField(
            value = riderDestination,
            onValueChange = { riderViewModel.onRiderDestinationChange(it) },
            label = { Text("Campus / destination") },
            modifier = Modifier.fillMaxWidth()
        )

        when {
            isSearching -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            previewError != null -> Text(previewError, color = Color.Red)
            farePreview != null -> {
                val fare = farePreview.fare
                Card(elevation = CardDefaults.cardElevation(2.dp)) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Live quote", style = MaterialTheme.typography.titleSmall)
                        InfoRow("Route", "${"%.1f".format(fare.distanceKm)} km • ${fare.durationMin} min")
                        InfoRow("Pickup ETA", "${farePreview.pickupEtaMin} min")
                        InfoRow("Detour for pooling", "${"%.1f".format(farePreview.detourKm)} km")
                        InfoRow("Trip total", "KES ${fare.totalKes}")
                        InfoRow(
                            "Your student share",
                            "KES ${fare.seatShareKes} (${fare.occupiedSeats} of ${fare.maxSeats})"
                        )
                        if (fare.isCampusTrip) {
                            InfoRow("Campus discount", "- KES ${fare.campusDiscountKes}")
                        }
                    }
                }
            }
        }

        Button(
            enabled = !isSearching && riderDestination.isNotBlank() && rider != null,
            onClick = { onBookRide(riderDestination) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(if (isSearching) "Matching the best student route..." else "Book optimized pool")
        }
    }
}

@Composable
fun TrackingCard(request: RiderRequest, navController: NavController) {
    val riderViewModel: RiderViewModel = viewModel()
    LaunchedEffect(request.driverEmail) {
        riderViewModel.viewDriver(request.driverEmail)
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Your Ride Request", style = MaterialTheme.typography.titleMedium)
                Icon(
                    Icons.Default.Star,
                    contentDescription = "rate",
                    modifier = Modifier.clickable {
                        navController.navigate(Routes.driverRating(request.driverEmail))
                    },
                    tint = Color.Magenta
                )
            }

            HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
            Text(
                TripStatus.label(request.status, request.rejectedRide),
                style = MaterialTheme.typography.titleMedium,
                color = if (request.rejectedRide) Color.Red else Color(0xFF2E7D32)
            )
            InfoRow("Driver", request.driverEmail)
            InfoRow("Driver contact", request.driverContact)
            InfoRow("Destination", request.riderDestination)
            InfoRow("Distance", "${"%.1f".format(request.distanceKm)} km")
            InfoRow("Pickup ETA", "${request.etaMinutes} min")
            InfoRow("Your share", "KES ${request.seatShareKes}")
            InfoRow("Pool total", "KES ${request.estimatedFareKes}")
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, valueColor: Color = Color.Unspecified) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = valueColor)
    }
}
