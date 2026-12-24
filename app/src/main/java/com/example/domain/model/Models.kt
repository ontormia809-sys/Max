package com.example.domain.model

enum class AppLanguage(val code: String, val displayName: String, val nativeName: String, val localeTag: String) {
    BENGALI("bn", "Bengali", "বাংলা", "bn-BD"),
    ENGLISH("en", "English", "English", "en-US"),
    HINDI("hi", "Hindi", "हिन्दी", "hi-IN");

    companion object {
        fun fromCode(code: String?): AppLanguage = entries.firstOrNull { it.code == code } ?: BENGALI
    }
}

enum class InteractionMode(val label: String, val subtitle: String) {
    TEXT_ONLY("Text Only", "Text replies, manual speaker button, no auto-recording"),
    VOICE_AND_TEXT("Voice + Text", "Speech input, text transcript, optional spoken reply"),
    VOICE_FIRST("Voice First", "Explicit mic mode with visible listening indicator & stop button")
}

enum class EmotionSignal(val label: String, val bengaliLabel: String) {
    NEUTRAL("Calm", "শান্ত"),
    HAPPY("Happy", "আনন্দিত"),
    SAD("Sad", "মন খারাপ"),
    ANGRY("Angry", "রাগান্বিত"),
    FRUSTRATED("Frustrated", "বিরক্ত"),
    EXCITED("Excited", "উত্তেজিত"),
    LONELY("Lonely", "একা"),
    STRESSED("Stressed", "চাপে"),
    ANXIOUS("Anxious", "উদ্বিগ্ন"),
    CONFUSED("Confused", "বিভ্রান্ত"),
    CURIOUS("Curious", "কৌতূহলী"),
    GRATEFUL("Grateful", "কৃতজ্ঞ"),
    HUMOROUS("Playful", "মজার"),
    MOTIVATED("Motivated", "উদ্যমী")
}

enum class VoiceEmotionStyle(val apiKey: String, val label: String) {
    CARING("caring", "Caring"),
    HAPPY("happy", "Happy"),
    CALM("calm", "Calm"),
    GENTLE("gentle", "Gentle"),
    EXCITED("excited", "Excited"),
    SERIOUS("serious", "Serious"),
    MOTIVATIONAL("motivational", "Motivational")
}

enum class ResponseLength(val label: String) {
    CONCISE("Short"),
    BALANCED("Balanced"),
    DETAILED("Detailed")
}

enum class PersonalityPreset(
    val id: String,
    val title: String,
    val bengaliTitle: String,
    val tagline: String,
    val defaultWarmth: Float,
    val defaultEmpathy: Float,
    val defaultHumor: Float,
    val defaultFormality: Float,
    val defaultEnthusiasm: Float,
    val voiceStyle: VoiceEmotionStyle
) {
    CARING_FRIEND("caring_friend", "Caring Friend", "যত্নশীল বন্ধু", "Warm listener who checks in kindly", 0.90f, 0.95f, 0.45f, 0.25f, 0.65f, VoiceEmotionStyle.CARING),
    FRIENDLY_COMPANION("friendly_companion", "Friendly Companion", "বন্ধুসুলভ সঙ্গী", "Easygoing everyday conversation partner", 0.80f, 0.80f, 0.60f, 0.30f, 0.72f, VoiceEmotionStyle.HAPPY),
    PROFESSIONAL("professional", "Professional Assistant", "পেশাদার সহকারী", "Crisp, organized, focused execution", 0.45f, 0.50f, 0.15f, 0.90f, 0.45f, VoiceEmotionStyle.SERIOUS),
    FUNNY("funny", "Funny Companion", "হাসিখুশি সঙ্গী", "Lighthearted wit and clean humor", 0.75f, 0.65f, 0.95f, 0.20f, 0.85f, VoiceEmotionStyle.HAPPY),
    MOTIVATIONAL("motivational", "Motivational Coach", "অনুপ্রেরণাদায়ক কোচ", "Energetic focus, discipline, and encouragement", 0.75f, 0.75f, 0.35f, 0.45f, 0.95f, VoiceEmotionStyle.MOTIVATIONAL),
    CALM_ADVISOR("calm_advisor", "Calm Advisor", "শান্ত উপদেষ্টা", "Grounded clarity when stressed or deciding", 0.78f, 0.88f, 0.20f, 0.60f, 0.40f, VoiceEmotionStyle.CALM),
    ROMANTIC_FICTIONAL("romantic_fictional", "Romantic Fictional", "কাল্পনিক রোমান্টিক চরিত্র", "Poetic, affectionate fictional character style", 0.95f, 0.85f, 0.40f, 0.20f, 0.70f, VoiceEmotionStyle.GENTLE),
    TEACHER("teacher", "Teacher", "শিক্ষক", "Patient step-by-step explanations & quizzes", 0.70f, 0.80f, 0.35f, 0.65f, 0.68f, VoiceEmotionStyle.CALM),
    SECRETARY("secretary", "Intelligent Secretary", "বুদ্ধিমান সেক্রেটারি", "Structured schedules, drafts, and summaries", 0.55f, 0.55f, 0.20f, 0.85f, 0.55f, VoiceEmotionStyle.SERIOUS),
    CUSTOM("custom", "Custom Personality", "কাস্টম ব্যক্তিত্ব", "Your personalized voice and tone profile", 0.75f, 0.80f, 0.50f, 0.45f, 0.65f, VoiceEmotionStyle.CARING);

    companion object {
        fun fromId(id: String?): PersonalityPreset = entries.firstOrNull { it.id == id } ?: CARING_FRIEND
    }
}

enum class BackgroundMode(val code: String, val title: String, val description: String) {
    NORMAL("A", "Normal Background", "Eligible reminders, notifications & scheduled tasks"),
    VOICE("B", "Voice Background", "Microphone only after explicit toggle & permission"),
    LOW_BATTERY("C", "Low Battery", "Reduces unnecessary sync, animation & network calls"),
    RESTART_RECOVERY("D", "Restart Recovery", "Restores eligible WorkManager schedules after reboot")
}

data class EmotionalProfile(
    val activePersonality: PersonalityPreset = PersonalityPreset.CARING_FRIEND,
    val customName: String = "My MAX Persona",
    val customInstructions: String = "",
    val warmth: Float = 0.90f,
    val empathy: Float = 0.95f,
    val humor: Float = 0.45f,
    val formality: Float = 0.25f,
    val enthusiasm: Float = 0.65f,
    val speakingStyle: String = "Warm & conversational",
    val responseLength: ResponseLength = ResponseLength.BALANCED,
    val voiceStyle: VoiceEmotionStyle = VoiceEmotionStyle.CARING,
    val companionModeEnabled: Boolean = false,
    val emotionalMemoryEnabled: Boolean = true,
    val dailyCheckInEnabled: Boolean = false
)

enum class GeminiModelOption(val modelId: String, val title: String, val note: String) {
    HYDROGEN("gemini-4-hydrogen", "Gemini 4 Hydrogen", "Default • High intelligence + LOW thinking"),
    FLASH_LITE("gemini-3.5-flash-lite", "Gemini 3.5 Flash-Lite", "Ultra-fast • MINIMAL thinking + failover"),
    FLASH_38("gemini-3.8-flash", "Gemini 3.8 Flash", "General-use • LOW thinking");

    companion object {
        fun fromId(id: String?): GeminiModelOption = entries.firstOrNull { it.modelId == id } ?: HYDROGEN
    }
}

data class AssistantPreferences(
    val onboardingCompleted: Boolean = false,
    val language: AppLanguage = AppLanguage.BENGALI,
    val interactionMode: InteractionMode = InteractionMode.TEXT_ONLY,
    val selectedModel: GeminiModelOption = GeminiModelOption.HYDROGEN,
    val elevenLabsVoiceId: String = "",
    val backendBaseUrl: String = "",
    val homeAssistantUrl: String = "",
    val voiceSpeed: Float = 1.0f,
    val backgroundEnabled: Boolean = false,
    val voiceBackgroundEnabled: Boolean = false,
    val startAfterReboot: Boolean = false,
    val backgroundMode: BackgroundMode = BackgroundMode.NORMAL,
    val emotionalProfile: EmotionalProfile = EmotionalProfile()
)

data class CoreModuleInfo(
    val number: Int,
    val id: String,
    val title: String,
    val bengaliTitle: String,
    val subtitle: String,
    val offlineReady: Boolean,
    val sampleCommand: String
)

val AllCoreModules: List<CoreModuleInfo> = listOf(
    CoreModuleInfo(1, "calls_sms", "Calls & SMS", "কল ও এসএমএস", "Place calls, send texts & manage contacts.", true, "Call Mom"),
    CoreModuleInfo(2, "whatsapp", "WhatsApp", "হোয়াটসঅ্যাপ", "Messages, voice/video calls & photo share.", false, "WhatsApp Riya: good morning"),
    CoreModuleInfo(3, "music_video", "Music & Video", "মিউজিক ও ভিডিও", "Spotify, YouTube & playback controls.", false, "Play some music"),
    CoreModuleInfo(4, "phone_control", "Phone Control", "ফোন কন্ট্রোল", "Opens apps, taps, types, swipes & scrolls.", true, "Open Instagram & scroll reels"),
    CoreModuleInfo(5, "screen_camera", "Screen & Camera", "স্ক্রিন ও ক্যামেরা", "Reads screen, camera preview & vision Q&A.", false, "What's on my screen?"),
    CoreModuleInfo(6, "alarms_reminders", "Alarms & Reminders", "অ্যালার্ম ও রিমাইন্ডার", "Alarms, timers, calendar & spoken reminders.", true, "Remind me at 4:00 PM"),
    CoreModuleInfo(7, "notifications", "Notifications", "নোটিফিকেশন", "Reads notifications from your apps out loud.", true, "Read my notifications"),
    CoreModuleInfo(8, "files_docs", "Files & Docs", "ফাইল ও ডকুমেন্ট", "Word, Excel, PPT, PDF creation & sharing.", true, "Make a resume in Word"),
    CoreModuleInfo(9, "coding_web", "Coding & Websites", "কোডিং ও ওয়েবসাইট", "Builds websites, exports HTML & GitHub guide.", false, "Build a website for my cafe"),
    CoreModuleInfo(10, "knowledge_live", "Knowledge & Live Info", "জ্ঞান ও লাইভ তথ্য", "Web answers, weather, sports & stocks.", false, "What's today's news?"),
    CoreModuleInfo(11, "location_maps", "Location & Maps", "লোকেশন ও ম্যাপস", "Navigation, nearby places & map search.", false, "Navigate to the airport"),
    CoreModuleInfo(12, "smart_home", "Smart Home", "স্মার্ট হোম", "Control lights, fans & plugs by voice.", false, "Turn off bedroom light"),
    CoreModuleInfo(13, "memory", "Memory", "দীর্ঘমেয়াদি মেমোরি", "Remembers preferences & facts long-term.", true, "Remember I like dark coffee"),
    CoreModuleInfo(14, "study_mode", "Study Mode", "স্টাডি মোড", "Interactive whiteboard & AI tutor mode.", false, "Explain Pythagoras theorem"),
    CoreModuleInfo(15, "task_macros", "Task Macros", "টাস্ক ম্যাক্রো", "Multi-step routines run with one tap.", true, "Run my morning routine"),
    CoreModuleInfo(16, "personas_voice", "Personas & Voice", "ব্যক্তিত্ব ও ভয়েস", "Switch voices, persona or send to sleep.", true, "Use your other voice"),
    CoreModuleInfo(17, "system_settings", "System & Settings", "সিস্টেম ও সেটিংস", "Torch, volume, brightness, silent & lock.", true, "Put the phone on silent"),
    CoreModuleInfo(18, "content_image", "Content & Image Gen", "কনটেন্ট ও ছবি", "AI writing, editing & image creation.", false, "Generate a futuristic artwork")
)

data class PendingToolAction(
    val toolId: String,
    val title: String,
    val description: String,
    val parameter: String = "",
    val secondaryParam: String = "",
    val requiresConfirmation: Boolean = true
)

data class ToolExecutionResult(
    val success: Boolean,
    val message: String,
    val offlineExecuted: Boolean = false
)

data class DiagnosticItem(
    val title: String,
    val value: String,
    val status: DiagnosticStatus,
    val detail: String = ""
)

enum class DiagnosticStatus { OK, WARN, INFO }
