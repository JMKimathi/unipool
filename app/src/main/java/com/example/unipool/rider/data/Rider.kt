package com.example.unipool.rider.data

import kotlinx.serialization.Serializable

@Serializable
data class Rider(
    val id: Int = 0,
    val email: String,
    val name: String,
    val phoneNumber: String,
    val riderLatitude: Double = 0.0,
    val riderLongitude: Double = 0.0
)