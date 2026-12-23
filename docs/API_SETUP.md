# API Configuration Guide

## 1. Google Gemini (Keyless via Firebase AI Logic)

MAX AI Ultimate connects directly to Gemini through **Firebase AI Logic** (`Firebase.ai`) protected by **Firebase App Check**.
- **No `GEMINI_API_KEY` is embedded in the Android APK.**
- Default primary model: `gemini-4-hydrogen` (`ThinkingLevel.LOW`)
- Automatic failover model: `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`)
- Image generation model: `gemini-nano-banana-2.1` (requires Firebase Blaze billing plan)

## 2. ElevenLabs Voice Engine

To keep `ELEVENLABS_API_KEY` strictly off client devices in production:
1. Deploy the included `/backend` Node.js/Express server over HTTPS.
2. Set `ELEVENLABS_API_KEY`, `ELEVENLABS_VOICE_ID`, and `BACKEND_AUTH_TOKEN` in the server's environment variables.
3. Configure `MAX_BACKEND_URL` in the app's **API Configuration** screen or in AI Studio Secrets.
4. For local prototyping only, you may configure `ELEVENLABS_API_KEY` and `ELEVENLABS_VOICE_ID` via the **Secrets panel in AI Studio** (never hardcode or commit `.env`).
5. When ElevenLabs is not configured or the device is offline, MAX AI Ultimate gracefully falls back to Android's built-in `TextToSpeech` (supporting Bengali, English, and Hindi voices).

## 3. Running the Backend Proxy Locally

```bash
cd backend
cp .env.example .env
# Populate server secrets inside .env
npm install
npm start
```
