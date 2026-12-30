/* Urdu Qaida PWA — Bundled Audio Player, Marimba Chimes, Story Sequencer & BYOK Gemini TTS */

window.Qaida = window.Qaida || {};

(function (ns) {
  const SPEED_RATES = { slow: 0.78, normal: 1.0, fast: 1.22 };
  const MARIMBA_NOTES = [261.63, 293.66, 329.63, 392.0, 440.0, 523.25, 587.33];

  let audioCtx = null;
  let currentAudio = null;
  let currentObjectUrl = null;
  let playbackToken = 0;
  let storyTimer = null;

  function ensureAudioCtx() {
    if (!audioCtx) {
      const Ctx = window.AudioContext || window.webkitAudioContext;
      if (Ctx) audioCtx = new Ctx();
    }
    if (audioCtx && audioCtx.state === 'suspended') {
      audioCtx.resume().catch(() => {});
    }
    return audioCtx;
  }

  function playTone(freq, durationSec = 0.14, gainPeak = 0.12) {
    if (!ns.state.progress.soundEnabled) return;
    const ctx = ensureAudioCtx();
    if (!ctx) return;
    try {
      const now = ctx.currentTime;
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = 'sine';
      osc.frequency.setValueAtTime(freq, now);
      gain.gain.setValueAtTime(0.001, now);
      gain.gain.exponentialRampToValueAtTime(gainPeak, now + 0.015);
      gain.gain.exponentialRampToValueAtTime(0.001, now + durationSec);
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start(now);
      osc.stop(now + durationSec + 0.02);
    } catch {
      // ignore autoplay block
    }
  }

  function playMarimba(index = 0) {
    const freq = MARIMBA_NOTES[Math.abs(index) % MARIMBA_NOTES.length];
    playTone(freq, 0.13, 0.09);
  }

  function playGentleTryAgain() {
    playTone(230, 0.15, 0.09);
    setTimeout(() => playTone(195, 0.18, 0.08), 110);
  }

  function stopAll() {
    playbackToken += 1;
    if (storyTimer) {
      clearTimeout(storyTimer);
      storyTimer = null;
    }
    if (currentAudio) {
      try {
        currentAudio.pause();
        currentAudio.src = '';
      } catch {
        // ignore
      }
      currentAudio = null;
    }
    if (currentObjectUrl) {
      URL.revokeObjectURL(currentObjectUrl);
      currentObjectUrl = null;
    }
    if ('speechSynthesis' in window) {
      try {
        window.speechSynthesis.cancel();
      } catch {
        // ignore
      }
    }
  }

  function currentRate() {
    return SPEED_RATES[ns.state.settings.speed] || 1.0;
  }

  function playUrl(url, token) {
    return new Promise((resolve) => {
      if (token !== playbackToken) {
        resolve(false);
        return;
      }
      const audio = new Audio(url);
      audio.playbackRate = currentRate();
      currentAudio = audio;
      audio.onended = () => {
        if (currentAudio === audio) currentAudio = null;
        resolve(true);
      };
      audio.onerror = () => {
        if (currentAudio === audio) currentAudio = null;
        resolve(false);
      };
      audio.play().catch(() => {
        if (currentAudio === audio) currentAudio = null;
        resolve(false);
      });
    });
  }

  function speakWebSpeech(text, token) {
    return new Promise((resolve) => {
      if (token !== playbackToken || !('speechSynthesis' in window) || !text) {
        resolve(false);
        return;
      }
      try {
        window.speechSynthesis.cancel();
        const utter = new SpeechSynthesisUtterance(text);
        utter.lang = 'ur-PK';
        utter.rate = currentRate();
        const voices = window.speechSynthesis.getVoices();
        const urduVoice = voices.find((v) => v.lang && v.lang.toLowerCase().startsWith('ur'));
        if (urduVoice) utter.voice = urduVoice;
        utter.onend = () => resolve(true);
        utter.onerror = () => resolve(false);
        window.speechSynthesis.speak(utter);
      } catch {
        resolve(false);
      }
    });
  }

  function pcm16ToWav(pcmBytes, sampleRate = 24000) {
    const len = pcmBytes.byteLength;
    const buffer = new ArrayBuffer(44 + len);
    const view = new DataView(buffer);
    const writeStr = (offset, s) => {
      for (let i = 0; i < s.length; i++) view.setUint8(offset + i, s.charCodeAt(i));
    };
    writeStr(0, 'RIFF');
    view.setUint32(4, 36 + len, true);
    writeStr(8, 'WAVE');
    writeStr(12, 'fmt ');
    view.setUint32(16, 16, true);
    view.setUint16(20, 1, true); // PCM
    view.setUint16(22, 1, true); // mono
    view.setUint32(24, sampleRate, true);
    view.setUint32(28, sampleRate * 2, true);
    view.setUint16(32, 2, true);
    view.setUint16(34, 16, true);
    writeStr(36, 'data');
    view.setUint32(40, len, true);
    new Uint8Array(buffer, 44).set(pcmBytes);
    return buffer;
  }

  const BASE_URDU_SPEECH_STYLE =
    "Native Pakistani Urdu (ur-PK) children's teacher voice; warm, calm, clear articulation.";

  function buildUrduSpeechStyle(text) {
    if (!text) return BASE_URDU_SPEECH_STYLE;
    const notes = [];
    if (/پ(?!\u0651?\u06BE)/.test(text)) {
      notes.push('پ is strictly unaspirated bilabial [p] like p in spin with zero puff of air (never English [pʰ] or پھ)');
    }
    const hasTay = /ت(?!\u0651?\u06BE)/.test(text);
    const hasToay = text.includes('ط');
    if (hasTay || hasToay) {
      const tag = [hasTay ? 'ت' : '', hasToay ? 'ط' : ''].filter(Boolean).join('/');
      notes.push(`${tag} is strictly unaspirated soft dental [t̪] with tongue against upper teeth and zero puff of air (never English [tʰ] or تھ)`);
    }
    if (/ٹ(?!\u0651?\u06BE)/.test(text)) {
      notes.push('ٹ is strictly unaspirated retroflex [ʈ] with zero puff of air (never English [tʰ] or ٹھ)');
    }
    if (/ک(?!\u0651?\u06BE)/.test(text)) {
      notes.push('ک is strictly unaspirated velar [k] like k in skin with zero puff of air (never English [kʰ] or کھ)');
    }
    if (/چ(?!\u0651?\u06BE)/.test(text)) {
      notes.push('چ is strictly unaspirated palatal affricate [tʃ] with zero breathiness (never چھ)');
    }
    if (text.includes('ق')) {
      notes.push('ق is unaspirated uvular [q] from the back of the throat (never English [kʰ])');
    }
    if (text.includes('ث')) {
      notes.push('ث is crisp Urdu [s] identical to س (never English th [θ])');
    }
    if (text.includes('ذ')) {
      notes.push('ذ is crisp Urdu [z] identical to ز (never English th [ð])');
    }
    if (notes.length === 0) return BASE_URDU_SPEECH_STYLE;
    if (/[بپتٹجچدڈکگ]\u0651?\u06BE/.test(text)) {
      notes.push('keep clear breathy aspiration only on consonants written with do-chashmi he (ھ)');
    }
    return `${BASE_URDU_SPEECH_STYLE} Strictly native Pakistani Urdu consonants without English aspiration: ${notes.join('; ')}.`;
  }

  function buildGeminiTtsBody(text, model) {
    const supportsMetadata = !String(model).toLowerCase().startsWith('gemini-2.5');
    const part = { text };
    if (supportsMetadata) {
      part.speechMetadata = { style: buildUrduSpeechStyle(text) };
    }
    const speechConfig = {
      voiceConfig: {
        prebuiltVoiceConfig: { voiceName: 'Aoede' }
      }
    };
    if (supportsMetadata) {
      speechConfig.languageCode = 'ur-PK';
    }
    return {
      contents: [{ role: 'user', parts: [part] }],
      generationConfig: {
        responseModalities: ['AUDIO'],
        speechConfig
      }
    };
  }

  async function synthesizeAndCacheGeminiTts(text, token) {
    const key = ns.util.getApiKey();
    if (!key || !ns.state.settings.useGeminiTts) return null;
    const cleanText = text.trim();
    const cacheKey = `tts_v2:${cleanText}`;
    const cached = await ns.util.idbGetClip(cacheKey);
    if (cached && cached.data) {
      return cached.data;
    }
    const ttsModels = [
      'gemini-3.8-flash-lite-tts',
      'gemini-3.8-flash-tts',
      'gemini-2.5-flash-preview-tts'
    ];
    for (const model of ttsModels) {
      if (token !== playbackToken) return null;
      try {
        const res = await fetch(
          `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`,
          {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json',
              'x-goog-api-key': key
            },
            body: JSON.stringify(buildGeminiTtsBody(cleanText, model))
          }
        );
        if (!res.ok) {
          if (res.status === 401 || res.status === 403) return null;
          continue;
        }
        const json = await res.json();
        const parts = json?.candidates?.[0]?.content?.parts || [];
        for (const p of parts) {
          const inline = p.inlineData || p.inline_data;
          if (inline && inline.data) {
            const bin = atob(inline.data);
            const pcm = new Uint8Array(bin.length);
            for (let i = 0; i < bin.length; i++) pcm[i] = bin.charCodeAt(i);
            const rateMatch = /rate=(\d+)/.exec(inline.mimeType || '');
            const rate = rateMatch ? Number(rateMatch[1]) : 24000;
            const wavBuf = pcm16ToWav(pcm, rate);
            await ns.util.idbPutClip(cacheKey, wavBuf);
            return wavBuf;
          }
        }
      } catch {
        // try next model or fall back to browser TTS
      }
    }
    return null;
  }

  /**
   * Primary speech entry point:
   * 1) If audioHash is given, plays bundled `./audio/<hash>.m4a` instantly offline (0 tokens).
   * 2) Otherwise (or if clip missing), uses BYOK Gemini TTS (cached in IndexedDB) when enabled,
   *    falling back cleanly to browser Web Speech API Urdu TTS.
   */
  async function speak({ audioHash = '', text = '', noteIndex = -1, allowGemini = true } = {}) {
    if (!ns.state.progress.soundEnabled) return false;
    stopAll();
    const myToken = playbackToken;
    if (noteIndex >= 0) {
      playMarimba(noteIndex);
    }

    if (audioHash) {
      const ok = await playUrl(`./audio/${audioHash}.m4a`, myToken);
      if (ok || myToken !== playbackToken) return ok;
    }

    if (allowGemini && text && ns.util.getApiKey() && ns.state.settings.useGeminiTts) {
      const wavBuf = await synthesizeAndCacheGeminiTts(text, myToken);
      if (wavBuf && myToken === playbackToken) {
        const blob = new Blob([wavBuf], { type: 'audio/wav' });
        const url = URL.createObjectURL(blob);
        currentObjectUrl = url;
        const ok = await playUrl(url, myToken);
        if (ok || myToken !== playbackToken) return ok;
      }
    }

    if (text && myToken === playbackToken) {
      return speakWebSpeech(text, myToken);
    }
    return false;
  }

  function showShabashToast(message = '🌟 شاباش!') {
    const toast = document.getElementById('shabash-toast');
    if (!toast) return;
    toast.textContent = message;
    toast.classList.remove('hidden');
    clearTimeout(toast._hideTimer);
    toast._hideTimer = setTimeout(() => toast.classList.add('hidden'), 1800);
  }

  async function speakShabash(extraHash = '', toastText = '🌟 شاباش!') {
    showShabashToast(toastText);
    const praise = ns.state.data?.praise?.shabash;
    await speak({
      audioHash: extraHash || praise?.audioHash || '',
      text: praise?.text || 'شاباش!',
      noteIndex: 5,
      allowGemini: false
    });
  }

  async function playStorySequence(story, onLineChange, onFinish) {
    if (!ns.state.progress.soundEnabled) return;
    stopAll();
    const myToken = playbackToken;
    const segments = [
      { idx: -1, hash: story.titleAudioHash, text: story.titleUrdu },
      ...story.lines.map((line, i) => ({ idx: i, hash: line.audioHash, text: line.urdu })),
      { idx: story.lines.length, hash: story.moralAudioHash, text: `کہانی کا سبق: ${story.moralUrdu}` }
    ];

    for (const seg of segments) {
      if (myToken !== playbackToken) return;
      onLineChange(seg.idx);
      let ok = false;
      if (seg.hash) {
        ok = await playUrl(`./audio/${seg.hash}.m4a`, myToken);
      }
      if (!ok && myToken === playbackToken) {
        await speakWebSpeech(seg.text, myToken);
      }
      if (myToken !== playbackToken) return;
      await new Promise((r) => {
        storyTimer = setTimeout(r, 260);
      });
    }
    if (myToken === playbackToken) {
      onFinish();
    }
  }

  ns.audio = {
    playMarimba,
    playGentleTryAgain,
    stopAll,
    speak,
    speakShabash,
    showShabashToast,
    playStorySequence
  };
})(window.Qaida);
