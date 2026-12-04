// Lobby board for "same Wi-Fi" discovery (Vercel serverless function).
// Hosts post their lobby every few seconds; people on the same public IP see it in the list.
// NOTE: kept in memory (best effort). Add a Vercel KV / Upstash Redis later if the list ever flickers.
const store = globalThis.__mmRooms || (globalThis.__mmRooms = new Map());
const TTL = 20000;
function net(req) {
  let ip = String((req.headers['x-forwarded-for'] || (req.socket && req.socket.remoteAddress) || '')).split(',')[0].trim();
  if (ip.includes(':')) { // IPv6: devices on one Wi-Fi share the /64 prefix
    const parts = ip.split(':'); return parts.slice(0, 4).join(':');
  }
  return ip;
}
function body(req) {
  if (req.body && typeof req.body === 'object') return req.body;
  try { return JSON.parse(req.body || '{}'); } catch (e) { return {}; }
}
module.exports = (req, res) => {
  res.setHeader('Cache-Control', 'no-store'); res.setHeader('Content-Type', 'application/json');
  const now = Date.now(); for (const [k, v] of store) if (now - v.ts > TTL) store.delete(k);
  const me = net(req), url = new URL(req.url, 'http://x');
  if (url.searchParams.get('del')) { const c = String(url.searchParams.get('del')).toUpperCase(); const r = store.get(c); if (r && r.ip === me) store.delete(c); return res.end('{"ok":true}'); }
  if (req.method === 'POST') {
    const b = body(req), code = String(b.code || '').toUpperCase().replace(/[^A-Z]/g, '').slice(0, 4);
    if (code.length !== 4) { res.statusCode = 400; return res.end('{"error":"code"}'); }
    store.set(code, { code, name: String(b.name || 'Lobby').replace(/[^\p{L}\p{N} _.\-]/gu, '').slice(0, 14), players: Math.max(0, Math.min(16, +b.players || 0)), max: Math.max(2, Math.min(16, +b.max || 12)), ip: me, ts: now });
    return res.end('{"ok":true}');
  }
  const rooms = [...store.values()].filter(r => r.ip === me).map(({ code, name, players, max }) => ({ code, name, players, max }));
  res.end(JSON.stringify({ rooms }));
};
