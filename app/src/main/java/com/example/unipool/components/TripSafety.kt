package com.example.unipool.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.unipool.driver.data.Driver
import com.example.unipool.rider.data.RiderRequest
import com.example.unipool.trip.TripStatus

// Kenya's emergency line. 112 also works on all networks.
private const val EMERGENCY_NUMBER = "999"

@Composable
fun TripSafetyButtons(request: RiderRequest, driver: Driver?) {
    val context = LocalContext.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            modifier = Modifier.weight(1f),
            onClick = {
                val text = shareText(request, driver)
                val send = Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, text)
                context.startActivity(Intent.createChooser(send, "Share trip"))
            }
        ) {
            Icon(Icons.Default.Share, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Share trip")
        }
        Button(
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
            onClick = {
                // Opens the dialler with the number filled in; the user still taps call
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$EMERGENCY_NUMBER")))
            }
        ) {
            Icon(Icons.Default.Warning, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("SOS")
        }
    }
}

private fun shareText(request: RiderRequest, driver: Driver?): String {
    val lines = mutableListOf("I'm on a Unipool ride to ${request.riderDestination}.")
    if (driver != null) {
        lines += "Driver: ${driver.driverName}, ${driver.driverPhoneNumber}"
        lines += "Car: ${driver.carColor} ${driver.carModel}, plate ${driver.carNumberPlate}"
        if (driver.driverLatitude != 0.0) {
            lines += "Driver's last location: https://www.openstreetmap.org/?mlat=${driver.driverLatitude}&mlon=${driver.driverLongitude}#map=17/${driver.driverLatitude}/${driver.driverLongitude}"
        }
    } else {
        lines += "Driver contact: ${request.driverContact}"
    }
    lines += "Status: ${TripStatus.label(request.status, request.rejectedRide)}"
    return lines.joinToString("\n")
}
