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

test('GET /health returns capability flags without leaking secrets', async () => {
  const { server, baseUrl } = await startServer();
  try {
    const res = await fetch(`${baseUrl}/health`);
    assert.equal(res.status, 200);
    const body = await res.json();
    assert.equal(body.status, 'ok');
    assert.equal(typeof body.geminiConfigured, 'boolean');
    assert.equal(typeof body.elevenLabsConfigured, 'boolean');
    assert.equal('GEMINI_API_KEY' in body, false);
    assert.equal('ELEVENLABS_API_KEY' in body, false);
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
