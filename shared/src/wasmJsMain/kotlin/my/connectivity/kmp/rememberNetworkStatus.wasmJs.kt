package my.connectivity.kmp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import kotlinx.browser.window
import kotlinx.coroutines.delay
import kotlinx.coroutines.await
import kotlinx.coroutines.launch
import my.connectivity.kmp.data.model.NetworkStatus
import org.w3c.dom.events.Event
import org.w3c.fetch.RequestInit
import org.w3c.fetch.Response

@Composable
actual fun rememberNetworkStatus(): State<NetworkStatus> {
    return produceState<NetworkStatus>(initialValue = NetworkStatus.Unavailable) {

        suspend fun checkInternetConnectivity(): NetworkStatus {
            return try {
                val startTime = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
                val requestInit = RequestInit(
                    method = "HEAD",
                    cache = org.w3c.fetch.RequestCache.NO_CACHE,
                    mode = org.w3c.fetch.RequestMode.NO_CORS
                )

                val response: Response = window.fetch("https://www.google.com/generate_204", requestInit).await()
                val endTime = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
                val responseTime = endTime - startTime

                when {
                    response.status.toInt() in 200..299 -> {
                        // Check if connection is slow (more than 5 seconds)
                        if (responseTime > 5000) NetworkStatus.Slow else NetworkStatus.Available
                    }
                    response.status.toInt() in 300..399 -> NetworkStatus.LimitedConnectivity
                    else -> NetworkStatus.ConnectedNoData
                }
            } catch (_: Exception) {
                // Check if we're online but can't reach internet
                if (window.navigator.onLine) {
                    NetworkStatus.ConnectedNoData
                } else {
                    NetworkStatus.NoInternet
                }
            }
        }

        // Initial connectivity check
        launch {
            value = checkInternetConnectivity()
        }

        val onlineListener: (Event) -> Unit = {
            launch {
                value = checkInternetConnectivity()
            }
        }

        val offlineListener: (Event) -> Unit = {
            value = NetworkStatus.NoInternet
        }

        window.addEventListener("online", onlineListener)
        window.addEventListener("offline", offlineListener)

        // Periodic connectivity verification every 30 seconds
        launch {
            while (true) {
                delay(30000) // Check every 30 seconds
                if (value in listOf(NetworkStatus.Available, NetworkStatus.Slow, NetworkStatus.ConnectedNoData,
                        NetworkStatus.LimitedConnectivity)) {
                    value = checkInternetConnectivity()
                }
            }
        }

        awaitDispose {
            window.removeEventListener("online", onlineListener)
            window.removeEventListener("offline", offlineListener)
        }
    }
}