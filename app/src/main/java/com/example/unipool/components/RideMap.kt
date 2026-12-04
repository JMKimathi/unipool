package com.example.unipool.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.unipool.driver.data.Driver
import com.example.unipool.trip.GeoCoord
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState

// Strathmore, used until we know where the user is
private val DEFAULT_CENTRE = LatLng(-1.3097, 36.8125)

private fun GeoCoord.toLatLng() = LatLng(latitude, longitude)

@Composable
fun RideMap(
    modifier: Modifier = Modifier,
    myLocation: GeoCoord?,
    rides: List<Driver>,
    routePoints: List<GeoCoord> = emptyList(),
    destination: GeoCoord? = null,
    trackedDriver: Driver? = null,
    onRideClick: (Driver) -> Unit
) {
    val context = LocalContext.current
    val hasLocation = listOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ).any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }

    val camera = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(DEFAULT_CENTRE, 14f)
    }

    // Centre on the user once; after that they can pan freely
    var centred by remember { mutableStateOf(false) }
    LaunchedEffect(myLocation) {
        if (myLocation != null && !centred) {
            camera.animate(CameraUpdateFactory.newLatLngZoom(myLocation.toLatLng(), 15f))
            centred = true
        }
    }

    GoogleMap(
        modifier = modifier.fillMaxSize(),
        cameraPositionState = camera,
        properties = MapProperties(isMyLocationEnabled = hasLocation),
        uiSettings = MapUiSettings(
            myLocationButtonEnabled = hasLocation,
            zoomControlsEnabled = false,
            mapToolbarEnabled = false
        )
    ) {
        if (routePoints.size >= 2) {
            Polyline(
                points = routePoints.map { it.toLatLng() },
                color = Color(0xFF1565C0),
                width = 12f
            )
        }

        destination?.let {
            key("destination") {
                Marker(
                    state = remember { MarkerState() }.apply { position = it.toLatLng() },
                    title = "Destination",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                )
            }
        }

        rides.forEach { driver ->
            if (driver.driverLatitude == 0.0 && driver.driverLongitude == 0.0) return@forEach
            key(driver.driverEmail) {
                Marker(
                    state = remember { MarkerState() }.apply {
                        position = LatLng(driver.driverLatitude, driver.driverLongitude)
                    },
                    title = "${driver.driverName} (${driver.carModel})",
                    snippet = "${driver.availableSeats} seats • tap to book",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE),
                    onClick = {
                        onRideClick(driver)
                        true
                    }
                )
            }
        }

        trackedDriver?.let { driver ->
            if (driver.driverLatitude == 0.0 && driver.driverLongitude == 0.0) return@let
            key("tracked-${driver.driverEmail}") {
                Marker(
                    state = remember { MarkerState() }.apply {
                        position = LatLng(driver.driverLatitude, driver.driverLongitude)
                    },
                    title = "Your driver: ${driver.driverName}",
                    snippet = "${driver.carColor} ${driver.carModel} • ${driver.carNumberPlate}",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
                )
            }
        }
    }
}
