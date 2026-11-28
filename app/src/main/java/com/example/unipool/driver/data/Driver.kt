package com.example.unipool.driver.data

import kotlinx.serialization.Serializable

@Serializable
data class Driver(
    val id: Int = 0,
    val carModel: String,
    val carColor: String,
    val carNumberPlate: String,
    val driverName: String,
    val driverPhoneNumber: String,
    val driverEmail: String,
    val driverRating: Int = 0,
    val numberOfRatings: Int = 0,
    val isAvailable: Boolean = true,
    val driverLatitude: Double = 0.0,
    val driverLongitude: Double = 0.0,
    val driverIsComing: Boolean = false,
    val maxSeats: Int = 4,
    val availableSeats: Int = 4
)
