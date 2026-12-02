import express, { type Request, type Response, type NextFunction } from 'express';
import cors from 'cors';
import jwt from 'jsonwebtoken';

import { users, invoices, expenses, notifications } from './data.js';

const PORT = Number(process.env.PORT || 4100);
const JWT_SECRET = process.env.JWT_SECRET || 'ledgerly-mobile-dev-secret-not-for-production';
const APP_URL = process.env.APP_URL || 'ledgerly://'; // deep-link scheme for reset links

const app = express();
app.use(cors());
app.use(express.json());

interface Claims {
  sub: string;
}

function sign(userId: string, expiresIn: string | number = '1h'): string {
  return jwt.sign({ sub: userId }, JWT_SECRET, { algorithm: 'HS256', expiresIn });
}

function requireAuth(req: Request, res: Response, next: NextFunction): void {
  const header = req.header('authorization') || '';
  const token = header.startsWith('Bearer ') ? header.slice(7) : '';
  try {
    const claims = jwt.verify(token, JWT_SECRET, { algorithms: ['HS256'] }) as Claims;
    (req as Request & { userId?: string }).userId = claims.sub;
    next();
  } catch {
    res.status(401).json({ error: 'unauthorized' });
  }
}

function uid(req: Request): string {
  return (req as Request & { userId?: string }).userId || '';
}

function publicUser(id: string) {
  const u = users.find((x) => x.id === id);
  if (!u) return null;
  return { id: u.id, email: u.email, name: u.name, orgName: u.orgName };
}

app.get('/health', (_req, res) => res.json({ status: 'ok', service: 'ledgerly-mobile-backend' }));

app.post('/auth/login', (req, res) => {
  const { email, password } = req.body ?? {};
  const user = users.find((u) => u.email === String(email).toLowerCase());
  if (!user || user.password !== password) {
    res.status(401).json({ error: 'invalid credentials' });
    return;
  }
  res.json({
    token: sign(user.id, '1h'),
    refreshToken: sign(user.id, '30d'),
    user: publicUser(user.id),
  });
});

app.get('/me', requireAuth, (req, res) => {
  const user = publicUser(uid(req));
  if (!user) {
    res.status(404).json({ error: 'not found' });
    return;
  }
  res.json(user);
});

app.get('/invoices', requireAuth, (req, res) => {
  res.json({ items: invoices.filter((i) => i.userId === uid(req)) });
});

app.get('/invoices/:id', requireAuth, (req, res) => {
  const inv = invoices.find((i) => i.id === req.params.id && i.userId === uid(req));
  if (!inv) {
    res.status(404).json({ error: 'not found' });
    return;
  }
  res.json(inv);
});

app.get('/expenses', requireAuth, (req, res) => {
  res.json({ items: expenses.filter((e) => e.userId === uid(req)) });
});

app.get('/notifications', requireAuth, (req, res) => {
  res.json({ items: notifications.filter((n) => n.userId === uid(req)) });
});

app.post('/auth/password/reset-request', (req, res) => {
  const { email } = req.body ?? {};
  const user = users.find((u) => u.email === String(email).toLowerCase());
  // Always respond the same way; only emit a link when the account exists.
  if (user) {
    const token = sign(user.id, '15m');
    const link = `${APP_URL}reset?token=${token}`;
    // In a real app this is emailed; here we log it so the flow can be exercised.
    console.log(`[reset] ${user.email} -> ${link}`);
  }
  res.json({ ok: true });
});

app.get('/help', (_req, res) => {
  res.set('Content-Type', 'text/html');
  res.send(
    `<!doctype html><html><head><meta name="viewport" content="width=device-width, initial-scale=1">` +
      `<title>Ledgerly Help</title></head><body style="font-family:sans-serif;padding:16px">` +
      `<h2>Ledgerly Help Center</h2>` +
      `<p>Welcome to Ledgerly Mobile. Browse invoices and expenses, and manage your account from Settings.</p>` +
      `<ul><li>Sign in with your Ledgerly credentials.</li><li>Pull to refresh any list.</li>` +
      `<li>Enable biometric unlock in Settings.</li></ul></body></html>`
  );
});

app.listen(PORT, () => console.log(`Ledgerly Mobile backend listening on :${PORT}`));
