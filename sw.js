const SW_CACHE = 'logbox-cache-v2216';
const SHELL_ASSETS = [
  './',
  './index.html',
  './manifest.json',
  './icon-192.png',
  './icon-512.png',
  './logo.png'
];
const IMMUTABLE_CDN_ASSETS = [
  'https://www.gstatic.com/firebasejs/10.12.0/firebase-app.js',
  'https://www.gstatic.com/firebasejs/10.12.0/firebase-auth.js',
  'https://www.gstatic.com/firebasejs/10.12.0/firebase-firestore.js',
  'https://cdnjs.cloudflare.com/ajax/libs/html2canvas/1.4.1/html2canvas.min.js'
];

function isImmutableCdnUrl(url) {
  return (
    (url.origin === 'https://www.gstatic.com' && url.pathname.startsWith('/firebasejs/10.12.0/')) ||
    url.href.startsWith('https://cdnjs.cloudflare.com/ajax/libs/html2canvas/1.4.1/')
  );
}

self.addEventListener('install', (event) => {
  self.skipWaiting();
  event.waitUntil((async () => {
    const cache = await caches.open(SW_CACHE);
    await Promise.allSettled([
      ...SHELL_ASSETS.map((u) => cache.add(new Request(u, { cache: 'reload' })).catch(() => {})),
      ...IMMUTABLE_CDN_ASSETS.map((u) => cache.add(u).catch(() => {}))
    ]);
  })());
});

self.addEventListener('activate', (event) => {
  event.waitUntil((async () => {
    const keys = await caches.keys();
    await Promise.all(keys.filter((k) => k !== SW_CACHE).map((k) => caches.delete(k)));
    await self.clients.claim();
  })());
});

self.addEventListener('fetch', (event) => {
  const req = event.request;
  if (req.method !== 'GET') return;

  const url = new URL(req.url);

  // Immutable versioned runtime SDKs (Firebase 10.12.0 + html2canvas 1.4.1): Cache-First for instant cold start
  if (isImmutableCdnUrl(url)) {
    event.respondWith((async () => {
      const cache = await caches.open(SW_CACHE);
      const cached = await cache.match(req);
      if (cached) return cached;
      const res = await fetch(req);
      if (res && (res.ok || res.type === 'cors')) {
        cache.put(req, res.clone()).catch(() => {});
      }
      return res;
    })());
    return;
  }

  // On Capacitor native Android (https://localhost), local files are already served directly from APK assets
  if (url.origin === self.location.origin && url.hostname === 'localhost' && !url.port) return;

  // Cache Google Fonts stylesheets & woff2 files so Serif mode remains offline-ready
  if (url.origin === 'https://fonts.googleapis.com' || url.origin === 'https://fonts.gstatic.com') {
    event.respondWith((async () => {
      const cache = await caches.open(SW_CACHE);
      const cached = await cache.match(req);
      if (url.origin === 'https://fonts.gstatic.com' && cached) return cached;
      const netPromise = fetch(req).then((res) => {
        if (res && (res.ok || res.type === 'cors' || res.type === 'opaque')) {
          cache.put(req, res.clone()).catch(() => {});
        }
        return res;
      }).catch(() => null);
      return cached || (await netPromise) || new Response('', { status: 504 });
    })());
    return;
  }

  // Never intercept cross-origin APIs, Firestore/Auth endpoints, remote images, or local /api/ proxy
  if (url.origin !== self.location.origin) return;
  if (url.pathname.includes('/api/')) return;
  if (url.pathname.includes('/fdroid/')) return;

  // Same-origin static assets (logo/icons/manifest): Cache-First + silent revalidate
  if (/\.(png|jpg|jpeg|webp|svg|json|css)$/i.test(url.pathname)) {
    event.respondWith((async () => {
      const cache = await caches.open(SW_CACHE);
      const cached = await cache.match(req);
      const netPromise = fetch(req).then((res) => {
        if (res && res.ok) cache.put(req, res.clone()).catch(() => {});
        return res;
      }).catch(() => null);
      return cached || (await netPromise) || new Response('', { status: 504 });
    })());
    return;
  }

  // App HTML shell: Network-First online (keeps PWA releases fresh) with immediate Cache fallback
  if (req.mode === 'navigate' || url.pathname === '/' || url.pathname.endsWith('.html') || url.pathname.endsWith('/')) {
    event.respondWith((async () => {
      const cache = await caches.open(SW_CACHE);
      try {
        const res = await fetch(req);
        if (res && res.ok) cache.put(req, res.clone()).catch(() => {});
        return res;
      } catch (_) {
        return (await cache.match(req)) || (await cache.match('./index.html')) || (await cache.match('./'));
      }
    })());
  }
});
