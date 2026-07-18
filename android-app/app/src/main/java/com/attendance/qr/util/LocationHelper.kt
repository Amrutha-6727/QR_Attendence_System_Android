package com.attendance.qr.util

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

data class GeoPoint(val latitude: Double, val longitude: Double)

object LocationHelper {
    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): GeoPoint {
        val client = LocationServices.getFusedLocationProviderClient(context)
        val cancellation = CancellationTokenSource()
        
        return try {
            val location = client.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellation.token,
            ).await() ?: throw IllegalStateException("Could not get GPS location. Enable location services.")

            GeoPoint(location.latitude, location.longitude)
        } finally {
            cancellation.cancel()
        }
    }
}
