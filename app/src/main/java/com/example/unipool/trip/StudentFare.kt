package com.example.unipool.trip

import kotlin.math.roundToInt

object StudentFare {
    private const val BASE_FARE_KES = 80
    private const val PER_KM_KES = 25
    private const val PER_MIN_KES = 2
    private const val MIN_FARE_KES = 50
    private const val CAMPUS_DISCOUNT = 0.18
    private const val CAMPUS_RADIUS_KM = 0.45

    private val campusKeywords = listOf(
        "campus", "hostel", "university", "lecture", "college",
        "uni", "gate", "stage", "dorm", "hall"
    )

    data class CampusHub(val name: String, val latitude: Double, val longitude: Double)

    val hubs = listOf(
        CampusHub("Main campus gate", -1.286389, 36.817223),
        CampusHub("Town campus", -1.2833, 36.8219)
    )

    fun isCampusTrip(destination: String, dest: GeoCoord?, pickup: GeoCoord?): Boolean {
        val text = destination.lowercase()
        if (campusKeywords.any { text.contains(it) }) return true
        val points = listOfNotNull(dest, pickup)
        return points.any { point ->
            hubs.any { hub ->
                GeoMath.haversineKm(point.latitude, point.longitude, hub.latitude, hub.longitude) <= CAMPUS_RADIUS_KM
            }
        }
    }

    fun quote(
        distanceKm: Double,
        durationMin: Int,
        destination: String,
        dest: GeoCoord?,
        pickup: GeoCoord?,
        occupiedSeats: Int,
        maxSeats: Int
    ): FareBreakdown {
        val km = distanceKm.coerceAtLeast(0.3)
        val minutes = durationMin.coerceAtLeast(1)
        val campus = isCampusTrip(destination, dest, pickup)
        val base = BASE_FARE_KES
        val distanceFare = (km * PER_KM_KES).roundToInt()
        val timeFare = minutes * PER_MIN_KES
        val subtotal = base + distanceFare + timeFare
        val discount = if (campus) (subtotal * CAMPUS_DISCOUNT).roundToInt() else 0
        val total = (subtotal - discount).coerceAtLeast(MIN_FARE_KES)
        val seats = occupiedSeats.coerceIn(1, maxSeats.coerceAtLeast(1))
        val share = (total / seats.toDouble()).roundToInt().coerceAtLeast(MIN_FARE_KES / seats)
        return FareBreakdown(
            distanceKm = km,
            durationMin = minutes,
            baseFareKes = base,
            distanceFareKes = distanceFare,
            timeFareKes = timeFare,
            campusDiscountKes = discount,
            totalKes = total,
            seatShareKes = share,
            occupiedSeats = seats,
            maxSeats = maxSeats.coerceAtLeast(seats),
            isCampusTrip = campus
        )
    }
}
