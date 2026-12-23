package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import com.example.domain.model.AppLanguage
import com.example.domain.model.AssistantPreferences
import com.example.domain.model.BackgroundMode
import com.example.domain.model.EmotionalProfile
import com.example.domain.model.GeminiModelOption
import com.example.domain.model.InteractionMode
import com.example.domain.model.PersonalityPreset
import com.example.domain.model.ResponseLength
import com.example.domain.model.VoiceEmotionStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.maxDataStore: DataStore<Preferences> by preferencesDataStore(name = "max_ai_prefs")

class MaxPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val LANGUAGE = stringPreferencesKey("language")
        val INTERACTION_MODE = stringPreferencesKey("interaction_mode")
        val SELECTED_MODEL = stringPreferencesKey("selected_model")
        val VOICE_ID = stringPreferencesKey("voice_id")
        val BACKEND_URL = stringPreferencesKey("backend_url")
        val HOME_ASSISTANT_URL = stringPreferencesKey("home_assistant_url")
        val VOICE_SPEED = floatPreferencesKey("voice_speed")
        val BG_ENABLED = booleanPreferencesKey("bg_enabled")
        val VOICE_BG_ENABLED = booleanPreferencesKey("voice_bg_enabled")
        val START_AFTER_BOOT = booleanPreferencesKey("start_after_boot")
        val BG_MODE = stringPreferencesKey("bg_mode")

        val PERSONALITY_ID = stringPreferencesKey("personality_id")
        val CUSTOM_PERSONA_NAME = stringPreferencesKey("custom_persona_name")
        val CUSTOM_PERSONA_INST = stringPreferencesKey("custom_persona_inst")
        val WARMTH = floatPreferencesKey("warmth")
        val EMPATHY = floatPreferencesKey("empathy")
        val HUMOR = floatPreferencesKey("humor")
        val FORMALITY = floatPreferencesKey("formality")
        val ENTHUSIASM = floatPreferencesKey("enthusiasm")
        val SPEAKING_STYLE = stringPreferencesKey("speaking_style")
        val RESPONSE_LENGTH = stringPreferencesKey("response_length")
        val VOICE_STYLE = stringPreferencesKey("voice_style")
        val COMPANION_MODE = booleanPreferencesKey("companion_mode")
        val EMOTIONAL_MEMORY = booleanPreferencesKey("emotional_memory")
        val DAILY_CHECK_IN = booleanPreferencesKey("daily_check_in")
    }

    val preferences: Flow<AssistantPreferences> = context.maxDataStore.data.map { p ->
        val personality = PersonalityPreset.fromId(p[Keys.PERSONALITY_ID])
        val responseLength = runCatching {
            ResponseLength.valueOf(p[Keys.RESPONSE_LENGTH] ?: ResponseLength.BALANCED.name)
        }.getOrDefault(ResponseLength.BALANCED)
        val voiceStyle = runCatching {
            VoiceEmotionStyle.valueOf(p[Keys.VOICE_STYLE] ?: personality.voiceStyle.name)
        }.getOrDefault(personality.voiceStyle)
        val mode = runCatching {
            InteractionMode.valueOf(p[Keys.INTERACTION_MODE] ?: InteractionMode.TEXT_ONLY.name)
        }.getOrDefault(InteractionMode.TEXT_ONLY)
        val bgMode = runCatching {
            BackgroundMode.valueOf(p[Keys.BG_MODE] ?: BackgroundMode.NORMAL.name)
        }.getOrDefault(BackgroundMode.NORMAL)

        AssistantPreferences(
            onboardingCompleted = p[Keys.ONBOARDING_DONE] ?: false,
            language = AppLanguage.fromCode(p[Keys.LANGUAGE]),
            interactionMode = mode,
            selectedModel = GeminiModelOption.fromId(p[Keys.SELECTED_MODEL]),
            elevenLabsVoiceId = p[Keys.VOICE_ID] ?: BuildConfig.ELEVENLABS_VOICE_ID.takeUnless { it.startsWith("YOUR_") }.orEmpty(),
            backendBaseUrl = p[Keys.BACKEND_URL] ?: BuildConfig.MAX_BACKEND_URL.takeUnless { it.startsWith("YOUR_") }.orEmpty(),
            homeAssistantUrl = p[Keys.HOME_ASSISTANT_URL] ?: "",
            voiceSpeed = p[Keys.VOICE_SPEED] ?: 1.0f,
            backgroundEnabled = p[Keys.BG_ENABLED] ?: false,
            voiceBackgroundEnabled = p[Keys.VOICE_BG_ENABLED] ?: false,
            startAfterReboot = p[Keys.START_AFTER_BOOT] ?: false,
            backgroundMode = bgMode,
            emotionalProfile = EmotionalProfile(
                activePersonality = personality,
                customName = p[Keys.CUSTOM_PERSONA_NAME] ?: "My MAX Persona",
                customInstructions = p[Keys.CUSTOM_PERSONA_INST] ?: "",
                warmth = p[Keys.WARMTH] ?: personality.defaultWarmth,
                empathy = p[Keys.EMPATHY] ?: personality.defaultEmpathy,
                humor = p[Keys.HUMOR] ?: personality.defaultHumor,
                formality = p[Keys.FORMALITY] ?: personality.defaultFormality,
                enthusiasm = p[Keys.ENTHUSIASM] ?: personality.defaultEnthusiasm,
                speakingStyle = p[Keys.SPEAKING_STYLE] ?: "Warm & conversational",
                responseLength = responseLength,
                voiceStyle = voiceStyle,
                companionModeEnabled = p[Keys.COMPANION_MODE] ?: false,
                emotionalMemoryEnabled = p[Keys.EMOTIONAL_MEMORY] ?: true,
                dailyCheckInEnabled = p[Keys.DAILY_CHECK_IN] ?: false
            )
        )
    }

    suspend fun setOnboardingCompleted(done: Boolean) = context.maxDataStore.edit {
        it[Keys.ONBOARDING_DONE] = done
    }

    suspend fun setLanguage(language: AppLanguage) = context.maxDataStore.edit {
        it[Keys.LANGUAGE] = language.code
    }

    suspend fun setInteractionMode(mode: InteractionMode) = context.maxDataStore.edit {
        it[Keys.INTERACTION_MODE] = mode.name
    }

    suspend fun setModel(model: GeminiModelOption) = context.maxDataStore.edit {
        it[Keys.SELECTED_MODEL] = model.modelId
    }

    suspend fun setApiConfig(voiceId: String, backendUrl: String, homeAssistantUrl: String) =
        context.maxDataStore.edit {
            it[Keys.VOICE_ID] = voiceId.trim()
            it[Keys.BACKEND_URL] = backendUrl.trim()
            it[Keys.HOME_ASSISTANT_URL] = homeAssistantUrl.trim()
        }

    suspend fun setVoiceSpeed(speed: Float) = context.maxDataStore.edit {
        it[Keys.VOICE_SPEED] = speed.coerceIn(0.7f, 1.3f)
    }

    suspend fun setBackgroundConfig(
        enabled: Boolean,
        voiceBg: Boolean,
        startAfterBoot: Boolean,
        mode: BackgroundMode
    ) = context.maxDataStore.edit {
        it[Keys.BG_ENABLED] = enabled
        it[Keys.VOICE_BG_ENABLED] = voiceBg
        it[Keys.START_AFTER_BOOT] = startAfterBoot
        it[Keys.BG_MODE] = mode.name
    }

    suspend fun setPersonality(preset: PersonalityPreset) = context.maxDataStore.edit {
        it[Keys.PERSONALITY_ID] = preset.id
        it[Keys.WARMTH] = preset.defaultWarmth
        it[Keys.EMPATHY] = preset.defaultEmpathy
        it[Keys.HUMOR] = preset.defaultHumor
        it[Keys.FORMALITY] = preset.defaultFormality
        it[Keys.ENTHUSIASM] = preset.defaultEnthusiasm
        it[Keys.VOICE_STYLE] = preset.voiceStyle.name
    }

    suspend fun updateEmotionalProfile(profile: EmotionalProfile) = context.maxDataStore.edit {
        it[Keys.PERSONALITY_ID] = profile.activePersonality.id
        it[Keys.CUSTOM_PERSONA_NAME] = profile.customName
        it[Keys.CUSTOM_PERSONA_INST] = profile.customInstructions
        it[Keys.WARMTH] = profile.warmth.coerceIn(0f, 1f)
        it[Keys.EMPATHY] = profile.empathy.coerceIn(0f, 1f)
        it[Keys.HUMOR] = profile.humor.coerceIn(0f, 1f)
        it[Keys.FORMALITY] = profile.formality.coerceIn(0f, 1f)
        it[Keys.ENTHUSIASM] = profile.enthusiasm.coerceIn(0f, 1f)
        it[Keys.SPEAKING_STYLE] = profile.speakingStyle
        it[Keys.RESPONSE_LENGTH] = profile.responseLength.name
        it[Keys.VOICE_STYLE] = profile.voiceStyle.name
        it[Keys.COMPANION_MODE] = profile.companionModeEnabled
        it[Keys.EMOTIONAL_MEMORY] = profile.emotionalMemoryEnabled
        it[Keys.DAILY_CHECK_IN] = profile.dailyCheckInEnabled
    }

    suspend fun clearAll() = context.maxDataStore.edit { it.clear() }
}
