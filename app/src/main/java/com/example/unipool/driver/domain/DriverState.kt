package com.example.unipool.driver.domain

import com.example.unipool.driver.data.Driver

sealed class DriverSate {
    object Uninitialized : DriverSate()
    object Loading : DriverSate()
    data class Success(val message: String) : DriverSate()
    data class Error(val message: String) : DriverSate()
    data class AcceptRequest(val driver: Driver) : DriverSate()
}