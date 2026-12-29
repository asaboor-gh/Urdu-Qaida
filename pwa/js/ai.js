/* Urdu Qaida PWA — Kid-Safe Offline Urdu Gup Shup & Client-Side BYOK Gemini Client */

window.Qaida = window.Qaida || {};

(function (ns) {
  const SAFE_REDIRECT_REPLY =
    'آئیے اچھی اور محفوظ باتیں کریں! آپ اُردو حروف، پھل، رنگ، جانور یا ایک پیاری کہانی کے بارے میں پوچھ سکتے ہیں۔';
  const SAFE_PRIVACY_REPLY =
    'بچوں کی حفاظت کے لیے فون نمبر، پتا، ای میل یا پاس ورڈ یہاں نہ لکھیں! آئیے اُردو الفاظ یا کہانی کی بات کریں۔';

  const KID_SAFE_SYSTEM_INSTRUCTION =
    'You are Mithu (مٹھو), a kind, cheerful, strictly child-safe Urdu tutor parrot inside an Urdu Qaida app for children ages 4 to 10. ' +
    'RULES: 1) Always reply ONLY in simple, warm, respectful Urdu (Nastaliq script). Never use Hindi/Devanagari script. ' +
    '2) Keep every reply very short: 2 to 3 simple sentences maximum. ' +
    '3) STRICT KID SAFETY: Never mention violence, weapons, horror, self-harm, drugs, alcohol, romance, adult themes, politics, hate, or bullying. ' +
    '4) PRIVACY: Never ask the child for personal information. ' +
    '5) Never include URLs, websites, or markdown formatting. ' +
    '6) Address plural listeners as بچو/دوستو/لوگو (without trailing ں). ' +
    '7) Use familiar Pakistani/Urdu names (علی، بلال، عمر، عائشہ، سارہ، حنا، زینب، مریم، آمنہ) and proper Urdu grammatical gender agreement.';

  const CHAT_MODELS = [
    'gemini-3.5-flash-lite',
    'gemini-3.8-flash',
    'gemini-2.5-flash',
    'gemini-2.5-flash-lite'
  ];

  const SAFETY_CATEGORIES = [
    'HARM_CATEGORY_HARASSMENT',
    'HARM_CATEGORY_HATE_SPEECH',
    'HARM_CATEGORY_SEXUALLY_EXPLICIT',
    'HARM_CATEGORY_DANGEROUS_CONTENT'
  ];

  const EMAIL_RE = /[A-Za-z0-9._%+\-]+@[A-Za-z0-9.\-]+\.[A-Za-z]{2,}/;
  const PHONE_RE = /(\+?\d[\d\s\-()]{6,}\d)/;
  const URL_RE = /https?:\/\/\S+|www\.\S+/gi;
  const DEVANAGARI_RE = /[\u0900-\u097F]/;

  const UNSAFE_TERMS = [
    'kill', 'murder', 'blood', 'weapon', 'gun', 'knife', 'bomb', 'suicide', 'self-harm',
    'hurt myself', 'drug', 'alcohol', 'beer', 'wine', 'sex', 'nude', 'porn', 'hate',
    'stupid', 'idiot', 'swear', 'curse', 'horror', 'ghost', 'devil',
    'قتل', 'مار دو', 'خون', 'بندوق', 'چاقو', 'بم', 'خودکشی', 'نشہ', 'شراب',
    'گالی', 'بے وقوف', 'خوفناک', 'بھوت', 'چڑیل', 'شیطان', 'مارنا', 'پاس ورڈ'
  ];

  function containsUnsafeTerm(text) {
    const lower = String(text || '').toLowerCase();
    for (const term of UNSAFE_TERMS) {
      const escaped = term.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
      const re = new RegExp(`(?<![\\p{L}\\p{N}\\p{M}])${escaped}(?![\\p{L}\\p{N}\\p{M}])`, 'u');
      if (re.test(lower)) return true;
    }
    return false;
  }

  function checkLocalInputSafety(input) {
    const clean = String(input || '').trim();
    if (!clean) return { safe: true };
    if (EMAIL_RE.test(clean) || PHONE_RE.test(clean)) {
      return { safe: false, reply: SAFE_PRIVACY_REPLY };
    }
    if (containsUnsafeTerm(clean)) {
      return { safe: false, reply: SAFE_REDIRECT_REPLY };
    }
    return { safe: true };
  }

  function checkLocalOutputSafety(output) {
    const clean = String(output || '').trim();
    if (!clean || DEVANAGARI_RE.test(clean) || containsUnsafeTerm(clean)) {
      return { safe: false, reply: SAFE_REDIRECT_REPLY };
    }
    return { safe: true };
  }

  function sanitizeReply(raw) {
    return String(raw || '')
      .replace(URL_RE, '')
      .replace(/[*_`#]+/g, '')
      .replace(/\s+/g, ' ')
      .trim() || SAFE_REDIRECT_REPLY;
  }

  function generateOfflineReply(prompt, cursor = 0) {
    const p = String(prompt || '').trim().toLowerCase();
    if (p.includes('سلام') || p.includes('ہیلو') || p.includes('السلام')) {
      return 'وعلیکم السلام! خوش آمدید۔ آج آپ کون سا اُردو جملہ بول کر مشق کرنا چاہتے ہیں؟';
    }
    if (p.includes('صبح')) {
      return 'صبح بخیر! نیا دن مبارک ہو۔ چلیں پیارے اُردو الفاظ دہرائیں!';
    }
    if (p.includes('اللہ حافظ') || p.includes('خدا حافظ') || p.includes('بائے')) {
      return 'اللہ حافظ! اپنا خیال رکھیں اور کل پھر اُردو پڑھنے آئیے گا۔';
    }
    if (p.includes('کیسی') || p.includes('کیسے') || p.includes('حال')) {
      return 'میں بالکل ٹھیک ہوں، الحمد للہ! آپ سنائیں، آج آپ کا دن کیسا گزرا؟';
    }
    if (p.includes('نام') || p.includes('تعارف') || p.includes('کون')) {
      return 'میرا نام اُردو دوست مٹھو ہے اور میں بچوں کے ساتھ اُردو پڑھنے کی مشق کرتا ہوں!';
    }
    if (p.includes('گنتی') || p.includes('نمبر') || p.includes('ایک') || p.includes('دس')) {
      return 'آئیے مل کر گنیں: ایک، دو، تین، چار، پانچ، چھ، سات، آٹھ، نو، دس! اب خزانے میں ۱۱ تا ۲۰ بھی دیکھیں۔';
    }
    if (p.includes('کہانی') || p.includes('قصہ') || p.includes('کوا')) {
      return 'ایک چھوٹی سی کہانی: ایک پیاسا کوا تھا۔ اُس نے گھڑے میں کنکر ڈالے، پانی اوپر آ گیا اور اُس نے پانی پی لیا! سبق: کوشش سے کامیابی ملتی ہے۔';
    }
    if (p.includes('آم') || p.includes('سیب') || p.includes('پھل') || p.includes('کیلا')) {
      return 'واہ! آم پھلوں کا بادشاہ ہے اور سیب ہمیں صحت مند رکھتا ہے۔ آپ کا پسندیدہ پھل کون سا ہے؟';
    }
    if (p.includes('رنگ') || p.includes('نیلا') || p.includes('لال') || p.includes('ہرا') || p.includes('سبز') || p.includes('پیلا')) {
      return 'آسمان نیلا ہے، گھاس سبز ہے، سورج پیلا ہے اور گلاب لال ہے۔ کتنے خوبصورت رنگ ہیں!';
    }
    if (p.includes('چاند') || p.includes('ستارے') || p.includes('آسمان')) {
      return 'رات کو آسمان پر پیارا چاند اور چمکتے ستارے نظر آتے ہیں! بالکل آپ کی محنت کے ستاروں کی طرح۔';
    }
    if (p.includes('معاف') || p.includes('غلطی')) {
      return 'کوئی بات نہیں! معاف کیجیے کہنا بہت اچھی عادت ہے۔ شاباش!';
    }
    if (p.includes('براہ') || p.includes('مدد')) {
      return 'جی ضرور! کوئی بھی لفظ لکھیں یا بولیں، میں اسے صاف اُردو میں پڑھ کر سنا دوں گا۔';
    }
    if (p.includes('شکریہ') || p.includes('تھینک') || p.includes('جزاک')) {
      return 'خوش آمدید! آپ بہت تمیزدار بچے ہیں۔ شاباش!';
    }
    if (p.includes('ماشاء') || p.includes('شاباش') || p.includes('اچھا')) {
      return 'شاباش! اچھے بچے ہمیشہ پیارے الفاظ بولتے ہیں۔';
    }
    if (p.includes('سچ') || p.includes('آداب')) {
      return 'ہمیشہ سچ بولنا اور بڑوں کا احترام کرنا سب سے اچھا ادب ہے۔';
    }
    if (p.includes('اُردو') || p.includes('اردو') || p.includes('پڑھنا') || p.includes('لکھنا')) {
      return 'مجھے بھی اُردو زبان بہت پسند ہے! لکھنے اور بولنے کی روزانہ مشق سے تلفظ نکھرتا ہے۔';
    }
    const fallbacks = [
      `بہت خوب! آپ نے لکھا: «${prompt}»۔ اسے دوبارہ سن کر اپنے ساتھ دہرائیں!`,
      'شاباش! اُردو میں بولنے کی اچھی کوشش ہے۔ کوئی پھل، رنگ یا سلام والا جملہ بھی آزمائیں!',
      'واہ! کتنا پیارا جملہ ہے۔ اگر آپ صرف اپنا جملہ سننا چاہیں تو «دہرائیں» موڈ دبائیں۔',
      'زبردست! روزانہ تھوڑی سی اُردو پڑھنے اور سننے سے زبان بہت اچھی ہو جاتی ہے۔'
    ];
    return fallbacks[Math.abs(cursor) % fallbacks.length];
  }

  function buildBody(userPrompt, history = [], maxOutputTokens = 220) {
    const contents = [];
    for (const msg of history.slice(-8)) {
      if (!msg.text || msg.id === 'welcome') continue;
      contents.push({
        role: msg.isUser ? 'user' : 'model',
        parts: [{ text: msg.text }]
      });
    }
    contents.push({ role: 'user', parts: [{ text: userPrompt }] });
    return {
      system_instruction: { parts: [{ text: KID_SAFE_SYSTEM_INSTRUCTION }] },
      contents,
      safetySettings: SAFETY_CATEGORIES.map((category) => ({
        category,
        threshold: 'BLOCK_LOW_AND_ABOVE'
      })),
      generationConfig: {
        temperature: 0.6,
        maxOutputTokens
      }
    };
  }

  async function callGemini(apiKey, body) {
    for (const model of CHAT_MODELS) {
      try {
        const res = await fetch(
          `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`,
          {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json',
              'x-goog-api-key': apiKey
            },
            body: JSON.stringify(body)
          }
        );
        if (res.status === 401 || res.status === 403) {
          return { ok: false, invalidKey: true, status: res.status };
        }
        if (res.status === 429) {
          return { ok: false, quota: true, status: 429 };
        }
        if (!res.ok) continue;
        const json = await res.json();
        if (json?.promptFeedback?.blockReason) {
          return { ok: true, blocked: true, model };
        }
        const cand = json?.candidates?.[0];
        if (!cand) continue;
        if (['SAFETY', 'PROHIBITED_CONTENT', 'BLOCKLIST'].includes(cand.finishReason)) {
          return { ok: true, blocked: true, model };
        }
        const text = (cand.content?.parts || []).map((p) => p.text || '').join(' ').trim();
        if (text) return { ok: true, text, model };
      } catch {
        return { ok: false, network: true };
      }
    }
    return { ok: false };
  }

  async function validateApiKey(apiKey) {
    const clean = ns.util.sanitizeApiKey(apiKey);
    if (!clean || clean.length < 20) {
      return { ok: false, message: 'Please paste a complete Gemini API key.' };
    }
    const res = await callGemini(clean, buildBody('سلام', [], 24));
    if (res.ok) {
      return { ok: true, message: `Verified (${res.model}). Kid-safe AI features are active.` };
    }
    if (res.invalidKey) {
      return { ok: false, message: 'Google Gemini rejected this API key (unauthorized).' };
    }
    if (res.quota) {
      return { ok: false, message: 'This API key quota is exhausted right now.' };
    }
    if (res.network) {
      return { ok: false, message: 'Could not reach Gemini. Check your internet connection.' };
    }
    return { ok: false, message: 'Verification failed. Please double-check the API key.' };
  }

  async function sendKidSafeChat(userPrompt, history = []) {
    const check = checkLocalInputSafety(userPrompt);
    if (!check.safe) {
      return { safetyBlocked: true, text: check.reply };
    }
    const key = ns.util.getApiKey();
    if (!key) {
      return { offline: true, text: generateOfflineReply(userPrompt, history.length) };
    }
    const res = await callGemini(key, buildBody(userPrompt, history, 220));
    if (res.ok && res.blocked) {
      return { safetyBlocked: true, text: SAFE_REDIRECT_REPLY };
    }
    if (res.ok && res.text) {
      const outCheck = checkLocalOutputSafety(res.text);
      if (!outCheck.safe) return { safetyBlocked: true, text: outCheck.reply };
      return { offline: false, text: sanitizeReply(res.text), model: res.model };
    }
    return {
      offline: true,
      notice: res.quota
        ? 'Gemini کوٹہ ختم ہو گیا — آف لائن مٹھو جواب دے رہا ہے۔'
        : 'انٹرنیٹ یا Gemini دستیاب نہیں — آف لائن مٹھو جواب دے رہا ہے۔',
      text: generateOfflineReply(userPrompt, history.length)
    };
  }

  function extractJson(raw) {
    const cleaned = String(raw || '').replace(/```json/gi, '').replace(/```/g, '').trim();
    const s = cleaned.indexOf('{');
    const e = cleaned.lastIndexOf('}');
    if (s < 0 || e <= s) return null;
    try {
      return JSON.parse(cleaned.slice(s, e + 1));
    } catch {
      return null;
    }
  }

  async function generateDailyWord(avoidWords = []) {
    const key = ns.util.getApiKey();
    if (!key) return null;
    const avoid = avoidWords.slice(-10).join('، ');
    const prompt =
      'Generate ONE fresh, cheerful, child-safe Urdu Qaida vocabulary word (common object/animal/fruit/nature with an exact Unicode emoji, avoid person names or pomegranate) for kids ages 4-10. ' +
      (avoid ? `Avoid: ${avoid}. ` : '') +
      'Return ONLY raw JSON: {"letter":"first Urdu letter","word":"clean Urdu word","ttsUrdu":"Urdu word with short-vowel diacritics, NO sukun","english":"1-2 word meaning","roman":"Roman Urdu","emoji":"single emoji"}.';
    const res = await callGemini(key, buildBody(prompt, [], 180));
    if (!res.ok || !res.text) return null;
    const obj = extractJson(res.text);
    if (!obj || !obj.word || !checkLocalOutputSafety(obj.word).safe) return null;
    return {
      letterChar: String(obj.letter || obj.word[0]).trim(),
      wordUrdu: sanitizeReply(obj.word),
      ttsUrdu: sanitizeReply(obj.ttsUrdu || obj.word),
      english: String(obj.english || '').trim(),
      roman: String(obj.roman || '').trim(),
      emoji: String(obj.emoji || '✨').trim()
    };
  }

  async function generateDailySentence(avoidSentences = []) {
    const key = ns.util.getApiKey();
    if (!key) return null;
    const avoid = avoidSentences.slice(-6).join(' | ');
    const prompt =
      'Generate ONE short, cheerful, child-safe Urdu sentence (4 to 7 easy everyday words) for kids ages 4-10. ' +
      'Use only familiar Pakistani/Urdu names (علی، بلال، عائشہ، سارہ، زینب، مریم) and accurate Urdu gender agreement. ' +
      (avoid ? `Avoid: ${avoid}. ` : '') +
      'Return ONLY raw JSON: {"urdu":"Urdu sentence ending with ۔","ttsUrdu":"same with short-vowel diacritics, NO sukun","english":"English translation","roman":"Roman Urdu","emoji":"single emoji"}.';
    const res = await callGemini(key, buildBody(prompt, [], 220));
    if (!res.ok || !res.text) return null;
    const obj = extractJson(res.text);
    if (!obj || !obj.urdu || !checkLocalOutputSafety(obj.urdu).safe) return null;
    const urdu = sanitizeReply(obj.urdu);
    return {
      id: `ai_${Date.now()}`,
      sentenceUrdu: urdu,
      sentenceAerab: sanitizeReply(obj.ttsUrdu || urdu),
      ttsUrdu: sanitizeReply(obj.ttsUrdu || urdu),
      english: String(obj.english || '').trim(),
      roman: String(obj.roman || '').trim(),
      emoji: String(obj.emoji || '✨').trim(),
      audioHash: '',
      words: urdu.replace(/۔/g, '').split(/\s+/).filter(Boolean).map((w) => ({ text: w, aerab: w, audioHash: '' }))
    };
  }

  ns.ai = {
    checkLocalInputSafety,
    checkLocalOutputSafety,
    generateOfflineReply,
    validateApiKey,
    sendKidSafeChat,
    generateDailyWord,
    generateDailySentence
  };
})(window.Qaida);
