import { Router } from 'express';
import { metrics } from '../services/metrics.js';

export const geminiRouter = Router();

const ALLOWED_MODELS = new Set([
  'gemini-2.5-flash',
  'gemini-2.5-pro',
  'gemini-2.0-flash',
]);

geminiRouter.post('/chat', async (req, res) => {
  metrics.geminiRequests += 1;
  const apiKey = (process.env.GEMINI_API_KEY || '').trim();
  if (!apiKey) {
    return res.status(503).json({ error: 'GEMINI_API_KEY is not configured on backend.' });
  }

  const { prompt, systemInstruction, model } = req.body || {};
  if (typeof prompt !== 'string' || !prompt.trim() || prompt.length > 20_000) {
    return res.status(400).json({ error: 'Prompt must be a non-empty string under 20,000 chars.' });
  }

  const targetModel = ALLOWED_MODELS.has(model)
    ? model
    : (process.env.GEMINI_MODEL || 'gemini-2.5-flash');

  try {
    const endpoint = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(targetModel)}:generateContent?key=${encodeURIComponent(apiKey)}`;
    const payload = {
      contents: [{ role: 'user', parts: [{ text: prompt.trim() }] }],
    };
    if (typeof systemInstruction === 'string' && systemInstruction.trim()) {
      payload.systemInstruction = { parts: [{ text: systemInstruction.trim().slice(0, 4000) }] };
    }

    const response = await fetch(endpoint, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    });

    const data = await response.json();
    if (!response.ok) {
      return res.status(response.status).json({
        error: data?.error?.message || 'Upstream Gemini request failed.',
      });
    }

    const text =
      data?.candidates?.[0]?.content?.parts
        ?.map((p) => p.text || '')
        .join('')
        .trim() || '';

    return res.json({ model: targetModel, text });
  } catch (err) {
    console.error('[Gemini Proxy Error]', err?.message || 'network failure');
    return res.status(502).json({ error: 'Failed to reach upstream Gemini service.' });
  }
});
