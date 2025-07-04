package com.example.unipool.components

import android.view.View
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.unipool.R
import com.example.unipool.driver.data.Driver
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@Composable
fun OSMMapView(
    modifier: Modifier = Modifier,
    mapLocation: GeoPoint?,
    rides: List<Driver>,
    onRideClick: (Driver) -> Unit
) {
    val context = LocalContext.current
    val mapViewRef = remember { mutableStateOf<MapView?>(null) }
    val addedMarkers = remember { mutableStateListOf<String>() }

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { ctx ->
            Configuration.getInstance().userAgentValue = ctx.packageName
            val mapView = MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                controller.setZoom(17.0)
                setMultiTouchControls(true)
                setOverScrollMode(View.OVER_SCROLL_NEVER)

                val locationOverlay = MyLocationNewOverlay(this).apply {
                    enableMyLocation()
                    enableFollowLocation()
                }
                overlays.add(locationOverlay)

                mapViewRef.value = this
            }
            mapView
        },
        update = { mapView ->
            mapLocation?.let { location ->
                mapView.controller.setCenter(location)

                rides.forEach { driver ->
                    val markerId =
                        "ride-marker-${driver.id}-${driver.driverName}-${driver.carModel}"

                    if (markerId !in addedMarkers) {
                        val marker = Marker(mapView).apply {
                            position = GeoPoint(driver.driverLatitude, driver.driverLongitude)
                            title = "${driver.driverName} (${driver.carModel})"
                            snippet = "Tap to view more"
                            icon = ContextCompat.getDrawable(
                                context,
                                R.drawable.baseline_directions_car_filled_24
                            )

                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

                            // Optional color filter
                            icon.mutate().setTint(
                                if (driver.isAvailable) android.graphics.Color.BLUE
                                else android.graphics.Color.RED
                            )

                            setOnMarkerClickListener { _, _ ->
                                onRideClick(driver)
                                true
                            }
                        }

                        mapView.overlays.add(marker)
                        addedMarkers.add(markerId)
                    }
                }

                mapView.invalidate()
            }
        }
    )
}