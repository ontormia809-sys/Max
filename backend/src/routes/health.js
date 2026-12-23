import { Router } from 'express';
import { metrics } from '../services/metrics.js';

export const healthRouter = Router();

export function getHealthStatus(env = process.env) {
  return {
    status: 'ok',
    service: 'MAX AI Ultimate Backend',
    authConfigured: Boolean((env.BACKEND_AUTH_TOKEN || '').trim()),
    elevenLabsConfigured: Boolean(
      (env.ELEVENLABS_API_KEY || '').trim() &&
      (env.ELEVENLABS_VOICE_ID || '').trim()
    ),
    geminiConfigured: Boolean((env.GEMINI_API_KEY || '').trim()),
    homeAssistantConfigured: Boolean((env.HOME_ASSISTANT_URL || '').trim()),
    metrics,
  };
}

healthRouter.get('/', (_req, res) => {
  res.status(200).json(getHealthStatus());
});
