package com.cosmicatlas.rblxboost

import android.app.ActivityManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.BatteryManager
import android.view.WindowManager
import android.os.StatFs
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF0B0D14)
private val SurfaceDark = Color(0xFF171B27)
private val Accent = Color(0xFF9B8CFF)
private val Cyan = Color(0xFF55D6E8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RblxBoostApp(this) }
    }
}

@Composable
private fun RblxBoostApp(activity: ComponentActivity) {
    var profile by remember { mutableStateOf("Balanced") }
    var stats by remember { mutableStateOf(readDeviceStats(activity)) }
    var launchStatus by remember { mutableStateOf("Roblox launch status has not been checked yet.") }
    var sessionRunning by remember { mutableStateOf(false) }
    var sessionStart by remember { mutableLongStateOf(0L) }
    var sessionSeconds by remember { mutableLongStateOf(0L) }
    val preferences = remember { activity.getSharedPreferences("rblx_boost_sessions", Context.MODE_PRIVATE) }
    val sessionHistory = remember {
        mutableStateListOf<String>().apply {
            addAll(preferences.getString("history", "").orEmpty().split("\\n").filter { it.isNotBlank() }.takeLast(5))
        }
    }
    var checklistBattery by remember { mutableStateOf(false) }
    var checklistTemperature by remember { mutableStateOf(false) }
    var checklistConnection by remember { mutableStateOf(false) }

    LaunchedEffect(sessionRunning) {
        while (sessionRunning) {
            sessionSeconds = (SystemClock.elapsedRealtime() - sessionStart) / 1000L
            if (sessionSeconds > 0 && sessionSeconds % 30L == 0L) {
                stats = readDeviceStats(activity)
            }
            delay(1000L)
        }
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, secondary = Cyan, background = Background, surface = SurfaceDark)) {
        Surface(modifier = Modifier.fillMaxSize(), color = Background) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("RBLX BOOST", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Your lightweight Roblox companion", color = Color.LightGray, fontSize = 12.sp)
                    }
                    IconButton(onClick = { stats = readDeviceStats(activity) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh device readings", tint = Accent, modifier = Modifier.size(28.dp))
                    }
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = Accent, modifier = Modifier.size(30.dp))
                }
                Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("GAME LAUNCHER", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Ready when you are.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("Open the official Roblox app installed on this device.", color = Color.LightGray, fontSize = 13.sp)
                        Button(
                            onClick = {
                                val launch = activity.packageManager.getLaunchIntentForPackage("com.roblox.client")
                                if (launch != null) {
                                    launchStatus = "Opening the official Roblox app…"
                                    activity.startActivity(launch)
                                } else {
                                    launchStatus = "Roblox is not installed or is unavailable for this user."
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Accent)
                        ) {
                            Icon(Icons.Default.Gamepad, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Launch Roblox")
                        }
                        Text(launchStatus, color = Color.LightGray, fontSize = 11.sp)
                    }
                }
                Text("PERFORMANCE PROFILE", color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Smooth", "Balanced", "Battery").forEach { option ->
                        FilterChip(selected = profile == option, onClick = { profile = option }, label = { Text(option, fontSize = 12.sp) })
                    }
                }
                Text(
                    when (profile) {
                        "Smooth" -> "Prioritises responsiveness. Android settings are not changed automatically."
                        "Battery" -> "A reminder to favour lower brightness and fewer background activities."
                        else -> "A practical everyday profile with no aggressive system changes."
                    },
                    color = Color.LightGray, fontSize = 12.sp
                )
                Text("DEVICE OVERVIEW", color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("Available RAM", stats.ram, Icons.Default.Memory, Modifier.weight(1f))
                    StatCard("Refresh rate", stats.refresh, Icons.Default.Refresh, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("Battery level", stats.batteryLevel, Icons.Default.Bolt, Modifier.weight(1f))
                    StatCard("Battery temp.", stats.batteryTemp, Icons.Default.Bolt, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("Free storage", stats.freeStorage, Icons.Default.Memory, Modifier.weight(1f))
                    StatCard("Android", stats.android, Icons.Default.Gamepad, Modifier.weight(1f))
                }
                StatCard("Network status", stats.network, Icons.Default.Gamepad, Modifier.fillMaxWidth())
                val quickChecks = buildList {
                    val ramGb = stats.ram.removeSuffix(" GB").toFloatOrNull()
                    val tempC = stats.batteryTemp.removeSuffix(" °C").toFloatOrNull()
                    val batteryPct = stats.batteryLevel.removeSuffix("%").toIntOrNull()
                    val storageGb = stats.freeStorage.removeSuffix(" GB").toFloatOrNull()
                    if (tempC != null && tempC >= 40f) add("Phone is warm. Let it cool before a long gaming session.")
                    else if (tempC != null) add("Battery temperature looks okay right now.")
                    if (ramGb != null && ramGb < 0.8f) add("Available RAM is low. Close apps you are not using.")
                    else if (ramGb != null) add("There is some available memory for the game.")
                    if (storageGb != null && storageGb < 1f) add("Free storage is low. Consider clearing files you no longer need.")
                    if (batteryPct != null && batteryPct < 20) add("Battery is low. Consider charging before playing.")
                    if (isEmpty()) add("No immediate device warnings from the readings available.")
                }
                Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("QUICK DEVICE CHECK", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        quickChecks.forEach { check ->
                            Text("•  $check", color = Color.LightGray, fontSize = 12.sp)
                        }
                        Text("Suggestions use the latest readings and do not predict FPS.", color = Color.Gray, fontSize = 10.sp)
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("GAMING SESSION", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(
                            String.format("%02d:%02d:%02d", sessionSeconds / 3600, (sessionSeconds % 3600) / 60, sessionSeconds % 60),
                            color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold
                        )
                        Text(if (sessionRunning) "Session timer is running" else "Track your play session manually", color = Color.LightGray, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (!sessionRunning) {
                                        sessionStart = SystemClock.elapsedRealtime() - sessionSeconds * 1000L
                                        sessionRunning = true
                                    } else {
                                        sessionSeconds = (SystemClock.elapsedRealtime() - sessionStart) / 1000L
                                        sessionRunning = false
                                        val duration = String.format("%02d:%02d:%02d", sessionSeconds / 3600, (sessionSeconds % 3600) / 60, sessionSeconds % 60)
                                        val entry = "Session • $duration"
                                        sessionHistory.add(entry)
                                        while (sessionHistory.size > 5) sessionHistory.removeAt(0)
                                        preferences.edit().putString("history", sessionHistory.joinToString("\\n")).apply()
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Accent)
                            ) { Text(if (sessionRunning) "Stop & save" else "Start timer") }
                            OutlinedButton(
                                onClick = { if (!sessionRunning) sessionSeconds = 0L },
                                enabled = !sessionRunning,
                                modifier = Modifier.weight(1f)
                            ) { Text("Reset") }
                        }
                        if (sessionHistory.isNotEmpty()) {
                            Text("RECENT SESSIONS", color = Color.LightGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            sessionHistory.asReversed().take(3).forEach { Text(it, color = Color.LightGray, fontSize = 12.sp) }
                        }
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("PRE-GAME CHECKLIST", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = checklistBattery, onCheckedChange = { checklistBattery = it })
                            Text("Battery is ready", color = Color.LightGray, fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = checklistTemperature, onCheckedChange = { checklistTemperature = it })
                            Text("Phone temperature checked", color = Color.LightGray, fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = checklistConnection, onCheckedChange = { checklistConnection = it })
                            Text("Internet connection is stable", color = Color.LightGray, fontSize = 12.sp)
                        }
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("A quick note", color = Color.White, fontWeight = FontWeight.Bold)
                        Text(
                            "RBLX Boost does not change Roblox files, bypass protections, or force extra FPS. Android limits what one app can measure or control in another app. These readings are device information, not a live Roblox FPS counter.",
                            color = Color.LightGray, fontSize = 12.sp
                        )
                    }
                }
                Text("RBLX Boost • v1.0.0 • No root required", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = Cyan, modifier = Modifier.size(20.dp))
            Text(value, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(title, color = Color.LightGray, fontSize = 11.sp)
        }
    }
}

private data class DeviceStats(val ram: String, val refresh: String, val batteryTemp: String, val batteryLevel: String, val freeStorage: String, val android: String, val network: String)

private fun readDeviceStats(context: Context): DeviceStats {
    val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val memory = ActivityManager.MemoryInfo()
    manager.getMemoryInfo(memory)
    val ram = String.format("%.1f GB", memory.availMem / (1024.0 * 1024.0 * 1024.0))
    val refresh = try {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        "${wm.defaultDisplay.refreshRate.toInt()} Hz"
    } catch (_: Exception) { "Unavailable" }
    val battery = context.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val tempTenths = battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
    val temp = if (tempTenths >= 0) String.format("%.1f °C", tempTenths / 10f) else "Unavailable"
    val batteryLevel = if (battery != null) {
        val level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        if (level >= 0 && scale > 0) "${level * 100 / scale}%" else "Unavailable"
    } else "Unavailable"
    val freeStorage = try {
        val storage = StatFs(context.filesDir.absolutePath)
        String.format("%.1f GB", storage.availableBytes / (1024.0 * 1024.0 * 1024.0))
    } catch (_: Exception) { "Unavailable" }
    val network = try {
        val connectivity = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val active = connectivity.activeNetwork
        val capabilities = if (active != null) connectivity.getNetworkCapabilities(active) else null
        when {
            capabilities == null -> "Offline"
            !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) -> "Connected • No internet"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> if (capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) "Wi-Fi • Online" else "Wi-Fi • Checking"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> if (capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) "Mobile data • Online" else "Mobile data • Checking"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> if (capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) "Online" else "Connected"
        }
    } catch (_: Exception) { "Unavailable" }
    return DeviceStats(ram, refresh, temp, batteryLevel, freeStorage, "Android ${Build.VERSION.RELEASE}", network)
}
