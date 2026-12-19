# Bundled Offline Urdu Qaida Audio Generator

Generate all static Urdu Qaida sounds **once** using your own Gemini API key (`Aoede` voice) and bundle them directly inside the app so letters, words, sentences, stories, games, and `"شاباش!"` play **instantly (0 ms, offline, 0 tokens)** while **Gup Shup chat** continues to use live Gemini.

## Prerequisites
- **Python 3.9+** (uses only standard library — no `pip install` needed)
- **ffmpeg** (compresses clips to tiny `.m4a` AAC 32 kbps files)
  - macOS: `brew install ffmpeg`
  - Windows: `winget install ffmpeg`
  - Ubuntu/Debian: `sudo apt install ffmpeg`
- Your own **Gemini API key** (never commit it to Git)

## How to Generate the Sounds

### 1. Set your API key in your terminal (temporary, not saved to files)
- **macOS / Linux:**
  ```bash
  export GEMINI_API_KEY="YOUR_GEMINI_API_KEY"
  ```
- **Windows (PowerShell):**
  ```powershell
  $env:GEMINI_API_KEY="YOUR_GEMINI_API_KEY"
  ```

### 2. Preview what will be generated (0 API calls)
```bash
python3 scripts/generate_qaida_audio.py --dry-run
```

### 3. Test with 5 clips first
```bash
python3 scripts/generate_qaida_audio.py --limit 5
```

### 4. Generate the Entire Qaida Library (Recommended: Batch API)
Use `--batch` to submit **all remaining clips in one Gemini Batch API job** — **50% cheaper** and bypasses the 100 requests/day synchronous limit with exact 1-to-1 clip matching:
```bash
python3 scripts/generate_qaida_audio.py --batch
```
*(You can safely press `Ctrl+C` or pass `--batch-no-wait` after submitting, then run `python3 scripts/generate_qaida_audio.py --batch-resume` later to download, clean, and encode every clip automatically.)*

Or generate smaller synchronous batches by category (e.g., praise & letters):
```bash
python3 scripts/generate_qaida_audio.py --category praise --category letters
```

*(Optional flags: `--model gemini-3.8-flash-lite-tts` for the Lite TTS pool, `--format ogg` for Opus 24 kbps, `--format wav` if you don't have ffmpeg, `--force` to overwrite existing clips.)*

### 5. Push Back to GitHub & Sync
All files are written automatically to:
```text
app/src/main/assets/qaida_audio/<sha256-hash>.m4a
```
Commit and push `app/src/main/assets/qaida_audio/` (and `scripts/qaida_audio_manifest.json` if refreshed) to GitHub — **never** commit your API key — then sync back in AI Studio or rebuild in Android Studio. The app automatically plays bundled clips **first** (0 ms, 0 tokens, offline), then disk/memory cache, and keeps live Gemini for **Gup Shup chat** and any unbundled phrases.

## Updating Later When New Lessons Are Added

Whenever you extend the Urdu curriculum and pull the latest changes from GitHub locally:

1. **Refresh the manifest** (`scripts/qaida_audio_manifest.json`):
   - **Inside Android Studio (Windows, macOS, or Linux):** Open `app/src/test/java/com/example/QaidaAudioManifestExporterTest.kt` and click the green **Run (▶)** button next to the class (uses Android Studio's built-in Gradle — no separate Gradle install needed).
   - **Or on macOS / Linux terminal:** Pass `--refresh` to the Python command below (calls `./gradlew` automatically).
2. **Generate only the new or changed clips** (existing `.m4a` files are skipped automatically):
   ```bash
   export GEMINI_API_KEY="YOUR_GEMINI_API_KEY"
   python3 scripts/generate_qaida_audio.py --prune
   ```
   *(On Windows PowerShell, set the key with `$env:GEMINI_API_KEY="YOUR_GEMINI_API_KEY"` instead of `export`.)*
- `--prune` deletes old audio files whose phrases were removed or edited.

