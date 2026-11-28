package com.example.unipool.trip

object TripStatus {
    const val PENDING = "PENDING"
    const val ACCEPTED = "ACCEPTED"
    const val IN_PROGRESS = "IN_PROGRESS"
    const val COMPLETED = "COMPLETED"
    const val REJECTED = "REJECTED"

    fun label(status: String, rejected: Boolean): String {
        if (rejected || status == REJECTED) return "Declined"
        return when (status) {
            ACCEPTED -> "Driver on the way"
            IN_PROGRESS -> "Trip in progress"
            COMPLETED -> "Trip completed"
            PENDING -> "Waiting for driver"
            else -> status
        }
    }
}
