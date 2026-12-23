# Universal Device Compatibility Report

MAX AI Ultimate targets the widest practical range of Android smartphones (`minSdk 24` / Android 7.0+ covering Android 8.0 through Android 16/17).

- **Architectures**: Pure Kotlin/Compose app with AndroidX libraries supports ARM64 (`arm64-v8a`) and ARM32 (`armeabi-v7a`) devices.
- **Adaptive UI**: Uses `BoxWithConstraints`, fluid `widthIn(max = 600.dp)` containers, and switches between `NavigationBar` (phones) and `NavigationRail` (tablets/foldables).
- **Optional Hardware**: Camera, flashlight, telephony, GPS, and microphone are marked `android:required="false"` so devices lacking any hardware still install and run safely.
- **OEM Battery & Background Guidance**: Includes built-in detection and tips for:
  - Samsung (One UI): Disable Sleeping Apps for MAX AI
  - Xiaomi / Redmi / POCO (MIUI / HyperOS): Enable Autostart + Battery "No restrictions"
  - Vivo / iQOO (Funtouch / OriginOS): Enable Background Power Consumption
  - OPPO / Realme / OnePlus (ColorOS / OxygenOS): Allow Auto-launch & Background Activity
  - Tecno / Infinix (HiOS / XOS): Disable App Freezer & enable Autostart
  - Google Pixel / Motorola: Set Battery usage to Unrestricted

*Note: Android OEMs enforce aggressive process killing. MAX AI Ultimate never guarantees uninterrupted background execution on every device and uses WorkManager for resilient scheduled recovery.*
