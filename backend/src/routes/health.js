import { Router } from 'express';
import { metrics } from '../services/metrics.js';

export const healthRouter = Router();

healthRouter.get('/', (_req, res) => {
  res.json({
    status: 'ok',
    service: 'MAX AI Ultimate Backend Proxy',
    geminiConfigured: Boolean((process.env.GEMINI_API_KEY || '').trim()),
    elevenLabsConfigured: Boolean(
      (process.env.ELEVENLABS_API_KEY || '').trim() &&
      (process.env.ELEVENLABS_VOICE_ID || '').trim()
    ),
    homeAssistantConfigured: Boolean((process.env.HOME_ASSISTANT_URL || '').trim()),
    metrics,
  });
});
