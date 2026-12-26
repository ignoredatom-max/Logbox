const os = require('os');
const http = require('http');
const fs = require('fs');
const path = require('path');
const url = require('url');

const PORT = 8080;
const ROOT = __dirname;
const UPSTREAM_PROXY = 'https://logger-proxy.ignoredatom.workers.dev';
const TMDB_API_KEY = 'f387c81953ce058f114109b8c1a7fee5';

// Fallback certifications for well-known media when offline/error
const POPULAR_TV_RATINGS = {
  '46260': { results: [{ iso_3166_1: 'US', rating: 'TV-PG' }, { iso_3166_1: 'JP', rating: 'PG12' }, { iso_3166_1: 'GB', rating: '12' }, { iso_3166_1: 'DE', rating: '12' }] }, // Naruto
  '1396': { results: [{ iso_3166_1: 'US', rating: 'TV-MA' }, { iso_3166_1: 'GB', rating: '18' }, { iso_3166_1: 'DE', rating: '16' }, { iso_3166_1: 'FR', rating: '16' }] }, // Breaking Bad
  '1399': { results: [{ iso_3166_1: 'US', rating: 'TV-MA' }, { iso_3166_1: 'GB', rating: '18' }, { iso_3166_1: 'AU', rating: 'R18+' }] }, // Game of Thrones
  '66732': { results: [{ iso_3166_1: 'US', rating: 'TV-14' }, { iso_3166_1: 'GB', rating: '15' }, { iso_3166_1: 'DE', rating: '16' }] }, // Stranger Things
  '85937': { results: [{ iso_3166_1: 'US', rating: 'TV-MA' }, { iso_3166_1: 'GB', rating: '18' }] }, // Demon Slayer
  '1429': { results: [{ iso_3166_1: 'US', rating: 'TV-14' }, { iso_3166_1: 'JP', rating: 'PG12' }, { iso_3166_1: 'GB', rating: '15' }] }, // Attack on Titan
  '37854': { results: [{ iso_3166_1: 'US', rating: 'TV-14' }, { iso_3166_1: 'JP', rating: 'PG12' }, { iso_3166_1: 'GB', rating: '12' }] }, // One Piece
  '60059': { results: [{ iso_3166_1: 'US', rating: 'TV-MA' }, { iso_3166_1: 'GB', rating: '15' }] }, // Better Call Saul
  '94605': { results: [{ iso_3166_1: 'US', rating: 'TV-MA' }, { iso_3166_1: 'GB', rating: '18' }] }, // Arcane
  '100088': { results: [{ iso_3166_1: 'US', rating: 'TV-MA' }, { iso_3166_1: 'GB', rating: '18' }] }, // The Last of Us
};

const POPULAR_MOVIE_RATINGS = {
  '157336': { results: [{ iso_3166_1: 'US', release_dates: [{ certification: 'PG-13' }] }, { iso_3166_1: 'GB', release_dates: [{ certification: '12A' }] }, { iso_3166_1: 'IN', release_dates: [{ certification: 'U/A' }] }, { iso_3166_1: 'JP', release_dates: [{ certification: 'G' }] }] }, // Interstellar
  '27205': { results: [{ iso_3166_1: 'US', release_dates: [{ certification: 'PG-13' }] }, { iso_3166_1: 'GB', release_dates: [{ certification: '12A' }] }, { iso_3166_1: 'IN', release_dates: [{ certification: 'U/A' }] }] }, // Inception
  '155': { results: [{ iso_3166_1: 'US', release_dates: [{ certification: 'PG-13' }] }, { iso_3166_1: 'GB', release_dates: [{ certification: '12A' }] }, { iso_3166_1: 'IN', release_dates: [{ certification: 'U/A' }] }] }, // The Dark Knight
  '872585': { results: [{ iso_3166_1: 'US', release_dates: [{ certification: 'R' }] }, { iso_3166_1: 'GB', release_dates: [{ certification: '15' }] }, { iso_3166_1: 'IN', release_dates: [{ certification: 'A' }] }] }, // Oppenheimer
  '299534': { results: [{ iso_3166_1: 'US', release_dates: [{ certification: 'PG-13' }] }, { iso_3166_1: 'GB', release_dates: [{ certification: '12A' }] }, { iso_3166_1: 'IN', release_dates: [{ certification: 'U/A' }] }] }, // Avengers: Endgame
};

const POPULAR_COLLECTIONS = {
  '263': {
    id: 263,
    name: 'The Dark Knight Collection',
    overview: 'The Dark Knight trilogy is a superhero film trilogy based on the DC Comics character Batman.',
    poster_path: '/bqQEe1CgGZfW3a7T9P3o0h3o0Wv.jpg',
    backdrop_path: '/7T4yO4f3A9yZfP4h0h0Wv.jpg',
    parts: [
      { id: 272, title: 'Batman Begins', release_date: '2005-06-10', poster_path: '/4MpDbBtAXagB79NW825Q0EEYNg.jpg', vote_average: 7.7 },
      { id: 155, title: 'The Dark Knight', release_date: '2008-07-16', poster_path: '/qJ2tW6WMUDux911r6m7haRef0WH.jpg', vote_average: 8.5 },
      { id: 49026, title: 'The Dark Knight Rises', release_date: '2012-07-16', poster_path: '/hrJnrNuBf0j7xLpT06aXJ3O3z2R.jpg', vote_average: 7.8 }
    ]
  },
  '86311': {
    id: 86311,
    name: 'The Avengers Collection',
    overview: 'A superhero film franchise based on the Marvel Comics superhero team of the same name.',
    parts: [
      { id: 24428, title: 'The Avengers', release_date: '2012-04-25', poster_path: '/RYMX2wcKCBAr24UyPD7xwmjaTn.jpg', vote_average: 7.7 },
      { id: 99861, title: 'Avengers: Age of Ultron', release_date: '2015-04-22', poster_path: '/4ssDuvEDkS9Nqq8ew229ey20Y94.jpg', vote_average: 7.3 },
      { id: 299536, title: 'Avengers: Infinity War', release_date: '2018-04-25', poster_path: '/7WsyChQLEftFiDOVTGkv3hFpyyt.jpg', vote_average: 8.2 },
      { id: 299534, title: 'Avengers: Endgame', release_date: '2019-04-24', poster_path: '/or06FN3Dka5tukK1e9sl16pB3iy.jpg', vote_average: 8.3 }
    ]
  }
};

const MIME_TYPES = {
  '.html': 'text/html; charset=utf-8',
  '.htm': 'text/html; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.js': 'application/javascript; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.gif': 'image/gif',
  '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon',
  '.webp': 'image/webp',
  '.woff': 'font/woff',
  '.woff2': 'font/woff2',
  '.ttf': 'font/ttf',
  '.webmanifest': 'application/manifest+json'
};

async function fetchTmdbDirect(endpoint, queryParams = {}) {
  const qStr = Object.entries(queryParams).map(([k, v]) => `${k}=${encodeURIComponent(v)}`).join('&');
  const url = `https://api.themoviedb.org/3${endpoint}?api_key=${TMDB_API_KEY}${qStr ? '&' + qStr : ''}`;
  for (let attempt = 0; attempt < 3; attempt++) {
    try {
      const res = await fetch(url, {
        headers: {
          'Accept': 'application/json',
          'User-Agent': 'Logger-Dev-Server/1.0'
        }
      });
      if (res.ok) {
        return await res.json();
      }
    } catch (e) {
      if (attempt === 2) throw e;
      await new Promise(r => setTimeout(r, 120 * (attempt + 1)));
    }
  }
  return null;
}

// ── LOCAL DISK-CACHED SEARCH ENGINE & TELEMETRY (SHARED WITH WORKER) ──
const CACHE_DIR = path.join(ROOT, '.cache');
const CATALOG_CACHE_FILE = path.join(CACHE_DIR, 'search-index.json');
const TELEMETRY_CACHE_FILE = path.join(CACHE_DIR, 'search-events.json');
const OTT_LINKS_CACHE_FILE = path.join(CACHE_DIR, 'streaming-links.json');
const CATALOG_TTL_MS = 24 * 60 * 60 * 1000;

function loadLocalDevSecrets() {
  const vars = {};
  const devVarsPath = path.join(ROOT, 'worker', '.dev.vars');
  if (fs.existsSync(devVarsPath)) {
    for (const line of fs.readFileSync(devVarsPath, 'utf8').split(/\r?\n/)) {
      const m = line.match(/^\s*([A-Z0-9_]+)\s*=\s*(.+?)\s*$/);
      if (m) vars[m[1]] = m[2].replace(/^['"]|['"]$/g, '');
    }
  }
  return {
    tmdbKey: process.env.TMDB_API_KEY || vars.TMDB_API_KEY || TMDB_API_KEY,
    twitchClientId: process.env.TWITCH_CLIENT_ID || vars.TWITCH_CLIENT_ID || '',
    twitchClientSecret: process.env.TWITCH_CLIENT_SECRET || vars.TWITCH_CLIENT_SECRET || '',
    motnApiKey: process.env.MOTN_API_KEY || vars.MOTN_API_KEY || '',
    rapidApiKey: process.env.RAPIDAPI_KEY || vars.RAPIDAPI_KEY || '',
  };
}

let _engineMod = null;
let _ottMod = null;
let _localOttCache = null;

async function getOttMod() {
  if (!_ottMod) {
    _ottMod = await import('./worker/src/streaming-links.js');
  }
  return _ottMod;
}

function loadLocalOttDiskCache() {
  if (_localOttCache) return _localOttCache;
  _localOttCache = {};
  try {
    if (fs.existsSync(OTT_LINKS_CACHE_FILE)) {
      const parsed = JSON.parse(fs.readFileSync(OTT_LINKS_CACHE_FILE, 'utf8'));
      if (parsed && typeof parsed === 'object') _localOttCache = parsed;
    }
  } catch (_) {
    _localOttCache = {};
  }
  return _localOttCache;
}

function saveLocalOttDiskCache(store) {
  try {
    if (!fs.existsSync(CACHE_DIR)) fs.mkdirSync(CACHE_DIR, { recursive: true });
    const keys = Object.keys(store);
    if (keys.length > 500) {
      keys
        .sort((a, b) => Number(store[a]?.updatedAt || 0) - Number(store[b]?.updatedAt || 0))
        .slice(0, keys.length - 500)
        .forEach(k => delete store[k]);
    }
    fs.writeFileSync(OTT_LINKS_CACHE_FILE, JSON.stringify(store));
  } catch (_) {}
}
let _localSearchIndex = null;
let _localCatalogMeta = null;
let _localRefreshPromise = null;
let _localTwitchToken = null;
let _localTwitchExpiry = 0;

async function getEngineMod() {
  if (!_engineMod) {
    _engineMod = await import('./worker/src/search-engine.js');
  }
  return _engineMod;
}

async function getLocalTwitchToken() {
  const now = Date.now();
  if (_localTwitchToken && now < _localTwitchExpiry - 60000) return _localTwitchToken;
  const { twitchClientId, twitchClientSecret } = loadLocalDevSecrets();
  if (!twitchClientId || !twitchClientSecret) return null;
  const tokenUrl = `https://id.twitch.tv/oauth2/token?client_id=${encodeURIComponent(twitchClientId)}&client_secret=${encodeURIComponent(twitchClientSecret)}&grant_type=client_credentials`;
  for (let attempt = 0; attempt < 3; attempt++) {
    try {
      const r = await fetch(tokenUrl, { method: 'POST' });
      if (r.ok) {
        const d = await r.json();
        _localTwitchToken = d.access_token;
        _localTwitchExpiry = now + (d.expires_in || 3600) * 1000;
        return _localTwitchToken;
      }
    } catch (_) {
      await new Promise(r => setTimeout(r, 150 * (attempt + 1)));
    }
  }
  return null;
}

async function fetchTmdbPathRetry(pathAndQuery) {
  const { tmdbKey } = loadLocalDevSecrets();
  if (!tmdbKey) return null;
  const sep = pathAndQuery.includes('?') ? '&' : '?';
  const targetUrl = `https://api.themoviedb.org/3${pathAndQuery}${sep}api_key=${tmdbKey}`;
  for (let attempt = 0; attempt < 4; attempt++) {
    try {
      const res = await fetch(targetUrl, {
        headers: { 'Accept': 'application/json', 'User-Agent': 'Logger-Dev-Server/2.0' }
      });
      if (res.ok) return await res.json();
    } catch (_) {
      await new Promise(r => setTimeout(r, 120 * (attempt + 1)));
    }
  }
  return null;
}

async function fetchLocalIgdbApicalypse(body) {
  const { twitchClientId } = loadLocalDevSecrets();
  const token = await getLocalTwitchToken();
  if (!token || !twitchClientId) return [];
  for (let attempt = 0; attempt < 3; attempt++) {
    try {
      const res = await fetch('https://api.igdb.com/v4/games', {
        method: 'POST',
        headers: {
          'Client-ID': twitchClientId,
          'Authorization': `Bearer ${token}`,
          'Accept': 'application/json',
          'User-Agent': 'Logger-Dev-Server/2.0',
        },
        body,
      });
      if (res.ok) return await res.json();
    } catch (_) {
      await new Promise(r => setTimeout(r, 120 * (attempt + 1)));
    }
  }
  return [];
}

async function rebuildLocalCatalog() {
  if (_localRefreshPromise) return _localRefreshPromise;
  _localRefreshPromise = (async () => {
    try {
      const engine = await getEngineMod();
      const catalog = await engine.buildDailyCatalog({
        fetchTmdbJson: fetchTmdbPathRetry,
        fetchIgdbGames: fetchLocalIgdbApicalypse,
      });
      if (!fs.existsSync(CACHE_DIR)) fs.mkdirSync(CACHE_DIR, { recursive: true });
      fs.writeFileSync(CATALOG_CACHE_FILE, JSON.stringify(catalog));
      _localCatalogMeta = { version: catalog.version, updatedAt: catalog.updatedAt, counts: catalog.counts, total: catalog.total };
      _localSearchIndex = new engine.SearchIndex(catalog.records);
      return { index: _localSearchIndex, meta: _localCatalogMeta };
    } finally {
      _localRefreshPromise = null;
    }
  })();
  return _localRefreshPromise;
}

async function ensureLocalSearchIndex(force = false) {
  const engine = await getEngineMod();
  if (!force && _localSearchIndex) {
    const ageMs = Date.now() - Date.parse(_localCatalogMeta?.updatedAt || 0);
    if (ageMs > CATALOG_TTL_MS && !_localRefreshPromise) {
      rebuildLocalCatalog().catch(() => {});
    }
    return { index: _localSearchIndex, meta: _localCatalogMeta, engine };
  }

  if (!force && fs.existsSync(CATALOG_CACHE_FILE)) {
    try {
      const stored = JSON.parse(fs.readFileSync(CATALOG_CACHE_FILE, 'utf8'));
      if (stored && Array.isArray(stored.records) && stored.records.length > 0) {
        _localCatalogMeta = { version: stored.version, updatedAt: stored.updatedAt, counts: stored.counts, total: stored.total };
        _localSearchIndex = new engine.SearchIndex(stored.records);
        const ageMs = Date.now() - Date.parse(stored.updatedAt || 0);
        if (ageMs > CATALOG_TTL_MS && !_localRefreshPromise) {
          rebuildLocalCatalog().catch(() => {});
        }
        return { index: _localSearchIndex, meta: _localCatalogMeta, engine };
      }
    } catch (_) {}
  }

  const built = await rebuildLocalCatalog();
  return { ...built, engine };
}

async function fetchLocalLiveFallbackRaw(queries, typeFilter, engine) {
  const tasks = [];
  for (const q of queries) {
    if (typeFilter === 'all' || typeFilter === 'movie') {
      tasks.push(
        fetchTmdbPathRetry(`/search/movie?query=${encodeURIComponent(q)}`)
          .then(d => d || fetch(`${UPSTREAM_PROXY}/api/search/movie?query=${encodeURIComponent(q)}`).then(r => r.json()).catch(() => null))
          .then(d => (d?.results || []).slice(0, 12).map(r => engine.normalizeExternalApiResult(r, 'movie')))
          .catch(() => [])
      );
    }
    if (typeFilter === 'all' || typeFilter === 'series') {
      tasks.push(
        fetchTmdbPathRetry(`/search/tv?query=${encodeURIComponent(q)}`)
          .then(d => d || fetch(`${UPSTREAM_PROXY}/api/search/tv?query=${encodeURIComponent(q)}`).then(r => r.json()).catch(() => null))
          .then(d => (d?.results || []).slice(0, 10).map(r => engine.normalizeExternalApiResult(r, 'series')))
          .catch(() => [])
      );
    }
    if (typeFilter === 'all' || typeFilter === 'game') {
      const safeQ = q.replace(/"/g, '');
      tasks.push((async () => {
        const list = await fetchLocalIgdbApicalypse(
          `search "${safeQ}"; fields id, name, category, game_type, parent_game, first_release_date, cover.image_id, genres.name, rating, total_rating, total_rating_count, hypes, alternative_names.name; limit 25;`
        );
        if (list && list.length) {
          return list.filter(engine.isMainPlayableGame).map(r => engine.normalizeExternalApiResult(r, 'game'));
        }
        try {
          const up = await fetch(`${UPSTREAM_PROXY}/api/search/game?query=${encodeURIComponent(q)}&page_size=12`).then(r => r.json());
          return (up?.results || []).map(r => engine.normalizeExternalApiResult(r, 'game'));
        } catch (_) {
          return [];
        }
      })());
    }
  }
  const nested = await Promise.all(tasks);
  return nested.flat();
}

function readLocalTelemetry() {
  try {
    if (fs.existsSync(TELEMETRY_CACHE_FILE)) {
      return JSON.parse(fs.readFileSync(TELEMETRY_CACHE_FILE, 'utf8'));
    }
  } catch (_) {}
  return { totalSearches: 0, emptyCount: 0, clickCount: 0, failedQueries: {}, recentClicks: [], updatedAt: new Date().toISOString() };
}

async function recordLocalTelemetry(evt) {
  try {
    const engine = await getEngineMod();
    if (!fs.existsSync(CACHE_DIR)) fs.mkdirSync(CACHE_DIR, { recursive: true });
    const next = engine.applyTelemetryEvent(readLocalTelemetry(), evt);
    fs.writeFileSync(TELEMETRY_CACHE_FILE, JSON.stringify(next, null, 2));
  } catch (_) {}
}

function readJsonBody(req) {
  return new Promise((resolve, reject) => {
    let raw = '';
    req.on('data', chunk => {
      raw += chunk;
      if (raw.length > 65536) reject(new Error('Body too large'));
    });
    req.on('end', () => {
      try {
        resolve(raw ? JSON.parse(raw) : {});
      } catch (e) {
        reject(e);
      }
    });
    req.on('error', reject);
  });
}

const server = http.createServer(async (req, res) => {
  res.setHeader('Access-Control-Allow-Origin', '*');
  res.setHeader('Access-Control-Allow-Methods', 'GET, POST, OPTIONS');
  res.setHeader('Access-Control-Allow-Headers', '*');
  res.setHeader('Cache-Control', 'no-cache, no-store, must-revalidate');

  if (req.method === 'OPTIONS') {
    res.writeHead(200);
    res.end();
    return;
  }

  const parsedUrl = url.parse(req.url, true);
  const pathname = parsedUrl.pathname;

  // ── API PROXY ROUTES ──────────────────────────────────────────
  if (pathname.startsWith('/api/')) {
    res.setHeader('Content-Type', 'application/json; charset=utf-8');

    // Telemetry events
    if (pathname === '/api/search/event' && req.method === 'POST') {
      try {
        const body = await readJsonBody(req);
        await recordLocalTelemetry(body);
        res.writeHead(200);
        res.end(JSON.stringify({ ok: true }));
      } catch (e) {
        res.writeHead(400);
        res.end(JSON.stringify({ error: 'Invalid telemetry payload' }));
      }
      return;
    }

    if (pathname === '/api/search/metrics') {
      const state = await ensureLocalSearchIndex(false).catch(() => null);
      res.writeHead(200);
      res.end(JSON.stringify({
        catalog: state?.meta || _localCatalogMeta || null,
        metrics: readLocalTelemetry(),
      }));
      return;
    }

    if (pathname === '/api/search/reindex') {
      try {
        const state = await ensureLocalSearchIndex(true);
        res.writeHead(200);
        res.end(JSON.stringify({ ok: true, catalog: state.meta }));
      } catch (e) {
        res.writeHead(500);
        res.end(JSON.stringify({ error: e.message }));
      }
      return;
    }

    // Streaming direct-link resolver (Movie of the Night + free Wikidata/iTunes fallback)
    if (pathname === '/api/streaming-links') {
      const type = String(parsedUrl.query.type || 'movie').trim().toLowerCase();
      const id = String(parsedUrl.query.id || '').trim();
      const imdbId = String(parsedUrl.query.imdb_id || parsedUrl.query.imdbId || '').trim();
      const title = String(parsedUrl.query.title || '').trim();
      const country = String(parsedUrl.query.country || 'in').trim().toLowerCase();
      const service = String(parsedUrl.query.service || '').trim().toLowerCase();
      const mode = String(parsedUrl.query.mode || 'full').trim().toLowerCase();

      if (!/^\d+$/.test(id)) {
        res.writeHead(400);
        res.end(JSON.stringify({ error: 'Missing or invalid numeric TMDB "id" parameter' }));
        return;
      }

      try {
        const { resolveStreamingLinks } = await getOttMod();
        const secrets = loadLocalDevSecrets();
        const store = loadLocalOttDiskCache();
        const result = await resolveStreamingLinks({
          type,
          id,
          imdbId,
          title,
          country,
          service,
          mode,
          keys: {
            motnApiKey: secrets.motnApiKey,
            rapidApiKey: secrets.rapidApiKey,
          },
          cacheGet: (k) => store[k] || null,
          cacheSet: (k, val) => {
            store[k] = val;
            saveLocalOttDiskCache(store);
          },
        });
        res.writeHead(200);
        res.end(JSON.stringify(result));
      } catch (e) {
        res.writeHead(500);
        res.end(JSON.stringify({ ok: false, links: {}, error: e.message }));
      }
      return;
    }

    // Unified hybrid fuzzy/phonetic search
    if (pathname === '/api/search/universal') {
      const rawQ = String(parsedUrl.query.query || '').trim();
      if (!rawQ) {
        res.writeHead(400);
        res.end(JSON.stringify({ error: 'Missing "query" parameter' }));
        return;
      }
      const typeFilter = ['all', 'movie', 'series', 'game'].includes(parsedUrl.query.type) ? parsedUrl.query.type : 'all';
      const limit = Math.min(parseInt(parsedUrl.query.limit || '30', 10) || 30, 50);
      try {
        const { index, meta, engine } = await ensureLocalSearchIndex(false);
        const { results, liveFallbackUsed, latencyMs } = await engine.executeUniversalSearch({
          index,
          rawQ,
          typeFilter,
          limit,
          fetchLiveFallback: (queries, tf) => fetchLocalLiveFallbackRaw(queries, tf, engine),
        });
        recordLocalTelemetry({ kind: results.length === 0 ? 'empty' : 'search', query: rawQ, count: results.length });
        res.writeHead(200);
        res.end(JSON.stringify({
          query: rawQ,
          type: typeFilter,
          results,
          meta: {
            indexTotal: meta?.total || index.items.length,
            indexUpdatedAt: meta?.updatedAt || null,
            liveFallbackUsed,
            latencyMs,
          },
        }));
      } catch (e) {
        res.writeHead(500);
        res.end(JSON.stringify({ error: e.message, results: [] }));
      }
      return;
    }

    // Enhanced per-media routes sharing the exact same engine
    if (pathname === '/api/search/movie' || pathname === '/api/search/tv' || pathname === '/api/search/game') {
      const rawQ = String(parsedUrl.query.query || '').trim();
      if (!rawQ) {
        res.writeHead(400);
        res.end(JSON.stringify({ error: 'Missing "query" parameter' }));
        return;
      }
      const typeFilter = pathname === '/api/search/movie' ? 'movie' : (pathname === '/api/search/tv' ? 'series' : 'game');
      const limit = typeFilter === 'game' ? Math.min(parseInt(parsedUrl.query.page_size || '10', 10) || 10, 20) : 20;
      try {
        const { index, engine } = await ensureLocalSearchIndex(false);
        const { results } = await engine.executeUniversalSearch({
          index,
          rawQ,
          typeFilter,
          limit,
          fetchLiveFallback: (queries, tf) => fetchLocalLiveFallbackRaw(queries, tf, engine),
        });
        res.writeHead(200);
        res.end(JSON.stringify({ results: results.map(engine.toLegacySearchShape) }));
      } catch (e) {
        res.writeHead(500);
        res.end(JSON.stringify({ error: e.message, results: [] }));
      }
      return;
    }

    // Handle person search route (Cast & Crew via TMDB)
    if (pathname === '/api/search/person') {
      const rawQ = String(parsedUrl.query.query || '').trim();
      if (!rawQ) {
        res.writeHead(200);
        res.end(JSON.stringify({ results: [] }));
        return;
      }
      try {
        const tmdbData = await fetchTmdbDirect('/search/person', { query: rawQ, include_adult: 'false' });
        if (tmdbData && Array.isArray(tmdbData.results)) {
          const cleanResults = tmdbData.results
            .filter(p => p && p.id && !p.adult && p.name)
            .slice(0, 24);
          res.writeHead(200);
          res.end(JSON.stringify({ results: cleanResults }));
          return;
        }
      } catch (e) {
        // fall through to clean empty array
      }
      res.writeHead(200);
      res.end(JSON.stringify({ results: [] }));
      return;
    }

    // Handle collection search route
    if (pathname === '/api/search/collection') {
      const query = parsedUrl.query.query || '';
      if (!query) {
        res.writeHead(200);
        res.end(JSON.stringify({ results: [] }));
        return;
      }
      try {
        const tmdbData = await fetchTmdbDirect('/search/collection', { query });
        if (tmdbData) {
          res.writeHead(200);
          res.end(JSON.stringify(tmdbData));
          return;
        }
      } catch (e) {
        // Return clean empty array rather than breaking search
        res.writeHead(200);
        res.end(JSON.stringify({ results: [] }));
        return;
      }
    }

    // Image proxy
    if (pathname === '/api/image') {
      const imgPath = parsedUrl.query.path;
      if (!imgPath || !imgPath.startsWith('/')) {
        res.writeHead(400);
        res.end(JSON.stringify({ error: 'Invalid path' }));
        return;
      }
      const size = parsedUrl.query.size || 'w200';
      const imgUrl = `https://image.tmdb.org/t/p/${size}${imgPath}`;
      try {
        const imgResp = await fetch(imgUrl);
        if (!imgResp.ok) {
          res.writeHead(imgResp.status);
          res.end(JSON.stringify({ error: 'Image not found' }));
          return;
        }
        const imgBuf = await imgResp.arrayBuffer();
        res.writeHead(200, {
          'Content-Type': imgResp.headers.get('content-type') || 'image/jpeg',
          'Cache-Control': 'public, max-age=604800'
        });
        res.end(Buffer.from(imgBuf));
        return;
      } catch (err) {
        res.writeHead(500);
        res.end(JSON.stringify({ error: err.message }));
        return;
      }
    }

    // Universal image proxy with CORS headers & caching (for Universe posters & snapshots)
    if (pathname === '/api/proxy-image') {
      const targetUrl = parsedUrl.query.url;
      if (!targetUrl || !targetUrl.startsWith('http')) {
        res.writeHead(400);
        res.end(JSON.stringify({ error: 'Invalid url' }));
        return;
      }
      try {
        const imgResp = await fetch(targetUrl, {
          headers: {
            'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
            'Accept': 'image/avif,image/webp,image/apng,image/svg+xml,image/*,*/*;q=0.8'
          }
        });
        if (!imgResp.ok) {
          res.writeHead(imgResp.status);
          res.end(JSON.stringify({ error: 'Failed to fetch image' }));
          return;
        }
        const imgBuf = await imgResp.arrayBuffer();
        res.writeHead(200, {
          'Content-Type': imgResp.headers.get('content-type') || 'image/jpeg',
          'Access-Control-Allow-Origin': '*',
          'Cache-Control': 'public, max-age=604800'
        });
        res.end(Buffer.from(imgBuf));
        return;
      } catch (err) {
        res.writeHead(500);
        res.end(JSON.stringify({ error: err.message }));
        return;
      }
    }

    // Handle collection route — try hardcoded fallback, then real TMDB, then upstream proxy
    const collMatch = pathname.match(/^\/api\/movie\/collection\/(\d+)$/);
    if (collMatch) {
      const collId = collMatch[1];
      if (POPULAR_COLLECTIONS[collId]) {
        res.writeHead(200);
        res.end(JSON.stringify(POPULAR_COLLECTIONS[collId]));
        return;
      }
      // Not in local cache — fetch directly from TMDB
      try {
        const tmdbData = await fetchTmdbDirect(`/collection/${collId}`);
        if (tmdbData) {
          res.writeHead(200);
          res.end(JSON.stringify(tmdbData));
          return;
        }
      } catch (e) {
        // fall through to upstream proxy
      }
    }

    // Handle person route — try direct TMDB with full append, otherwise fall through to upstream proxy
    const personMatch = pathname.match(/^\/api\/person\/(\d+)$/);
    if (personMatch) {
      try {
        const tmdbData = await fetchTmdbDirect(`/person/${personMatch[1]}`, {
          append_to_response: 'combined_credits,external_ids,images'
        });
        if (tmdbData) {
          res.writeHead(200);
          res.end(JSON.stringify(tmdbData));
          return;
        }
      } catch (e) {
        // fall through to upstream proxy
      }
    }

    // Direct TMDB fallback for TV season episode schedules
    const tvSeasonMatch = pathname.match(/^\/api\/tv\/(\d+)\/season\/(\d+)$/);
    if (tvSeasonMatch) {
      const id = tvSeasonMatch[1];
      const seasonNum = tvSeasonMatch[2];
      try {
        const upstreamRes = await fetch(`${UPSTREAM_PROXY}${req.url}`, {
          headers: { 'Accept': 'application/json', 'User-Agent': 'Logger-Dev-Server/1.0' }
        });
        if (upstreamRes.ok) {
          const upJson = await upstreamRes.json();
          if (upJson && Array.isArray(upJson.episodes)) {
            res.writeHead(200);
            res.end(JSON.stringify(upJson));
            return;
          }
        }
      } catch (e) {}
      try {
        const tmdbRes = await fetch(`https://api.themoviedb.org/3/tv/${id}/season/${seasonNum}?api_key=${TMDB_API_KEY}`);
        const tmdbJson = await tmdbRes.json();
        res.writeHead(tmdbRes.status || 200);
        res.end(JSON.stringify(tmdbJson));
      } catch (e) {
        res.writeHead(502);
        res.end(JSON.stringify({ error: e.message }));
      }
      return;
    }

    try {
      const upstreamUrl = `${UPSTREAM_PROXY}${req.url}`;
      const upstreamRes = await fetch(upstreamUrl, {
        headers: {
          'Accept': 'application/json',
          'User-Agent': 'Logger-Dev-Server/1.0'
        }
      });
      let data = await upstreamRes.json();

      // Enrich TV Series with genuine content ratings from TMDB
      const tvMatch = pathname.match(/^\/api\/tv\/(\d+)$/);
      if (tvMatch && (!data.content_ratings || !data.content_ratings.results || !data.content_ratings.results.length)) {
        const id = tvMatch[1];
        try {
          const crUrl = `https://api.themoviedb.org/3/tv/${id}/content_ratings?api_key=${TMDB_API_KEY}`;
          const crRes = await fetch(crUrl);
          if (crRes.ok) {
            const crData = await crRes.json();
            if (crData && crData.results && crData.results.length) {
              data.content_ratings = crData;
            }
          }
        } catch (e) {
          // ignore
        }
        if ((!data.content_ratings || !data.content_ratings.results || !data.content_ratings.results.length) && POPULAR_TV_RATINGS[id]) {
          data.content_ratings = POPULAR_TV_RATINGS[id];
        }
      }

      // Enrich Game Search Results with artwork/screenshots if background_image is missing
      const gameSearchMatch = pathname === '/api/search/game';
      if (gameSearchMatch && data && Array.isArray(data.results)) {
        for (const item of data.results) {
          if (!item.background_image && item.id) {
            try {
              const detailRes = await fetch(`${UPSTREAM_PROXY}/api/game/${item.id}`);
              if (detailRes.ok) {
                const detailData = await detailRes.json();
                const art = (detailData.artworks && detailData.artworks[0]) || (detailData.screenshots && detailData.screenshots[0]) || detailData.cover;
                if (art) {
                  item.background_image = art;
                }
              }
            } catch (err) {
              // ignore
            }
          }
        }
      }

      // Enrich Game Details with background_image / cover if missing
      const gameMatch = pathname.match(/^\/api\/game\/([a-zA-Z0-9_-]+)$/);
      if (gameMatch && data) {
        if (!data.background_image && !data.cover) {
          const art = (data.artworks && data.artworks[0]) || (data.screenshots && data.screenshots[0]);
          if (art) {
            data.background_image = art;
            data.cover = art;
          } else {
            const gameIdOrTitle = gameMatch[1];
            const searchQ = data.name || gameIdOrTitle.replace(/-/g, ' ');
            try {
              const sRes = await fetch(`${UPSTREAM_PROXY}/api/search/game?query=${encodeURIComponent(searchQ)}&page_size=5`);
              const sData = await sRes.json();
              const list = sData.results || sData;
              if (Array.isArray(list) && list.length > 0) {
                const matched = list.find(g => String(g.id) === String(data.id) || (g.name && data.name && g.name.toLowerCase() === data.name.toLowerCase())) || list[0];
                if (matched && matched.background_image) {
                  data.background_image = matched.background_image;
                  data.cover = matched.background_image;
                }
              }
            } catch (err) {
              // ignore
            }
          }
        }
      }

      // Enrich Movies with genuine release dates & certifications from TMDB
      const movieMatch = pathname.match(/^\/api\/movie\/(\d+)$/);
      if (movieMatch && (!data.release_dates || !data.release_dates.results || !data.release_dates.results.length)) {
        const id = movieMatch[1];
        try {
          const rdUrl = `https://api.themoviedb.org/3/movie/${id}/release_dates?api_key=${TMDB_API_KEY}`;
          const rdRes = await fetch(rdUrl);
          if (rdRes.ok) {
            const rdData = await rdRes.json();
            if (rdData && rdData.results && rdData.results.length) {
              data.release_dates = rdData;
            }
          }
        } catch (e) {
          // ignore
        }
        if ((!data.release_dates || !data.release_dates.results || !data.release_dates.results.length) && POPULAR_MOVIE_RATINGS[id]) {
          data.release_dates = POPULAR_MOVIE_RATINGS[id];
        }
      }

      res.writeHead(upstreamRes.status);
      res.end(JSON.stringify(data));
      return;
    } catch (err) {
      console.error('Proxy Error:', err);
      // If collection failed upstream, check fallback
      if (collMatch && POPULAR_COLLECTIONS[collMatch[1]]) {
        res.writeHead(200);
        res.end(JSON.stringify(POPULAR_COLLECTIONS[collMatch[1]]));
        return;
      }
      res.writeHead(500);
      res.end(JSON.stringify({ error: err.message }));
      return;
    }
  }

  // ── STATIC FILE SERVING ───────────────────────────────────────
  let safePath = decodeURIComponent(pathname.replace(/^\/+/, ''));
  if (!safePath) safePath = 'index.html';

  let filePath = path.join(ROOT, safePath);
  if (!fs.existsSync(filePath) || fs.statSync(filePath).isDirectory()) {
    filePath = path.join(ROOT, 'index.html');
  }

  const ext = path.extname(filePath).toLowerCase();
  const contentType = MIME_TYPES[ext] || 'application/octet-stream';

  fs.readFile(filePath, (err, data) => {
    if (err) {
      res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('404 Not Found');
    } else {
      res.writeHead(200, { 'Content-Type': contentType });
      res.end(data);
    }
  });
});

function getLanIps() {
  const ips = [];
  const ifaces = os.networkInterfaces();
  for (const name of Object.keys(ifaces)) {
    for (const iface of ifaces[name]) {
      if (iface.family === 'IPv4' && !iface.internal) {
        ips.push(iface.address);
      }
    }
  }
  return ips;
}

server.listen(PORT, '0.0.0.0', () => {
  const lanIps = getLanIps();
  console.log('=================================================');
  console.log(` Logbox Node Server (Static + Rich API Proxy)`);
  console.log(` Local URL:   http://localhost:${PORT}`);
  lanIps.forEach(ip => {
    console.log(` LAN URL:     http://${ip}:${PORT}`);
  });
  console.log('=================================================');
  ensureLocalSearchIndex(false)
    .then(s => console.log(`[SearchIndex] Ready: ${s.meta?.total || 0} items (updated ${s.meta?.updatedAt || 'now'})`))
    .catch(err => console.warn('[SearchIndex] Background warm error:', err.message));
});
