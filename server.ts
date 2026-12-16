import express from 'express';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import dns from 'node:dns/promises';
import net from 'node:net';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const PORT = Number(process.env.PORT || 3000);
const MAX_HOSTS_BYTES = 15 * 1024 * 1024;

function isPrivateIp(ip: string): boolean {
  if (net.isIPv4(ip)) {
    const parts = ip.split('.').map(Number);
    if (parts.length !== 4 || parts.some((n) => Number.isNaN(n))) return true;
    const [a, b] = parts;
    if (a === 10 || a === 127 || a === 0) return true;
    if (a === 169 && b === 254) return true;
    if (a === 172 && b >= 16 && b <= 31) return true;
    if (a === 192 && b === 168) return true;
    if (a === 100 && b >= 64 && b <= 127) return true;
    return false;
  }
  const lower = ip.toLowerCase();
  return (
    lower === '::1' ||
    lower === '::' ||
    lower.startsWith('fc') ||
    lower.startsWith('fd') ||
    lower.startsWith('fe80')
  );
}

async function validateExternalHttpsUrl(rawUrl: string): Promise<URL> {
  const parsed = new URL(rawUrl);
  if (parsed.protocol !== 'https:') {
    throw new Error('Only HTTPS hosts URLs are supported');
  }
  const host = parsed.hostname.toLowerCase();
  if (
    host === 'localhost' ||
    host.endsWith('.local') ||
    host.endsWith('.internal') ||
    host === 'metadata.google.internal'
  ) {
    throw new Error('Local or internal hostnames are not permitted');
  }
  if (net.isIP(host) && isPrivateIp(host)) {
    throw new Error('Private IP addresses are not permitted');
  }
  try {
    const resolved = await dns.lookup(host, { all: true });
    if (resolved.some((entry) => isPrivateIp(entry.address))) {
      throw new Error('Resolved address is private');
    }
  } catch (err) {
    if (err instanceof Error && err.message.includes('private')) {
      throw err;
    }
  }
  return parsed;
}

async function startServer() {
  const app = express();
  app.use(express.json());

  app.get('/api/health', (_req, res) => {
    res.json({ status: 'ok', service: 'NoAdseva' });
  });

  app.get('/api/fetch-hosts', async (req, res) => {
    const rawUrl = typeof req.query.url === 'string' ? req.query.url.trim() : '';
    if (!rawUrl) {
      res.status(400).json({ error: 'Missing url parameter' });
      return;
    }

    try {
      const targetUrl = await validateExternalHttpsUrl(rawUrl);
      const controller = new AbortController();
      const timeout = setTimeout(() => controller.abort(), 12000);

      try {
        const upstream = await fetch(targetUrl.toString(), {
          signal: controller.signal,
          headers: {
            'User-Agent': 'NoAdseva-Web/1.0',
            Accept: 'text/plain, */*',
          },
          redirect: 'follow',
        });

        if (!upstream.ok) {
          res.status(upstream.status).json({ error: `HTTP ${upstream.status}` });
          return;
        }

        const contentLengthHeader = upstream.headers.get('content-length');
        if (contentLengthHeader && Number(contentLengthHeader) > MAX_HOSTS_BYTES) {
          res.status(413).json({ error: 'Hosts file exceeds 15MB limit' });
          return;
        }

        const text = await upstream.text();
        if (Buffer.byteLength(text, 'utf8') > MAX_HOSTS_BYTES) {
          res.status(413).json({ error: 'Hosts file exceeds 15MB limit' });
          return;
        }

        res.type('text/plain; charset=utf-8').send(text);
      } finally {
        clearTimeout(timeout);
      }
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Unable to fetch hosts list';
      res.status(502).json({ error: message });
    }
  });

  app.get('/api/doh-resolve', async (req, res) => {
    const domain = typeof req.query.domain === 'string' ? req.query.domain.trim().toLowerCase() : '';
    const provider = typeof req.query.provider === 'string' ? req.query.provider : 'cloudflare';
    if (!domain || !/^[a-z0-9.-]+\.[a-z]{2,}$/i.test(domain)) {
      res.status(400).json({ error: 'Invalid domain' });
      return;
    }

    const endpointMap: Record<string, string> = {
      cloudflare: `https://cloudflare-dns.com/dns-query?name=${encodeURIComponent(domain)}&type=A`,
      quad9: `https://dns.quad9.net:5053/dns-query?name=${encodeURIComponent(domain)}&type=A`,
      adguard: `https://dns.adguard-dns.com/resolve?name=${encodeURIComponent(domain)}&type=A`,
      google: `https://dns.google/resolve?name=${encodeURIComponent(domain)}&type=A`,
    };
    const url = endpointMap[provider] || endpointMap.cloudflare;
    const start = Date.now();
    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), 4500);

    try {
      const upstream = await fetch(url, {
        signal: controller.signal,
        headers: { Accept: 'application/dns-json' },
      });
      const latencyMs = Math.max(1, Date.now() - start);
      if (!upstream.ok) {
        res.status(502).json({ error: `Upstream HTTP ${upstream.status}`, latencyMs });
        return;
      }
      const data = (await upstream.json()) as {
        Status?: number;
        Answer?: Array<{ data?: string; TTL?: number }>;
      };
      res.json({
        status: data.Status ?? 0,
        latencyMs,
        answers: (data.Answer ?? []).slice(0, 4).map((a) => ({
          ip: a.data ?? '',
          ttl: a.TTL ?? 0,
        })),
      });
    } catch {
      res.json({ status: -1, latencyMs: Math.max(1, Date.now() - start), answers: [] });
    } finally {
      clearTimeout(timeout);
    }
  });

  if (process.env.NODE_ENV !== 'production') {
    const { createServer: createViteServer } = await import('vite');
    const vite = await createViteServer({
      server: { middlewareMode: true },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  } else {
    const distDir = path.join(__dirname, 'dist');
    app.use(express.static(distDir));
    app.get('/{*path}', (_req, res) => {
      res.sendFile(path.join(distDir, 'index.html'));
    });
  }

  app.listen(PORT, '0.0.0.0', () => {
    console.log(`NoAdseva server running on http://0.0.0.0:${PORT}`);
  });
}

startServer().catch((err) => {
  console.error('Failed to start server:', err);
  process.exit(1);
});
