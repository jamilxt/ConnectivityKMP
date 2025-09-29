# ConnectivityKMP Testing Guide

## How to Test Your Enhanced Network Connectivity Library

This guide will help you test all the different network connectivity scenarios supported by the enhanced ConnectivityKMP library.

## Building and Running the Project

### 1. Build the Project
```bash
cd /home/jamilxt/KmpProjects/ConnectivityKMP
./gradlew clean build
```

### 2. Run on Different Platforms

#### Android
```bash
./gradlew :sample:composeApp:installDebug
# Or run from Android Studio
```

#### Desktop (JVM)
```bash
./gradlew :sample:composeApp:run
```

#### iOS (requires macOS)
```bash
cd sample/iosApp
open iosApp.xcodeproj
# Build and run from Xcode
```

#### Web (WASM)
```bash
./gradlew :sample:composeApp:wasmJsBrowserDevelopmentRun
```

## Testing Scenarios

### 1. ✅ Normal Internet Connection (NetworkStatus.Available)
**Expected Result:** Green "🟢 Connected" status

**How to Test:**
- Ensure you have a stable WiFi or cellular connection
- Open the app - you should see green status
- The app performs real HTTP requests to verify connectivity

**What the Library Does:**
- Makes HTTP HEAD request to https://www.google.com
- Measures response time
- Verifies HTTP 200 response

### 2. 🟡 Slow Network Connection (NetworkStatus.Slow)
**Expected Result:** Yellow "🟡 Slow Connection" status

**How to Test:**
- **Android/iOS:** Move to area with poor signal (1-2 bars)
- **Desktop:** Use network throttling tools:
  - Chrome DevTools → Network tab → Throttling → Slow 3G
  - Use `tc` command on Linux to limit bandwidth
- **iOS Simulator:** Hardware → Device → Network Link Conditioner

**What the Library Does:**
- Measures HTTP request response time
- If response time > 5 seconds → NetworkStatus.Slow
- On iOS: Also checks `nw_path_is_expensive()` and `nw_path_is_constrained()`

### 3. 🔶 WiFi Connected - No Internet (NetworkStatus.WifiConnectedNoInternet)
**Expected Result:** Orange "🔶 WiFi Connected - No Internet" status

**How to Test:**
- **Router Method:** Connect to WiFi, then disconnect router from internet
- **Hotspot Method:** Create hotspot without internet connection
- **Captive Portal:** Connect to hotel/cafe WiFi without completing login
- **Block Method:** Use firewall to block internet while keeping WiFi connected

**What the Library Does:**
- Detects WiFi transport is available
- HTTP request fails or returns non-200 status
- Categorizes as WiFi-specific no-internet state

### 4. 📶 Cellular Connected - No Internet (NetworkStatus.CellularConnectedNoInternet)
**Expected Result:** Orange "📶 Cellular Connected - No Internet" status

**How to Test:**
- Turn off WiFi to force cellular usage
- Use SIM card without active data plan
- Exhaust monthly data allowance
- Use airplane mode with cellular only (no data)

**What the Library Does:**
- Detects cellular transport is available
- HTTP request fails
- Network interface shows as "up" but no internet access

### 5. ⚠️ Connected - No Data Plan (NetworkStatus.ConnectedNoData)
**Expected Result:** Pink "⚠️ Connected - No Data Plan" status

**How to Test:**
- Connect to network interface that has no internet routing
- Use expired mobile data plan
- Connect to network with exhausted quota
- Network adapter connected but ISP blocking access

**What the Library Does:**
- Network interface is active and "up"
- Cannot determine specific transport type (WiFi/Cellular)
- HTTP requests fail consistently

### 6. 🔒 Limited Connectivity (NetworkStatus.LimitedConnectivity)
**Expected Result:** Purple "🔒 Limited Connectivity" status

**How to Test:**
- **Captive Portal:** Connect to hotel, airport, or cafe WiFi
- **Corporate Network:** Connect to network requiring authentication
- **Proxy Networks:** Networks that redirect to login pages

**What the Library Does:**
- HTTP request returns 3xx redirect status codes
- Indicates captive portal or authentication required
- Network is connected but internet access is limited

### 7. 🔴 No Internet (NetworkStatus.NoInternet)
**Expected Result:** Red "🔴 No Internet" status

**How to Test:**
- Disconnect from all networks (WiFi and cellular)
- Turn on airplane mode
- Disable network adapters

**What the Library Does:**
- No network interfaces available
- All HTTP requests fail
- System reports no connectivity

### 8. 📡 Connection Lost (NetworkStatus.Lost)
**Expected Result:** Brown "📡 Connection Lost" status

**How to Test:**
- Start with good connection
- Suddenly disconnect (unplug ethernet, move out of WiFi range)
- Abruptly turn off mobile data

**What the Library Does:**
- Android: `onLost()` callback triggered
- iOS: Network path status changes to unsatisfied
- Detects active connection becoming unavailable

### 9. ⚡ Connection Unstable (NetworkStatus.Losing)
**Expected Result:** Orange "⚡ Connection Unstable" status

**How to Test:**
- Move to edge of WiFi coverage (weak signal)
- Drive while using mobile data (handoff between towers)
- Use congested network with packet loss

**What the Library Does:**
- Android: `onLosing()` callback triggered
- Detects network becoming unreliable before complete loss
- Predictive status before full disconnection

### 10. ❌ Network Unavailable (NetworkStatus.Unavailable)
**Expected Result:** Gray "❌ Network Unavailable" status

**How to Test:**
- Disable all network interfaces in system settings
- Remove network adapters (USB WiFi dongles)
- Boot system without network hardware

**What the Library Does:**
- No network interfaces detected as "up"
- System level network unavailability
- Hardware or driver level network absence

## Advanced Testing Tools

### Android Testing
```bash
# Simulate network conditions using ADB
adb shell svc wifi disable
adb shell svc data disable
adb shell svc wifi enable
adb shell svc data enable

# Network throttling
adb shell tc qdisc add dev wlan0 root handle 1: htb default 12
```

### Desktop Testing (Linux)
```bash
# Simulate slow network
sudo tc qdisc add dev eth0 root netem delay 5000ms

# Block internet while keeping interface up
sudo iptables -A OUTPUT -j DROP
sudo iptables -D OUTPUT -j DROP  # To restore
```

### iOS Simulator Testing
1. Hardware → Device → Network Link Conditioner
2. Choose from: 100% Loss, 3G, DSL, WiFi, etc.

### Browser Testing (WASM)
1. Chrome DevTools → Network → Throttling
2. Browser offline mode: DevTools → Application → Service Workers → Offline
3. Disable network adapter while browser is open

## Monitoring and Debugging

The enhanced sample app now shows:
- **Real-time status updates** with color coding
- **Testing information** with recommendations
- **Connection details** showing internet access and interface status
- **Detailed descriptions** of each network state

### Expected Update Intervals
- **Normal monitoring:** Every 30 seconds
- **Problem states:** Every 10 seconds (more frequent)
- **State changes:** Immediate detection via system callbacks

## Troubleshooting

### If Status Doesn't Change:
1. Check network permissions (Android)
2. Verify internet endpoint accessibility (firewall/proxy)
3. Check if running on main thread (should be handled automatically)
4. Ensure proper platform-specific dependencies

### Platform-Specific Notes:
- **Android:** Requires `ACCESS_NETWORK_STATE` permission
- **iOS:** Network framework requires iOS 12+
- **WASM:** Limited by browser security policies
- **JVM:** May require elevated permissions for network interface inspection

Run the sample app and follow the testing recommendations shown in the "Testing Information" card to verify each network state works correctly on your target platforms.
