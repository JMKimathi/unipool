package com.example.unipool.rider.data

import kotlinx.serialization.Serializable

@Serializable
data class RiderRequest(
    val id: Int = 0,
    val riderEmail: String,
    val riderPhoneNumber: String,
    val driverEmail: String,
    val driverContact: String,
    val riderLatitude: Double =0.0,
    val riderLongitude: Double=0.0,
    val riderDestination: String,
    val rejectedRide: Boolean = false,
)