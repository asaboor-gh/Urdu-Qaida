/* Urdu Qaida PWA — App Bootstrap, Router, Top Bar Chrome, Timer & Service Worker */

window.Qaida = window.Qaida || {};

(function (ns) {
  function titleForState() {
    const r = ns.state.route;
    if (r === 'tracing') return 'لکھائی کی تختی';
    if (r === 'letters') return ns.state.lettersTab === 1 ? 'آوازیں اور حرکات' : 'حروفِ تہجی';
    if (r === 'reading') {
      if (ns.state.readingTab === 1) return 'آسان جملے';
      if (ns.state.readingTab === 2) return 'چھوٹی کہانیاں';
      return 'جوڑ توڑ';
    }
    if (r === 'library') return 'بنیادی خزانہ';
    if (r === 'practice') return ns.state.practiceTab === 1 ? 'گپ شپ' : 'کھیل اور مشق';
    return 'میرا اُردو قاعدہ';
  }

  function updateChrome() {
    const shell = document.getElementById('app-shell');
    const titleEl = document.getElementById('top-bar-title');
    const starEl = document.getElementById('top-star-count');
    const aerabBtn = document.getElementById('btn-aerab-toggle');
    const soundBtn = document.getElementById('btn-sound-toggle');
    const soundSvg = document.getElementById('sound-icon-svg');
    const statusCircle = document.getElementById('status-circle');
    const statusSvg = document.getElementById('status-icon-svg');
    const backBtn = document.getElementById('btn-back-tracing');

    if (shell) shell.classList.toggle('tracing-mode', ns.state.route === 'tracing');
    if (titleEl) titleEl.textContent = titleForState();
    if (starEl) starEl.textContent = ns.util.toUrduDigits(ns.util.totalStars());
    if (aerabBtn) aerabBtn.setAttribute('aria-pressed', String(Boolean(ns.state.progress.showAerab)));
    if (soundBtn) soundBtn.setAttribute('aria-pressed', String(Boolean(ns.state.progress.soundEnabled)));
    if (soundSvg) {
      const pathEl = soundSvg.querySelector('path');
      if (pathEl) {
        pathEl.setAttribute('d', ns.state.progress.soundEnabled ? ns.util.MD_ICON_PATHS.volume_up : ns.util.MD_ICON_PATHS.volume_off);
      }
    }
    const hasKey = Boolean(ns.util.getApiKey());
    if (statusCircle) {
      statusCircle.classList.toggle('status-cloud', hasKey);
      statusCircle.classList.toggle('status-offline', !hasKey);
    }
    if (statusSvg) {
      const pathEl = statusSvg.querySelector('path');
      if (pathEl) {
        pathEl.setAttribute('d', hasKey ? ns.util.MD_ICON_PATHS.cloud : ns.util.MD_ICON_PATHS.verified_user);
      }
    }
    if (backBtn) backBtn.classList.toggle('hidden', ns.state.route !== 'tracing');

    document.querySelectorAll('.nav-item[data-route]').forEach((btn) => {
      btn.classList.toggle('active', btn.dataset.route === ns.state.route);
    });
  }

  function renderCurrent() {
    const main = document.getElementById('app-main');
    if (!main || !ns.state.data) return;
    main.textContent = '';
    updateChrome();

    const rerender = () => renderCurrent();
    switch (ns.state.route) {
      case 'letters':
        ns.screens.renderLettersHub(main, rerender);
        break;
      case 'reading':
        ns.screens.renderReadingHub(main, rerender);
        break;
      case 'library':
        ns.screens.renderLibrary(main, rerender);
        break;
      case 'practice':
        ns.games.renderPracticeHub(main, rerender);
        break;
      case 'tracing':
        ns.tracing.renderTracing(main, rerender);
        break;
      case 'home':
      default:
        ns.screens.renderHome(main, rerender);
        break;
    }
  }

  function navigate(route) {
    if (route !== ns.state.route) {
      ns.audio.stopAll();
      ns.state.storyPlayingId = null;
      ns.state.route = route;
      window.scrollTo({ top: 0, behavior: 'instant' });
    }
    renderCurrent();
  }

  function syncTimeUpOverlay() {
    const overlay = document.getElementById('timeup-overlay');
    if (!overlay) return;
    const expired = ns.util.isTimeUp();
    overlay.classList.toggle('hidden', !expired);
    if (expired) {
      ns.audio.stopAll();
    }
  }

  function startForegroundTimer() {
    setInterval(() => {
      if (document.visibilityState !== 'visible') return;
      if (ns.state.timer.dayKey !== ns.util.todayKey()) {
        ns.state.timer.dayKey = ns.util.todayKey();
        ns.state.timer.usedSecondsToday = 0;
      }
      if (ns.state.timer.limitMinutes > 0 && !ns.util.isTimeUp()) {
        ns.state.timer.usedSecondsToday += 1;
        ns.util.saveTimer();
        if (ns.util.isTimeUp()) {
          syncTimeUpOverlay();
        }
      }
    }, 1000);
  }

  async function bootstrap() {
    ns.util.applyTheme();

    // Capture install prompt
    window.addEventListener('beforeinstallprompt', (e) => {
      e.preventDefault();
      ns.state.deferredInstallPrompt = e;
    });

    // Register offline Service Worker
    if ('serviceWorker' in navigator) {
      navigator.serviceWorker.register('./sw.js?v=2').catch(() => {});
    }

    // Wire top bar & navigation controls
    document.querySelectorAll('.nav-item[data-route]').forEach((btn) => {
      btn.addEventListener('click', () => navigate(btn.dataset.route));
    });
    document.getElementById('btn-back-tracing')?.addEventListener('click', () => navigate('home'));
    document.getElementById('btn-aerab-toggle')?.addEventListener('click', () => {
      ns.state.progress.showAerab = !ns.state.progress.showAerab;
      ns.util.saveProgress();
      ns.audio.playMarimba(ns.state.progress.showAerab ? 5 : 2);
      renderCurrent();
    });
    document.getElementById('btn-sound-toggle')?.addEventListener('click', () => {
      ns.state.progress.soundEnabled = !ns.state.progress.soundEnabled;
      ns.util.saveProgress();
      if (!ns.state.progress.soundEnabled) ns.audio.stopAll();
      else ns.audio.playMarimba(4);
      updateChrome();
    });
    document.getElementById('btn-open-settings')?.addEventListener('click', () => ns.settings.openSettings());
    document.getElementById('btn-timeup-parent')?.addEventListener('click', () => ns.settings.openSettings());
    document.getElementById('settings-modal')?.addEventListener('click', (e) => {
      if (e.target && e.target.id === 'settings-modal') ns.settings.closeSettings();
    });
    document.addEventListener('keydown', (e) => {
      if (e.key === 'Escape') ns.settings.closeSettings();
    });

    // Load single-source-of-truth app data exported from Kotlin
    try {
      const res = await fetch('./data/app_data.json');
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      ns.state.data = await res.json();
      document.title = ns.state.data.meta?.appName || 'اُردو قاعدہ';
      const totalWords = ns.state.data.letters.reduce((acc, l) => acc + l.words.length, 0);
      ns.state.homeWordIndex = Math.floor(Math.random() * Math.max(1, totalWords));
      ns.state.homeSentenceIndex = Math.floor(Math.random() * Math.max(1, ns.state.data.sentences.length));
      renderCurrent();
      syncTimeUpOverlay();
      startForegroundTimer();
    } catch {
      const main = document.getElementById('app-main');
      if (main) {
        main.textContent = '';
        main.appendChild(
          ns.util.el('div', { className: 'card card-amber urdu', text: 'ڈیٹا لوڈ نہیں ہو سکا۔ براہِ کرم صفحہ دوبارہ لوڈ کریں۔' })
        );
      }
    }
  }

  ns.app = {
    navigate,
    renderCurrent,
    updateChrome,
    syncTimeUpOverlay
  };

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', bootstrap);
  } else {
    bootstrap();
  }
})(window.Qaida);
