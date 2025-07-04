package com.example.unipool.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.lifecycle.LifecycleOwner

class PermissionHandler(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner
) {
    private lateinit var launcher: ActivityResultLauncher<Array<String>>

    fun initialize(onPermissionsResult: (Boolean) -> Unit) {
        launcher = (context as ComponentActivity).activityResultRegistry.register(
            "locationPermission",
            ActivityResultContracts.RequestMultiplePermissions()
        ) { result ->
            val allGranted = result.values.all { it }
            onPermissionsResult(allGranted)
        }

        context.lifecycle.addObserver(object :
            androidx.lifecycle.DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
                launcher.unregister()
            }
        })
    }

    fun checkAndRequestLocationPermissions() {
        val permissions = buildList {
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            }
        }.toTypedArray()

        if (!hasPermissions(context, permissions)) {
            launcher.launch(permissions)
        }
    }

    private fun hasPermissions(context: Context, permissions: Array<String>): Boolean {
        return permissions.all {
            ActivityCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun hasLocationPermission(): Boolean {
        return hasPermissions(
            context,
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }
}