package com.example.unipool.trip

import org.junit.Assert.assertEquals
import org.junit.Test

class GeoMathTest {

    @Test
    fun `same point is zero km`() {
        assertEquals(0.0, GeoMath.haversineKm(-1.3, 36.8, -1.3, 36.8), 0.0001)
    }

    @Test
    fun `one degree of latitude is about 111 km`() {
        assertEquals(111.2, GeoMath.haversineKm(0.0, 36.8, 1.0, 36.8), 0.5)
    }

    @Test
    fun `eta at average speed`() {
        // 14 km at 28 km/h = 30 minutes
        assertEquals(30, GeoMath.etaMinutes(14.0))
    }

    @Test
    fun `eta is never below one minute`() {
        assertEquals(1, GeoMath.etaMinutes(0.0))
        assertEquals(1, GeoMath.etaMinutes(0.01))
    }
}
