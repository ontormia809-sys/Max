# MAX AI Ultimate

MAX AI Ultimate is a multilingual (Bengali, English, Hindi), emotionally intelligent native Android AI assistant built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, WorkManager, Foreground Services, ElevenLabs voice synthesis, and Google Gemini via Firebase AI Logic.

## Project Structure

- `app/` — Complete native Android application (`com.aistudio.maxaiultimate.kxpzqw`)
- `backend/` — Secure HTTPS Node.js/Express proxy server for Gemini, ElevenLabs, and Home Assistant secrets
- `docs/` — Setup, privacy, emotional AI, background service, and device compatibility guides

## Key Highlights

- **16 Complete Screens**: Splash, Onboarding, Main Dashboard, AI Chat, Voice Assistant, Companion Mode, Feature Dashboard, Conversation History, Memory Management, Background Control, API Configuration, Permission Center, Emotional Intelligence Settings, Personalities, Settings, and Diagnostics.
- **18 Core Modules**: Calls & SMS, WhatsApp, Music & Video, Phone Control, Screen & Camera, Alarms & Reminders, Notifications, Files & Documents, Coding & Websites, Knowledge & Live Info, Location & Maps, Smart Home, Long-Term Memory, Study Mode, Task Macros, Personas & Voice, System & Settings, Content & Image Generation.
- **Default Interaction Mode**: Text Only (no automatic recording or audio playback). Supports Voice + Text and Voice First when explicitly chosen.
- **Online + Offline**: Automatically detects connectivity via `ConnectivityManager` and seamlessly uses local tools (alarms, timers, notes, reminders, flashlight, app launcher, history) when offline.
- **Security**: Gemini uses keyless Firebase AI Logic with App Check attestation. Optional ElevenLabs API credentials stay in server environment variables (`backend/.env`) or AI Studio Secrets. No arbitrary shell command execution is allowed.

## Building & Testing

```bash
# Run Android unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# Build Debug APK
./gradlew :app:assembleDebug

# Build Release APK (requires release keystore environment variables)
./gradlew :app:assembleRelease

# Build Android App Bundle
./gradlew :app:bundleRelease

# Run backend tests
cd backend && npm test
```
