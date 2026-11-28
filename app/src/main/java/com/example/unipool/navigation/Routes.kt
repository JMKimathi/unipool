package com.example.unipool.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login_screen"
    const val SIGN_UP = "sign_up_screen"

    const val ROLE_SELECTION_PATTERN = "role_selection/{email}"
    const val ROLE_SELECTION = "role_selection"
    const val OTP_ALIAS_PATTERN = "otp_screen/{email}"

    const val DRIVER_ADD_RIDE = "driver_add_ride"
    const val DRIVER_HOME = "driver_home_screen"
    const val DRIVER_UPDATE = "update_driver"

    const val CUSTOMER_CREATE_PROFILE = "customer_create_profile"
    const val CUSTOMER_HOME = "customer_home_screen"
    const val CUSTOMER_UPDATE = "update_customer"

    const val PROFILE_PATTERN = "profile_screen/{email}"
    const val PROFILE = "profile_screen"
    const val DRIVER_RATING_PATTERN = "driver_rating_screen/{driverEmail}"
    const val DRIVER_RATING = "driver_rating_screen"

    const val TRIP_HISTORY_PATTERN = "trip_history/{email}/{role}"

    fun tripHistory(email: String, asDriver: Boolean) =
        "trip_history/$email/${if (asDriver) "driver" else "rider"}"
    fun roleSelection(email: String) = "$ROLE_SELECTION/$email"
    fun otpAlias(email: String) = "otp_screen/$email"
    fun profile(email: String) = "$PROFILE/$email"
    fun driverRating(driverEmail: String) = "$DRIVER_RATING/$driverEmail"
}
