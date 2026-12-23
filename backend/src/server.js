import express from 'express';
import helmet from 'helmet';
import cors from 'cors';
import { createRateLimiter } from './middleware/rateLimit.js';
import { requireAuth } from './middleware/auth.js';
import { geminiRouter } from './routes/gemini.js';
import { voiceRouter } from './routes/voice.js';
import { healthRouter } from './routes/health.js';
import { metrics } from './services/metrics.js';

const app = express();
const PORT = Number(process.env.PORT || 8080);

// Security headers & strict JSON body size limit
app.use(helmet());
app.use(express.json({ limit: '4mb' }));

// Strict CORS allowlist (never wildcard with auth)
const allowedOrigins = (process.env.ALLOWED_ORIGINS || '')
  .split(',')
  .map((o) => o.trim())
  .filter(Boolean);

app.use(
  cors({
    origin: (origin, callback) => {
      if (!origin || allowedOrigins.includes(origin)) {
        callback(null, true);
      } else {
        callback(new Error('Origin not allowed by CORS policy'));
      }
    },
    methods: ['GET', 'POST'],
    allowedHeaders: ['Content-Type', 'Authorization'],
  })
);

// Track request counts without logging any secrets or prompt contents
app.use((req, res, next) => {
  metrics.totalRequests += 1;
  res.on('finish', () => {
    if (res.statusCode >= 400) {
      metrics.errorResponses += 1;
    }
  });
  next();
});

const rateLimitMax = Number(process.env.RATE_LIMIT_MAX_PER_MIN || 45);
app.use('/api', createRateLimiter({ windowMs: 60_000, maxRequests: rateLimitMax }));

// Public root status & health probe (no authentication required)
app.get('/', (_req, res) => {
  res.status(200).json({
    status: 'ok',
    service: 'MAX AI Ultimate Backend',
    health: '/health',
  });
});
app.use('/health', healthRouter);

// Authenticated API routes
app.use('/api/v1/gemini', requireAuth, geminiRouter);
app.use('/api/v1/voice', requireAuth, voiceRouter);

app.use((_req, res) => {
  res.status(404).json({ error: 'Not found' });
});

app.use((err, _req, res, _next) => {
  console.error('[MAX Backend Error]', err?.message || 'Unexpected error');
  res.status(500).json({ error: 'Internal server error' });
});

if (process.env.NODE_ENV !== 'test') {
  app.listen(PORT, '0.0.0.0', () => {
    console.log(`MAX AI Ultimate backend listening on 0.0.0.0:${PORT}`);
  });
}

export { app };
