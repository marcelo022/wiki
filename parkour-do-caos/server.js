/*
 * Parkour do Caos — servidor
 * - Serve o jogo (index.html) e o config.json em http://localhost:PORTA
 * - Conecta na sua live do TikTok com "tiktok-live-connector"
 * - Repassa os presentes para o jogo por WebSocket (biblioteca "ws") em ws://localhost:PORTA/ws
 */
'use strict';

const http = require('http');
const fs = require('fs');
const path = require('path');
const { WebSocketServer, WebSocket } = require('ws');

const ROOT = __dirname;
const CONFIG_PATH = path.join(ROOT, 'config.json');

function loadConfig() {
  try {
    return JSON.parse(fs.readFileSync(CONFIG_PATH, 'utf8'));
  } catch (e) {
    console.error('[config] Não consegui ler o config.json:', e.message);
    return {};
  }
}

let config = loadConfig();
const PORT = Number(process.env.PORT || config.porta || 3000);

// ---------------------------------------------------------------------------
// Servidor HTTP (só entrega os arquivos do jogo)
// ---------------------------------------------------------------------------
const FILES = {
  '/': { file: 'index.html', type: 'text/html; charset=utf-8' },
  '/index.html': { file: 'index.html', type: 'text/html; charset=utf-8' },
  '/config.json': { file: 'config.json', type: 'application/json; charset=utf-8' },
};

const server = http.createServer((req, res) => {
  const url = (req.url || '/').split('?')[0];
  const entry = FILES[url];
  if (!entry) {
    res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
    res.end('404 - não encontrado');
    return;
  }
  fs.readFile(path.join(ROOT, entry.file), (err, data) => {
    if (err) {
      res.writeHead(500, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('Erro ao ler ' + entry.file);
      return;
    }
    res.writeHead(200, { 'Content-Type': entry.type, 'Cache-Control': 'no-store' });
    res.end(data);
  });
});

// ---------------------------------------------------------------------------
// WebSocket para o jogo
// ---------------------------------------------------------------------------
const wss = new WebSocketServer({ server, path: '/ws' });

let liveStatus = { type: 'status', live: 'offline', user: '', message: 'Ainda não conectado' };

function broadcast(obj) {
  const msg = JSON.stringify(obj);
  for (const client of wss.clients) {
    if (client.readyState === WebSocket.OPEN) client.send(msg);
  }
}

function setLive(live, message) {
  liveStatus = { type: 'status', live, user: tiktokUser(), message };
  const icon = live === 'connected' ? '🟢' : live === 'connecting' ? '🟡' : '🔴';
  console.log(`${icon} [live] ${message}`);
  broadcast(liveStatus);
}

wss.on('connection', (ws) => {
  console.log('🎮 [jogo] Jogo conectado ao servidor');
  ws.send(JSON.stringify(liveStatus));
  ws.on('message', (raw) => {
    // O jogo pode mandar "ping"; respondemos para manter a conexão viva.
    try {
      const m = JSON.parse(raw.toString());
      if (m && m.type === 'ping') ws.send(JSON.stringify({ type: 'pong' }));
    } catch (_) { /* ignora */ }
  });
  ws.on('close', () => console.log('🎮 [jogo] Jogo desconectado'));
});

// ---------------------------------------------------------------------------
// TikTok LIVE
// ---------------------------------------------------------------------------
function tiktokUser() {
  return String(config.tiktokUsuario || '').trim().replace(/^@/, '');
}

let connection = null;
let retryTimer = null;
const RETRY_SECONDS = 30;

function scheduleRetry() {
  if (retryTimer) return;
  console.log(`⏳ [live] Tentando de novo em ${RETRY_SECONDS}s...`);
  retryTimer = setTimeout(() => {
    retryTimer = null;
    connectLive();
  }, RETRY_SECONDS * 1000);
}

function pick(...values) {
  for (const v of values) if (v !== undefined && v !== null && v !== '') return v;
  return undefined;
}

// Transforma o evento do TikTok num formato simples para o jogo
function normalizeGift(d) {
  const u = d.user || {};
  const details = d.giftDetails || {};
  const ext = d.extendedGiftInfo || {};
  const uniqueId = pick(u.uniqueId, d.uniqueId, 'anonimo');
  return {
    type: 'gift',
    uniqueId,
    nickname: pick(u.nickname, d.nickname, uniqueId),
    avatar: pick(
      u.profilePicture && u.profilePicture.url && u.profilePicture.url[0],
      u.profilePictureMedium && u.profilePictureMedium.url && u.profilePictureMedium.url[0],
      u.profilePictureUrl,
      d.profilePictureUrl,
      ''
    ),
    giftId: pick(d.giftId, details.id, 0),
    giftName: pick(details.giftName, d.giftName, ext.name, `Presente #${d.giftId}`),
    giftImage: pick(details.giftImage && details.giftImage.url && details.giftImage.url[0], d.giftPictureUrl, ''),
    coins: Math.max(0, Number(pick(details.diamondCount, d.diamondCount, ext.diamond_count, 1)) || 0),
    count: Math.max(1, Number(d.repeatCount) || 1),
  };
}

function onGift(d) {
  try {
    const giftType = pick(d.giftDetails && d.giftDetails.giftType, d.giftType, d.extendedGiftInfo && d.extendedGiftInfo.type);
    // Presentes em combo (giftType 1) chegam várias vezes durante o combo.
    // Só processamos quando o combo termina (repeatEnd), com a contagem final.
    if (Number(giftType) === 1 && !d.repeatEnd) return;
    const gift = normalizeGift(d);
    console.log(`🎁 [presente] @${gift.uniqueId} mandou ${gift.giftName} x${gift.count} (${gift.coins} moedas cada)`);
    broadcast(gift);
  } catch (e) {
    console.warn('[presente] Erro ao ler presente:', e.message);
  }
}

// Curtidas: juntamos por 1 segundo para não inundar o jogo
let likeBuf = new Map();
setInterval(() => {
  if (!likeBuf.size) return;
  for (const [uniqueId, likes] of likeBuf) broadcast({ type: 'like', uniqueId, likes });
  likeBuf = new Map();
}, 1000);
function onLike(d) {
  const u = d.user || {};
  const id = pick(u.uniqueId, d.uniqueId, 'anonimo');
  const n = Math.max(0, Number(pick(d.likeCount, d.count, 1)) || 0);
  if (n) likeBuf.set(id, (likeBuf.get(id) || 0) + n);
}

async function connectLive() {
  config = loadConfig();
  const user = tiktokUser();
  if (!user || user === 'seu_usuario_aqui') {
    setLive('offline', 'Configure seu @ do TikTok no config.json (campo "tiktokUsuario")');
    return;
  }

  let lib;
  try {
    lib = await import('tiktok-live-connector');
  } catch (e) {
    setLive('offline', 'Biblioteca tiktok-live-connector não encontrada. Rode "npm install".');
    return;
  }
  const TikTokLiveConnection = lib.TikTokLiveConnection || (lib.default && lib.default.TikTokLiveConnection);
  const WebcastEvent = lib.WebcastEvent || {};
  const ControlEvent = lib.ControlEvent || {};
  if (!TikTokLiveConnection) {
    setLive('offline', 'Versão da tiktok-live-connector incompatível. Rode "npm install".');
    return;
  }

  // Limpa conexão anterior
  if (connection) {
    try { connection.removeAllListeners(); } catch (_) {}
    try { connection.disconnect(); } catch (_) {}
  }

  const options = { enableExtendedGiftInfo: true };
  if (config.signApiKey) options.signApiKey = config.signApiKey;

  const conn = new TikTokLiveConnection(user, options);
  connection = conn;

  conn.on(WebcastEvent.GIFT || 'gift', onGift);
  conn.on(WebcastEvent.LIKE || 'like', onLike);
  conn.on(ControlEvent.DISCONNECTED || 'disconnected', () => {
    if (connection !== conn) return;
    setLive('offline', 'Desconectado da live');
    scheduleRetry();
  });
  conn.on(WebcastEvent.STREAM_END || 'streamEnd', () => {
    if (connection !== conn) return;
    setLive('offline', 'A live terminou');
    scheduleRetry();
  });
  conn.on(ControlEvent.ERROR || 'error', (err) => {
    console.warn('[live] Erro:', (err && (err.message || err.info)) || err);
  });

  setLive('connecting', `Conectando na live de @${user}...`);
  try {
    const state = await conn.connect();
    if (connection !== conn) return;
    setLive('connected', `Conectado na live de @${user} (sala ${state && state.roomId ? state.roomId : '?'})`);
  } catch (e) {
    if (connection !== conn) return;
    const name = (e && e.constructor && e.constructor.name) || '';
    let msg = (e && e.message) || String(e);
    if (/offline/i.test(name) || /offline|not live|isn't online/i.test(msg)) msg = `@${user} não está ao vivo agora`;
    setLive('offline', `Não conectou: ${msg}`);
    scheduleRetry();
  }
}

// ---------------------------------------------------------------------------
server.listen(PORT, () => {
  console.log('');
  console.log('==============================================');
  console.log('   🧗  PARKOUR DO CAOS — servidor rodando');
  console.log('==============================================');
  console.log(`   Abra o jogo em:  http://localhost:${PORT}`);
  console.log(`   WebSocket:       ws://localhost:${PORT}/ws`);
  console.log('   (Ctrl+C para fechar)');
  console.log('');
  connectLive();
});

server.on('error', (e) => {
  if (e.code === 'EADDRINUSE') {
    console.error(`❌ A porta ${PORT} já está em uso. Feche o outro programa ou mude "porta" no config.json.`);
  } else {
    console.error('❌ Erro no servidor:', e.message);
  }
  process.exit(1);
});

process.on('unhandledRejection', (e) => console.warn('[aviso]', (e && e.message) || e));
