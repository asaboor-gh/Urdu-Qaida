/* Urdu Qaida PWA — Home, Letters & Sounds, Reading Hub, and Basics Library Screens */

window.Qaida = window.Qaida || {};

(function (ns) {
  const { el, mdIcon, visualNode, shapeSvg, pickText, toUrduDigits, formatUrduFraction } = ns.util;

  // Jorh-Torh runtime state
  let jorhState = { index: 0, isTorh: false, tiles: [], selected: [], solved: false, hintedUid: null };

  function initJorhPuzzle(index, isTorh) {
    const puzzles = ns.state.data.jorhTorhPuzzles;
    const safeIdx = ((index % puzzles.length) + puzzles.length) % puzzles.length;
    const p = puzzles[safeIdx];
    const distractors = ['ن', 'م', 'ل', 'س', 'ر', 'ب', 'ک'].filter((ch) => !p.letters.includes(ch)).slice(0, 2);
    const pool = [...p.letters, ...distractors].sort(() => Math.random() - 0.5);
    jorhState = {
      index: safeIdx,
      isTorh,
      tiles: pool.map((ch, uid) => ({ uid, letter: ch, used: false })),
      selected: [],
      solved: false,
      hintedUid: null
    };
  }

  /* ========================== 1. HOME SCREEN ========================== */
  function renderHome(container, rerender) {
    const d = ns.state.data;
    const p = ns.state.progress;
    const hasKey = Boolean(ns.util.getApiKey());

    const allWordPairs = [];
    for (const l of d.letters) {
      for (const w of l.words) allWordPairs.push({ letter: l, word: w });
    }
    const wordPair = allWordPairs[ns.state.homeWordIndex % allWordPairs.length];
    const sentence = ns.state.activeGeneratedSentence || d.sentences[ns.state.homeSentenceIndex % d.sentences.length];
    const aiWord = ns.state.activeGeneratedWord;

    const wrap = el('div', { className: 'section-stack' });

    // 1. Hero Banner (1:1 Android HomeScreen)
    wrap.appendChild(
      el('section', { className: 'hero-banner' }, [
        el('img', { src: './assets/img_qaida_hero.jpg', alt: d.meta.appName, className: 'hero-bg' }),
        el('div', { className: 'hero-scrim' }),
        el('div', { className: 'hero-content' }, [
          el('div', { className: 'hero-text-col' }, [
            el('h2', { className: 'hero-title urdu', text: 'میرا پیارا اُردو قاعدہ' }),
            el('p', { className: 'hero-subtitle urdu', text: d.meta.subtitle })
          ]),
          el('button', {
            type: 'button',
            className: 'hero-cta',
            onClick: () => {
              ns.state.lettersTab = 0;
              ns.app.navigate('letters');
            }
          }, [
            mdIcon('play_arrow', 16),
            el('span', { className: 'urdu', text: 'شروع کریں' })
          ])
        ])
      ])
    );

    // 2. Daily Word & Daily Sentence (1:1 Android HomeScreen cards)
    const wordAccent = wordPair.letter.color;
    const dailyWordCard = el('div', {
      className: 'daily-card',
      style: {
        background: `color-mix(in srgb, ${wordAccent} 10%, var(--surface))`,
        borderColor: `color-mix(in srgb, ${wordAccent} 40%, transparent)`
      }
    }, [
      el('div', { className: 'daily-header' }, [
        el('span', { className: 'daily-label urdu', text: aiWord ? 'آج کا لفظ • نیا' : 'آج کا لفظ', style: { color: wordAccent } }),
        el('div', { className: 'daily-actions' }, [
          hasKey ? el('button', {
            type: 'button',
            className: 'circle-icon-btn',
            'aria-label': 'Gemini سے نیا لفظ بنائیں',
            disabled: ns.state.isGeneratingWord,
            onClick: async () => {
              ns.state.isGeneratingWord = true;
              ns.state.dailyNoticeUrdu = null;
              rerender();
              const res = await ns.ai.generateDailyWord(aiWord ? [aiWord.wordUrdu] : []);
              ns.state.isGeneratingWord = false;
              if (res) {
                ns.state.activeGeneratedWord = res;
                ns.audio.speak({ text: res.ttsUrdu, noteIndex: 3, allowGemini: true });
              } else {
                ns.state.dailyNoticeUrdu = 'نیا لفظ ابھی نہیں بن سکا — مقامی لفظ دکھایا جا رہا ہے۔';
                ns.state.activeGeneratedWord = null;
                ns.state.homeWordIndex = Math.floor(Math.random() * allWordPairs.length);
              }
              rerender();
            }
          }, [
            el('span', {
              className: 'circle-icon-inner',
              style: { backgroundColor: `color-mix(in srgb, ${wordAccent} 16%, transparent)`, color: wordAccent }
            }, [mdIcon('auto_awesome', 18)])
          ]) : null,
          el('button', {
            type: 'button',
            className: 'circle-icon-btn',
            'aria-label': 'نیا لفظ',
            onClick: () => {
              ns.state.activeGeneratedWord = null;
              ns.state.homeWordIndex = (ns.state.homeWordIndex + 1 + Math.floor(Math.random() * 7)) % allWordPairs.length;
              rerender();
            }
          }, [
            el('span', {
              className: 'circle-icon-inner',
              style: { backgroundColor: `color-mix(in srgb, ${wordAccent} 14%, transparent)`, color: wordAccent }
            }, [mdIcon('shuffle', 18)])
          ])
        ])
      ]),
      el('div', {
        className: 'daily-body',
        style: { cursor: 'pointer' },
        onClick: () => {
          if (aiWord) {
            ns.audio.speak({ text: aiWord.ttsUrdu, noteIndex: 3, allowGemini: true });
          } else {
            ns.audio.speak({ audioHash: wordPair.word.pairAudioHash, text: `${wordPair.letter.nameUrdu}، ${wordPair.word.urdu}`, noteIndex: 3 });
          }
        }
      }, [
        el('div', { className: 'daily-text-col' }, [
          el('p', {
            className: 'daily-word-big urdu',
            text: aiWord ? aiWord.wordUrdu : pickText(wordPair.word.urdu, wordPair.word.aerab),
            style: { color: wordAccent }
          }),
          el('div', { className: 'daily-english', text: aiWord ? aiWord.english : wordPair.word.english })
        ]),
        el('div', { className: 'flex-row', style: { gap: '8px', flexShrink: '0' } }, [
          visualNode(aiWord ? null : wordPair.word.iconKey, aiWord ? aiWord.emoji : wordPair.word.emoji, '', 32),
          el('div', {
            className: 'daily-letter-badge urdu',
            text: aiWord ? aiWord.letterChar : wordPair.letter.char,
            style: { backgroundColor: wordAccent }
          })
        ])
      ])
    ]);

    const dailySentenceCard = el('div', { className: 'daily-card card-mint' }, [
      el('div', { className: 'daily-header' }, [
        el('span', { className: 'daily-label urdu', text: ns.state.activeGeneratedSentence ? 'آج کا آسان جملہ • نیا' : 'آج کا آسان جملہ', style: { color: 'var(--mint-title)' } }),
        el('div', { className: 'daily-actions' }, [
          hasKey ? el('button', {
            type: 'button',
            className: 'circle-icon-btn',
            'aria-label': 'Gemini سے نیا جملہ بنائیں',
            disabled: ns.state.isGeneratingSentence,
            onClick: async () => {
              ns.state.isGeneratingSentence = true;
              ns.state.dailyNoticeUrdu = null;
              rerender();
              const res = await ns.ai.generateDailySentence();
              ns.state.isGeneratingSentence = false;
              if (res) {
                ns.state.activeGeneratedSentence = res;
                ns.audio.speak({ text: res.ttsUrdu, noteIndex: 4, allowGemini: true });
              } else {
                ns.state.dailyNoticeUrdu = 'نیا جملہ ابھی نہیں بن سکا — مقامی جملہ دکھایا جا رہا ہے۔';
                ns.state.activeGeneratedSentence = null;
                ns.state.homeSentenceIndex = (ns.state.homeSentenceIndex + 1) % d.sentences.length;
              }
              rerender();
            }
          }, [
            el('span', {
              className: 'circle-icon-inner',
              style: { backgroundColor: 'color-mix(in srgb, var(--mint-title) 16%, transparent)', color: 'var(--mint-title)' }
            }, [mdIcon('auto_awesome', 18)])
          ]) : null,
          el('button', {
            type: 'button',
            className: 'circle-icon-btn',
            'aria-label': 'نیا جملہ',
            onClick: () => {
              ns.state.activeGeneratedSentence = null;
              ns.state.homeSentenceIndex = (ns.state.homeSentenceIndex + 1 + Math.floor(Math.random() * 5)) % d.sentences.length;
              rerender();
            }
          }, [
            el('span', {
              className: 'circle-icon-inner',
              style: { backgroundColor: 'color-mix(in srgb, var(--mint-title) 14%, transparent)', color: 'var(--mint-title)' }
            }, [mdIcon('shuffle', 18)])
          ])
        ])
      ]),
      el('div', { className: 'daily-body' }, [
        el('div', {
          className: 'daily-text-col',
          style: { cursor: 'pointer' },
          onClick: () => ns.audio.speak({ audioHash: sentence.audioHash, text: sentence.sentenceUrdu, noteIndex: 4, allowGemini: !sentence.audioHash })
        }, [
          el('div', { className: 'daily-sentence-row' }, [
            el('p', { className: 'daily-sentence-text urdu', text: pickText(sentence.sentenceUrdu, sentence.sentenceAerab) }),
            sentence.iconKey || sentence.emoji ? visualNode(sentence.iconKey, sentence.emoji, '', 24) : null
          ]),
          el('div', { className: 'daily-english', text: sentence.english, style: { color: 'var(--mint-body)', opacity: '0.85' } })
        ]),
        el('button', {
          type: 'button',
          className: 'speak-circle-btn',
          'aria-label': 'جملہ سنیں',
          style: { backgroundColor: 'color-mix(in srgb, var(--mint-title) 16%, transparent)', color: 'var(--mint-title)' },
          onClick: () => ns.audio.speak({ audioHash: sentence.audioHash, text: sentence.sentenceUrdu, noteIndex: 4, allowGemini: !sentence.audioHash })
        }, [mdIcon('volume_up', 22)])
      ])
    ]);

    wrap.appendChild(el('div', { className: 'grid-2' }, [dailyWordCard, dailySentenceCard]));
    if (ns.state.dailyNoticeUrdu) {
      wrap.appendChild(el('div', { className: 'card card-amber urdu', text: ns.state.dailyNoticeUrdu }));
    }

    // 3. Star Milestone & Compact Progress Strip
    const stars = ns.util.totalStars();
    const nextMilestone = (Math.floor(stars / 10) + 1) * 10;
    const pct = Math.max(5, ((stars % 10) / 10) * 100);
    wrap.appendChild(
      el('section', { className: 'card section-stack', style: { gap: '10px', padding: '12px' } }, [
        el('div', { className: 'flex-row', style: { gap: '8px' } }, [
          mdIcon('star', 20, 'star-svg'),
          el('strong', { className: 'urdu', text: formatUrduFraction(stars, nextMilestone), style: { fontSize: '0.96rem', lineHeight: '1.3' } }),
          el('div', { className: 'progress-bar-track' }, [
            el('div', { className: 'progress-bar-fill', style: { width: `${pct}%` } })
          ]),
          el('span', { className: 'urdu text-muted', text: 'اگلا انعام', style: { fontSize: '0.82rem', whiteSpace: 'nowrap' } })
        ]),
        el('div', { className: 'grid-stats' }, [
          statPill('سیکھے حروف', formatUrduFraction(p.learnedLetters.length, d.letters.length), '#0F766E'),
          statPill('لکھے حروف', formatUrduFraction(p.tracedLetters.length, d.letters.length), '#E11D48'),
          statPill('بنائے الفاظ', formatUrduFraction(p.solvedWords.length, d.jorhTorhPuzzles.length), '#D97706'),
          statPill('جملے و کہانیاں', formatUrduFraction(p.readSentences.length + p.readStories.length, d.sentences.length + d.stories.length), '#16A34A')
        ])
      ])
    );

    // 4. Quick Practice Strip (1:1 Android pastel tinted chips)
    const quickModes = [
      ['WORD_PAIRS', '🧩', 'الفاظ کے جوڑے', '#8E24AA'],
      ['HAM_AWAAZ', '🎵', 'ہم آواز', '#1E88E5'],
      ['MISSING_LETTER', '✏️', 'خالی جگہ', '#E11D48'],
      ['MEMORY_MATCH', '🃏', 'جوڑا ملائیں', '#16A34A'],
      ['SENTENCE_BUILDER', '🧱', 'جملہ بنائیں', '#0D9488'],
      ['CATEGORY_SORT', '🧺', 'ٹوکری چھانٹیں', '#EA580C'],
      ['COUNT_AND_PICK', '🔢', 'گنو اور چنو', '#7C3AED'],
      ['SHARARTI_NAU', '🔤', 'آگے نہ جڑنے والے', '#D97706']
    ];
    wrap.appendChild(
      el('div', { className: 'chip-row' }, quickModes.map(([id, emoji, label, accent]) =>
        el('button', {
          type: 'button',
          className: 'pill-chip',
          style: {
            backgroundColor: `color-mix(in srgb, ${accent} 12%, transparent)`,
            borderColor: `color-mix(in srgb, ${accent} 45%, transparent)`,
            color: accent
          },
          onClick: () => {
            ns.state.practiceTab = 0;
            ns.games.selectQuizMode(id);
            ns.app.navigate('practice');
          }
        }, [
          el('span', { text: emoji, 'aria-hidden': 'true' }),
          el('span', { className: 'urdu', text: label })
        ])
      ))
    );

    // 5. Learning Garden 6-Tile Grid (1:1 Android ModuleTile with Material 3 SVG Icons)
    const tiles = [
      { title: 'حروف اور آوازیں', sub: 'حروفِ تہجی، بھاری حروف، حرکات و عِلّت', icon: 'menu_book', color: '#0F766E', go: () => { ns.state.lettersTab = 0; ns.app.navigate('letters'); } },
      { title: 'پڑھیں اور کہانیاں', sub: `جوڑ توڑ، جملے و ${toUrduDigits(d.stories.length)} کہانیاں`, icon: 'auto_stories', color: '#16A34A', go: () => { ns.state.readingTab = 0; ns.app.navigate('reading'); } },
      { title: 'بنیادی خزانہ', sub: 'گنتی ۱-۲۰، اشکال، رنگ، الفاظ اور آداب', icon: 'collections_bookmark', color: '#D97706', go: () => { ns.state.libraryFilter = null; ns.app.navigate('library'); } },
      { title: 'کھیل اور مشق', sub: 'آواز، جوڑے، گنتی اور جملے بنانے کے کھیل', icon: 'quiz', color: '#1E88E5', go: () => { ns.state.practiceTab = 0; ns.app.navigate('practice'); } },
      { title: 'گپ شپ', sub: 'محفوظ اُردو بات چیت اور تلفظ مشق', icon: 'chat', color: '#8E24AA', go: () => { ns.state.practiceTab = 1; ns.app.navigate('practice'); } },
      { title: 'لکھائی کی تختی', sub: 'پورا حرف اور آدھی اشکال لکھیں', icon: 'draw', color: '#E11D48', go: () => { ns.app.navigate('tracing'); } }
    ];
    wrap.appendChild(
      el('div', { className: 'grid-modules' }, tiles.map((t) =>
        el('button', {
          type: 'button',
          className: 'module-tile',
          style: { borderColor: `color-mix(in srgb, ${t.color} 40%, transparent)` },
          onClick: t.go
        }, [
          el('div', { className: 'module-tile-top' }, [
            el('div', {
              className: 'module-icon-badge',
              style: { backgroundColor: `color-mix(in srgb, ${t.color} 16%, var(--surface))`, color: t.color }
            }, [mdIcon(t.icon, 22)]),
            el('span', { style: { color: t.color, opacity: '0.5', display: 'inline-flex' } }, [mdIcon('auto_awesome', 16)])
          ]),
          el('div', { className: 'module-tile-body' }, [
            el('div', { className: 'urdu', text: t.title, style: { fontWeight: '700', fontSize: '1.12rem', color: t.color, lineHeight: '1.45' } }),
            el('div', { className: 'urdu text-muted', text: t.sub, style: { fontSize: '0.82rem', lineHeight: '1.45' } })
          ])
        ])
      ))
    );

    container.appendChild(wrap);
  }

  function statPill(label, val, color) {
    return el('div', {
      className: 'stat-pill',
      style: {
        backgroundColor: `color-mix(in srgb, ${color} 12%, var(--surface))`,
        borderColor: `color-mix(in srgb, ${color} 35%, transparent)`
      }
    }, [
      el('div', { className: 'stat-pill-val urdu', text: val, style: { color } }),
      el('div', { className: 'stat-pill-label urdu', text: label })
    ]);
  }

  /* ========================== 2. LETTERS & SOUNDS HUB ========================== */
  function renderLettersHub(container, rerender) {
    const d = ns.state.data;
    const wrap = el('div', { className: 'section-stack' });

    wrap.appendChild(
      el('div', { className: 'subtabs' }, [
        el('button', {
          type: 'button',
          className: `subtab-btn urdu${ns.state.lettersTab === 0 ? ' active' : ''}`,
          text: 'حروفِ تہجی',
          onClick: () => { ns.state.lettersTab = 0; rerender(); }
        }),
        el('button', {
          type: 'button',
          className: `subtab-btn urdu${ns.state.lettersTab === 1 ? ' active' : ''}`,
          text: 'بھاری، حرکات و عِلّت',
          onClick: () => { ns.state.lettersTab = 1; rerender(); }
        })
      ])
    );

    if (ns.state.lettersTab === 0) {
      if (ns.state.lettersViewMode === 'grid') {
        wrap.appendChild(
          el('div', { className: 'chip-row' }, [
            el('button', {
              type: 'button',
              className: `pill-chip urdu${ns.state.selectedFamily === null ? ' active' : ''}`,
              text: 'سب حروف',
              onClick: () => { ns.state.selectedFamily = null; rerender(); }
            }),
            ...d.letterFamilies.map((f) =>
              el('button', {
                type: 'button',
                className: `pill-chip urdu${ns.state.selectedFamily === f.id ? ' active' : ''}`,
                text: f.titleUrdu,
                onClick: () => { ns.state.selectedFamily = f.id; rerender(); }
              })
            )
          ])
        );

        const filtered = ns.state.selectedFamily
          ? d.letters.filter((l) => l.family === ns.state.selectedFamily)
          : d.letters;

        wrap.appendChild(
          el('div', { className: 'grid-letters' }, filtered.map((l) => {
            const learned = ns.state.progress.learnedLetters.includes(l.id);
            const idx = d.letters.findIndex((x) => x.id === l.id);
            return el('button', {
              type: 'button',
              className: `letter-tile${learned ? ' learned' : ''}`,
              onClick: () => {
                ns.state.selectedLetterIndex = idx;
                ns.state.tracingLetterIndex = idx;
                ns.state.lettersViewMode = 'card';
                ns.util.markUnique('learnedLetters', l.id);
                ns.audio.speak({ audioHash: l.defaultAudioHash, text: l.nameUrdu, noteIndex: idx });
                ns.app.updateChrome();
                rerender();
              }
            }, [
              learned ? el('span', { className: 'learned-dot', text: '★' }) : null,
              el('span', { className: 'letter-tile-char urdu', text: l.char, style: { color: l.color } }),
              el('span', { className: 'letter-tile-name urdu', text: l.nameUrdu })
            ]);
          }))
        );
      } else {
        const idx = Math.max(0, Math.min(d.letters.length - 1, ns.state.selectedLetterIndex));
        const letter = d.letters[idx];

        wrap.appendChild(
          el('div', { className: 'flex-between' }, [
            el('button', {
              type: 'button',
              className: 'secondary-btn urdu',
              text: '⊞ تمام حروف کا بورڈ',
              onClick: () => { ns.state.lettersViewMode = 'grid'; rerender(); }
            }),
            el('div', { className: 'flex-row' }, [
              el('button', {
                type: 'button',
                className: 'secondary-btn urdu',
                text: 'پچھلا حرف',
                disabled: idx <= 0,
                onClick: () => {
                  ns.state.selectedLetterIndex = Math.max(0, idx - 1);
                  const prev = d.letters[ns.state.selectedLetterIndex];
                  ns.util.markUnique('learnedLetters', prev.id);
                  ns.audio.speak({ audioHash: prev.defaultAudioHash, text: prev.nameUrdu, noteIndex: ns.state.selectedLetterIndex });
                  ns.app.updateChrome();
                  rerender();
                }
              }),
              el('button', {
                type: 'button',
                className: 'secondary-btn urdu',
                text: 'اگلا حرف',
                disabled: idx >= d.letters.length - 1,
                onClick: () => {
                  ns.state.selectedLetterIndex = Math.min(d.letters.length - 1, idx + 1);
                  const next = d.letters[ns.state.selectedLetterIndex];
                  ns.util.markUnique('learnedLetters', next.id);
                  ns.audio.speak({ audioHash: next.defaultAudioHash, text: next.nameUrdu, noteIndex: ns.state.selectedLetterIndex });
                  ns.app.updateChrome();
                  rerender();
                }
              })
            ])
          ])
        );

        // Hero Letter Card
        wrap.appendChild(
          el('div', { className: 'card section-stack' }, [
            el('div', { className: 'letter-hero' }, [
              el('button', {
                type: 'button',
                className: 'letter-big-box urdu',
                text: letter.char,
                style: { backgroundColor: letter.color },
                onClick: () => ns.audio.speak({ audioHash: letter.defaultAudioHash, text: letter.nameUrdu, noteIndex: idx })
              }),
              el('div', { style: { flex: '1', minWidth: '170px' } }, [
                el('div', { className: 'urdu', text: pickText(letter.nameUrdu, letter.nameAerab), style: { fontSize: '1.5rem', fontWeight: '700', color: letter.color } }),
                el('div', { className: 'urdu text-muted', text: pickText(letter.urduHint, letter.urduHintAerab) }),
                letter.isSharartiNau ? el('span', { className: 'badge-done urdu', text: 'شرارتی نو — آگے نہیں جڑتا' }) : null
              ])
            ]),
            el('div', { className: 'flex-row' }, [
              el('button', {
                type: 'button',
                className: 'primary-btn urdu',
                onClick: () => ns.audio.speak({ audioHash: letter.defaultAudioHash, text: letter.nameUrdu, noteIndex: idx })
              }, [mdIcon('volume_up', 18), el('span', { text: 'حرف سنیں' })]),
              el('button', {
                type: 'button',
                className: 'secondary-btn urdu',
                onClick: () => ns.audio.speak({ audioHash: letter.phonicAudioHash, text: letter.char, noteIndex: 2 })
              }, [mdIcon('music_note', 18), el('span', { text: 'آواز سنیں' })]),
              el('button', {
                type: 'button',
                className: 'secondary-btn urdu',
                onClick: () => {
                  ns.state.tracingLetterIndex = idx;
                  ns.state.tracingShapeMode = 'FULL';
                  ns.tracing.resetStrokes();
                  ns.app.navigate('tracing');
                }
              }, [mdIcon('draw', 18), el('span', { text: 'لکھیں' })])
            ])
          ])
        );

        // Joining Shapes
        wrap.appendChild(
          el('div', { className: 'card section-stack' }, [
            el('div', { className: 'urdu', text: 'آدھی اور جڑنے والی اشکال', style: { fontWeight: '700', color: 'var(--primary)' } }),
            el('div', { className: 'shape-grid' }, [
              shapeBox('شروع', letter.initialShape, pickText(letter.initialExampleUrdu, letter.initialExampleAerab), letter.initialExampleHash, 'INITIAL', idx),
              shapeBox('درمیان', letter.medialShape, pickText(letter.medialExampleUrdu, letter.medialExampleAerab), letter.medialExampleHash, 'MEDIAL', idx),
              shapeBox('آخر', letter.finalShape, pickText(letter.finalExampleUrdu, letter.finalExampleAerab), letter.finalExampleHash, 'FINAL', idx)
            ])
          ])
        );

        // Vocabulary Words
        if (letter.words.length > 0) {
          wrap.appendChild(
            el('div', { className: 'card section-stack' }, [
              el('div', { className: 'urdu', text: 'قاعدے کے الفاظ', style: { fontWeight: '700', color: 'var(--primary)' } }),
              el('div', { className: 'word-chip-grid' }, letter.words.map((w) =>
                el('button', {
                  type: 'button',
                  className: 'word-card',
                  onClick: () => ns.audio.speak({ audioHash: w.audioHash, text: w.urdu, noteIndex: 3 })
                }, [
                  visualNode(w.iconKey, w.emoji, w.english, 34),
                  el('div', { className: 'urdu', text: pickText(w.urdu, w.aerab), style: { fontSize: '1.35rem', fontWeight: '700' } }),
                  el('div', { className: 'latin text-muted', text: w.english, style: { fontSize: '0.84rem' } })
                ])
              ))
            ])
          );
        }

        // Sample Sentence
        if (letter.sampleSentenceUrdu) {
          wrap.appendChild(
            el('button', {
              type: 'button',
              className: 'card card-mint',
              style: { textAlign: 'right', width: '100%' },
              onClick: () => ns.audio.speak({ audioHash: letter.sampleSentenceHash, text: letter.sampleSentenceUrdu, noteIndex: 4 })
            }, [
              el('div', { className: 'urdu', style: { display: 'inline-flex', alignItems: 'center', gap: '6px', fontSize: '0.86rem', fontWeight: '700', color: 'var(--mint-title)' } }, [
                mdIcon('volume_up', 16),
                el('span', { text: 'مثالی جملہ' })
              ]),
              el('div', { className: 'urdu', text: pickText(letter.sampleSentenceUrdu, letter.sampleSentenceAerab), style: { fontSize: '1.22rem', fontWeight: '700' } })
            ])
          );
        }
      }
    } else {
      // Sounds sub-tabs: Bhaari | Harkaat | Long Vowels
      wrap.appendChild(
        el('div', { className: 'chip-row' }, [
          ['بھاری (بھ)', 0],
          ['حرکات (زبر، زیر، پیش)', 1],
          ['حروفِ عِلّت (ا، و، ی، ے)', 2]
        ].map(([label, tabIdx]) =>
          el('button', {
            type: 'button',
            className: `pill-chip urdu${ns.state.soundsSubTab === tabIdx ? ' active' : ''}`,
            text: label,
            onClick: () => { ns.state.soundsSubTab = tabIdx; rerender(); }
          })
        ))
      );

      if (ns.state.soundsSubTab === 0) {
        wrap.appendChild(
          el('div', { className: 'grid-cards' }, d.bhaariLetters.map((b, i) =>
            el('button', {
              type: 'button',
              className: 'card',
              style: { textAlign: 'center', borderColor: `${b.color}55` },
              onClick: () => ns.audio.speak({ audioHash: b.audioHash, text: `${b.combinedChar}، ${b.exampleUrdu}`, noteIndex: i })
            }, [
              el('div', { className: 'urdu', text: b.combinedChar, style: { fontSize: '2.1rem', fontWeight: '700', color: b.color } }),
              el('div', { text: b.emoji, style: { fontSize: '1.6rem' } }),
              el('div', { className: 'urdu', text: pickText(b.exampleUrdu, b.exampleAerab), style: { fontSize: '1.2rem', fontWeight: '700' } }),
              el('div', { className: 'latin text-muted', text: `${b.nameRoman} — ${b.exampleEnglish}`, style: { fontSize: '0.82rem' } })
            ])
          ))
        );
      } else if (ns.state.soundsSubTab === 1) {
        const base = d.harkatBaseLetters[ns.state.selectedHarkatBaseIndex % d.harkatBaseLetters.length];
        const typeObj = d.harkatTypes.find((t) => t.id === ns.state.selectedHarkatType) || d.harkatTypes[0];
        const combo = base.combos[typeObj.id];
        wrap.appendChild(
          el('div', { className: 'card section-stack', style: { textAlign: 'center' } }, [
            el('div', { className: 'chip-row' }, d.harkatBaseLetters.map((b, i) =>
              el('button', {
                type: 'button',
                className: `pill-chip urdu${i === ns.state.selectedHarkatBaseIndex ? ' active' : ''}`,
                text: b.char,
                onClick: () => {
                  ns.state.selectedHarkatBaseIndex = i;
                  const c = b.combos[typeObj.id];
                  ns.audio.speak({ audioHash: c.audioHash, text: c.exampleUrdu, noteIndex: i });
                  rerender();
                }
              })
            )),
            el('div', { className: 'subtabs' }, d.harkatTypes.map((t) =>
              el('button', {
                type: 'button',
                className: `subtab-btn urdu${t.id === typeObj.id ? ' active' : ''}`,
                text: t.titleUrdu,
                onClick: () => {
                  ns.state.selectedHarkatType = t.id;
                  const c = base.combos[t.id];
                  ns.audio.speak({ audioHash: c.audioHash, text: c.exampleUrdu, noteIndex: 2 });
                  rerender();
                }
              })
            )),
            el('button', {
              type: 'button',
              className: 'card card-mint',
              onClick: () => ns.audio.speak({ audioHash: combo.audioHash, text: combo.exampleUrdu, noteIndex: 3 })
            }, [
              el('div', { className: 'urdu', text: combo.combined, style: { fontSize: '3rem', fontWeight: '700', color: typeObj.color } }),
              el('div', { className: 'urdu', text: `${pickText(combo.exampleUrdu, combo.exampleAerab)} — ${combo.meaning}`, style: { fontSize: '1.3rem', fontWeight: '700' } }),
              el('div', { className: 'urdu text-muted', text: `${typeObj.ruleUrdu} • ${typeObj.positionNoteUrdu}` })
            ])
          ])
        );
      } else {
        const base = d.longVowelBaseLetters[ns.state.selectedVowelBaseIndex % d.longVowelBaseLetters.length];
        const vType = d.longVowelTypes.find((t) => t.id === ns.state.selectedVowelType) || d.longVowelTypes[0];
        const combo = base.combos[vType.id];
        wrap.appendChild(
          el('div', { className: 'card section-stack', style: { textAlign: 'center' } }, [
            el('div', { className: 'chip-row' }, d.longVowelBaseLetters.map((b, i) =>
              el('button', {
                type: 'button',
                className: `pill-chip urdu${i === ns.state.selectedVowelBaseIndex ? ' active' : ''}`,
                text: b.char,
                onClick: () => {
                  ns.state.selectedVowelBaseIndex = i;
                  const c = b.combos[vType.id];
                  ns.audio.speak({ audioHash: c.audioHash, text: c.wordUrdu, noteIndex: i });
                  rerender();
                }
              })
            )),
            el('div', { className: 'subtabs' }, d.longVowelTypes.map((t) =>
              el('button', {
                type: 'button',
                className: `subtab-btn urdu${t.id === vType.id ? ' active' : ''}`,
                text: t.titleUrdu,
                onClick: () => {
                  ns.state.selectedVowelType = t.id;
                  const c = base.combos[t.id];
                  ns.audio.speak({ audioHash: c.audioHash, text: c.wordUrdu, noteIndex: 2 });
                  rerender();
                }
              })
            )),
            el('button', {
              type: 'button',
              className: 'card card-amber',
              onClick: () => ns.audio.speak({ audioHash: combo.audioHash, text: combo.wordUrdu, noteIndex: 3 })
            }, [
              el('div', { className: 'urdu', text: combo.syllable, style: { fontSize: '3rem', fontWeight: '700', color: vType.color } }),
              el('div', { className: 'urdu', text: `${pickText(combo.wordUrdu, combo.wordAerab)} (${combo.meaning})`, style: { fontSize: '1.3rem', fontWeight: '700' } }),
              el('div', { className: 'urdu text-muted', text: vType.soundHintUrdu })
            ])
          ])
        );
      }
    }

    container.appendChild(wrap);
  }

  function shapeBox(label, glyph, example, audioHash, modeId, letterIdx) {
    return el('div', { className: 'shape-card' }, [
      el('div', { className: 'urdu text-muted', text: label, style: { fontSize: '0.84rem' } }),
      el('button', {
        type: 'button',
        className: 'shape-glyph urdu',
        text: glyph,
        onClick: () => ns.audio.speak({ audioHash, text: example || glyph, noteIndex: 2 })
      }),
      example ? el('div', { className: 'urdu', text: example, style: { fontSize: '0.96rem' } }) : null,
      el('button', {
        type: 'button',
        className: 'secondary-btn urdu',
        style: { minHeight: '36px', padding: '2px 10px' },
        'aria-label': `لکھیں ${label}`,
        onClick: () => {
          ns.state.tracingLetterIndex = letterIdx;
          ns.state.tracingShapeMode = modeId;
          ns.tracing.resetStrokes();
          ns.app.navigate('tracing');
        }
      }, [mdIcon('draw', 16)])
    ]);
  }

  /* ========================== 3. READING HUB ========================== */
  function renderReadingHub(container, rerender) {
    const d = ns.state.data;
    const wrap = el('div', { className: 'section-stack' });

    wrap.appendChild(
      el('div', { className: 'subtabs' }, [
        ['جوڑ توڑ', 0],
        ['جملے', 1],
        ['کہانیاں', 2]
      ].map(([label, tabIdx]) =>
        el('button', {
          type: 'button',
          className: `subtab-btn urdu${ns.state.readingTab === tabIdx ? ' active' : ''}`,
          text: label,
          onClick: () => {
            ns.audio.stopAll();
            ns.state.storyPlayingId = null;
            ns.state.readingTab = tabIdx;
            rerender();
          }
        })
      ))
    );

    if (ns.state.readingTab === 0) {
      if (jorhState.tiles.length === 0) initJorhPuzzle(0, false);
      const puzzle = d.jorhTorhPuzzles[jorhState.index];
      const solvedBefore = ns.state.progress.solvedWords.includes(puzzle.id);

      wrap.appendChild(
        el('div', { className: 'card section-stack', style: { textAlign: 'center' } }, [
          el('div', { className: 'flex-between' }, [
            el('div', { className: 'flex-row' }, [
              el('button', {
                type: 'button',
                className: `pill-chip urdu${!jorhState.isTorh ? ' active' : ''}`,
                text: 'جوڑ (بنائیں)',
                onClick: () => { initJorhPuzzle(jorhState.index, false); rerender(); }
              }),
              el('button', {
                type: 'button',
                className: `pill-chip urdu${jorhState.isTorh ? ' active' : ''}`,
                text: 'توڑ (الگ کریں)',
                onClick: () => { initJorhPuzzle(jorhState.index, true); rerender(); }
              })
            ]),
            el('span', { className: 'urdu text-muted', text: `${toUrduDigits(jorhState.index + 1)} / ${toUrduDigits(d.jorhTorhPuzzles.length)}` })
          ]),

          el('div', { className: 'flex-row', style: { justifyContent: 'center' } }, [
            visualNode(puzzle.iconKey, puzzle.emoji, puzzle.english, 42),
            el('div', {}, [
              el('div', {
                className: 'urdu',
                text: jorhState.isTorh || jorhState.solved ? pickText(puzzle.wordUrdu, puzzle.wordAerab) : puzzle.syllabusTagUrdu,
                style: { fontSize: '1.65rem', fontWeight: '700', color: puzzle.color }
              }),
              el('div', { className: 'latin text-muted', text: puzzle.english })
            ])
          ]),

          el('p', {
            className: 'urdu text-muted',
            text: jorhState.isTorh ? 'اس لفظ کے حروف ترتیب سے الگ الگ دبائیں' : 'دائیں سے بائیں درست حروف دبا کر لفظ بنائیں',
            style: { margin: '0' }
          }),

          el('div', { className: 'puzzle-slots' }, puzzle.letters.map((_, i) =>
            el('span', {
              className: `puzzle-slot urdu${jorhState.selected[i] ? ' filled' : ''}`,
              text: jorhState.selected[i] ? jorhState.selected[i].letter : '؟'
            })
          )),

          el('div', { className: 'puzzle-slots' }, jorhState.tiles.map((tile) =>
            el('button', {
              type: 'button',
              className: `puzzle-tile urdu${tile.used ? ' used' : ''}${jorhState.hintedUid === tile.uid ? ' hinted' : ''}`,
              text: tile.letter,
              disabled: tile.used || jorhState.solved,
              onClick: () => {
                const expected = puzzle.letters[jorhState.selected.length];
                if (tile.letter === expected) {
                  tile.used = true;
                  jorhState.selected.push(tile);
                  jorhState.hintedUid = null;
                  if (jorhState.selected.length === puzzle.letters.length) {
                    jorhState.solved = true;
                    ns.util.markUnique('solvedWords', puzzle.id);
                    ns.audio.speakShabash(puzzle.audioHash);
                    ns.app.updateChrome();
                  } else {
                    const matched = d.letters.find((l) => l.char === tile.letter);
                    if (matched) ns.audio.speak({ audioHash: matched.phonicAudioHash, text: tile.letter, noteIndex: jorhState.selected.length });
                    else ns.audio.playMarimba(jorhState.selected.length);
                  }
                } else {
                  ns.audio.playGentleTryAgain();
                }
                rerender();
              }
            })
          )),

          el('div', { className: 'flex-between' }, [
            el('div', { className: 'flex-row' }, [
              el('button', {
                type: 'button',
                className: 'secondary-btn urdu',
                onClick: () => ns.audio.speak({ audioHash: puzzle.audioHash, text: puzzle.wordUrdu, noteIndex: 3 })
              }, [mdIcon('volume_up', 18), el('span', { text: 'لفظ سنیں' })]),
              el('button', {
                type: 'button',
                className: 'secondary-btn urdu',
                disabled: jorhState.solved,
                onClick: () => {
                  const exp = puzzle.letters[jorhState.selected.length];
                  const t = jorhState.tiles.find((x) => !x.used && x.letter === exp);
                  if (t) { jorhState.hintedUid = t.uid; ns.audio.playMarimba(4); rerender(); }
                }
              }, [mdIcon('lightbulb', 18), el('span', { text: 'مدد' })]),
              el('button', {
                type: 'button',
                className: 'secondary-btn urdu',
                onClick: () => { initJorhPuzzle(jorhState.index, jorhState.isTorh); rerender(); }
              }, [mdIcon('refresh', 18), el('span', { text: 'دوبارہ' })])
            ]),
            el('div', { className: 'flex-row' }, [
              solvedBefore ? el('span', { className: 'badge-done urdu', text: '★ حل ہو گیا' }) : null,
              el('button', {
                type: 'button',
                className: 'secondary-btn urdu',
                text: 'پچھلا',
                onClick: () => { initJorhPuzzle(jorhState.index - 1, jorhState.isTorh); rerender(); }
              }),
              el('button', {
                type: 'button',
                className: 'primary-btn urdu',
                text: 'اگلا لفظ',
                onClick: () => {
                  initJorhPuzzle(jorhState.index + 1, jorhState.isTorh);
                  const nxt = d.jorhTorhPuzzles[jorhState.index];
                  ns.audio.speak({ audioHash: nxt.audioHash, text: nxt.wordUrdu, noteIndex: 2 });
                  rerender();
                }
              })
            ])
          ])
        ])
      );
    } else if (ns.state.readingTab === 1) {
      d.sentences.forEach((s, i) => {
        const read = ns.state.progress.readSentences.includes(s.id);
        wrap.appendChild(
          el('div', { className: 'card section-stack' }, [
            el('div', { className: 'flex-between' }, [
              el('span', { className: 'pill-chip urdu', text: `${s.emoji || '✨'} ${s.categoryUrdu}`, style: { minHeight: '32px' } }),
              read ? el('span', { className: 'badge-done urdu', text: '★ پڑھ لیا' }) : null
            ]),
            el('div', { className: 'urdu', text: pickText(s.sentenceUrdu, s.sentenceAerab), style: { fontSize: '1.35rem', fontWeight: '700' } }),
            el('div', { className: 'latin text-muted', text: s.english }),
            el('div', { className: 'word-token-row' }, s.words.map((w) =>
              el('button', {
                type: 'button',
                className: 'word-token urdu',
                text: pickText(w.text, w.aerab),
                onClick: () => ns.audio.speak({ audioHash: w.audioHash, text: w.text, noteIndex: 1 })
              })
            )),
            el('div', { className: 'flex-row' }, [
              el('button', {
                type: 'button',
                className: 'primary-btn urdu',
                onClick: () => ns.audio.speak({ audioHash: s.audioHash, text: s.sentenceUrdu, noteIndex: i })
              }, [mdIcon('volume_up', 18), el('span', { text: 'پورا جملہ سنیں' })]),
              el('button', {
                type: 'button',
                className: 'secondary-btn urdu',
                onClick: () => {
                  ns.util.markUnique('readSentences', s.id);
                  ns.audio.speakShabash();
                  ns.app.updateChrome();
                  rerender();
                }
              }, [mdIcon(read ? 'check_circle' : 'star', 18), el('span', { text: read ? 'پڑھا جا چکا' : 'میں نے پڑھ لیا!' })])
            ])
          ])
        );
      });
    } else {
      d.stories.forEach((story) => {
        const read = ns.state.progress.readStories.includes(story.id);
        const playing = ns.state.storyPlayingId === story.id;
        const ansIdx = ns.state.storyQuestionAnswers[story.id];

        const storyCard = el('div', { className: 'card section-stack' }, [
          el('div', { className: 'flex-between' }, [
            el('div', {}, [
              el('h3', { className: 'urdu', text: `${story.emoji} ${pickText(story.titleUrdu, story.titleAerab)}`, style: { margin: '0', color: story.color } }),
              el('div', { className: 'latin text-muted', text: story.englishTitle, style: { fontSize: '0.86rem' } })
            ]),
            el('div', { className: 'flex-row' }, [
              read ? el('span', { className: 'badge-done urdu', text: '★ پڑھ لی' }) : null,
              el('button', {
                type: 'button',
                className: playing ? 'danger-btn urdu' : 'primary-btn urdu',
                onClick: () => {
                  if (playing) {
                    ns.audio.stopAll();
                    ns.state.storyPlayingId = null;
                    ns.state.storyPlayingLineIndex = null;
                    rerender();
                    return;
                  }
                  ns.state.storyPlayingId = story.id;
                  ns.audio.playStorySequence(
                    story,
                    (lineIdx) => {
                      ns.state.storyPlayingLineIndex = lineIdx;
                      rerender();
                    },
                    () => {
                      ns.state.storyPlayingId = null;
                      ns.state.storyPlayingLineIndex = null;
                      rerender();
                    }
                  );
                }
              }, [mdIcon(playing ? 'stop' : 'volume_up', 18), el('span', { text: playing ? 'رکیں' : 'پوری کہانی سنیں' })])
            ])
          ]),

          // Lines
          el('div', {}, story.lines.map((line, idx) =>
            el('button', {
              type: 'button',
              className: `story-line urdu${playing && ns.state.storyPlayingLineIndex === idx ? ' playing' : ''}`,
              text: pickText(line.urdu, line.aerab),
              onClick: () => {
                ns.state.storyPlayingId = null;
                ns.audio.speak({ audioHash: line.audioHash, text: line.urdu });
                rerender();
              }
            })
          )),

          // Moral
          el('button', {
            type: 'button',
            className: `card card-amber urdu${playing && ns.state.storyPlayingLineIndex === story.lines.length ? ' playing' : ''}`,
            style: { textAlign: 'right', width: '100%' },
            onClick: () => ns.audio.speak({ audioHash: story.moralAudioHash, text: `کہانی کا سبق: ${story.moralUrdu}` })
          }, [
            el('strong', { text: 'کہانی کا سبق: ' }),
            pickText(story.moralUrdu, story.moralAerab)
          ]),

          // Comprehension Question
          story.question ? el('div', { className: 'card', style: { background: 'var(--surface-variant)' } }, [
            el('div', { className: 'urdu', text: `❓ ${pickText(story.question.promptUrdu, story.question.promptAerab)}`, style: { fontWeight: '700' } }),
            el('div', { className: 'quiz-options' }, story.question.optionsUrdu.map((opt, idx) => {
              let cls = 'quiz-option-btn urdu';
              if (ansIdx !== undefined) {
                if (idx === story.question.correctIndex) cls += ' correct';
                else if (idx === ansIdx) cls += ' wrong';
              }
              return el('button', {
                type: 'button',
                className: cls,
                text: pickText(opt, story.question.optionsAerab[idx]),
                onClick: () => {
                  ns.state.storyQuestionAnswers[story.id] = idx;
                  if (idx === story.question.correctIndex) {
                    ns.util.addQuizStars(1);
                    ns.audio.speakShabash(d.praise.bilkulDurust.audioHash, '🌟 شاباش! بالکل درست جواب!');
                    ns.app.updateChrome();
                  } else {
                    ns.audio.playGentleTryAgain();
                  }
                  rerender();
                }
              });
            }))
          ]) : null,

          el('button', {
            type: 'button',
            className: 'secondary-btn urdu',
            onClick: () => {
              ns.util.markUnique('readStories', story.id);
              ns.audio.speakShabash(d.praise.bohatKhoob.audioHash, '🌟 شاباش! بہت خوب!');
              ns.app.updateChrome();
              rerender();
            }
          }, [mdIcon(read ? 'check_circle' : 'star', 18), el('span', { text: read ? 'کہانی پڑھ لی' : 'کہانی پڑھ لی!' })])
        ]);
        wrap.appendChild(storyCard);
      });
    }

    container.appendChild(wrap);
  }

  /* ========================== 4. BASICS LIBRARY (خزانہ) ========================== */
  function renderLibrary(container, rerender) {
    const d = ns.state.data;
    const filters = [
      [null, 'سب'],
      ['numbers', '🔢 گنتی ۱-۲۰'],
      ['shapes', '🔷 اشکال'],
      ['colors', '🎨 رنگ'],
      ['days', '📅 ہفتے کے دن'],
      ['vocab', '🍎 الفاظ'],
      ['pairs', '🧩 جوڑے'],
      ['rhymes', '🎵 ہم آواز'],
      ['adab', '💚 آداب']
    ];
    const active = ns.state.libraryFilter;
    const show = (id) => active === null || active === id;

    const wrap = el('div', { className: 'section-stack' });
    wrap.appendChild(
      el('div', { className: 'chip-row' }, filters.map(([id, label]) =>
        el('button', {
          type: 'button',
          className: `pill-chip urdu${active === id ? ' active' : ''}`,
          text: label,
          onClick: () => { ns.state.libraryFilter = id; rerender(); }
        })
      ))
    );

    if (show('numbers')) {
      wrap.appendChild(sectionHeading('🔢 گنتی ۱ تا ۲۰'));
      wrap.appendChild(
        el('div', { className: 'grid-cards' }, d.numbers.map((n, i) =>
          el('button', {
            type: 'button',
            className: 'card',
            style: { textAlign: 'center', borderColor: `${n.color}55` },
            onClick: () => ns.audio.speak({ audioHash: n.audioHash, text: n.wordUrdu, noteIndex: i })
          }, [
            el('div', { className: 'urdu', text: n.numeralUrdu, style: { fontSize: '2rem', fontWeight: '700', color: n.color } }),
            el('div', { className: 'urdu', text: pickText(n.wordUrdu, n.wordAerab), style: { fontSize: '1.22rem', fontWeight: '700' } }),
            el('div', { className: 'latin text-muted', text: `${n.count} — ${n.english}`, style: { fontSize: '0.82rem' } })
          ])
        ))
      );
    }

    if (show('shapes')) {
      wrap.appendChild(sectionHeading('🔷 اشکال'));
      wrap.appendChild(
        el('div', { className: 'grid-cards' }, d.shapes.map((s, i) =>
          el('button', {
            type: 'button',
            className: 'card',
            style: { textAlign: 'center', display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '4px' },
            onClick: () => ns.audio.speak({ audioHash: s.audioHash, text: `${s.nameUrdu}۔ ${s.hintUrdu}`, noteIndex: i })
          }, [
            shapeSvg(s.kind, s.color),
            el('div', { className: 'urdu', text: pickText(s.nameUrdu, s.nameAerab), style: { fontSize: '1.22rem', fontWeight: '700', color: s.color } }),
            el('div', { className: 'urdu text-muted', text: pickText(s.hintUrdu, s.hintAerab), style: { fontSize: '0.86rem' } }),
            el('div', { className: 'latin text-muted', text: s.english, style: { fontSize: '0.8rem' } })
          ])
        ))
      );
    }

    if (show('colors')) {
      wrap.appendChild(sectionHeading('🎨 رنگ'));
      wrap.appendChild(
        el('div', { className: 'grid-cards' }, d.colors.map((c, i) =>
          el('button', {
            type: 'button',
            className: 'card',
            style: { textAlign: 'center' },
            onClick: () => ns.audio.speak({ audioHash: c.audioHash, text: `${c.nameUrdu}، ${c.exampleUrdu}`, noteIndex: i })
          }, [
            el('div', { style: { width: '42px', height: '42px', borderRadius: '50%', backgroundColor: c.color, margin: '0 auto 6px', border: '2px solid var(--outline)' } }),
            el('div', { className: 'urdu', text: pickText(c.nameUrdu, c.nameAerab), style: { fontSize: '1.2rem', fontWeight: '700' } }),
            el('div', { className: 'urdu text-muted', text: `${c.emoji} ${pickText(c.exampleUrdu, c.exampleAerab)}`, style: { fontSize: '0.88rem' } }),
            el('div', { className: 'latin text-muted', text: c.english, style: { fontSize: '0.8rem' } })
          ])
        ))
      );
    }

    if (show('days')) {
      wrap.appendChild(sectionHeading('📅 ہفتے کے دن'));
      wrap.appendChild(
        el('div', { className: 'grid-cards' }, d.days.map((day, i) =>
          el('button', {
            type: 'button',
            className: 'card',
            style: { textAlign: 'center', borderColor: `${day.color}55` },
            onClick: () => ns.audio.speak({ audioHash: day.audioHash, text: day.nameUrdu, noteIndex: i })
          }, [
            el('span', { className: 'badge-done urdu', text: day.orderNumberUrdu }),
            el('div', { className: 'urdu', text: pickText(day.nameUrdu, day.nameAerab), style: { fontSize: '1.3rem', fontWeight: '700', color: day.color } }),
            el('div', { className: 'latin text-muted', text: day.english, style: { fontSize: '0.82rem' } })
          ])
        ))
      );
    }

    if (show('vocab')) {
      d.vocabCategories.forEach((cat) => {
        wrap.appendChild(sectionHeading(`✨ ${cat.titleUrdu}`));
        const items = d.vocabItems.filter((v) => v.category === cat.id);
        wrap.appendChild(
          el('div', { className: 'grid-cards' }, items.map((v, i) =>
            el('button', {
              type: 'button',
              className: 'card',
              style: { textAlign: 'center' },
              onClick: () => ns.audio.speak({ audioHash: v.audioHash, text: v.urdu, noteIndex: i })
            }, [
              visualNode(v.iconKey, v.emoji, v.english, 36),
              el('div', { className: 'urdu', text: pickText(v.urdu, v.aerab), style: { fontSize: '1.22rem', fontWeight: '700' } }),
              el('div', { className: 'latin text-muted', text: v.english, style: { fontSize: '0.82rem' } })
            ])
          ))
        );
      });
    }

    if (show('pairs')) {
      d.wordPairTypes.forEach((pt) => {
        wrap.appendChild(sectionHeading(`🧩 ${pt.titleUrdu}`));
        const items = d.wordPairs.filter((p) => p.type === pt.id);
        wrap.appendChild(
          el('div', { className: 'grid-cards' }, items.map((p, i) =>
            el('button', {
              type: 'button',
              className: 'card',
              style: { textAlign: 'center' },
              onClick: () => ns.audio.speak({ audioHash: p.audioHash, text: `${p.firstUrdu}، ${p.secondUrdu}`, noteIndex: i })
            }, [
              p.emoji ? el('div', { text: p.emoji, style: { fontSize: '1.4rem' } }) : null,
              el('div', { className: 'urdu', text: `${pickText(p.firstUrdu, p.firstAerab)}  ⇄  ${pickText(p.secondUrdu, p.secondAerab)}`, style: { fontSize: '1.15rem', fontWeight: '700', color: pt.color } })
            ])
          ))
        );
      });
    }

    if (show('rhymes')) {
      wrap.appendChild(sectionHeading('🎵 ہم آواز الفاظ'));
      wrap.appendChild(
        el('div', { className: 'grid-2' }, d.rhymeFamilies.map((rf, i) =>
          el('div', { className: 'card section-stack' }, [
            el('div', { className: 'flex-between' }, [
              el('strong', { className: 'urdu', text: rf.endingLabelUrdu, style: { color: rf.color } }),
              el('button', {
                type: 'button',
                className: 'secondary-btn urdu',
                onClick: () => ns.audio.speak({ audioHash: rf.audioHash, text: rf.words.map((w) => w.urdu).join('، '), noteIndex: i })
              }, [mdIcon('volume_up', 18), el('span', { text: 'سب سنیں' })])
            ]),
            el('div', { className: 'word-token-row' }, rf.words.map((w) =>
              el('button', {
                type: 'button',
                className: 'word-token urdu',
                text: pickText(w.urdu, w.aerab),
                onClick: () => ns.audio.speak({ audioHash: w.audioHash, text: w.urdu, noteIndex: 1 })
              })
            ))
          ])
        ))
      );
    }

    if (show('adab')) {
      wrap.appendChild(sectionHeading('💚 اچھے آداب'));
      wrap.appendChild(
        el('div', { className: 'grid-2' }, d.adabItems.map((a, i) =>
          el('button', {
            type: 'button',
            className: 'card',
            style: { textAlign: 'right', borderColor: `${a.color}55` },
            onClick: () => ns.audio.speak({ audioHash: a.audioHash, text: a.urdu, noteIndex: i })
          }, [
            el('div', { className: 'urdu', text: `${a.emoji} ${pickText(a.urdu, a.aerab)}`, style: { fontSize: '1.22rem', fontWeight: '700', color: a.color } }),
            el('div', { className: 'urdu text-muted', text: pickText(a.lessonNoteUrdu, a.lessonNoteAerab), style: { fontSize: '0.9rem' } }),
            el('div', { className: 'latin text-muted', text: a.english, style: { fontSize: '0.82rem' } })
          ])
        ))
      );
    }

    container.appendChild(wrap);
  }

  function sectionHeading(text) {
    return el('h3', { className: 'urdu', text, style: { margin: '4px 0 0', color: 'var(--primary)' } });
  }

  ns.screens = {
    renderHome,
    renderLettersHub,
    renderReadingHub,
    renderLibrary
  };
})(window.Qaida);
