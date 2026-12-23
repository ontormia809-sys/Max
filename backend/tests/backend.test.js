import test from 'node:test';
import assert from 'node:assert/strict';
import http from 'node:http';
import { app } from '../src/server.js';

function startServer() {
  return new Promise((resolve) => {
    const server = http.createServer(app);
    server.listen(0, '127.0.0.1', () => {
      const addr = server.address();
      resolve({ server, baseUrl: `http://127.0.0.1:${addr.port}` });
    });
  });
}

test('GET /health returns env-driven capability flags without auth or secret leakage', async () => {
  const prevAuth = process.env.BACKEND_AUTH_TOKEN;
  const prevElevenKey = process.env.ELEVENLABS_API_KEY;
  const prevElevenVoice = process.env.ELEVENLABS_VOICE_ID;
  const prevGemini = process.env.GEMINI_API_KEY;

  delete process.env.BACKEND_AUTH_TOKEN;
  delete process.env.ELEVENLABS_API_KEY;
  delete process.env.ELEVENLABS_VOICE_ID;
  delete process.env.GEMINI_API_KEY;

  const { server, baseUrl } = await startServer();
  try {
    // 1. Unset environment -> booleans must be false (never hardcoded true)
    const unsetRes = await fetch(`${baseUrl}/health`);
    assert.equal(unsetRes.status, 200);
    const unsetBody = await unsetRes.json();
    assert.equal(unsetBody.status, 'ok');
    assert.equal(unsetBody.service, 'MAX AI Ultimate Backend');
    assert.equal(unsetBody.authConfigured, false);
    assert.equal(unsetBody.elevenLabsConfigured, false);
    assert.equal(unsetBody.geminiConfigured, false);

    // 2. Partial ElevenLabs env -> still false
    process.env.BACKEND_AUTH_TOKEN = 'unit-test-token-value';
    process.env.ELEVENLABS_API_KEY = 'unit-test-eleven-key';
    const partialRes = await fetch(`${baseUrl}/health`);
    assert.equal(partialRes.status, 200);
    const partialBody = await partialRes.json();
    assert.equal(partialBody.authConfigured, true);
    assert.equal(partialBody.elevenLabsConfigured, false);

    // 3. Both ElevenLabs vars set -> true, and raw values never appear in response
    process.env.ELEVENLABS_VOICE_ID = 'unit-test-voice-id';
    const setRes = await fetch(`${baseUrl}/health`);
    assert.equal(setRes.status, 200);
    const rawText = await setRes.text();
    const setBody = JSON.parse(rawText);
    assert.equal(setBody.status, 'ok');
    assert.equal(setBody.service, 'MAX AI Ultimate Backend');
    assert.equal(setBody.authConfigured, true);
    assert.equal(setBody.elevenLabsConfigured, true);
    assert.equal(typeof setBody.geminiConfigured, 'boolean');
    assert.equal('BACKEND_AUTH_TOKEN' in setBody, false);
    assert.equal('GEMINI_API_KEY' in setBody, false);
    assert.equal('ELEVENLABS_API_KEY' in setBody, false);
    assert.equal(rawText.includes('unit-test-token-value'), false);
    assert.equal(rawText.includes('unit-test-eleven-key'), false);
    assert.equal(rawText.includes('unit-test-voice-id'), false);
  } finally {
    if (prevAuth === undefined) delete process.env.BACKEND_AUTH_TOKEN;
    else process.env.BACKEND_AUTH_TOKEN = prevAuth;
    if (prevElevenKey === undefined) delete process.env.ELEVENLABS_API_KEY;
    else process.env.ELEVENLABS_API_KEY = prevElevenKey;
    if (prevElevenVoice === undefined) delete process.env.ELEVENLABS_VOICE_ID;
    else process.env.ELEVENLABS_VOICE_ID = prevElevenVoice;
    if (prevGemini === undefined) delete process.env.GEMINI_API_KEY;
    else process.env.GEMINI_API_KEY = prevGemini;
    server.close();
  }
});

test('GET / returns public service status pointing to /health', async () => {
  const { server, baseUrl } = await startServer();
  try {
    const res = await fetch(`${baseUrl}/`);
    assert.equal(res.status, 200);
    const body = await res.json();
    assert.equal(body.status, 'ok');
    assert.equal(body.service, 'MAX AI Ultimate Backend');
    assert.equal(body.health, '/health');
  } finally {
    server.close();
  }
});

test('POST /api/v1/voice/speak rejects unauthenticated callers when token is configured', async () => {
  process.env.BACKEND_AUTH_TOKEN = 'test-secret-token';
  const { server, baseUrl } = await startServer();
  try {
    const res = await fetch(`${baseUrl}/api/v1/voice/speak`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ text: 'Hello MAX AI' }),
    });
    assert.equal(res.status, 401);
  } finally {
    delete process.env.BACKEND_AUTH_TOKEN;
    server.close();
  }
});
