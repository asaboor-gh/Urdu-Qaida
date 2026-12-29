/* Urdu Qaida PWA — Calligraphy Tracing Slate (لکھائی کی تختی) */

window.Qaida = window.Qaida || {};

(function (ns) {
  const { el, mdIcon } = ns.util;
  const SWATCHES = ['#0F766E', '#1E293B', '#E11D48', '#D97706', '#1E88E5', '#8E24AA'];
  const SHAPE_MODES = [
    { id: 'FULL', label: 'پورا' },
    { id: 'INITIAL', label: 'شروع' },
    { id: 'MEDIAL', label: 'درمیان' },
    { id: 'FINAL', label: 'آخر' }
  ];

  let strokes = [];
  let activeColor = SWATCHES[0];

  function glyphForMode(letter, mode) {
    if (mode === 'INITIAL') return letter.initialShape;
    if (mode === 'MEDIAL') return letter.medialShape;
    if (mode === 'FINAL') return letter.finalShape;
    return letter.char;
  }

  function renderTracing(container, rerender) {
    const letters = ns.state.data.letters;
    const idx = Math.max(0, Math.min(letters.length - 1, ns.state.tracingLetterIndex));
    const letter = letters[idx];
    const isTraced = ns.state.progress.tracedLetters.includes(letter.id);
    const guideGlyph = glyphForMode(letter, ns.state.tracingShapeMode);

    const wrap = el('div', { className: 'section-stack' });

    // Top controls: prev / letter info / next
    const header = el('div', { className: 'card flex-between' }, [
      el('button', {
        type: 'button',
        className: 'secondary-btn urdu',
        text: 'پچھلا',
        disabled: idx <= 0,
        onClick: () => {
          ns.state.tracingLetterIndex = Math.max(0, idx - 1);
          strokes = [];
          const next = letters[ns.state.tracingLetterIndex];
          ns.audio.speak({ audioHash: next.defaultAudioHash, text: next.nameUrdu, noteIndex: 1 });
          rerender();
        }
      }),
      el('div', { style: { textAlign: 'center' } }, [
        el('div', { className: 'urdu', text: `${letter.char} — ${letter.nameUrdu}`, style: { fontSize: '1.35rem', fontWeight: '700', color: letter.color } }),
        el('div', { className: 'urdu text-muted', text: ns.util.pickText(letter.strokeTipUrdu, letter.strokeTipAerab), style: { fontSize: '0.88rem' } })
      ]),
      el('button', {
        type: 'button',
        className: 'secondary-btn urdu',
        text: 'اگلا',
        disabled: idx >= letters.length - 1,
        onClick: () => {
          ns.state.tracingLetterIndex = Math.min(letters.length - 1, idx + 1);
          strokes = [];
          const next = letters[ns.state.tracingLetterIndex];
          ns.audio.speak({ audioHash: next.defaultAudioHash, text: next.nameUrdu, noteIndex: 2 });
          rerender();
        }
      })
    ]);
    wrap.appendChild(header);

    // Shape mode pills & pen toggle
    const modeRow = el('div', { className: 'chip-row' }, [
      ...SHAPE_MODES.map((m) =>
        el('button', {
          type: 'button',
          className: `pill-chip urdu${ns.state.tracingShapeMode === m.id ? ' active' : ''}`,
          text: m.label,
          onClick: () => {
            ns.state.tracingShapeMode = m.id;
            strokes = [];
            ns.audio.playMarimba(2);
            rerender();
          }
        })
      ),
      el('button', {
        type: 'button',
        className: `pill-chip urdu${ns.state.tracingSlantedQalam ? ' active' : ''}`,
        onClick: () => {
          ns.state.tracingSlantedQalam = !ns.state.tracingSlantedQalam;
          ns.audio.playMarimba(4);
          rerender();
        }
      }, [mdIcon('draw', 16), el('span', { text: ns.state.tracingSlantedQalam ? 'خطاطی قلم' : 'سادہ قلم' })]),
      el('button', {
        type: 'button',
        className: `pill-chip urdu${ns.state.tracingShowGuide ? ' active' : ''}`,
        onClick: () => {
          ns.state.tracingShowGuide = !ns.state.tracingShowGuide;
          rerender();
        }
      }, [mdIcon('visibility', 16), el('span', { text: 'مدد' })])
    ]);
    wrap.appendChild(modeRow);

    // Canvas
    const canvasWrap = el('div', { className: 'tracing-canvas-wrap' });
    const canvas = el('canvas', { className: 'tracing-canvas', 'aria-label': `لکھائی کی تختی: ${letter.nameUrdu}` });
    canvasWrap.appendChild(canvas);
    wrap.appendChild(canvasWrap);

    // Color swatches + actions
    const tools = el('div', { className: 'card flex-between' }, [
      el('div', { className: 'swatch-row' }, SWATCHES.map((hex) =>
        el('button', {
          type: 'button',
          className: `swatch-btn${activeColor === hex ? ' active' : ''}`,
          style: { backgroundColor: hex },
          'aria-label': `Color ${hex}`,
          onClick: () => {
            activeColor = hex;
            rerender();
          }
        })
      )),
      el('div', { className: 'flex-row' }, [
        el('button', {
          type: 'button',
          className: 'secondary-btn urdu',
          onClick: () => ns.audio.speak({ audioHash: letter.defaultAudioHash, text: letter.nameUrdu, noteIndex: 3 })
        }, [mdIcon('volume_up', 18), el('span', { text: 'سنیں' })]),
        el('button', {
          type: 'button',
          className: 'secondary-btn urdu',
          onClick: () => {
            strokes.pop();
            redrawCanvas();
          }
        }, [mdIcon('undo', 18), el('span', { text: 'واپس' })]),
        el('button', {
          type: 'button',
          className: 'secondary-btn urdu',
          onClick: () => {
            strokes = [];
            redrawCanvas();
          }
        }, [mdIcon('delete', 18), el('span', { text: 'صاف' })]),
        el('button', {
          type: 'button',
          className: 'primary-btn urdu',
          onClick: () => {
            ns.util.markUnique('tracedLetters', letter.id);
            ns.util.markUnique('learnedLetters', letter.id);
            ns.audio.speakShabash(letter.nameAudioHash, '🌟 شاباش! بہت خوب لکھا!');
            ns.app.updateChrome();
            rerender();
          }
        }, [mdIcon(isTraced ? 'check_circle' : 'star', 18), el('span', { text: isTraced ? 'ستارہ مل گیا!' : 'میں نے لکھ لیا!' })])
      ])
    ]);
    wrap.appendChild(tools);

    // Quick letter jump strip
    const jumpRow = el('div', { className: 'chip-row' }, letters.map((l, i) =>
      el('button', {
        type: 'button',
        className: `pill-chip urdu${i === idx ? ' active' : ''}`,
        text: l.char,
        onClick: () => {
          ns.state.tracingLetterIndex = i;
          strokes = [];
          ns.audio.speak({ audioHash: l.defaultAudioHash, text: l.nameUrdu, noteIndex: i });
          rerender();
        }
      })
    ));
    wrap.appendChild(jumpRow);

    container.appendChild(wrap);

    // Canvas drawing logic
    let ctx = null;
    let isDrawing = false;
    let currentStroke = null;

    function resizeAndRedraw() {
      const rect = canvasWrap.getBoundingClientRect();
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      canvas.width = Math.max(1, Math.floor(rect.width * dpr));
      canvas.height = Math.max(1, Math.floor(rect.height * dpr));
      ctx = canvas.getContext('2d');
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      redrawCanvas();
    }

    function drawQalamSegment(p1, p2, color, slanted) {
      if (!ctx) return;
      if (!slanted) {
        ctx.strokeStyle = color;
        ctx.lineWidth = 11;
        ctx.lineCap = 'round';
        ctx.lineJoin = 'round';
        ctx.beginPath();
        ctx.moveTo(p1.x, p1.y);
        ctx.lineTo(p2.x, p2.y);
        ctx.stroke();
        return;
      }
      // Traditional 38-degree Urdu calligraphy nib ribbon
      const angle = (38 * Math.PI) / 180;
      const half = 9;
      const dx = Math.cos(angle) * half;
      const dy = -Math.sin(angle) * half;
      ctx.fillStyle = color;
      ctx.beginPath();
      ctx.moveTo(p1.x - dx, p1.y - dy);
      ctx.lineTo(p1.x + dx, p1.y + dy);
      ctx.lineTo(p2.x + dx, p2.y + dy);
      ctx.lineTo(p2.x - dx, p2.y - dy);
      ctx.closePath();
      ctx.fill();
    }

    function redrawCanvas() {
      if (!ctx) return;
      const w = canvasWrap.clientWidth;
      const h = canvasWrap.clientHeight;
      ctx.clearRect(0, 0, w, h);

      // Subtle ruled writing lines
      ctx.strokeStyle = 'rgba(15, 118, 110, 0.16)';
      ctx.lineWidth = 1;
      ctx.setLineDash([6, 6]);
      [0.32, 0.68].forEach((ratio) => {
        ctx.beginPath();
        ctx.moveTo(16, h * ratio);
        ctx.lineTo(w - 16, h * ratio);
        ctx.stroke();
      });
      ctx.setLineDash([]);

      // Faint Nastaleeq guide glyph
      if (ns.state.tracingShowGuide) {
        const fontSize = Math.min(w * 0.48, h * 0.54, 180);
        ctx.save();
        ctx.fillStyle = 'rgba(15, 118, 110, 0.14)';
        ctx.font = `700 ${fontSize}px 'MehrNastaliq', serif`;
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.fillText(guideGlyph, w / 2, h / 2);
        ctx.restore();
      }

      // Draw all saved strokes
      for (const s of strokes) {
        if (s.points.length === 1) {
          const p = s.points[0];
          drawQalamSegment(p, { x: p.x + 0.5, y: p.y + 0.5 }, s.color, s.slanted);
        } else {
          for (let i = 1; i < s.points.length; i++) {
            drawQalamSegment(s.points[i - 1], s.points[i], s.color, s.slanted);
          }
        }
      }
    }

    function getPoint(e) {
      const rect = canvas.getBoundingClientRect();
      return { x: e.clientX - rect.left, y: e.clientY - rect.top };
    }

    canvas.addEventListener('pointerdown', (e) => {
      e.preventDefault();
      canvas.setPointerCapture(e.pointerId);
      isDrawing = true;
      const pt = getPoint(e);
      currentStroke = { color: activeColor, slanted: ns.state.tracingSlantedQalam, points: [pt] };
      strokes.push(currentStroke);
      redrawCanvas();
    });

    canvas.addEventListener('pointermove', (e) => {
      if (!isDrawing || !currentStroke) return;
      e.preventDefault();
      const pt = getPoint(e);
      const prev = currentStroke.points[currentStroke.points.length - 1];
      if (Math.hypot(pt.x - prev.x, pt.y - prev.y) < 1.5) return;
      currentStroke.points.push(pt);
      drawQalamSegment(prev, pt, currentStroke.color, currentStroke.slanted);
    });

    const endStroke = () => {
      if (!isDrawing) return;
      isDrawing = false;
      currentStroke = null;
      ns.audio.playMarimba(strokes.length);
    };
    canvas.addEventListener('pointerup', endStroke);
    canvas.addEventListener('pointercancel', endStroke);

    requestAnimationFrame(resizeAndRedraw);
  }

  ns.tracing = {
    renderTracing,
    resetStrokes: () => { strokes = []; }
  };
})(window.Qaida);
