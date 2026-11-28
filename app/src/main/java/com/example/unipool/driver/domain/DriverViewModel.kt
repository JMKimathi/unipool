package com.example.unipool.driver.domain

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unipool.auth.User
import com.example.unipool.driver.data.Driver
import com.example.unipool.rider.data.RiderRequest
import com.example.unipool.trip.TripStatus
import com.example.unipool.utils.listenToTable
import com.example.unipool.utils.stopListening
import com.example.unipool.utils.supabaseClient
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class DriverViewModel : ViewModel() {
    private val _driverState = MutableStateFlow<DriverSate>(DriverSate.Uninitialized)
    val driverState: MutableStateFlow<DriverSate> get() = _driverState

    private val _riderRequests = MutableStateFlow<List<RiderRequest>>(emptyList())
    val riderRequests: MutableStateFlow<List<RiderRequest>> get() = _riderRequests

    private val _currentDriver = MutableStateFlow<Driver?>(null)
    val currentDriver: MutableStateFlow<Driver?> get() = _currentDriver

    private val _carModel = MutableStateFlow("")
    val carModel: MutableStateFlow<String> get() = _carModel

    private val _carColor = MutableStateFlow("")
    val carColor: MutableStateFlow<String> get() = _carColor


    private val _carNumberPlate = MutableStateFlow("")
    val carNumberPlate: MutableStateFlow<String> get() = _carNumberPlate

    private val _driverName = MutableStateFlow("")
    val driverName: MutableStateFlow<String> get() = _driverName

    private val _driverEmail = MutableStateFlow("")
    val driverEmail: MutableStateFlow<String> get() = _driverEmail
    private val _driverPhoneNumber = MutableStateFlow("")
    val driverPhoneNumber: MutableStateFlow<String> get() = _driverPhoneNumber


    val onCarModelChange: (String) -> Unit = {
        _carModel.value = it
    }
    val onCarColorChange: (String) -> Unit = {
        _carColor.value = it
    }

    val onCarNumberPlateChange: (String) -> Unit = {
        _carNumberPlate.value = it
    }
    val onDriverNameChange: (String) -> Unit = {
        _driverName.value = it
    }
    val onDriverEmailChange: (String) -> Unit = {
        _driverEmail.value = it
    }
    val onDriverPhoneNumberChange: (String) -> Unit = {
        _driverPhoneNumber.value = it
    }

    //Create Ride
    fun createRide(ride: Driver) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["driver_ride"].insert(ride)
                _driverState.value = DriverSate.Success("Ride created successfully")
            } catch (e: Exception) {
                _driverState.value = DriverSate.Error(mapErrorMessage(e.message))
            }
        }
    }

    //create user driver
    fun createUserDriver(user: User) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["user"].insert(user)
                _driverState.value = DriverSate.Success("Rider profile created successfully")
            } catch (e: Exception) {
                _driverState.value = DriverSate.Error(mapErrorMessage(e.message))
            }
        }
    }

    fun fetchCurrentDriver(driverEmail: String) {
        viewModelScope.launch {
            try {
                val response = supabaseClient
                    .postgrest["driver_ride"]
                    .select {
                        filter { eq("driverEmail", driverEmail) }
                    }
                    .decodeList<Driver>()
                if (response.isNotEmpty()) {
                    _currentDriver.value = response.first()
                    populateFormFiled(_currentDriver.value!!)
                    Log.e("DriverViewModel", "Current driver: ${_currentDriver.value}")
                } else {
                    _driverState.value =
                        DriverSate.Error("No driver found with email: $driverEmail")
                }
            } catch (e: Exception) {
                _driverState.value = DriverSate.Error(mapErrorMessage(e.message))
            }
        }
    }

    // Driver accept ride
    fun rejectRequest(riderRequest: RiderRequest) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["riderRequest"].update({
                    set("rejectedRide", true)
                    set("acceptedRide", false)
                    set("status", TripStatus.REJECTED)
                }) {
                    filter {
                        eq("id", riderRequest.id)
                    }
                }
            } catch (e: Exception) {
                _driverState.value = DriverSate.Error(mapErrorMessage(e.message))
            }
        }
    }

    // Driver update ride
    fun updateDriverRide(driver: Driver) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["driver_ride"].update(driver) {
                    filter {
                        eq("driverEmail", driver.driverEmail)
                    }
                }
                _driverState.value = DriverSate.Success("Driver ride updated successfully")
            } catch (e: Exception) {
                _driverState.value = DriverSate.Error(mapErrorMessage(e.message))
            }
        }
    }

    //driver update isOnTheWay
    fun updateIsOnTheWay(driverEmail: String) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["driver_ride"].update({
                    set("driverIsComing", true)
                }) {
                    filter {
                        eq("driverEmail", driverEmail)
                    }
                }
                _driverState.value = DriverSate.Success("Driver is on the way")
            } catch (e: Exception) {
                _driverState.value = DriverSate.Error(mapErrorMessage(e.message))
            }
        }
    }

    //driver update isAvailable
    fun updateIsAvailable(driverEmail: String, isAvailable: Boolean) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["driver_ride"].update({
                    set("isAvailable", isAvailable)
                }) {
                    filter {
                        eq("driverEmail", driverEmail)
                    }
                }
                _driverState.value = DriverSate.Success("Driver is available")
            } catch (e: Exception) {
                _driverState.value = DriverSate.Error(mapErrorMessage(e.message))
            }
        }
    }

    //fun fetch riderRequest
    fun fetchRiderRequests(email: String) {
        viewModelScope.launch {
            try {
                val riderRequests = supabaseClient.postgrest["riderRequest"]
                    .select() {
                        filter {
                            eq("driverEmail", email)
                            neq("status", TripStatus.COMPLETED)
                        }
                    }
                    .decodeList<RiderRequest>()
                _riderRequests.value = riderRequests
                _driverState.value = DriverSate.Success("Rider requests fetched successfully")
                Log.e("riderRequests", riderRequests.toString())
            } catch (e: Exception) {
                _driverState.value = DriverSate.Error(mapErrorMessage(e.message))
                Log.e("riderRequests", e.message.toString())
            }
        }
    }

    //update driver location
    fun updateDriverLocation(driverLatitude: Double, driverLongitude: Double, driverEmail: String) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["driver_ride"].update({
                    set("driverLatitude", driverLatitude)
                    set("driverLongitude", driverLongitude)
                }) {
                    filter {
                        eq("driverEmail", driverEmail)
                    }
                }
            } catch (e: Exception) {
                Log.e("DriverViewModel", "Location update failed: ${e.message}")
            }
        }
    }

    fun acceptRequest(request: RiderRequest, driverEmail: String) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["riderRequest"].update({
                    set("rejectedRide", false)
                    set("acceptedRide", true)
                    set("status", TripStatus.ACCEPTED)
                }) {
                    filter { eq("id", request.id) }
                }
                val driver = _currentDriver.value
                val remaining = ((driver?.availableSeats ?: 4) - request.seatsRequested).coerceAtLeast(0)
                supabaseClient.postgrest["driver_ride"].update({
                    set("driverIsComing", true)
                    set("availableSeats", remaining)
                    set("isAvailable", remaining > 0)
                }) {
                    filter { eq("driverEmail", driverEmail) }
                }
                fetchCurrentDriver(driverEmail)
                fetchRiderRequests(driverEmail)
                _driverState.value = DriverSate.Success("Ride accepted")
            } catch (e: Exception) {
                _driverState.value = DriverSate.Error(mapErrorMessage(e.message))
            }
        }
    }

    fun startTrip(request: RiderRequest, driverEmail: String) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["riderRequest"].update({
                    set("status", TripStatus.IN_PROGRESS)
                    set("acceptedRide", true)
                }) {
                    filter { eq("id", request.id) }
                }
                updateIsOnTheWay(driverEmail)
                fetchRiderRequests(driverEmail)
                _driverState.value = DriverSate.Success("Trip started")
            } catch (e: Exception) {
                _driverState.value = DriverSate.Error(mapErrorMessage(e.message))
            }
        }
    }

    fun completeTrip(request: RiderRequest, driverEmail: String) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["riderRequest"].update({
                    set("status", TripStatus.COMPLETED)
                    set("acceptedRide", true)
                }) {
                    filter { eq("id", request.id) }
                }
                val driver = _currentDriver.value
                val restored = ((driver?.availableSeats ?: 0) + request.seatsRequested)
                    .coerceAtMost(driver?.maxSeats ?: 4)
                supabaseClient.postgrest["driver_ride"].update({
                    set("driverIsComing", false)
                    set("availableSeats", restored)
                    set("isAvailable", true)
                }) {
                    filter { eq("driverEmail", driverEmail) }
                }
                fetchCurrentDriver(driverEmail)
                fetchRiderRequests(driverEmail)
                _driverState.value = DriverSate.Success("Trip completed")
            } catch (e: Exception) {
                _driverState.value = DriverSate.Error(mapErrorMessage(e.message))
            }
        }
    }

    fun populateFormFiled(driver: Driver) {
        _carModel.value = driver.carModel
        _carColor.value = driver.carColor
        _carNumberPlate.value = driver.carNumberPlate
        _driverName.value = driver.driverName
        _driverEmail.value = driver.driverEmail
        _driverPhoneNumber.value = driver.driverPhoneNumber
    }

    private var requestsChannel: RealtimeChannel? = null

    // New or changed requests for this driver show up straight away
    fun listenForRiderRequests(email: String) {
        if (requestsChannel != null || email.isBlank()) return
        requestsChannel = viewModelScope.listenToTable(
            channelName = "driver-requests-$email",
            tableName = "riderRequest",
            column = "driverEmail",
            value = email
        ) { fetchRiderRequests(email) }
    }

    override fun onCleared() {
        stopListening(requestsChannel)
        requestsChannel = null
        super.onCleared()
    }

    private fun mapErrorMessage(message: String?): String {
        return when {
            message == null -> "unknown error occurred"
            message.contains("unauthorized", ignoreCase = true) ->
                "You are not logged in. Please sign in."

            message.contains("forbidden", ignoreCase = true) ->
                "You don't have permission to perform this action."

            message.contains("timeout", ignoreCase = true) ||
                    message.contains("unreachable", ignoreCase = true) ->
                "Network issue. Please try again later."

            message.contains("internal Server Error", ignoreCase = true) ->
                "A server error occurred. Try again later."

            else -> "An unexpected error occurred: $message"
        }
    }
}