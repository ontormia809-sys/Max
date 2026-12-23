package com.example.services

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings

data class OemGuidance(
    val brand: String,
    val skin: String,
    val instructions: String
)

object CompatibilityHelper {

    fun isBatteryOptimizationIgnored(context: Context): Boolean {
        val pm = context.getSystemService(PowerManager::class.java) ?: return false
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun openBatteryOptimizationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
        }
    }

    fun getMemorySummaryMb(context: Context): Pair<Long, Long> {
        val am = context.getSystemService(ActivityManager::class.java) ?: return 0L to 0L
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val availMb = info.availMem / (1024 * 1024)
        val totalMb = info.totalMem / (1024 * 1024)
        return availMb to totalMb
    }

    fun getBatteryPercent(context: Context): Int {
        val bm = context.getSystemService(BatteryManager::class.java) ?: return -1
        return bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    }

    fun getSupportedAbis(): String = Build.SUPPORTED_ABIS.joinToString(", ")

    fun getOemGuidance(): OemGuidance {
        val mfr = Build.MANUFACTURER.lowercase()
        return when {
            "samsung" in mfr -> OemGuidance("Samsung", "One UI", "Settings → Battery → Background usage limits → Never sleeping apps → Add MAX AI Ultimate.")
            "xiaomi" in mfr || "redmi" in mfr || "poco" in mfr -> OemGuidance("Xiaomi / Redmi / POCO", "MIUI / HyperOS", "Enable Autostart and set Battery Saver to 'No restrictions' in App Info.")
            "vivo" in mfr || "iqoo" in mfr -> OemGuidance("Vivo / iQOO", "Funtouch / OriginOS", "Settings → Battery → Background power consumption → Allow MAX AI Ultimate.")
            "oppo" in mfr || "realme" in mfr -> OemGuidance("OPPO / Realme", "ColorOS / Realme UI", "App Info → Battery usage → Allow background activity & Auto-launch.")
            "oneplus" in mfr -> OemGuidance("OnePlus", "OxygenOS", "App Info → Battery usage → Allow foreground & background activity.")
            "tecno" in mfr || "infinix" in mfr -> OemGuidance("Tecno / Infinix", "HiOS / XOS", "Phone Master → Auto-start management → Enable MAX AI Ultimate & disable App Freezer.")
            "motorola" in mfr -> OemGuidance("Motorola", "MyUX", "App Info → Battery → Select Unrestricted.")
            "google" in mfr -> OemGuidance("Google Pixel", "Pixel UI", "App Info → App battery usage → Allow background usage (Unrestricted).")
            else -> OemGuidance(Build.MANUFACTURER.replaceFirstChar { it.uppercase() }, "Android", "App Info → Battery → Set to Unrestricted for reliable reminders.")
        }
    }
}
