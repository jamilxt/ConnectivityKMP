package my.connectivity.kmp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.DisposableEffect
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import my.connectivity.kmp.data.model.NetworkStatus
import java.io.IOException
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.URI
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

@Composable
actual fun rememberNetworkStatus(): State<NetworkStatus> {
    val networkStatus = remember {
        mutableStateOf<NetworkStatus>(NetworkStatus.Unavailable)
    }

    DisposableEffect(Unit) {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        var networkMonitor: NetworkMonitor? = null

        suspend fun tryAlternativeConnectivity(hasWifi: Boolean, hasEthernet: Boolean): NetworkStatus {
            return withContext(Dispatchers.IO) {
                // Try multiple connectivity tests to avoid false negatives
                val connectivityTests = listOf(
                    { InetAddress.getByName("8.8.8.8").isReachable(3000) },
                    { InetAddress.getByName("1.1.1.1").isReachable(3000) },
                    {
                        try {
                            val uri = URI.create("https://httpbin.org/status/200")
                            val connection = (uri.toURL().openConnection() as HttpURLConnection).apply {
                                connectTimeout = 4000
                                readTimeout = 4000
                                requestMethod = "HEAD"
                            }
                            val result = connection.responseCode in 200..299
                            connection.disconnect()
                            result
                        } catch (e: Exception) {
                            false
                        }
                    }
                )

                val successfulTests = connectivityTests.count { test ->
                    try {
                        test()
                    } catch (e: Exception) {
                        false
                    }
                }

                when {
                    successfulTests >= 2 -> NetworkStatus.Available // At least 2 tests passed
                    successfulTests == 1 -> NetworkStatus.LimitedConnectivity // Partial connectivity
                    else -> {
                        // All tests failed, but we have network interfaces
                        when {
                            hasWifi -> NetworkStatus.WifiConnectedNoInternet
                            hasEthernet -> NetworkStatus.ConnectedNoData
                            else -> NetworkStatus.ConnectedNoData
                        }
                    }
                }
            }
        }

        suspend fun checkConnectivity(): NetworkStatus {
            return withContext(Dispatchers.IO) {
                try {
                    // Check network interfaces first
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

                    // Try HTTP request first as it's more reliable than ping
                    try {
                        val startTime = System.currentTimeMillis()
                        val uri = URI.create("https://www.google.com/generate_204")
                        val connection = (uri.toURL().openConnection() as HttpURLConnection).apply {
                            connectTimeout = 6000
                            readTimeout = 6000
                            requestMethod = "HEAD"
                            instanceFollowRedirects = false
                            setRequestProperty("User-Agent", "ConnectivityKMP/1.0")
                        }

                        val responseCode = connection.responseCode
                        val endTime = System.currentTimeMillis()
                        val responseTime = endTime - startTime
                        connection.disconnect()

                        when {
                            responseCode in 200..204 -> {
                                return@withContext if (responseTime > 4000) NetworkStatus.Slow else NetworkStatus.Available
                            }
                            responseCode in 300..399 -> {
                                return@withContext NetworkStatus.LimitedConnectivity
                            }
                            else -> {
                                // HTTP failed, try alternative endpoints
                                return@withContext tryAlternativeConnectivity(hasWifi, hasEthernet)
                            }
                        }
                    } catch (e: IOException) {
                        // HTTP failed, try alternative connectivity tests
                        return@withContext tryAlternativeConnectivity(hasWifi, hasEthernet)
                    }
                } catch (_: Exception) {
                    return@withContext NetworkStatus.NoInternet
                }
            }
        }


        // Initial check
        scope.launch {
            networkStatus.value = checkConnectivity()
        }

        // Create reactive network monitor
        networkMonitor = NetworkMonitor {
            scope.launch {
                val newStatus = checkConnectivity()
                if (newStatus != networkStatus.value) {
                    networkStatus.value = newStatus
                }
            }
        }

        networkMonitor.start()

        onDispose {
            networkMonitor?.stop()
        }
    }

    return networkStatus
}

/**
 * Reactive network monitor that listens for network interface changes
 * and triggers callbacks when network state might have changed
 */
private class NetworkMonitor(private val onChange: () -> Unit) {
    private var executor: ScheduledExecutorService? = null
    private var monitorThread: Thread? = null
    private var isRunning = false
    private var lastInterfaceSignature = ""

    fun start() {
        if (isRunning) return
        isRunning = true

        // Use a scheduled executor for lightweight interface monitoring
        executor = Executors.newSingleThreadScheduledExecutor { r ->
            Thread(r, "NetworkMonitor").apply { isDaemon = true }
        }

        // Monitor network interface changes reactively
        executor?.scheduleWithFixedDelay({
            try {
                val currentSignature = getNetworkInterfaceSignature()
                if (currentSignature != lastInterfaceSignature) {
                    lastInterfaceSignature = currentSignature
                    onChange()
                }
            } catch (e: Exception) {
                // Ignore errors in monitoring
            }
        }, 0, 1, TimeUnit.SECONDS)

        // Also monitor system network events in a separate thread
        monitorThread = thread(start = true, isDaemon = true, name = "NetworkEventMonitor") {
            try {
                // This monitors for system-level network events
                // by checking if we can create network connections
                var lastConnectionState = false

                while (isRunning) {
                    try {
                        val canConnect = try {
                            InetAddress.getByName("1.1.1.1").isReachable(2000)
                        } catch (e: Exception) {
                            false
                        }

                        if (canConnect != lastConnectionState) {
                            lastConnectionState = canConnect
                            onChange()
                        }

                        Thread.sleep(3000) // Check every 3 seconds
                    } catch (e: InterruptedException) {
                        break
                    } catch (e: Exception) {
                        // Continue monitoring even if individual checks fail
                        Thread.sleep(5000)
                    }
                }
            } catch (e: Exception) {
                // Monitoring thread failed, but that's okay
            }
        }
    }

    fun stop() {
        isRunning = false
        executor?.shutdown()
        monitorThread?.interrupt()

        try {
            executor?.awaitTermination(1, TimeUnit.SECONDS)
        } catch (e: Exception) {
            executor?.shutdownNow()
        }
    }

    private fun getNetworkInterfaceSignature(): String {
        return try {
            NetworkInterface.getNetworkInterfaces()
                .asSequence()
                .filter { it.isUp && !it.isLoopback }
                .map { "${it.name}:${it.isUp}" }
                .sorted()
                .joinToString(",")
        } catch (e: Exception) {
            ""
        }
    }
}