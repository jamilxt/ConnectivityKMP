package my.connectivity.kmp

import android.annotation.SuppressLint
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import my.connectivity.kmp.data.model.NetworkStatus
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

@RequiresApi(Build.VERSION_CODES.N)
@SuppressLint("MissingPermission")
@Composable
actual fun rememberNetworkStatus(): State<NetworkStatus> {
    val context = LocalContext.current

    return produceState<NetworkStatus>(NetworkStatus.Unavailable) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        fun checkInternetConnectivity(networkCapabilities: NetworkCapabilities): NetworkStatus {
            return try {
                val startTime = System.currentTimeMillis()
                val connection = URL("https://www.google.com").openConnection() as HttpURLConnection
                connection.requestMethod = "HEAD"
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                connection.instanceFollowRedirects = false

                val responseCode = connection.responseCode
                val endTime = System.currentTimeMillis()
                val responseTime = endTime - startTime

                connection.disconnect()

                when {
                    responseCode == 200 -> {
                        // Check if connection is slow (more than 5 seconds for a simple HEAD request)
                        if (responseTime > 5000) NetworkStatus.Slow else NetworkStatus.Available
                    }
                    responseCode in 300..399 -> NetworkStatus.LimitedConnectivity // Redirect, possibly captive portal
                    else -> {
                        // Connected to network but no internet access
                        when {
                            networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ->
                                NetworkStatus.WifiConnectedNoInternet
                            networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ->
                                NetworkStatus.CellularConnectedNoInternet
                            else -> NetworkStatus.ConnectedNoData
                        }
                    }
                }
            } catch (_: IOException) {
                // Network is connected but can't reach internet
                when {
                    networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ->
                        NetworkStatus.WifiConnectedNoInternet
                    networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ->
                        NetworkStatus.CellularConnectedNoInternet
                    else -> NetworkStatus.ConnectedNoData
                }
            } catch (_: Exception) {
                NetworkStatus.NoInternet
            }
        }

        val callBack = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                // Don't immediately set to NoInternet, wait for capabilities check
                val capabilities = cm.getNetworkCapabilities(network)
                if (capabilities != null) {
                    value = checkInternetConnectivity(capabilities)
                } else {
                    value = NetworkStatus.NoInternet
                }
            }

            override fun onLost(network: Network) {
                value = NetworkStatus.Lost
            }

            override fun onUnavailable() {
                value = NetworkStatus.Unavailable
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                val hasInternet = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                val validated = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)

                when {
                    !hasInternet -> value = NetworkStatus.Unavailable
                    hasInternet && validated -> {
                        // Even if validated, do a real connectivity check
                        value = checkInternetConnectivity(networkCapabilities)
                    }
                    hasInternet -> {
                        // Connected to network but not validated by system
                        value = checkInternetConnectivity(networkCapabilities)
                    }
                    else -> value = NetworkStatus.NoInternet
                }
            }

            override fun onLosing(network: Network, maxMsToLive: Int) {
                value = NetworkStatus.Losing
            }
        }

        cm.registerDefaultNetworkCallback(callBack)

        // Periodic connectivity check every 30 seconds when connected
        launch {
            while (true) {
                delay(30000) // Check every 30 seconds
                if (value in listOf(NetworkStatus.Available, NetworkStatus.Slow, NetworkStatus.ConnectedNoData,
                        NetworkStatus.WifiConnectedNoInternet, NetworkStatus.CellularConnectedNoInternet,
                        NetworkStatus.LimitedConnectivity)) {
                    val network = cm.activeNetwork
                    val capabilities = network?.let { cm.getNetworkCapabilities(it) }
                    if (capabilities != null) {
                        value = checkInternetConnectivity(capabilities)
                    }
                }
            }
        }

        awaitDispose {
            cm.unregisterNetworkCallback(callBack)
        }
    }
}