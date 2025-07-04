package com.example.unipool.rider.domain

sealed class RideState {
    object Uninitialized : RideState()
    object Loading : RideState()
    data class Success(val message: String) : RideState()
    data class Error(val message: String) : RideState()
}