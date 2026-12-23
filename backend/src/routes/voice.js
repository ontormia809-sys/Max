import { Router } from 'express';
import { metrics } from '../services/metrics.js';

export const voiceRouter = Router();

const VALID_VOICE_ID = /^[A-Za-z0-9_-]{8,64}$/;

const EMOTION_STYLES = {
  happy: { stability: 0.35, similarity_boost: 0.78, style: 0.65 },
  excited: { stability: 0.28, similarity_boost: 0.80, style: 0.75 },
  calm: { stability: 0.72, similarity_boost: 0.75, style: 0.20 },
  gentle: { stability: 0.68, similarity_boost: 0.80, style: 0.35 },
  caring: { stability: 0.60, similarity_boost: 0.82, style: 0.45 },
  serious: { stability: 0.78, similarity_boost: 0.74, style: 0.15 },
  motivational: { stability: 0.40, similarity_boost: 0.80, style: 0.70 },
};

voiceRouter.post('/speak', async (req, res) => {
  metrics.voiceRequests += 1;
  const apiKey = (process.env.ELEVENLABS_API_KEY || '').trim();
  const defaultVoiceId = (process.env.ELEVENLABS_VOICE_ID || '').trim();

  if (!apiKey) {
    return res.status(503).json({ error: 'ELEVENLABS_API_KEY is not configured on backend.' });
  }

  const { text, voiceId, emotion = 'caring', speed = 1.0 } = req.body || {};
  if (typeof text !== 'string' || !text.trim() || text.length > 4000) {
    return res.status(400).json({ error: 'Text must be a non-empty string under 4,000 characters.' });
  }

  const resolvedVoiceId = (typeof voiceId === 'string' && voiceId.trim()) ? voiceId.trim() : defaultVoiceId;
  if (!VALID_VOICE_ID.test(resolvedVoiceId)) {
    return res.status(400).json({ error: 'Invalid or missing ElevenLabs voice ID.' });
  }

  const voiceSettings = EMOTION_STYLES[String(emotion).toLowerCase()] || EMOTION_STYLES.caring;
  const clampedSpeed = Math.min(1.2, Math.max(0.7, Number(speed) || 1.0));

  try {
    const response = await fetch(
      `https://api.elevenlabs.io/v1/text-to-speech/${encodeURIComponent(resolvedVoiceId)}`,
      {
        method: 'POST',
        headers: {
          'xi-api-key': apiKey,
          'Content-Type': 'application/json',
          Accept: 'audio/mpeg',
        },
        body: JSON.stringify({
          text: text.trim(),
          model_id: 'eleven_multilingual_v2',
          voice_settings: {
            ...voiceSettings,
            use_speaker_boost: true,
            speed: clampedSpeed,
          },
        }),
      }
    );

    if (!response.ok) {
      const detail = await response.text();
      return res.status(response.status).json({
        error: 'ElevenLabs synthesis failed',
        detail: detail.slice(0, 240),
      });
    }

    const audioBuffer = Buffer.from(await response.arrayBuffer());
    res.setHeader('Content-Type', 'audio/mpeg');
    res.setHeader('Cache-Control', 'no-store');
    return res.send(audioBuffer);
  } catch (err) {
    console.error('[ElevenLabs Proxy Error]', err?.message || 'network failure');
    return res.status(502).json({ error: 'Failed to reach ElevenLabs service.' });
  }
});
