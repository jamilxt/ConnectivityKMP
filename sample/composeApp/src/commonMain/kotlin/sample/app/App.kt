package sample.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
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
import sample.app.components.ThemeSwitcher
import sample.app.theme.AppTheme
import sample.app.theme.ThemeState
import sample.app.theme.rememberThemeState
import sample.app.ui.systemInsetsPadding

@Composable
fun App() {
    val themeState = rememberThemeState()

    AppTheme(themeState = themeState) {
        AppContent(themeState = themeState)
    }
}

@Composable
private fun AppContent(themeState: ThemeState) {
    // get the Network Status
    val networkStatus by rememberNetworkStatus()

    // Add connectivity tester for logging
    ConnectivityTester()

    val (statusText, statusColor, description) = when (networkStatus) {
        NetworkStatus.Available -> Triple(
            "🟢 Connected",
            AppTheme.colors.success,
            "Internet connection is working properly"
        )
        NetworkStatus.Slow -> Triple(
            "🟡 Slow Connection",
            AppTheme.colors.warning,
            "Connected but experiencing slow speeds"
        )
        NetworkStatus.WifiConnectedNoInternet -> Triple(
            "🔶 WiFi Connected - No Internet",
            AppTheme.colors.error,
            "Connected to WiFi but no internet access"
        )
        NetworkStatus.CellularConnectedNoInternet -> Triple(
            "📶 Cellular Connected - No Internet",
            AppTheme.colors.error,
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
            AppTheme.colors.error,
            "No internet connection available"
        )
        NetworkStatus.Lost -> Triple(
            "📡 Connection Lost",
            Color(0xFF795548),
            "Network connection was lost"
        )
        NetworkStatus.Losing -> Triple(
            "⚡ Connection Unstable",
            AppTheme.colors.warning,
            "Network connection is becoming unstable"
        )
        NetworkStatus.Unavailable -> Triple(
            "❌ Network Unavailable",
            AppTheme.colors.secondary,
            "No network interface available"
        )
    }

    // Edge-to-edge container that fills the entire screen
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemInsetsPadding() // Apply system insets padding
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Theme Switcher Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicText(
                    text = "ConnectivityKMP",
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.colors.onBackground
                    )
                )

                ThemeSwitcher(themeState = themeState)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Status Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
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
                        color = AppTheme.colors.onSurface
                    )
                )

                BasicText(
                    text = "Status: ${networkStatus::class.simpleName}",
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = AppTheme.colors.onSurfaceVariant
                    )
                )
            }

            // Test Information Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        AppTheme.colors.surface,
                        RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BasicText(
                    text = "🧪 Testing Information",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.colors.onSurface
                    )
                )

                BasicText(
                    text = NetworkTestUtils.getTestDescription(networkStatus),
                    style = TextStyle(
                        fontSize = 14.sp,
                        color = AppTheme.colors.onSurface
                    )
                )

                BasicText(
                    text = "💡 ${NetworkTestUtils.getTestingRecommendation(networkStatus)}",
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = AppTheme.colors.onSurfaceVariant
                    )
                )
            }

            // Connection Details Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        AppTheme.colors.surfaceVariant,
                        RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BasicText(
                    text = "📊 Connection Details",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.colors.onSurface
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BasicText(
                        text = "Internet Access:",
                        style = TextStyle(fontSize = 14.sp, color = AppTheme.colors.onSurfaceVariant)
                    )
                    BasicText(
                        text = if (NetworkTestUtils.hasInternetAccess(networkStatus)) "✅ Yes" else "❌ No",
                        style = TextStyle(
                            fontSize = 14.sp,
                            color = if (NetworkTestUtils.hasInternetAccess(networkStatus))
                                AppTheme.colors.success else AppTheme.colors.error
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BasicText(
                        text = "Network Interface:",
                        style = TextStyle(fontSize = 14.sp, color = AppTheme.colors.onSurfaceVariant)
                    )
                    BasicText(
                        text = if (NetworkTestUtils.hasNetworkInterface(networkStatus)) "✅ Active" else "❌ Inactive",
                        style = TextStyle(
                            fontSize = 14.sp,
                            color = if (NetworkTestUtils.hasNetworkInterface(networkStatus))
                                AppTheme.colors.success else AppTheme.colors.error
                        )
                    )
                }
            }
        }
    }
}