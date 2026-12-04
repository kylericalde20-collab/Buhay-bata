'use strict';
/* BUHAY BATA – HTML5 version. Same world/characters as the Java game, exported to images + JSON.
   Logical screen is 640x360; everything is drawn with a scale transform so text stays sharp. */
(() => {
const W = 640, H = 360;
const $ = id => document.getElementById(id);
const cv = $('cv'), ctx = cv.getContext('2d');
let S = 1, OX = 0, OY = 0;

// ------------------------------------------------------------------ constants / data
const DAY_START = 480, DAY_END = 840;           // 8:00 AM - 2:00 PM
const PTS = { task: 10, ontime: 5, win: 15, level: 20, palo: 5, late: 3, wrong: 3, loss: 5 };
const ROW = { player: 0, kim: 1, khate: 2, joem: 3, cess: 4, kyle: 5, jose: 6, reina: 7, lola: 8, lolo: 9, grace: 10, reggie: 11, nena: 12, baby: 13, lorna: 14, joy: 15, ruel: 16 };
const NAMES = { kim: 'Nanay Kim', khate: 'Khate', joem: 'Joem', cess: 'Cess', kyle: 'Kyle', jose: 'Jose', reina: 'Aling Reina', lola: 'Lola Nanay Kim', lolo: 'Lolo Jholo', grace: 'Grace', reggie: 'Manong Reggie', nena: 'Aling Nena', baby: 'Aling Baby', lorna: 'Tita Lorna', joy: 'Ate Joy', ruel: 'Mang Ruel' };
const ITEMS = ['SUKA', 'TOYO', 'ASIN', 'MANTIKA', 'ITLOG', 'ASUKAL'], PRICES = [15, 12, 8, 25, 10, 20];
const ITEMS_R = ['FISHBALL', 'KWEK-KWEK', 'ISAW', 'KIKIAM', 'BANANA CUE', 'TEMPURA'], PRICES_R = [5, 10, 12, 8, 10, 6];
const T_BUY = 0, T_SWEEP = 1, T_WATER = 2, T_FEED = 3;
const COURT = [556, 516, 448, 258];
const DL_URL = '../#download';
const openFull = () => { try { window.open(DL_URL, '_blank'); } catch (e) { location.href = DL_URL; } };
const DEMO_OK = new Set(['village', 'house']);   // web demo = first half of Kabanata 1 (Level 1 + Level 2)
const CHAPTER = ['', 'LEVEL 1: MGA UTOS NI NANAY', 'LEVEL 2: PLASA NI JOEM', 'LEVEL 3: PISO NET'];

const NPCS = [
  { key: 'lola', map: 'bukid', x: 232, y: 240, talk: [['lola', 'Naku, {name}! Nakita mo ba ang kalabaw ko? Kung saan-saan na naman nagpunta.'], ['lola', 'Pasyal ka lang dito sa bukid, apo. Mag-ingat sa putik!']] },
  { key: 'lolo', map: 'village', x: 640, y: 286, talk: [['lolo', 'Hay, ang init! Dati, walang cellphone, tumbang lata lang ang saya namin.'], ['lolo', 'Mag-aral ka, apo, pero maglaro ka rin. Balanse lang!']] },
  { key: 'grace', map: 'village', x: 300, y: 462, route: [[300, 462], [900, 462], [1500, 462], [2200, 462], [2680, 462], [2200, 462], [1500, 462], [900, 462]], talk: [['grace', 'Dyaryo! Dyaryo po! Ay, {name}, ikaw pala. Sipag ko, ano?'], ['grace', 'Kapag tapos ka na sa utos, laro tayo minsan!']] },
  { key: 'reggie', map: 'village', x: 1862, y: 566, shop: 'reggie' },
  { key: 'reina', map: 'village', x: 690, y: 246, shop: 'reina' },
  { key: 'nena', map: 'village', x: 1514, y: 402, dir: 3, gossip: ['SIS, NARINIG MO BA? SI NANAY KIM DAW, MAHILIG MAGPALO NG HANGER!', 'ANG KULIT NI KYLE, BUONG ARAW NASA BUKID NAGSISIPA!', 'SABI NI REINA, MAY BAGONG SUKA SA TINDAHAN NIYA, SIS!'] },
  { key: 'baby', map: 'village', x: 1566, y: 404, dir: 2, wait: 2.5, gossip: ['HALA, TOTOO BA \'YAN, SIS? KAWAWANG BATA!', 'OO NGA EH! PERO MAGALING NAMAN DAW SI JOSE SA JACK EN POY!', 'MAY MGA ASO RAW SA BAKURAN SA TIMOG. MAG-INGAT KAYO!'] },
  { key: 'lorna', map: 'village', x: 1716, y: 400, dir: 3, gossip: ['RUEL, NABALITAAN MO BA? NAGHAHANAP SI LOLA KIM NG KALABAW NIYA!', 'SI GRACE LAGI NA LANG NAGDADALA NG DYARYO, SIPAG NG BATANG \'YAN!', 'SI KHATE DAW, WALANG TALO SA BOXING SA PISO NET!'] },
  { key: 'ruel', map: 'village', x: 1768, y: 402, dir: 2, wait: 2.5, gossip: ['HAHAHA! ANG BILIS NG BALITA DITO SA BARANGAY MAY BITAW!', 'NAKU, ANG MGA BATA, LARO NANG LARO. TAMA NA \'YAN, MAGLINIS KAYO!', 'TUMBANG LATA SA PLASA NI JOEM, MASAYA RAW!'] },
  { key: 'joy', map: 'village', x: 2218, y: 402, dir: 0, wait: 1, gossip: ['HELLO? OO, NANDITO AKO SA LABAS. MAY CHISMIS AKO SA\'YO, BES!', 'BES, MAY KANTA RAW SA BEACH SI CESS, PATINTERO ANG HILIG!'] },
];
const FRIENDS = [
  { key: 'khate', map: 'pisonet', x: 428, y: 196 }, { key: 'joem', map: 'village', x: 800, y: 600 },
  { key: 'cess', map: 'beach', x: 640, y: 410 }, { key: 'kyle', map: 'bukid', x: 1000, y: 650 }, { key: 'jose', map: 'sapa', x: 860, y: 410 },
];
const CHAT = {
  cess: [['cess', 'Uy {name}! Dito ako sa beach, ang ganda ng hangin. Patintero tayo minsan!'], ['cess', 'Abangan ang Chapter 2: bubukas ang mga bagong mapa pagkatapos ng tatlong level.']],
  kyle: [['kyle', 'Pre {name}! Sipa tayo! Ilang sipa kaya ang kaya mo?'], ['kyle', 'Susunod na update, laro tayo sa bukid. Promise!']],
  jose: [['jose', 'Hi {name}! Dito ako sa sapa. Mahilig ako sa jack en poy, hehe.'], ['jose', 'Abangan mo ang Chapter 2 para sa mas maraming laro!']],
};

// ------------------------------------------------------------------ small helpers
const clamp = (v, a, b) => Math.max(a, Math.min(b, v));
const rnd = n => Math.floor(Math.random() * n);
const pick = a => a[rnd(a.length)];
const shuffle = a => { for (let i = a.length - 1; i > 0; i--) { const j = rnd(i + 1); [a[i], a[j]] = [a[j], a[i]]; } return a; };
const fmtTime = m => { const h = Math.floor(m / 60), mm = Math.floor(m % 60); const hh = h % 12 === 0 ? 12 : h % 12; return `${hh}:${String(mm).padStart(2, '0')} ${h >= 13 ? 'PM' : (h === 12 ? 'NN' : 'AM')}`; };
function loadImg(src) { return new Promise((res, rej) => { const i = new Image(); i.onload = () => res(i); i.onerror = () => rej(new Error('Hindi ma-load: ' + src)); i.src = src; }); }

// ------------------------------------------------------------------ audio (the real game's music + sfx, exported)
let ac = null, master = null, musicBus = null, ambBus = null, sfxBus = null, soundOn = true;
const ABUF = {}, SFXB = {}; let curTrack = '', curAmb = '', trackSrc = null, ambSrc = null, audioLoading = false, silentEl = null;
function b64buf(b) { const bin = atob(b), u = new Uint8Array(bin.length); for (let i = 0; i < bin.length; i++) u[i] = bin.charCodeAt(i); return u.buffer; }
function decode(buf) { return new Promise((res, rej) => { const p = ac.decodeAudioData(buf, res, rej); if (p && p.catch) p.catch(rej); }); }
function loadTrack(n) {
  if (ABUF[n]) return ABUF[n];
  return ABUF[n] = fetch(`data/audio/${n}.mp3`).then(r => r.arrayBuffer()).then(decode).catch(() => null);
}
function initAudio() {
  if (ac) { if (ac.state !== 'running') ac.resume(); return; }
  try {
    ac = new (window.AudioContext || window.webkitAudioContext)();
    master = ac.createGain(); master.gain.value = soundOn ? 1 : 0; master.connect(ac.destination);
    musicBus = ac.createGain(); musicBus.gain.value = 0.35; musicBus.connect(master);   // ~ -9 dB like the original
    ambBus = ac.createGain(); ambBus.gain.value = 0.16; ambBus.connect(master);
    sfxBus = ac.createGain(); sfxBus.gain.value = 0.45; sfxBus.connect(master);
    // iOS: play through the media channel so the silent switch doesn't mute us
    try { if (navigator.audioSession) navigator.audioSession.type = 'playback'; } catch (e) { }
    try { silentEl = new Audio('data:audio/wav;base64,UklGRiQAAABXQVZFZm10IBAAAAABAAEAESsAABErAAABAAgAZGF0YQAAAAA='); silentEl.loop = true; silentEl.play().catch(() => { }); } catch (e) { }
    if (!audioLoading) {
      audioLoading = true;
      fetch('data/audio/sfx.json').then(r => r.json()).then(async j => { for (const k in j) { try { SFXB[k] = await decode(b64buf(j[k])); } catch (e) { } } }).catch(() => { });
    }
    curTrack = ''; curAmb = '';
  } catch (e) { ac = null; }
}
function playSfx(n, vol = 1, rate = 1) {
  if (!ac || !soundOn || !SFXB[n]) return;
  const s = ac.createBufferSource(); s.buffer = SFXB[n]; s.playbackRate.value = rate;
  const g = ac.createGain(); g.gain.value = vol; s.connect(g); g.connect(sfxBus); s.start();
}
const SFX = {
  talk: () => playSfx('blip', 0.7), tap: () => playSfx('select'), ok: () => playSfx('ding'), bad: () => playSfx('alert'),
  hit: () => playSfx('hit'), miss: () => playSfx('back'), win: () => playSfx('win'), lose: () => playSfx('lose'),
  work: () => playSfx('scrub'), door: () => playSfx('door'),
};
function swap(kind, name) {
  const cur = kind === 'm' ? curTrack : curAmb; if (cur === name) return;
  if (kind === 'm') curTrack = name; else curAmb = name;
  const bus = kind === 'm' ? musicBus : ambBus, old = kind === 'm' ? trackSrc : ambSrc;
  if (old) { try { old.g.gain.setTargetAtTime(0, ac.currentTime, 0.25); old.s.stop(ac.currentTime + 1.2); } catch (e) { } }
  if (kind === 'm') trackSrc = null; else ambSrc = null;
  if (!name) return;
  loadTrack(name).then(buf => {
    if (!buf || !ac || (kind === 'm' ? curTrack : curAmb) !== name) return;
    const s = ac.createBufferSource(); s.buffer = buf; s.loop = true; const g = ac.createGain(); g.gain.value = 0; s.connect(g); g.connect(bus); s.start();
    g.gain.setTargetAtTime(1, ac.currentTime, 0.4);
    if (kind === 'm') trackSrc = { s, g }; else ambSrc = { s, g };
  });
}
function audioTick() {
  if (!ac) return;
  let t = 'day', amb = '';
  const id = G && G.map ? G.map.id : 'village';
  if (mode === 'ending' || mode === 'card') t = 'home';
  else if (mode === 'kite' || mode === 'scare') t = 'game';
  else if (G && G.c2 && G.c2.zone >= 1 && id === 'beach') t = 'beach';
  else if (['tumbang', 'jep', 'sipa', 'fish'].includes(mode)) t = 'game';
  else if (id === 'bukid' || id === 'sapa') t = 'bukid'; else if (id === 'jungle') t = 'jungle'; else if (id === 'beach') t = 'beach'; else if (id === 'house' || id === 'pisonet' || id === 'store') t = 'indoor';
  if (mode === 'boot' || mode === 'name') t = 'lullaby';
  if (mode === 'world' || mode === 'talk' || mode === 'menu' || mode === 'work') amb = id === 'beach' ? 'ocean' : id === 'sapa' ? 'stream' : (id === 'jungle' || id === 'bukid') ? 'birds' : '';
  swap('m', t); swap('a', amb);
}
function setSound(on) { soundOn = on; if (master) master.gain.value = on ? 1 : 0; $('snd').textContent = on ? '🔊' : '🔇'; }
document.addEventListener('visibilitychange', () => { if (!ac) return; if (document.hidden) ac.suspend(); else ac.resume(); });

// ------------------------------------------------------------------ assets
let MAPS = null, charsImg = null, dogsImg = null, caraImg = null;
const maps = {};
async function loadMap(id) {
  if (maps[id]) return maps[id];
  const d = MAPS[id];
  const [bg, props] = await Promise.all([loadImg(`data/${id}_bg.webp`), loadImg(`data/${id}_props.webp`)]);
  const m = Object.assign({ id, bg, atlas: props }, d);
  if (d.block) { const gw = Math.ceil(d.w / 8), gh = Math.ceil(d.h / 8); m.gw = gw; m.grid = new Uint8Array(gw * gh); for (const [r, c0, c1] of d.block) for (let c = c0; c <= c1; c++) m.grid[r * gw + c] = 1; }
  maps[id] = m; return m;
}
async function loadCore(onProgress) {
  const r = await fetch('data/maps.json'); MAPS = await r.json(); onProgress(0.2);
  charsImg = await loadImg('data/chars.webp'); onProgress(0.45);
  loadImg('data/dogs.webp').then(i => { dogsImg = i; }).catch(() => { }); loadImg('data/carabao.webp').then(i => { caraImg = i; }).catch(() => { });
  await loadMap('village'); onProgress(0.85);
  await loadMap('house'); onProgress(1);
}

// ------------------------------------------------------------------ state
let G = null;            // the game
let mode = 'boot';       // boot | world | talk | menu | work | tumbang | jep | ending | trans
let frame = 0, last = 0;
const keys = new Set(); const vk = { up: false, down: false, left: false, right: false, ax: 0, ay: 0 };
let actQueued = false;
const toast = { t: 0, s: '', good: true };
let banner = { t: 0, s: '' };
let shake = 0, flash = 0, flashCol = '255,255,255';
let trans = null;        // fade transition {t, mid, done}
let talk = null, menu = null, work = null, tl = null, jep = null, ending = null, sp = null, fs = null;

function newGame(name) {
  G = {
    name: (name || 'JUAN').toUpperCase(), mapId: 'village', map: maps.village,
    me: { x: 190, y: 440, dir: 0, walk: 0, moving: false }, minutes: DAY_START, score: 0, tasksDone: 0, palo: 0, wins: 0, losses: 0,
    stamina: 100, level: 1, levelDone: [false, false, false, false, false], dogs: [], dogChase: false, dogT: 0, dogEvents: 0, cq: 0, carabao: null, seenJungle: false, task: null, pool: shuffle([T_BUY, T_SWEEP, T_WATER, T_FEED]), step: 'goKim', met: false, lockCool: 0, hint: '',
    npcs: NPCS.map(n => ({ ...n, dir: n.dir || 0, walk: 0, moving: false, ri: 0, wait: n.wait || 0, bubble: '', bubbleT: 0, gi: 0, bx: n.x, by: n.y })),
    friends: FRIENDS.map(f => ({ ...f, dir: 0, walk: 0, moving: false })),
    kim: { key: 'kim', map: 'house', x: 190, y: 172, dir: 0 },
    parts: [], near: null, ended: false,
  };
}

// ------------------------------------------------------------------ collision / movement
function solidHit(m, x, y) {
  const fx = x - 6, fy = y - 3, fw = 12, fh = 6;
  for (const s of m.solids) if (fx < s[0] + s[2] && fx + fw > s[0] && fy < s[1] + s[3] && fy + fh > s[1]) return true;
  if (m.grid) { const gx = Math.floor(x / 8), gy = Math.floor(y / 8); if (gx >= 0 && gy >= 0 && gx < m.gw && m.grid[gy * m.gw + gx]) return true; }
  return false;
}
const inRect = (x, y, r) => x >= r[0] && x <= r[0] + r[2] && y >= r[1] && y <= r[1] + r[3];
function lockedZone(x, y) {
  const m = G.map; if (m.id !== 'village') return false;
  if (!G.levelDone[0] && inRect(x, y, COURT)) return 'SARADO PA ANG PLASA! TAPUSIN MUNA ANG MGA UTOS NI NANAY.';
  return false;
}
function entityBlock(x, y) {
  const m = G.map;
  for (const f of G.friends) if (f.map === m.id && Math.abs(x - f.x) < 12 && Math.abs(y - f.y) < 6) return true;
  for (const n of G.npcs) if (n.map === m.id && Math.abs(x - n.x) < 12 && Math.abs(y - n.y) < 6) return true;
  if (m.id === 'house' && Math.abs(x - G.kim.x) < 12 && Math.abs(y - G.kim.y) < 6) return true;
  return false;
}
function moveMe(dx, dy) {
  const m = G.map, me = G.me;
  const tryMove = (nx, ny) => {
    nx = clamp(nx, m.minX, m.maxX); ny = clamp(ny, m.minY, m.maxY);
    const lz = lockedZone(nx, ny); if (lz) { if (G.lockCool <= 0) { setHint(lz); G.lockCool = 2; } return false; }
    if (solidHit(m, nx, ny) || entityBlock(nx, ny)) return false;
    me.x = nx; me.y = ny; return true;
  };
  let moved = false;
  if (dx) moved = tryMove(me.x + dx, me.y) || moved;
  if (dy) moved = tryMove(me.x, me.y + dy) || moved;
  return moved;
}
function setHint(s) { toast.s = s; toast.t = 2.6; toast.good = false; }
function setToast(s, good = true) { toast.s = s; toast.t = 2.2; toast.good = good; }

// ------------------------------------------------------------------ map transitions
async function goMap(id, x, y, dir, quiet) {
  if (mode === 'trans') return;
  const prev = mode; mode = 'trans';
  trans = { t: 0, phase: 0, id, x, y, dir, quiet };
  if (!quiet) SFX.door();
  // preload while fading out
  trans.p = loadMap(id).catch(e => { fatal(e.message); });
}
function updateTrans(dt) {
  const T = trans; if (!T) return;
  T.t += dt;
  if (T.phase === 0 && T.t >= 0.22) {
    T.phase = 1;
    T.p.then(() => { const m = maps[T.id]; G.mapId = T.id; G.map = m; G.me.x = T.x; G.me.y = T.y; G.me.dir = T.dir; G.me.moving = false; T.t = 0; T.phase = 2; G.parts.length = 0; G.dogChase = false; G.dogs = []; showLoc(m.name); if (T.id === 'jungle' && !G.seenJungle && G.levelDone[0]) { G.seenJungle = true; setTimeout(() => { if (mode === 'world') startTalk([say('joem', 'Uy {name}! Sa gubat, may TAGUAN at TAYA-TAYAAN ang barkada. Nasa buong bersyon lang iyon!', 'masaya')], () => fullVersionPrompt('TAGUAN SA GUBAT')); }, 900); } });
  } else if (T.phase === 2 && T.t >= 0.22) { trans = null; mode = 'world'; }
  if (T.phase === 1 && T.t > 0.22) T.t = 0.22;
}
let loc = { t: 0, s: '' };
function showLoc(s) { loc.s = s; loc.t = 2.2; }

// ------------------------------------------------------------------ dialogue
function say(who, text, mood) { return { who, text: text.replace(/\{name\}/g, G.name), mood: mood || 'normal' }; }
function startTalk(lines, after) {
  lastSpeaker = null;
  talk = { lines, i: 0, chars: 0, after, t: 0 }; mode = 'talk';
}
function talkAdvance() {
  const L = talk.lines[talk.i];
  if (talk.chars < L.text.length) { talk.chars = L.text.length; return; }
  SFX.tap();
  if (talk.i < talk.lines.length - 1) { talk.i++; talk.chars = 0; }
  else { const a = talk.after; talk = null; mode = 'world'; if (a) a(); }
}
function openMenu(title, opts, cb, hints) { menu = { title, opts, sel: 0, cb, hints, rects: [] }; mode = 'menu'; }

// ------------------------------------------------------------------ tasks & story flow
function dist(a, b) { return Math.hypot(a.x - b.x, a.y - b.y); }
function newTask() {
  if (!G.pool.length) G.pool = shuffle([T_BUY, T_SWEEP, T_WATER, T_FEED]);
  const type = G.pool.pop(), t = { type, deadline: G.minutes + 45, late: false, done: false, wrong: false, need: 0, dust: [false, false, false, false, false], prog: 0, shop: 'reina', k: 0, item: '', price: 0 };
  if (type === T_BUY) { t.shop = Math.random() < 0.6 ? 'reina' : 'reggie'; t.k = rnd(6); t.item = (t.shop === 'reina' ? ITEMS : ITEMS_R)[t.k]; t.price = (t.shop === 'reina' ? PRICES : PRICES_R)[t.k]; }
  return t;
}
function taskTitle(t) { return ['BUMILI NG ' + t.item, 'MAGWALIS NG BAKURAN', 'MAG-IGIB NG TUBIG', 'PAKAININ ANG MANOK'][t.type]; }
function giveTask() {
  const t = G.task = newTask(); const L = [];
  L.push(say('kim', '{name}, ANAK. MAY GAGAWIN KA NGAYON.'));
  if (t.type === T_BUY) {
    if (t.shop === 'reina') L.push(say('kim', `PAKIBILI NGA NG ${t.item} KAY ALING REINA SA TINDAHAN. ${t.price} PISO LANG 'YAN.`));
    else L.push(say('kim', `PAKIBILI NGA NG ${t.item} KAY MANONG REGGIE SA TABI NG KALSADA. ${t.price} PISO LANG 'YAN.`));
    L.push(say('kim', 'ISIPIN MO NA TAMA ANG BIBILHIN HA! PAG MALI, MAKAKATIKIM KA!', 'inis'));
  } else if (t.type === T_SWEEP) L.push(say('kim', 'WALISIN MO ANG BAKURAN. MARAMING TUYONG DAHON! LIMANG LUGAR ANG DAPAT MALINIS.'));
  else if (t.type === T_WATER) L.push(say('kim', 'MAG-IGIB KA NG TUBIG SA POSO. WALA NANG TUBIG SA DRUM!'));
  else L.push(say('kim', 'PAKAININ MO ANG MGA MANOK SA MANUKAN. GUTOM NA SILA!'));
  L.push(say('kim', 'TAPUSIN MO SA LOOB NG 45 MINUTO O MAKAKATIKIM KA SA\'KIN!', 'inis'));
  G.step = 'doTask';
  startTalk(L, () => { setToast('UTOS: ' + taskTitle(t)); });
}
function reportTask() {
  const t = G.task, L = [];
  if (t.wrong) {
    t.wrong = false; t.have = false; G.score -= PTS.wrong; G.palo++; shake = 14; flash = 0.6; flashCol = '217,58,43'; SFX.bad();
    L.push(say('kim', 'ANO \'TO?! HINDI ITO ANG INUTOS KO!', 'gulat'));
    L.push(say('kim', 'PALO HANGER ANG KAKAIN MO! BUMILI KA ULIT NG TAMA: ' + t.item + '!', 'galit'));
    G.step = 'doTask'; setToast(`MALI! -${PTS.wrong} PUNTOS`, false);
    return startTalk(L);
  }
  const ontime = G.minutes <= t.deadline && !t.late;
  G.tasksDone++; G.score += PTS.task + (ontime ? PTS.ontime : 0); SFX.ok();
  L.push(say('kim', pick(['SALAMAT, ANAK! MABUTI KANG BATA!', 'AYAN, MAGALING! TAPOS NA PALA!', 'NAKU, MAAASAHAN TALAGA ANG ANAK KO!']), 'masaya'));
  if (!ontime) { G.score -= PTS.late; G.palo++; L.push(say('kim', 'PERO ANTAGAL MO HA. SA SUSUNOD, MAS MAAGA!', 'inis')); setToast(`+${PTS.task} PUNTOS, PERO LATE (-${PTS.late})`, false); }
  else setToast(`+${PTS.task + PTS.ontime} PUNTOS! TAMANG-TAMA ANG ORAS!`);
  G.task = null;
  if (G.tasksDone >= 3) {
    G.levelDone[0] = true; G.level = 2; G.score += PTS.level; G.step = 'goJoem';
    L.push(say('kim', 'TAPOS NA LAHAT NG UTOS! SIGE, ANAK, LARO KA NA SA LABAS.', 'masaya'));
    L.push(say('kim', 'NANDOON SI JOEM SA PLASA. HUWAG KANG MALALAYO HA!'));
    startTalk(L, () => { setToast(`LEVEL 1 TAPOS! +${PTS.level} PUNTOS. BUKAS NA ANG PLASA!`); bannerShow('LEVEL 2: PLASA NI JOEM'); });
  } else { startTalk(L, () => giveTask()); }
}
function bannerShow(s) { banner = { t: 3, s }; }
function taskProgressDone() { G.step = 'reportKim'; setToast('TAPOS NA! BUMALIK KAY NANAY KIM'); SFX.ok(); }

function fullVersionPrompt(what, after) {
  openMenu('BUONG BERSYON: ' + what, ['⬇  I-DOWNLOAD ANG FULL VERSION', 'SA SUSUNOD NA LANG'], i => { mode = 'world'; if (i === 0) openFull(); if (after) after(i); });
}
function lolaTalk() {
  if (G.cq === 0) {
    startTalk([say('lola', 'APO, {name}! BUTI NAIPUNTA KA DITO SA BUKID!', 'masaya'), say('lola', 'NAKAWALA ANG KALABAW KONG SI BRUNO! NASA KABILANG DULO NG PALAYAN YATA SIYA.', 'inis'), say('lola', 'PAKIHANAP AT PAKIDALA NAMAN SIYA SA KURAL, ANAK. MAY KAKANIN KA SA\'KIN PAGBALIK MO!', 'masaya'), say('player', 'OPO, LOLA! HAHANAPIN KO PO SI BRUNO!', 'masaya')],
      () => { G.cq = 1; G.carabao = { x: 1960, y: 990, dir: 2, moving: false, walk: 0 }; bannerShow('MINI-TASK: HANAPIN SI BRUNO'); });
  } else if (G.cq === 1) startTalk([say('lola', 'NAKITA MO NA BA SI BRUNO, ANAK? NASA SILANGANG DULO NG BUKID SIYA, MALAPIT SA PUTIKAN!')]);
  else if (G.cq === 2) startTalk([say('lola', 'ISAMA MO SIYA SA KURAL, ANAK! SA TABI LANG NG BAHAY KO!')]);
  else startTalk([say('lola', 'SALAMAT ULIT, {name}! HETO, KUMAIN KA NG KAKANIN!', 'masaya')]);
}
function updateCarabao(dt) {
  const c = G.carabao; if (!c || G.map.id !== 'bukid') return;
  if (G.cq === 2) {
    const dx = G.me.x - c.x, dy = G.me.y - c.y, d = Math.hypot(dx, dy); c.moving = false;
    if (d > 56) {
      const nx = c.x + dx / d * 75 * dt, ny = c.y + dy / d * 75 * dt;
      if (!solidHit(G.map, nx, c.y)) c.x = nx; if (!solidHit(G.map, c.x, ny)) c.y = ny;
      c.moving = true; c.walk += dt * 6; c.dir = dx > 0 ? 3 : 2;
    }
    const kr = G.map.spots.kural;
    if (kr && Math.hypot(c.x - kr[0], c.y - kr[1]) < 70) {
      G.cq = 3; c.x = 250; c.y = 492; c.dir = 3; c.moving = false; SFX.win(); G.score += 8;
      startTalk([say('lola', 'NAKUHA MO NA SIYA! SALAMAT, APO! MABAIT KANG BATA!', 'masaya'), say('player', 'WALANG ANUMAN PO, LOLA!', 'masaya')], () => setToast('TAPOS ANG MINI-TASK! +8 PUNTOS'));
    }
  }
}

// ------------------------------------------------------------------ dogs (timog na bakuran ng village)
function checkDogZone() {
  if (G.mapId !== 'village' || G.dogChase || G.dogEvents >= 2 || !G.levelDone[0]) return;
  if (G.me.x > 560 && G.me.x < 840 && G.me.y > 1090 && G.me.y < 1290) startDogs();
}
function startDogs() {
  G.dogChase = true; G.dogT = 0; G.dogEvents++; G.dogs = [];
  for (let i = 0; i < 4; i++) G.dogs.push({ x: 650 + (i % 2) * 40, y: 1150 + i * 22, dir: 3, walk: 0, moving: false, c: i });
  shake = 12; playSfx('bark');
  bannerShow('MGA ASO! TAKBO!'); setToast(coarse ? 'TAKBO! PINDUTIN ANG RUN' : 'TAKBO! (SHIFT)', false);
}
function updateDogs(dt) {
  if (!G.dogChase) return;
  G.dogT += dt; const m = G.map, me = G.me, spd = [120, 114, 126, 117]; let bit = false;
  G.dogs.forEach((d, i) => {
    const dx = me.x - d.x, dy = me.y - d.y, dist = Math.hypot(dx, dy) || 1;
    if (dist < 12) { bit = true; return; }
    const sp0 = spd[i] * (G.dogT < 0.75 ? 0.35 : 1) * dt, vx = dx / dist * sp0, vy = dy / dist * sp0;
    if (!solidHit(m, d.x + vx, d.y)) d.x += vx; if (!solidHit(m, d.x, d.y + vy)) d.y += vy;
    G.dogs.forEach((o, j) => { if (j !== i) { const ox = d.x - o.x, oy = d.y - o.y, od = Math.hypot(ox, oy) + 1e-6; if (od < 24) { d.x += ox / od * 0.8; d.y += oy / od * 0.8; } } });
    d.moving = true; d.walk += dt * 14; d.dir = vx > 0 ? 3 : 2;
  });
  if (bit) return dogBite();
  if (me.y < 960 && G.dogT > 2.5) { G.dogChase = false; G.dogs = []; G.score += 3; bannerShow('NAKATAKAS KA SA MGA ASO!'); setToast('+3 PUNTOS! MABILIS KA!'); SFX.win(); }
  else if (G.dogT > 32) { G.dogChase = false; G.dogs = []; }
}
function dogBite() {
  G.dogChase = false; G.dogs = []; shake = 16; flash = 0.6; flashCol = '217,58,43'; SFX.hit();
  G.minutes += 8; G.score -= 2;
  startTalk([say('player', 'ARAY! KINAGAT AKO NG ASO!', 'gulat'), say('player', 'HUHU... MASAKIT! BAWAL PALA ANG BATA SA BAKURAN NG ASO!', 'malungkot')], () => { G.me.x = 700; G.me.y = 980; setToast('NAKAGAT KA! +8 MINUTO, -2 PUNTOS', false); });
}

// ------------------------------------------------------------------ interactions
function interactables() {
  if (G.c2) return C2.near();
  const out = [], me = G.me, m = G.map;
  if (m.id === 'house') out.push({ kind: 'kim', x: G.kim.x, y: G.kim.y, r: 40, label: 'KAUSAPIN SI NANAY KIM' });
  for (const n of G.npcs) if (n.map === m.id) out.push({ kind: 'npc', n, x: n.x, y: n.y, r: 36, label: n.shop ? (n.shop === 'reina' ? 'BUMILI KAY ALING REINA' : 'BUMILI KAY MANONG REGGIE') : 'KAUSAPIN SI ' + NAMES[n.key].toUpperCase() });
  for (const f of G.friends) if (f.map === m.id) out.push({ kind: 'friend', f, x: f.x, y: f.y, r: 38, label: 'KAUSAPIN SI ' + NAMES[f.key].toUpperCase() });
  if (G.carabao && m.id === 'bukid' && G.cq === 1 && Math.hypot(G.carabao.x - me.x, (G.carabao.y - me.y) * 1.2) < 56) out.push({ kind: 'carabao', x: G.carabao.x, y: G.carabao.y, r: 80, label: 'TALIAN SI BRUNO' });
  const t = G.task;
  if (t && G.step === 'doTask' && m.id === 'village') {
    if (t.type === T_SWEEP) t.dust.forEach((d, i) => { if (!d) { const s = m.spots['dust' + i]; out.push({ kind: 'dust', i, x: s[0], y: s[1], r: 26, label: 'MAGWALIS' }); } });
    if (t.type === T_WATER) { const s = m.spots.pump; out.push({ kind: 'pump', x: s[0], y: s[1], r: 30, label: 'MAG-IGIB' }); }
    if (t.type === T_FEED) { const s = m.spots.coop; out.push({ kind: 'coop', x: s[0], y: s[1], r: 30, label: 'PAKAININ ANG MANOK' }); }
  }
  let best = null, bd = 1e9;
  for (const o of out) { const d = Math.hypot(o.x - me.x, o.y - me.y); if (d < o.r && d < bd) { best = o; bd = d; } }
  return best;
}
function doAct() {
  const o = G.near; if (!o) return;
  initAudio();
  if (o.kind === 'c2') return o.act();
  if (o.kind === 'kim') {
    if (G.step === 'goKim') return giveTask();
    if (G.step === 'reportKim') return reportTask();
    if (G.step === 'doTask') return startTalk([say('kim', `ANO NA, {name}? ${taskTitle(G.task)} PA! ${Math.max(0, Math.ceil(G.task.deadline - G.minutes))} MINUTO NA LANG!`, 'inis')]);
    if (['goJoem', 'goKhate', 'goKyle', 'goJose'].includes(G.step)) return startTalk([say('kim', pick(['SIGE, ANAK, LARO KA MUNA. HUWAG KANG MALALAYO!', 'NAKAKAIN KA NA BA? MAGHINTAY KA LANG AT MAY ILULUTO AKO.', 'LARO KA MUNA SA LABAS, TAWAGIN KITA PAG KAIN NA!']), 'masaya')]);
    return startTalk([say('kim', 'KAIN NA, ANAK!', 'masaya')]);
  }
  if (o.kind === 'npc') {
    const n = o.n;
    if (n.key === 'lola') return lolaTalk();
    if (n.shop) return openShop(n.shop);
    if (n.gossip) { const g = n.gossip[n.gi++ % n.gossip.length]; return startTalk([say(n.key, g.charAt(0) + g.slice(1).toLowerCase())]); }
    return startTalk(n.talk.map(l => say(l[0], l[1])));
  }
  if (o.kind === 'carabao') { G.cq = 2; SFX.tap(); playSfx('moo'); bannerShow('NAKATALI NA SI BRUNO! DALHIN SA KURAL'); return; }
  if (o.kind === 'friend') return talkFriend(o.f);
  if (o.kind === 'dust' || o.kind === 'pump' || o.kind === 'coop') {
    const t = G.task, need = o.kind === 'dust' ? 5 : (o.kind === 'pump' ? 12 : 10);
    const label = o.kind === 'dust' ? 'NAGWAWALIS...' : (o.kind === 'pump' ? 'NAG-IIGIB NG TUBIG...' : 'NAGPAPAKAIN NG MANOK...');
    startWork(label, need, () => {
      if (o.kind === 'dust') { t.dust[o.i] = true; const left = t.dust.filter(x => !x).length; if (!left) taskProgressDone(); else setToast(`MALINIS NA! ${left} PA`); }
      else taskProgressDone();
    });
  }
}
function openShop(shop) {
  const t = G.task, list = shop === 'reina' ? ITEMS : ITEMS_R, pr = shop === 'reina' ? PRICES : PRICES_R;
  const who = shop === 'reina' ? 'reina' : 'reggie', title = shop === 'reina' ? 'TINDAHAN NI ALING REINA' : 'TINDA NI MANONG REGGIE';
  const buyingHere = t && t.type === T_BUY && G.step === 'doTask' && t.shop === shop;
  if (!buyingHere) {
    return startTalk([say(who, shop === 'reina' ? 'Magandang araw, {name}! Wala ka pang pinabibili ni Nanay Kim? Balik ka kapag may utos.' : 'O {name}! Mainit pa ang mga paninda ko. Balik ka kapag may bibilhin.')]);
  }
  startTalk([say(who, shop === 'reina' ? 'Ano\'ng bibilhin mo, {name}?' : 'O {name}, ano\'ng kukunin mo?')], () => {
    openMenu(title, list.map((x, i) => `${x}  -  ${pr[i]} PISO`).concat(['WAG NA']), i => {
      if (i >= list.length) { mode = 'world'; return; }
      mode = 'world';
      if (i === t.k) { t.have = true; t.wrong = false; setToast('NAKUHA MO ANG ' + t.item + '!'); SFX.ok(); taskProgressDone(); }
      else { t.have = true; t.wrong = true; setToast('HMM, TAMA KAYA ANG KINUHA MO? BALIK KAY NANAY'); G.step = 'reportKim'; SFX.tap(); }
    });
  });
}
function talkFriend(f) {
  const k = f.key;
  if (k === 'joem') {
    if (!G.levelDone[0]) return startTalk([say('joem', 'Tapos ka na ba sa utos ni Nanay mo? Mamaya na tayo maglaro, {name}!')]);
    if (G.levelDone[1]) return startTalk([say('joem', 'Ang galing mo, {name}! Rematch minsan, ha?', 'masaya')]);
    return startTalk([say('joem', '{name}! TUMBANG LATA TAYO! Limang hagis, tatlo ang kailangan mong tamaan.', 'masaya'), say('joem', 'Pindutin ang E / TAP kapag nasa berde ang palatandaan. Tatlong buhay lang!')], () => startTumbang());
  }
  if (k === 'khate') {
    if (!G.levelDone[1]) return startTalk([say('khate', 'Uy {name}! Maglaro ka muna kay Joem sa plasa, tapos balikan mo ako.')]);
    if (G.levelDone[2]) return startTalk([say('khate', 'Ang galing mo sa jack en poy, {name}! Gusto mo ng boxing? Nasa buong bersyon iyon!', 'masaya')], () => fullVersionPrompt('BOXING SA PISO NET'));
    return startTalk([say('khate', '{name}! Jack en Poy tayo! Unang makaka-3 puntos ang panalo.', 'masaya'), say('khate', 'Natututo ako sa mga galaw mo kaya mag-isip ka!')], () => startJep());
  }
  if (k === 'kyle') {
    if (!G.levelDone[2]) return startTalk([say('kyle', 'Pre {name}! Tapusin mo muna ang mga laro nina Joem at Khate, tapos sipa tayo!')]);
    if (G.levelDone[3]) return startTalk([say('kyle', 'Ang galing ng sipa mo, {name}! Pumunta ka kay Jose sa sapa, may pamingwit siya!', 'masaya')]);
    return startTalk([say('kyle', 'Pre {name}! SIPA TAYO! Subukan mong makaka-10 sipa nang hindi bumabagsak ang sipa.', 'masaya'), say('kyle', 'Pindutin ang E / TAP kapag nasa berdeng bahagi ang sipa. Tatlong buhay lang!')], () => startSipa());
  }
  if (k === 'jose') {
    if (!G.levelDone[3]) return startTalk([say('jose', 'Hi {name}! Tapusin mo muna ang sipa ni Kyle sa bukid, tapos mangisda tayo!')]);
    if (G.levelDone[4]) return startTalk([say('jose', 'Ang dami mong nahuli, {name}! Masarap itong sinigang!', 'masaya')]);
    return startTalk([say('jose', 'Hi {name}! Dito sa sapa, MANGISDA TAYO! Humuli ka ng 3 isda.', 'masaya'), say('jose', 'Hintayin ang \'!\' at pindutin agad. Pagkatapos, pindut-pindutin nang mabilis para hilahin ang isda!')], () => startFish());
  }
  if (k === 'cess') {
    return startTalk([say('cess', 'Uy {name}! Dito ako sa beach, ang ganda ng hangin. PATINTERO tayo!', 'masaya'), say('cess', 'Kaso ang patintero, nasa buong bersyon lang. I-download mo para makalaro tayo!')], () => fullVersionPrompt('PATINTERO NI CESS'));
  }
}

// ------------------------------------------------------------------ work (mash E / tap)
function startWork(label, need, done) { work = { label, need, prog: 0, idle: 0, done, anim: 0 }; mode = 'work'; }
function workPress() {
  work.prog++; work.idle = 0; work.anim = 0.12; SFX.work();
  for (let i = 0; i < 2; i++) G.parts.push({ x: G.me.x + (Math.random() - 0.5) * 20, y: G.me.y - 8, vx: (Math.random() - 0.5) * 40, vy: -30 - Math.random() * 30, life: 0.5, c: '#d9b27a' });
  if (work.prog >= work.need) { const d = work.done; work = null; mode = 'world'; d(); }
}

// ------------------------------------------------------------------ Tumbang Lata
function startTumbang() { tl = { round: 1, hits: 0, lives: 3, phase: 'aim', m: 0, dir: 1, t: 0, res: '', fly: 0, hit: false, over: false, msg: 'HANDA...' }; mode = 'tumbang'; }
const tlZone = () => Math.max(0.07, 0.17 - tl.round * 0.018);
const tlSpeed = () => 1.1 + tl.round * 0.32;
function tlThrow() {
  if (tl.phase !== 'aim') return;
  tl.hit = Math.abs(tl.m - 0.5) <= tlZone(); tl.phase = 'fly'; tl.fly = 0; SFX.tap(); playSfx('throw');
}
function tlNext() {
  if (tl.hits >= 3) return tlEnd(true);
  if (tl.lives <= 0 || tl.round >= 5) return tlEnd(false);
  tl.round++; tl.phase = 'aim'; tl.m = 0; tl.dir = 1; tl.msg = 'HANDA...';
}
function tlEnd(win) { tl.over = true; tl.phase = 'end'; tl.win = win; tl.t = 0; win ? SFX.win() : SFX.lose(); }
function tlFinish() {
  const win = tl.win; tl = null; mode = 'world';
  if (win) {
    G.wins++; G.score += PTS.win; G.levelDone[1] = true; G.level = 3; G.step = 'goKhate'; G.score += PTS.level;
    startTalk([say('joem', 'ANG GALING MO, {name}! Tinamaan mo ang lata!', 'masaya'), say('joem', 'Ayan, tapos na ang unang kalahati ng Kabanata 1! Ang Piso Net, sipa, at pangingisda ay nasa FULL VERSION.', 'masaya')], () => { setToast(`PANALO! +${PTS.win} AT LEVEL BONUS +${PTS.level}`); fullVersionPrompt('ITULOY ANG KABANATA 1'); });
  } else {
    G.losses++; G.score -= PTS.loss;
    startTalk([say('joem', 'Aww, natalo ka! Sayang, {name}. Sige, ulit tayo!', 'masaya')], () => setToast(`NATALO. -${PTS.loss} PUNTOS`, false));
  }
}

// ------------------------------------------------------------------ Jack en Poy
const JEP = ['BATO', 'PAPEL', 'GUNTING'], JEP_E = ['✊', '✋', '✌️'];
function startJep() { jep = { me: 0, you: 0, phase: 'pick', mine: -1, theirs: -1, t: 0, hist: [0, 0, 0], last: -1, res: '', over: false, round: 1 }; mode = 'jep'; }
const beats = (a, b) => (a - b + 3) % 3 === 1;      // 0 bato,1 papel,2 gunting: papel beats bato, gunting beats papel, bato beats gunting
function jepPick(i) {
  if (!jep || jep.phase !== 'pick') return;
  jep.mine = i; jep.phase = 'count'; jep.t = 0; SFX.tap();
  // Khate learns: usually counters the player's most common move
  const h = jep.hist; let fav = 0; for (let k = 1; k < 3; k++) if (h[k] > h[fav]) fav = k;
  const counter = (fav + 1) % 3;
  jep.theirs = Math.random() < 0.42 ? counter : rnd(3);
  h[i]++;
}
function jepReveal() {
  const a = jep.mine, b = jep.theirs;
  if (a === b) { jep.res = 'TABLA!'; SFX.tap(); }
  else if (beats(a, b)) { jep.me++; jep.res = 'PUNTOS MO!'; SFX.ok(); }
  else { jep.you++; jep.res = 'PUNTOS NI KHATE!'; SFX.miss(); }
  jep.phase = 'show'; jep.t = 0;
  if (jep.me >= 3 || jep.you >= 3) { jep.over = true; jep.win = jep.me >= 3; }
}
function jepFinish() {
  const win = jep.win; jep = null; mode = 'world';
  if (win) {
    G.wins++; G.score += PTS.win + PTS.level; G.levelDone[2] = true; G.level = 4; G.step = 'goKyle';
    startTalk([say('khate', 'HALA! Natalo mo ako, {name}! Ang galing mo talaga!', 'masaya'), say('khate', 'Pumunta ka kay Kyle sa bukid, nagyayaya siyang sumipa!')], () => { setToast(`PANALO! +${PTS.win + PTS.level} PUNTOS`); bannerShow('LEVEL 4: BUKID NI KYLE'); });
  } else {
    G.losses++; G.score -= PTS.loss;
    startTalk([say('khate', 'Hehe, panalo ako! Ulit tayo, {name}!', 'masaya')], () => setToast(`NATALO. -${PTS.loss} PUNTOS`, false));
  }
}

// ------------------------------------------------------------------ Sipa (Kyle)
const SP_GROUND = 332, SP_ZONE = 236, SP_X = 440;
function startSipa() { sp = { kicks: 0, lives: 3, y: 110, vy: 0, phase: 'air', t: 0, kick: 0, msg: '', win: false, spin: 0 }; mode = 'sipa'; }
const spG = () => 560 + sp.kicks * 42;
function sipaKick() {
  if (sp.phase === 'end') { if (sp.t > 0.6) sipaFinish(); return; }
  if (sp.phase !== 'air') return;
  if (sp.y >= SP_ZONE && sp.vy >= 0) {
    sp.kicks++; sp.vy = -Math.sqrt(2 * spG() * 150); sp.kick = 0.2; sp.msg = ''; playSfx('kick');
    if (sp.kicks >= 10) { sp.phase = 'end'; sp.win = true; sp.t = 0; SFX.win(); }
  }
}
function updateSipa(dt) {
  sp.t += dt; sp.kick = Math.max(0, sp.kick - dt); sp.spin += dt * 9;
  if (sp.phase === 'air') {
    sp.vy += spG() * dt; sp.y += sp.vy * dt;
    if (sp.y >= SP_GROUND) { sp.lives--; sp.msg = 'BUMAGSAK!'; SFX.miss(); if (sp.lives <= 0) { sp.phase = 'end'; sp.win = false; sp.t = 0; SFX.lose(); } else { sp.phase = 'serve'; sp.t = 0; } }
  } else if (sp.phase === 'serve' && sp.t > 0.9) { sp.phase = 'air'; sp.y = 110; sp.vy = 0; sp.msg = ''; }
}
function sipaFinish() {
  const win = sp.win; sp = null; mode = 'world';
  if (win) {
    G.wins++; G.score += PTS.win + PTS.level; G.levelDone[3] = true; G.level = 5; G.step = 'goJose';
    startTalk([say('kyle', 'GRABE! Sampung sipa! Ikaw na ang bagong kampeon, {name}!', 'masaya'), say('kyle', 'Puntahan mo si Jose sa sapa, mangingisda kayo!')], () => { setToast(`PANALO! +${PTS.win + PTS.level} PUNTOS`); bannerShow('LEVEL 5: SAPA NI JOSE'); });
  } else { G.losses++; G.score -= PTS.loss; startTalk([say('kyle', 'Aww, bumagsak! Sige, ulit tayo, {name}!', 'masaya')], () => setToast(`NATALO. -${PTS.loss} PUNTOS`, false)); }
}
function drawSipa() {
  const g = ctx.createLinearGradient(0, 0, 0, 170); g.addColorStop(0, '#41a6f6'); g.addColorStop(1, '#b8e6ff'); ctx.fillStyle = g; ctx.fillRect(0, 0, W, 170);
  R(0, 160, W, H - 160, '#7ac74f'); for (let i = 0; i < 90; i++) R((i * 83) % W, 165 + ((i * 47) % 195), 3, 5, i % 2 ? '#5fae3a' : '#9bdc66');
  for (let x = 0; x < W; x += 14) { R(x, 150 + (x % 5), 8, 14, '#d8b84a'); R(x + 3, 144 + (x % 7), 3, 10, '#e8d060'); }
  R(0, SP_GROUND + 8, W, 3, '#3a7a2a');
  // kick zone
  const inZone = sp.y >= SP_ZONE && sp.phase === 'air'; ctx.fillStyle = inZone ? 'rgba(167,240,112,.45)' : 'rgba(167,240,112,.18)'; ctx.fillRect(SP_X - 30, SP_ZONE, 60, SP_GROUND - SP_ZONE + 6);
  ctx.strokeStyle = '#a7f070'; ctx.lineWidth = 2; ctx.strokeRect(SP_X - 30, SP_ZONE, 60, SP_GROUND - SP_ZONE + 6);
  sprite('kyle', 560, 330, 2, 0, 2); T('KYLE', 560, 205, { align: 'center', size: 9 });
  sprite('player', 330, 340, 3, sp.kick > 0 ? 1 : 0, 2);
  // sipa ball
  const by = Math.round(sp.y), bx = SP_X;
  R(bx - 14, SP_GROUND + 8, 28, 3, 'rgba(0,0,0,.25)');
  ctx.save(); ctx.translate(bx, by); ctx.rotate(sp.spin); R(-6, -6, 12, 12, '#c9a24f'); R(-4, -4, 8, 8, '#e8c35a'); for (let i = 0; i < 6; i++) { ctx.rotate(1.05); R(-1, -16, 2, 11, ['#ef7d57', '#41a6f6', '#a7f070'][i % 3]); } ctx.restore();
  T(`SIPA: ${sp.kicks}/10`, 14, 340, { size: 14 }); T('BUHAY: ' + '^'.repeat(Math.max(0, sp.lives)) + '-'.repeat(3 - Math.max(0, sp.lives)), W - 14, 340, { size: 12, align: 'right', color: '#ef7d57' });
  if (sp.phase === 'air' || sp.phase === 'serve') T(coarse ? 'TAP KAPAG NASA BERDE ANG SIPA!' : 'E / SPACE / TAP KAPAG NASA BERDE!', W / 2, 30, { align: 'center', size: 12, color: '#ffcd75' });
  if (sp.msg) T(sp.msg, W / 2, 110, { align: 'center', size: 26, color: '#ef7d57', sw: 5, font: '"Lilita One","Arial Rounded MT Bold",sans-serif' });
  if (sp.phase === 'end') { R(0, 110, W, 100, 'rgba(11,60,140,.92)'); T(sp.win ? 'PANALO KA!' : 'NATALO KA!', W / 2, 162, { align: 'center', size: 30, color: sp.win ? '#a7f070' : '#ef7d57', sw: 5, font: '"Lilita One","Arial Rounded MT Bold",sans-serif' }); T(coarse ? 'TAP PARA MAGPATULOY' : 'PINDUTIN ANG E', W / 2, 190, { align: 'center', size: 11 }); }
}

// ------------------------------------------------------------------ Pangingisda (Jose, sapa)
function startFish() { fs = { catches: 0, lives: 3, phase: 'wait', t: 0, wait: 1.3 + Math.random() * 1.8, prog: 0, msg: '', win: false }; mode = 'fish'; }
function fishAct() {
  if (fs.phase === 'wait') { fs.lives--; fs.msg = 'NAGULAT ANG ISDA! MAAGA!'; SFX.miss(); fs.phase = 'fail'; fs.t = 0; }
  else if (fs.phase === 'bite') { fs.phase = 'reel'; fs.t = 0; fs.prog = 0.3; fs.msg = ''; SFX.ok(); }
  else if (fs.phase === 'reel') { fs.prog += 0.12; SFX.work(); if (fs.prog >= 1) { fs.catches++; fs.phase = 'caught'; fs.t = 0; fs.msg = 'NAHULI MO!'; playSfx('coin'); } }
  else if (fs.phase === 'end' && fs.t > 0.6) fishFinish();
}
function fishEnd(win) { fs.phase = 'end'; fs.win = win; fs.t = 0; win ? SFX.win() : SFX.lose(); }
function updateFish(dt) {
  fs.t += dt;
  if (fs.phase === 'wait' && fs.t >= fs.wait) { fs.phase = 'bite'; fs.t = 0; playSfx('chirp'); }
  else if (fs.phase === 'bite' && fs.t > 0.85) { fs.lives--; fs.msg = 'NAKAWALA ANG ISDA!'; SFX.miss(); fs.phase = 'fail'; fs.t = 0; }
  else if (fs.phase === 'reel') { fs.prog -= dt * 0.24; if (fs.prog <= 0) { fs.lives--; fs.msg = 'NAKAWALA ANG ISDA!'; SFX.miss(); fs.phase = 'fail'; fs.t = 0; } }
  else if ((fs.phase === 'fail' || fs.phase === 'caught') && fs.t > 1.1) {
    if (fs.catches >= 3) fishEnd(true); else if (fs.lives <= 0) fishEnd(false); else { fs.phase = 'wait'; fs.t = 0; fs.wait = 1.3 + Math.random() * 2; fs.msg = ''; }
  }
}
function fishFinish() {
  const win = fs.win; fs = null; mode = 'world';
  if (win) {
    G.wins++; G.score += PTS.win + PTS.level; G.levelDone[4] = true; G.step = 'done';
    startTalk([say('jose', 'Ang galing mo, {name}! Tatlong isda! Masarap ang tanghalian natin!', 'masaya'), say('kim', '{name}! ANAK! KAIN NA! UWIAN NA!', 'masaya')], () => { setToast(`PANALO! +${PTS.win + PTS.level} PUNTOS`); setTimeout(startEnding, 600); });
  } else { G.losses++; G.score -= PTS.loss; startTalk([say('jose', 'Naku, nakawala lahat! Sige, ulit, {name}!', 'masaya')], () => setToast(`NATALO. -${PTS.loss} PUNTOS`, false)); }
}
function drawFish() {
  const g = ctx.createLinearGradient(0, 0, 0, 120); g.addColorStop(0, '#41a6f6'); g.addColorStop(1, '#cdeeff'); ctx.fillStyle = g; ctx.fillRect(0, 0, W, 120);
  R(0, 110, W, 30, '#38b764'); for (const tx of [50, 150, 520, 600]) { R(tx - 4, 60, 8, 52, '#5a3a28'); ctx.fillStyle = '#2f8f4e'; ctx.beginPath(); ctx.arc(tx, 52, 26, 0, 7); ctx.fill(); }
  R(0, 140, W, 150, '#1f7fd1'); for (let i = 0; i < 60; i++) { const x = (i * 61 + frame * (i % 3 + 1) * 0.2) % W; R(x, 150 + ((i * 29) % 130), 14, 2, 'rgba(255,255,255,.28)'); }
  R(0, 290, W, 70, '#7ac74f'); R(0, 286, W, 6, '#a07a4a');
  sprite('player', 150, 340, 3, 0, 2.2); sprite('jose', 520, 340, 2, 0, 2.2); T('JOSE', 520, 222, { align: 'center', size: 9 });
  const bx = 330, bobY = fs.phase === 'bite' ? 218 + Math.sin(frame * 0.8) * 6 : (fs.phase === 'reel' ? 214 + Math.sin(frame * 0.5) * 8 : 212 + Math.sin(frame * 0.07) * 2);
  ctx.strokeStyle = '#fff4dc'; ctx.lineWidth = 1; ctx.beginPath(); ctx.moveTo(200, 232); ctx.quadraticCurveTo(270, 170, bx, bobY); ctx.stroke();
  ctx.strokeStyle = '#6b4a2a'; ctx.lineWidth = 3; ctx.beginPath(); ctx.moveTo(185, 262); ctx.lineTo(200, 232); ctx.stroke();
  R(bx - 4, bobY - 4, 8, 8, '#d93a2b'); R(bx - 4, bobY, 8, 4, '#fff4dc');
  if (fs.phase === 'bite') { T('!', bx, bobY - 24, { align: 'center', size: 34, color: '#ffcd75', sw: 6 }); }
  if (fs.phase === 'reel' || fs.phase === 'caught') {
    const fx = bx + Math.sin(frame * 0.3) * 14, fy = bobY + 18 - (fs.phase === 'caught' ? 40 : 0);
    ctx.fillStyle = '#ef7d57'; ctx.beginPath(); ctx.ellipse(fx, fy, 16, 8, 0, 0, 7); ctx.fill(); ctx.beginPath(); ctx.moveTo(fx + 14, fy); ctx.lineTo(fx + 26, fy - 8); ctx.lineTo(fx + 26, fy + 8); ctx.closePath(); ctx.fill(); R(fx - 9, fy - 3, 3, 3, '#1a1c2c');
  }
  if (fs.phase === 'reel') { R(220, 300, 200, 18, '#2b160c'); R(222, 302, 196 * clamp(fs.prog, 0, 1), 14, '#a7f070'); T(coarse ? 'TAP NANG MABILIS!' : 'PINDUT-PINDUTIN ANG E!', 320, 340, { align: 'center', size: 11, color: '#ffcd75' }); }
  else if (fs.phase === 'wait') T('HINTAYIN ANG "!" ...', W / 2, 340, { align: 'center', size: 12 });
  else if (fs.phase === 'bite') T(coarse ? 'TAP NGAYON!' : 'PINDUTIN ANG E NGAYON!', W / 2, 340, { align: 'center', size: 13, color: '#ffcd75' });
  T(`ISDA: ${fs.catches}/3`, 14, 344, { size: 13 }); T('BUHAY: ' + '^'.repeat(Math.max(0, fs.lives)) + '-'.repeat(3 - Math.max(0, fs.lives)), W - 14, 344, { size: 12, align: 'right', color: '#ef7d57' });
  if (fs.msg && fs.phase !== 'end') T(fs.msg, W / 2, 100, { align: 'center', size: 22, color: fs.phase === 'caught' ? '#a7f070' : '#ef7d57', sw: 5, font: '"Lilita One","Arial Rounded MT Bold",sans-serif' });
  if (fs.phase === 'end') { R(0, 110, W, 100, 'rgba(11,60,140,.92)'); T(fs.win ? 'PANALO KA!' : 'NATALO KA!', W / 2, 162, { align: 'center', size: 30, color: fs.win ? '#a7f070' : '#ef7d57', sw: 5, font: '"Lilita One","Arial Rounded MT Bold",sans-serif' }); T(coarse ? 'TAP PARA MAGPATULOY' : 'PINDUTIN ANG E', W / 2, 190, { align: 'center', size: 11 }); }
}

// ------------------------------------------------------------------ ending
function startEnding() {
  if (G.ended) return; G.ended = true;
  mode = 'ending';
  const s = G.score; let rank = 'BATANG MAKULIT', desc = 'Marami pang dapat pagbutihin, anak!';
  if (s >= 170) { rank = 'BATANG MASIPAG'; desc = 'Maasahan ka ni Nanay Kim at ng buong barangay!'; }
  else if (s >= 120) { rank = 'BATANG MAGALING'; desc = 'Tapos ang utos, panalo pa sa laro. Saludo!'; }
  else if (s >= 60) { rank = 'BATANG MASAYA'; desc = 'Medyo may palo, pero masaya ang araw!'; }
  ending = { rank, desc, t: 0, finished: G.levelDone[4], btns: [] };
  SFX.win();
}

// ------------------------------------------------------------------ update
function inputVec() {
  let dx = 0, dy = 0;
  if (keys.has('ArrowLeft') || keys.has('a') || vk.left) dx -= 1;
  if (keys.has('ArrowRight') || keys.has('d') || vk.right) dx += 1;
  if (keys.has('ArrowUp') || keys.has('w') || vk.up) dy -= 1;
  if (keys.has('ArrowDown') || keys.has('s') || vk.down) dy += 1;
  if (!dx && !dy && (vk.ax || vk.ay)) return [vk.ax, vk.ay];
  return [dx, dy];
}
function update(dt) {
  frame++;
  if (toast.t > 0) toast.t -= dt; if (banner.t > 0) banner.t -= dt; if (loc.t > 0) loc.t -= dt;
  if (shake > 0) shake -= 1; if (flash > 0) flash -= dt;
  if (G) { G.lockCool -= dt; }
  if (mode === 'trans') { updateTrans(dt); return; }
  if (!G) return;
  // particles
  for (const p of G.parts) { p.x += p.vx * dt; p.y += p.vy * dt; p.vy += 120 * dt; p.life -= dt; } G.parts = G.parts.filter(p => p.life > 0);

  if (mode === 'world') {
    updateWorld(dt);
  } else if (mode === 'talk') {
    const L = talk.lines[talk.i]; talk.t += dt;
    if (talk.chars < L.text.length) { talk.chars = Math.min(L.text.length, talk.chars + dt * 55); if (frame % 3 === 0) SFX.talk(); }
    updateNpcs(dt);
  } else if (mode === 'work') {
    work.idle += dt; work.anim = Math.max(0, work.anim - dt);
    if (work.idle > 0.7 && work.prog > 0) { work.prog = Math.max(0, work.prog - dt * 1.5); }
  } else if (C2.MODES.includes(mode)) C2.update(dt);
  else if (mode === 'sipa') updateSipa(dt);
  else if (mode === 'fish') updateFish(dt);
  else if (mode === 'tumbang') updateTL(dt);
  else if (mode === 'jep') updateJep(dt);
  else if (mode === 'ending') ending.t += dt;
}
function updateWorld(dt) {
  if (bigMap) return;
  const me = G.me, m = G.map;
  // clock
  if (G.c2) C2.tick(dt); else G.minutes += dt * 1.0;
  if (G.task && G.step === 'doTask' && G.minutes > G.task.deadline && !G.task.late) { G.task.late = true; setToast('LATE NA! GALIT NA SI NANAY', false); SFX.bad(); }
  if (!G.c2 && G.minutes >= DAY_END) { G.ended || (setToast('UWIAN NA!', false), startEnding()); return; }
  // move
  const [ix, iy] = inputVec(); let dx = ix, dy = iy;
  if (dx && dy && Math.abs(dx) === 1 && Math.abs(dy) === 1) { dx *= 0.7071; dy *= 0.7071; }
  me.moving = !!(dx || dy);
  const wantRun = keys.has('Shift') && me.moving && G.stamina > 2; const run = wantRun ? 1.55 : 1, sp = 105 * run * dt;
  if (wantRun) G.stamina = Math.max(0, G.stamina - 27 * dt); else G.stamina = Math.min(100, G.stamina + (me.moving ? 6 : 18) * dt);
  if (me.moving) {
    const moved = moveMe(dx * sp, dy * sp);
    me.walk += dt * 9 * run;
    me.dir = Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 3 : 2) : (dy > 0 ? 0 : 1);
    if (!moved) me.walk -= dt * 9 * run * 0.6;
  }
  // exits
  for (const e of m.exits) {
    if (inRect(me.x, me.y, e.r)) {
      if (G.c2) { if (C2.exitOk(e)) { goMap(e.to, e.sx, e.sy, e.dir); return; } me.y += 3; continue; }
      if (!DEMO_OK.has(e.to)) { if (G.lockCool <= 0) { G.lockCool = 4; setHint(G.levelDone[1] ? 'ANG SUSUNOD NA BAHAGI AY NASA FULL VERSION.' : 'TAPUSIN MUNA ANG MGA UTOS AT ANG LARO NI JOEM.'); if (G.levelDone[1]) fullVersionPrompt('ITULOY ANG KABANATA 1'); } me.y += 3; continue; }
      if (e.to === 'pisonet' && !G.levelDone[1]) { if (G.lockCool <= 0) { setHint('SARADO PA ANG PISO NET! TAPUSIN MUNA ANG LEVEL 2 (JOEM).'); G.lockCool = 2; } me.y += 3; continue; }
      goMap(e.to, e.sx, e.sy, e.dir); return;
    }
  }
  updateNpcs(dt); updateCarabao(dt); checkDogZone(); updateDogs(dt);
  G.near = interactables();
}
function updateNpcs(dt) {
  if (!G) return; const m = G.map, me = G.me;
  for (const n of G.npcs) {
    if (n.map !== m.id) continue;
    n.moving = false;
    const d = Math.hypot(n.x - me.x, n.y - me.y);
    if (n.route) {
      const w = n.route[n.ri], dx = w[0] - n.x, dy = w[1] - n.y, dd = Math.hypot(dx, dy);
      if (dd < 2) n.ri = (n.ri + 1) % n.route.length;
      else if (!(d < 36)) { n.x += dx / dd * 45 * dt; n.y += dy / dd * 45 * dt; n.moving = true; n.walk += dt * 7; n.dir = Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 3 : 2) : (dy > 0 ? 0 : 1); }
    }
    if (n.gossip) {
      if (n.bubbleT > 0) n.bubbleT -= dt; else if (n.wait > 0) n.wait -= dt;
      else if (d < 200) { n.bubble = n.gossip[n.gi++ % n.gossip.length]; n.bubbleT = 5; n.wait = 1.5; }
    }
  }
}
function updateTL(dt) {
  tl.t += dt;
  if (tl.phase === 'aim') { tl.m += tl.dir * tlSpeed() * dt; if (tl.m >= 1) { tl.m = 1; tl.dir = -1; } if (tl.m <= 0) { tl.m = 0; tl.dir = 1; } }
  else if (tl.phase === 'fly') {
    tl.fly += dt / 0.55;
    if (tl.fly >= 1) {
      tl.phase = 'result'; tl.t = 0;
      if (tl.hit) { tl.hits++; tl.msg = 'TUMBA ANG LATA!'; SFX.hit(); shake = 8; }
      else { tl.lives--; tl.msg = 'SABLAY!'; SFX.miss(); }
    }
  } else if (tl.phase === 'result' && tl.t > 1.0) tlNext();
  else if (tl.phase === 'end' && tl.t > 0.2 && false) { /* wait for tap */ }
}
function updateJep(dt) {
  jep.t += dt;
  if (jep.phase === 'count' && jep.t > 1.2) jepReveal();
  else if (jep.phase === 'show' && jep.t > 1.2) { if (jep.over) { jep.phase = 'end'; jep.t = 0; jep.win ? SFX.win() : SFX.lose(); } else { jep.phase = 'pick'; jep.round++; } }
}

// ------------------------------------------------------------------ input
function onAction() {
  initAudio();
  if (mode === 'world') doAct();
  else if (mode === 'talk') talkAdvance();
  else if (mode === 'menu') { const m = menu; const i = m.sel; menu = null; m.cb(i); }
  else if (mode === 'work') workPress();
  else if (C2.MODES.includes(mode)) C2.action();
  else if (mode === 'sipa') sipaKick();
  else if (mode === 'fish') fishAct();
  else if (mode === 'tumbang') { if (tl.phase === 'aim') tlThrow(); else if (tl.phase === 'end' && tl.t > 0.6) tlFinish(); }
  else if (mode === 'jep') { if (jep.phase === 'end' && jep.t > 0.6) jepFinish(); }
  else if (mode === 'ending') { if (ending.t > 1) restart(); }
}
addEventListener('keydown', e => {
  const k = e.key.length === 1 ? e.key.toLowerCase() : e.key;
  if (document.activeElement && document.activeElement.tagName === 'INPUT') return;
  if (['ArrowUp', 'ArrowDown', 'ArrowLeft', 'ArrowRight', ' '].includes(e.key)) e.preventDefault();
  if (e.repeat && (k === 'e' || k === ' ' || k === 'Enter') && mode !== 'work') return;
  if (['e', ' ', 'Enter'].includes(k)) { onAction(); return; }
  keys.add(k);
  if (mode === 'menu') {
    if (k === 'ArrowUp' || k === 'w') { menu.sel = (menu.sel + menu.opts.length - 1) % menu.opts.length; SFX.tap(); }
    if (k === 'ArrowDown' || k === 's') { menu.sel = (menu.sel + 1) % menu.opts.length; SFX.tap(); }
  }
  if (mode === 'jep' && jep.phase === 'pick') { if (k === '1') jepPick(0); if (k === '2') jepPick(1); if (k === '3') jepPick(2); if (k === 'ArrowLeft' || k === 'a') jepPick(0); if (k === 'ArrowDown' || k === 's') jepPick(1); if (k === 'ArrowRight' || k === 'd') jepPick(2); }
  if (k === 'm') setSound(!soundOn);
  if (k === 'n' && mode === 'world') { bigMap = !bigMap; SFX.tap(); }
  if (k === 'Escape') bigMap = false;
  if (k === 'f' && mode === 'ending') openFull();
});
addEventListener('keyup', e => { keys.delete(e.key.length === 1 ? e.key.toLowerCase() : e.key); });
addEventListener('blur', () => keys.clear());

function toLogical(ev) { const r = cv.getBoundingClientRect(); const px = (ev.clientX - r.left) * (cv.width / r.width), py = (ev.clientY - r.top) * (cv.height / r.height); return [(px - OX) / S, (py - OY) / S]; }
cv.addEventListener('pointerdown', ev => {
  initAudio(); const [x, y] = toLogical(ev);
  if (mode === 'menu') {
    const i = menu.rects.findIndex(r => x >= r[0] && x <= r[0] + r[2] && y >= r[1] && y <= r[1] + r[3]);
    if (i >= 0) { menu.sel = i; onAction(); } return;
  }
  if (mode === 'jep' && jep.phase === 'pick') {
    for (let i = 0; i < 3; i++) { const bx = 120 + i * 140; if (x >= bx && x <= bx + 120 && y >= 250 && y <= 340) return jepPick(i); } return;
  }
  if (mode === 'ending') { for (const b of ending.btns) if (x >= b[0] && x <= b[0] + b[2] && y >= b[1] && y <= b[1] + b[3]) { if (b[4] === 'dl') return openFull(); return onAction(); } return; }
  if (C2.MODES.includes(mode) || mode === 'talk' || mode === 'work' || mode === 'tumbang' || mode === 'jep' || mode === 'sipa' || mode === 'fish') return onAction();
});
// on-screen pad
function bindPad() {
  const joy = $('joy'), knob = $('knob'); let pid = null;
  const move = e => {
    const r = joy.getBoundingClientRect(), R0 = r.width / 2, cx = r.left + R0, cy = r.top + R0;
    let x = e.clientX - cx, y = e.clientY - cy; const d = Math.hypot(x, y), lim = R0 * 0.62;
    if (d > lim) { x = x / d * lim; y = y / d * lim; }
    knob.style.transform = `translate(${x}px,${y}px)`;
    const m = Math.min(1, Math.hypot(x, y) / lim);
    if (m < 0.18) { vk.ax = vk.ay = 0; return; }
    const k = (m - 0.18) / 0.82, ang = Math.atan2(y, x);
    vk.ax = Math.cos(ang) * (0.35 + 0.65 * k); vk.ay = Math.sin(ang) * (0.35 + 0.65 * k);
  };
  const end = e => { if (pid !== null && e.pointerId !== pid) return; pid = null; vk.ax = vk.ay = 0; knob.style.transform = ''; joy.classList.remove('on'); };
  joy.addEventListener('pointerdown', e => { e.preventDefault(); initAudio(); pid = e.pointerId; try { joy.setPointerCapture(pid); } catch (_) { } joy.classList.add('on'); move(e); });
  joy.addEventListener('pointermove', e => { if (e.pointerId === pid) { e.preventDefault(); move(e); } });
  ['pointerup', 'pointercancel', 'lostpointercapture'].forEach(n => joy.addEventListener(n, end));
  const a = $('btnE'); a.addEventListener('pointerdown', e => { e.preventDefault(); a.classList.add('on'); onAction(); });
  ['pointerup', 'pointercancel', 'pointerleave'].forEach(n => a.addEventListener(n, () => a.classList.remove('on')));
  const r = $('btnRun'); r.addEventListener('pointerdown', e => { e.preventDefault(); if (keys.has('Shift')) { keys.delete('Shift'); r.classList.remove('on'); } else { keys.add('Shift'); r.classList.add('on'); } });
}

// ------------------------------------------------------------------ drawing helpers
function R(x, y, w, h, c) { ctx.fillStyle = c; ctx.fillRect(x, y, w, h); }
// ---- the real game's 5x7 bitmap font + panels (ported from Px.java)
const FONT = {"A":[14,17,17,31,17,17,17],"B":[30,17,17,30,17,17,30],"C":[14,17,16,16,16,17,14],"D":[30,17,17,17,17,17,30],"E":[31,16,16,30,16,16,31],"F":[31,16,16,30,16,16,16],"G":[14,17,16,23,17,17,14],"H":[17,17,17,31,17,17,17],"I":[14,4,4,4,4,4,14],"J":[7,2,2,2,2,18,12],"K":[17,18,20,24,20,18,17],"L":[16,16,16,16,16,16,31],"M":[17,27,21,21,17,17,17],"N":[17,25,21,19,17,17,17],"O":[14,17,17,17,17,17,14],"P":[30,17,17,30,16,16,16],"Q":[14,17,17,17,21,18,13],"R":[30,17,17,30,20,18,17],"S":[15,16,16,14,1,1,30],"T":[31,4,4,4,4,4,4],"U":[17,17,17,17,17,17,14],"V":[17,17,17,17,17,10,4],"W":[17,17,17,21,21,27,17],"X":[17,17,10,4,10,17,17],"Y":[17,17,10,4,4,4,4],"Z":[31,1,2,4,8,16,31],"0":[14,17,19,21,25,17,14],"1":[4,12,4,4,4,4,14],"2":[14,17,1,2,4,8,31],"3":[14,17,1,6,1,17,14],"4":[2,6,10,18,31,2,2],"5":[31,16,30,1,1,17,14],"6":[6,8,16,30,17,17,14],"7":[31,1,2,4,8,8,8],"8":[14,17,17,14,17,17,14],"9":[14,17,17,15,1,2,12],".":[0,0,0,0,0,12,12],",":[0,0,0,0,12,4,8],"!":[4,4,4,4,4,0,4],"?":[14,17,1,2,4,0,4],"'":[4,4,8,0,0,0,0],"-":[0,0,0,31,0,0,0],":":[0,12,12,0,12,12,0],";":[0,12,12,0,12,4,8],"/":[1,1,2,4,8,16,16],"(":[2,4,8,8,8,4,2],")":[8,4,2,2,2,4,8],"+":[0,4,4,31,4,4,0],"=":[0,0,31,0,31,0,0],"%":[17,18,2,4,8,18,17],"\"":[10,10,0,0,0,0,0],"#":[10,31,10,10,31,10,10],"*":[0,21,14,31,14,21,0],"_":[0,0,0,0,0,0,31],">":[16,8,4,2,4,8,16],"<":[1,2,4,8,4,2,1],"^":[10,31,31,31,14,4,0],"`":[0,1,2,20,8,0,0],"~":[4,4,31,14,10,17,0],"&":[17,10,4,10,17,0,0],"[":[28,16,16,16,16,16,28],"]":[7,1,1,1,1,1,7]};
const FCH = Object.keys(FONT).join(''), FIDX = {}; for (let i = 0; i < FCH.length; i++) FIDX[FCH[i]] = i;
const C = { K: '#1a1c2c', WH: '#f4f4f4', NAVY: '#29366f', DGRAY: '#333c57', YELLOW: '#ffcd75', ORANGE: '#ef7d57', LIME: '#a7f070', GRAY: '#566c86', LGRAY: '#94b0c2', GREEN: '#38b764', RED: '#b13e53', PINK: '#ff77a8', CYAN: '#73eff7', SKYB: '#41a6f6', SOFTRED: '#ff6b6b' };
const gcache = {};
function glyphSheet(color) {
  let c = gcache[color]; if (c) return c;
  c = document.createElement('canvas'); c.width = FCH.length * 6; c.height = 7; const x = c.getContext('2d'); x.fillStyle = color;
  for (let i = 0; i < FCH.length; i++) { const g = FONT[FCH[i]]; for (let r = 0; r < 7; r++) for (let col = 0; col < 5; col++) if (g[r] & (1 << (4 - col))) x.fillRect(i * 6 + col, r, 1, 1); }
  return gcache[color] = c;
}
const normCh = ch => { ch = ch.toUpperCase(); return ch === 'Ñ' ? 'N' : (ch === '’' || ch === '‘') ? "'" : (ch === '“' || ch === '”') ? '"' : ch; };
function pxText(s, x, y, sc, color) { const sh = glyphSheet(color); let cx = x; for (const ch of String(s)) { const i = FIDX[normCh(ch)]; if (i !== undefined) ctx.drawImage(sh, i * 6, 0, 5, 7, cx, y, 5 * sc, 7 * sc); cx += 6 * sc; } }
const pxW = (s, sc) => Math.max(0, String(s).length * 6 * sc - sc);
function pxS(s, x, y, sc, color) { pxText(s, x + sc, y + sc, sc, C.K); pxText(s, x, y, sc, color); }
function pxC(s, cx, y, sc, color) { pxS(s, Math.round(cx - pxW(s, sc) / 2), y, sc, color); }
function T(s, x, y, o = {}) {   // legacy text calls -> real pixel font
  const size = o.size || 10, sc = size <= 12 ? 1 : size <= 20 ? 2 : 3;
  const base = o.base === 'middle' ? 3.5 * sc : 7 * sc - sc; let tx = x; const w = pxW(s, sc);
  if (o.align === 'center') tx = Math.round(x - w / 2); else if (o.align === 'right') tx = Math.round(x - w);
  const ty = Math.round(y - base);
  if (o.stroke === false) pxText(s, tx, ty, sc, o.color || C.WH); else pxS(s, tx, ty, sc, o.color || C.WH);
}
function wrapChars(text, max) { const out = []; let cur = ''; for (const w of String(text).split(' ')) { if (!cur) cur = w; else if (cur.length + 1 + w.length <= max) cur += ' ' + w; else { out.push(cur); cur = w; } } if (cur) out.push(cur); return out; }
function wrap(s, maxW, size) { return wrapChars(s, Math.max(4, Math.floor(maxW / 6))); }
function panel(x, y, w, h, fill = C.K, edge = C.WH) {   // notched corners
  ctx.fillStyle = edge; ctx.fillRect(x + 1, y, w - 2, h); ctx.fillRect(x, y + 1, w, h - 2);
  ctx.fillStyle = fill; ctx.fillRect(x + 2, y + 1, w - 4, h - 2); ctx.fillRect(x + 1, y + 2, w - 2, h - 4);
}
function pframe(x, y, w, h, fill, border) { panel(x, y, w, h, C.K, C.K); panel(x + 1, y + 1, w - 2, h - 2, border, border); panel(x + 2, y + 2, w - 4, h - 4, C.K, C.K); panel(x + 3, y + 3, w - 6, h - 6, fill, fill); }
function sprite(key, x, y, dir, wf, scale = 1, alpha = 1) {
  const row = ROW[key] ?? 0, fr = [0, 1, 0, 3][((wf % 4) + 4) % 4];
  const sx = (dir * 4 + fr) * 48, sy = row * 64;
  if (alpha < 1) ctx.globalAlpha = alpha;
  ctx.drawImage(charsImg, sx, sy, 48, 64, Math.round(x - 24 * scale), Math.round(y - 56 * scale), 48 * scale, 64 * scale);
  if (alpha < 1) ctx.globalAlpha = 1;
}
function face(key, x, y, size) {
  const row = ROW[key] ?? 0; ctx.drawImage(charsImg, 12, row * 64 + 10, 24, 24, x, y, size, size);
}
function portrait(key, x, y, size, mood) { panel(x - 2, y - 2, size + 4, size + 4, C.SKYB, C.K); face(key, x, y, size); }

// ------------------------------------------------------------------ world drawing
const cam = { x: 0, y: 0 };
function drawWorld() {
  const m = G.map, me = G.me;
  let cx = 0, cy = 0;
  if (m.w > W) cx = clamp(Math.round(me.x - W / 2), 0, m.w - W);
  if (m.h > H) cy = clamp(Math.round(me.y - H / 2 - 20), 0, m.h - H);
  cam.x = cx; cam.y = cy;
  const sh = shake > 0 ? [(Math.random() - 0.5) * shake * 0.5, (Math.random() - 0.5) * shake * 0.5] : [0, 0];
  ctx.save(); ctx.translate(sh[0], sh[1]);
  R(-20, -20, W + 40, H + 40, '#1a1c2c');
  const ox = m.w < W ? Math.round((W - m.w) / 2) : 0, oy = m.h < H ? Math.round((H - m.h) / 2) : 0;
  ctx.drawImage(m.bg, cx, cy, Math.min(W, m.w), Math.min(H, m.h), ox, oy, Math.min(W, m.w), Math.min(H, m.h));
  ctx.save(); ctx.translate(ox - cx, oy - cy);
  drawSpots(m);
  const items = [];
  for (const p of m.props) {
    const [x, y, sx, sy, w, h, offx, offy] = p;
    if (x < cx - 150 || x > cx + W + 150 || y < cy - 30 || y > cy + H + 200) continue;
    items.push({ y, f: () => ctx.drawImage(m.atlas, sx, sy, w, h, x + offx, y + offy, w, h) });
  }
  for (const f of G.friends) if (f.map === m.id) items.push({ y: f.y, f: () => { const b = Math.sin(frame * 0.05 + f.x) > 0.85 ? 1 : 0; sprite(f.key, f.x, f.y - b, 0, 0); label(NAMES[f.key].toUpperCase(), f.x, f.y - 62); } });
  for (const n of G.npcs) if (n.map === m.id) items.push({ y: n.y, f: () => { sprite(n.key, n.x, n.y, n.dir, n.moving ? Math.floor(n.walk) : 0); label(NAMES[n.key].toUpperCase(), n.x, n.y - 62); if (n.bubbleT > 0) bubble(n.bubble, n.x, n.y - 70); } });
  if (m.id === 'house') items.push({ y: G.kim.y, f: () => { sprite('kim', G.kim.x, G.kim.y, 0, 0); label('NANAY KIM', G.kim.x, G.kim.y - 62); } });
  if (G.carabao && m.id === 'bukid' && caraImg) { const c = G.carabao; items.push({ y: c.y, f: () => drawCara(c) }); }
  if (G.dogChase && dogsImg) G.dogs.forEach((d, i) => items.push({ y: d.y, f: () => drawDog(d, i) }));
  items.push({ y: me.y, f: () => { sprite('player', me.x, me.y, me.dir, me.moving ? Math.floor(me.walk) : 0); label(G.name, me.x, me.y - 62, '#ffcd75'); } });
  items.sort((a, b) => a.y - b.y); for (const it of items) it.f();
  // particles
  for (const p of G.parts) { ctx.globalAlpha = Math.max(0, p.life * 2); R(Math.round(p.x), Math.round(p.y), 2, 2, p.c); } ctx.globalAlpha = 1;
  // interaction prompt
  if (G.near && mode === 'world') {
    const o = G.near, bob = Math.sin(frame * 0.12) * 2;
    const ty = (o.kind === 'dust' || o.kind === 'pump' || o.kind === 'coop') ? o.y - 24 : o.y - 78;
    T('[E] ' + o.label, o.x, ty + bob, { align: 'center', size: 9, color: '#ffcd75' });
  }
  drawObjective(cx, cy, ox, oy);
  ctx.restore(); ctx.restore();
}
function drawDog(d, i) {
  const cell = (frame + i * 5) % 40 < 8 ? 5 : (d.moving ? Math.floor(d.walk) % 4 : 4);
  ctx.save(); ctx.translate(Math.round(d.x), Math.round(d.y)); if (d.dir === 2) ctx.scale(-1, 1);
  ctx.drawImage(dogsImg, cell * 48, d.c * 40, 48, 40, -24, -36, 48, 40); ctx.restore();
}
function drawCara(c) {
  const cell = c.moving ? Math.floor(c.walk) % 4 : 4;
  ctx.save(); ctx.translate(Math.round(c.x), Math.round(c.y)); if (c.dir === 2) ctx.scale(-1, 1);
  ctx.drawImage(caraImg, cell * 112, (G.cq === 2 ? 1 : 0) * 80, 112, 80, -56, -70, 112, 80); ctx.restore();
  label('BRUNO', c.x, c.y - 62);
}
function label(s, x, y, color) { pxC(s, x, Math.round(y) - 4, 1, color || C.WH); }
function bubble(s, x, y) {
  const lines = wrapChars(s, 24), w = Math.max(...lines.map(l => pxW(l, 1))) + 12, h = lines.length * 10 + 8;
  panel(Math.round(x - w / 2) - 1, y - h - 1, w + 2, h + 2, C.K, C.K); panel(Math.round(x - w / 2), y - h, w, h, '#fff4dc', '#fff4dc'); R(x - 3, y, 6, 3, '#fff4dc');
  lines.forEach((l, i) => pxText(l, Math.round(x - w / 2) + 6, y - h + 5 + i * 10, 1, C.K));
}
function drawSpots(m) {
  if (m.id !== 'village' || !G.task || G.task.type !== T_SWEEP) return;
  G.task.dust.forEach((d, i) => {
    if (d) return; const s = m.spots['dust' + i];
    for (let k = 0; k < 9; k++) R(s[0] - 14 + ((k * 7) % 26), s[1] - 8 + ((k * 5) % 14), 3, 2, k % 2 ? '#8a5a3c' : '#c9a24f');
  });
}
// objective arrow: BFS over exits to know which door to point at
function nextHop(from, to) {
  if (from === to) return null; const q = [from], prev = { [from]: null };
  while (q.length) { const c = q.shift(); if (c === to) break; for (const e of MAPS[c].exits) if (!(e.to in prev)) { prev[e.to] = c; q.push(e.to); } }
  if (!(to in prev)) return null; let c = to; while (prev[c] !== from) { c = prev[c]; if (c == null) return null; } return c;
}
function objective() {
  const s = G.step, t = G.task;
  if (s === 'goKim' || s === 'reportKim') return { map: 'house', x: G.kim.x, y: G.kim.y, text: s === 'goKim' ? 'PUMUNTA KAY NANAY KIM SA BAHAY' : 'BUMALIK KAY NANAY KIM' };
  if (s === 'doTask' && t) {
    if (t.type === T_BUY) { const n = G.npcs.find(n => n.key === t.shop); return { map: 'village', x: n.x, y: n.y + 24, text: `BUMILI NG ${t.item} KAY ${NAMES[t.shop].toUpperCase()}` }; }
    if (t.type === T_SWEEP) { const i = t.dust.findIndex(d => !d), sp = MAPS.village.spots['dust' + i]; return { map: 'village', x: sp[0], y: sp[1], text: `MAGWALIS NG BAKURAN (${t.dust.filter(x => x).length}/5)` }; }
    if (t.type === T_WATER) { const sp = MAPS.village.spots.pump; return { map: 'village', x: sp[0], y: sp[1], text: 'MAG-IGIB SA POSO' }; }
    const sp = MAPS.village.spots.coop; return { map: 'village', x: sp[0], y: sp[1], text: 'PAKAININ ANG MANOK SA MANUKAN' };
  }
  if (s === 'goJoem') return { map: 'village', x: 800, y: 600, text: 'MAKIPAGLARO KAY JOEM SA PLASA' };
  if (s === 'goKhate') return { map: 'pisonet', x: 428, y: 196, text: 'PUMUNTA KAY KHATE SA PISO NET' };
  if (s === 'goKyle') return { map: 'bukid', x: 1000, y: 650, text: 'MAKIPAGSIPA KAY KYLE SA BUKID' };
  if (s === 'goJose') return { map: 'sapa', x: 860, y: 410, text: 'MANGISDA KASAMA SI JOSE SA SAPA' };
  return null;
}
function drawObjective(cx, cy, ox, oy) {
  const o = G.objNow; if (!o) return;
  let tx = o.x, ty = o.y - 30;
  if (G.mapId !== o.map) { const hop = nextHop(G.mapId, o.map); if (!hop) return; const e = G.map.exits.find(e => e.to === hop); tx = e.r[0] + e.r[2] / 2; ty = e.r[1] - 14; }
  const sx = tx - cx + ox, sy = ty - cy + oy, bob = Math.sin(frame * 0.1) * 3;
  ctx.save(); ctx.setTransform(S, 0, 0, S, OX, OY);
  if (sx > 14 && sx < W - 14 && sy > 40 && sy < H - 14) {
    ctx.fillStyle = '#f9b934'; ctx.strokeStyle = '#2b160c'; ctx.lineWidth = 2; ctx.beginPath(); ctx.moveTo(sx - 7, sy - 10 + bob); ctx.lineTo(sx + 7, sy - 10 + bob); ctx.lineTo(sx, sy + bob); ctx.closePath(); ctx.stroke(); ctx.fill();
  } else {
    const mx = G.me.x - cx + ox, my = G.me.y - cy + oy - 20, a = Math.atan2(sy - my, sx - mx);
    const ex = clamp(W / 2 + Math.cos(a) * 140, 20, W - 20), ey = clamp(H / 2 + Math.sin(a) * 100, 50, H - 20);
    ctx.translate(ex, ey); ctx.rotate(a); ctx.fillStyle = '#f9b934'; ctx.strokeStyle = '#2b160c'; ctx.lineWidth = 2;
    ctx.beginPath(); ctx.moveTo(10, 0); ctx.lineTo(-6, -8); ctx.lineTo(-6, 8); ctx.closePath(); ctx.stroke(); ctx.fill();
  }
  ctx.restore();
}
function levelNo() { return G.levelDone[0] ? (G.levelDone[1] ? (G.levelDone[2] ? 4 : 3) : 2) : 1; }
const PLACE = { khate: 'PISO NET', joem: 'PLASA', cess: 'BEACH', kyle: 'BUKID', jose: 'SAPA' };
const BEATEN_IDX = { joem: 1, khate: 2, kyle: 3, jose: 4 };
function friendOpen(k) { return { joem: G.levelDone[0], khate: G.levelDone[1], cess: G.levelDone[0], kyle: G.levelDone[2], jose: G.levelDone[3] }[k]; }
function drawBanner() {
  if (banner.t <= 0) return;
  const age = 3 - banner.t, slide = age < 0.25 ? 1 - Math.pow(1 - age / 0.25, 3) : (banner.t < 0.25 ? banner.t / 0.25 : 1);
  const w = pxW(banner.s, 1) + 30, x = Math.round((W - w) / 2), y = Math.round(-26 + (46 + 26) * slide);
  pframe(x, y, w, 20, '#3a1a40', C.YELLOW); pxC(banner.s, W / 2, y + 7, 1, C.WH);
}
function drawHUD(full = true) {
  if (G.c2) { C2.hud(); return; }
  const mins = G.minutes, p = clamp((mins - DAY_START) / (DAY_END - DAY_START), 0, 1);
  panel(6, 6, 152, 34, C.K, C.WH); panel(7, 7, 150, 32, C.NAVY, C.K);
  pxText(fmtTime(mins), 14, 11, 2, mins >= DAY_END - 30 ? C.SOFTRED : C.WH);
  R(14, 30, 136, 3, C.DGRAY); R(14, 30, Math.floor(136 * p), 3, C.YELLOW); R(14 + Math.floor(132 * p), 28, 4, 7, C.ORANGE);
  panel(6, 42, 152, 11, C.K, C.WH); R(9, 45, 146, 5, C.DGRAY); R(9, 45, Math.floor(146 * G.stamina / 100), 5, G.stamina < 25 ? C.SOFTRED : C.LIME);
  panel(W - 204, 6, 198, 42, C.K, C.WH); panel(W - 203, 7, 196, 40, C.NAVY, C.K);
  const lv = levelNo();
  pxText('LV ' + (lv > 3 ? 'CLEAR!' : lv + '/3') + '  PUNTOS: ' + G.score + '  PALO: ' + G.palo, W - 196, 10, 1, G.palo > 0 ? '#ff9a8a' : C.YELLOW);
  pxText('[M] MUSIKA: ' + (soundOn ? 'ON' : 'OFF') + '  [V] BOSES: OFF', W - 196, 21, 1, soundOn ? C.LIME : C.GRAY);
  pxText('[N] MAPA   [SHIFT] TAKBO', W - 196, 32, 1, C.LGRAY);
  if (loc.t > 0 && full && mode !== 'trans') {
    const a = clamp(Math.min(loc.t / 0.6, (2.2 - loc.t) / 0.4 + 0.2), 0, 1), w = pxW(loc.s, 2) + 28;
    ctx.globalAlpha = a; panel(Math.round((W - w) / 2), 52, w, 24, C.K, C.YELLOW); pxText(loc.s, Math.round((W - pxW(loc.s, 2)) / 2), 58, 2, C.WH); ctx.globalAlpha = 1;
  }
  if (full) { drawTaskBar(); drawMiniMap(); }
  if (toast.t > 0) { ctx.globalAlpha = Math.min(1, toast.t * 2); const w = pxW(toast.s, 1) + 24, x = Math.round((W - w) / 2), y = H - 70; panel(x, y, w, 18, toast.good ? '#14532d' : '#7f1d1d', toast.good ? C.LIME : C.ORANGE); pxC(toast.s, W / 2, y + 6, 1, C.WH); ctx.globalAlpha = 1; }
  drawBanner();
}
function drawTaskBar() {
  const y0 = H - 38;
  panel(4, y0, W - 8, 34, C.K, C.WH); panel(5, y0 + 1, W - 10, 32, C.DGRAY, C.K);
  FRIENDS.forEach((f, i) => {
    const x = 10 + i * 67, beaten = BEATEN_IDX[f.key] != null && G.levelDone[BEATEN_IDX[f.key]];
    face(f.key, x, y0 + 8, 20);
    pxText(NAMES[f.key].toUpperCase(), x + 24, y0 + 8, 1, C.WH);
    let st, sc; if (beaten) { st = '` NATALO'; sc = C.LIME; } else if (!friendOpen(f.key)) { st = 'LOCKED'; sc = C.GRAY; } else { st = PLACE[f.key]; sc = C.YELLOW; }
    pxText(st, x + 24, y0 + 19, 1, sc);
  });
  R(346, y0 + 4, 1, 26, C.GRAY);
  const o = G.objNow, t = G.task; let l1, l2, c1 = C.YELLOW;
  if (t && G.step === 'doTask') { l1 = 'UTOS: ' + taskTitle(t); l2 = o ? o.text : ''; }
  else if (o) { l1 = CHAPTER[Math.min(3, levelNo())] || 'LEVEL ' + levelNo(); c1 = C.LIME; l2 = o.text; }
  else { l1 = 'WALANG UTOS NGAYON'; l2 = 'NATALO: ' + [1, 2, 3, 4].filter(i => G.levelDone[i]).length + '/5'; c1 = C.LIME; }
  pxText(l1.slice(0, 40), 354, y0 + 7, 1, c1); pxText(l2.slice(0, 40), 354, y0 + 18, 1, C.WH);
  if (t && G.step === 'doTask') {
    const left = Math.ceil(t.deadline - G.minutes), total = Math.max(16, 32 - 3 * G.tasksDone), fr = clamp(left / total, 0, 1);
    const bc = fr > 0.5 ? C.GREEN : fr > 0.25 ? C.ORANGE : (Math.floor(frame / 8) % 2 ? '#ff9a8a' : C.RED);
    R(354, y0 + 27, 150, 3, C.K); R(354, y0 + 27, Math.floor(150 * fr), 3, bc); pxText(Math.max(0, left) + ' MIN', 510, y0 + 25, 1, bc);
  }
}
// ---- minimap
function miniOf(m, bw, bh) {
  const key = bw + 'x' + bh; m.minis = m.minis || {}; if (m.minis[key]) return m.minis[key];
  const f = Math.min(bw / m.w, bh / m.h), tw = Math.max(1, Math.round(m.w * f)), th = Math.max(1, Math.round(m.h * f));
  let src = m.bg, cw = m.w, ch = m.h;
  while (cw / 2 > tw) { const c = document.createElement('canvas'); cw = Math.ceil(cw / 2); ch = Math.ceil(ch / 2); c.width = cw; c.height = ch; const x = c.getContext('2d'); x.imageSmoothingEnabled = true; x.imageSmoothingQuality = 'high'; x.drawImage(src, 0, 0, cw, ch); src = c; }
  const c = document.createElement('canvas'); c.width = tw; c.height = th; const x = c.getContext('2d'); x.imageSmoothingEnabled = true; x.imageSmoothingQuality = 'high'; x.drawImage(src, 0, 0, tw, th);
  // props (trees, houses) on top so it reads like a map
  x.imageSmoothingEnabled = true; for (const p of m.props) { const [px, py, sx, sy, w, h, ox, oy] = p; if (w > 40 || h > 40) { x.globalAlpha = 0.9; x.drawImage(m.atlas, sx, sy, w, h, (px + ox) * f, (py + oy) * f, Math.max(1, w * f), Math.max(1, h * f)); } }
  return m.minis[key] = c;
}
function markerTargets() {
  const out = [], o = G.objNow, m = G.map;
  if (o && mode !== 'ending') {
    if (G.mapId === o.map) out.push([o.x, o.y - 30, C.YELLOW]);
    else { const hop = nextHop(G.mapId, o.map); const e = hop && m.exits.find(e => e.to === hop); if (e) out.push([e.r[0] + e.r[2] / 2, e.r[1], C.CYAN]); }
  }
  for (const f of G.friends) if (f.map === m.id) out.push([f.x, f.y, C.PINK]);
  return out;
}
function mapMarkers(ix, iy, f, sz) {
  for (const [x, y, c] of markerTargets()) { const bl = Math.floor(frame / 15) % 2; R(ix + Math.round(x * f) - 1, iy + Math.round(y * f) - 1, sz, sz, c === C.YELLOW && bl ? C.RED : c); }
  R(ix + Math.round(G.me.x * f) - 1, iy + Math.round(G.me.y * f) - 1, sz, sz, C.WH);
}
function drawMiniMap() {
  const m = G.map, bw = 138, bh = 80, x = W - 144, y = 52, im = miniOf(m, bw, bh), f = im.width / m.w;
  const ix = x + 2 + Math.floor((bw - im.width) / 2), iy = y + 11 + Math.floor((bh - im.height) / 2);
  panel(x - 2, y - 2, bw + 8, bh + 16, C.K, C.WH); panel(x - 1, y - 1, bw + 6, bh + 14, C.NAVY, C.K);
  pxText('MAPA', x + 3, y + 2, 1, C.YELLOW); pxText('[N] BUO', x + bw - 38, y + 2, 1, C.LGRAY);
  ctx.drawImage(im, ix, iy); mapMarkers(ix, iy, f, 3);
  ctx.strokeStyle = 'rgba(255,255,255,.47)'; ctx.lineWidth = 1; ctx.strokeRect(ix + Math.round(cam.x * f) + .5, iy + Math.round(cam.y * f) + .5, Math.round(W * f), Math.round(H * f));
}
let bigMap = false;
function drawBigMap() {
  R(0, 0, W, H, 'rgba(0,0,0,.8)');
  const m = G.map, bw = W - 60, bh = H - 70, im = miniOf(m, bw, bh), f = im.width / m.w, ix = Math.floor((W - im.width) / 2), iy = 40 + Math.floor((bh - im.height) / 2);
  pframe(ix - 4, iy - 4, im.width + 8, im.height + 8, C.NAVY, C.YELLOW); ctx.drawImage(im, ix, iy); mapMarkers(ix, iy, f, 5);
  pxC(m.name + '  -  MAPA', W / 2, 12, 2, C.YELLOW);
  pxC('PUTI = IKAW   PINK = KALARO   DILAW = LAYUNIN   CYAN = DAAN PALABAS   [N] ISARA', W / 2, H - 16, 1, C.LGRAY);
}
// ---- lighting (same maths as the real game's drawLighting)
function drawLighting() {
  if (G.c2) { C2.light(); return; }
  const m = G.map, p = clamp((G.minutes - DAY_START) / (DAY_END - DAY_START), 0, 1);
  if (m.indoor) { if (m.id === 'pisonet') R(0, 0, W, H, 'rgba(20,10,60,.27)'); else R(0, 0, W, H, 'rgba(255,190,110,.1)'); }
  else {
    R(0, 0, W, H, `rgba(255,168,90,${50 * Math.max(0, 1 - 2 * p) / 255})`); R(0, 0, W, H, `rgba(255,120,50,${74 * Math.pow(Math.max(0, 2 * p - 1), 1.4) / 255})`);
    if (m.id === 'jungle') R(0, 0, W, H, 'rgba(10,50,30,.23)');
    ctx.fillStyle = `rgba(255,245,190,${(14 + 8 * Math.sin(frame * 0.02)) / 255})`;
    for (let i = 0; i < 5; i++) { const rx = i * 150 - 40 + Math.sin(frame * 0.01 + i) * 14; ctx.beginPath(); ctx.moveTo(rx, 0); ctx.lineTo(rx + 34, 0); ctx.lineTo(rx + 150, H); ctx.lineTo(rx + 116, H); ctx.closePath(); ctx.fill(); }
  }
  for (let i = 0; i < 4; i++) { ctx.fillStyle = `rgba(0,0,0,${(50 - i * 11) / 255})`; const t = 5; ctx.fillRect(i * t, i * t, W - 2 * i * t, t); ctx.fillRect(i * t, H - (i + 1) * t, W - 2 * i * t, t); ctx.fillRect(i * t, i * t + t, t, H - 2 * i * t - 2 * t); ctx.fillRect(W - (i + 1) * t, i * t + t, t, H - 2 * i * t - 2 * t); }
}
// ---- dialogue + cinematic close-up (like the real game)
let lastSpeaker = null; const tiny = document.createElement('canvas'); tiny.width = 48; tiny.height = 27; const tctx = tiny.getContext('2d');
function talkCinema(L) { return !!L.who || lastSpeaker; }
function drawCinema(L) {
  const who = L.who; if (who && who !== 'player') lastSpeaker = who;
  tctx.imageSmoothingEnabled = true; tctx.drawImage(cv, OX, OY, W * S, H * S, 0, 0, 48, 27);
  ctx.save(); ctx.imageSmoothingEnabled = true; ctx.drawImage(tiny, 0, 0, W, H); ctx.imageSmoothingEnabled = false; ctx.restore();
  R(0, 0, W, H, 'rgba(40,28,24,.35)');
  const k = lastSpeaker || 'kim', row = ROW[k] ?? 1, zoom = 4, sw = 32, sh = 38, dx = Math.round(W * 0.64 - sw * zoom / 2), dy = 262 - sh * zoom + 14;
  const bob = Math.round(Math.sin(frame * 0.08) * 1);
  ctx.drawImage(charsImg, 8, row * 64 + 4, sw, sh, dx, dy + bob, sw * zoom, sh * zoom);
}
function drawTalk() {
  const L = talk.lines[talk.i], slide = clamp(talk.t / 0.13, 0, 1), by = Math.round(H - 98 + (1 - (1 - Math.pow(1 - slide, 3))) * 110);
  pframe(14, by, W - 28, 86, '#151a38', C.YELLOW);
  const narr = !L.who;
  if (!narr) { const nm = (L.who === 'player' ? G.name : (NAMES[L.who] || L.who)).toUpperCase(), nw = pxW(nm, 1) + 18; panel(26, by - 8, nw, 16, C.YELLOW, C.K); pxText(nm, 35, by - 4, 1, C.K); }
  let remaining = Math.floor(talk.chars), y = by + 16;
  for (const ln of wrapChars(L.text, 90)) { if (remaining <= 0) break; const part = ln.slice(0, remaining); pxText(part, 31, y + 1, 1, C.K); pxText(part, 30, y, 1, narr ? '#cdeeff' : C.WH); remaining -= ln.length + 1; y += 12; }
  if (talk.chars >= L.text.length && Math.floor(frame / 20) % 2 === 0) { const px = W - 40, py = by + 70; for (let i = 0; i < 5; i++) R(px + i, py + i, 10 - 2 * i, 1, C.YELLOW); }
}
function drawMenu() {
  const m = menu, n = m.opts.length, w = 330, rh = 24, h = 38 + n * rh, x = Math.round((W - w) / 2), y = Math.max(28, Math.round((H - h) / 2 - 10));
  R(0, 0, W, H, 'rgba(0,0,0,.45)'); pframe(x, y, w, h, '#151a38', C.YELLOW);
  pxC(m.title, W / 2, y + 14, 1, C.YELLOW);
  m.rects = [];
  m.opts.forEach((o, i) => {
    const ry = y + 30 + i * rh; m.rects.push([x + 8, ry, w - 16, rh - 3]);
    panel(x + 8, ry, w - 16, rh - 3, i === m.sel ? '#3b5dc9' : C.DGRAY, C.K);
    pxText(o, x + 18, ry + 8, 1, i === m.sel ? C.WH : C.LGRAY);
  });
}
function drawWork() {
  const w = work, bw = 300, x = Math.round((W - bw) / 2), y = 292;
  pframe(x - 14, y - 34, bw + 28, 64, '#151a38', C.YELLOW);
  pxC(w.label, W / 2, y - 22, 1, C.YELLOW);
  panel(x, y - 6, bw, 16, C.K, C.WH); R(x + 2, y - 4, bw - 4, 12, C.DGRAY); R(x + 2, y - 4, Math.floor((bw - 4) * (w.prog / w.need)), 12, C.LIME);
  pxC(coarse ? 'TAP ANG E NANG MABILIS!' : 'PINDUTIN ANG E / SPACE NANG MABILIS!', W / 2, y + 16, 1, C.WH);
}
const coarse = matchMedia('(pointer:coarse)').matches;

// ------------------------------------------------------------------ minigame drawing
function drawTumbang() {
  const T0 = tl;
  // sky + ground
  const g = ctx.createLinearGradient(0, 0, 0, 150); g.addColorStop(0, '#41a6f6'); g.addColorStop(1, '#a8e0ff'); ctx.fillStyle = g; ctx.fillRect(0, 0, W, 150);
  R(0, 150, W, H - 150, '#d9b27a'); for (let i = 0; i < 90; i++) R((i * 97) % W, 150 + ((i * 53) % 210), 3 + i % 4, 2, i % 3 ? '#c99d63' : '#e8c892');
  R(0, 146, W, 8, '#38b764'); for (let x = 0; x < W; x += 16) R(x, 140 + (x % 3) * 2, 6, 8, '#2f7a3a');
  // trees
  for (const tx of [60, 560]) { R(tx - 5, 70, 10, 76, '#5a3a28'); ctx.fillStyle = '#2f8f4e'; ctx.beginPath(); ctx.arc(tx, 62, 34, 0, 7); ctx.fill(); ctx.fillStyle = '#4aa347'; ctx.beginPath(); ctx.arc(tx - 8, 54, 22, 0, 7); ctx.fill(); }
  // throwing line
  R(80, 292, 480, 3, '#fff4dc');
  // can
  let canX = 320, canY = 176, rot = 0;
  if (T0.phase === 'result' && T0.hit || (T0.phase === 'end' && T0.hit)) { const k = Math.min(1, T0.t * 2); canX += k * 40; canY += Math.sin(k * Math.PI) * -30 + k * 10; rot = k * 2.6; }
  ctx.save(); ctx.translate(canX, canY); ctx.rotate(rot); R(-8, -20, 16, 22, '#94b0c2'); R(-8, -14, 16, 6, '#d93a2b'); R(-8, -20, 16, 2, '#f4f4f4'); ctx.restore();
  R(canX - 14, 180, 28, 4, 'rgba(0,0,0,.2)');
  // joem + player
  sprite('joem', 470, 205, 2, 0, 2); T('JOEM', 470, 118, { align: 'center', size: 9 });
  sprite('player', 170, 330, 1, 0, 2);
  // slipper in flight
  if (T0.phase === 'fly') {
    const k = T0.fly, sx = 190, sy = 290, ex = T0.hit ? 320 : 320 + (T0.m < 0.5 ? -90 : 90), ey = T0.hit ? 170 : 200;
    const x = sx + (ex - sx) * k, y = sy + (ey - sy) * k - Math.sin(k * Math.PI) * 90;
    ctx.save(); ctx.translate(x, y); ctx.rotate(k * 12); R(-6, -3, 12, 6, '#d93a2b'); R(-6, -3, 12, 2, '#fff4dc'); ctx.restore();
  }
  // aim bar
  const bx = 170, by = 24, bw = 300, zone = tlZone();
  panel(bx - 10, by - 8, bw + 20, 36, '#14162a', '#f9b934');
  R(bx, by, bw, 18, '#7f1d1d'); R(bx + bw * (0.5 - zone), by, bw * zone * 2, 18, '#38b764');
  const mx = bx + bw * T0.m; R(mx - 3, by - 4, 6, 26, '#fff4dc'); R(mx - 1, by - 4, 2, 26, '#2b160c');
  // HUD
  T('BUHAY: ' + '^'.repeat(Math.max(0, T0.lives)) + '-'.repeat(3 - Math.max(0, T0.lives)), 14, 340, { size: 12, color: '#ef7d57' });
  T(`ROUND ${T0.round}/5   TAMA ${T0.hits}/3`, W - 14, 340, { size: 12, align: 'right' });
  if (T0.phase === 'aim') T(coarse ? 'TAP PARA IBATO!' : 'E / SPACE / TAP PARA IBATO!', W / 2, 330, { align: 'center', size: 11, color: '#ffcd75' });
  if (T0.phase === 'result') T(T0.msg, W / 2, 250, { align: 'center', size: 24, color: T0.hit ? '#a7f070' : '#ef7d57', font: '"Lilita One","Arial Rounded MT Bold",sans-serif', sw: 5 });
  if (T0.phase === 'end') { R(0, 130, W, 90, 'rgba(11,60,140,.92)'); T(T0.win ? 'PANALO KA!' : 'NATALO KA!', W / 2, 180, { align: 'center', size: 30, color: T0.win ? '#a7f070' : '#ef7d57', sw: 5, font: '"Lilita One","Arial Rounded MT Bold",sans-serif' }); T(coarse ? 'TAP PARA MAGPATULOY' : 'PINDUTIN ANG E', W / 2, 206, { align: 'center', size: 11 }); }
}
function drawJep() {
  const g = ctx.createLinearGradient(0, 0, 0, H); g.addColorStop(0, '#0b3c8c'); g.addColorStop(1, '#1a1c2c'); ctx.fillStyle = g; ctx.fillRect(0, 0, W, H);
  for (let i = 0; i < 40; i++) R((i * 71) % W, (i * 37) % 200, 2, 2, 'rgba(255,255,255,.35)');
  sprite('khate', 150, 170, 0, 0, 2.4); sprite('player', 490, 170, 1, 0, 2.4);
  T('KHATE', 150, 40, { align: 'center', size: 14, color: '#ff77a8' }); T(G.name, 490, 40, { align: 'center', size: 14, color: '#ffcd75' });
  T(String(jep.you), 150, 70, { align: 'center', size: 26 }); T(String(jep.me), 490, 70, { align: 'center', size: 26 });
  T('UNANG MAKA-3 PUNTOS', W / 2, 30, { align: 'center', size: 11, color: '#a7f070' });
  const big = '"Apple Color Emoji","Segoe UI Emoji","Noto Color Emoji",sans-serif';
  if (jep.phase === 'count') { const n = Math.floor(jep.t / 0.4); T(['BATO...', 'BATO-BATO...', 'PIK!'][Math.min(2, n)], W / 2, 150, { align: 'center', size: 26, color: '#ffcd75', font: '"Lilita One","Arial Rounded MT Bold",sans-serif', sw: 5 }); }
  if (jep.phase === 'show' || jep.phase === 'end') {
    T(JEP_E[jep.theirs], W / 2 - 80, 160, { align: 'center', size: 50, font: big, stroke: false }); T(JEP_E[jep.mine], W / 2 + 80, 160, { align: 'center', size: 50, font: big, stroke: false });
    T(jep.res, W / 2, 210, { align: 'center', size: 20, color: jep.res.startsWith('PUNTOS MO') ? '#a7f070' : (jep.res === 'TABLA!' ? '#fff4dc' : '#ef7d57'), sw: 4 });
  }
  if (jep.phase === 'pick' || jep.phase === 'count') {
    for (let i = 0; i < 3; i++) {
      const bx = 120 + i * 140, sel = jep.mine === i;
      panel(bx, 250, 120, 90, sel ? '#2f4cd6' : '#232846', '#f9b934');
      T(JEP_E[i], bx + 60, 298, { align: 'center', size: 38, font: big, stroke: false }); T(`${i + 1}  ${JEP[i]}`, bx + 60, 328, { align: 'center', size: 11, stroke: false });
    }
    if (jep.phase === 'pick') T(coarse ? 'PILIIN ANG GAGAMITIN MO!' : 'PINDUTIN ANG 1, 2, 3 O I-TAP', W / 2, 238, { align: 'center', size: 11, color: '#ffcd75' });
  }
  if (jep.phase === 'end') { R(0, 100, W, 130, 'rgba(11,60,140,.94)'); T(jep.win ? 'PANALO KA!' : 'NATALO KA!', W / 2, 160, { align: 'center', size: 32, color: jep.win ? '#a7f070' : '#ef7d57', sw: 5, font: '"Lilita One","Arial Rounded MT Bold",sans-serif' }); T(coarse ? 'TAP PARA MAGPATULOY' : 'PINDUTIN ANG E', W / 2, 196, { align: 'center', size: 12 }); }
}
function drawEnding() {
  const E = ending, g = ctx.createLinearGradient(0, 0, 0, H); g.addColorStop(0, '#14529f'); g.addColorStop(1, '#1a1c2c'); ctx.fillStyle = g; ctx.fillRect(0, 0, W, H);
  const f = '"Lilita One","Arial Rounded MT Bold","Trebuchet MS",sans-serif';
  T(E.finished ? 'KAIN NA!' : 'UWIAN NA!', W / 2, 62, { align: 'center', size: 34, color: '#f9b934', font: f, sw: 6 });
  sprite('kim', 230, 190, 0, 0, 2.2); sprite('player', 410, 190, 0, 0, 2.2);
  panel(120, 214, 400, 88, '#14162a', '#f9b934');
  T(E.rank, W / 2, 240, { align: 'center', size: 18, color: '#a7f070', font: f, stroke: false });
  T(E.desc, W / 2, 258, { align: 'center', size: 10, stroke: false });
  T(`PUNTOS: ${G.score}   UTOS: ${G.tasksDone}/3   PANALO: ${G.wins}   PALO: ${G.palo}`, W / 2, 276, { align: 'center', size: 11, color: '#ffcd75', stroke: false });
  if (!E.finished) T('Hindi pa natapos ang lahat ng level. Subukan ulit!', W / 2, 294, { align: 'center', size: 9, color: '#ef7d57', stroke: false });
  E.btns = [[110, 320, 200, 30, 'again'], [330, 320, 200, 30, 'dl']];
  panel(110, 320, 200, 30, '#2f4cd6', '#f9b934'); T('↻ MAGLARO ULIT' + (coarse ? '' : ' (E)'), 210, 340, { align: 'center', size: 12, stroke: false });
  panel(330, 320, 200, 30, '#38b764', '#ffffff'); T('⬇ FULL VERSION' + (coarse ? '' : ' (F)'), 430, 340, { align: 'center', size: 12, stroke: false, color: '#0d2b14' });
}

// ================================================================== KABANATA 2
/* KABANATA 2 (web / phone) - "ANG HAPON AT GABI SA BARANGAY MAY BITAW"
   Tanghalian -> Hapon (saranggola) -> siesta -> Paglubog ng araw -> Gabi (gitara + kuwento ni Lolo Jholo) -> Wakas.
   Gumagamit ng engine ng game.js (mapa, tauhan, dialogue, joystick). */
const C2 = (() => {
  const MODES = ['card', 'kite', 'sunset', 'scare'];
  let card = null, kite = null, sun = null, sc = null, last = 0;
  const T = () => G.c2;
  const fr = key => G.friends.find(f => f.key === key);
  const nc = key => G.npcs.find(n => n.key === key);
  const sayK = (who, text, mood) => say(who, text, mood);
  const hmin = m => Math.floor(m);

  // ------------------------------------------------------------ start
  function start() {
    G.c2 = { zone: 0, clock: 14 * 60 + 30, kiteQuest: false, mat: [false, false, false, false], doneKite: false, doneToon: false, napCalled: false, songs: 0, storyDone: false, fails: 0 };
    G.levelDone = [true, true, true, true, true]; G.dogEvents = 9; G.task = null; G.step = 'free'; G.noCinema = false;
    G.minutes = 13 * 60 + 20; G.map = maps.house; G.mapId = 'house';
    G.me.x = 320; G.me.y = 292; G.me.dir = 1; G.kim.map = 'house'; G.kim.x = 190; G.kim.y = 172; G.kim.dir = 0;
    mode = 'world'; showLoc(maps.house.name);
    startTalk([
      sayK('', 'Pagkatapos ng isang buong umaga ng laro at utos, kumakalam na ang sikmura ni {name}.'),
      sayK('kim', '{name}! KAIN NA! MAINIT PA ANG SINIGANG, BAGO PA LANG LUTO!', 'masaya'),
      sayK('player', 'OPO, NAY! GUTOM NA GUTOM NA PO AKO!', 'masaya'),
      sayK('kim', 'HUGASAN MO MUNA ANG KAMAY MO, TAPOS UMUPO KA NA. SINIGANG NA BABOY ITO, MAY KANGKONG PA!'),
    ], () => showCard('TANGHALIAN', 'Mainit na sinigang at tawanan sa hapag-kainan.', 2.6, () => {
      mode = 'world';
      startTalk([
        sayK('kim', 'BUSOG KA NA BA, ANAK? DAHAN-DAHAN SA PAGKAIN, BAKA MABULUNAN KA!'),
        sayK('player', 'OPO, NAY! BUSOG NA BUSOG NA PO AKO!', 'masaya'),
        sayK('kim', 'ANG DAMI MONG NILARO KANINA, HA! SIGE, BASTA\'T KUMAKAIN KA NANG MAAYOS.', 'masaya'),
      ], () => showCard('KABANATA 2', 'ANG HAPON AT GABI SA BARANGAY MAY BITAW', 3.2, startAfternoon, 1));
    }));
  }

  function startAfternoon() {
    const c = T(); c.zone = 0; c.clock = 14 * 60 + 30; G.minutes = c.clock;
    G.map = maps.house; G.mapId = 'house'; G.me.x = 320; G.me.y = 292; G.me.dir = 1; G.kim.map = 'house';
    const k = fr('kyle'); k.map = 'village'; k.x = 430; k.y = 478; k.dir = 2;
    for (const f of G.friends) if (f.key !== 'kyle') { f.map = 'none'; }
    mode = 'world'; showLoc(maps.house.name);
    startTalk([
      sayK('', 'Tapos nang kumain. Tanghaling-tapat na, mainit sa labas at tahimik ang buong Barangay May Bitaw.'),
      sayK('kim', '{name}, MAMAYA PA TAYO MAG-SIESTA. HABANG WALA PA, MAGLARO KA MUNA SA LABAS. PERO HUWAG KANG LALAYO, HA?'),
      sayK('kim', 'SI KYLE, NASA KANTO, GUSTONG MAGPALIPAD NG SARANGGOLA. TULUNGAN MO SIYA!', 'masaya'),
      sayK('player', 'OPO, NAY! TATAWAGIN NIYO PO AKO PAG SIESTA NA?', 'masaya'),
      sayK('kim', 'OO, ANAK. TATAWAGIN KITA. SIGE NA, LARO KA NA!', 'masaya'),
    ], () => bannerShow('MAGLARO! KAUSAPIN SI KYLE SA KANTO'));
  }

  // ------------------------------------------------------------ cards
  function showCard(big, small, dur, then, bg) { card = { big, small, t: 0, dur, then, bg: bg || 0 }; mode = 'card'; }

  // ------------------------------------------------------------ hotspots
  function matCount() { return T().mat.filter(Boolean).length; }
  function got(i, name) { T().mat[i] = true; SFX.ok && SFX.ok(); bannerShow('NAKUHA: ' + name + '  (' + matCount() + '/4)'); }
  function near() {
    const c = T(), me = G.me, m = G.map.id, L = [];
    const H = (x, y, r, label, act) => L.push({ kind: 'c2', x, y, r, label, act });
    if (c.zone === 0) {
      if (m === 'house') H(G.kim.x + 8, G.kim.y + 10, 52, 'KAUSAPIN SI NANAY KIM', kimTalk);
      if (m === 'village') {
        const ky = fr('kyle'), lo = nc('lolo'), re = nc('reina'), ne = nc('nena');
        H(ky.x, ky.y - 4, 46, 'KAUSAPIN SI KYLE', kyleTalk);
        if (re) H(re.x, re.y, 46, 'KAUSAPIN SI ALING REINA', reinaTalk);
        if (lo) H(lo.x, lo.y, 40, 'KAUSAPIN SI LOLO JHOLO', () => startTalk([
          sayK('lolo', 'AY, {name}! MAMAYA, PAGKATAPOS NG PAGLUBOG NG ARAW, MAGKUKUWENTO AKO SA TABING-DAGAT.', 'masaya'),
          sayK('lolo', '\'YONG TAKOT-TAKOT NA KUWENTO! SAMA KA, HA? MAGDALA KA NG JACKET, HA HA HA!'),
          sayK('player', 'OPO, LOLO! PUPUNTA PO KAMI!', 'gulat')]));
        if (ne) H(ne.x, ne.y, 40, 'KAUSAPIN SI ALING NENA', nenaTalk);
        if (c.kiteQuest && !c.mat[0]) H(1250, 786, 46, 'PUMULOT NG TINGTING', () => startTalk([sayK('', 'Maraming tuyong tingting sa ilalim ng mga niyog. Pumili ka ng mga tuwid at matibay.')], () => got(0, 'TINGTING')));
        H(2700, 440, 50, 'MAGPUNTA SA DAGAT (MAMAYA PA)', () => startTalk([sayK('', 'Mamaya pa ang dagat. Hintayin muna ang tawag ni Nanay at ang paglubog ng araw.')]));
      }
    } else if (c.zone === 1 && m === 'beach') {
      H(640, 436, 70, 'UMUPO AT PANOORIN ANG SUNSET', startSunset);
    } else if (c.zone === 2 && m === 'beach') {
      const ky = fr('kyle'), lo = nc('lolo');
      H(ky.x, ky.y + 4, 52, c.songs ? 'ISA PANG KANTA' : 'MAKINIG SA GITARA', guitar);
      H(lo.x, lo.y + 4, 52, 'KAUSAPIN SI LOLO JHOLO', loloStory);
    }
    let best = null, bd = 1e9;
    for (const o of L) { const d = Math.hypot(o.x - me.x, (o.y - me.y) * 1.2); if (d < o.r && d < bd) { best = o; bd = d; } }
    return best;
  }

  function kimTalk() {
    const c = T();
    if (c.kiteQuest && !c.mat[3]) {
      startTalk([
        sayK('kim', 'KANIN, ANAK? PANG-DIKIT NG SARANGGOLA? AY SIGE, MAY SOBRANG KANIN PA DITO.', 'masaya'),
        sayK('kim', 'ETO. HUWAG MONG KALIMUTANG BUMALIK PAG TINAWAG KITA, HA?'),
        sayK('player', 'OPO, NAY! SALAMAT PO!', 'masaya')], () => got(3, 'KANIN'));
    } else startTalk([sayK('kim', pick(['MAG-ENJOY KA, ANAK. SIESTA NA PAG ALAS-TRES Y MEDYA, HA!', 'UMINOM KA NG TUBIG KUNG MAINIT, ANAK!', 'HUWAG KANG MAGPAPAHULI SA ARAW, MASUSUNOG ANG BALAT MO!']), 'masaya')]);
  }
  function reinaTalk() {
    const c = T();
    if (c.kiteQuest && !c.mat[1]) {
      startTalk([
        sayK('reina', 'OY {name}! PAPEL PARA SA SARANGGOLA, \'NO? MERON AKONG SOBRANG PULA AT DILAW DITO!', 'masaya'),
        sayK('reina', 'LIBRE NA \'YAN, BASTA\'T HUWAG MONG ILALAGLAG SA PUTIK! ETO.'),
        sayK('player', 'SALAMAT PO, ALING REINA!', 'masaya')], () => got(1, 'PAPEL'));
    } else startTalk([sayK('reina', pick(['{name}! BUKAS ANG TINDAHAN HANGGANG GABI!', 'MAINIT NGAYON, \'NO? MAG-IINGAT SA LABAS!']), 'masaya')]);
  }
  function nenaTalk() {
    const c = T();
    if (c.kiteQuest && !c.mat[2]) {
      startTalk([
        sayK('nena', 'SARANGGOLA? AY NAKU, ETO ANG SINULID KO, \'YONG MATIBAY PARA HINDI MAPUTOL!', 'masaya'),
        sayK('nena', 'ALAM MO BA, MAGKUKUWENTO DAW SI LOLO JHOLO SA DAGAT MAMAYA. \'YONG TAKOT-TAKOT NA KUWENTO PA RAW!'),
        sayK('player', 'TALAGA PO? PUPUNTA PO KAMI!', 'gulat')], () => got(2, 'SINULID'));
    } else startTalk([sayK('nena', 'HELLO, {name}! MAGANDA ANG HANGIN NGAYON, PERFECT SA SARANGGOLA!', 'masaya')]);
  }
  function kyleTalk() {
    const c = T(), have = matCount();
    if (!c.kiteQuest) {
      startTalk([
        sayK('kyle', 'PARE! {name}! GUSTO MO BANG MAGPALIPAD NG SARANGGOLA? KASO WALA PA AKONG GAMIT!', 'masaya'),
        sayK('kyle', 'KAILANGAN NATIN NG TINGTING, PAPEL, SINULID AT KANIN PANG-DIKIT. TAYO MISMO ANG GAGAWA!'),
        sayK('kyle', 'TINGTING: SA MGA NIYOG SA SILANGAN. PAPEL: KAY ALING REINA. SINULID: KAY ALING NENA. KANIN: KAY NANAY KIM!'),
        sayK('player', 'SIGE! HAHANAPIN KO LAHAT \'YAN!', 'masaya'),
        sayK('kyle', 'ABANGAN KITA DITO! OPSYONAL LANG \'TO HA. KUNG GUSTO MO LANG, PARE!', 'masaya')], () => { c.kiteQuest = true; bannerShow('SARANGGOLA: HANAPIN ANG 4 NA GAMIT'); });
    } else if (have < 4) {
      startTalk([sayK('kyle', 'KULANG PA ANG GAMIT NATIN! (' + have + '/4) TINGTING SA NIYOG, PAPEL KAY ALING REINA, SINULID KAY ALING NENA, KANIN KAY NANAY KIM.')]);
    } else if (!c.doneKite) {
      startTalk([sayK('kyle', 'WOW! KUMPLETO NA ANG GAMIT! SIGE, GAWIN NA NATIN ANG SARANGGOLA!', 'gulat'), sayK('player', 'TARA NA, PARE!', 'masaya')], startKite);
    } else {
      startTalk([sayK('kyle', 'ANG GANDA NG LIPAD NG SARANGGOLA NATIN KANINA, DI BA? MAMAYA, MAY KANTAHAN SA DAGAT, DALA KO ANG GITARA KO!', 'masaya')]);
    }
  }

  // ------------------------------------------------------------ saranggola mini-game (gawa + lipad)
  function startKite() { kite = { ph: 'build', prog: 0, t: 0, y: 220, vy: 0, time: 0, need: 14, wind: 0, bandY: 120, msg: '', res: '' }; mode = 'kite'; }
  function kiteAction() {
    const k = kite;
    if (k.ph === 'build') { k.prog += 1; SFX.tap(); if (k.prog >= 12) { k.ph = 'ready'; k.t = 0; SFX.ok && SFX.ok(); } }
    else if (k.ph === 'ready') { if (k.t > 0.4) { k.ph = 'fly'; k.t = 0; k.y = 250; k.vy = 0; k.time = 0; } }
    else if (k.ph === 'fly') { k.vy = Math.min(k.vy, 0) - 70; k.vy = Math.max(k.vy, -150); SFX.tap(); }
    else if (k.ph === 'end') {
      if (k.t < 0.6) return;
      if (k.win) { const c = T(); c.doneKite = true; kite = null; mode = 'world'; bannerShow('NAKAPAGPALIPAD NG SARANGGOLA!'); startTalk([sayK('kyle', 'ANG GALING MO, PARE! ANG TAAS NG LIPAD!', 'masaya')]); }
      else { k.ph = 'fly'; k.t = 0; k.y = 250; k.vy = 0; k.time = 0; }
    }
  }
  function kiteUpdate(dt) {
    const k = kite; k.t += dt;
    if (k.ph === 'fly') {
      k.wind += dt; k.bandY = 130 + Math.sin(k.wind * 0.7) * 60;
      k.vy += 95 * dt; k.y += k.vy * dt;
      if (k.y < 40) { k.y = 40; k.vy = 0; } if (k.y > 300) { k.y = 300; k.vy = 0; }
      if (Math.abs(k.y - k.bandY) < 34) k.time += dt; else k.time = Math.max(0, k.time - dt * 0.6);
      if (k.time >= k.need) { k.ph = 'end'; k.win = true; k.t = 0; SFX.win(); }
      else if (k.y >= 299 && k.t > 2) { k.ph = 'end'; k.win = false; k.t = 0; SFX.lose(); }
    }
  }
  function kiteDraw() {
    const k = kite;
    const g = ctx.createLinearGradient(0, 0, 0, H); g.addColorStop(0, '#5ab0ff'); g.addColorStop(1, '#bfe8ff'); ctx.fillStyle = g; ctx.fillRect(0, 0, W, H);
    for (let i = 0; i < 4; i++) { const x = (i * 190 + frame * 0.3) % 760 - 60; R(x, 40 + i * 30, 70, 14, 'rgba(255,255,255,.8)'); R(x + 14, 32 + i * 30, 40, 14, 'rgba(255,255,255,.8)'); }
    R(0, 318, W, 42, '#4aa84a'); R(0, 318, W, 4, '#2f7d32');
    ctx.fillStyle = '#2a1a10'; ctx.fillRect(90, 296, 10, 22); ctx.fillStyle = '#e8a05a'; ctx.fillRect(88, 284, 14, 14);
    if (k.ph === 'build') {
      panel(120, 80, 400, 170, C.K, C.WH); pxC('GAWIN ANG SARANGGOLA', W / 2, 96, 2, C.YELLOW);
      pxC('PINDUTIN ANG ' + (coarse ? 'BUTTON / TAP' : 'E / SPACE') + ' PARA MAGDIKIT!', W / 2, 130, 1, C.WH);
      R(170, 170, 300, 20, C.DGRAY); R(172, 172, Math.floor(296 * k.prog / 12), 16, C.LIME);
      diamond(W / 2, 215, 26, '#ef476f', 0); return;
    }
    if (k.ph === 'ready') { panel(150, 120, 340, 90, C.K, C.WH); pxC('TAPOS NA ANG SARANGGOLA!', W / 2, 140, 2, C.LIME); pxC('TAP PARA SIMULAN ANG PAGPAPALIPAD', W / 2, 176, 1, C.WH); diamond(W / 2, 100, 22, '#ef476f', frame * 0.05); return; }
    // wind band
    ctx.fillStyle = 'rgba(255,255,255,.28)'; ctx.fillRect(0, k.bandY - 34, W, 68); pxText('HANGIN', 8, k.bandY - 4, 1, 'rgba(255,255,255,.9)');
    const kx = 330 + Math.sin(frame * 0.04) * 10;
    ctx.strokeStyle = '#fff'; ctx.lineWidth = 1; ctx.beginPath(); ctx.moveTo(99, 290); ctx.quadraticCurveTo(220, 300 - (300 - k.y) * 0.1, kx, k.y + 20); ctx.stroke();
    diamond(kx, k.y, 24, '#ef476f', Math.sin(frame * 0.06) * 0.2);
    panel(W - 190, 8, 182, 36, C.K, C.WH); R(W - 184, 28, 170, 10, C.DGRAY); R(W - 184, 28, Math.floor(170 * Math.min(1, k.time / k.need)), 10, C.LIME);
    pxText('PANATILIHIN SA HANGIN', W - 184, 14, 1, C.YELLOW);
    pxC('TAP PARA UMANGAT', W / 2, 334, 1, C.WH);
    if (k.ph === 'end') { panel(150, 120, 340, 90, C.K, C.WH); pxC(k.win ? 'ANG TAAS NG LIPAD!' : 'BUMAGSAK ANG SARANGGOLA!', W / 2, 140, 2, k.win ? C.LIME : C.SOFTRED); pxC('TAP PARA ' + (k.win ? 'MAGPATULOY' : 'SUMUBOK ULIT'), W / 2, 178, 1, C.WH); }
  }
  function diamond(x, y, s, col, rot) {
    ctx.save(); ctx.translate(x, y); ctx.rotate(rot); ctx.fillStyle = col; ctx.beginPath(); ctx.moveTo(0, -s); ctx.lineTo(s * 0.7, 0); ctx.lineTo(0, s * 1.1); ctx.lineTo(-s * 0.7, 0); ctx.closePath(); ctx.fill();
    ctx.strokeStyle = '#1a1c2c'; ctx.lineWidth = 2; ctx.stroke(); ctx.beginPath(); ctx.moveTo(0, -s); ctx.lineTo(0, s * 1.1); ctx.moveTo(-s * 0.7, 0); ctx.lineTo(s * 0.7, 0); ctx.stroke();
    ctx.strokeStyle = '#ffd166'; ctx.lineWidth = 3; ctx.beginPath(); ctx.moveTo(0, s * 1.1); for (let i = 1; i <= 4; i++) ctx.lineTo(Math.sin(frame * 0.1 + i) * 6, s * 1.1 + i * 9); ctx.stroke(); ctx.restore();
  }

  // ------------------------------------------------------------ siesta -> dagat -> sunset -> gabi
  function momCall() {
    const c = T(); c.napCalled = true;
    startTalk([
      sayK('kim', '{name}! ANAK! SIESTA NA! UMUWI KA NA DITO!', 'normal'),
      sayK('player', 'OPO, NAY! PAPUNTA NA PO!', 'masaya'),
      sayK('kim', 'HUMIGA KA MUNA. MAMAYA, MAGPAPASYAL TAYO SA DAGAT PARA PANOORIN ANG PAGLUBOG NG ARAW.', 'masaya'),
    ], () => showCard('SIESTA', 'Zzz... Humiga si ' + G.name + ' sa banig habang umiihip ang hangin sa bintana.', 3.2, () => showCard('ALAS-QUATRO NG HAPON', 'Gising na! Tara na sa dagat kasama si Nanay.', 2.8, arriveBeach, 1)));
  }
  function arriveBeach() {
    const c = T(); c.zone = 1; c.clock = 16 * 60 + 30; G.minutes = c.clock;
    for (const f of G.friends) f.map = 'none'; const k = fr('kyle'), ce = fr('cess'); k.map = 'beach'; k.x = 580; k.y = 452; k.dir = 3; ce.map = 'beach'; ce.x = 700; ce.y = 452; ce.dir = 2;
    const lo = nc('lolo'); lo.map = 'beach'; lo.x = 770; lo.y = 440; lo.dir = 2;
    goMap('beach', 120, 430, 3, true);
    afterTrans(() => startTalk([
      sayK('', 'Mainit pa ang buhangin, pero malamig na ang hangin mula sa dagat. Nandito na ang lahat.'),
      sayK('cess', 'UY {name}! NANDITO KA NA! TARA, UMUPO TAYO DOON SA GITNA, MALAPIT NA ANG PAGLUBOG NG ARAW!', 'masaya')],
      () => bannerShow('PUMUNTA SA GITNA NG DAGAT AT UMUPO')));
  }
  function afterTrans(fn) { const iv = setInterval(() => { if (mode === 'world') { clearInterval(iv); fn(); } }, 120); }
  function startSunset() { sun = { t: 0, stage: 0 }; mode = 'sunset'; G.me.x = 640; G.me.y = 436; G.me.dir = 3; }
  function sunsetUpdate(dt) {
    sun.t += dt;
    if (sun.t > 9 && sun.stage === 0) {
      sun.stage = 1; mode = 'world';
      startTalk([
        sayK('', 'Dahan-dahang lumubog ang araw sa dagat. Kulay-kahel at rosas ang buong langit.'),
        sayK('cess', 'ANG GANDA... PARANG ANG TAGAL NG ARAW PERO ANG BILIS DIN.', 'masaya'),
        sayK('kyle', 'TARA NA SA GABI! KUKUNIN KO ANG GITARA KO, AT MAGKUKUWENTO PA SI LOLO JHOLO!', 'masaya'),
        sayK('player', 'ANG GANDA NG ARAW NGAYON. SALAMAT SA LAHAT!', 'masaya'),
      ], () => showCard('GABI', 'Dumilim na. Sinindihan ang parol at nagtipon ang lahat sa tabing-dagat.', 3, startNight, 2));
    }
  }
  function sunsetDraw() {
    drawWorld();
    const p = Math.min(1, sun.t / 9);
    ctx.fillStyle = `rgba(255,${Math.floor(150 - 80 * p)},${Math.floor(70 - 40 * p)},${0.18 + 0.32 * p})`; ctx.fillRect(0, 0, W, H);
    ctx.fillStyle = `rgba(40,20,80,${0.35 * p})`; ctx.fillRect(0, 0, W, H);
    pxC('PAGLUBOG NG ARAW', W / 2, 20, 2, C.YELLOW);
  }
  function startNight() {
    const c = T(); c.zone = 2; c.clock = 19 * 60 + 30; G.minutes = c.clock;
    const k = fr('kyle'), ce = fr('cess'), lo = nc('lolo'); k.map = 'beach'; k.x = 560; k.y = 452; ce.map = 'beach'; ce.x = 620; ce.y = 462; lo.map = 'beach'; lo.x = 720; lo.y = 446;
    mode = 'world'; goMap('beach', 640, 500, 1, true);
    afterTrans(() => { showLoc('TABING-DAGAT, GABI'); bannerShow('KAUSAPIN SI KYLE (GITARA) AT SI LOLO JHOLO'); });
  }
  const SONGS = ['\"MAY BITUIN SA BARANGAY\"', '\"DUYAN NG PAGKABATA\"', '\"UWI NA TAYO\"'];
  function guitar() {
    const c = T(), s = SONGS[c.songs % 3]; c.songs++;
    startTalk([sayK('kyle', 'SIGE, KAKANTAHIN KO ANG ' + s + '!', 'masaya'), sayK('', '♪ ♪ Tumugtog ang gitara habang sabay-sabay na kumanta ang mga bata. ♪ ♪'), sayK('cess', 'ANG GANDA, KYLE! ISA PA MAMAYA!', 'masaya')]);
  }
  function loloStory() {
    const c = T();
    if (c.storyDone) { startTalk([sayK('lolo', 'MATULOG NA KAYO, MGA APO. HUWAG LILINGON SA DILIM, HA HA HA!', 'masaya')], endCh2); return; }
    startTalk([
      sayK('lolo', 'SIGE, MAGKUKUWENTO AKO. PERO HUWAG KAYONG TATAKBO KAPAG NAKAKATAKOT NA, HA?', 'masaya'),
      sayK('lolo', 'DATI, NOONG BATA PA AKO, MAY BAHAY NA TAHIMIK SA GILID NG TABING-ILOG...'),
      sayK('lolo', 'KAPAG GABI, MAY NAGLALAKAD DAW SA DILIM. WALANG NAKIKITA, PERO NARIRINIG ANG KALUSKOS NG TUYONG DAHON...'),
      sayK('lolo', 'ANG SABI, SINDIHAN MO RAW ANG PAROL KAPAG LUMAPIT ANG ANINO. HUWAG LANG PAPATAYIN NG HANGIN!', 'gulat'),
      sayK('player', 'MAY... MAY NAGLALAKAD PO SA LIKOD NATIN?!', 'gulat'),
    ], startScare);
  }

  // ------------------------------------------------------------ takot na kuwento (timing)
  function startScare() { sc = { round: 0, t: 0, x: -40, ph: 'walk', fails: 0, msg: '', spd: 150 }; mode = 'scare'; }
  function scareAction() {
    const s = sc;
    if (s.ph === 'walk') {
      const inZone = Math.abs(s.x - 320) < 70;
      if (inZone) { s.ph = 'ok'; s.t = 0; s.msg = 'NAPALIBAN ANG ANINO!'; SFX.ok && SFX.ok(); }
      else { s.msg = 'MASYADO PANG MALAYO!'; s.t2 = 0.5; }
    } else if (s.ph === 'ok' || s.ph === 'hit') { if (s.t > 0.8) nextRound(); }
    else if (s.ph === 'done' && s.t > 0.8) finishScare();
  }
  function nextRound() { const s = sc; s.round++; if (s.round >= 3) { s.ph = 'done'; s.t = 0; return; } s.x = -40; s.ph = 'walk'; s.spd += 40; s.t = 0; s.msg = ''; }
  function scareUpdate(dt) {
    const s = sc; s.t += dt; if (s.t2 > 0) s.t2 -= dt;
    if (s.ph === 'walk') { s.x += s.spd * dt; if (s.x > 400) { s.ph = 'hit'; s.t = 0; s.fails++; s.msg = 'NAGULAT KA!'; shake = 12; SFX.bad(); } }
  }
  function scareDraw() {
    const s = sc; R(0, 0, W, H, '#05060d');
    const g = ctx.createRadialGradient(320, 220, 10, 320, 220, 170); g.addColorStop(0, 'rgba(255,190,90,.8)'); g.addColorStop(1, 'rgba(255,190,90,0)'); ctx.fillStyle = g; ctx.fillRect(0, 0, W, H);
    R(0, 270, W, 90, '#0d0a10');
    // parol
    R(312, 180, 16, 22, '#ffb84a'); R(316, 170, 8, 10, '#3a2a1a');
    // anino
    if (s.ph === 'walk' || s.ph === 'hit') { const ax = s.x; ctx.fillStyle = 'rgba(0,0,0,.9)'; ctx.fillRect(ax - 14, 210, 28, 70); ctx.beginPath(); ctx.arc(ax, 200, 16, 0, 7); ctx.fill(); ctx.fillStyle = '#d8d8ff'; ctx.fillRect(ax - 8, 197, 4, 4); ctx.fillRect(ax + 4, 197, 4, 4); }
    ctx.drawImage(charsImg, 8, ROW.player * 64 + 4, 32, 38, 296, 232, 48, 57);
    pxC('KUWENTO NI LOLO JHOLO  ' + (Math.min(3, s.round + 1)) + '/3', W / 2, 14, 2, C.YELLOW);
    if (s.ph === 'walk') pxC('PINDUTIN ANG ' + (coarse ? 'BUTTON' : 'E') + ' KAPAG NASA LIWANAG ANG ANINO!', W / 2, 44, 1, C.WH);
    if (s.msg) pxC(s.msg, W / 2, 318, 2, s.ph === 'hit' ? C.SOFTRED : C.LIME);
    if (s.ph === 'done') { panel(160, 100, 320, 70, C.K, C.WH); pxC('TAPOS ANG KUWENTO', W / 2, 114, 2, C.YELLOW); pxC('TAP PARA MAGPATULOY', W / 2, 146, 1, C.WH); }
    R(250, 262, 140, 3, 'rgba(255,200,100,.5)');
  }
  function finishScare() {
    const c = T(); c.storyDone = true; c.fails = sc.fails; sc = null; mode = 'world';
    startTalk([
      sayK('lolo', c.fails === 0 ? 'HA HA HA! ANG TAPANG MO, APO! WALA KANG TINAKBUHAN!' : 'HA HA HA! NAGULAT KA BA? NORMAL LANG \'YAN, ANAK!', 'masaya'),
      sayK('kim', 'HALIKA NA, {name}. UUWI NA TAYO, GABI NA. MATULOG KA NA PAGKARATING NATIN.', 'masaya'),
      sayK('player', 'OPO, NAY. SALAMAT PO SA LAHAT NGAYONG ARAW!', 'masaya'),
    ], endCh2);
  }
  function endCh2() {
    showCard('TULOG NA', 'Umuwi ang lahat. Sa dilim, naririnig pa ni ' + G.name + ' ang alon at ang gitara sa malayo...', 3.4, () => {
      card = { big: 'WAKAS NG KABANATA 2', small: 'SALAMAT SA PAGLALARO!  ANG KABANATA 3: "ANG KUWENTO NI LOLO" ay malapit na.', t: 0, dur: 9999, final: true, bg: 2 }; mode = 'card';
    }, 2);
  }

  // ------------------------------------------------------------ hooks para sa game.js
  function exitOk(e) {
    const c = T(); if (c.zone === 0 && (e.to === 'house' || e.to === 'village')) return true;
    if (c.zone === 1 && e.to === 'village') { setHint('PANOORIN MUNA ANG PAGLUBOG NG ARAW!'); return false; }
    if (c.zone === 0) setHint('MAMAYA NA ANG IBANG LUGAR. DITO MUNA SA BARANGAY!'); else setHint('GABI NA, HUWAG NANG LUMAYO.');
    return false;
  }
  function tick(dt) {
    const c = T(); if (c.zone !== 0) return;
    c.clock += dt * 0.9; G.minutes = c.clock;
    if (!c.napCalled && c.clock >= 15 * 60 + 40 && G.map.id !== 'none') momCall();
  }
  function update(dt) {
    if (mode === 'card') { card.t += dt; if (!card.final && card.t >= card.dur) { const th = card.then; card = null; th && th(); } }
    else if (mode === 'kite') kiteUpdate(dt);
    else if (mode === 'sunset') sunsetUpdate(dt);
    else if (mode === 'scare') scareUpdate(dt);
  }
  function action() {
    if (mode === 'card') {
      if (card.final) { if (card.t > 1.5) location.href = '../menu/'; return; }
      if (card.t > 0.7) { card.t = card.dur; }
    } else if (mode === 'kite') kiteAction();
    else if (mode === 'scare') scareAction();
  }
  function cardDraw() {
    R(0, 0, W, H, card.bg === 2 ? '#06081a' : card.bg === 1 ? '#1d2f5a' : '#05060d');
    if (card.bg === 1) { ctx.fillStyle = 'rgba(255,200,120,.08)'; for (let i = 0; i < 8; i++) ctx.fillRect(0, 40 + i * 40, W, 2); }
    const a = Math.min(1, card.t * 2);
    ctx.globalAlpha = a; pxC(card.big, W / 2, 130, card.big.length > 16 ? 2 : 3, C.YELLOW);
    const words = card.small.split(' '); let line = '', y = 190; const lines = [];
    for (const w of words) { if ((line + ' ' + w).trim().length > 46) { lines.push(line); line = w; } else line = (line + ' ' + w).trim(); } lines.push(line);
    for (const l of lines) { pxC(l, W / 2, y, 1, C.WH); y += 14; }
    if (card.final) { pxC((coarse ? 'TAP' : 'E') + ' PARA BUMALIK SA MENU', W / 2, 270, 1, C.LIME); }
    ctx.globalAlpha = 1;
  }
  function draw() {
    if (mode === 'card') cardDraw(); else if (mode === 'kite') kiteDraw(); else if (mode === 'sunset') sunsetDraw(); else if (mode === 'scare') scareDraw();
  }
  function light() {
    const c = T();
    if (G.map.indoor) R(0, 0, W, H, 'rgba(255,190,110,.1)');
    else if (c.zone === 0) R(0, 0, W, H, 'rgba(255,200,120,.06)');
    else if (c.zone === 1) R(0, 0, W, H, 'rgba(255,130,70,.22)');
    else { R(0, 0, W, H, 'rgba(8,12,50,.52)'); const g = ctx.createRadialGradient(W / 2, H / 2, 40, W / 2, H / 2, 260); g.addColorStop(0, 'rgba(255,180,80,.10)'); g.addColorStop(1, 'rgba(0,0,0,.35)'); ctx.fillStyle = g; ctx.fillRect(0, 0, W, H); }
  }
  function hud() {
    const c = T(), mins = c.clock, h = Math.floor(mins / 60), m = Math.floor(mins % 60), s = ((h + 11) % 12 + 1) + ':' + String(m).padStart(2, '0') + (h >= 12 ? ' PM' : ' AM');
    panel(6, 6, 152, 24, C.K, C.WH); panel(7, 7, 150, 22, C.NAVY, C.K); pxText(s, 14, 11, 2, C.WH);
    panel(W - 204, 6, 198, 24, C.K, C.WH); panel(W - 203, 7, 196, 22, C.NAVY, C.K);
    pxText('KABANATA 2' + (c.zone === 0 && c.kiteQuest ? '   GAMIT ' + matCount() + '/4' : ''), W - 196, 14, 1, C.YELLOW);
    if (loc.t > 0 && mode !== 'trans') { const a = clamp(Math.min(loc.t / 0.6, (2.2 - loc.t) / 0.4 + 0.2), 0, 1), w = pxW(loc.s, 2) + 28; ctx.globalAlpha = a; panel(Math.round((W - w) / 2), 40, w, 24, C.K, C.YELLOW); pxText(loc.s, Math.round((W - pxW(loc.s, 2)) / 2), 46, 2, C.WH); ctx.globalAlpha = 1; }
    if (toast.t > 0) { ctx.globalAlpha = Math.min(1, toast.t * 2); const w = pxW(toast.s, 1) + 24, x = Math.round((W - w) / 2), y = H - 40; panel(x, y, w, 18, toast.good ? '#14532d' : '#7f1d1d', toast.good ? C.LIME : C.ORANGE); pxC(toast.s, W / 2, y + 6, 1, C.WH); ctx.globalAlpha = 1; }
    drawBanner();
  }
  return { start, near, tick, update, action, draw, light, hud, exitOk, MODES, dbg: { get kite() { return kite; }, get sc() { return sc; }, get card() { return card; } } };
})();
function startCh2() { C2.start(); }

// ------------------------------------------------------------------ render loop
function render() {
  if (document.body.dataset.mode !== mode) document.body.dataset.mode = mode;
  ctx.setTransform(1, 0, 0, 1, 0, 0); ctx.fillStyle = '#0d0f1a'; ctx.fillRect(0, 0, cv.width, cv.height);
  ctx.setTransform(S, 0, 0, S, OX, OY); ctx.imageSmoothingEnabled = false;
  ctx.save(); ctx.beginPath(); ctx.rect(0, 0, W, H); ctx.clip();
  if (G && mode !== 'boot') {
    G.objNow = (mode === 'ending' || G.c2) ? null : objective();
    if (mode === 'tumbang') { drawTumbang(); }
    else if (mode === 'jep') { drawJep(); }
    else if (mode === 'sipa') drawSipa();
    else if (mode === 'fish') drawFish();
    else if (mode === 'ending') drawEnding();
    else if (C2.MODES.includes(mode)) C2.draw();
    else {
      drawWorld();
      const cin = mode === 'talk' && talk.lines[talk.i] && talk.lines[talk.i].who !== undefined && !G.noCinema && G.map.id !== undefined && talkCinema(talk.lines[talk.i]);
      if (cin) drawCinema(talk.lines[talk.i]); else drawLighting();
      drawHUD(!cin && !(mode === 'talk' && false));
      if (mode === 'talk') drawTalk(); if (mode === 'menu') { drawMenu(); } if (mode === 'work') drawWork(); if (bigMap && mode === 'world') drawBigMap();
    }
    if (mode === 'tumbang' || mode === 'jep') { if (toast.t > 0) { /* toasts shown after */ } }
    if (mode === 'trans' && trans) { const a = trans.phase === 0 ? trans.t / 0.22 : (trans.phase === 1 ? 1 : 1 - trans.t / 0.22); ctx.fillStyle = `rgba(13,15,26,${clamp(a, 0, 1)})`; ctx.fillRect(0, 0, W, H); }
    if (flash > 0) { ctx.fillStyle = `rgba(${flashCol},${clamp(flash, 0, 0.6)})`; ctx.fillRect(0, 0, W, H); }
  }
  ctx.restore();
}
function loop(ts) {
  const dt = Math.min(0.05, (ts - last) / 1000 || 0.016); last = ts;
  try { update(dt); render(); if ((frame & 7) === 0) audioTick(); } catch (e) { fatal(e.stack || e.message); return; }
  requestAnimationFrame(loop);
}
function fatal(msg) { const e = $('fatal'); e.style.display = 'block'; e.innerHTML = '<b>May error sa laro.</b><br><small>' + String(msg).replace(/</g, '&lt;').slice(0, 400) + '</small><br><a href="" onclick="location.reload();return false">I-reload</a>'; }

function resize() {
  const dpr = Math.min(window.devicePixelRatio || 1, 2.5), vw = innerWidth, vh = innerHeight;
  cv.width = Math.round(vw * dpr); cv.height = Math.round(vh * dpr); cv.style.width = vw + 'px'; cv.style.height = vh + 'px';
  const s = Math.min(cv.width / W, cv.height / H); S = s >= 1 ? Math.floor(s * 4) / 4 : s;
  OX = Math.round((cv.width - W * S) / 2); OY = Math.round((cv.height - H * S) / 2);
  document.body.classList.toggle('portrait', coarse && vh > vw);
}
addEventListener('resize', resize); addEventListener('orientationchange', () => setTimeout(resize, 150));

// ------------------------------------------------------------------ boot / start / restart
function startGame() {
  initAudio();
  const name = ($('name').value || 'JUAN').trim().slice(0, 10) || 'JUAN';
  try { localStorage.setItem('bb_name', name); } catch (e) { }
  newGame(name); $('title').style.display = 'none'; $('hud-btns').style.display = 'flex'; document.body.classList.add('playing');
  mode = 'world'; showLoc(maps.village.name);
  if (coarse) { const el = document.documentElement; try { (el.requestFullscreen ? el.requestFullscreen({ navigationUI: 'hide' }) : (el.webkitRequestFullscreen && el.webkitRequestFullscreen())); } catch (e) { } try { screen.orientation.lock('landscape').catch(() => { }); } catch (e) { } setTimeout(resize, 300); }
  if (new URLSearchParams(location.search).get('ch') === '2' ) { startCh2(); return; }
  startTalk([say('kim', '{name}! ANAK! GISING NA! PUMASOK KA DITO SA BAHAY, MAY IUUTOS AKO!', 'normal')], () => setToast('PUMASOK SA BAHAY SA TAAS (PINTO) PARA KAUSAPIN SI NANAY'));
}
function restart() {
  newGame(G.name); ending = null; mode = 'world'; showLoc(maps.village.name);
  startTalk([say('kim', '{name}! ANAK! GISING NA! PUMASOK KA DITO SA BAHAY, MAY IUUTOS AKO!', 'normal')]);
}
function addButtons() {
  $('snd').onclick = () => { initAudio(); setSound(!soundOn); };
  $('fs').onclick = () => { const d = document, el = d.documentElement; if (d.fullscreenElement) d.exitFullscreen(); else if (el.requestFullscreen) el.requestFullscreen().catch(() => { }); else if (el.webkitRequestFullscreen) el.webkitRequestFullscreen(); setTimeout(resize, 300); };
  $('go').onclick = startGame;
  $('name').addEventListener('keydown', e => { if (e.key === 'Enter') startGame(); });
  try { const n = localStorage.getItem('bb_name'); if (n) $('name').value = n; } catch (e) { }
}

(async function boot() {
  resize(); bindPad(); addButtons();
  requestAnimationFrame(loop);
  try {
    await loadCore(p => { $('fill').style.width = Math.round(p * 100) + '%'; $('st').textContent = p < 1 ? 'Naglo-load…' : 'Handa na!'; });
    $('loading').style.display = 'none'; $('menu').style.display = 'block'; mode = 'title';
  } catch (e) { fatal(e.message); }
  window.__bata = { C2, startTumbang, startJep, startSipa, startFish, startEnding, get G() { return G; }, get mode() { return mode; }, get tl() { return tl; }, get jep() { return jep; }, get ending() { return ending; }, get sp() { return sp; }, get fs() { return fs; }, jepPick, startGame, onAction, goMap, loadMap, maps, set sound(v) { setSound(v); } };
})();
})();
