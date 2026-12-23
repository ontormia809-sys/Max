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
        "স্পটিফাই" to "com.spotify.music"
    )

    fun routeOfflineCommand(rawInput: String): PendingToolAction? {
        val text = rawInput.trim()
        val lower = text.lowercase()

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
                .replace("কॉल", "")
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

        // WhatsApp
        if (lower.startsWith("whatsapp ") || lower.contains("হোয়াটসঅ্যাপ") || lower.contains("হোয়াটসঅ্যাপ")) {
            val rest = text.replace(Regex("(?i)^whatsapp\\s+"), "").trim()
            val parts = rest.split(" ", limit = 2)
            val recipient = parts.getOrNull(0).orEmpty().ifBlank { "Contact" }
            val body = parts.getOrNull(1).orEmpty()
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

        // Music / Video
        if (lower.startsWith("play ") || lower.contains("গান চালাও") || lower.contains("মিউজিক চালাও")) {
            val query = text
                .replace(Regex("(?i)^play\\s+"), "")
                .replace("গান চালাও", "")
                .replace("মিউজিক চালাও", "")
                .trim()
                .ifBlank { "relaxing music" }
            return PendingToolAction(
                toolId = "play_media",
                title = "Search & Play \"$query\"",
                description = "Opens YouTube or Spotify search",
                parameter = query,
                requiresConfirmation = false
            )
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
        if (lower.contains("read my notifications") || lower.contains("নোটিফিকেশন পড়ো") || lower.contains("নোটিফিকেশন দেখাও")) {
            return PendingToolAction(
                toolId = "read_notifications",
                title = "Read Recent Notifications",
                description = "Summarizes authorized notifications saved by MAX AI",
                requiresConfirmation = false
            )
        }

        // Smart home
        if (lower.contains("bedroom light") || lower.contains("smart light") || lower.contains("লাইট বন্ধ") || lower.contains("লাইট চালু")) {
            val turnOff = lower.contains("off") || lower.contains("বন্ধ")
            return PendingToolAction(
                toolId = "smart_home_toggle",
                title = if (turnOff) "Turn Off Light" else "Turn On Light",
                description = "Triggers configured Home Assistant automation",
                parameter = if (turnOff) "turn_off" else "turn_on",
                secondaryParam = "light.bedroom",
                requiresConfirmation = true
            )
        }

        return null
    }
}
