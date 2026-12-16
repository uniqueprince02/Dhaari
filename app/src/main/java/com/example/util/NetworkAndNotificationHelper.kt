package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object NetworkMonitor {
    fun isCurrentlyOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun observeOnline(context: Context): Flow<Boolean> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        trySend(isCurrentlyOnline(context))

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(true)
            }

            override fun onLost(network: Network) {
                trySend(isCurrentlyOnline(context))
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                trySend(networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET))
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        cm.registerNetworkCallback(request, callback)
        awaitClose { cm.unregisterNetworkCallback(callback) }
    }
}

object ReminderNotifier {
    private const val CHANNEL_ID = "dhaari_planner_reminders"

    fun showGoalReminderSetNotification(context: Context, goalTitle: String, dueDate: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Dhaari Study & Application Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            nm.createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Dhaari Reminder Active")
            .setContentText("$goalTitle (Due: ${dueDate.ifBlank { "Soon" }})")
            .setAutoCancel(true)
            .build()
        nm.notify(goalTitle.hashCode(), notification)
    }
}

object LocationHelper {
    val cityCoordinates: Map<String, Pair<Double, Double>> = mapOf(
        "Bengaluru" to (12.9716 to 77.5946),
        "Bangalore" to (12.9716 to 77.5946),
        "Mysuru" to (12.2958 to 76.6394),
        "Mysore" to (12.2958 to 76.6394),
        "Mangaluru" to (12.9141 to 74.8560),
        "Mangalore" to (12.9141 to 74.8560),
        "Hubballi" to (15.3647 to 75.1240),
        "Dharwad" to (15.4589 to 75.0078),
        "Belagavi" to (15.8497 to 74.4977),
        "Kalaburagi" to (17.3297 to 76.8343),
        "Gulbarga" to (17.3297 to 76.8343),
        "Tumakuru" to (13.3379 to 77.1173),
        "Shivamogga" to (13.9299 to 75.5681),
        "Davangere" to (14.4644 to 75.9218),
        "Udupi" to (13.3409 to 74.7421),
        "Manipal" to (13.3525 to 74.7928),
        "Ballari" to (15.1394 to 76.9214),
        "Vijayapura" to (16.8302 to 75.7100),
        "Hassan" to (13.0033 to 76.1004),
        "Bidar" to (17.9104 to 77.5199),
        "Raichur" to (16.2076 to 77.3463),
        "Kolar" to (13.1367 to 78.1291),
        "Chikkamagaluru" to (13.3161 to 75.7720),
        "Kodagu" to (12.4244 to 75.7382),
        "Madikeri" to (12.4244 to 75.7382),
        "Sirsi" to (14.6195 to 74.8354),
        "Karwar" to (14.8136 to 74.1297),
        "Mandya" to (12.5218 to 76.8951),
        "Chitradurga" to (14.2251 to 76.3980),
        "Mumbai" to (19.0760 to 72.8777),
        "Pune" to (18.5204 to 73.8567),
        "Chennai" to (13.0827 to 80.2707),
        "Hyderabad" to (17.3850 to 78.4867),
        "New Delhi" to (28.6139 to 77.2090),
        "Delhi" to (28.6139 to 77.2090)
    )

    fun coordinatesForCity(city: String): Pair<Double, Double> {
        val clean = city.trim()
        if (clean.isEmpty()) return 12.9716 to 77.5946
        return cityCoordinates.entries
            .firstOrNull { (k, _) -> k.equals(clean, ignoreCase = true) || clean.contains(k, ignoreCase = true) }
            ?.value ?: (12.9716 to 77.5946)
    }

    fun hasLocationPermission(context: Context): Boolean {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return hasFine || hasCoarse
    }

    @Suppress("MissingPermission")
    suspend fun getLastKnownLatLng(context: Context): Pair<Double, Double>? {
        if (!hasLocationPermission(context)) return null

        try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val lastLoc = client.lastLocation.await()
            if (lastLoc != null) return lastLoc.latitude to lastLoc.longitude

            val cts = CancellationTokenSource()
            val freshLoc = withTimeoutOrNull(4500L) {
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token).await()
            }
            if (freshLoc != null) return freshLoc.latitude to freshLoc.longitude
        } catch (_: Exception) {
            // Fall through to LocationManager fallback
        }

        return try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
            val gps = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            val net = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            val best = gps ?: net
            best?.let { it.latitude to it.longitude }
        } catch (_: Exception) {
            null
        }
    }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 2 * r * atan2(sqrt(a), sqrt(1 - a))
    }
}

fun openExternalUrl(context: Context, url: String) {
    val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
    }
}

fun dialPhone(context: Context, phone: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${phone.trim()}")))
    }
}
