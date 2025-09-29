package sample.app

import my.connectivity.kmp.data.model.NetworkStatus

/**
 * Utility class to help test different network scenarios
 */
object NetworkTestUtils {

    /**
     * Get a detailed description of the network status for testing purposes
     */
    fun getTestDescription(status: NetworkStatus): String {
        return when (status) {
            NetworkStatus.Available -> "✅ PASS: Full internet connectivity"
            NetworkStatus.Slow -> "⚠️ DETECTED: Slow network (>5s response time)"
            NetworkStatus.WifiConnectedNoInternet -> "🔍 DETECTED: WiFi connected but no internet access"
            NetworkStatus.CellularConnectedNoInternet -> "🔍 DETECTED: Cellular connected but no internet access"
            NetworkStatus.ConnectedNoData -> "🔍 DETECTED: Network interface active but no data plan"
            NetworkStatus.LimitedConnectivity -> "🔍 DETECTED: Captive portal or limited connectivity"
            NetworkStatus.NoInternet -> "❌ DETECTED: No internet connection"
            NetworkStatus.Lost -> "⚡ DETECTED: Connection lost"
            NetworkStatus.Losing -> "⚡ DETECTED: Connection becoming unstable"
            NetworkStatus.Unavailable -> "❌ DETECTED: No network interface available"
        }
    }

    /**
     * Get testing recommendations for each status
     */
    fun getTestingRecommendation(status: NetworkStatus): String {
        return when (status) {
            NetworkStatus.Available -> "Try: Turn off WiFi/cellular to test disconnection"
            NetworkStatus.Slow -> "Try: Use network throttling tools or poor signal area"
            NetworkStatus.WifiConnectedNoInternet -> "Try: Connect to WiFi without internet or block internet access"
            NetworkStatus.CellularConnectedNoInternet -> "Try: Turn off WiFi and use cellular without data plan"
            NetworkStatus.ConnectedNoData -> "Try: Connect to network with expired data plan"
            NetworkStatus.LimitedConnectivity -> "Try: Connect to hotel/cafe WiFi requiring login"
            NetworkStatus.NoInternet -> "Try: Turn on airplane mode or disable all connections"
            NetworkStatus.Lost -> "Try: Suddenly disconnect while connected"
            NetworkStatus.Losing -> "Try: Move to area with poor signal"
            NetworkStatus.Unavailable -> "Try: Disable all network interfaces"
        }
    }

    /**
     * Check if the status indicates internet is actually available
     */
    fun hasInternetAccess(status: NetworkStatus): Boolean {
        return when (status) {
            NetworkStatus.Available -> true
            NetworkStatus.Slow -> true // Slow but working
            else -> false
        }
    }

    /**
     * Check if the status indicates network interface is connected
     */
    fun hasNetworkInterface(status: NetworkStatus): Boolean {
        return when (status) {
            NetworkStatus.Unavailable, NetworkStatus.NoInternet -> false
            else -> true
        }
    }
}
