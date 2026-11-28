package com.example.unipool.trip

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object GeoMath {
    private const val EARTH_RADIUS_KM = 6371.0

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2.0)
        return 2 * EARTH_RADIUS_KM * asin(sqrt(a))
    }

    fun etaMinutes(distanceKm: Double, averageSpeedKmh: Double = 28.0): Int {
        if (distanceKm <= 0.0 || averageSpeedKmh <= 0.0) return 1
        return ((distanceKm / averageSpeedKmh) * 60.0).toInt().coerceAtLeast(1)
    }
}
