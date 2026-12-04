'use strict';
/* MALAYANG MUNDO - LAN host (no npm install needed, Node 16+).
   Serves the game page AND the WebSocket on one port, so phones only open  http://<laptop-ip>:3000  */
const dgram = require('dgram'), http = require('http'), fs = require('fs'), path = require('path'), crypto = require('crypto'), os = require('os');
const MMSim = require('./public/sim.js');
const PORT = +process.env.PORT || 3000;
const HOSTNAME = (process.env.HOST_NAME || os.hostname() || 'Host').slice(0, 16);
function lanAddrs() { const o = []; for (const list of Object.values(os.networkInterfaces())) for (const i of list || []) if (i.family === 'IPv4' && !i.internal) o.push(i); return o; }
const sim = MMSim({ max: process.env.MAX_PLAYERS, bots: process.env.BOTS, round: process.env.ROUND_SECONDS, win: process.env.WIN_SCORE, name: HOSTNAME, lan: lanAddrs().map(i => i.address), port: PORT });
const MAX = sim.MAX, BOT_FILL = sim.BOT_FILL, humans = sim.humans;

/* ---------------- networking ---------------- */
const MIME = { '.html': 'text/html; charset=utf-8', '.js': 'text/javascript', '.css': 'text/css', '.webp': 'image/webp', '.png': 'image/png', '.json': 'application/json', '.mp3': 'audio/mpeg', '.ico': 'image/x-icon', '.svg': 'image/svg+xml' };
const PUB = path.join(__dirname, 'public');
function cors(res) { res.setHeader('Access-Control-Allow-Origin', '*'); }
const server = http.createServer((req, res) => {
  let u = decodeURIComponent((req.url || '/').split('?')[0]);
  if (u === '/info') { cors(res); res.setHeader('Content-Type', 'application/json'); return res.end(JSON.stringify({ game: 'malayang-mundo', name: HOSTNAME, players: humans(), max: MAX, phase: sim.getPhase(), port: PORT, lan: lanAddrs().map(a => a.address) })); }
  if (u === '/') u = '/index.html';
  const f = path.normalize(path.join(PUB, u));
  if (!f.startsWith(PUB)) { res.writeHead(403); return res.end(); }
  fs.readFile(f, (e, d) => {
    if (e) { res.writeHead(404); return res.end('Not found'); }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(f)] || 'application/octet-stream', 'Cache-Control': 'no-cache' }); res.end(d);
  });
});
/* ---- LOCAL GAME discovery: broadcast a tiny UDP beacon every second so the Java game (and other hosts) can list this game */
const BEACON_PORT = 47777;
function startBeacon() {
  let sock; try { sock = dgram.createSocket({ type: 'udp4', reuseAddr: true }); } catch (e) { return; }
  sock.on('error', () => { }); sock.bind(0, () => {
    try { sock.setBroadcast(true); } catch (e) { }
    setInterval(() => {
      const msg = Buffer.from(`BBMM|${HOSTNAME}|${PORT}|${humans()}|${MAX}`), targets = new Set(['255.255.255.255', '127.0.0.1']);
      for (const i of lanAddrs()) { const a = i.address.split('.').map(Number), m = i.netmask.split('.').map(Number); targets.add(a.map((x, k) => (x & m[k]) | (~m[k] & 255)).join('.')); }
      for (const t of targets) sock.send(msg, BEACON_PORT, t, () => { });
    }, 1000);
  });
}
const GUID = '258EAFA5-E914-47DA-95CA-C5AB0DC85B11';
function frame(str) {
  const b = Buffer.from(str), n = b.length; let h;
  if (n < 126) { h = Buffer.from([0x81, n]); } else if (n < 65536) { h = Buffer.alloc(4); h[0] = 0x81; h[1] = 126; h.writeUInt16BE(n, 2); } else { h = Buffer.alloc(10); h[0] = 0x81; h[1] = 127; h.writeBigUInt64BE(BigInt(n), 2); }
  return Buffer.concat([h, b]);
}
function rawSend(ws, o) { if (ws.dead) return; try { ws.socket.write(frame(typeof o === 'string' ? o : JSON.stringify(o))); } catch (e) { } }
server.on('upgrade', (req, socket) => {
  const k = req.headers['sec-websocket-key']; if (!k || req.url.split('?')[0] !== '/ws') { socket.destroy(); return; }
  socket.write('HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Accept: ' + crypto.createHash('sha1').update(k + GUID).digest('base64') + '\r\n\r\n');
  socket.setNoDelay(true);
  const ws = { socket, buf: Buffer.alloc(0), dead: false, p: null, frag: null, last: Date.now() }; ws.out = o => rawSend(ws, o);
  socket.on('data', d => {
    ws.buf = Buffer.concat([ws.buf, d]);
    while (ws.buf.length >= 2) {
      const b = ws.buf, op = b[0] & 15, fin = !!(b[0] & 128), masked = !!(b[1] & 128); let len = b[1] & 127, off = 2;
      if (len === 126) { if (b.length < 4) return; len = b.readUInt16BE(2); off = 4; } else if (len === 127) { if (b.length < 10) return; len = Number(b.readBigUInt64BE(2)); off = 10; }
      if (len > 8192) { socket.destroy(); return; }
      if (b.length < off + (masked ? 4 : 0) + len) return;
      const mask = masked ? b.slice(off, off + 4) : null; if (masked) off += 4;
      const pl = Buffer.from(b.slice(off, off + len)); if (mask) for (let i = 0; i < len; i++) pl[i] ^= mask[i & 3];
      ws.buf = b.slice(off + len);
      if (op === 8) { socket.end(); return; }
      if (op === 9) { try { socket.write(Buffer.concat([Buffer.from([0x8A, len]), pl])); } catch (e) { } continue; }
      if (op === 1 || op === 0) { ws.frag = op === 1 ? pl : Buffer.concat([ws.frag || Buffer.alloc(0), pl]); if (fin) { const s = ws.frag.toString(); ws.frag = null; sim.onMsg(ws, s); } }
    }
  });
  const gone = () => sim.leave(ws);
  socket.on('close', gone); socket.on('error', gone);
  sim.hello(ws);
});
setInterval(() => sim.tickAll(), sim.DT * 1000);
setInterval(() => sim.sweep(), 5000);
server.listen(PORT, '0.0.0.0', () => {
  console.log('\n  MALAYANG MUNDO is running!\n');
  console.log('  Players on the same Wi-Fi open ONE of these on their phone/computer:');
  for (const [n, list] of Object.entries(os.networkInterfaces())) for (const i of list) if (i.family === 'IPv4' && !i.internal) console.log(`     http://${i.address}:${PORT}      (${n})`);
  console.log(`     http://localhost:${PORT}      (this computer)\n  Max ${MAX} players. ${BOT_FILL} bots fill empty spots (BOTS=0 to turn off). Ctrl+C to stop.\n`);
});
startBeacon();
setTimeout(() => { try { const lan = lanAddrs()[0]; if (lan) { console.log('  Scan with the phone camera to join:\n' + require('./public/qr.js').toAscii(`http://${lan.address}:${PORT}/`)); } } catch (e) { } }, 600);
