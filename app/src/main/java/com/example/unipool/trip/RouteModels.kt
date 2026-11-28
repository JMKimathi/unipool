package com.example.unipool.trip

data class GeoCoord(
    val latitude: Double,
    val longitude: Double
)

data class RouteEstimate(
    val distanceKm: Double,
    val durationMin: Int,
    val points: List<GeoCoord>
)

data class FareBreakdown(
    val distanceKm: Double,
    val durationMin: Int,
    val baseFareKes: Int,
    val distanceFareKes: Int,
    val timeFareKes: Int,
    val campusDiscountKes: Int,
    val totalKes: Int,
    val seatShareKes: Int,
    val occupiedSeats: Int,
    val maxSeats: Int,
    val isCampusTrip: Boolean
)

data class DriverMatch(
    val driverEmail: String,
    val pickupEtaMin: Int,
    val tripDistanceKm: Double,
    val tripDurationMin: Int,
    val detourKm: Double,
    val fare: FareBreakdown,
    val routePoints: List<GeoCoord>
)
