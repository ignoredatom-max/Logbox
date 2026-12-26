/**
 * Logbox Shared Streaming Direct-Link Resolver (Zero-dependency pure ESM)
 * Used identically by Cloudflare Worker (KV-backed) and local server.js (disk/memory cached).
 *
 * Layered lookup (on provider icon tap, cached 21 days for MOTN / 3 days for Wikidata):
 * 1. Movie of the Night Streaming Availability API v4 (optional key: MOTN_API_KEY or RAPIDAPI_KEY)
 * 2. Free keyless Wikidata SPARQL (Netflix P1874, JioHotstar P11049, Apple TV P9586/P9751,
 *    MUBI P7299, Crunchyroll P11330) + Apple iTunes India Search fallback
 */

const MOTN_V4_BASE = 'https://api.movieofthenight.com/v4';
const RAPIDAPI_HOST = 'streaming-availability.p.rapidapi.com';
const WIKIDATA_SPARQL_URL = 'https://query.wikidata.org/sparql';
const ITUNES_SEARCH_URL = 'https://itunes.apple.com/search';

export const OTT_CACHE_TTL_MOTN_MS = 21 * 24 * 60 * 60 * 1000;
export const OTT_CACHE_TTL_FREE_MS = 3 * 24 * 60 * 60 * 1000;
export const OTT_QUOTA_COOLDOWN_MS = 60 * 60 * 1000;

export function normalizeProviderKey(providerId, providerName) {
  const pid = Number(providerId || 0);
  const n = String(providerName || '').trim().toLowerCase();

  if (pid === 8 || pid === 1796 || n === 'netflix' || n.includes('netflix')) return 'netflix';
  if (pid === 2336 || pid === 122 || pid === 337 || n === 'hotstar' || n.includes('hotstar') || n.includes('jiohotstar') || n.includes('disney')) return 'hotstar';
  if (pid === 119 || pid === 9 || pid === 10 || pid === 2100 || n === 'prime' || n.includes('amazon') || n.includes('prime video')) return 'prime';
  if (pid === 220 || n === 'jiocinema' || n.includes('jiocinema') || n.includes('jio cinema')) return 'jiocinema';
  if (pid === 350 || pid === 2 || n === 'apple' || n === 'appletv' || n.includes('apple tv')) return 'apple';
  if (pid === 237 || n === 'sonyliv' || n.includes('sonyliv') || n.includes('sony liv')) return 'sonyliv';
  if (pid === 232 || n === 'zee5' || n.includes('zee5') || n.includes('zee 5')) return 'zee5';
  if (pid === 192 || pid === 188 || n === 'youtube' || n.includes('youtube')) return 'youtube';
  if (pid === 283 || n === 'crunchyroll' || n.includes('crunchyroll')) return 'crunchyroll';
  if (pid === 11 || n === 'mubi' || n.includes('mubi')) return 'mubi';
  if (pid === 562 || n === 'lionsgate' || n.includes('lionsgate')) return 'lionsgate';
  if (pid === 515 || n === 'mxplayer' || n.includes('mx player')) return 'mxplayer';
  if (pid === 532 || n === 'aha' || n.includes('aha ')) return 'aha';
  if (pid === 315 || n === 'hoichoi' || n.includes('hoichoi')) return 'hoichoi';
  if (pid === 309 || n === 'sunnxt' || n.includes('sun nxt')) return 'sunnxt';
  if (pid === 538 || n === 'plex' || n.includes('plex')) return 'plex';
  if (pid === 344 || n === 'viki' || n.includes('viki')) return 'viki';
  if (pid === 510 || pid === 520 || n === 'discovery' || n.includes('discovery')) return 'discovery';
  return '';
}

function isSafeHttpUrl(raw) {
  if (typeof raw !== 'string') return false;
  const trimmed = raw.trim();
  return /^https?:\/\/[a-z0-9.-]+/i.test(trimmed);
}

function normalizeTitleCompare(raw) {
  return String(raw || '')
    .toLowerCase()
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/[^a-z0-9]+/g, ' ')
    .trim();
}

async function fetchWithTimeout(url, options = {}, timeoutMs = 4000) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  try {
    return await fetch(url, { ...options, signal: controller.signal });
  } finally {
    clearTimeout(timer);
  }
}

function optionTypeScore(optType) {
  const t = String(optType || '').toLowerCase();
  if (t === 'subscription' || t === 'free' || t === 'ads') return 4;
  if (t === 'addon') return 3;
  if (t === 'rent') return 2;
  if (t === 'buy') return 1;
  return 0;
}

function parseMotnStreamingOptions(data, country) {
  const links = {};
  const scores = {};
  if (!data || !data.streamingOptions) return links;

  const opts = Array.isArray(data.streamingOptions)
    ? data.streamingOptions
    : (Array.isArray(data.streamingOptions[country]) ? data.streamingOptions[country] : []);

  for (const opt of opts) {
    if (!opt || !opt.service) continue;
    const key = normalizeProviderKey(0, opt.service.id || opt.service.name);
    if (!key) continue;

    const candidateUrl = isSafeHttpUrl(opt.link)
      ? opt.link.trim()
      : (isSafeHttpUrl(opt.videoLink) ? opt.videoLink.trim() : '');
    if (!candidateUrl) continue;

    const score = optionTypeScore(opt.type) + (isSafeHttpUrl(opt.link) ? 10 : 0);
    if (!links[key] || score > (scores[key] || 0)) {
      links[key] = candidateUrl;
      scores[key] = score;
    }
  }
  return links;
}

export async function fetchMovieOfNightLinks({ mediaType, tmdbId, imdbId, country = 'in', keys = {} }) {
  const motnKey = String(keys.motnApiKey || '').trim();
  const rapidKey = String(keys.rapidApiKey || '').trim();
  if (!motnKey && !rapidKey) {
    return { attempted: false, ok: false, links: {}, status: 0, quotaLimited: false };
  }

  const useDirect = Boolean(motnKey);
  const baseUrl = useDirect ? MOTN_V4_BASE : `https://${RAPIDAPI_HOST}`;
  const headers = useDirect
    ? { 'Accept': 'application/json', 'X-API-Key': motnKey }
    : { 'Accept': 'application/json', 'X-RapidAPI-Key': rapidKey, 'X-RapidAPI-Host': RAPIDAPI_HOST };

  const querySuffix = `country=${encodeURIComponent(country)}${mediaType === 'tv' ? '&series_granularity=show' : ''}`;
  const candidates = [`${mediaType}/${tmdbId}`];
  if (imdbId && /^tt\d+$/.test(imdbId)) candidates.push(imdbId);

  let lastStatus = 0;
  for (const showId of candidates) {
    try {
      const res = await fetchWithTimeout(`${baseUrl}/shows/${showId}?${querySuffix}`, { headers }, 4500);
      lastStatus = res.status;

      if (res.status === 429 || res.status === 402 || res.status === 403) {
        return { attempted: true, ok: false, links: {}, status: res.status, quotaLimited: true };
      }
      if (res.status === 404) {
        continue;
      }
      if (!res.ok) {
        return { attempted: true, ok: false, links: {}, status: res.status, quotaLimited: false };
      }

      const data = await res.json();
      const links = parseMotnStreamingOptions(data, country);
      return { attempted: true, ok: true, links, status: 200, quotaLimited: false };
    } catch (_) {
      return { attempted: true, ok: false, links: {}, status: lastStatus || 504, quotaLimited: false };
    }
  }

  return {
    attempted: true,
    ok: lastStatus === 404,
    links: {},
    status: lastStatus || 404,
    quotaLimited: false,
  };
}

export async function fetchWikidataLinks({ mediaType, tmdbId, imdbId, country = 'in' }) {
  const cleanTmdb = /^\d+$/.test(String(tmdbId || '')) ? String(tmdbId) : '';
  const cleanImdb = /^tt\d+$/.test(String(imdbId || '')) ? String(imdbId) : '';
  if (!cleanTmdb && !cleanImdb) return {};

  const tmdbProp = mediaType === 'tv' ? 'wdt:P4983' : 'wdt:P4947';
  const matchClauses = [];
  if (cleanTmdb) matchClauses.push(`{ ?item ${tmdbProp} "${cleanTmdb}" . }`);
  if (cleanImdb) matchClauses.push(`{ ?item wdt:P345 "${cleanImdb}" . }`);

  const appleProp = mediaType === 'tv' ? 'wdt:P9751' : 'wdt:P9586';
  const extraOpt = mediaType === 'tv'
    ? 'OPTIONAL { ?item wdt:P11330 ?crunchyroll . }'
    : 'OPTIONAL { ?item wdt:P7299 ?mubi . }';

  const sparql = `SELECT ?netflix ?hotstar ?apple ?mubi ?crunchyroll WHERE {
    ${matchClauses.join('\n    UNION\n    ')}
    OPTIONAL { ?item wdt:P1874 ?netflix . }
    OPTIONAL { ?item wdt:P11049 ?hotstar . }
    OPTIONAL { ?item ${appleProp} ?apple . }
    ${extraOpt}
  } LIMIT 5`;

  try {
    const url = `${WIKIDATA_SPARQL_URL}?format=json&query=${encodeURIComponent(sparql)}`;
    const res = await fetchWithTimeout(url, {
      headers: {
        'Accept': 'application/sparql-results+json',
        'User-Agent': 'Logbox/1.0 (https://github.com/ignoredatom-max/Logbox)',
      },
    }, 3000);
    if (!res.ok) return {};
    const data = await res.json();
    const bindings = data?.results?.bindings || [];
    const links = {};

    for (const row of bindings) {
      const netflixVal = row.netflix?.value?.trim();
      if (!links.netflix && netflixVal && /^[a-z0-9_-]+$/i.test(netflixVal)) {
        links.netflix = `https://www.netflix.com/title/${netflixVal}`;
      }

      const hotstarVal = row.hotstar?.value?.trim();
      if (!links.hotstar && hotstarVal) {
        if (isSafeHttpUrl(hotstarVal)) {
          links.hotstar = hotstarVal;
        } else {
          const cleanHs = hotstarVal.replace(/^\/+/, '');
          links.hotstar = `https://www.hotstar.com/${cleanHs.startsWith('in/') ? cleanHs : `${country}/${cleanHs}`}`;
        }
      }

      const appleVal = row.apple?.value?.trim();
      if (!links.apple && appleVal && /^[a-z0-9._-]+$/i.test(appleVal)) {
        links.apple = `https://tv.apple.com/${country}/${mediaType === 'tv' ? 'show' : 'movie'}/${appleVal}`;
      }

      const mubiVal = row.mubi?.value?.trim();
      if (!links.mubi && mubiVal && /^[a-z0-9_-]+$/i.test(mubiVal)) {
        links.mubi = `https://mubi.com/films/${mubiVal}`;
      }

      const crunchyVal = row.crunchyroll?.value?.trim();
      if (!links.crunchyroll && crunchyVal && /^[a-z0-9/_-]+$/i.test(crunchyVal)) {
        links.crunchyroll = `https://www.crunchyroll.com/series/${crunchyVal.replace(/^series\//i, '')}`;
      }
    }
    return links;
  } catch (_) {
    return {};
  }
}

export async function fetchAppleItunesLink({ mediaType, title, country = 'in' }) {
  const normQuery = normalizeTitleCompare(title);
  if (!normQuery) return '';
  try {
    const mediaParam = mediaType === 'tv' ? 'tvShow' : 'movie';
    const url = `${ITUNES_SEARCH_URL}?term=${encodeURIComponent(String(title).trim())}&country=${encodeURIComponent(country.toUpperCase())}&media=${mediaParam}&limit=5`;
    const res = await fetchWithTimeout(url, {
      headers: { 'Accept': 'application/json', 'User-Agent': 'Logbox/1.0' },
    }, 2000);
    if (!res.ok) return '';
    const data = await res.json();
    const list = Array.isArray(data?.results) ? data.results : [];
    for (const item of list) {
      const candidateTitle = normalizeTitleCompare(mediaType === 'tv' ? item.collectionName : item.trackName);
      if (candidateTitle && candidateTitle === normQuery) {
        const viewUrl = mediaType === 'tv' ? item.collectionViewUrl : item.trackViewUrl;
        if (isSafeHttpUrl(viewUrl)) return viewUrl.trim();
      }
    }
  } catch (_) {}
  return '';
}

export async function resolveStreamingLinks({
  type,
  id,
  imdbId = '',
  title = '',
  country = 'in',
  service = '',
  mode = 'full',
  keys = {},
  cacheGet,
  cacheSet,
}) {
  const mediaType = (type === 'tv' || type === 'series') ? 'tv' : 'movie';
  const tmdbId = String(id || '').trim();
  const cleanCountry = String(country || 'in').trim().toLowerCase() || 'in';
  const requestedKey = String(service || '').trim().toLowerCase();
  const isFreeOnly = String(mode || 'full').trim().toLowerCase() === 'free';
  const hasMotnKey = Boolean(String(keys.motnApiKey || '').trim() || String(keys.rapidApiKey || '').trim());

  if (!/^\d+$/.test(tmdbId)) {
    return {
      ok: false,
      mediaType,
      tmdbId,
      country: cleanCountry,
      links: {},
      linkSources: {},
      hasMotnData: false,
      motnConfigured: hasMotnKey,
      motnQuotaLimited: false,
      cached: false,
    };
  }

  const cacheKey = `ott:${cleanCountry}:${mediaType}:${tmdbId}`;
  const now = Date.now();

  if (typeof cacheGet === 'function') {
    try {
      const cached = await cacheGet(cacheKey);
      if (cached && typeof cached === 'object') {
        const ageMs = now - Number(cached.updatedAt || 0);
        const maxAge = cached.hasMotnData ? OTT_CACHE_TTL_MOTN_MS : OTT_CACHE_TTL_FREE_MS;
        const canReuse = ageMs >= 0 && ageMs < maxAge && (
          cached.hasMotnData
          || isFreeOnly
          || !hasMotnKey
          || cached.motnStatus === 404
          || (cached.motnRetryAfter && now < cached.motnRetryAfter)
        );
        if (canReuse) {
          return {
            ok: true,
            mediaType,
            tmdbId,
            country: cleanCountry,
            links: cached.links || {},
            linkSources: cached.linkSources || {},
            hasMotnData: Boolean(cached.hasMotnData),
            motnConfigured: hasMotnKey,
            motnQuotaLimited: Boolean(cached.motnRetryAfter && now < cached.motnRetryAfter),
            cached: true,
          };
        }
      }
    } catch (_) {}
  }

  let motnRes = { attempted: false, ok: false, links: {}, status: 0, quotaLimited: false };
  if (hasMotnKey && !isFreeOnly) {
    motnRes = await fetchMovieOfNightLinks({ mediaType, tmdbId, imdbId, country: cleanCountry, keys });
  }

  // Run free Wikidata + iTunes fallback when MOTN isn't configured, missed/failed, or omitted the requested provider
  const needFreeFallback = !motnRes.ok
    || Object.keys(motnRes.links).length === 0
    || (requestedKey && !motnRes.links[requestedKey]);

  let wdLinks = {};
  let appleItunes = '';
  if (needFreeFallback) {
    const needItunes = Boolean(title && !motnRes.links.apple && (!requestedKey || requestedKey === 'apple'));
    const [wdOut, itunesOut] = await Promise.all([
      fetchWikidataLinks({ mediaType, tmdbId, imdbId, country: cleanCountry }),
      needItunes ? fetchAppleItunesLink({ mediaType, title, country: cleanCountry }) : Promise.resolve(''),
    ]);
    wdLinks = wdOut || {};
    appleItunes = (!wdLinks.apple && itunesOut) ? itunesOut : '';
  }

  const links = {};
  const linkSources = {};

  for (const [k, u] of Object.entries(wdLinks)) {
    if (isSafeHttpUrl(u)) {
      links[k] = u;
      linkSources[k] = 'wikidata';
    }
  }
  if (!links.apple && isSafeHttpUrl(appleItunes)) {
    links.apple = appleItunes;
    linkSources.apple = 'itunes';
  }
  for (const [k, u] of Object.entries(motnRes.links)) {
    if (isSafeHttpUrl(u)) {
      links[k] = u;
      linkSources[k] = 'motn';
    }
  }

  const hasMotnData = Boolean(motnRes.ok && motnRes.status === 200);
  const motnRetryAfter = motnRes.quotaLimited ? (now + OTT_QUOTA_COOLDOWN_MS) : 0;
  const ttlSec = hasMotnData
    ? Math.floor(OTT_CACHE_TTL_MOTN_MS / 1000)
    : (motnRes.quotaLimited ? Math.floor(OTT_QUOTA_COOLDOWN_MS / 1000) : Math.floor(OTT_CACHE_TTL_FREE_MS / 1000));

  const record = {
    updatedAt: now,
    links,
    linkSources,
    hasMotnData,
    motnStatus: motnRes.status || 0,
    motnRetryAfter,
  };

  if (typeof cacheSet === 'function') {
    try {
      await cacheSet(cacheKey, record, ttlSec);
    } catch (_) {}
  }

  return {
    ok: true,
    mediaType,
    tmdbId,
    country: cleanCountry,
    links,
    linkSources,
    hasMotnData,
    motnConfigured: hasMotnKey,
    motnQuotaLimited: motnRes.quotaLimited,
    cached: false,
  };
}
