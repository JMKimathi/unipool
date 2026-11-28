package com.example.unipool.trip

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentFareTest {

    private val strathmore = GeoCoord(-1.3097, 36.8125)
    private val westlands = GeoCoord(-1.2676, 36.8108)

    @Test
    fun `campus keyword gives campus trip`() {
        assertTrue(StudentFare.isCampusTrip("Strathmore main gate", null, null))
    }

    @Test
    fun `point near campus gives campus trip`() {
        assertTrue(StudentFare.isCampusTrip("Ole Sangale Road", strathmore, null))
    }

    @Test
    fun `trip far from campus is not a campus trip`() {
        assertFalse(StudentFare.isCampusTrip("Westlands", westlands, westlands))
    }

    @Test
    fun `fare adds base, distance and time`() {
        val fare = StudentFare.quote(10.0, 20, "Westlands", westlands, westlands, 1, 4)
        assertEquals(80 + 250 + 40, fare.totalKes)
        assertEquals(0, fare.campusDiscountKes)
    }

    @Test
    fun `campus trips get a discount`() {
        val normal = StudentFare.quote(10.0, 20, "Westlands", westlands, westlands, 1, 4)
        val campus = StudentFare.quote(10.0, 20, "Strathmore", strathmore, westlands, 1, 4)
        assertTrue(campus.totalKes < normal.totalKes)
        assertEquals(normal.totalKes - campus.campusDiscountKes, campus.totalKes)
    }

    @Test
    fun `sharing seats lowers each share`() {
        val alone = StudentFare.quote(10.0, 20, "Westlands", westlands, westlands, 1, 4)
        val shared = StudentFare.quote(10.0, 20, "Westlands", westlands, westlands, 3, 4)
        assertEquals(alone.totalKes, shared.totalKes)
        assertTrue(shared.seatShareKes < alone.seatShareKes)
    }

    @Test
    fun `very short trip still costs at least the minimum`() {
        val fare = StudentFare.quote(0.0, 0, "Westlands", westlands, westlands, 1, 4)
        assertTrue(fare.totalKes >= 50)
    }

    @Test
    fun `seats are kept within the car size`() {
        val fare = StudentFare.quote(5.0, 10, "Westlands", westlands, westlands, 9, 4)
        assertEquals(4, fare.occupiedSeats)
    }
}
