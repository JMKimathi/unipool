package com.example.unipool

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.unipool.ui.theme.UnipoolTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.unipool.auth.LoginScreen
import com.example.unipool.auth.OtpScreen
import com.example.unipool.auth.SignUpScreen
import com.example.unipool.driver.screens.DriverAddRide
import com.example.unipool.driver.screens.DriverHomeScreen
import com.example.unipool.profile.Profile
import com.example.unipool.ratings.RateRideScreen
import com.example.unipool.rider.screens.RiderCreateProfile
import com.example.unipool.rider.screens.RiderHomeScreen
import com.example.unipool.splash.SplashScreen

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = "splash") {
                composable("sign_up_screen") {
                    SignUpScreen(navController)
                }
                composable("otp_screen/{email}") { backStackEntry ->
                    val email = backStackEntry.arguments?.getString("email") ?: ""
                    OtpScreen(navController, email)
                }
                composable("login_screen") {
                    LoginScreen(navController)
                }
                composable("driver_add_ride") {
                    DriverAddRide(navController)
                }
                composable("rider_create_profile") {
                    RiderCreateProfile(navController)
                }
                composable("rider_home_screen") {
                    RiderHomeScreen(navController)
                }
                composable("splash") {
                    SplashScreen(navController)
                }
                composable("driver_home_screen") {
                    DriverHomeScreen(navController)
                }
                composable("profile_screen/{email}") { backStackEntry ->
                    val email = backStackEntry.arguments?.getString("email") ?: ""
                    Profile(navController, email)
                }
                composable("driver_rating_screen/{driverEmail}") { backStackEntry ->
                    val driverEmail = backStackEntry.arguments?.getString("driverEmail") ?: ""
                    RateRideScreen(navController, driverEmail)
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