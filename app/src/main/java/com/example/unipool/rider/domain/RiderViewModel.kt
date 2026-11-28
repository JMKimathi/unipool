package com.example.unipool.rider.domain

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unipool.auth.User
import com.example.unipool.driver.data.Driver
import com.example.unipool.rider.data.Rider
import com.example.unipool.rider.data.RiderRequest
import com.example.unipool.trip.DriverMatch
import com.example.unipool.trip.GeoCoord
import com.example.unipool.trip.MatchEngine
import com.example.unipool.trip.RouteService
import com.example.unipool.trip.TripStatus
import com.example.unipool.utils.friendlyError
import com.example.unipool.utils.listenToTable
import com.example.unipool.utils.stopListening
import com.example.unipool.utils.supabaseClient
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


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

    private val _farePreview = MutableStateFlow<DriverMatch?>(null)
    val farePreview: StateFlow<DriverMatch?> get() = _farePreview

    private val _routePoints = MutableStateFlow<List<GeoCoord>>(emptyList())
    val routePoints: StateFlow<List<GeoCoord>> get() = _routePoints

    private val _destinationCoord = MutableStateFlow<GeoCoord?>(null)
    val destinationCoord: StateFlow<GeoCoord?> get() = _destinationCoord

    private val _bookingBusy = MutableStateFlow(false)
    val bookingBusy: StateFlow<Boolean> get() = _bookingBusy

    private val _previewError = MutableStateFlow<String?>(null)
    val previewError: StateFlow<String?> get() = _previewError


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
                            neq("status", TripStatus.REJECTED)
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
                    .postgrest["driver_ride"]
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
    fun deleteRideRequest(driverEmail: String, riderEmail: String) {
        viewModelScope.launch {
            try {
                supabaseClient.postgrest["riderRequest"].delete {
                    filter {
                        eq("driverEmail", driverEmail)
                        eq("riderEmail", riderEmail)
                    }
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
            } catch (e: Exception) {
                Log.e("JMK4ViewModel", "Error updating location: ${e.message}")
            }
        }
    }

    fun populateFormFiled(rider: Rider) {
        _riderName.value = rider.name
        _riderPhoneNumber.value = rider.phoneNumber
        _riderEmail.value = rider.email
    }

    fun clearPreview() {
        _farePreview.value = null
        _previewError.value = null
        previewDestination = null
    }

    // Destination text the current preview was worked out for
    private var previewDestination: String? = null

    fun previewRide(driver: Driver, rider: Rider, destination: String) {
        viewModelScope.launch {
            _bookingBusy.value = true
            _previewError.value = null
            try {
                val dest = RouteService.geocode(destination)
                if (dest == null) {
                    _previewError.value = "Could not find that destination. Try a clearer campus or town name."
                    _farePreview.value = null
                    return@launch
                }
                _destinationCoord.value = dest
                val pickup = GeoCoord(rider.riderLatitude, rider.riderLongitude)
                val match = MatchEngine.quoteForDriver(driver, pickup, dest, destination)
                if (match == null) {
                    _previewError.value = "No road route found. Try another destination."
                    return@launch
                }
                _farePreview.value = match
                _routePoints.value = match.routePoints
                previewDestination = destination
            } catch (e: Exception) {
                _previewError.value = mapErrorMessage(e.message)
            } finally {
                _bookingBusy.value = false
            }
        }
    }

    fun bookOptimizedRide(
        rider: Rider,
        selectedDriver: Driver,
        destination: String,
        availableDrivers: List<Driver>
    ) {
        viewModelScope.launch {
            _bookingBusy.value = true
            _previewError.value = null
            try {
                val samePreview = previewDestination == destination
                val dest = (if (samePreview) _destinationCoord.value else null)
                    ?: RouteService.geocode(destination)
                if (dest == null) {
                    _rideState.value = RideState.Error("Enter a destination we can find on the map.")
                    return@launch
                }
                val pickup = GeoCoord(rider.riderLatitude, rider.riderLongitude)
                // Book the driver the rider picked, at the price they were shown
                val previewed = _farePreview.value
                val match = if (samePreview && previewed?.driverEmail == selectedDriver.driverEmail) {
                    previewed
                } else {
                    MatchEngine.quoteForDriver(selectedDriver, pickup, dest, destination)
                }
                if (match == null) {
                    _rideState.value = RideState.Error("No road route found to that destination.")
                    return@launch
                }
                val driver = selectedDriver
                _farePreview.value = match
                _routePoints.value = match.routePoints
                _destinationCoord.value = dest
                val request = RiderRequest(
                    riderEmail = rider.email,
                    riderPhoneNumber = rider.phoneNumber,
                    driverEmail = driver.driverEmail,
                    driverContact = driver.driverPhoneNumber,
                    riderLatitude = pickup.latitude,
                    riderLongitude = pickup.longitude,
                    destLatitude = dest.latitude,
                    destLongitude = dest.longitude,
                    riderDestination = destination,
                    estimatedFareKes = match.fare.totalKes,
                    seatShareKes = match.fare.seatShareKes,
                    distanceKm = match.tripDistanceKm,
                    etaMinutes = match.pickupEtaMin,
                    detourKm = match.detourKm,
                    seatsRequested = 1,
                    occupiedSeats = match.fare.occupiedSeats,
                    status = TripStatus.PENDING
                )
                riderRequestRide(request)
                viewMyRideRequest(rider.email)
            } catch (e: Exception) {
                _rideState.value = RideState.Error(mapErrorMessage(e.message))
            } finally {
                _bookingBusy.value = false
            }
        }
    }

    // The driver of the rider's accepted trip, refreshed as they move
    private val _trackedDriver = MutableStateFlow<Driver?>(null)
    val trackedDriver: StateFlow<Driver?> get() = _trackedDriver
    private var trackedEmail: String? = null

    fun trackDriver(driverEmail: String?) {
        trackedEmail = driverEmail
        if (driverEmail == null) {
            _trackedDriver.value = null
        } else {
            refreshTrackedDriver()
        }
    }

    private fun refreshTrackedDriver() {
        val email = trackedEmail ?: return
        viewModelScope.launch {
            try {
                _trackedDriver.value = supabaseClient.postgrest["driver_ride"]
                    .select { filter { eq("driverEmail", email) } }
                    .decodeSingleOrNull<Driver>()
            } catch (e: Exception) {
                Log.e("TrackDriver", e.message.toString())
            }
        }
    }

    private var myRequestChannel: RealtimeChannel? = null
    private var ridesChannel: RealtimeChannel? = null

    // Request status and the list of available drivers update straight away
    fun listenForUpdates(email: String) {
        if (email.isBlank()) return
        if (myRequestChannel == null) {
            myRequestChannel = viewModelScope.listenToTable(
                channelName = "rider-requests-$email",
                tableName = "riderRequest",
                column = "riderEmail",
                value = email
            ) { viewMyRideRequest(email) }
        }
        if (ridesChannel == null) {
            ridesChannel = viewModelScope.listenToTable(
                channelName = "available-rides-$email",
                tableName = "driver_ride"
            ) {
                viewAvailableRides()
                refreshTrackedDriver()
            }
        }
    }

    override fun onCleared() {
        stopListening(myRequestChannel)
        stopListening(ridesChannel)
        myRequestChannel = null
        ridesChannel = null
        super.onCleared()
    }

    private fun mapErrorMessage(message: String?): String = friendlyError(message)
}