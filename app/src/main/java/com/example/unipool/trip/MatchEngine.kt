package com.example.unipool.trip

import com.example.unipool.driver.data.Driver

object MatchEngine {
    private const val MAX_DETOUR_KM = 2.4
    private const val CANDIDATE_LIMIT = 6

    suspend fun rankDrivers(
        pickup: GeoCoord,
        destination: GeoCoord,
        destinationText: String,
        drivers: List<Driver>
    ): List<DriverMatch> {
        val candidates = drivers
            .filter { it.isAvailable && it.availableSeats > 0 && it.driverLatitude != 0.0 }
            .sortedBy {
                GeoMath.haversineKm(
                    pickup.latitude,
                    pickup.longitude,
                    it.driverLatitude,
                    it.driverLongitude
                )
            }
            .take(CANDIDATE_LIMIT)

        if (candidates.isEmpty()) return emptyList()

        val direct = RouteService.route(listOf(pickup, destination))
            ?: return emptyList()

        return candidates.mapNotNull { driver ->
            val driverPoint = GeoCoord(driver.driverLatitude, driver.driverLongitude)
            val viaDriver = RouteService.route(listOf(driverPoint, pickup, destination))
                ?: return@mapNotNull null
            val pickupLeg = RouteService.route(listOf(driverPoint, pickup))
            val detourKm = (viaDriver.distanceKm - direct.distanceKm).coerceAtLeast(0.0)
            if (detourKm > MAX_DETOUR_KM) return@mapNotNull null

            val occupied = (driver.maxSeats - driver.availableSeats + 1).coerceIn(1, driver.maxSeats)
            val fare = StudentFare.quote(
                distanceKm = direct.distanceKm,
                durationMin = direct.durationMin,
                destination = destinationText,
                dest = destination,
                pickup = pickup,
                occupiedSeats = occupied,
                maxSeats = driver.maxSeats
            )
            DriverMatch(
                driverEmail = driver.driverEmail,
                pickupEtaMin = pickupLeg?.durationMin ?: GeoMath.etaMinutes(
                    GeoMath.haversineKm(
                        driver.driverLatitude,
                        driver.driverLongitude,
                        pickup.latitude,
                        pickup.longitude
                    )
                ),
                tripDistanceKm = direct.distanceKm,
                tripDurationMin = direct.durationMin,
                detourKm = detourKm,
                fare = fare,
                routePoints = viaDriver.points.ifEmpty { direct.points }
            )
        }.sortedWith(
            compareBy<DriverMatch> { it.detourKm }
                .thenBy { it.pickupEtaMin }
                .thenBy { it.fare.seatShareKes }
        )
    }

    suspend fun quoteForDriver(
        driver: Driver,
        pickup: GeoCoord,
        destination: GeoCoord,
        destinationText: String
    ): DriverMatch? {
        return rankDrivers(pickup, destination, destinationText, listOf(driver)).firstOrNull()
            ?: run {
                val driverPoint = GeoCoord(driver.driverLatitude, driver.driverLongitude)
                val trip = RouteService.route(listOf(pickup, destination)) ?: return null
                val pickupLeg = RouteService.route(listOf(driverPoint, pickup))
                val occupied = (driver.maxSeats - driver.availableSeats + 1).coerceIn(1, driver.maxSeats)
                val fare = StudentFare.quote(
                    distanceKm = trip.distanceKm,
                    durationMin = trip.durationMin,
                    destination = destinationText,
                    dest = destination,
                    pickup = pickup,
                    occupiedSeats = occupied,
                    maxSeats = driver.maxSeats
                )
                DriverMatch(
                    driverEmail = driver.driverEmail,
                    pickupEtaMin = pickupLeg?.durationMin ?: GeoMath.etaMinutes(trip.distanceKm / 4),
                    tripDistanceKm = trip.distanceKm,
                    tripDurationMin = trip.durationMin,
                    detourKm = pickupLeg?.distanceKm ?: 0.0,
                    fare = fare,
                    routePoints = trip.points
                )
            }
    }
}
