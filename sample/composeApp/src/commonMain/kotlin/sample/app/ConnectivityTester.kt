package sample.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import kotlinx.coroutines.delay
import my.connectivity.kmp.data.model.NetworkStatus
import my.connectivity.kmp.rememberNetworkStatus

/**
 * Test component to validate connectivity detection
 */
@Composable
fun ConnectivityTester() {
    val networkStatus by rememberNetworkStatus()

    // Log status changes for testing
    LaunchedEffect(networkStatus) {
        println("🔍 Network Status Changed: ${networkStatus::class.simpleName}")
        println("   - Has Internet: ${NetworkTestUtils.hasInternetAccess(networkStatus)}")
        println("   - Has Interface: ${NetworkTestUtils.hasNetworkInterface(networkStatus)}")
        println("   - Description: ${NetworkTestUtils.getTestDescription(networkStatus)}")
    }

    // Periodic logging for continuous monitoring
    LaunchedEffect(Unit) {
        while (true) {
            delay(10000) // Every 10 seconds
            println("⏰ Periodic Check - Current Status: ${networkStatus::class.simpleName}")
        }
    }
}

/**
 * Simple test runner to validate all network states
 */
object ConnectivityTestRunner {

    fun runBasicValidation(currentStatus: NetworkStatus): TestResult {
        return when (currentStatus) {
            NetworkStatus.Available -> {
                if (NetworkTestUtils.hasInternetAccess(currentStatus) &&
                    NetworkTestUtils.hasNetworkInterface(currentStatus)) {
                    TestResult.PASS("✅ Available state correctly detected")
                } else {
                    TestResult.FAIL("❌ Available state validation failed")
                }
            }

            NetworkStatus.WifiConnectedNoInternet,
            NetworkStatus.CellularConnectedNoInternet,
            NetworkStatus.ConnectedNoData -> {
                if (!NetworkTestUtils.hasInternetAccess(currentStatus) &&
                    NetworkTestUtils.hasNetworkInterface(currentStatus)) {
                    TestResult.PASS("✅ Connected-no-internet state correctly detected")
                } else {
                    TestResult.FAIL("❌ Connected-no-internet state validation failed")
                }
            }

            NetworkStatus.NoInternet,
            NetworkStatus.Unavailable -> {
                if (!NetworkTestUtils.hasInternetAccess(currentStatus)) {
                    TestResult.PASS("✅ No connectivity state correctly detected")
                } else {
                    TestResult.FAIL("❌ No connectivity state validation failed")
                }
            }

            else -> TestResult.INFO("ℹ️ Special state detected: ${currentStatus::class.simpleName}")
        }
    }

    sealed class TestResult(val message: String) {
        class PASS(message: String) : TestResult(message)
        class FAIL(message: String) : TestResult(message)
        class INFO(message: String) : TestResult(message)
    }
}
