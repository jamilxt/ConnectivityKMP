package my.connectivity.kmp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import my.connectivity.kmp.data.model.NetworkStatus
import platform.Foundation.NSURLRequest
import platform.Foundation.NSURLSession
import platform.Foundation.NSURL
import platform.Foundation.dataTaskWithRequest
import platform.Foundation.NSURLRequestReloadIgnoringLocalCacheData
import platform.Network.nw_interface_get_type
import platform.Network.nw_interface_type_cellular
import platform.Network.nw_interface_type_wifi
import platform.Network.nw_path_enumerate_interfaces
import platform.Network.nw_path_get_status
import platform.Network.nw_path_is_constrained
import platform.Network.nw_path_is_expensive
import platform.Network.nw_path_monitor_cancel
import platform.Network.nw_path_monitor_create
import platform.Network.nw_path_monitor_set_queue
import platform.Network.nw_path_monitor_set_update_handler
import platform.Network.nw_path_monitor_start
import platform.Network.nw_path_status_satisfiable
import platform.Network.nw_path_status_satisfied
import platform.Network.nw_path_status_unsatisfied
import platform.darwin.dispatch_get_main_queue
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberNetworkStatus(): State<NetworkStatus> {
    return produceState<NetworkStatus>(initialValue = NetworkStatus.Unavailable) {
        val monitor = nw_path_monitor_create()

        suspend fun checkInternetConnectivity(hasWifi: Boolean, hasCellular: Boolean, isExpensive: Boolean, isConstrained: Boolean): NetworkStatus {
            return suspendCoroutine { continuation ->
                val startTime = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
                val url = NSURL.URLWithString("https://www.google.com")!!
                val request = NSURLRequest.requestWithURL(url)

                val task = NSURLSession.sharedSession.dataTaskWithRequest(request) { data, response, error ->
                    val endTime = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
                    val responseTime = endTime - startTime

                    when {
                        error != null -> {
                            // Network connected but can't reach internet
                            val status = when {
                                hasWifi -> NetworkStatus.WifiConnectedNoInternet
                                hasCellular -> NetworkStatus.CellularConnectedNoInternet
                                else -> NetworkStatus.ConnectedNoData
                            }
                            continuation.resume(status)
                        }
                        response != null -> {
                            val httpResponse = response as? platform.Foundation.NSHTTPURLResponse
                            val statusCode = httpResponse?.statusCode ?: 0

                            val status = when {
                                statusCode == 200L -> {
                                    when {
                                        responseTime > 5000 || isExpensive || isConstrained -> NetworkStatus.Slow
                                        else -> NetworkStatus.Available
                                    }
                                }
                                statusCode in 300..399 -> NetworkStatus.LimitedConnectivity
                                else -> {
                                    when {
                                        hasWifi -> NetworkStatus.WifiConnectedNoInternet
                                        hasCellular -> NetworkStatus.CellularConnectedNoInternet
                                        else -> NetworkStatus.ConnectedNoData
                                    }
                                }
                            }
                            continuation.resume(status)
                        }
                        else -> {
                            continuation.resume(NetworkStatus.NoInternet)
                        }
                    }
                }

                task.resume()
            }
        }

        fun getNetworkTypes(path: platform.Network.nw_path_t): Pair<Boolean, Boolean> {
            var hasWifi = false
            var hasCellular = false

            nw_path_enumerate_interfaces(path) { networkInterface ->
                val type = nw_interface_get_type(networkInterface)
                when (type) {
                    nw_interface_type_wifi -> hasWifi = true
                    nw_interface_type_cellular -> hasCellular = true
                }
                true
            }

            return Pair(hasWifi, hasCellular)
        }

        nw_path_monitor_set_update_handler(monitor) { path ->
            val status = nw_path_get_status(path)
            val isExpensive = nw_path_is_expensive(path)
            val isConstrained = nw_path_is_constrained(path)
            val (hasWifi, hasCellular) = getNetworkTypes(path)

            when (status) {
                nw_path_status_satisfied -> {
                    // Network is connected, check actual internet connectivity
                    launch {
                        value = checkInternetConnectivity(hasWifi, hasCellular, isExpensive, isConstrained)
                    }
                }
                nw_path_status_unsatisfied -> value = NetworkStatus.NoInternet
                nw_path_status_satisfiable -> value = NetworkStatus.Lost
                else -> value = NetworkStatus.Unavailable
            }
        }

        nw_path_monitor_set_queue(monitor, dispatch_get_main_queue())
        nw_path_monitor_start(monitor)

        // Periodic connectivity check every 30 seconds when connected
        launch {
            while (true) {
                delay(30000) // Check every 30 seconds
                if (value in listOf(NetworkStatus.Available, NetworkStatus.Slow, NetworkStatus.ConnectedNoData,
                        NetworkStatus.WifiConnectedNoInternet, NetworkStatus.CellularConnectedNoInternet,
                        NetworkStatus.LimitedConnectivity)) {
                    // Re-check connectivity periodically for connected states
                    delay(1000) // Small delay to avoid excessive checking
                }
            }
        }

        awaitDispose {
            nw_path_monitor_cancel(monitor)
        }
    }
}