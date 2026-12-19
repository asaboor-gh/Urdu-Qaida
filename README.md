# Urdu Qaida (اُردو قاعدہ)

An interactive, RTL-first **Urdu Qaida** Android app built with Kotlin and Jetpack Compose (Material 3) for young learners (Grade 1–2 foundational Urdu curriculum). Features Nastaleeq typography, offline-first phonics and practice, a calligraphy tracing slate, moral stories with comprehension checks, interactive quiz games, a kid-safe **Gup Shup** chat tutor, and PIN-protected parent controls.

## Features

### 1. Home (`گھر`)
- Welcoming Urdu Nastaleeq dashboard featuring **Mithu** the mascot, daily word highlight, star milestones, and quick progress tracking (letters learned, traced letters, and words built).
- Adaptive layout supporting phones, foldables, and tablets (`NavigationBar` on compact screens, `NavigationRail` on expanded screens).

### 2. Letters & Sounds (`حروف`)
- **Alphabet Board (`حروفِ تہجی`)**: Full Urdu letter board and detail cards with phonics audio, initial/medial/final half-shapes, letter families, and Qaida vocabulary words.
- **Sounds (`بھاری، حرکات و عِلّت`)**: Dedicated interactive practice for aspirated *Bhaari* letters (`بھ`, `پھ`, etc.), *Harkaat* (short vowels / diacritics), and long vowels (*Huroof-e-Illat*).

### 3. Reading (`پڑھیں`)
- **Word Building (`جوڑ توڑ`)**: Switch between *Jorh* (join letters to build a word) and *Torh* (break a word into its ordered letters) with hints and audio playback.
- **Sentences (`جملے`)**: Short, vocalized Urdu sentences with English translations (LTR-aligned punctuation) and read-tracking.
- **Moral Stories (`کہانیاں`)**: Multi-line stories with full playback, story morals, and end-of-story comprehension questions with an animated **Shabash (`شاباش!`)** star celebration on correct answers.

### 4. Basics Library (`خزانہ`)
- Contiguous reference library covering Urdu **Counting 1–20**, **Shapes**, **Colors**, **Days of the Week**, **Themed Vocabulary**, **Word Pairs & Rhyme Families**, and **Good Manners (`آداب`)**.

### 5. Practice & Gup Shup (`مشق`)
- **Interactive Games (`کھیل اور مشق`)**: Listen-and-pick quizzes, memory match, category sort, cloze fill-in-the-blank, sentence builder, count-and-pick, and more.
- **Gup Shup (`گپ شپ • بولنے اور لکھنے کی مشق`)**: RTL chat and speaking practice powered offline by a built-in Urdu engine, or optionally upgraded with a parent's own Gemini API key. Includes whole-word kid-safety filtering on inputs and outputs to reduce false positives.

### 6. Calligraphy Tracing Slate (`لکھائی کی تختی`)
- Full-screen slanted *Qalam* (calligraphy nib) and simple marker tracing canvas with optional guide overlays, undo, clear, audio playback, and completion stars.

## Voice, Caching & Offline-First Design

- **Offline Core**: Every lesson, letter, word, sentence, story, game, and tracing activity works completely offline using on-device Android Text-to-Speech (TTS).
- **Exclusive Voice Mode**: Parents choose strictly between **Device TTS** or **Gemini AI Voice** (never both silently burning tokens).
- **Persistent Two-Tier Audio Cache**: When Gemini AI voice is enabled, synthesized clips are cached in memory (24 MB LRU) and persistently on device disk (80 MB LRU under `cacheDir/gemini_tts_cache/`), keeping API usage conservative across app restarts.

## Parent Controls & Security

All parent settings live inside a **PIN-protected** dialog (always rendered LTR English for smooth key/PIN entry):
- **Bring-Your-Own-Key (BYOK) Gemini Setup**: No developer API key is bundled in the app or APK. Parents can optionally enter their own Gemini API key, which is:
  - Encrypted at rest with **Android Keystore (`AES/GCM/NoPadding`)**
  - Excluded from Android cloud backup and device transfer (`backup_rules.xml` & `data_extraction_rules.xml`)
  - Sent exclusively via the `x-goog-api-key` HTTP header (never in URLs or logs)
- **Parent PIN Protection**: 4–8 digit PIN stored as a salted `PBKDF2WithHmacSHA256` hash with attempt limiting and temporary lockout. Biometric authentication support is available where supported by the device.
- **Daily App Screen Timer**: Parents can set a daily foreground usage limit (presets: Off, 15, 30, 45, 60 min), monitor time used, and reset today's timer at any time. When time is up, a calm break screen pauses audio and prompts for parent unlock.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material Design 3 (M3), custom Nastaleeq & Nunito bundled fonts
- **Architecture**: MVVM (`ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`)
- **Navigation**: Jetpack Navigation Compose (5-tab hub + full-screen Tracing Slate)
- **Persistence**: `SharedPreferences` (progress, timer, Android Keystore-encrypted BYOK config) and DataStore Preferences
- **Testing**: JUnit 4, Kotlinx Coroutines Test, Robolectric

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt              # 5-tab adaptive shell, lifecycle timer hook & overlays
├── audio/                       # Gemini BYOK REST client, 2-tier TTS cache, offline Urdu engine, pronunciation & voice recorder
├── data/                        # Curriculum repositories, progress store, daily timer store & encrypted key/PIN store
└── ui/
    ├── QaidaViewModel.kt        # Central state & business logic
    ├── components/              # Gup Shup chat, Parent settings dialog, break overlay, games & RTL helpers
    ├── screens/                 # Home, Letters & Sounds, Reading, Library, Practice & Tracing screens
    └── theme/                   # Material 3 color schemes, typography & shapes
```

## Running Locally

**Prerequisites:** [Android Studio](https://developer.android.com/studio) (AGP 9.x / JDK 11+)

1. Clone this repository and open the root folder in Android Studio.
2. Let Gradle sync project dependencies.
3. Because signing keystores (`debug.keystore`, `*.jks`) are excluded from Git for security, either configure your own debug/release signing config or remove `signingConfig = signingConfigs.getByName("debugConfig")` from `app/build.gradle.kts` when building locally.
4. *(Optional)* No `.env` key is required to run the app. If you want to test Gemini chat or AI voice, add your own Gemini API key inside the app's **Parent Settings** dialog (it stays encrypted on your device).
5. Run on an Android emulator or device (`minSdk 24`, `targetSdk 36`).

### Running Tests

```bash
./gradlew :app:testDebugUnitTest
```

### Bundled Offline Audio (Zero-Latency Static Lessons)

Static Urdu lessons can be pre-generated once with your own Gemini API key and committed into `app/src/main/assets/qaida_audio/` so they play instantly offline with 0 tokens while keeping live Gemini for **Gup Shup chat**:

```bash
export GEMINI_API_KEY="YOUR_GEMINI_API_KEY"
python3 scripts/generate_qaida_audio.py --refresh
```

Existing clips are skipped automatically, so re-running after adding new lessons only generates new or leftover sounds. See [`scripts/README.md`](scripts/README.md) for full details.

## Permissions Used

- `INTERNET` — Used only when a parent explicitly configures their own Gemini API key for Gup Shup chat or Gemini AI voice.
- `RECORD_AUDIO` — Requested at runtime only when a user taps the microphone for voice practice in Gup Shup.
- `USE_BIOMETRIC` — Optional convenience unlock for parent settings.
