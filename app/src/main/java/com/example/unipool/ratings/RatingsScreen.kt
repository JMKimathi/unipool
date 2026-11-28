package com.example.unipool.ratings

import androidx.compose.material3.MaterialTheme
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.unipool.rider.domain.RiderViewModel
import com.example.unipool.utils.supabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun RateRideScreen(
    navController: NavController,
    driverEmail: String
) {
    val context = LocalContext.current
    val riderViewModel: RiderViewModel = viewModel()
    val selectedStars by riderViewModel.selectedStar.collectAsState()
    val scope = rememberCoroutineScope()
    val singleDriver by riderViewModel.singleDriver.collectAsState()
    LaunchedEffect(Unit) {
        riderViewModel.viewDriver(driverEmail)
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text("Rate Ride", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.DirectionsCar,
                contentDescription = "Car Icon",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .size(100.dp)
                    .padding(8.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Driver: ${singleDriver?.driverEmail}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                Text("Car Model: ${singleDriver?.carModel}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                Text("Car Color: ${singleDriver?.carColor}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Rate how your trip was out of five.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 1..5) {
                    val icon: ImageVector =
                        if (i <= selectedStars) Icons.Filled.Star else Icons.Outlined.Star
                    val tintColor =
                        if (i <= selectedStars) Color(0xFFFFC107) else Color.Gray

                    Image(
                        imageVector = icon,
                        contentDescription = "Star $i",
                        modifier = Modifier
                            .size(40.dp)
                            .padding(6.dp)
                            .clickable { riderViewModel.onSelectedStarChange(i) },
                        colorFilter = ColorFilter.tint(tintColor)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        val numberOfRatings = singleDriver?.numberOfRatings ?: 0
        val updatedDriver = singleDriver?.copy(
            driverRating = selectedStars,
            numberOfRatings = numberOfRatings + 1
        )
        Button(
            onClick = {
                if (selectedStars > 0 && updatedDriver != null) {
                    scope.launch {
                        riderViewModel.rateDriver(updatedDriver)
                        if (singleDriver != null){
                            riderViewModel.deleteRideRequest(
                                driverEmail,
                                supabaseClient.auth.currentUserOrNull()?.email.orEmpty()
                            )
                        }

                    }
                    navController.popBackStack()
                } else {
                    Toast.makeText(context, "Please select a rating", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Submit Rating")
        }
    }
}