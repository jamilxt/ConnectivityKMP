package my.connectivity.kmp.data.model

sealed class NetworkStatus {
    object Available : NetworkStatus()
    object NoInternet : NetworkStatus()
    object Lost : NetworkStatus()
    object Unavailable : NetworkStatus()
    object Slow : NetworkStatus()
    object Losing: NetworkStatus()

    // New states for enhanced connectivity detection
    object ConnectedNoData : NetworkStatus() // Connected but no active data plan
    object WifiConnectedNoInternet : NetworkStatus() // WiFi connected but no internet access
    object CellularConnectedNoInternet : NetworkStatus() // Cellular connected but no internet access
    object LimitedConnectivity : NetworkStatus() // Limited connectivity (captive portal, etc.)
}
