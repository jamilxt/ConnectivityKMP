package sample.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import my.connectivity.kmp.data.model.NetworkStatus
import my.connectivity.kmp.rememberNetworkStatus

@Composable
fun App() {
    // get the Network Status
    val networkStatus by rememberNetworkStatus()

    val (statusText, statusColor, description) = when (networkStatus) {
        NetworkStatus.Available -> Triple(
            "🟢 Connected",
            Color(0xFF4CAF50),
            "Internet connection is working properly"
        )
        NetworkStatus.Slow -> Triple(
            "🟡 Slow Connection",
            Color(0xFFFF9800),
            "Connected but experiencing slow speeds"
        )
        NetworkStatus.WifiConnectedNoInternet -> Triple(
            "🔶 WiFi Connected - No Internet",
            Color(0xFFFF5722),
            "Connected to WiFi but no internet access"
        )
        NetworkStatus.CellularConnectedNoInternet -> Triple(
            "📶 Cellular Connected - No Internet",
            Color(0xFFFF5722),
            "Connected to cellular network but no internet access"
        )
        NetworkStatus.ConnectedNoData -> Triple(
            "⚠️ Connected - No Data Plan",
            Color(0xFFE91E63),
            "Network connected but no active data plan"
        )
        NetworkStatus.LimitedConnectivity -> Triple(
            "🔒 Limited Connectivity",
            Color(0xFF9C27B0),
            "Connected but may require sign-in (captive portal)"
        )
        NetworkStatus.NoInternet -> Triple(
            "🔴 No Internet",
            Color(0xFFF44336),
            "No internet connection available"
        )
        NetworkStatus.Lost -> Triple(
            "📡 Connection Lost",
            Color(0xFF795548),
            "Network connection was lost"
        )
        NetworkStatus.Losing -> Triple(
            "⚡ Connection Unstable",
            Color(0xFFFF6F00),
            "Network connection is becoming unstable"
        )
        NetworkStatus.Unavailable -> Triple(
            "❌ Network Unavailable",
            Color(0xFF424242),
            "No network interface available"
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .background(
                    statusColor.copy(alpha = 0.1f),
                    RoundedCornerShape(16.dp)
                )
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BasicText(
                text = statusText,
                style = TextStyle(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            )

            BasicText(
                text = description,
                style = TextStyle(
                    fontSize = 16.sp,
                    color = Color.White
                )
            )

            BasicText(
                text = "Status: ${networkStatus::class.simpleName}",
                style = TextStyle(
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            )
        }
    }
}