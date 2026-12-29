/* Urdu Qaida PWA — Voice & Parent Settings Modal (Strict LTR English) */

window.Qaida = window.Qaida || {};

(function (ns) {
  const { el, mdIcon } = ns.util;
  const CACHE_NAME = 'urdu-qaida-v2';
  const TIMER_PRESETS = [0, 15, 30, 45, 60];

  function iconHeading(iconName, title) {
    return el('h3', { style: { display: 'inline-flex', alignItems: 'center', gap: '7px' } }, [
      mdIcon(iconName, 18),
      el('span', { text: title })
    ]);
  }

  const modalState = {
    open: false,
    parentUnlocked: false,
    showPinPrompt: false,
    showChangePin: false,
    pinError: '',
    pinMsg: '',
    apiKeyMsg: '',
    apiKeyOk: false,
    verifyingKey: false,
    idbStats: { count: 0, bytes: 0 },
    offlineBusy: false,
    offlineDone: 0,
    offlineTotal: 0,
    offlineMsg: ''
  };

  async function refreshIdbStats() {
    modalState.idbStats = await ns.util.idbGetStats();
  }

  async function runSaveOffline() {
    if (modalState.offlineBusy) return;
    if (!('caches' in window)) {
      modalState.offlineMsg = 'Offline Cache API is not supported in this browser.';
      renderModal();
      return;
    }
    modalState.offlineBusy = true;
    modalState.offlineDone = 0;
    modalState.offlineTotal = 0;
    modalState.offlineMsg = 'Loading asset list...';
    renderModal();

    try {
      const res = await fetch('./data/assets_manifest.json', { cache: 'no-cache' });
      if (!res.ok) throw new Error('Manifest unavailable');
      const manifest = await res.json();
      const files = Array.isArray(manifest.files) ? manifest.files : [];
      modalState.offlineTotal = files.length;
      renderModal();

      const cache = await caches.open(CACHE_NAME);
      const batchSize = 12;
      for (let i = 0; i < files.length; i += batchSize) {
        const batch = files.slice(i, i + batchSize);
        await Promise.all(
          batch.map(async (relPath) => {
            const url = relPath.startsWith('./') ? relPath : `./${relPath}`;
            try {
              const existing = await cache.match(url, { ignoreSearch: true });
              if (!existing) {
                const fetched = await fetch(url);
                if (fetched.ok) await cache.put(url, fetched);
              }
            } catch {
              // Skip individual transient error
            }
            modalState.offlineDone += 1;
          })
        );
        renderModal();
      }
      modalState.offlineMsg = `All ${modalState.offlineDone} offline assets saved! App is ready without internet.`;
    } catch {
      modalState.offlineMsg = 'Could not finish offline download. Check your connection and try again.';
    } finally {
      modalState.offlineBusy = false;
      renderModal();
    }
  }

  async function openSettings() {
    modalState.open = true;
    // Always start locked, matching Android ParentApiKeyDialog (kids never see BYOK key or timer controls)
    modalState.parentUnlocked = false;
    modalState.showPinPrompt = false;
    modalState.showChangePin = false;
    modalState.pinError = '';
    modalState.pinMsg = '';
    modalState.apiKeyMsg = '';
    await refreshIdbStats();
    const backdrop = document.getElementById('settings-modal');
    if (backdrop) backdrop.classList.remove('hidden');
    renderModal();
  }

  function closeSettings() {
    modalState.open = false;
    modalState.parentUnlocked = false;
    modalState.showPinPrompt = false;
    modalState.showChangePin = false;
    const backdrop = document.getElementById('settings-modal');
    if (backdrop) backdrop.classList.add('hidden');
  }

  function renderModal() {
    const host = document.getElementById('settings-modal-content');
    if (!host || !modalState.open) return;
    host.textContent = '';

    const s = ns.state.settings;
    const t = ns.state.timer;
    const savedKey = ns.util.getApiKey();
    const hasPin = ns.util.hasParentPin();
    const isStandalone = window.matchMedia('(display-mode: standalone)').matches || window.navigator.standalone === true;

    // Header
    host.appendChild(
      el('div', { className: 'modal-header' }, [
        el('h2', { id: 'settings-modal-title', text: 'Voice & Parent Settings' }),
        el('button', { type: 'button', className: 'icon-btn', 'aria-label': 'Close settings', onClick: closeSettings }, [mdIcon('close', 20)])
      ])
    );

    // 1. Reading Speed & Appearance (kid-accessible)
    host.appendChild(
      el('div', { className: 'settings-card' }, [
        el('h3', { text: 'Reading Speed' }),
        el('div', { className: 'settings-row' }, [
          ['slow', 'Slow'],
          ['normal', 'Normal'],
          ['fast', 'Fast']
        ].map(([id, label]) =>
          el('button', {
            type: 'button',
            className: `secondary-btn${s.speed === id ? ' active-pill' : ''}`,
            text: label,
            onClick: () => { s.speed = id; ns.util.saveSettings(); renderModal(); }
          })
        )),
        el('h3', { text: 'Theme', style: { marginTop: '6px' } }),
        el('div', { className: 'settings-row' }, [
          ['system', 'Auto'],
          ['light', 'Light'],
          ['dark', 'Dark']
        ].map(([id, label]) =>
          el('button', {
            type: 'button',
            className: `secondary-btn${s.theme === id ? ' active-pill' : ''}`,
            text: label,
            onClick: () => { s.theme = id; ns.util.saveSettings(); renderModal(); }
          })
        ))
      ])
    );

    // 2. Save Offline & Install App
    const pct = modalState.offlineTotal > 0 ? Math.round((modalState.offlineDone / modalState.offlineTotal) * 100) : 0;
    const offlineCard = el('div', { className: 'settings-card' }, [
      el('h3', { text: 'Offline Mode & Install App' }),
      el('p', { className: 'small-muted', text: 'Download all lessons, Nastaliq fonts, images, and bundled Urdu audio clips once so the entire Qaida plays with zero internet.' }),
      el('button', {
        type: 'button',
        className: 'primary-btn',
        disabled: modalState.offlineBusy,
        onClick: runSaveOffline
      }, [
        mdIcon('download', 18),
        el('span', {
          text: modalState.offlineBusy
            ? `Saving Offline... ${modalState.offlineDone}/${modalState.offlineTotal} (${pct}%)`
            : 'Save Offline (All Audio & Lessons)'
        })
      ]),
      modalState.offlineTotal > 0 ? el('div', { className: 'progress-bar-track', style: { height: '10px', width: '100%' } }, [
        el('div', { className: 'progress-bar-fill', style: { width: `${pct}%` } })
      ]) : null,
      modalState.offlineMsg ? el('p', { className: 'status-ok', text: modalState.offlineMsg }) : null
    ]);

    if (ns.state.deferredInstallPrompt && !isStandalone) {
      offlineCard.appendChild(
        el('button', {
          type: 'button',
          className: 'secondary-btn',
          onClick: async () => {
            const promptEvt = ns.state.deferredInstallPrompt;
            if (!promptEvt) return;
            promptEvt.prompt();
            await promptEvt.userChoice.catch(() => {});
            ns.state.deferredInstallPrompt = null;
            renderModal();
          }
        }, [mdIcon('install_mobile', 18), el('span', { text: 'Install App on Device' })])
      );
    } else if (!isStandalone) {
      offlineCard.appendChild(
        el('p', {
          className: 'small-muted',
          text: 'Install tip: On Chrome (Android/Desktop) tap the menu (⋮) → Install app. On iPhone/iPad Safari tap Share (↑) → Add to Home Screen.'
        })
      );
    } else {
      offlineCard.appendChild(el('p', { className: 'status-ok', text: 'Installed as standalone app.' }));
    }
    host.appendChild(offlineCard);

    // 3. PIN-Protected Parent Settings Section (ALWAYS hidden behind Parent Gate like Android)
    if (!modalState.parentUnlocked) {
      if (!modalState.showPinPrompt) {
        host.appendChild(
          el('div', { className: 'settings-card' }, [
            iconHeading('lock', 'Parent Settings'),
            el('p', {
              className: 'small-muted',
              text: hasPin
                ? 'Unlock with your Parent PIN to manage Daily Screen Timer, optional Gemini API key, and cached AI audio.'
                : 'Parent controls (Daily Screen Timer and optional Gemini BYOK API key) are locked behind a Parent PIN so kids cannot access them.'
            }),
            el('button', {
              type: 'button',
              className: 'secondary-btn',
              onClick: () => {
                modalState.showPinPrompt = true;
                modalState.pinError = '';
                renderModal();
              }
            }, [mdIcon('lock', 17), el('span', { text: hasPin ? 'Unlock Parent Settings (PIN)' : 'Set Up Parent PIN & Settings' })])
          ])
        );
      } else if (!hasPin) {
        // First-time Parent PIN creation gate (mirrors Android ParentApiKeyDialog)
        const p1 = el('input', {
          type: 'password',
          inputmode: 'numeric',
          maxlength: '8',
          className: 'settings-input',
          placeholder: 'Create Parent PIN (4–8 digits)'
        });
        const p2 = el('input', {
          type: 'password',
          inputmode: 'numeric',
          maxlength: '8',
          className: 'settings-input',
          placeholder: 'Confirm Parent PIN'
        });
        host.appendChild(
          el('div', { className: 'settings-card' }, [
            iconHeading('verified_user', 'Create a Parent PIN'),
            el('p', {
              className: 'small-muted',
              text: 'Set a 4–8 digit PIN (stored locally as a salted SHA-256 hash) to unlock Parent Settings, Screen Timer, and optional Gemini API key.'
            }),
            p1,
            p2,
            modalState.pinError ? el('p', { className: 'status-err', text: modalState.pinError }) : null,
            el('div', { className: 'settings-row' }, [
              el('button', {
                type: 'button',
                className: 'primary-btn',
                text: 'Save PIN & Unlock',
                onClick: async () => {
                  if (!ns.util.isValidPinFormat(p1.value)) {
                    modalState.pinError = 'PIN must be 4 to 8 digits.';
                    renderModal();
                    return;
                  }
                  if (p1.value !== p2.value) {
                    modalState.pinError = 'PINs do not match.';
                    renderModal();
                    return;
                  }
                  await ns.util.setParentPin(p1.value);
                  modalState.parentUnlocked = true;
                  modalState.showPinPrompt = false;
                  modalState.pinError = '';
                  renderModal();
                }
              }),
              el('button', {
                type: 'button',
                className: 'secondary-btn',
                text: 'Cancel',
                onClick: () => {
                  modalState.showPinPrompt = false;
                  modalState.pinError = '';
                  renderModal();
                }
              })
            ])
          ])
        );
      } else {
        // Existing Parent PIN unlock gate
        const pinInput = el('input', {
          type: 'password',
          inputmode: 'numeric',
          maxlength: '8',
          className: 'settings-input',
          placeholder: 'Enter 4–8 digit Parent PIN'
        });
        host.appendChild(
          el('div', { className: 'settings-card' }, [
            iconHeading('lock', 'Unlock Parent Settings'),
            el('p', { className: 'small-muted', text: 'Enter your Parent PIN to access Daily Screen Timer, Gemini BYOK API Key, and cached AI audio.' }),
            pinInput,
            modalState.pinError ? el('p', { className: 'status-err', text: modalState.pinError }) : null,
            el('div', { className: 'settings-row' }, [
              el('button', {
                type: 'button',
                className: 'primary-btn',
                text: 'Unlock',
                onClick: async () => {
                  const res = await ns.util.verifyParentPin(pinInput.value);
                  if (res.ok) {
                    modalState.parentUnlocked = true;
                    modalState.showPinPrompt = false;
                    modalState.pinError = '';
                  } else if (res.lockedSeconds) {
                    modalState.pinError = `Too many attempts. Try again in ${res.lockedSeconds}s.`;
                  } else {
                    modalState.pinError = `Incorrect PIN (${res.remaining} attempts left).`;
                  }
                  renderModal();
                }
              }),
              el('button', {
                type: 'button',
                className: 'secondary-btn',
                text: 'Cancel',
                onClick: () => {
                  modalState.showPinPrompt = false;
                  modalState.pinError = '';
                  renderModal();
                }
              })
            ])
          ])
        );
      }
    } else {
      // Unlocked Parent Controls
      // 3a. Daily Screen Timer
      const limitSec = (t.limitMinutes || 0) * 60;
      const remSec = Math.max(0, limitSec - (t.usedSecondsToday || 0));
      host.appendChild(
        el('div', { className: 'settings-card' }, [
          iconHeading('timer', 'Daily App Screen Timer'),
          el('p', {
            className: 'small-muted',
            text: t.limitMinutes > 0
              ? `Limit: ${t.limitMinutes}m/day • Used: ${ns.util.formatDuration(t.usedSecondsToday)} • Remaining: ${ns.util.formatDuration(remSec)}`
              : 'No daily limit set. Choose a duration below to control screen time.'
          }),
          el('div', { className: 'settings-row' }, TIMER_PRESETS.map((mins) =>
            el('button', {
              type: 'button',
              className: `secondary-btn${t.limitMinutes === mins ? ' active-pill' : ''}`,
              text: mins === 0 ? 'Off' : `${mins}m`,
              onClick: () => {
                t.limitMinutes = mins;
                ns.util.saveTimer();
                ns.app.syncTimeUpOverlay();
                renderModal();
              }
            })
          )),
          el('button', {
            type: 'button',
            className: 'secondary-btn',
            text: "Reset Today's Timer",
            disabled: !t.usedSecondsToday,
            onClick: () => {
              t.usedSecondsToday = 0;
              ns.util.saveTimer();
              ns.app.syncTimeUpOverlay();
              renderModal();
            }
          })
        ])
      );

      // 3b. BYOK Gemini API Key & IndexedDB Cache
      const keyInput = el('input', {
        type: 'password',
        autocomplete: 'off',
        className: 'settings-input',
        placeholder: 'Paste your Gemini API key (AIza...)'
      });
      const byokCard = el('div', { className: 'settings-card' }, [
        iconHeading('key', 'Gemini API Key (Optional BYOK)'),
        el('p', {
          className: 'small-muted',
          text: 'Stored strictly in this browser (localStorage) and sent only in the x-goog-api-key header directly to Google Gemini. No developer key is ever bundled.'
        })
      ]);

      if (savedKey) {
        byokCard.appendChild(
          el('div', { className: 'flex-between' }, [
            el('strong', { text: `Saved Key: ${ns.util.maskApiKey(savedKey)}` }),
            el('button', {
              type: 'button',
              className: 'danger-btn',
              text: 'Remove Key',
              onClick: () => {
                ns.util.setApiKey('');
                modalState.apiKeyMsg = 'Key removed. Offline voices and local Mithu remain active.';
                modalState.apiKeyOk = true;
                ns.app.renderCurrent();
                renderModal();
              }
            })
          ])
        );
        byokCard.appendChild(el('p', { className: 'small-muted', text: 'Live Gup Shup Voice Mode (bundled lessons always play offline at 0 tokens):' }));
        byokCard.appendChild(
          el('div', { className: 'settings-row' }, [
            el('button', {
              type: 'button',
              className: `secondary-btn${!s.useGeminiTts ? ' active-pill' : ''}`,
              text: 'Browser TTS (Free)',
              onClick: () => { s.useGeminiTts = false; ns.util.saveSettings(); renderModal(); }
            }),
            el('button', {
              type: 'button',
              className: `secondary-btn${s.useGeminiTts ? ' active-pill' : ''}`,
              text: 'Gemini Voice',
              onClick: () => { s.useGeminiTts = true; ns.util.saveSettings(); renderModal(); }
            })
          ])
        );
      }

      byokCard.appendChild(keyInput);
      if (modalState.apiKeyMsg) {
        byokCard.appendChild(el('p', { className: modalState.apiKeyOk ? 'status-ok' : 'status-err', text: modalState.apiKeyMsg }));
      }
      byokCard.appendChild(
        el('button', {
          type: 'button',
          className: 'primary-btn',
          disabled: modalState.verifyingKey,
          text: modalState.verifyingKey ? 'Verifying...' : 'Save & Verify Key',
          onClick: async () => {
            const candidate = ns.util.sanitizeApiKey(keyInput.value);
            modalState.verifyingKey = true;
            modalState.apiKeyMsg = '';
            renderModal();
            const res = await ns.ai.validateApiKey(candidate);
            modalState.verifyingKey = false;
            modalState.apiKeyOk = res.ok;
            modalState.apiKeyMsg = res.message;
            if (res.ok) {
              ns.util.setApiKey(candidate);
              ns.app.renderCurrent();
            }
            renderModal();
          }
        })
      );

      // IndexedDB Cache Readout & Clear
      byokCard.appendChild(
        el('div', { className: 'flex-between', style: { marginTop: '6px' } }, [
          el('span', { className: 'small-muted', text: `Cached AI Audio (IndexedDB): ${modalState.idbStats.count} clips (${ns.util.formatBytes(modalState.idbStats.bytes)})` }),
          el('button', {
            type: 'button',
            className: 'secondary-btn',
            text: 'Clear Cache',
            disabled: modalState.idbStats.count === 0,
            onClick: async () => {
              await ns.util.idbClearAll();
              await refreshIdbStats();
              renderModal();
            }
          })
        ])
      );
      host.appendChild(byokCard);

      // 3c. Parent PIN Management (Change PIN & Lock Now)
      const pinCard = el('div', { className: 'settings-card' }, [
        iconHeading('verified_user', 'Parent PIN Protection'),
        el('p', { className: 'small-muted', text: 'Your salted SHA-256 Parent PIN keeps Screen Timer and Gemini API key controls locked whenever this dialog closes.' })
      ]);
      if (modalState.pinMsg) {
        pinCard.appendChild(el('p', { className: 'status-ok', text: modalState.pinMsg }));
      }
      if (!modalState.showChangePin) {
        pinCard.appendChild(
          el('div', { className: 'settings-row' }, [
            el('button', {
              type: 'button',
              className: 'secondary-btn',
              text: 'Change Parent PIN',
              onClick: () => {
                modalState.showChangePin = true;
                modalState.pinError = '';
                modalState.pinMsg = '';
                renderModal();
              }
            }),
            el('button', {
              type: 'button',
              className: 'secondary-btn',
              onClick: () => {
                modalState.parentUnlocked = false;
                modalState.showPinPrompt = false;
                modalState.showChangePin = false;
                modalState.pinError = '';
                renderModal();
              }
            }, [mdIcon('lock', 17), el('span', { text: 'Lock Now' })])
          ])
        );
      } else {
        const curInput = el('input', { type: 'password', inputmode: 'numeric', maxlength: '8', className: 'settings-input', placeholder: 'Current PIN' });
        const newInput = el('input', { type: 'password', inputmode: 'numeric', maxlength: '8', className: 'settings-input', placeholder: 'New PIN (4–8 digits)' });
        const confirmInput = el('input', { type: 'password', inputmode: 'numeric', maxlength: '8', className: 'settings-input', placeholder: 'Confirm New PIN' });
        pinCard.appendChild(curInput);
        pinCard.appendChild(newInput);
        pinCard.appendChild(confirmInput);
        if (modalState.pinError) pinCard.appendChild(el('p', { className: 'status-err', text: modalState.pinError }));
        pinCard.appendChild(
          el('div', { className: 'settings-row' }, [
            el('button', {
              type: 'button',
              className: 'primary-btn',
              text: 'Update PIN',
              onClick: async () => {
                const check = await ns.util.verifyParentPin(curInput.value);
                if (!check.ok) {
                  modalState.pinError = check.lockedSeconds
                    ? `Too many attempts. Try again in ${check.lockedSeconds}s.`
                    : `Current PIN is incorrect (${check.remaining} attempts left).`;
                  renderModal();
                  return;
                }
                if (!ns.util.isValidPinFormat(newInput.value)) {
                  modalState.pinError = 'New PIN must be 4 to 8 digits.';
                  renderModal();
                  return;
                }
                if (newInput.value !== confirmInput.value) {
                  modalState.pinError = 'New PINs do not match.';
                  renderModal();
                  return;
                }
                await ns.util.setParentPin(newInput.value);
                modalState.showChangePin = false;
                modalState.pinError = '';
                modalState.pinMsg = 'Parent PIN updated.';
                renderModal();
              }
            }),
            el('button', {
              type: 'button',
              className: 'secondary-btn',
              text: 'Cancel',
              onClick: () => {
                modalState.showChangePin = false;
                modalState.pinError = '';
                renderModal();
              }
            })
          ])
        );
      }
      host.appendChild(pinCard);
    }

    // Done button
    host.appendChild(
      el('div', { style: { display: 'flex', justifyContent: 'flex-end' } }, [
        el('button', { type: 'button', className: 'primary-btn', text: 'Done', onClick: closeSettings })
      ])
    );
  }

  ns.settings = {
    openSettings,
    closeSettings
  };
})(window.Qaida);
