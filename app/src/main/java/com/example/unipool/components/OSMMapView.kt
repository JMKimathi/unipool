package com.example.unipool.components

import android.graphics.Color
import android.view.View
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.unipool.R
import com.example.unipool.driver.data.Driver
import com.example.unipool.trip.GeoCoord
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@Composable
fun OSMMapView(
    modifier: Modifier = Modifier,
    mapLocation: GeoPoint?,
    rides: List<Driver>,
    routePoints: List<GeoCoord> = emptyList(),
    destination: GeoCoord? = null,
    trackedDriver: Driver? = null,
    onRideClick: (Driver) -> Unit
) {
    val context = LocalContext.current

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { ctx ->
            Configuration.getInstance().userAgentValue = ctx.packageName
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                controller.setZoom(16.5)
                setMultiTouchControls(true)
                overScrollMode = View.OVER_SCROLL_NEVER
                val locationOverlay = MyLocationNewOverlay(this).apply {
                    enableMyLocation()
                    enableFollowLocation()
                }
                overlays.add(locationOverlay)
            }
        },
        update = { mapView ->
            mapLocation?.let { location ->
                mapView.controller.setCenter(location)
            }

            mapView.overlays.removeAll { overlay -> overlay is Marker || overlay is Polyline }

            if (routePoints.size >= 2) {
                val polyline = Polyline().apply {
                    setPoints(routePoints.map { GeoPoint(it.latitude, it.longitude) })
                    outlinePaint.color = Color.parseColor("#1565C0")
                    outlinePaint.strokeWidth = 10f
                }
                mapView.overlays.add(polyline)
            }

            destination?.let { dest ->
                val destMarker = Marker(mapView).apply {
                    position = GeoPoint(dest.latitude, dest.longitude)
                    title = "Destination"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                mapView.overlays.add(destMarker)
            }

            rides.forEach { driver ->
                if (driver.driverLatitude == 0.0 && driver.driverLongitude == 0.0) return@forEach
                val marker = Marker(mapView).apply {
                    position = GeoPoint(driver.driverLatitude, driver.driverLongitude)
                    title = "${driver.driverName} (${driver.carModel})"
                    snippet = "${driver.availableSeats} seats • tap to book"
                    icon = ContextCompat.getDrawable(
                        context,
                        R.drawable.baseline_directions_car_filled_24
                    )
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    icon?.mutate()?.setTint(
                        if (driver.isAvailable) Color.parseColor("#1565C0")
                        else Color.parseColor("#C62828")
                    )
                    setOnMarkerClickListener { _, _ ->
                        onRideClick(driver)
                        true
                    }
                }
                mapView.overlays.add(marker)
            }

            trackedDriver?.let { driver ->
                if (driver.driverLatitude == 0.0 && driver.driverLongitude == 0.0) return@let
                val marker = Marker(mapView).apply {
                    position = GeoPoint(driver.driverLatitude, driver.driverLongitude)
                    title = "Your driver: ${driver.driverName}"
                    snippet = "${driver.carColor} ${driver.carModel} • ${driver.carNumberPlate}"
                    icon = ContextCompat.getDrawable(
                        context,
                        R.drawable.baseline_directions_car_filled_24
                    )
                    icon?.mutate()?.setTint(Color.parseColor("#2E7D32"))
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                mapView.overlays.add(marker)
            }

            mapView.invalidate()
        }
    )
}
