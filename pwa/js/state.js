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
