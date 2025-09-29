package my.connectivity.kmp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.DisposableEffect
import kotlinx.browser.window
import my.connectivity.kmp.data.model.NetworkStatus
import org.w3c.dom.events.Event

@Composable
actual fun rememberNetworkStatus(): State<NetworkStatus> {
    val networkStatus = remember {
        mutableStateOf(
            if (window.navigator.onLine) NetworkStatus.Available else NetworkStatus.NoInternet
        )
    }

    DisposableEffect(Unit) {
        val onlineListener: (Event) -> Unit = {
            networkStatus.value = NetworkStatus.Available
        }

        val offlineListener: (Event) -> Unit = {
            networkStatus.value = NetworkStatus.NoInternet
        }

        // Add event listeners
        window.addEventListener("online", onlineListener)
        window.addEventListener("offline", offlineListener)

        onDispose {
            window.removeEventListener("online", onlineListener)
            window.removeEventListener("offline", offlineListener)
        }
    }

    return networkStatus
}