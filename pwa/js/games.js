/* Urdu Qaida PWA — Practice Games (10 Modes) & Kid-Safe Gup Shup Chat */

window.Qaida = window.Qaida || {};

(function (ns) {
  const { el, mdIcon, visualNode, pickText, toUrduDigits } = ns.util;

  const QUIZ_MODES = [
    { id: 'MIXED', label: 'ملا جلا', emoji: '🎧' },
    { id: 'HARKAAT', label: 'حرکات کی پہچان', emoji: '✨' },
    { id: 'SHARARTI_NAU', label: 'آگے نہ جڑنے والے', emoji: '🔤' },
    { id: 'WORD_PAIRS', label: 'الفاظ کے جوڑے', emoji: '🧩' },
    { id: 'HAM_AWAAZ', label: 'ہم آواز', emoji: '🎵' },
    { id: 'MISSING_LETTER', label: 'خالی جگہ', emoji: '✏️' },
    { id: 'MEMORY_MATCH', label: 'جوڑا ملائیں', emoji: '🃏' },
    { id: 'SENTENCE_BUILDER', label: 'جملہ بنائیں', emoji: '🧱' },
    { id: 'CATEGORY_SORT', label: 'ٹوکری چھانٹیں', emoji: '🧺' },
    { id: 'COUNT_AND_PICK', label: 'گنو اور چنو', emoji: '🔢' }
  ];

  function shuffle(arr) {
    const copy = arr.slice();
    for (let i = copy.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      [copy[i], copy[j]] = [copy[j], copy[i]];
    }
    return copy;
  }

  // Runtime game states
  const gameState = {
    quiz: null,
    shararti: null,
    cloze: null,
    memory: null,
    sentenceBuild: null,
    categorySort: null,
    countPick: null,
    streak: 0,
    chatMode: 'REPLY', // REPLY | ECHO
    chatThinking: false,
    chatNotice: null,
    chatMessages: [
      {
        id: 'welcome',
        text: 'السلام علیکم! میں آپ کا اُردو دوست مٹھو ہوں۔ اوپر کوئی جملہ دبائیں، یا نیچے لکھیں — میں بچوں کے لیے محفوظ انداز میں جواب دوں گا اور صاف اُردو میں سناؤں گا!',
        isUser: false,
        audioHash: ''
      }
    ]
  };

  function buildListenQuiz(mode) {
    const d = ns.state.data;
    const questions = [];
    if (mode === 'HARKAAT') {
      const combos = [];
      for (const base of d.harkatBaseLetters) {
        for (const t of d.harkatTypes) {
          const c = base.combos[t.id];
          combos.push({ id: `${base.char}_${t.id}`, display: c.combined, sub: c.exampleUrdu, audioHash: c.audioHash, text: c.exampleUrdu });
        }
      }
      const picked = shuffle(combos).slice(0, 8);
      for (const target of picked) {
        const distractors = shuffle(combos.filter((x) => x.id !== target.id)).slice(0, 3);
        questions.push({
          prompt: 'آواز سن کر درست حرکت والا حرف چنیں',
          audioHash: target.audioHash,
          text: target.text,
          correctId: target.id,
          options: shuffle([target, ...distractors])
        });
      }
    } else if (mode === 'WORD_PAIRS') {
      const picked = shuffle(d.wordPairs).slice(0, 8);
      for (const pair of picked) {
        const typeObj = d.wordPairTypes.find((t) => t.id === pair.type);
        const sameType = d.wordPairs.filter((p) => p.type === pair.type && p.id !== pair.id);
        const distractors = shuffle(sameType).slice(0, 3).map((p) => ({
          id: p.id,
          display: pickText(p.secondUrdu, p.secondAerab),
          sub: p.emoji
        }));
        questions.push({
          prompt: `${typeObj ? typeObj.titleUrdu : 'جوڑا'}: «${pickText(pair.firstUrdu, pair.firstAerab)}» کا درست جوڑا چنیں`,
          audioHash: pair.firstAudioHash,
          text: pair.firstUrdu,
          correctId: pair.id,
          options: shuffle([
            { id: pair.id, display: pickText(pair.secondUrdu, pair.secondAerab), sub: pair.emoji },
            ...distractors
          ])
        });
      }
    } else if (mode === 'HAM_AWAAZ') {
      const picked = shuffle(d.rhymeFamilies).slice(0, 6);
      for (const fam of picked) {
        const promptWord = fam.words[0];
        const correctWord = fam.words[1] || fam.words[0];
        const otherWords = d.rhymeFamilies
          .filter((f) => f.id !== fam.id)
          .flatMap((f) => f.words);
        const distractors = shuffle(otherWords).slice(0, 3).map((w, i) => ({
          id: `d_${i}_${w.urdu}`,
          display: pickText(w.urdu, w.aerab),
          sub: ''
        }));
        questions.push({
          prompt: `«${pickText(promptWord.urdu, promptWord.aerab)}» کا ہم آواز لفظ چنیں`,
          audioHash: promptWord.audioHash,
          text: promptWord.urdu,
          correctId: 'correct',
          options: shuffle([
            { id: 'correct', display: pickText(correctWord.urdu, correctWord.aerab), sub: '' },
            ...distractors
          ])
        });
      }
    } else {
      // MIXED: letters & vocabulary
      const letters = shuffle(d.letters.filter((l) => l.words.length > 0)).slice(0, 8);
      for (const target of letters) {
        const w = target.words[0];
        const distractors = shuffle(d.letters.filter((l) => l.id !== target.id && l.words.length > 0)).slice(0, 3);
        questions.push({
          prompt: 'آواز غور سے سنیں اور درست اُردو کارڈ دبائیں',
          audioHash: target.defaultAudioHash,
          text: `${target.nameUrdu}، ${w.urdu}`,
          hintEmoji: w.emoji,
          hintIconKey: w.iconKey,
          correctId: target.id,
          options: shuffle([target, ...distractors]).map((l) => ({
            id: l.id,
            display: l.char,
            sub: pickText(l.words[0].urdu, l.words[0].aerab),
            emoji: l.words[0].emoji,
            iconKey: l.words[0].iconKey
          }))
        });
      }
    }
    return { mode, questions, index: 0, selectedId: null, score: 0, done: false };
  }

  function buildShararti() {
    const d = ns.state.data;
    const shararti = d.letters.filter((l) => l.isSharartiNau);
    const joiners = shuffle(d.letters.filter((l) => !l.isSharartiNau)).slice(0, 6);
    return { deck: shuffle([...shuffle(shararti).slice(0, 6), ...joiners]), index: 0, pickedJoins: null, score: 0, done: false };
  }

  function buildCloze() {
    return { questions: shuffle(ns.state.data.clozeQuestions), index: 0, selectedChar: null, score: 0, done: false };
  }

  function buildMemory(useWordPairs = false) {
    const d = ns.state.data;
    const cards = [];
    let uid = 0;
    if (useWordPairs) {
      shuffle(d.wordPairs).slice(0, 6).forEach((p) => {
        cards.push({ uid: uid++, pairId: p.id, text: pickText(p.firstUrdu, p.firstAerab), emoji: p.emoji, audioHash: p.firstAudioHash, flipped: false, matched: false });
        cards.push({ uid: uid++, pairId: p.id, text: pickText(p.secondUrdu, p.secondAerab), emoji: '', audioHash: p.secondAudioHash, flipped: false, matched: false });
      });
    } else {
      shuffle(d.letters.filter((l) => l.words.length > 0 && !l.words[0].urdu.includes('اللہ') && l.words[0].emoji)).slice(0, 6).forEach((l) => {
        const w = l.words[0];
        cards.push({ uid: uid++, pairId: l.id, text: l.char, emoji: '', audioHash: l.nameAudioHash, flipped: false, matched: false });
        cards.push({ uid: uid++, pairId: l.id, text: pickText(w.urdu, w.aerab), emoji: w.emoji, audioHash: w.audioHash, flipped: false, matched: false });
      });
    }
    return { useWordPairs, cards: shuffle(cards), firstUid: null, locking: false, moves: 0, done: false };
  }

  function buildSentenceGame() {
    const suitable = shuffle(ns.state.data.sentences.filter((s) => s.words.length >= 3 && s.words.length <= 5)).slice(0, 8);
    const qs = suitable.map((s) => {
      const target = s.words.map((w) => w.text);
      let scrambled = shuffle(target);
      if (scrambled.join(' ') === target.join(' ')) scrambled = target.slice().reverse();
      return { id: s.id, full: pickText(s.sentenceUrdu, s.sentenceAerab), target, scrambled, emoji: s.emoji, audioHash: s.audioHash };
    });
    return { questions: qs, index: 0, pickedIndices: [], solved: false, score: 0, done: false };
  }

  function buildCategorySort() {
    const items = ns.state.data.vocabItems;
    const byCat = (c) => shuffle(items.filter((v) => v.category === c));
    const rounds = [
      ...byCat('FRUITS').slice(0, 3).map((v) => ({ item: v, left: 'سبزیاں 🥕', right: 'پھل 🥭', isRight: true })),
      ...byCat('VEGETABLES').slice(0, 3).map((v) => ({ item: v, left: 'سبزیاں 🥕', right: 'پھل 🥭', isRight: false })),
      ...byCat('BODY_PARTS').slice(0, 2).map((v) => ({ item: v, left: 'جانور و پرندے 🦁', right: 'جسم کے حصے ✋', isRight: true })),
      ...byCat('ANIMALS_BIRDS').slice(0, 2).map((v) => ({ item: v, left: 'جانور و پرندے 🦁', right: 'جسم کے حصے ✋', isRight: false })),
      ...byCat('SEASONS').slice(0, 2).map((v) => ({ item: v, left: 'موسم 🌦️', right: 'پھل 🍎', isRight: false }))
    ];
    return { items: shuffle(rounds).slice(0, 10), index: 0, pickedRight: null, score: 0, done: false };
  }

  function buildCountPick() {
    const nums = ns.state.data.numbers.slice(0, 10);
    const objs = ns.state.data.countPickObjects;
    const qs = shuffle(nums).slice(0, 8).map((target, idx) => {
      const obj = objs[idx % objs.length];
      const distractors = shuffle(nums.filter((n) => n.count !== target.count)).slice(0, 3);
      return {
        target,
        obj,
        options: shuffle([target, ...distractors])
      };
    });
    return { questions: qs, index: 0, selectedCount: null, score: 0, done: false };
  }

  function selectQuizMode(modeId) {
    ns.state.quizMode = modeId;
    if (['MIXED', 'HARKAAT', 'WORD_PAIRS', 'HAM_AWAAZ'].includes(modeId)) {
      gameState.quiz = buildListenQuiz(modeId);
    } else if (modeId === 'SHARARTI_NAU') {
      gameState.shararti = buildShararti();
    } else if (modeId === 'MISSING_LETTER') {
      gameState.cloze = buildCloze();
    } else if (modeId === 'MEMORY_MATCH') {
      gameState.memory = buildMemory(false);
    } else if (modeId === 'SENTENCE_BUILDER') {
      gameState.sentenceBuild = buildSentenceGame();
    } else if (modeId === 'CATEGORY_SORT') {
      gameState.categorySort = buildCategorySort();
    } else if (modeId === 'COUNT_AND_PICK') {
      gameState.countPick = buildCountPick();
    }
  }

  function renderCompleteCard(score, total, onRestart) {
    return el('div', { className: 'card card-amber', style: { textAlign: 'center' } }, [
      el('div', { text: '🏆', style: { fontSize: '2.6rem' } }),
      el('h3', { className: 'urdu', text: 'شاباش! کھیل مکمل ہو گیا!', style: { margin: '4px 0' } }),
      total > 0 ? el('p', { className: 'urdu', text: `اسکور: ${toUrduDigits(score)} / ${toUrduDigits(total)}` }) : null,
      el('button', { type: 'button', className: 'primary-btn urdu', text: 'نیا کھیل کھیلیں', onClick: onRestart })
    ]);
  }

  function renderActiveGame(rerender) {
    const mode = ns.state.quizMode;
    if (['MIXED', 'HARKAAT', 'WORD_PAIRS', 'HAM_AWAAZ'].includes(mode)) {
      if (!gameState.quiz || gameState.quiz.mode !== mode) gameState.quiz = buildListenQuiz(mode);
      const qst = gameState.quiz;
      if (qst.done) {
        return renderCompleteCard(qst.score, qst.questions.length, () => {
          gameState.quiz = buildListenQuiz(mode);
          rerender();
        });
      }
      const q = qst.questions[qst.index];
      return el('div', { className: 'card section-stack' }, [
        el('div', { className: 'flex-between' }, [
          el('span', { className: 'urdu text-muted', text: `سوال ${toUrduDigits(qst.index + 1)} / ${toUrduDigits(qst.questions.length)}` }),
          el('span', { className: 'badge-done urdu', text: `★ ${toUrduDigits(qst.score)}` })
        ]),
        el('p', { className: 'urdu', text: q.prompt, style: { margin: '0', fontSize: '1.12rem', fontWeight: '700' } }),
        el('div', { className: 'flex-row' }, [
          el('button', {
            type: 'button',
            className: 'primary-btn urdu',
            onClick: () => ns.audio.speak({ audioHash: q.audioHash, text: q.text, noteIndex: 3 })
          }, [mdIcon('volume_up', 18), el('span', { text: 'دوبارہ سنیں' })]),
          visualNode(q.hintIconKey, q.hintEmoji, '', 36)
        ]),
        el('div', { className: 'quiz-options' }, q.options.map((opt) => {
          let cls = 'quiz-option-btn';
          if (qst.selectedId) {
            if (opt.id === q.correctId) cls += ' correct';
            else if (opt.id === qst.selectedId) cls += ' wrong';
          }
          return el('button', {
            type: 'button',
            className: cls,
            disabled: Boolean(qst.selectedId),
            onClick: () => {
              qst.selectedId = opt.id;
              if (opt.id === q.correctId) {
                qst.score += 1;
                gameState.streak += 1;
                ns.util.addQuizStars(1);
                ns.audio.speakShabash();
                ns.app.updateChrome();
              } else {
                gameState.streak = 0;
                ns.audio.playGentleTryAgain();
              }
              rerender();
            }
          }, [
            visualNode(opt.iconKey, opt.emoji, '', 28),
            el('span', { className: 'urdu', text: opt.display, style: { fontSize: '1.45rem', fontWeight: '700' } }),
            opt.sub ? el('span', { className: 'urdu text-muted', text: opt.sub, style: { fontSize: '0.9rem' } }) : null
          ]);
        })),
        qst.selectedId ? el('button', {
          type: 'button',
          className: 'primary-btn urdu',
          text: qst.index + 1 >= qst.questions.length ? 'نتیجہ دیکھیں' : 'اگلا سوال',
          onClick: () => {
            if (qst.index + 1 >= qst.questions.length) {
              qst.done = true;
              ns.audio.speakShabash(ns.state.data.praise.bohatKhoob.audioHash, '🏆 بہت خوب!');
            } else {
              qst.index += 1;
              qst.selectedId = null;
              const nxt = qst.questions[qst.index];
              ns.audio.speak({ audioHash: nxt.audioHash, text: nxt.text, noteIndex: 3 });
            }
            rerender();
          }
        }) : null
      ]);
    }

    if (mode === 'SHARARTI_NAU') {
      if (!gameState.shararti) gameState.shararti = buildShararti();
      const st = gameState.shararti;
      if (st.done) {
        return renderCompleteCard(st.score, st.deck.length, () => { gameState.shararti = buildShararti(); rerender(); });
      }
      const letter = st.deck[st.index];
      const answered = st.pickedJoins !== null;
      return el('div', { className: 'card section-stack', style: { textAlign: 'center' } }, [
        el('div', { className: 'flex-between' }, [
          el('span', { className: 'urdu text-muted', text: `${toUrduDigits(st.index + 1)} / ${toUrduDigits(st.deck.length)}` }),
          el('span', { className: 'badge-done urdu', text: `★ ${toUrduDigits(st.score)}` })
        ]),
        el('p', { className: 'urdu', text: 'کیا یہ حرف اپنے بعد آنے والے حرف سے جڑتا ہے؟', style: { margin: '0', fontWeight: '700' } }),
        el('button', {
          type: 'button',
          className: 'letter-big-box urdu',
          text: letter.char,
          style: { backgroundColor: letter.color, margin: '0 auto' },
          onClick: () => ns.audio.speak({ audioHash: letter.nameAudioHash, text: letter.nameUrdu, noteIndex: 2 })
        }),
        el('div', { className: 'quiz-options' }, [
          el('button', {
            type: 'button',
            className: `quiz-option-btn urdu${answered ? (letter.joinsLeft ? ' correct' : (st.pickedJoins === true ? ' wrong' : '')) : ''}`,
            text: '✅ جی ہاں، آگے جڑتا ہے',
            disabled: answered,
            onClick: () => {
              st.pickedJoins = true;
              if (letter.joinsLeft) { st.score += 1; ns.util.addQuizStars(1); ns.audio.speakShabash(); ns.app.updateChrome(); }
              else ns.audio.playGentleTryAgain();
              rerender();
            }
          }),
          el('button', {
            type: 'button',
            className: `quiz-option-btn urdu${answered ? (!letter.joinsLeft ? ' correct' : (st.pickedJoins === false ? ' wrong' : '')) : ''}`,
            text: '🚫 نہیں، شرارتی نو ہے',
            disabled: answered,
            onClick: () => {
              st.pickedJoins = false;
              if (!letter.joinsLeft) { st.score += 1; ns.util.addQuizStars(1); ns.audio.speakShabash(); ns.app.updateChrome(); }
              else ns.audio.playGentleTryAgain();
              rerender();
            }
          })
        ]),
        answered ? el('button', {
          type: 'button',
          className: 'primary-btn urdu',
          text: 'اگلا حرف',
          onClick: () => {
            if (st.index + 1 >= st.deck.length) st.done = true;
            else { st.index += 1; st.pickedJoins = null; }
            rerender();
          }
        }) : null
      ]);
    }

    if (mode === 'MISSING_LETTER') {
      if (!gameState.cloze) gameState.cloze = buildCloze();
      const st = gameState.cloze;
      if (st.done) return renderCompleteCard(st.score, st.questions.length, () => { gameState.cloze = buildCloze(); rerender(); });
      const q = st.questions[st.index];
      const chars = Array.from(q.wordUrdu);
      const masked = chars.map((c, i) => (i === q.missingIndex ? (st.selectedChar || '؟') : c)).join(' ');
      return el('div', { className: 'card section-stack', style: { textAlign: 'center' } }, [
        el('div', { className: 'flex-between' }, [
          el('span', { className: 'urdu text-muted', text: `${toUrduDigits(st.index + 1)} / ${toUrduDigits(st.questions.length)}` }),
          el('span', { className: 'badge-done urdu', text: `★ ${toUrduDigits(st.score)}` })
        ]),
        el('div', { className: 'flex-row', style: { justifyContent: 'center' } }, [
          visualNode(q.iconKey, q.emoji, q.englishHint, 38),
          el('span', { className: 'urdu', text: masked, style: { fontSize: '1.85rem', fontWeight: '700' } })
        ]),
        el('div', { className: 'latin text-muted', text: q.englishHint }),
        el('button', {
          type: 'button',
          className: 'secondary-btn urdu',
          style: { alignSelf: 'center' },
          onClick: () => ns.audio.speak({ audioHash: q.audioHash, text: q.wordUrdu, noteIndex: 2 })
        }, [mdIcon('volume_up', 18), el('span', { text: 'لفظ سنیں' })]),
        el('div', { className: 'quiz-options' }, q.options.map((ch) => {
          let cls = 'quiz-option-btn urdu';
          if (st.selectedChar) {
            if (ch === q.correctChar) cls += ' correct';
            else if (ch === st.selectedChar) cls += ' wrong';
          }
          return el('button', {
            type: 'button',
            className: cls,
            text: ch,
            style: { fontSize: '1.6rem', fontWeight: '700' },
            disabled: Boolean(st.selectedChar),
            onClick: () => {
              st.selectedChar = ch;
              if (ch === q.correctChar) { st.score += 1; ns.util.addQuizStars(1); ns.audio.speakShabash(q.audioHash); ns.app.updateChrome(); }
              else ns.audio.playGentleTryAgain();
              rerender();
            }
          });
        })),
        st.selectedChar ? el('button', {
          type: 'button',
          className: 'primary-btn urdu',
          text: 'اگلا لفظ',
          onClick: () => {
            if (st.index + 1 >= st.questions.length) st.done = true;
            else { st.index += 1; st.selectedChar = null; }
            rerender();
          }
        }) : null
      ]);
    }

    if (mode === 'MEMORY_MATCH') {
      if (!gameState.memory) gameState.memory = buildMemory(false);
      const st = gameState.memory;
      if (st.done) {
        return renderCompleteCard(6, 6, () => { gameState.memory = buildMemory(st.useWordPairs); rerender(); });
      }
      return el('div', { className: 'card section-stack' }, [
        el('div', { className: 'flex-between' }, [
          el('div', { className: 'flex-row' }, [
            el('button', {
              type: 'button',
              className: `pill-chip urdu${!st.useWordPairs ? ' active' : ''}`,
              text: 'حروف اور الفاظ',
              onClick: () => { gameState.memory = buildMemory(false); rerender(); }
            }),
            el('button', {
              type: 'button',
              className: `pill-chip urdu${st.useWordPairs ? ' active' : ''}`,
              text: 'الفاظ کے جوڑے',
              onClick: () => { gameState.memory = buildMemory(true); rerender(); }
            })
          ]),
          el('span', { className: 'urdu text-muted', text: `چالیں: ${toUrduDigits(st.moves)}` })
        ]),
        el('div', { className: 'memory-grid' }, st.cards.map((card) => {
          const shown = card.flipped || card.matched;
          return el('button', {
            type: 'button',
            className: `memory-card${card.matched ? ' matched' : shown ? ' revealed' : ''}`,
            disabled: shown || st.locking,
            onClick: () => {
              card.flipped = true;
              ns.audio.speak({ audioHash: card.audioHash, text: card.text, noteIndex: 1 });
              if (st.firstUid === null) {
                st.firstUid = card.uid;
                rerender();
                return;
              }
              st.moves += 1;
              const first = st.cards.find((c) => c.uid === st.firstUid);
              st.firstUid = null;
              if (first && first.pairId === card.pairId) {
                first.matched = true;
                card.matched = true;
                ns.util.addQuizStars(1);
                ns.audio.speakShabash();
                ns.app.updateChrome();
                if (st.cards.every((c) => c.matched)) st.done = true;
                rerender();
              } else {
                st.locking = true;
                rerender();
                setTimeout(() => {
                  if (first) first.flipped = false;
                  card.flipped = false;
                  st.locking = false;
                  rerender();
                }, 750);
              }
            }
          }, shown
            ? [card.emoji ? el('span', { text: card.emoji }) : null, el('span', { className: 'urdu', text: card.text })]
            : [el('span', { text: '⭐' })]
          );
        }))
      ]);
    }

    if (mode === 'SENTENCE_BUILDER') {
      if (!gameState.sentenceBuild) gameState.sentenceBuild = buildSentenceGame();
      const st = gameState.sentenceBuild;
      if (st.done) return renderCompleteCard(st.score, st.questions.length, () => { gameState.sentenceBuild = buildSentenceGame(); rerender(); });
      const q = st.questions[st.index];
      const builtWords = st.pickedIndices.map((i) => q.scrambled[i]);
      return el('div', { className: 'card section-stack' }, [
        el('div', { className: 'flex-between' }, [
          el('span', { className: 'urdu text-muted', text: `جملہ ${toUrduDigits(st.index + 1)} / ${toUrduDigits(st.questions.length)}` }),
          el('button', {
            type: 'button',
            className: 'secondary-btn urdu',
            onClick: () => ns.audio.speak({ audioHash: q.audioHash, text: q.full, noteIndex: 3 })
          }, [mdIcon('volume_up', 18), el('span', { text: 'جملہ سنیں' })])
        ]),
        el('div', { className: 'puzzle-slots' }, q.target.map((_, idx) =>
          el('span', { className: `puzzle-slot urdu${builtWords[idx] ? ' filled' : ''}`, text: builtWords[idx] || '___' })
        )),
        el('div', { className: 'puzzle-slots' }, q.scrambled.map((w, idx) => {
          const used = st.pickedIndices.includes(idx);
          return el('button', {
            type: 'button',
            className: `puzzle-tile urdu${used ? ' used' : ''}`,
            text: w,
            disabled: used || st.solved,
            onClick: () => {
              const expected = q.target[st.pickedIndices.length];
              if (w === expected) {
                st.pickedIndices.push(idx);
                if (st.pickedIndices.length === q.target.length) {
                  st.solved = true;
                  st.score += 1;
                  ns.util.addQuizStars(1);
                  ns.audio.speakShabash(q.audioHash);
                  ns.app.updateChrome();
                } else {
                  ns.audio.playMarimba(st.pickedIndices.length);
                }
              } else {
                ns.audio.playGentleTryAgain();
              }
              rerender();
            }
          });
        })),
        el('div', { className: 'flex-between' }, [
          el('button', {
            type: 'button',
            className: 'secondary-btn urdu',
            disabled: st.pickedIndices.length === 0 || st.solved,
            onClick: () => { st.pickedIndices.pop(); rerender(); }
          }, [mdIcon('undo', 18), el('span', { text: 'واپس' })]),
          st.solved ? el('button', {
            type: 'button',
            className: 'primary-btn urdu',
            text: 'اگلا جملہ',
            onClick: () => {
              if (st.index + 1 >= st.questions.length) st.done = true;
              else { st.index += 1; st.pickedIndices = []; st.solved = false; }
              rerender();
            }
          }) : null
        ])
      ]);
    }

    if (mode === 'CATEGORY_SORT') {
      if (!gameState.categorySort) gameState.categorySort = buildCategorySort();
      const st = gameState.categorySort;
      if (st.done) return renderCompleteCard(st.score, st.items.length, () => { gameState.categorySort = buildCategorySort(); rerender(); });
      const cur = st.items[st.index];
      const answered = st.pickedRight !== null;
      return el('div', { className: 'card section-stack', style: { textAlign: 'center' } }, [
        el('div', { className: 'flex-between' }, [
          el('span', { className: 'urdu text-muted', text: `${toUrduDigits(st.index + 1)} / ${toUrduDigits(st.items.length)}` }),
          el('span', { className: 'badge-done urdu', text: `★ ${toUrduDigits(st.score)}` })
        ]),
        el('button', {
          type: 'button',
          className: 'card',
          style: { alignSelf: 'center', minWidth: '180px' },
          onClick: () => ns.audio.speak({ audioHash: cur.item.audioHash, text: cur.item.urdu, noteIndex: 2 })
        }, [
          visualNode(cur.item.iconKey, cur.item.emoji, cur.item.english, 44),
          el('div', { className: 'urdu', text: pickText(cur.item.urdu, cur.item.aerab), style: { fontSize: '1.6rem', fontWeight: '700' } })
        ]),
        el('div', { className: 'quiz-options' }, [
          el('button', {
            type: 'button',
            className: `quiz-option-btn urdu${answered ? (cur.isRight ? ' correct' : (st.pickedRight === true ? ' wrong' : '')) : ''}`,
            text: cur.right,
            disabled: answered,
            onClick: () => {
              st.pickedRight = true;
              if (cur.isRight) { st.score += 1; ns.util.addQuizStars(1); ns.audio.speakShabash(); ns.app.updateChrome(); }
              else ns.audio.playGentleTryAgain();
              rerender();
            }
          }),
          el('button', {
            type: 'button',
            className: `quiz-option-btn urdu${answered ? (!cur.isRight ? ' correct' : (st.pickedRight === false ? ' wrong' : '')) : ''}`,
            text: cur.left,
            disabled: answered,
            onClick: () => {
              st.pickedRight = false;
              if (!cur.isRight) { st.score += 1; ns.util.addQuizStars(1); ns.audio.speakShabash(); ns.app.updateChrome(); }
              else ns.audio.playGentleTryAgain();
              rerender();
            }
          })
        ]),
        answered ? el('button', {
          type: 'button',
          className: 'primary-btn urdu',
          text: 'اگلا لفظ',
          onClick: () => {
            if (st.index + 1 >= st.items.length) st.done = true;
            else { st.index += 1; st.pickedRight = null; }
            rerender();
          }
        }) : null
      ]);
    }

    // COUNT_AND_PICK
    if (!gameState.countPick) gameState.countPick = buildCountPick();
    const st = gameState.countPick;
    if (st.done) return renderCompleteCard(st.score, st.questions.length, () => { gameState.countPick = buildCountPick(); rerender(); });
    const q = st.questions[st.index];
    return el('div', { className: 'card section-stack', style: { textAlign: 'center' } }, [
      el('div', { className: 'flex-between' }, [
        el('span', { className: 'urdu text-muted', text: `${toUrduDigits(st.index + 1)} / ${toUrduDigits(st.questions.length)}` }),
        el('span', { className: 'badge-done urdu', text: `★ ${toUrduDigits(st.score)}` })
      ]),
      el('button', {
        type: 'button',
        className: 'secondary-btn urdu',
        style: { alignSelf: 'center' },
        onClick: () => ns.audio.speak({ audioHash: q.obj.audioHash, text: q.obj.promptUrdu, noteIndex: 2 })
      }, [mdIcon('volume_up', 18), el('span', { text: pickText(q.obj.promptUrdu, q.obj.promptAerab) })]),
      el('div', { style: { fontSize: '2rem', letterSpacing: '4px', padding: '10px', lineHeight: '1.6' } },
        Array.from({ length: q.target.count }, () => q.obj.emoji).join(' ')
      ),
      el('div', { className: 'quiz-options' }, q.options.map((n) => {
        let cls = 'quiz-option-btn';
        if (st.selectedCount !== null) {
          if (n.count === q.target.count) cls += ' correct';
          else if (n.count === st.selectedCount) cls += ' wrong';
        }
        return el('button', {
          type: 'button',
          className: cls,
          disabled: st.selectedCount !== null,
          onClick: () => {
            st.selectedCount = n.count;
            if (n.count === q.target.count) { st.score += 1; ns.util.addQuizStars(1); ns.audio.speakShabash(n.audioHash); ns.app.updateChrome(); }
            else ns.audio.playGentleTryAgain();
            rerender();
          }
        }, [
          el('span', { className: 'urdu', text: n.numeralUrdu, style: { fontSize: '1.6rem', fontWeight: '700' } }),
          el('span', { className: 'urdu text-muted', text: pickText(n.wordUrdu, n.wordAerab) })
        ]);
      })),
      st.selectedCount !== null ? el('button', {
        type: 'button',
        className: 'primary-btn urdu',
        text: 'اگلا سوال',
        onClick: () => {
          if (st.index + 1 >= st.questions.length) st.done = true;
          else { st.index += 1; st.selectedCount = null; }
          rerender();
        }
      }) : null
    ]);
  }

  function renderGupShup(rerender) {
    const d = ns.state.data;
    const hasKey = Boolean(ns.util.getApiKey());

    async function handleSend(text, presetHash = '') {
      const clean = String(text || '').trim();
      if (!clean || gameState.chatThinking) return;
      gameState.chatNotice = null;
      gameState.chatMessages.push({ id: `u_${Date.now()}`, text: clean, isUser: true, audioHash: presetHash });

      if (gameState.chatMode === 'ECHO') {
        ns.audio.speak({ audioHash: presetHash, text: clean, noteIndex: 2 });
        gameState.chatMessages.push({
          id: `e_${Date.now()}`,
          text: `بہت خوب! آپ نے کہا: «${clean}» — دوبارہ سننے کے لیے آواز کا بٹن دبائیں۔`,
          isUser: false,
          audioHash: presetHash
        });
        rerender();
        return;
      }

      gameState.chatThinking = true;
      rerender();
      const res = await ns.ai.sendKidSafeChat(clean, gameState.chatMessages);
      gameState.chatThinking = false;
      if (res.notice) gameState.chatNotice = res.notice;
      gameState.chatMessages.push({
        id: `b_${Date.now()}`,
        text: res.text,
        isUser: false,
        safety: Boolean(res.safetyBlocked),
        audioHash: ''
      });
      rerender();
      ns.audio.speak({ text: res.text, noteIndex: 3, allowGemini: true });
    }

    const inputEl = el('input', {
      type: 'text',
      className: 'chat-input urdu',
      placeholder: 'یہاں اُردو میں لکھیں…',
      dir: 'rtl'
    });

    const form = el('form', {
      className: 'chat-input-row',
      onSubmit: (e) => {
        e.preventDefault();
        const val = inputEl.value;
        inputEl.value = '';
        handleSend(val);
      }
    }, [
      inputEl,
      el('button', { type: 'submit', className: 'primary-btn urdu', text: 'بھیجیں', disabled: gameState.chatThinking })
    ]);

    return el('div', { className: 'section-stack' }, [
      el('div', { className: 'card flex-between' }, [
        el('div', { className: 'flex-row' }, [
          el('button', {
            type: 'button',
            className: `pill-chip urdu${gameState.chatMode === 'REPLY' ? ' active' : ''}`,
            text: '🦜 گپ شپ',
            onClick: () => { gameState.chatMode = 'REPLY'; rerender(); }
          }),
          el('button', {
            type: 'button',
            className: `pill-chip urdu${gameState.chatMode === 'ECHO' ? ' active' : ''}`,
            text: '🔁 دہرائیں',
            onClick: () => { gameState.chatMode = 'ECHO'; rerender(); }
          })
        ]),
        el('div', { className: 'flex-row' }, [
          el('span', { className: 'badge-done latin', text: hasKey ? 'Gemini BYOK Ready' : 'Offline Mithu' }),
          el('button', {
            type: 'button',
            className: 'secondary-btn urdu',
            text: 'نئی بات',
            onClick: () => {
              ns.audio.stopAll();
              gameState.chatNotice = null;
              gameState.chatMessages = [gameState.chatMessages[0]];
              rerender();
            }
          })
        ])
      ]),

      // Quick phrase packs
      el('div', { className: 'card section-stack' }, d.chatPhrasePacks.map((pack) =>
        el('div', {}, [
          el('div', { className: 'urdu text-muted', text: pack.titleUrdu, style: { fontSize: '0.86rem', fontWeight: '700' } }),
          el('div', { className: 'chip-row', style: { marginTop: '4px' } }, pack.phrases.map((ph) =>
            el('button', {
              type: 'button',
              className: 'pill-chip urdu',
              text: pickText(ph.text, ph.aerab),
              onClick: () => handleSend(ph.text, ph.audioHash)
            })
          ))
        ])
      )),

      gameState.chatNotice ? el('div', { className: 'card card-amber urdu', text: gameState.chatNotice }) : null,

      // Messages
      el('div', { className: 'chat-box' }, [
        ...gameState.chatMessages.map((m) =>
          el('div', { className: `chat-bubble ${m.isUser ? 'user' : 'bot'}${m.safety ? ' safety' : ''}` }, [
            el('div', { className: 'urdu', text: m.text }),
            el('button', {
              type: 'button',
              className: 'secondary-btn urdu',
              style: { minHeight: '36px', padding: '2px 12px', alignSelf: 'flex-start', fontSize: '0.84rem' },
              onClick: () => ns.audio.speak({ audioHash: m.audioHash, text: m.text, allowGemini: !m.audioHash })
            }, [mdIcon('volume_up', 16), el('span', { text: 'سنیں' })])
          ])
        ),
        gameState.chatThinking ? el('div', { className: 'chat-bubble bot urdu', text: '🦜 مٹھو سوچ رہا ہے…' }) : null
      ]),

      form
    ]);
  }

  function renderPracticeHub(container, rerender) {
    const wrap = el('div', { className: 'section-stack' });
    wrap.appendChild(
      el('div', { className: 'subtabs' }, [
        el('button', {
          type: 'button',
          className: `subtab-btn urdu${ns.state.practiceTab === 0 ? ' active' : ''}`,
          onClick: () => { ns.state.practiceTab = 0; rerender(); }
        }, [mdIcon('quiz', 18), el('span', { text: 'کھیل اور مشق' })]),
        el('button', {
          type: 'button',
          className: `subtab-btn urdu${ns.state.practiceTab === 1 ? ' active' : ''}`,
          onClick: () => { ns.state.practiceTab = 1; rerender(); }
        }, [mdIcon('chat', 18), el('span', { text: 'گپ شپ' })])
      ])
    );

    if (ns.state.practiceTab === 0) {
      wrap.appendChild(
        el('div', { className: 'chip-row' }, QUIZ_MODES.map((m) =>
          el('button', {
            type: 'button',
            className: `pill-chip urdu${ns.state.quizMode === m.id ? ' active' : ''}`,
            text: `${m.emoji} ${m.label}`,
            onClick: () => { selectQuizMode(m.id); rerender(); }
          })
        ))
      );
      wrap.appendChild(renderActiveGame(rerender));
    } else {
      wrap.appendChild(renderGupShup(rerender));
    }
    container.appendChild(wrap);
  }

  ns.games = {
    renderPracticeHub,
    selectQuizMode
  };
})(window.Qaida);
