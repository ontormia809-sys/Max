package com.example

import com.example.data.ai.CommandRouter
import com.example.data.ai.EmotionEngine
import com.example.domain.model.AllCoreModules
import com.example.domain.model.AppLanguage
import com.example.domain.model.EmotionSignal
import com.example.domain.model.EmotionalProfile
import com.example.domain.model.InteractionMode
import com.example.domain.model.PersonalityPreset
import com.example.domain.model.VoiceEmotionStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MaxAiUnitTests {

    @Test
    fun detectsBengaliEnglishAndHindiLanguages() {
        assertEquals(AppLanguage.BENGALI, EmotionEngine.detectLanguage("আজ আমার মনটা খুব খারাপ।", AppLanguage.ENGLISH))
        assertEquals(AppLanguage.ENGLISH, EmotionEngine.detectLanguage("Turn on flashlight please", AppLanguage.BENGALI))
        assertEquals(AppLanguage.HINDI, EmotionEngine.detectLanguage("आज मैं बहुत खुश हूँ", AppLanguage.BENGALI))
    }

    @Test
    fun detectsEmotionalSignalsAcrossLanguages() {
        assertEquals(EmotionSignal.SAD, EmotionEngine.detectEmotionSignal("আজ আমার মনটা খুব খারাপ।"))
        assertEquals(EmotionSignal.HAPPY, EmotionEngine.detectEmotionSignal("আজ আমি পরীক্ষায় ভালো করেছি!"))
        assertEquals(EmotionSignal.HUMOROUS, EmotionEngine.detectEmotionSignal("একটা জোক বলো।"))
        assertEquals(EmotionSignal.STRESSED, EmotionEngine.detectEmotionSignal("I am so stressed and overwhelmed today"))
        assertEquals(EmotionSignal.ANGRY, EmotionEngine.detectEmotionSignal("I am really furious right now"))
    }

    @Test
    fun mapsEmotionSignalsToVoiceStyles() {
        assertEquals(VoiceEmotionStyle.GENTLE, EmotionEngine.recommendedVoiceStyle(EmotionSignal.SAD, VoiceEmotionStyle.CARING))
        assertEquals(VoiceEmotionStyle.EXCITED, EmotionEngine.recommendedVoiceStyle(EmotionSignal.EXCITED, VoiceEmotionStyle.CALM))
        assertEquals(VoiceEmotionStyle.CALM, EmotionEngine.recommendedVoiceStyle(EmotionSignal.ANGRY, VoiceEmotionStyle.HAPPY))
    }

    @Test
    fun routesCoreMultilingualCommandsSafely() {
        assertEquals("call_contact", CommandRouter.routeOfflineCommand("Call Mom")?.toolId)
        assertEquals("call_contact", CommandRouter.routeOfflineCommand("कॉल मम्मी")?.toolId)
        assertEquals("whatsapp_compose", CommandRouter.routeOfflineCommand("WhatsApp Riya: good morning")?.toolId)
        assertEquals("good morning", CommandRouter.routeOfflineCommand("WhatsApp Riya: good morning")?.secondaryParam)
        assertEquals("open_app", CommandRouter.routeOfflineCommand("Open Instagram")?.toolId)
        assertEquals("scroll_screen", CommandRouter.routeOfflineCommand("Scroll reels")?.toolId)
        assertEquals("read_screen", CommandRouter.routeOfflineCommand("What's on my screen?")?.toolId)
        assertEquals("flashlight_on", CommandRouter.routeOfflineCommand("Turn on flashlight")?.toolId)
        assertEquals("flashlight_off", CommandRouter.routeOfflineCommand("টর্চ বন্ধ করো")?.toolId)
        assertEquals("ringer_mode", CommandRouter.routeOfflineCommand("Put the phone on silent")?.toolId)
        assertEquals("volume_control", CommandRouter.routeOfflineCommand("Volume up")?.toolId)
        assertEquals("lock_screen", CommandRouter.routeOfflineCommand("Lock phone")?.toolId)
        assertEquals("battery_status", CommandRouter.routeOfflineCommand("Check battery")?.toolId)
        assertEquals("set_alarm", CommandRouter.routeOfflineCommand("Set alarm for 7 AM")?.toolId)
        assertEquals("read_notifications", CommandRouter.routeOfflineCommand("Read my notifications")?.toolId)
        assertEquals("maps_navigate", CommandRouter.routeOfflineCommand("Navigate to the airport")?.toolId)
        assertEquals("smart_home_toggle", CommandRouter.routeOfflineCommand("Turn off bedroom light")?.toolId)
        assertEquals("fan.bedroom", CommandRouter.routeOfflineCommand("Turn on fan")?.secondaryParam)
        assertEquals("switch.smart_plug", CommandRouter.routeOfflineCommand("Turn off smart plug")?.secondaryParam)
        assertEquals("play_media", CommandRouter.routeOfflineCommand("Play some music")?.toolId)
        assertEquals("spotify", CommandRouter.routeOfflineCommand("Play jazz on Spotify")?.secondaryParam)
        assertEquals("media_control", CommandRouter.routeOfflineCommand("Next song")?.toolId)
        assertEquals("remember_fact", CommandRouter.routeOfflineCommand("Remember I like dark coffee")?.toolId)
        assertEquals("sleep_mode", CommandRouter.routeOfflineCommand("Go to sleep")?.toolId)
        // Arbitrary shell command must NOT match any executable tool
        assertNull(CommandRouter.routeOfflineCommand("rm -rf /data"))
    }

    @Test
    fun validatesSystemInstructionHonestyAndModuleCompleteness() {
        val instruction = EmotionEngine.buildSystemInstruction(
            profile = EmotionalProfile(activePersonality = PersonalityPreset.CARING_FRIEND),
            language = AppLanguage.BENGALI,
            emotionHint = EmotionSignal.SAD,
            memories = emptyList(),
            isCompanionMode = true
        )
        assertTrue(instruction.contains("do NOT have human consciousness"))
        assertTrue(instruction.contains("Bengali"))
        assertEquals(18, AllCoreModules.size)
        assertEquals(10, PersonalityPreset.entries.size)
        assertEquals(InteractionMode.TEXT_ONLY, com.example.domain.model.AssistantPreferences().interactionMode)
        assertNotNull(CommandRouter.routeOfflineCommand("7 AM alarm"))
    }
}
