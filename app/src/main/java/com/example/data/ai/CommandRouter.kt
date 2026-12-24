package com.example.data.ai

import com.example.domain.model.PendingToolAction

/**
 * Validated local command router for Bengali, English, and Hindi.
 * Never executes arbitrary shell commands — only maps to explicit approved tool IDs.
 */
object CommandRouter {

    private val APP_TARGETS = mapOf(
        "instagram" to "com.instagram.android",
        "ইনস্টাগ্রাম" to "com.instagram.android",
        "whatsapp" to "com.whatsapp",
        "হোয়াটসঅ্যাপ" to "com.whatsapp",
        "হোয়াটসঅ্যাপ" to "com.whatsapp",
        "youtube" to "com.google.android.youtube",
        "ইউটিউব" to "com.google.android.youtube",
        "spotify" to "com.spotify.music",
        "স্পটিফাই" to "com.spotify.music",
        "maps" to "com.google.android.apps.maps",
        "ম্যাপস" to "com.google.android.apps.maps",
        "camera" to "com.android.camera",
        "ক্যামেরা" to "com.android.camera"
    )

    fun routeOfflineCommand(rawInput: String): PendingToolAction? {
        val text = rawInput.trim()
        val lower = text.lowercase()

        // Sleep mode / stop voice assistant
        if (lower in listOf("go to sleep", "sleep max", "max sleep", "stop listening", "quiet now") ||
            lower.contains("ঘুমাও") || lower.contains("চুপ করো")
        ) {
            return PendingToolAction(
                toolId = "sleep_mode",
                title = "Send Max AI to Sleep",
                description = "Stops voice playback, microphone listening, and background assistant",
                requiresConfirmation = false
            )
        }

        // Remember long-term fact
        if (lower.startsWith("remember ") || lower.startsWith("মনে রাখো ") || lower.startsWith("মনে রেখো ")) {
            val fact = text
                .replace(Regex("(?i)^remember\\s+(that\\s+)?"), "")
                .replace("মনে রাখো", "")
                .replace("মনে রেখো", "")
                .trim()
            if (fact.isNotBlank()) {
                return PendingToolAction(
                    toolId = "remember_fact",
                    title = "Save to Memory",
                    description = "Save \"$fact\" to local long-term memory",
                    parameter = fact,
                    requiresConfirmation = false
                )
            }
        }

        // Screen reading ("What's on my screen?")
        if (lower.contains("on my screen") || lower.contains("read my screen") || lower.contains("read screen") ||
            lower.contains("স্ক্রিনে কী") || lower.contains("স্ক্রিন পড়ো") || lower.contains("স্ক্রিন পড়ো")
        ) {
            return PendingToolAction(
                toolId = "read_screen",
                title = "Read Active Screen",
                description = "Reads visible text via enabled Accessibility Phone Control",
                requiresConfirmation = false
            )
        }

        // Lock screen
        if (lower.contains("lock phone") || lower.contains("lock screen") || lower.contains("lock the phone") ||
            lower.contains("ফোন লক") || lower.contains("স্ক্রিন লক")
        ) {
            return PendingToolAction(
                toolId = "lock_screen",
                title = "Lock Screen",
                description = "Locks the device via Accessibility (Android 9+)",
                requiresConfirmation = true
            )
        }

        // Silent / Vibrate / Normal mode
        if (lower.contains("silent") || lower.contains("সাইলেন্ট") || lower.contains("साइलेंट")) {
            return PendingToolAction(
                toolId = "ringer_mode",
                title = "Set Silent Mode",
                description = "Switches phone ringer to Silent (may require DND permission)",
                parameter = "silent",
                requiresConfirmation = false
            )
        }
        if (lower.contains("vibrate mode") || lower.contains("ভাইব্রেট মোড")) {
            return PendingToolAction(
                toolId = "ringer_mode",
                title = "Set Vibrate Mode",
                description = "Switches phone ringer to Vibrate",
                parameter = "vibrate",
                requiresConfirmation = false
            )
        }
        if (lower.contains("ring mode") || lower.contains("unmute phone") || lower.contains("normal mode")) {
            return PendingToolAction(
                toolId = "ringer_mode",
                title = "Set Normal Ringer",
                description = "Restores phone ringer volume mode",
                parameter = "normal",
                requiresConfirmation = false
            )
        }

        // Volume controls
        if (lower.contains("volume up") || lower.contains("increase volume") || lower.contains("ভলিউম বাড়াও") || lower.contains("আওয়াজ বাড়াও")) {
            return PendingToolAction(
                toolId = "volume_control",
                title = "Increase Volume",
                description = "Raises media volume one step",
                parameter = "up",
                requiresConfirmation = false
            )
        }
        if (lower.contains("volume down") || lower.contains("decrease volume") || lower.contains("lower volume") || lower.contains("ভলিউম কমাও") || lower.contains("আওয়াজ কমাও")) {
            return PendingToolAction(
                toolId = "volume_control",
                title = "Decrease Volume",
                description = "Lowers media volume one step",
                parameter = "down",
                requiresConfirmation = false
            )
        }
        if (lower.contains("mute") && !lower.contains("unmute")) {
            return PendingToolAction(
                toolId = "volume_control",
                title = "Mute Media Volume",
                description = "Mutes media playback volume",
                parameter = "mute",
                requiresConfirmation = false
            )
        }

        // Brightness settings
        if (lower.contains("brightness") || lower.contains("ব্রাইটনেস") || lower.contains("আলো কমাও") || lower.contains("আলো বাড়াও")) {
            return PendingToolAction(
                toolId = "open_settings",
                title = "Brightness Settings",
                description = "Opens Android Display & Brightness controls",
                parameter = "brightness",
                requiresConfirmation = false
            )
        }

        // Battery status
        if (lower.contains("battery") || lower.contains("ব্যাটারি")) {
            return PendingToolAction(
                toolId = "battery_status",
                title = "Check Battery",
                description = "Reads current device battery percentage",
                requiresConfirmation = false
            )
        }

        // Flashlight ON / OFF
        if ((lower.contains("flashlight") || lower.contains("torch") || lower.contains("টর্চ") || lower.contains("ফ্ল্যাশলাইট")) &&
            (lower.contains("on") || lower.contains("turn on") || lower.contains("চালু") || lower.contains("জ্বালাও") || lower.contains("ऑन"))
        ) {
            return PendingToolAction(
                toolId = "flashlight_on",
                title = "Turn On Flashlight",
                description = "Switch on the device camera torch",
                requiresConfirmation = false
            )
        }
        if ((lower.contains("flashlight") || lower.contains("torch") || lower.contains("টর্চ") || lower.contains("ফ্ল্যাশলাইট")) &&
            (lower.contains("off") || lower.contains("turn off") || lower.contains("বন্ধ") || lower.contains("নেভাও") || lower.contains("ऑफ"))
        ) {
            return PendingToolAction(
                toolId = "flashlight_off",
                title = "Turn Off Flashlight",
                description = "Switch off the device camera torch",
                requiresConfirmation = false
            )
        }

        // Calls
        if (lower.startsWith("call ") || lower.contains("কল করো") || lower.contains("ফোন করো") || lower.startsWith("कॉल ")) {
            val target = text
                .replace(Regex("(?i)^call\\s+"), "")
                .replace("কল করো", "")
                .replace("ফোন করো", "")
                .replace("कॉल", "")
                .trim()
                .ifBlank { "Contact" }
            return PendingToolAction(
                toolId = "call_contact",
                title = "Call $target",
                description = "Opens the dialer or places an approved call to $target",
                parameter = target,
                requiresConfirmation = true
            )
        }

        // WhatsApp (supports both "WhatsApp Riya: good morning" and "WhatsApp Riya good morning")
        if (lower.startsWith("whatsapp ") || lower.contains("হোয়াটসঅ্যাপ") || lower.contains("হোয়াটসঅ্যাপ")) {
            val rest = text.replace(Regex("(?i)^whatsapp\\s+"), "").trim()
            val (recipient, body) = if (rest.contains(":")) {
                val p = rest.split(":", limit = 2)
                p[0].trim().ifBlank { "Contact" } to p.getOrNull(1).orEmpty().trim()
            } else {
                val p = rest.split(" ", limit = 2)
                p.getOrNull(0).orEmpty().ifBlank { "Contact" } to p.getOrNull(1).orEmpty().trim()
            }
            return PendingToolAction(
                toolId = "whatsapp_compose",
                title = "WhatsApp to $recipient",
                description = if (body.isNotBlank()) "Draft message: \"$body\"" else "Open WhatsApp compose screen",
                parameter = recipient,
                secondaryParam = body,
                requiresConfirmation = true
            )
        }

        // SMS
        if (lower.startsWith("sms ") || lower.startsWith("message ") || lower.contains("মেসেজ পাঠাও")) {
            val body = text.replace(Regex("(?i)^(sms|message)\\s+"), "").trim()
            return PendingToolAction(
                toolId = "sms_compose",
                title = "Compose SMS",
                description = "Opens your SMS app with a prefilled draft",
                parameter = "",
                secondaryParam = body,
                requiresConfirmation = true
            )
        }

        // Alarm
        if (lower.contains("alarm") || lower.contains("অ্যালার্ম") || lower.contains("अलार्म")) {
            val timeMatch = Regex("(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)?", RegexOption.IGNORE_CASE).find(lower)
            val rawHour = timeMatch?.groupValues?.get(1)?.toIntOrNull() ?: 7
            val minute = timeMatch?.groupValues?.get(2)?.toIntOrNull() ?: 0
            val amPm = timeMatch?.groupValues?.get(3)?.lowercase().orEmpty()
            val hour24 = when {
                amPm == "pm" && rawHour < 12 -> rawHour + 12
                amPm == "am" && rawHour == 12 -> 0
                else -> rawHour.coerceIn(0, 23)
            }
            return PendingToolAction(
                toolId = "set_alarm",
                title = "Set Alarm %02d:%02d".format(hour24, minute),
                description = "Schedules an alarm via Android Alarm Clock",
                parameter = "$hour24:$minute",
                secondaryParam = "MAX AI Alarm",
                requiresConfirmation = false
            )
        }

        // Timer
        if (lower.contains("timer") || lower.contains("টাইমার") || lower.contains("टाइमर")) {
            val num = Regex("(\\d+)").find(lower)?.groupValues?.get(1)?.toIntOrNull() ?: 5
            val seconds = if (lower.contains("sec") || lower.contains("সেকেন্ড")) num else num * 60
            return PendingToolAction(
                toolId = "set_timer",
                title = "Set Timer (${if (seconds >= 60) "${seconds / 60} min" else "$seconds sec"})",
                description = "Starts a countdown timer in Android Clock",
                parameter = seconds.toString(),
                requiresConfirmation = false
            )
        }

        // Media playback controls
        if (lower in listOf("pause music", "pause song", "stop music")) {
            return PendingToolAction("media_control", "Pause Media", "Sends media pause key event", "play_pause", requiresConfirmation = false)
        }
        if (lower in listOf("next song", "skip song", "next track")) {
            return PendingToolAction("media_control", "Next Track", "Skips to next media track", "next", requiresConfirmation = false)
        }
        if (lower in listOf("previous song", "prev track", "last song")) {
            return PendingToolAction("media_control", "Previous Track", "Returns to previous media track", "prev", requiresConfirmation = false)
        }

        // Music / Video search (Spotify or YouTube)
        if (lower.startsWith("play ") || lower.contains("গান চালাও") || lower.contains("মিউজিক চালাও")) {
            val useSpotify = lower.contains("spotify") || lower.contains("স্পটিফাই")
            val query = text
                .replace(Regex("(?i)^play\\s+"), "")
                .replace(Regex("(?i)\\bon\\s+(spotify|youtube)\\b"), "")
                .replace("গান চালাও", "")
                .replace("মিউজিক চালাও", "")
                .trim()
                .ifBlank { "relaxing music" }
            return PendingToolAction(
                toolId = "play_media",
                title = "Play \"$query\" on ${if (useSpotify) "Spotify" else "YouTube"}",
                description = "Opens ${if (useSpotify) "Spotify" else "YouTube"} search",
                parameter = query,
                secondaryParam = if (useSpotify) "spotify" else "youtube",
                requiresConfirmation = false
            )
        }

        // Navigation / Maps
        if (lower.startsWith("navigate to ") || lower.contains("directions to ") || lower.contains("ম্যাপে দেখাও") || lower.contains("রাস্তা দেখাও")) {
            val place = text
                .replace(Regex("(?i)^(navigate to|directions to)\\s+"), "")
                .replace("ম্যাপে দেখাও", "")
                .replace("রাস্তা দেখাও", "")
                .trim()
                .ifBlank { "airport" }
            return PendingToolAction(
                toolId = "maps_navigate",
                title = "Navigate to $place",
                description = "Opens Google Maps navigation",
                parameter = place,
                requiresConfirmation = true
            )
        }

        // Scroll control
        if (lower.contains("scroll down") || lower.contains("scroll reels") || lower.contains("নিচে স্ক্রল")) {
            return PendingToolAction("scroll_screen", "Scroll Down", "Performs accessibility swipe down gesture", "down", requiresConfirmation = false)
        }
        if (lower.contains("scroll up") || lower.contains("উপরে স্ক্রল")) {
            return PendingToolAction("scroll_screen", "Scroll Up", "Performs accessibility swipe up gesture", "up", requiresConfirmation = false)
        }

        // Open App
        if (lower.startsWith("open ") || lower.contains("খোলো") || lower.contains("ওপেন করো") || lower.startsWith("खोलो")) {
            for ((keyword, pkg) in APP_TARGETS) {
                if (lower.contains(keyword)) {
                    return PendingToolAction(
                        toolId = "open_app",
                        title = "Open ${keyword.replaceFirstChar { it.uppercase() }}",
                        description = "Launches installed application",
                        parameter = pkg,
                        secondaryParam = keyword,
                        requiresConfirmation = false
                    )
                }
            }
            if (lower.contains("settings") || lower.contains("সেটিংস")) {
                return PendingToolAction(
                    toolId = "open_settings",
                    title = "Open System Settings",
                    description = "Opens Android device Settings",
                    parameter = "general",
                    requiresConfirmation = false
                )
            }
        }

        // Notifications
        if (lower.contains("read my notifications") || lower.contains("নোটিফিকেশন পড়ো") || lower.contains("নোটিফিকেশন পড়ো") || lower.contains("নোটিফিকেশন দেখাও")) {
            return PendingToolAction(
                toolId = "read_notifications",
                title = "Read Recent Notifications",
                description = "Summarizes and reads authorized notifications saved by MAX AI",
                requiresConfirmation = false
            )
        }

        // Smart home (lights, fans, plugs)
        if (lower.contains("bedroom light") || lower.contains("smart light") || lower.contains("লাইট বন্ধ") || lower.contains("লাইট চালু") ||
            lower.contains("fan") || lower.contains("ফ্যান") || lower.contains("plug") || lower.contains("প্লাগ")
        ) {
            val turnOff = lower.contains("off") || lower.contains("বন্ধ")
            val entity = when {
                lower.contains("fan") || lower.contains("ফ্যান") -> "fan.bedroom"
                lower.contains("plug") || lower.contains("প্লাগ") -> "switch.smart_plug"
                else -> "light.bedroom"
            }
            val label = when (entity) {
                "fan.bedroom" -> "Fan"
                "switch.smart_plug" -> "Smart Plug"
                else -> "Light"
            }
            return PendingToolAction(
                toolId = "smart_home_toggle",
                title = if (turnOff) "Turn Off $label" else "Turn On $label",
                description = "Triggers configured Home Assistant device ($entity)",
                parameter = if (turnOff) "turn_off" else "turn_on",
                secondaryParam = entity,
                requiresConfirmation = true
            )
        }

        return null
    }
}
