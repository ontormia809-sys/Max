# Deploying MAX AI Ultimate Backend

The `/backend` service is a containerized Node.js 22 / Express HTTPS proxy for **Gemini**, **ElevenLabs**, and optional **Home Assistant** integration.

## Required Environment Secrets (Server-Side Only)

- `GEMINI_API_KEY` — Gemini REST proxy key (note: the Android app already calls Gemini directly via keyless Firebase AI Logic, so this is only needed if you use `/api/v1/gemini/chat`).
- `ELEVENLABS_API_KEY` — Your ElevenLabs API key.
- `ELEVENLABS_VOICE_ID` — Your ElevenLabs Voice ID.
- `BACKEND_AUTH_TOKEN` — Strong random secret token (must match `MAX_BACKEND_TOKEN` in AI Studio Secrets).

## Option 1: Google Cloud Run (Recommended)

```bash
gcloud run deploy max-ai-ultimate-backend \
  --source ./backend \
  --region asia-south1 \
  --allow-unauthenticated \
  --set-env-vars NODE_ENV=production,GEMINI_MODEL=gemini-2.5-flash \
  --set-secrets GEMINI_API_KEY=GEMINI_API_KEY:latest,ELEVENLABS_API_KEY=ELEVENLABS_API_KEY:latest,ELEVENLABS_VOICE_ID=ELEVENLABS_VOICE_ID:latest,BACKEND_AUTH_TOKEN=BACKEND_AUTH_TOKEN:latest
```

Copy the returned `https://...run.app` service URL (no trailing slash).

## Option 2: Render (Using Included `backend/render.yaml`)

1. Push this repository to GitHub.
2. Create a new **Blueprint** on Render pointing to `backend/render.yaml`.
3. Fill in `GEMINI_API_KEY`, `ELEVENLABS_API_KEY`, and `ELEVENLABS_VOICE_ID` in Render's Environment tab.
4. Copy the generated `BACKEND_AUTH_TOKEN` and the deployed `https://...onrender.com` URL.

## Connect the Android App

1. Open **AI Studio → Secrets** and set:
   - `MAX_BACKEND_URL` = your deployed HTTPS URL (e.g. `https://max-ai-ultimate-backend-xxxx.run.app`, without a trailing slash)
   - `MAX_BACKEND_TOKEN` = the exact `BACKEND_AUTH_TOKEN` value on your server
2. You can also update the URL inside the app under **Settings → API Configuration**.
3. Verify reachability:

```bash
curl https://YOUR_DEPLOYED_URL/health
```
