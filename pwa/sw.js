/* Urdu Qaida (اُردو قاعدہ) — Offline-First Service Worker */

const CACHE_VERSION = 'urdu-qaida-v1';
const SHELL_ASSETS = [
  './',
  './index.html',
  './styles.css?v=1',
  './manifest.webmanifest?v=1',
  './js/state.js?v=1',
  './js/audio.js?v=1',
  './js/ai.js?v=1',
  './js/tracing.js?v=1',
  './js/games.js?v=1',
  './js/screens.js?v=1',
  './js/settings.js?v=1',
  './js/app.js?v=1',
  './data/app_data.json',
  './data/assets_manifest.json',
  './fonts/mehr_nastaliq_web.ttf',
  './fonts/nunito.ttf',
  './icons/icon-192.png',
  './icons/icon-512.jpg',
  './assets/img_qaida_hero.jpg',
  './assets/img_star_garden.jpg',
  './assets/ic_pomegranate.svg'
];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE_VERSION)
      .then((cache) => cache.addAll(SHELL_ASSETS).catch(() => {}))
      .then(() => self.skipWaiting())
  );
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys()
      .then((keys) => Promise.all(
        keys
          .filter((key) => key.startsWith('urdu-qaida-') && key !== CACHE_VERSION)
          .map((key) => caches.delete(key))
      ))
      .then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', (event) => {
  const req = event.request;
  if (req.method !== 'GET') return;

  const url = new URL(req.url);
  // Never intercept cross-origin Gemini API calls
  if (url.origin !== self.location.origin) return;

  const isAudioOrMedia =
    url.pathname.includes('/audio/') ||
    url.pathname.includes('/fonts/') ||
    url.pathname.includes('/assets/') ||
    url.pathname.includes('/icons/');

  if (isAudioOrMedia) {
    event.respondWith(
      caches.open(CACHE_VERSION).then(async (cache) => {
        const cached = await cache.match(req, { ignoreSearch: true });
        if (cached) return cached;
        const response = await fetch(req);
        if (response && response.ok) {
          cache.put(req, response.clone()).catch(() => {});
        }
        return response;
      })
    );
    return;
  }

  // Network-first with cache fallback for HTML/JS/CSS/JSON so updates arrive cleanly while working 100% offline
  event.respondWith(
    fetch(req)
      .then((response) => {
        if (response && response.ok) {
          const clone = response.clone();
          caches.open(CACHE_VERSION).then((cache) => cache.put(req, clone)).catch(() => {});
        }
        return response;
      })
      .catch(async () => {
        const cache = await caches.open(CACHE_VERSION);
        const exact = await cache.match(req);
        if (exact) return exact;
        const noQuery = await cache.match(req, { ignoreSearch: true });
        if (noQuery) return noQuery;
        if (req.mode === 'navigate') {
          return cache.match('./index.html');
        }
        return new Response('Offline', { status: 503, statusText: 'Offline' });
      })
  );
});
