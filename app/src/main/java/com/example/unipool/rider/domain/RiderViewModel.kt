package com.example.unipool.rider.domain

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unipool.auth.User
import com.example.unipool.driver.data.Driver
import com.example.unipool.rider.data.Rider
import com.example.unipool.rider.data.RiderRequest
import com.example.unipool.utils.supabaseClient
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable


class RiderViewModel : ViewModel() {

    init {
        viewAvailableRides()
    }

    private val _listOfAvailableRides = MutableStateFlow<List<Driver>>(emptyList())
    val listOfAvailableRides: StateFlow<List<Driver>> get() = _listOfAvailableRides

    private val _availableSingleRide = MutableStateFlow<Driver?>(null)
    val availableSingleRide: StateFlow<Driver?> get() = _availableSingleRide

    private val _currentRider = MutableStateFlow<Rider?>(null)
    val currentRider: StateFlow<Rider?> get() = _currentRider

    private val _myRequest = MutableStateFlow<List<RiderRequest?>>(emptyList())
    val myRequest: StateFlow<List<RiderRequest?>> get() = _myRequest

    private val _singleDriver = MutableStateFlow<Driver?>(null)
    val singleDriver: StateFlow<Driver?> get() = _singleDriver

    private val _rideState = MutableStateFlow<RideState>(RideState.Uninitialized)
    val rideState: MutableStateFlow<RideState> get() = _rideState

    private val _riderName = MutableStateFlow("")
    val riderName: MutableStateFlow<String> get() = _riderName

    private val _riderPhoneNumber = MutableStateFlow("")
    val riderPhoneNumber: MutableStateFlow<String> get() = _riderPhoneNumber

    private val _riderEmail = MutableStateFlow("")
    val riderEmail: MutableStateFlow<String> get() = _riderEmail

    private val _riderCurrentLocation = MutableStateFlow("")
    val riderCurrentLocation: MutableStateFlow<String> get() = _riderCurrentLocation

    private val _riderDestination = MutableStateFlow("")
    val riderDestination: MutableStateFlow<String> get() = _riderDestination

    private val _selectedStar = MutableStateFlow(0)
    val selectedStar: MutableStateFlow<Int> get() = _selectedStar


    val onSelectedStarChange: (Int) -> Unit = {
        _selectedStar.value = it
    }
    val onRiderNameChange: (String) -> Unit = {
        _riderName.value = it
    }


    val onRiderPhoneNumberChange: (String) -> Unit = {
        _riderPhoneNumber.value = it
    }
    val onRiderEmailChange: (String) -> Unit = {
        _riderEmail.value = it
    }
    val onRiderCurrentLocationChange: (String) -> Unit = {
        _riderCurrentLocation.value = it
    }
    val onRiderDestinationChange: (String) -> Unit = {
        _riderDestination.value = it
    }

    //Create Rider Profile
    fun createRiderProfile(rider: Rider) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["rider"].insert(rider)
                _rideState.value = RideState.Success("Rider profile created successfully")
            } catch (e: Exception) {
                _rideState.value = RideState.Error(mapErrorMessage(e.message))
            }
        }
    }


    //create user rider
    fun createUserRider(user: User) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["user"].insert(user)
                _rideState.value = RideState.Success("Rider profile created successfully")
                Log.e("UserViewModel", "Rider profile created successfully")
            } catch (e: Exception) {
                _rideState.value = RideState.Error(mapErrorMessage(e.message))
                Log.e("UserViewModel", "Error creating rider profile: ${e.message}")
            }
        }
    }

    //View Available Rides
    fun viewAvailableRides() {
        viewModelScope.launch {
            try {
                val response = supabaseClient
                    .postgrest["driver_ride"]
                    .select {
                        filter {
                            eq("isAvailable", true)
                        }
                    }
                    .decodeList<Driver>()
                Log.e("DarwinsViewModel", "Rides fetched successfully: $response")
                _listOfAvailableRides.value = response
            } catch (e: Exception) {
                Log.e("DarwinsViewModel", "Error fetching rides: ${e.message}")
                _rideState.value = RideState.Error(mapErrorMessage(e.message))
            }
        }
    }

    //View my ride request
    fun viewMyRideRequest(email: String) {
        viewModelScope.launch {
            try {
                val response = supabaseClient
                    .postgrest["riderRequest"]
                    .select {
                        filter {
                            eq("riderEmail", email)
                            eq("rejectedRide", false)
                        }
                    }
                    .decodeList<RiderRequest>()
                Log.e("MyRideViewModel", "Ride request fetched successfully: $response")
                _myRequest.value = response
            } catch (e: Exception) {
                Log.e("MyRideViewModel", "Error fetching ride request: ${e.message}")
                _rideState.value = RideState.Error(mapErrorMessage(e.message))
            }
        }
    }

    //fetch A single ride
    fun riderFetchSingleRide(rideId: Int) {
        viewModelScope.launch {
            try {
                val response = supabaseClient
                    .postgrest["ride"]
                    .select {
                        filter { eq("id", rideId) }
                    }
                    .decodeSingle<Driver>()
                Log.e("DarwinsViewModel", "Ride fetched successfully: $response")
                _availableSingleRide.value = response
            } catch (e: Exception) {
                _availableSingleRide.value = null
                Log.e("DarwinsViewModel", "Error fetching ride: ${e.message}")
            }
        }
    }

    //RiderRequestRide
    fun riderRequestRide(riderRequest: RiderRequest) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["riderRequest"].insert(riderRequest)
                _rideState.value = RideState.Success("Ride requested successfully")
                Log.e("RequestRide", "Ride requested successfully")
            } catch (e: Exception) {
                _rideState.value = RideState.Error(mapErrorMessage(e.message))
                Log.e("RequestRide", "Error requesting ride: ${e.message}")
            }
        }
    }

    //Delete Ride Request
    fun deleteRideRequest(driverEmail: String) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["riderRequest"].delete {
                    filter { eq("driverEmail", driverEmail) }
                }
                _rideState.value = RideState.Success("Ride request deleted successfully")
                Log.e("DeleteRideRequest", "Ride request deleted successfully")
            } catch (e: Exception) {
                _rideState.value = RideState.Error(mapErrorMessage(e.message))
                Log.e("DeleteRideRequest", "Error deleting ride request: ${e.message}")
            }
        }
    }

    //View Driver
    fun viewDriver(driverEmail: String) {
        viewModelScope.launch {
            try {
                val response = supabaseClient
                    .postgrest["driver_ride"]
                    .select {
                        filter { eq("driverEmail", driverEmail) }
                    }
                    .decodeSingle<Driver>()
                Log.e("JohnViewModel", "Driver fetched successfully: $response")
                _singleDriver.value = response
            } catch (e: Exception) {
                Log.e("JohnViewModel", "Error fetching driver: ${e.message}")
                _rideState.value = RideState.Error(mapErrorMessage(e.message))
            }
        }
    }

    //Rate Driver
    fun rateDriver(driver: Driver) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["driver_ride"]
                    .update({
                        set("driverRating", driver.driverRating)
                        set("numberOfRatings", driver.numberOfRatings)
                    }) {
                        filter {
                            eq("id", driver.id)
                        }
                    }
                _rideState.value = RideState.Success("Driver rated successfully")
                Log.e("RatingsViewModel", "Driver rated successfully")
            } catch (e: Exception) {
                _rideState.value = RideState.Error(mapErrorMessage(e.message))
                Log.e("RatingsViewModel", "Error rating driver: ${e.message}")
            }
        }
    }

    //fetch current rider
    fun fetchCurrentRider(riderEmail: String) {
        viewModelScope.launch {
            try {
                val response = supabaseClient
                    .postgrest["rider"]
                    .select {
                        filter { eq("email", riderEmail) }
                    }
                    .decodeList<Rider>()

                if (response.isNotEmpty()) {
                    _currentRider.value = response.first()
                    populateFormFiled(_currentRider.value!!)
                    Log.e("CurrentRider", "Current rider: ${_currentRider.value}")
                } else {
                    Log.e("CurrentRider", "No rider found with email: $riderEmail")
                    _rideState.value = RideState.Error("No rider found with email: $riderEmail")
                }
            } catch (e: Exception) {
                _rideState.value = RideState.Error(mapErrorMessage(e.message))
                Log.e("CurrentRider", "Error fetching rider: ${e.message}")
            }
        }
    }

    //update ride
    fun updateRide(rider: Rider) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["rider"].update(rider) {
                    filter {
                        eq("email", rider.email)
                    }
                }
                _rideState.value = RideState.Success("Ride updated successfully")
                Log.e("JMK4ViewModel", "Ride updated successfully")
            } catch (e: Exception) {
                _rideState.value = RideState.Error(mapErrorMessage(e.message))
            }
        }
    }

    //update rider location
    fun updateRiderLocation(riderLatitude: Double, riderLongitude: Double, riderEmail: String) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["rider"].update({
                    set("riderLatitude", riderLatitude)
                    set("riderLongitude", riderLongitude)
                }) {
                    filter {
                        eq("email", riderEmail)
                    }
                }
                _rideState.value = RideState.Success("Location updated successfully")
                Log.e("JMK4ViewModel", "Location updated successfully")
            } catch (e: Exception) {
                _rideState.value = RideState.Error(mapErrorMessage(e.message))
                Log.e("JMK4ViewModel", "Error updating location: ${e.message}")
            }
        }
    }

    fun populateFormFiled(rider: Rider) {
        _riderName.value = rider.name
        _riderPhoneNumber.value = rider.phoneNumber
        _riderEmail.value = rider.email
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