/* Urdu Qaida PWA — State, Storage, Salted SHA-256 PIN, Timer & IndexedDB Media Cache */

window.Qaida = window.Qaida || {};

(function (ns) {
  const PROGRESS_KEY = 'urdu_qaida_progress_v1';
  const SETTINGS_KEY = 'urdu_qaida_settings_v1';
  const TIMER_KEY = 'urdu_qaida_timer_v1';
  const API_KEY_STORAGE = 'urdu_qaida_byok_gemini_key_v1';
  const PIN_STORAGE = 'urdu_qaida_parent_pin_v1';
  const IDB_NAME = 'urdu_qaida_media_cache_v1';
  const IDB_STORE = 'tts_clips';

  const URDU_DIGITS = ['۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹'];

  function toUrduDigits(n) {
    return String(n).replace(/[0-9]/g, (d) => URDU_DIGITS[Number(d)]);
  }

  function formatUrduFraction(done, total) {
    return `${toUrduDigits(done)} / ${toUrduDigits(total)}`;
  }

  function escapeHtml(str) {
    return String(str ?? '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  /** Safe DOM element factory using textContent (never raw innerHTML). */
  function el(tag, attrs = {}, children = []) {
    const node = document.createElement(tag);
    for (const [key, val] of Object.entries(attrs || {})) {
      if (val === undefined || val === null || val === false) continue;
      if (key === 'className') {
        node.className = val;
      } else if (key === 'text') {
        node.textContent = String(val);
      } else if (key === 'style' && typeof val === 'object') {
        Object.assign(node.style, val);
      } else if (key.startsWith('on') && typeof val === 'function') {
        node.addEventListener(key.slice(2).toLowerCase(), val);
      } else if (key === 'dataset' && typeof val === 'object') {
        for (const [dk, dv] of Object.entries(val)) {
          node.dataset[dk] = String(dv);
        }
      } else if (val === true) {
        node.setAttribute(key, '');
      } else {
        node.setAttribute(key, String(val));
      }
    }
    const list = Array.isArray(children) ? children : [children];
    for (const child of list) {
      if (child === null || child === undefined || child === false) continue;
      if (typeof child === 'string' || typeof child === 'number') {
        node.appendChild(document.createTextNode(String(child)));
      } else if (child instanceof Node) {
        node.appendChild(child);
      }
    }
    return node;
  }

  function visualNode(iconKey, emoji, altText = '', sizePx = 32) {
    if (iconKey === 'pomegranate') {
      return el('img', {
        src: './assets/ic_pomegranate.svg',
        alt: altText || 'انار',
        className: 'pomegranate-img',
        style: { width: `${sizePx}px`, height: `${sizePx}px` }
      });
    }
    if (emoji) {
      return el('span', {
        text: emoji,
        'aria-hidden': 'true',
        style: { fontSize: `${Math.round(sizePx * 0.9)}px`, lineHeight: '1.1' }
      });
    }
    return null;
  }

  function shapeSvg(kind, color) {
    const svgNS = 'http://www.w3.org/2000/svg';
    const svg = document.createElementNS(svgNS, 'svg');
    svg.setAttribute('viewBox', '0 0 64 64');
    svg.setAttribute('class', 'shape-svg');
    svg.setAttribute('aria-hidden', 'true');
    let shape;
    switch (kind) {
      case 'CIRCLE':
        shape = document.createElementNS(svgNS, 'circle');
        shape.setAttribute('cx', '32');
        shape.setAttribute('cy', '32');
        shape.setAttribute('r', '24');
        break;
      case 'TRIANGLE':
        shape = document.createElementNS(svgNS, 'polygon');
        shape.setAttribute('points', '32,8 56,54 8,54');
        break;
      case 'SQUARE':
        shape = document.createElementNS(svgNS, 'rect');
        shape.setAttribute('x', '10');
        shape.setAttribute('y', '10');
        shape.setAttribute('width', '44');
        shape.setAttribute('height', '44');
        shape.setAttribute('rx', '5');
        break;
      case 'RECTANGLE':
        shape = document.createElementNS(svgNS, 'rect');
        shape.setAttribute('x', '6');
        shape.setAttribute('y', '16');
        shape.setAttribute('width', '52');
        shape.setAttribute('height', '32');
        shape.setAttribute('rx', '5');
        break;
      case 'OVAL':
        shape = document.createElementNS(svgNS, 'ellipse');
        shape.setAttribute('cx', '32');
        shape.setAttribute('cy', '32');
        shape.setAttribute('rx', '26');
        shape.setAttribute('ry', '18');
        break;
      case 'STAR':
        shape = document.createElementNS(svgNS, 'polygon');
        shape.setAttribute('points', '32,6 39,23 58,24 43,36 48,54 32,44 16,54 21,36 6,24 25,23');
        break;
      case 'CRESCENT':
        shape = document.createElementNS(svgNS, 'path');
        shape.setAttribute('d', 'M41,10 A22,22 0 1,0 41,54 A17,17 0 1,1 41,10 Z');
        break;
      case 'HEART':
      default:
        shape = document.createElementNS(svgNS, 'path');
        shape.setAttribute('d', 'M32,54 C14,42 8,30 8,21 A12,12 0 0,1 32,16 A12,12 0 0,1 56,21 C56,30 50,42 32,54 Z');
        break;
    }
    shape.setAttribute('fill', color || '#0F766E');
    svg.appendChild(shape);
    return svg;
  }

  function todayKey() {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  }

  function readJson(key, fallback) {
    try {
      const raw = localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch {
      return fallback;
    }
  }

  function writeJson(key, val) {
    try {
      localStorage.setItem(key, JSON.stringify(val));
    } catch {
      // Ignore quota errors in private browsing
    }
  }

  // Progress
  const defaultProgress = {
    learnedLetters: [],
    tracedLetters: [],
    solvedWords: [],
    readSentences: [],
    readStories: [],
    quizStars: 0,
    soundEnabled: true,
    showAerab: true
  };

  function loadProgress() {
    return Object.assign({}, defaultProgress, readJson(PROGRESS_KEY, {}));
  }

  // Settings
  const defaultSettings = {
    speed: 'normal', // slow | normal | fast
    theme: 'system', // system | light | dark
    useGeminiTts: false
  };

  function loadSettings() {
    return Object.assign({}, defaultSettings, readJson(SETTINGS_KEY, {}));
  }

  // Daily Timer
  function loadTimer() {
    const t = Object.assign({ limitMinutes: 0, usedSecondsToday: 0, dayKey: todayKey() }, readJson(TIMER_KEY, {}));
    if (t.dayKey !== todayKey()) {
      t.dayKey = todayKey();
      t.usedSecondsToday = 0;
      writeJson(TIMER_KEY, t);
    }
    return t;
  }

  const state = {
    data: null,
    route: 'home',
    lettersTab: 0, // 0 = board/card, 1 = sounds (bhaari/harkaat/vowels)
    lettersViewMode: 'grid', // grid | card
    selectedLetterIndex: 0,
    selectedFamily: null,
    soundsSubTab: 0, // 0 = bhaari, 1 = harkaat, 2 = vowels
    selectedHarkatBaseIndex: 0,
    selectedHarkatType: 'ZABAR',
    selectedVowelBaseIndex: 0,
    selectedVowelType: 'ALIF',
    readingTab: 0, // 0 = jorh-torh, 1 = sentences, 2 = stories
    libraryFilter: null,
    practiceTab: 0, // 0 = games, 1 = gup shup
    quizMode: 'MIXED',
    tracingLetterIndex: 0,
    tracingShapeMode: 'FULL',
    tracingShowGuide: true,
    tracingSlantedQalam: true,
    homeWordIndex: 0,
    homeSentenceIndex: 0,
    activeGeneratedWord: null,
    activeGeneratedSentence: null,
    isGeneratingWord: false,
    isGeneratingSentence: false,
    dailyNoticeUrdu: null,
    storyPlayingId: null,
    storyPlayingLineIndex: null,
    storyQuestionAnswers: {},
    deferredInstallPrompt: null,
    progress: loadProgress(),
    settings: loadSettings(),
    timer: loadTimer()
  };

  function totalStars() {
    const p = state.progress;
    return (
      p.learnedLetters.length +
      p.tracedLetters.length +
      p.solvedWords.length +
      p.readSentences.length +
      p.readStories.length +
      (p.quizStars || 0)
    );
  }

  function saveProgress() {
    writeJson(PROGRESS_KEY, state.progress);
  }

  function saveSettings() {
    writeJson(SETTINGS_KEY, state.settings);
    applyTheme();
  }

  function saveTimer() {
    writeJson(TIMER_KEY, state.timer);
  }

  function applyTheme() {
    const root = document.documentElement;
    if (state.settings.theme === 'dark') {
      root.setAttribute('data-theme', 'dark');
    } else if (state.settings.theme === 'light') {
      root.setAttribute('data-theme', 'light');
    } else {
      root.removeAttribute('data-theme');
    }
  }

  function markUnique(arrName, id) {
    const arr = state.progress[arrName];
    if (!arr.includes(id)) {
      arr.push(id);
      saveProgress();
      return true;
    }
    return false;
  }

  function addQuizStars(count = 1) {
    state.progress.quizStars = (state.progress.quizStars || 0) + count;
    saveProgress();
  }

  // BYOK Gemini API key in browser localStorage only
  function sanitizeApiKey(raw) {
    return String(raw || '')
      .replace(/[\u200B-\u200F\u202A-\u202E\u2066-\u2069\uFEFF]/g, '')
      .trim();
  }

  function getApiKey() {
    try {
      return sanitizeApiKey(localStorage.getItem(API_KEY_STORAGE) || '');
    } catch {
      return '';
    }
  }

  function setApiKey(key) {
    try {
      const clean = sanitizeApiKey(key);
      if (!clean) {
        localStorage.removeItem(API_KEY_STORAGE);
      } else {
        localStorage.setItem(API_KEY_STORAGE, clean);
      }
    } catch {
      // ignore
    }
  }

  function maskApiKey(key) {
    if (!key) return '';
    if (key.length <= 10) return '••••••';
    return `${key.slice(0, 6)}••••${key.slice(-4)}`;
  }

  // Salted SHA-256 PIN lock using Web Crypto API
  async function sha256Hex(text) {
    const enc = new TextEncoder().encode(text);
    const buf = await crypto.subtle.digest('SHA-256', enc);
    return Array.from(new Uint8Array(buf))
      .map((b) => b.toString(16).padStart(2, '0'))
      .join('');
  }

  function randomSaltHex() {
    const bytes = new Uint8Array(16);
    crypto.getRandomValues(bytes);
    return Array.from(bytes)
      .map((b) => b.toString(16).padStart(2, '0'))
      .join('');
  }

  function getPinRecord() {
    return readJson(PIN_STORAGE, null);
  }

  function hasParentPin() {
    const rec = getPinRecord();
    return Boolean(rec && rec.salt && rec.hash);
  }

  function isValidPinFormat(pin) {
    return /^[0-9]{4,8}$/.test(String(pin || ''));
  }

  async function setParentPin(rawPin) {
    if (!isValidPinFormat(rawPin)) return false;
    const salt = randomSaltHex();
    const hash = await sha256Hex(`${salt}:${rawPin}:urdu_qaida_pin_v1`);
    writeJson(PIN_STORAGE, { salt, hash, failed: 0, lockedUntil: 0 });
    return true;
  }

  function clearParentPin() {
    try {
      localStorage.removeItem(PIN_STORAGE);
    } catch {
      // ignore
    }
  }

  async function verifyParentPin(rawPin) {
    const rec = getPinRecord();
    if (!rec || !rec.salt || !rec.hash) return { ok: true };
    const now = Date.now();
    if (rec.lockedUntil && now < rec.lockedUntil) {
      return { ok: false, lockedSeconds: Math.ceil((rec.lockedUntil - now) / 1000) };
    }
    const candidate = await sha256Hex(`${rec.salt}:${rawPin}:urdu_qaida_pin_v1`);
    if (candidate === rec.hash) {
      rec.failed = 0;
      rec.lockedUntil = 0;
      writeJson(PIN_STORAGE, rec);
      return { ok: true };
    }
    rec.failed = (rec.failed || 0) + 1;
    const maxAttempts = 5;
    if (rec.failed >= maxAttempts) {
      rec.lockedUntil = now + 30_000;
      rec.failed = 0;
      writeJson(PIN_STORAGE, rec);
      return { ok: false, lockedSeconds: 30 };
    }
    writeJson(PIN_STORAGE, rec);
    return { ok: false, remaining: maxAttempts - rec.failed };
  }

  // Timer helpers
  function isTimeUp() {
    const limitSec = (state.timer.limitMinutes || 0) * 60;
    return limitSec > 0 && state.timer.usedSecondsToday >= limitSec;
  }

  function formatDuration(sec) {
    const s = Math.max(0, Math.floor(sec));
    const m = Math.floor(s / 60);
    const r = s % 60;
    return `${m}m ${String(r).padStart(2, '0')}s`;
  }

  // IndexedDB cache for BYOK Gemini TTS audio
  let dbPromise = null;
  function openMediaDb() {
    if (dbPromise) return dbPromise;
    dbPromise = new Promise((resolve, reject) => {
      if (!('indexedDB' in window)) {
        reject(new Error('IndexedDB unavailable'));
        return;
      }
      const req = indexedDB.open(IDB_NAME, 1);
      req.onupgradeneeded = () => {
        const db = req.result;
        if (!db.objectStoreNames.contains(IDB_STORE)) {
          db.createObjectStore(IDB_STORE, { keyPath: 'key' });
        }
      };
      req.onsuccess = () => resolve(req.result);
      req.onerror = () => reject(req.error);
    });
    return dbPromise;
  }

  async function idbGetClip(key) {
    try {
      const db = await openMediaDb();
      return await new Promise((resolve, reject) => {
        const tx = db.transaction(IDB_STORE, 'readonly');
        const req = tx.objectStore(IDB_STORE).get(key);
        req.onsuccess = () => resolve(req.result || null);
        req.onerror = () => reject(req.error);
      });
    } catch {
      return null;
    }
  }

  async function idbPutClip(key, wavBuffer) {
    try {
      const db = await openMediaDb();
      return await new Promise((resolve, reject) => {
        const tx = db.transaction(IDB_STORE, 'readwrite');
        tx.objectStore(IDB_STORE).put({
          key,
          data: wavBuffer,
          size: wavBuffer.byteLength,
          updatedAt: Date.now()
        });
        tx.oncomplete = () => resolve(true);
        tx.onerror = () => reject(tx.error);
      });
    } catch {
      return false;
    }
  }

  async function idbGetStats() {
    try {
      const db = await openMediaDb();
      return await new Promise((resolve, reject) => {
        const tx = db.transaction(IDB_STORE, 'readonly');
        const req = tx.objectStore(IDB_STORE).getAll();
        req.onsuccess = () => {
          const rows = req.result || [];
          const bytes = rows.reduce((acc, r) => acc + (r.size || 0), 0);
          resolve({ count: rows.length, bytes });
        };
        req.onerror = () => reject(req.error);
      });
    } catch {
      return { count: 0, bytes: 0 };
    }
  }

  async function idbClearAll() {
    try {
      const db = await openMediaDb();
      return await new Promise((resolve, reject) => {
        const tx = db.transaction(IDB_STORE, 'readwrite');
        tx.objectStore(IDB_STORE).clear();
        tx.oncomplete = () => resolve(true);
        tx.onerror = () => reject(tx.error);
      });
    } catch {
      return false;
    }
  }

  const MD_ICON_PATHS = {
    verified_user: 'M12 1L3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5l-9-4zm-2 16l-4-4 1.41-1.41L10 14.17l6.59-6.59L18 9l-8 8z',
    cloud: 'M19.35 10.04C18.67 6.59 15.64 4 12 4 9.11 4 6.6 5.64 5.35 8.04 2.34 8.36 0 10.91 0 14c0 3.31 2.69 6 6 6h13c2.76 0 5-2.24 5-5 0-2.64-2.05-4.78-4.65-4.96z',
    volume_up: 'M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z',
    volume_off: 'M16.5 12c0-1.77-1.02-3.29-2.5-4.03v2.21l2.45 2.45c.03-.2.05-.41.05-.63zm2.5 0c0 .94-.2 1.82-.54 2.64l1.51 1.51C20.63 14.91 21 13.5 21 12c0-4.28-2.99-7.86-7-8.77v2.06c2.89.86 5 3.54 5 6.71zM4.27 3L3 4.27 7.73 9H3v6h4l5 5v-6.73l4.25 4.25c-.67.52-1.42.93-2.25 1.18v2.06c1.38-.31 2.63-.95 3.69-1.81L19.73 21 21 19.73l-9-9L4.27 3zM12 4L9.91 6.09 12 8.18V4z',
    star: 'M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z',
    play_arrow: 'M8 5v14l11-7z',
    stop: 'M6 6h12v12H6z',
    shuffle: 'M10.59 9.17L5.41 4 4 5.41l5.17 5.17 1.42-1.41zM14.5 4l2.04 2.04L4 18.59 5.41 20 17.96 7.46 20 9.5V4h-5.5zm.33 9.41l-1.41 1.41 3.13 3.13L14.5 20H20v-5.5l-2.04 2.04-3.13-3.13z',
    auto_awesome: 'M19 9l1.25-2.75L23 5l-2.75-1.25L19 1l-1.25 2.75L15 5l2.75 1.25L19 9zm-7.5.5L9 4 6.5 9.5 1 12l5.5 2.5L9 20l2.5-5.5L17 12l-5.5-2.5zM19 15l-1.25 2.75L15 19l2.75 1.25L19 23l1.25-2.75L23 19l-2.75-1.25L19 15z',
    menu_book: 'M21 5c-1.11-.35-2.33-.5-3.5-.5-1.95 0-4.05.4-5.5 1.5-1.45-1.1-3.55-1.5-5.5-1.5S2.45 4.9 1 6v14.65c0 .25.25.5.5.5.1 0 .15-.05.25-.05C3.1 20.45 5.05 20 6.5 20c1.95 0 4.05.4 5.5 1.5 1.35-.85 3.8-1.5 5.5-1.5 1.65 0 3.35.3 4.75 1.05.1.05.15.05.25.05.25 0 .5-.25.5-.5V6c-.6-.45-1.25-.75-2-1zm0 13.5c-1.1-.35-2.3-.5-3.5-.5-1.7 0-4.15.65-5.5 1.5V8c1.35-.85 3.8-1.5 5.5-1.5 1.2 0 2.4.15 3.5.5v11.5z',
    auto_stories: 'M19 1l-5 5v11l5-4.5V1zM1 6v14.65c0 .25.25.5.5.5.1 0 .15-.05.25-.05C3.1 20.45 5.05 20 6.5 20c1.95 0 4.05.4 5.5 1.5V6c-1.45-1.1-3.55-1.5-5.5-1.5S2.45 4.9 1 6zm22 13.5V6c-.6-.45-1.25-.75-2-1v13.5c-1.1-.35-2.3-.5-3.5-.5-1.7 0-4.15.65-5.5 1.5v2c1.35-.85 3.8-1.5 5.5-1.5 1.65 0 3.35.3 4.75 1.05.1.05.15.05.25.05.25 0 .5-.25.5-.5v-1.1z',
    collections_bookmark: 'M4 6H2v14c0 1.1.9 2 2 2h14v-2H4V6zm16-4H8c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm0 10l-2.5-1.5L15 12V4h5v8z',
    quiz: 'M4 6H2v14c0 1.1.9 2 2 2h14v-2H4V6zm16-4H8c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm-6.49 13.75c-.58 0-1.05-.47-1.05-1.05s.47-1.05 1.05-1.05 1.05.47 1.05 1.05-.47 1.05-1.05 1.05zm1.73-4.61c-.67.45-.88.78-.88 1.46h-1.69c0-1.08.35-1.72 1.18-2.26.64-.43.96-.71.96-1.26 0-.62-.5-1.04-1.21-1.04-.75 0-1.22.43-1.31 1.13h-1.7c.12-1.57 1.3-2.62 3.04-2.62 1.72 0 2.93 1.01 2.93 2.45 0 .93-.44 1.56-1.32 2.14z',
    chat: 'M20 2H4c-1.1 0-1.99.9-1.99 2L2 22l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM6 9h12v2H6V9zm8 5H6v-2h8v2zm4-6H6V6h12v2z',
    draw: 'M18.85 10.39l1.06-1.06c.78-.78.78-2.05 0-2.83L18.5 5.09c-.78-.78-2.05-.78-2.83 0l-1.06 1.06 4.24 4.24zm-1.41 1.41L9.66 19.58c-.28.28-.66.44-1.06.44H5.5v-3.1c0-.4.16-.78.44-1.06l7.78-7.78 3.72 3.72zM3 20c0-1.1.9-2 2-2h2v2H3z',
    check_circle: 'M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z',
    refresh: 'M17.65 6.35C16.2 4.9 14.21 4 12 4c-4.42 0-7.99 3.58-7.99 8s3.57 8 7.99 8c3.73 0 6.84-2.55 7.73-6h-2.08c-.82 2.33-3.04 4-5.65 4-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z',
    lock: 'M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z',
    key: 'M12.65 10C11.83 7.67 9.61 6 7 6c-3.31 0-6 2.69-6 6s2.69 6 6 6c2.61 0 4.83-1.67 5.65-4H17v4h4v-4h2v-4H12.65zM7 14c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2z',
    timer: 'M15 1H9v2h6V1zm-4 13h2V8h-2v6zm8.03-6.61l1.42-1.42c-.43-.51-.9-.99-1.41-1.41l-1.42 1.42C16.07 4.74 14.12 4 12 4c-4.97 0-9 4.03-9 9s4.02 9 9 9 9-4.03 9-9c0-2.12-.74-4.07-1.97-5.61zM12 20c-3.87 0-7-3.13-7-7s3.13-7 7-7 7 3.13 7 7-3.13 7-7 7z',
    download: 'M5 20h14v-2H5v2zM19 9h-4V3H9v6H5l7 7 7-7z',
    close: 'M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z',
    undo: 'M12.5 8c-2.65 0-5.05.99-6.9 2.6L2 7v9h9l-3.62-3.62c1.39-1.16 3.16-1.88 5.12-1.88 3.54 0 6.55 2.31 7.6 5.5l2.37-.78C21.08 11.03 17.15 8 12.5 8z',
    delete: 'M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z',
    lightbulb: 'M9 21c0 .55.45 1 1 1h4c.55 0 1-.45 1-1v-1H9v1zm3-19C8.14 2 5 5.14 5 9c0 2.38 1.19 4.47 3 5.74V17c0 .55.45 1 1 1h6c.55 0 1-.45 1-1v-2.26c1.81-1.27 3-3.36 3-5.74 0-3.86-3.14-7-7-7z',
    mic: 'M12 14c1.66 0 2.99-1.34 2.99-3L15 5c0-1.66-1.34-3-3-3S9 3.34 9 5v6c0 1.66 1.34 3 3 3zm5.3-3c0 3-2.54 5.1-5.3 5.1S6.7 14 6.7 11H5c0 3.41 2.72 6.23 6 6.72V21h2v-3.28c3.28-.48 6-3.3 6-6.72h-1.7z',
    send: 'M2.01 21L23 12 2.01 3 2 10l15 2-15 2z',
    music_note: 'M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z',
    visibility: 'M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z',
    install_mobile: 'M17 18H7V6h7V1H7c-1.1 0-2 .9-2 2v18c0 1.1.9 2 2 2h10c1.1 0 2-.9 2-2v-5h-2v2zm1-11l-4 4-4-4h3V3h2v4h3z'
  };

  function mdIcon(name, size = 20, extraClass = '') {
    const svgNS = 'http://www.w3.org/2000/svg';
    const svg = document.createElementNS(svgNS, 'svg');
    svg.setAttribute('viewBox', '0 0 24 24');
    svg.setAttribute('width', String(size));
    svg.setAttribute('height', String(size));
    svg.setAttribute('aria-hidden', 'true');
    svg.setAttribute('class', extraClass ? `md-icon ${extraClass}` : 'md-icon');
    const path = document.createElementNS(svgNS, 'path');
    path.setAttribute('fill', 'currentColor');
    path.setAttribute('d', MD_ICON_PATHS[name] || MD_ICON_PATHS.star);
    svg.appendChild(path);
    return svg;
  }

  function formatBytes(bytes) {
    if (!bytes || bytes <= 0) return '0 KB';
    if (bytes < 1024 * 1024) return `${Math.max(1, Math.round(bytes / 1024))} KB`;
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
  }

  function pickText(plain, aerabText) {
    return state.progress.showAerab && aerabText ? aerabText : plain;
  }

  ns.state = state;
  ns.util = {
    toUrduDigits,
    formatUrduFraction,
    escapeHtml,
    el,
    mdIcon,
    MD_ICON_PATHS,
    visualNode,
    shapeSvg,
    pickText,
    totalStars,
    saveProgress,
    saveSettings,
    saveTimer,
    applyTheme,
    markUnique,
    addQuizStars,
    sanitizeApiKey,
    getApiKey,
    setApiKey,
    maskApiKey,
    hasParentPin,
    isValidPinFormat,
    setParentPin,
    clearParentPin,
    verifyParentPin,
    isTimeUp,
    formatDuration,
    idbGetClip,
    idbPutClip,
    idbGetStats,
    idbClearAll,
    formatBytes,
    todayKey
  };
})(window.Qaida);
