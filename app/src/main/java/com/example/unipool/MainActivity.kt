package com.example.unipool

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.unipool.ui.theme.UnipoolTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.unipool.auth.LoginScreen
import com.example.unipool.auth.RoleSelectionScreen
import com.example.unipool.auth.SignUpScreen
import com.example.unipool.driver.screens.DriverAddRide
import com.example.unipool.driver.screens.DriverHomeScreen
import com.example.unipool.driver.screens.DriverUpdateRide
import com.example.unipool.history.TripHistoryScreen
import com.example.unipool.navigation.Routes
import com.example.unipool.profile.Profile
import com.example.unipool.ratings.RateRideScreen
import com.example.unipool.rider.screens.RiderCreateProfile
import com.example.unipool.rider.screens.RiderHomeScreen
import com.example.unipool.rider.screens.UpdateRide
import com.example.unipool.splash.SplashScreen

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Follows the phone's light/dark setting; brand colours instead of wallpaper colours
            UnipoolTheme(dynamicColor = false) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = Routes.SPLASH) {
                composable(Routes.SIGN_UP) {
                    SignUpScreen(navController)
                }
                composable(Routes.OTP_ALIAS_PATTERN) { backStackEntry ->
                    val email = backStackEntry.arguments?.getString("email") ?: ""
                    RoleSelectionScreen(navController, email)
                }
                composable(Routes.ROLE_SELECTION_PATTERN) { backStackEntry ->
                    val email = backStackEntry.arguments?.getString("email") ?: ""
                    RoleSelectionScreen(navController, email)
                }
                composable(Routes.LOGIN) {
                    LoginScreen(navController)
                }
                composable(Routes.DRIVER_ADD_RIDE) {
                    DriverAddRide(navController)
                }
                composable(Routes.CUSTOMER_CREATE_PROFILE) {
                    RiderCreateProfile(navController)
                }
                composable(Routes.CUSTOMER_HOME) {
                    RiderHomeScreen(navController)
                }
                composable(Routes.SPLASH) {
                    SplashScreen(navController)
                }
                composable(Routes.DRIVER_HOME) {
                    DriverHomeScreen(navController)
                }
                composable(Routes.PROFILE_PATTERN) { backStackEntry ->
                    val email = backStackEntry.arguments?.getString("email") ?: ""
                    Profile(navController, email)
                }
                composable(Routes.DRIVER_RATING_PATTERN) { backStackEntry ->
                    val driverEmail = backStackEntry.arguments?.getString("driverEmail") ?: ""
                    RateRideScreen(navController, driverEmail)
                }
                composable(Routes.DRIVER_UPDATE) {
                    DriverUpdateRide(navController)
                }
                composable(Routes.CUSTOMER_UPDATE){
                    UpdateRide(navController)
                }
                composable(Routes.TRIP_HISTORY_PATTERN) { backStackEntry ->
                    val email = backStackEntry.arguments?.getString("email") ?: ""
                    val asDriver = backStackEntry.arguments?.getString("role") == "driver"
                    TripHistoryScreen(navController, email, asDriver)
                }
            }
            }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    UnipoolTheme {
        Greeting("Android")
    }
}