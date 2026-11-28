const fs = require('fs');
const net = require('net');
const os = require('os');
const path = require('path');

let cfg = {
  enabled: true,
  appId: '1575962689144881403',
  details: 'Playing Fish Client',
  state: 'Custom Minecraft Client',
  largeImage: '',
  largeText: 'Fish Client',
  smallImage: '',
  smallText: '',
  showElapsed: true,
  startTimestamp: Math.floor(Date.now() / 1000),
  buttons: [{ label: 'Visit website', url: 'https://fish-client-mc.pages.dev' }]
};

let socket = null;
let ready = false;
let connecting = false;
let lastPayload = '';
let lastError = '';
let reconnectTimer = null;
let readBuf = Buffer.alloc(0);

function sendStatus(status, extra) {
  try { process.stdout.write(JSON.stringify({ type: 'status', status, ...extra }) + '\n'); } catch {}
}
function log(level, msg) {
  try { process.stdout.write(JSON.stringify({ type: 'log', level, msg: String(msg) }) + '\n'); } catch {}
}

function sanitizeId(id) {
  const s = String(id == null ? '' : id).replace(/[^0-9]/g, '').trim();
  return s || '0';
}

function encodeFrame(op, obj) {
  const data = Buffer.from(JSON.stringify(obj), 'utf8');
  const buf = Buffer.alloc(8 + data.length);
  buf.writeInt32LE(op, 0);
  buf.writeInt32LE(data.length, 4);
  data.copy(buf, 8);
  return buf;
}

function closeSocket() {
  ready = false;
  lastPayload = '';
  if (socket) {
    try { socket.removeAllListeners(); socket.destroy(); } catch {}
  }
  socket = null;
}

function scheduleReconnect(ms = 15000) {
  if (reconnectTimer) clearTimeout(reconnectTimer);
  reconnectTimer = setTimeout(() => { reconnectTimer = null; connect(); }, ms);
}

function getWindowsPipe(i) { return `\\\\.\\pipe\\discord-ipc-${i}`; }
function getUnixCandidates() {
  const bases = [];
  for (const k of ['XDG_RUNTIME_DIR','TMPDIR','TMP','TEMP']) if (process.env[k]) bases.push(process.env[k]);
  bases.push('/tmp');
  if (process.env.XDG_RUNTIME_DIR) {
    bases.push(path.join(process.env.XDG_RUNTIME_DIR, 'app', 'com.discordapp.Discord'));
    bases.push(path.join(process.env.XDG_RUNTIME_DIR, 'snap.discord'));
  }
  return [...new Set(bases)];
}

function tryConnect(index, candidates, done) {
  if (index >= candidates.length) return done(null);
  const target = candidates[index];
  const s = net.createConnection(target);
  let settled = false;
  const fail = () => { if (settled) return; settled = true; try { s.destroy(); } catch {} tryConnect(index + 1, candidates, done); };
  s.once('error', fail);
  s.once('connect', () => { if (settled) return; settled = true; s.removeListener('error', fail); done(s); });
  setTimeout(fail, 1500);
}

function connect() {
  if (!cfg.enabled || connecting || socket) return;
  const appId = sanitizeId(cfg.appId);
  if (appId === '0') { lastError = 'Missing Application ID'; sendStatus('error', { error: lastError }); return; }
  connecting = true;
  sendStatus('connecting');
  const candidates = [];
  if (process.platform === 'win32') for (let i = 0; i < 10; i++) candidates.push(getWindowsPipe(i));
  else for (const base of getUnixCandidates()) for (let i = 0; i < 10; i++) candidates.push(path.join(base, `discord-ipc-${i}`));
  tryConnect(0, candidates, (s) => {
    connecting = false;
    if (!cfg.enabled) { if (s) try { s.destroy(); } catch {} return; }
    if (!s) { lastError = 'Discord IPC not found'; sendStatus('error', { error: lastError }); scheduleReconnect(); return; }
    socket = s;
    readBuf = Buffer.alloc(0);
    s.on('data', onData);
    s.on('error', (e) => { lastError = e && e.message ? e.message : String(e); log('warn', lastError); closeSocket(); sendStatus('error', { error: lastError }); scheduleReconnect(); });
    s.on('close', () => { const wasReady = ready; closeSocket(); sendStatus(wasReady ? 'disconnected' : 'error', { error: lastError || 'Discord closed connection' }); if (cfg.enabled) scheduleReconnect(); });
    try {
      s.write(encodeFrame(0, { v: 1, client_id: appId }));
    } catch (e) {
      lastError = e && e.message ? e.message : String(e);
      closeSocket(); sendStatus('error', { error: lastError }); scheduleReconnect();
    }
  });
}

function onData(chunk) {
  readBuf = Buffer.concat([readBuf, chunk]);
  while (readBuf.length >= 8) {
    const op = readBuf.readInt32LE(0);
    const len = readBuf.readInt32LE(4);
    if (len < 0 || len > 1024 * 1024) { closeSocket(); sendStatus('error', { error: 'Invalid IPC frame' }); scheduleReconnect(); return; }
    if (readBuf.length < 8 + len) return;
    const jsonStr = readBuf.slice(8, 8 + len).toString('utf8');
    readBuf = readBuf.slice(8 + len);
    let payload = null;
    try { payload = JSON.parse(jsonStr); } catch {}
    if (op === 2) { lastError = payload && payload.message ? payload.message : 'Discord closed connection'; closeSocket(); sendStatus('error', { error: lastError }); scheduleReconnect(); return; }
    if (op === 3) { try { socket && socket.write(encodeFrame(4, payload || {})); } catch {} continue; }
    if (op === 1) {
      if (payload && payload.cmd === 'DISPATCH' && payload.evt === 'READY') {
        ready = true; lastError = ''; lastPayload = ''; sendStatus('connected');
        setActivity(true);
      } else if (payload && payload.evt === 'ERROR') {
        const msg = payload.data && payload.data.message ? payload.data.message : 'Discord RPC error';
        lastError = msg; sendStatus('error', { error: msg });
      }
    }
  }
}

function setActivity(force = false) {
  if (!socket || !ready || !cfg.enabled) return;
  const appId = sanitizeId(cfg.appId);
  if (appId === '0') return;
  const activity = { type: 0 };
  if (cfg.details) activity.details = String(cfg.details).slice(0, 128);
  if (cfg.state) activity.state = String(cfg.state).slice(0, 128);
  const assets = {};
  if (cfg.largeImage) assets.large_image = String(cfg.largeImage);
  if (cfg.largeText) assets.large_text = String(cfg.largeText);
  if (cfg.smallImage) assets.small_image = String(cfg.smallImage);
  if (cfg.smallText) assets.small_text = String(cfg.smallText);
  if (Object.keys(assets).length) activity.assets = assets;
  if (Array.isArray(cfg.buttons) && cfg.buttons.length) {
    activity.buttons = cfg.buttons.filter(b => b && b.label && b.url).slice(0, 2).map(b => ({ label: String(b.label).slice(0, 32), url: String(b.url).slice(0, 512) }));
  }
  if (cfg.showElapsed) activity.timestamps = { start: Number(cfg.startTimestamp) || Math.floor(Date.now() / 1000) };
  const payload = { cmd: 'SET_ACTIVITY', args: { pid: process.pid, activity }, nonce: `${Date.now()}-${Math.random().toString(16).slice(2)}` };
  const s = JSON.stringify(payload.args.activity);
  if (!force && s === lastPayload) return;
  try {
    socket.write(encodeFrame(1, payload));
    lastPayload = s;
    lastError = '';
  } catch (e) {
    lastError = e && e.message ? e.message : String(e);
    closeSocket(); sendStatus('error', { error: lastError }); scheduleReconnect();
  }
}

function applyConfig(next) {
  if (!next || typeof next !== 'object') return;
  const oldId = sanitizeId(cfg.appId);
  const oldEnabled = !!cfg.enabled;
  cfg = { ...cfg, ...next };
  cfg.appId = sanitizeId(cfg.appId);
  cfg.enabled = !!cfg.enabled;
  if (!cfg.enabled) { closeSocket(); if (reconnectTimer) { clearTimeout(reconnectTimer); reconnectTimer = null; } sendStatus('disabled'); return; }
  if (!oldEnabled) { connect(); return; }
  if (oldId !== cfg.appId) { closeSocket(); connect(); return; }
  if (!socket) connect();
  else if (ready) setActivity(true);
}

process.stdin.setEncoding('utf8');
let stdinBuf = '';
process.stdin.on('data', (d) => {
  stdinBuf += d;
  let idx;
  while ((idx = stdinBuf.indexOf('\n')) >= 0) {
    const line = stdinBuf.slice(0, idx).trim();
    stdinBuf = stdinBuf.slice(idx + 1);
    if (!line) continue;
    try {
      const msg = JSON.parse(line);
      if (msg.type === 'config') applyConfig(msg.config || msg);
      else if (msg.type === 'activity') applyConfig(msg);
      else if (msg.type === 'shutdown') { cfg.enabled = false; closeSocket(); process.exit(0); }
      else if (msg.type === 'ping') sendStatus(ready ? 'connected' : (cfg.enabled ? 'connecting' : 'disabled'));
    } catch (e) { log('warn', 'bad stdin: ' + e.message); }
  }
});
process.stdin.on('end', () => { cfg.enabled = false; closeSocket(); process.exit(0); });

sendStatus(cfg.enabled ? 'connecting' : 'disabled');
if (cfg.enabled) connect();
setInterval(() => { if (cfg.enabled && !socket && !connecting) connect(); else if (cfg.enabled && ready) setActivity(false); }, 15000);
