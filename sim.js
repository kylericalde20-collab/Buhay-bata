'use strict';
/* MALAYANG MUNDO - the game simulation (pure JS, no Node-only APIs).
   Runs inside the Node host (server.js, LAN) AND inside a browser tab (online host via WebRTC). */
(function (root) {
function MMSim(cfg) {
cfg = cfg || {};
const MAX = Math.max(2, Math.min(16, +cfg.max || 12));
const BOT_FILL = cfg.bots === undefined ? 8 : Math.max(0, +cfg.bots);
const ROUND = +cfg.round || 300, WIN_SCORE = +cfg.win || 250;
const T = 32, W = 44, H = 32, DT = 0.05, SPEED = 112;
const TEAMS = [
  { n: 'KAMATIS', c: '#d93a2b', land: 'Kuta Kamatis' }, { n: 'DAGAT', c: '#2d7be0', land: 'Kuta Dagat' },
  { n: 'PALAY', c: '#2f8f4e', land: 'Kuta Palay' }, { n: 'MANGGA', c: '#f9b934', land: 'Kuta Mangga' }];
const COST = { b: 10, t: 15, d: 30 }, HP = { b: 6, t: 1, d: 4 }, MAXSTRUCT = 16;
const BOTNAMES = ['Jun', 'Bebot', 'Tolits', 'Mang Kanor', 'Ate Joy', 'Totoy', 'Dodong', 'Inday', 'Pedring', 'Nene', 'Boyet', 'Ningning', 'Kuya Rey', 'Bunso'];

/* ---------------- map ---------------- */
function rng(a) { return () => { a |= 0; a = a + 0x6D2B79F5 | 0; let t = Math.imul(a ^ a >>> 15, 1 | a); t = t + Math.imul(t ^ t >>> 7, 61 | t) ^ t; return ((t ^ t >>> 14) >>> 0) / 4294967296; }; }
const LANDS = [];
for (let i = 0; i < 4; i++) {
  const x0 = i % 2 === 0 ? 1 : 31, y0 = i < 2 ? 1 : 22, x1 = x0 + 11, y1 = y0 + 8;
  LANDS.push({ i, x0, y0, x1, y1, fx: (x0 + x1 + 1) * T / 2, fy: (y0 + y1 + 1) * T / 2,
    sx: ((i % 2 === 0 ? x0 + 2 : x1 - 2) + .5) * T, sy: ((i < 2 ? y0 + 2 : y1 - 2) + .5) * T,
    owner: i, prog: 0, cap: -1 });
}
let GRID; // array of strings-of-chars via Uint8 codes
function solidCh(c) { return c === '#' || c === 'T' || c === '~'; }
function buildMap(seed) {
  const g = []; for (let y = 0; y < H; y++) g.push(new Array(W).fill('.'));
  const R = rng(seed);
  for (const L of LANDS) {
    for (let y = L.y0; y <= L.y1; y++) for (let x = L.x0; x <= L.x1; x++) g[y][x] = (x === L.x0 || x === L.x1 || y === L.y0 || y === L.y1) ? '#' : 'f';
    const cx = (L.x0 + L.x1) >> 1, cy = (L.y0 + L.y1) >> 1;
    const hy = L.i < 2 ? L.y1 : L.y0, vx = L.i % 2 === 0 ? L.x1 : L.x0;
    for (let k = 0; k < 2; k++) { g[hy][cx + k] = 'f'; g[cy + k][vx] = 'f'; }
    L.gates = [[cx, hy], [cx + 1, hy], [vx, cy], [vx, cy + 1]];
  }
  const road = (x0, y0, x1, y1) => { for (let y = y0; y <= y1; y++) for (let x = x0; x <= x1; x++) if (g[y][x] === '.') g[y][x] = 'p'; };
  road(13, 5, 30, 6); road(13, 26, 30, 27); road(6, 10, 7, 21); road(36, 10, 37, 21);
  road(13, 15, 30, 16); road(21, 5, 22, 27);
  road(12, 5, 12, 6); // (gate stubs are inside walls; harmless)
  for (let y = 14; y <= 17; y++) for (let x = 20; x <= 23; x++) g[y][x] = '~';
  for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) {
    const edge = x === 0 || y === 0 || x === W - 1 || y === H - 1;
    if (edge) { g[y][x] = 'T'; continue; }
    if (g[y][x] === '.' && R() < 0.085) {
      let near = false; for (const L of LANDS) if (x >= L.x0 - 1 && x <= L.x1 + 1 && y >= L.y0 - 1 && y <= L.y1 + 1) near = true;
      if (!near) g[y][x] = 'T';
    }
  }
  return g.map(r => r.join(''));
}
function bfs(g, tx, ty) {
  const d = new Int16Array(W * H).fill(-1), q = [ty * W + tx]; d[q[0]] = 0;
  for (let h = 0; h < q.length; h++) {
    const c = q[h], x = c % W, y = (c / W) | 0;
    for (const [dx, dy] of [[1, 0], [-1, 0], [0, 1], [0, -1]]) {
      const nx = x + dx, ny = y + dy; if (nx < 0 || ny < 0 || nx >= W || ny >= H) continue;
      if (solidCh(g[ny][nx]) || d[ny * W + nx] >= 0) continue; d[ny * W + nx] = d[c] + 1; q.push(ny * W + nx);
    }
  }
  return d;
}
let FLOW = [];
for (let seed = 7; ; seed++) {
  GRID = buildMap(seed); FLOW = LANDS.map(L => bfs(GRID, (L.fx / T) | 0, (L.fy / T) | 0));
  if (LANDS.every(L => FLOW[0][((L.fy / T) | 0) * W + ((L.fx / T) | 0)] >= 0)) break;
}
const tileAt = (tx, ty) => (tx < 0 || ty < 0 || tx >= W || ty >= H) ? 'T' : GRID[ty][tx];

/* ---------------- state ---------------- */
let players = new Map(), nextId = 1, structs = new Map(), coins = [], tick = 0, nextCoin = 0;
let phase = 'lobby', cnt = null, roundT = ROUND, endT = 0, scores = [0, 0, 0, 0], winner = -1, accScore = 0, resultRows = [];
let events = [];   // broadcast events this tick
const key = (tx, ty) => ty * W + tx;

function teamCount(t) { let n = 0; for (const p of players.values()) if (p.team === t) n++; return n; }
function humans() { let n = 0; for (const p of players.values()) if (!p.bot) n++; return n; }
function landOf(tx, ty) { for (const L of LANDS) if (tx > L.x0 && tx < L.x1 && ty > L.y0 && ty < L.y1) return L; return null; }
function ownedBy(t) { return LANDS.filter(L => L.owner === t).length; }
function say(m, c, snd) { events.push({ t: 'ev', m, c: c ?? -1, snd: snd || '' }); }
function whisper(p, m) { if (p.ws) send(p.ws, { t: 'ev', m, c: -1, snd: 'no' }); }

function addPlayer(opts) {
  let team = opts.team;
  if (!(team >= 0 && team < 4)) team = -1;
  const counts = [0, 1, 2, 3].map(teamCount), min = Math.min(...counts);
  if (team < 0 || counts[team] > min + 1) team = counts.indexOf(min);
  const L = LANDS[team];
  const p = { id: nextId++, ws: opts.ws || null, bot: !!opts.bot, name: opts.name, ch: opts.ch, lk: opts.lk || '', team, x: L.sx, y: L.sy, dir: 0, ix: 0, iy: 0,
    out: 0, inv: 2.5, trap: 0, cd: 0, coins: 30, tags: 0, caps: 0, acc: 0, tagAnim: 0, role: Math.random() < .34 ? 'def' : 'atk', tgt: -1, thinkT: 0, buildT: 5 + Math.random() * 10 };
  if (phase === 'lobby') lobbySpot(p);
  players.set(p.id, p); return p;
}
function removePlayer(p) { players.delete(p.id); }
function rebalanceBots() {
  const hu = humans(); const want = phase === 'lobby' ? 0 : Math.max(0, BOT_FILL - hu);
  let bots = [...players.values()].filter(p => p.bot);
  while (bots.length > want) { const b = bots.pop(); removePlayer(b); }
  while (bots.length < want && players.size < 16) {
    const counts = [0, 1, 2, 3].map(teamCount);
    const b = addPlayer({ bot: true, name: BOTNAMES[(nextId + bots.length) % BOTNAMES.length], ch: ['player', 'kim', 'khate', 'joem', 'cess', 'kyle', 'jose'][(nextId * 3) % 7], team: counts.indexOf(Math.min(...counts)) });
    bots.push(b);
  }
}

const LB = { x0: 70, x1: 570, y0: 160, y1: 380, benches: [[90, 150, 215, 182], [425, 150, 550, 182]] };
function lobbyBlocked(x, y) {
  if (x - 7 < LB.x0 || x + 7 > LB.x1 || y - 4 < LB.y0 || y + 8 > LB.y1) return true;
  for (const b of LB.benches) if (x + 7 > b[0] && x - 7 < b[2] && y + 8 > b[1] && y - 4 < b[3]) return true;
  return false;
}
function lobbySpot(p) { p.x = 230 + Math.random() * 180; p.y = 250 + Math.random() * 110; p.out = 0; p.trap = 0; p.inv = 0; p.dir = 0; }
function blocked(x, y, team) {
  if (phase === 'lobby') return lobbyBlocked(x, y);
  const r = 7, x0 = Math.floor((x - r) / T), x1 = Math.floor((x + r) / T), y0 = Math.floor((y - r + 2) / T), y1 = Math.floor((y + r + 2) / T);
  for (let ty = y0; ty <= y1; ty++) for (let tx = x0; tx <= x1; tx++) {
    if (solidCh(tileAt(tx, ty))) return true;
    const s = structs.get(key(tx, ty)); if (s && s.k === 'b' && s.team !== team) return true;
  }
  return false;
}
const DIRV = [[0, 1], [0, -1], [-1, 0], [1, 0]];

function resetRound() {
  structs.clear(); coins = []; scores = [0, 0, 0, 0]; phase = 'play'; roundT = ROUND; winner = -1;
  for (const L of LANDS) { L.owner = L.i; L.prog = 0; L.cap = -1; }
  for (const p of players.values()) { const L = LANDS[p.team]; p.x = L.sx; p.y = L.sy; p.out = 0; p.inv = 2.5; p.trap = 0; p.coins = 30; p.tags = 0; p.caps = 0; p.cd = 0; }
  say('Bagong laro! Sakupin ang mga kuta!', -1, 'start');
}

function tryBuild(p, k, tx, ty) {
  const L = landOf(tx, ty);
  if (p.out > 0) return 'Taya ka pa.';
  if (!L || L.owner !== p.team) return 'Humarap sa bakanteng sahig sa loob ng sarili mong kuta.';
  if (solidCh(tileAt(tx, ty)) || structs.has(key(tx, ty))) return 'May nakaharang na.';
  if (p.coins < COST[k]) return 'Kulang ang barya.';
  const cx = (tx + .5) * T, cy = (ty + .5) * T;
  if (Math.hypot(cx - L.fx, cy - L.fy) < 40) return 'Huwag sa watawat.';
  let n = 0; for (const s of structs.values()) if (s.land === L.i) n++;
  if (n >= MAXSTRUCT) return 'Puno na ang depensa.';
  for (const q of players.values()) if (!q.out && Math.abs(q.x - cx) < 20 && Math.abs(q.y - cy) < 20 && k !== 't') return 'May nakatayo.';
  p.coins -= COST[k];
  structs.set(key(tx, ty), { id: key(tx, ty), k, team: p.team, tx, ty, hp: HP[k], cool: 0, land: L.i });
  return '';
}

function tag(p) {
  if (phase !== 'play') return;
  if (p.out > 0 || p.cd > 0 || p.trap < 0) return;
  p.cd = 0.7; p.tagAnim = 0.25;
  const f = DIRV[p.dir]; let best = null, bd = 46;
  for (const q of players.values()) {
    if (q.team === p.team || q.out > 0 || q.inv > 0) continue;
    const dx = q.x - p.x, dy = q.y - p.y, d = Math.hypot(dx, dy);
    if (d < bd && (d < 22 || dx * f[0] + dy * f[1] > 0)) { best = q; bd = d; }
  }
  if (best) {
    best.out = 3; best.trap = 0; p.tags++; p.coins += 8;
    say(`${p.name} ay tinampal si ${best.name}!`, p.team, 'tag'); return;
  }
  // otherwise hit an enemy structure in front
  const px = p.x + f[0] * 26, py = p.y + f[1] * 26, tx = Math.floor(px / T), ty = Math.floor(py / T);
  for (const [ax, ay] of [[tx, ty], [Math.floor(p.x / T), Math.floor(p.y / T)]]) {
    const s = structs.get(key(ax, ay));
    if (s && s.team !== p.team && s.k !== 't') { s.hp--; events.push({ t: 'ev', m: '', c: -1, snd: 'hit' });
      if (s.hp <= 0) { structs.delete(s.id); p.coins += 4; say(`${p.name} ay sumira ng ${s.k === 'b' ? 'barikada' : 'asong bantay'}!`, p.team, 'break'); } return; }
  }
}

function botThink(b) {
  b.ix = b.iy = 0; if (b.out > 0 || b.trap > 0) return;
  const mine = LANDS[b.team];
  // enemy nearby -> chase and tag
  let near = null, nd = 110;
  for (const q of players.values()) if (q.team !== b.team && q.out <= 0 && q.inv <= 0) { const d = Math.hypot(q.x - b.x, q.y - b.y); if (d < nd) { nd = d; near = q; } }
  let tx = null, ty = null;
  if (near && (b.role === 'def' || nd < 80)) {
    tx = near.x; ty = near.y; if (nd < 34) { const dx = near.x - b.x, dy = near.y - b.y; b.dir = Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 3 : 2) : (dy > 0 ? 0 : 1); tag(b); }
  } else {
    let L = null;
    if (b.role === 'atk') {
      if (b.tgt < 0 || LANDS[b.tgt].owner === b.team || Math.random() < 0.002) {
        const opts = LANDS.filter(l => l.owner !== b.team); b.tgt = opts.length ? opts[(Math.random() * opts.length) | 0].i : -1;
      }
      if (b.tgt >= 0) L = LANDS[b.tgt];
    }
    if (!L) { // defend: hover around any owned land that is being attacked, else home flag
      const own = LANDS.filter(l => l.owner === b.team).sort((a, c) => (c.prog > 0) - (a.prog > 0));
      L = own[0] || mine;
    }
    const d = Math.hypot(L.fx - b.x, L.fy - b.y);
    if (d > 36) {
      const ctx = (b.x / T) | 0, cty = (b.y / T) | 0, f = FLOW[L.i], cur = f[cty * W + ctx];
      let bestv = cur < 0 ? 1e9 : cur, bt = null;
      for (const [dx, dy] of [[1, 0], [-1, 0], [0, 1], [0, -1], [1, 1], [1, -1], [-1, 1], [-1, -1]]) {
        const nx = ctx + dx, ny = cty + dy; if (nx < 0 || ny < 0 || nx >= W || ny >= H) continue;
        const v = f[ny * W + nx]; if (v < 0) continue;
        if (dx && dy && (f[cty * W + nx] < 0 || f[ny * W + ctx] < 0)) continue;
        if (v < bestv) { bestv = v; bt = [nx, ny]; }
      }
      if (bt) { tx = (bt[0] + .5) * T; ty = (bt[1] + .5) * T; } else { tx = L.fx; ty = L.fy; }
      // wall of enemy barikada ahead? chew through it
      const f2 = DIRV[b.dir], s = structs.get(key(Math.floor((b.x + f2[0] * 22) / T), Math.floor((b.y + f2[1] * 22) / T)));
      if (s && s.team !== b.team && s.k === 'b') tag(b);
    } else { tx = L.fx + Math.sin(tick / 20 + b.id) * 30; ty = L.fy + Math.cos(tick / 25 + b.id) * 30; }
  }
  if (tx !== null) { const dx = tx - b.x, dy = ty - b.y, d = Math.hypot(dx, dy) || 1; if (d > 5) { b.ix = dx / d; b.iy = dy / d; } }
  // build defenses at the gates of home land
  b.buildT -= DT;
  if (b.buildT <= 0 && b.coins >= 15 && LANDS[b.team].owner === b.team) {
    b.buildT = 8 + Math.random() * 10; const L = mine, cand = [];
    for (const g of L.gates) { const ix = g[0] === L.x0 ? g[0] + 1 : g[0] === L.x1 ? g[0] - 1 : g[0], iy = g[1] === L.y0 ? g[1] + 1 : g[1] === L.y1 ? g[1] - 1 : g[1]; cand.push([ix, iy]); }
    const pick = cand[(Math.random() * cand.length) | 0], k = b.coins >= 30 && Math.random() < .4 ? 'd' : (Math.random() < .5 ? 'b' : 't');
    // teleport-free: only build if standing in the land
    if (landOf(Math.floor(b.x / T), Math.floor(b.y / T)) === L) { tryBuild(b, k, pick[0], pick[1]); }
  }
}

function movePlayer(p) {
  if (p.trap > 0) { p.trap -= DT; return; }
  if (p.ix || p.iy) {
    let ix = p.ix, iy = p.iy; const m = Math.hypot(ix, iy); if (m > 1) { ix /= m; iy /= m; }
    const nx = p.x + ix * SPEED * DT, ny = p.y + iy * SPEED * DT;
    if (!blocked(nx, p.y, p.team)) p.x = nx; if (!blocked(p.x, ny, p.team)) p.y = ny;
    if (Math.abs(ix) > .1 || Math.abs(iy) > .1) p.dir = Math.abs(ix) > Math.abs(iy) ? (ix > 0 ? 3 : 2) : (iy > 0 ? 0 : 1);
  }
}
function goLobby() {
  phase = 'lobby'; cnt = null; structs.clear(); coins = [];
  for (const p of [...players.values()]) { if (p.bot) removePlayer(p); else lobbySpot(p); }
  for (const L of LANDS) { L.owner = L.i; L.prog = 0; L.cap = -1; }
}
function startGame() { phase = 'play'; cnt = null; rebalanceBots(); resetRound(); }
function step() {
  tick++;
  if (phase === 'lobby') {
    for (const p of players.values()) { p.tagAnim = 0; movePlayer(p); }
    if (cnt !== null) { cnt -= DT; if (cnt <= 0) startGame(); }
    return;
  }
  if (phase === 'end') { endT -= DT; if (endT <= 0) goLobby(); return; }
  roundT -= DT;
  // coins on the ground
  nextCoin -= DT;
  if (nextCoin <= 0 && coins.length < 14) {
    nextCoin = 1.5;
    for (let n = 0; n < 12; n++) { const tx = 1 + ((Math.random() * (W - 2)) | 0), ty = 1 + ((Math.random() * (H - 2)) | 0); if (!solidCh(tileAt(tx, ty)) && !landOf(tx, ty)) { coins.push([Math.round((tx + .5) * T), Math.round((ty + .5) * T)]); break; } }
  }
  for (const p of players.values()) {
    if (p.bot) { p.thinkT -= DT; if (p.thinkT <= 0) { p.thinkT = 0.1; botThink(p); } }
    p.cd = Math.max(0, p.cd - DT); p.inv = Math.max(0, p.inv - DT); p.tagAnim = Math.max(0, p.tagAnim - DT);
    if (p.out > 0) { p.out -= DT; if (p.out <= 0) { p.out = 0; const L = LANDS[p.team]; p.x = L.sx; p.y = L.sy; p.inv = 2.5; p.trap = 0; } continue; }
    movePlayer(p);
    // income
    p.acc += DT * (0.35 + 0.3 * ownedBy(p.team)); if (p.acc >= 1) { const n = p.acc | 0; p.coins += n; p.acc -= n; }
    for (let i = coins.length - 1; i >= 0; i--) if (Math.abs(coins[i][0] - p.x) < 16 && Math.abs(coins[i][1] - p.y) < 16) { coins.splice(i, 1); p.coins += 5; if (p.ws) send(p.ws, { t: 'ev', m: '', c: -1, snd: 'coin' }); }
    p.coins = Math.min(p.coins, 999);
  }
  // structures
  for (const s of [...structs.values()]) {
    if (s.k === 't') {
      for (const q of players.values()) if (q.team !== s.team && q.out <= 0 && q.inv <= 0 && Math.hypot(q.x - (s.tx + .5) * T, q.y - (s.ty + .5) * T) < 15) {
        q.trap = 3; structs.delete(s.id); say(`${q.name} ay nabitag!`, s.team, 'trap'); break;
      }
    } else if (s.k === 'd') {
      s.cool = Math.max(0, s.cool - DT);
      if (s.cool <= 0) for (const q of players.values()) if (q.team !== s.team && q.out <= 0 && q.inv <= 0 && Math.hypot(q.x - (s.tx + .5) * T, q.y - (s.ty + .5) * T) < 56) {
        q.out = 3; q.trap = 0; s.cool = 2.5; say(`Kinagat ng aso si ${q.name}!`, s.team, 'bite'); break;
      }
    }
  }
  // flags
  for (const L of LANDS) {
    const att = [0, 0, 0, 0]; let def = 0;
    for (const q of players.values()) if (q.out <= 0 && Math.hypot(q.x - L.fx, q.y - L.fy) < 64) { if (q.team === L.owner) def++; else att[q.team]++; }
    const teamsHere = att.map((n, t) => n ? t : -1).filter(t => t >= 0);
    if (def > 0) { L.prog = Math.max(0, L.prog - 20 * DT); }
    else if (teamsHere.length === 1) {
      const t = teamsHere[0], n = Math.min(3, att[t]), rate = 16.7 * (1 + 0.35 * (n - 1));
      if (L.cap !== t && L.prog > 0) L.prog = Math.max(0, L.prog - rate * 1.5 * DT); else { L.cap = t; L.prog += rate * DT; }
      if (L.prog >= 100) {
        const old = L.owner; L.owner = t; L.prog = 0; L.cap = -1;
        for (const s of [...structs.values()]) if (s.land === L.i) structs.delete(s.id);
        for (const q of players.values()) if (q.team === t && q.out <= 0 && Math.hypot(q.x - L.fx, q.y - L.fy) < 64) { q.coins += 25; q.caps++; }
        say(`${TEAMS[t].n} ay nakuha ang ${TEAMS[L.i].land} mula sa ${TEAMS[old].n}!`, t, 'cap');
      }
    } else if (teamsHere.length === 0) L.prog = Math.max(0, L.prog - 15 * DT);
    if (L.prog <= 0) L.cap = -1;
  }
  // score
  accScore += DT; if (accScore >= 1) { accScore -= 1; for (const L of LANDS) scores[L.owner]++; }
  const top = Math.max(...scores);
  if (roundT <= 0 || top >= WIN_SCORE) {
    phase = 'end'; endT = 14; winner = scores.indexOf(top); const tied = scores.filter(s => s === top).length > 1;
    if (tied) winner = -1;
    resultRows = [...players.values()].filter(p => !p.bot || true).map(p => ({ n: p.name, t: p.team, tags: p.tags, caps: p.caps })).sort((a, b) => (b.caps * 5 + b.tags) - (a.caps * 5 + a.tags)).slice(0, 8);
    say(winner >= 0 ? `Panalo ang ${TEAMS[winner].n}!` : 'Tabla ang laro!', winner, 'win');
  }
}
function send(ws, o) { if (ws.dead) return; try { ws.out(o); } catch (e) { } }
function clean(s, n) { return String(s || '').replace(/[^\p{L}\p{N} _.\-!]/gu, '').trim().slice(0, n); }
const CHARS = ['player', 'kim', 'khate', 'joem', 'cess', 'kyle', 'jose'];
function onMsg(ws, s) {
  let m; try { m = JSON.parse(s); } catch (e) { return; }
  if (m.t === 'join' && !ws.p) {
    if (humans() >= MAX) { send(ws, { t: 'full' }); return; }
    // drop a bot to make room if the world is full
    const p = addPlayer({ ws, name: clean(m.name, 12) || 'Bata' + ((Math.random() * 90 + 10) | 0), ch: CHARS.includes(m.ch) ? m.ch : 'player', team: m.team, lk: String(m.lk || '').replace(/[^0-9,]/g, '').slice(0, 40) }); ws.p = p;
    rebalanceBots();
    send(ws, { t: 'w', id: p.id, team: p.team, rows: GRID, lands: LANDS.map(L => ({ x0: L.x0, y0: L.y0, x1: L.x1, y1: L.y1, fx: L.fx, fy: L.fy })), teams: TEAMS, cost: COST, win: WIN_SCORE, round: ROUND, ph: phase });
    say(`${p.name} ay sumali sa ${TEAMS[p.team].n}!`, p.team, 'join');
  } else if (ws.p) {
    const p = ws.p;
    if (m.t === 'in') { p.ix = Math.max(-1, Math.min(1, +m.x || 0)); p.iy = Math.max(-1, Math.min(1, +m.y || 0)); }
    else if (m.t === 'tag') tag(p);
    else if (m.t === 'start' && phase === 'lobby' && cnt === null) { cnt = 5; say(`${p.name} ay nagsimula ng laro!`, p.team, 'start'); }
    else if (m.t === 'build' && phase === 'play' && COST[m.k]) {
      const f = DIRV[p.dir], tx = Math.floor((p.x + f[0] * 26) / T), ty = Math.floor((p.y + f[1] * 26) / T);
      const err = tryBuild(p, m.k, tx, ty); if (err) whisper(p, err); else send(ws, { t: 'ev', m: '', c: -1, snd: 'build' });
    } else if (m.t === 'ping') send(ws, { t: 'pong', c: m.c });
  }
}
let rosterT = 0;
function broadcast() {
  const all = [...players.values()];
  const base = {
    t: 's', n: tick, ph: phase, tm: phase === 'lobby' ? (cnt === null ? -1 : Math.ceil(cnt)) : Math.max(0, Math.ceil(phase === 'play' ? roundT : endT)), hn: humans(), sc: scores, w: winner,
    ln: LANDS.map(L => [L.owner, Math.round(L.prog), L.cap]),
    p: all.map(p => [p.id, Math.round(p.x), Math.round(p.y), p.dir, p.team, (p.out > 0 ? 1 : 0) | (p.inv > 0 ? 2 : 0) | (p.trap > 0 ? 4 : 0) | (p.tagAnim > 0 ? 8 : 0), p.out > 0 ? Math.ceil(p.out) : 0]),
    c: coins,
  };
  const stBy = [0, 1, 2, 3].map(t => [...structs.values()].filter(s => s.k !== 't' || s.team === t).map(s => [s.id, s.k, s.tx, s.ty, s.hp, s.team]));
  const roster = (tick % 40 === 0 || events.length) ? all.map(p => ({ id: p.id, n: p.name, t: p.team, c: p.ch, k: p.lk, b: p.bot ? 1 : 0, tg: p.tags, cp: p.caps })) : null;
  const evs = events; events = [];
  for (const p of players.values()) if (p.ws) {
    const o = Object.assign({}, base, { st: stBy[p.team], me: { co: p.coins, cd: +p.cd.toFixed(2), tr: +p.trap.toFixed(1) } });
    if (phase === 'end') o.res = resultRows;
    if (roster) o.r = roster;
    send(p.ws, o);
    for (const e of evs) send(p.ws, e);
  }
}
function leave(ws) { if (ws.dead) return; ws.dead = true; if (ws.p) { const p = ws.p; say(`${p.name} ay umalis.`, p.team, ''); removePlayer(p); ws.p = null; if (!humans()) goLobby(); else rebalanceBots(); } }
function hello(ws) { send(ws, { t: 'hello', name: cfg.name || 'Host', lan: cfg.lan || [], port: cfg.port || 0, teams: [0, 1, 2, 3].map(teamCount), players: humans(), max: MAX, teamInfo: TEAMS, room: cfg.room || '' }); }
function sweep() { for (const p of [...players.values()]) if (p.ws && p.ws.dead) { removePlayer(p); if (!humans()) goLobby(); else rebalanceBots(); } }
rebalanceBots();
return { onMsg, leave, hello, sweep, tickAll() { step(); broadcast(); }, humans, teamCount, TEAMS, LANDS, MAX, DT, BOT_FILL, getPhase() { return phase; }, grid() { return GRID; } };
}
if (typeof module !== 'undefined' && module.exports) module.exports = MMSim; else root.MMSim = MMSim;
})(typeof self !== 'undefined' ? self : this);
