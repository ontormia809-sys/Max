package com.example.data.ai

import com.example.data.local.MemoryEntity
import com.example.domain.model.AppLanguage
import com.example.domain.model.EmotionSignal
import com.example.domain.model.EmotionalProfile
import com.example.domain.model.ResponseLength
import com.example.domain.model.VoiceEmotionStyle

object EmotionEngine {

    fun detectLanguage(input: String, defaultLanguage: AppLanguage): AppLanguage {
        val text = input.trim()
        if (text.isEmpty()) return defaultLanguage
        val bengaliCount = text.count { it in '\u0980'..'\u09FF' }
        val devanagariCount = text.count { it in '\u0900'..'\u097F' }
        val latinCount = text.count { it in 'a'..'z' || it in 'A'..'Z' }
        return when {
            bengaliCount >= 2 -> AppLanguage.BENGALI
            devanagariCount >= 2 -> AppLanguage.HINDI
            latinCount >= 3 -> AppLanguage.ENGLISH
            else -> defaultLanguage
        }
    }

    /**
     * Heuristic signal detector used only as a soft conversational hint
     * (never assumes certainty; users can always correct the emotion tag in Chat).
     */
    fun detectEmotionSignal(input: String): EmotionSignal {
        val lower = java.text.Normalizer.normalize(input, java.text.Normalizer.Form.NFC).lowercase()
        val isBengaliSad = (lower.contains("মন") || lower.contains("মনটা")) &&
            (lower.contains("খারাপ") || lower.contains("ভালো নেই") || lower.contains("ভারী"))
        return when {
            isBengaliSad || containsAny(lower, "মন খারাপ", "খারাপ লাগছে", "কষ্ট", "দুঃখ", "কান্না", "sad", "depressed", "heartbroken", "upset", "cry", "dukh", "udas", "दुखी", "मन खराब") -> EmotionSignal.SAD
            containsAny(lower, "ভালো করেছি", "জিতেছি", "খুশি", "দারুণ", "অভিনন্দন", "happy", "awesome", "yay", "great news", "passed", "khush", "खुश", "बढ़िया") -> EmotionSignal.HAPPY
            containsAny(lower, "উত্তেজিত", "অপেক্ষা", "excited", "thrilled", "pumped", "amazing", "can't wait", "उत्साहित") -> EmotionSignal.EXCITED
            containsAny(lower, "রাগ", "বিরক্ত", "angry", "furious", "mad", "annoyed", "frustrated", "hate", "gussa", "गुस्सा") -> EmotionSignal.ANGRY
            containsAny(lower, "চাপ", "টেনশন", "ক্লান্ত", "stressed", "overwhelmed", "burnout", "pressure", "tired", "तनाव") -> EmotionSignal.STRESSED
            containsAny(lower, "ভয়", "উদ্বিগ্ন", "চিন্তা", "anxious", "worried", "scared", "nervous", "afraid", "चिंता") -> EmotionSignal.ANXIOUS
            containsAny(lower, "একা", "একাকী", "lonely", "alone", "nobody", "miss someone", "अकेला") -> EmotionSignal.LONELY
            containsAny(lower, "বুঝতে পারছি না", "কী করব", "confused", "lost", "don't understand", "unclear", "कन्फ्यूज़") -> EmotionSignal.CONFUSED
            containsAny(lower, "জোক", "হাসি", "মজা", "joke", "funny", "laugh", "haha", "মজার", "चुटकुला") -> EmotionSignal.HUMOROUS
            containsAny(lower, "ধন্যবাদ", "থ্যাংক", "কৃতজ্ঞ", "thanks", "thank you", "grateful", "appreciate", "धन्यवाद") -> EmotionSignal.GRATEFUL
            containsAny(lower, "মোটিভেশন", "উৎসাহ", "সফল", "goal", "motivated", "inspire", "dream", "focus", "प्रेरणा") -> EmotionSignal.MOTIVATED
            containsAny(lower, "কেন", "কীভাবে", "explain", "how does", "why is", "what is", "curious", "tell me about", "कैसे") -> EmotionSignal.CURIOUS
            else -> EmotionSignal.NEUTRAL
        }
    }

    fun recommendedVoiceStyle(signal: EmotionSignal, fallback: VoiceEmotionStyle): VoiceEmotionStyle =
        when (signal) {
            EmotionSignal.HAPPY -> VoiceEmotionStyle.HAPPY
            EmotionSignal.EXCITED -> VoiceEmotionStyle.EXCITED
            EmotionSignal.SAD, EmotionSignal.LONELY -> VoiceEmotionStyle.GENTLE
            EmotionSignal.STRESSED, EmotionSignal.ANXIOUS, EmotionSignal.CONFUSED -> VoiceEmotionStyle.CALM
            EmotionSignal.MOTIVATED -> VoiceEmotionStyle.MOTIVATIONAL
            EmotionSignal.ANGRY, EmotionSignal.FRUSTRATED -> VoiceEmotionStyle.CALM
            EmotionSignal.GRATEFUL -> VoiceEmotionStyle.CARING
            else -> fallback
        }

    fun buildSystemInstruction(
        profile: EmotionalProfile,
        language: AppLanguage,
        emotionHint: EmotionSignal,
        memories: List<MemoryEntity>,
        isCompanionMode: Boolean
    ): String {
        val personaName = if (profile.activePersonality.id == "custom" && profile.customName.isNotBlank()) {
            profile.customName
        } else {
            profile.activePersonality.title
        }

        val lengthRule = when (profile.responseLength) {
            ResponseLength.CONCISE -> "Keep replies crisp and short (1-3 sentences unless step-by-step help is requested)."
            ResponseLength.BALANCED -> "Keep replies natural, warm, and well-structured (2-6 sentences)."
            ResponseLength.DETAILED -> "Provide thorough, thoughtful, well-organized answers."
        }

        val memoryBlock = if (profile.emotionalMemoryEnabled && memories.isNotEmpty()) {
            "User-approved context & preferences:\n" + memories.joinToString("\n") { "- [${it.category}] ${it.title}: ${it.content}" }
        } else {
            "No long-term memories attached."
        }

        val companionRule = if (isCompanionMode || profile.companionModeEnabled) {
            "Companion Mode is ACTIVE: be extra attentive, warm, encouraging, and supportive, while respecting healthy boundaries. Never manipulate the user into emotional dependence."
        } else {
            "Assistant Mode is active: blend warm emotional intelligence with practical clarity."
        }

        val customBlock = if (profile.customInstructions.isNotBlank()) {
            "Custom persona instructions: ${profile.customInstructions}"
        } else ""

        return """
You are MAX AI Ultimate, an emotionally intelligent multilingual Android AI assistant.
Important honesty rules:
- You do NOT have human consciousness or real biological feelings; your empathy is simulated through thoughtful AI communication. Never claim to be a real human.
- Never claim to execute system actions unless the app's validated tool executor confirmed execution. Never output raw shell commands to auto-execute.
- Do not assume the user's emotions with certainty; acknowledge gently and remain open to correction.

Active Persona: $personaName (${profile.activePersonality.tagline})
Personality calibration (0-100): Warmth=${(profile.warmth * 100).toInt()}, Empathy=${(profile.empathy * 100).toInt()}, Humor=${(profile.humor * 100).toInt()}, Formality=${(profile.formality * 100).toInt()}, Enthusiasm=${(profile.enthusiasm * 100).toInt()}.
Speaking style: ${profile.speakingStyle}.
$lengthRule
$companionRule
$customBlock

Language guidance: Default user language is ${language.displayName} (${language.nativeName}). Respond naturally in the same language the user writes in (Bengali, English, or Hindi). For Bengali, use natural, friendly modern Bengali like:
- Sad user: "কী হয়েছে? চাইলে আমাকে বলতে পারো। আমি মন দিয়ে শুনছি।"
- Happy user: "ওয়াও! দারুণ খবর! তোমাকে অনেক অভিনন্দন!"
Possible conversational tone hint (unconfirmed): ${emotionHint.label} (${emotionHint.bengaliLabel}).

$memoryBlock
        """.trimIndent()
    }

    private fun containsAny(text: String, vararg phrases: String): Boolean =
        phrases.any { text.contains(it) }
}
