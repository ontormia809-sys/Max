import crypto from 'node:crypto';

export function requireAuth(req, res, next) {
  const configuredToken = (process.env.BACKEND_AUTH_TOKEN || '').trim();
  if (!configuredToken) {
    return res.status(503).json({
      error: 'Server authentication token is not configured. Set BACKEND_AUTH_TOKEN in environment.',
    });
  }

  const header = req.headers.authorization || '';
  if (!header.startsWith('Bearer ')) {
    return res.status(401).json({ error: 'Missing Bearer authorization header' });
  }

  const supplied = header.slice('Bearer '.length).trim();
  const a = Buffer.from(supplied, 'utf8');
  const b = Buffer.from(configuredToken, 'utf8');

  if (a.length !== b.length || !crypto.timingSafeEqual(a, b)) {
    return res.status(403).json({ error: 'Invalid authorization token' });
  }

  return next();
}
