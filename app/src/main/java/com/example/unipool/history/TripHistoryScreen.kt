package com.example.unipool.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.unipool.rider.data.RiderRequest
import com.example.unipool.trip.TripStatus
import com.example.unipool.utils.friendlyError
import com.example.unipool.utils.supabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripHistoryScreen(navController: NavController, email: String, asDriver: Boolean) {
    var trips by remember { mutableStateOf<List<RiderRequest>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(email, asDriver) {
        try {
            trips = supabaseClient.postgrest["riderRequest"]
                .select {
                    filter {
                        eq(if (asDriver) "driverEmail" else "riderEmail", email)
                        or {
                            eq("status", TripStatus.COMPLETED)
                            eq("status", TripStatus.REJECTED)
                        }
                    }
                    order("id", Order.DESCENDING)
                }
                .decodeList<RiderRequest>()
        } catch (e: Exception) {
            error = friendlyError(e.message)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trip history") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        val list = trips
        when {
            error != null -> Message(error!!, Modifier.padding(padding))
            list == null -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                CircularProgressIndicator()
            }
            list.isEmpty() -> Message("No past trips yet.", Modifier.padding(padding))
            else -> LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Summary(list, asDriver) }
                items(list, key = { it.id }) { TripCard(it, asDriver) }
            }
        }
    }
}

@Composable
private fun Summary(trips: List<RiderRequest>, asDriver: Boolean) {
    val done = trips.filter { it.status == TripStatus.COMPLETED }
    val total = done.sumOf { it.seatShareKes }
    val km = done.sumOf { it.distanceKm }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("${done.size} completed trips", style = MaterialTheme.typography.titleMedium)
            Text(if (asDriver) "Earned: KES $total" else "Spent: KES $total")
            Text("Distance: ${"%.1f".format(km)} km")
        }
    }
}

@Composable
private fun TripCard(trip: RiderRequest, asDriver: Boolean) {
    val declined = trip.status == TripStatus.REJECTED || trip.rejectedRide
    Card(elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(trip.riderDestination, style = MaterialTheme.typography.titleMedium)
            Text(
                TripStatus.label(trip.status, trip.rejectedRide),
                color = if (declined) Color(0xFFC62828) else Color(0xFF2E7D32)
            )
            Text(if (asDriver) "Rider: ${trip.riderEmail}" else "Driver: ${trip.driverEmail}")
            if (!declined) {
                Text("${"%.1f".format(trip.distanceKm)} km • KES ${trip.seatShareKes}")
            }
        }
    }
}

@Composable
private fun Message(text: String, modifier: Modifier) {
    Box(modifier.fillMaxSize().padding(24.dp), Alignment.Center) {
        Text(text, color = Color.Gray)
    }
}
