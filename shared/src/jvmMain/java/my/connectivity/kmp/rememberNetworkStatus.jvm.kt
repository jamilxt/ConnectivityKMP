package my.connectivity.kmp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import my.connectivity.kmp.data.model.NetworkStatus
import java.io.IOException
import java.net.HttpURLConnection
import java.net.NetworkInterface
import java.net.URI

@Composable
actual fun rememberNetworkStatus(): State<NetworkStatus> {
    return produceState<NetworkStatus>(initialValue = NetworkStatus.Unavailable) {

        suspend fun checkInternetConnectivity(): NetworkStatus {
            return withContext(Dispatchers.IO) {
                try {
                    // Check if any network interface is available
                    val networkInterfaces = NetworkInterface.getNetworkInterfaces()
                    var hasActiveInterface = false
                    var hasWifi = false
                    var hasEthernet = false

                    while (networkInterfaces.hasMoreElements()) {
                        val ni = networkInterfaces.nextElement()
                        if (ni.isUp && !ni.isLoopback) {
                            hasActiveInterface = true
                            when {
                                ni.name.contains("wlan", ignoreCase = true) ||
                                        ni.name.contains("wifi", ignoreCase = true) -> hasWifi = true
                                ni.name.contains("eth", ignoreCase = true) ||
                                        ni.name.contains("en", ignoreCase = true) -> hasEthernet = true
                            }
                        }
                    }

                    if (!hasActiveInterface) {
                        return@withContext NetworkStatus.Unavailable
                    }

                    // Test actual internet connectivity
                    val startTime = System.currentTimeMillis()
                    val uri = URI.create("https://www.google.com/generate_204")
                    val connection = (uri.toURL().openConnection() as HttpURLConnection).apply {
                        connectTimeout = 10000
                        readTimeout = 10000
                        requestMethod = "HEAD"
                        instanceFollowRedirects = false
                    }

                    val responseCode = connection.responseCode
                    val endTime = System.currentTimeMillis()
                    val responseTime = endTime - startTime
                    connection.disconnect()

                    when {
                        responseCode in 200..204 -> {
                            // Check if connection is slow (more than 5 seconds)
                            if (responseTime > 5000) NetworkStatus.Slow else NetworkStatus.Available
                        }
                        responseCode in 300..399 -> NetworkStatus.LimitedConnectivity
                        else -> {
                            // Connected to network but no internet access
                            when {
                                hasWifi -> NetworkStatus.WifiConnectedNoInternet
                                hasEthernet -> NetworkStatus.ConnectedNoData
                                else -> NetworkStatus.ConnectedNoData
                            }
                        }
                    }
                } catch (_: IOException) {
                    // Check if we have network interface but can't reach internet
                    try {
                        val networkInterfaces = NetworkInterface.getNetworkInterfaces()
                        var hasActiveInterface = false
                        var hasWifi = false

                        while (networkInterfaces.hasMoreElements()) {
                            val ni = networkInterfaces.nextElement()
                            if (ni.isUp && !ni.isLoopback) {
                                hasActiveInterface = true
                                if (ni.name.contains("wlan", ignoreCase = true) ||
                                    ni.name.contains("wifi", ignoreCase = true)) {
                                    hasWifi = true
                                }
                            }
                        }

                        if (hasActiveInterface) {
                            if (hasWifi) NetworkStatus.WifiConnectedNoInternet else NetworkStatus.ConnectedNoData
                        } else {
                            NetworkStatus.NoInternet
                        }
                    } catch (_: Exception) {
                        NetworkStatus.NoInternet
                    }
                } catch (_: Exception) {
                    NetworkStatus.NoInternet
                }
            }
        }

        // Initial connectivity check
        launch {
            value = checkInternetConnectivity()
        }

        // Periodic connectivity check every 30 seconds
        launch {
            while (true) {
                delay(30000) // Check every 30 seconds
                value = checkInternetConnectivity()
            }
        }

        // More frequent checks when in problematic states
        launch {
            while (true) {
                delay(10000) // Check every 10 seconds for these states
                if (value in listOf(NetworkStatus.ConnectedNoData, NetworkStatus.WifiConnectedNoInternet,
                        NetworkStatus.CellularConnectedNoInternet, NetworkStatus.LimitedConnectivity,
                        NetworkStatus.NoInternet, NetworkStatus.Lost)) {
                    value = checkInternetConnectivity()
                }
            }
        }
    }
}