package com.example.unipool.rider.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.unipool.components.OSMMapView
import com.example.unipool.driver.data.Driver
import com.example.unipool.driver.domain.DriverViewModel
import com.example.unipool.navigation.Routes
import com.example.unipool.rider.data.Rider
import com.example.unipool.rider.data.RiderRequest
import com.example.unipool.rider.domain.RideState
import com.example.unipool.rider.domain.RiderViewModel
import com.example.unipool.utils.supabaseClient
import com.example.unipool.utils.LocationUtils
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import org.osmdroid.util.GeoPoint

private enum class TripStage {
    IDLE, SEARCHING, DRIVER_ASSIGNED, DRIVER_ARRIVING, TRIP_STARTED, TRIP_COMPLETED
}

@Composable
fun RiderHomeScreen(navController: NavController) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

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

    if (locationPermissionGranted) {
        val riderViewModel: RiderViewModel = viewModel()
        RiderHomeScreenContent(navController, riderViewModel)
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Location permission is required to view nearby rides.")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiderHomeScreenContent(navController: NavController, riderViewModel: RiderViewModel) {
    val riderState = riderViewModel.rideState.collectAsState()
    val listOfAvailableRides = riderViewModel.listOfAvailableRides.collectAsState()
    var mapLocation by remember { mutableStateOf<GeoPoint?>(null) }
    var selectedRide by remember { mutableStateOf<Driver?>(null) }
    val myRequest by riderViewModel.myRequest.collectAsState()
    val context = LocalContext.current
    val riderEmail = supabaseClient.auth.currentUserOrNull()?.email.toString()
    Log.e("riderEmail", riderEmail)
    val currentRider = riderViewModel.currentRider.collectAsState()
    val scope = rememberCoroutineScope()
    val trackingBottomSheet = remember { mutableStateOf(false) }
    val ratedriver = remember { mutableStateOf<String>("") }
    val driverViewModel : DriverViewModel = viewModel ()
    val currentDriver = driverViewModel.currentDriver.collectAsState()
    var tripStage by remember { mutableStateOf(TripStage.IDLE) }
    var matchedDriver by remember { mutableStateOf<Driver?>(null) }
    var etaMinutes by remember { mutableStateOf(0) }
    var estimatedFareKes by remember { mutableStateOf(0) }
    var tripProgressText by remember { mutableStateOf("No active trip") }
    var searchingRide by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        riderViewModel.viewAvailableRides()
        riderViewModel.viewMyRideRequest(riderEmail)
        riderViewModel.fetchCurrentRider(riderEmail)
        val location = LocationUtils.getCurrentLocation(context)
        location?.let {
            mapLocation = GeoPoint(it.latitude, it.longitude)
            riderViewModel.updateRiderLocation(it.latitude, it.longitude, riderEmail)
        }
    }
    LaunchedEffect(tripStage, matchedDriver) {
        if (tripStage == TripStage.SEARCHING && matchedDriver != null) {
            delay(2500)
            tripStage = TripStage.DRIVER_ASSIGNED
            tripProgressText = "Driver assigned"
            delay(3500)
            tripStage = TripStage.DRIVER_ARRIVING
            tripProgressText = "Driver arriving"
            delay(5000)
            tripStage = TripStage.TRIP_STARTED
            tripProgressText = "Trip started"
            delay(7000)
            tripStage = TripStage.TRIP_COMPLETED
            tripProgressText = "Trip completed"
            searchingRide = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hello! ${currentRider.value?.name ?: "Customer"}") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigate(Routes.profile(riderEmail)) }) {
                        Icon(Icons.Default.Person, contentDescription = null)
                    }
                },
                actions = {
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
                    }) {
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
            if (tripStage != TripStage.IDLE) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Demo Trip Status", style = MaterialTheme.typography.titleMedium)
                        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
                        Text("Status: ${tripProgressText.ifBlank { "Searching..." }}")
                        if (matchedDriver != null) {
                            Text("Driver: ${matchedDriver?.driverName}")
                        }
                        if (etaMinutes > 0) {
                            Text("ETA: $etaMinutes min")
                        }
                        if (estimatedFareKes > 0) {
                            Text("Estimated fare: KES $estimatedFareKes")
                        }
                    }
                }
            }
            OSMMapView(
                modifier = Modifier.weight(1f),
                mapLocation = mapLocation,
                rides = listOfAvailableRides.value,
                onRideClick = { selectedRide = it }
            )

            if (trackingBottomSheet.value) {
                myRequest.forEach { request ->
                    ModalBottomSheet(
                        onDismissRequest = { trackingBottomSheet.value = false }
                    ) {

                        if (request != null) TrackingCard(request , navController)
                        else Text("You have no ride request currently")

                    }
                }
            }

            selectedRide?.let { driver ->
                driverViewModel.fetchCurrentDriver(driver.driverEmail)
                ModalBottomSheet(
                    onDismissRequest = { selectedRide = null }
                ) {
                    RideCard(
                        driver = driver,
                        riderViewModel = riderViewModel,
                        rider = currentRider.value,
                        navController = navController,
                        isSearching = searchingRide,
                        onBookRide = {
                            val nearest = listOfAvailableRides.value.minByOrNull { availableRide ->
                                abs(availableRide.driverLatitude - (currentRider.value?.riderLatitude ?: 0.0)) +
                                        abs(availableRide.driverLongitude - (currentRider.value?.riderLongitude ?: 0.0))
                            } ?: driver
                            matchedDriver = nearest
                            val approxDistanceKm =
                                (abs(nearest.driverLatitude - (currentRider.value?.riderLatitude ?: 0.0)) +
                                        abs(nearest.driverLongitude - (currentRider.value?.riderLongitude ?: 0.0))) * 111
                            etaMinutes = (approxDistanceKm / 0.5).toInt().coerceIn(2, 18)
                            estimatedFareKes = (120 + (approxDistanceKm * 40)).toInt().coerceAtLeast(150)
                            tripStage = TripStage.SEARCHING
                            tripProgressText = "Looking for nearby drivers..."
                            searchingRide = true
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
    navController: NavController,
    isSearching: Boolean,
    onBookRide: () -> Unit
) {
    val riderDestination by riderViewModel.riderDestination.collectAsState()

    Column(
        modifier = Modifier
            .padding(24.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Ride Details", style = MaterialTheme.typography.titleLarge)
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)


        val averageRatings = if (driver.numberOfRatings > 0) {
            driver.driverRating / driver.numberOfRatings
        } else {
            0
        }
        InfoRow("Driver", driver.driverName)
        InfoRow("Driver Contact", driver.driverPhoneNumber)
        InfoRow("Car", "${driver.carModel} (${driver.carColor})")
        InfoRow("Plate", driver.carNumberPlate)
        InfoRow("Rating", "⭐ ${averageRatings}/5")

        OutlinedTextField(
            value = riderDestination,
            onValueChange = { riderViewModel.onRiderDestinationChange(it) },
            label = { Text("Enter your destination") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            enabled = !isSearching,
            onClick = {
                rider?.let {
                    val location = GeoPoint(it.riderLatitude, it.riderLongitude)
                    val request = RiderRequest(
                        riderEmail = it.email,
                        riderPhoneNumber = it.phoneNumber,
                        driverEmail = driver.driverEmail,
                        riderLatitude = location.latitude,
                        riderLongitude = location.longitude,
                        riderDestination = riderDestination,
                        driverContact = driver.driverPhoneNumber,
                    )
                    riderViewModel.riderRequestRide(request)
                    onBookRide()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(if (isSearching) "Searching for driver..." else "Book this ride")
        }
    }
}

@Composable
fun TrackingCard(request: RiderRequest, navController: NavController) {
    val riderViewModel : RiderViewModel = viewModel()
    LaunchedEffect(Unit) {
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
            Row (
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ){
                Text("Your Ride Request", style = MaterialTheme.typography.titleMedium)
                Icon(
                    Icons.Default.Star,
                    contentDescription = "rate",
                    modifier = Modifier
                        .clickable {
                            navController.navigate(Routes.driverRating(request.driverEmail))
                            Log.e(
                                "DriverID",
                                request.driverEmail
                            )
                        },
                    tint = Color.Magenta
                )
            }

            HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
            if (!request.rejectedRide) {
                Text(
                    "Driver is coming",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Green.copy(.7f)
                )
            }
            InfoRow("Your Email", request.riderEmail)
            InfoRow("Driver Email", request.driverEmail)
            InfoRow("Driver Contact", request.driverContact)

            InfoRow("Destination", request.riderDestination)
            val status = if (request.rejectedRide) "Rejected" else "Pending"
            val color = if (request.rejectedRide) Color.Red else Color(0xFF388E3C)
            InfoRow("Status", status, color)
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