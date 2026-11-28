package com.example.unipool.rider.data

import com.example.unipool.trip.TripStatus
import kotlinx.serialization.Serializable

@Serializable
data class RiderRequest(
    val id: Int = 0,
    val riderEmail: String,
    val riderPhoneNumber: String,
    val driverEmail: String,
    val driverContact: String,
    val riderLatitude: Double = 0.0,
    val riderLongitude: Double = 0.0,
    val destLatitude: Double = 0.0,
    val destLongitude: Double = 0.0,
    val riderDestination: String,
    val estimatedFareKes: Int = 0,
    val seatShareKes: Int = 0,
    val distanceKm: Double = 0.0,
    val etaMinutes: Int = 0,
    val detourKm: Double = 0.0,
    val seatsRequested: Int = 1,
    val occupiedSeats: Int = 1,
    val acceptedRide: Boolean = false,
    val rejectedRide: Boolean = false,
    val status: String = TripStatus.PENDING
)