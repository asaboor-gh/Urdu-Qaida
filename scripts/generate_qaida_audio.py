#!/usr/bin/env python3
"""
One-time generator for Urdu Qaida bundled Gemini TTS audio clips.

Reads scripts/qaida_audio_manifest.json (exported directly from the Kotlin curriculum
using the exact same UrduPronunciationHelper + SHA-256 key function as the app) and
synthesizes compressed .m4a (AAC 32 kbps, 24 kHz mono) clips into:
    app/src/main/assets/qaida_audio/<hash>.m4a

Usage:
    export GEMINI_API_KEY="YOUR_OWN_KEY"
    python3 scripts/generate_qaida_audio.py --limit 5      # quick test first
    python3 scripts/generate_qaida_audio.py                # generate all remaining clips

Resumable: existing non-empty output files (in any supported audio format) are
automatically skipped unless --force is passed.
No API key is ever hardcoded or written to disk by this script.
"""

from __future__ import annotations

import argparse
import base64
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import time
import urllib.error
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DEFAULT_MANIFEST = ROOT / "scripts" / "qaida_audio_manifest.json"
DEFAULT_OUTPUT_DIR = ROOT / "app" / "src" / "main" / "assets" / "qaida_audio"
DEFAULT_MODEL = "gemini-3.8-flash-tts"
DEFAULT_VOICE = "Aoede"
SUPPORTED_EXTS = (".m4a", ".ogg", ".mp3", ".wav")
RATE_RE = re.compile(r"rate=(\d+)")
RETRY_SECONDS_RE = re.compile(r"(?:retry\s+in\s+|\"retryDelay\"\s*:\s*\")(\d+(?:\.\d+)?)s", re.IGNORECASE)


class QuotaExhaustedError(RuntimeError):
    """Raised when the API key has exhausted its daily or plan quota."""


def parse_http_429(err_body: str) -> tuple[bool, float | None, str]:
    """
    Inspect a Gemini HTTP 429 JSON error body.
    Returns (is_hard_quota, retry_after_seconds, readable_message).
    """
    message = err_body.strip()
    retry_after: float | None = None
    is_hard_quota = False
    quota_ids: list[str] = []

    try:
        parsed = json.loads(err_body)
        err_obj = parsed.get("error") if isinstance(parsed, dict) else None
        if isinstance(err_obj, dict):
            message = str(err_obj.get("message") or message).strip()
            details = err_obj.get("details") or []
            for detail in details:
                if not isinstance(detail, dict):
                    continue
                if "retryDelay" in detail:
                    m = re.match(r"(\d+(?:\.\d+)?)s", str(detail["retryDelay"]).strip())
                    if m:
                        retry_after = float(m.group(1))
                for violation in detail.get("violations") or []:
                    if isinstance(violation, dict):
                        qid = str(violation.get("quotaId") or "")
                        if qid:
                            quota_ids.append(qid)
                        if "PerDay" in qid or "Daily" in qid:
                            is_hard_quota = True
    except Exception:
        pass

    if retry_after is None:
        m = RETRY_SECONDS_RE.search(err_body)
        if m:
            retry_after = float(m.group(1))

    lower_msg = message.lower()
    if "limit: 0" in lower_msg or "per day" in lower_msg or "free_tier" in " ".join(quota_ids).lower():
        if retry_after is None or retry_after > 120:
            is_hard_quota = True
    if "exceeded your current quota" in lower_msg and (retry_after is None or retry_after > 120):
        is_hard_quota = True

    summary = message.splitlines()[0] if message else "HTTP 429 quota/rate limit exceeded"
    if quota_ids:
        summary = f"{summary} [{', '.join(quota_ids)}]"
    return is_hard_quota, retry_after, summary


def synthesize_pcm(
    api_key: str,
    model: str,
    voice: str,
    vocalized_urdu: str,
    timeout_s: int = 35,
    max_retries: int = 3,
) -> tuple[bytes, int]:
    url = f"https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent"
    payload = {
        "contents": [
            {
                "parts": [
                    {
                        "text": vocalized_urdu
                    }
                ]
            }
        ],
        "generationConfig": {
            "responseModalities": ["AUDIO"],
            "speechConfig": {
                "voiceConfig": {
                    "prebuiltVoiceConfig": {
                        "voiceName": voice,
                    }
                }
            },
        },
    }
    data = json.dumps(payload, ensure_ascii=False).encode("utf-8")

    for attempt in range(max_retries + 1):
        req = urllib.request.Request(
            url,
            data=data,
            method="POST",
            headers={
                "Content-Type": "application/json; charset=UTF-8",
                "x-goog-api-key": api_key,
            },
        )
        try:
            with urllib.request.urlopen(req, timeout=timeout_s) as resp:
                raw = json.loads(resp.read().decode("utf-8"))
        except urllib.error.HTTPError as err:
            err_body = err.read().decode("utf-8", errors="replace")
            if err.code == 429:
                is_hard_quota, retry_after, summary = parse_http_429(err_body)
                if is_hard_quota:
                    raise QuotaExhaustedError(summary) from err
                if attempt < max_retries:
                    wait_s = (retry_after + 2.0) if retry_after is not None else min(65.0, 12.0 * (2 ** attempt))
                    print(f"\n  [rate limit {attempt + 1}/{max_retries}] waiting {wait_s:.0f}s...", end=" ", flush=True)
                    time.sleep(wait_s)
                    continue
                raise QuotaExhaustedError(summary) from err
            if err.code in (500, 502, 503, 504) and attempt < max_retries:
                backoff = min(20.0, 2.0 * (2 ** attempt))
                print(f"\n  [retry {attempt + 1}/{max_retries}] HTTP {err.code} — waiting {backoff:.0f}s...", end=" ", flush=True)
                time.sleep(backoff)
                continue
            raise RuntimeError(f"HTTP {err.code}: {err_body[:300]}") from err
        except Exception as err:
            if attempt < max_retries:
                backoff = min(12.0, 1.5 * (2 ** attempt))
                print(f"\n  [retry {attempt + 1}/{max_retries}] {err} — waiting {backoff:.1f}s...", end=" ", flush=True)
                time.sleep(backoff)
                continue
            raise

        candidates = raw.get("candidates") or []
        parts = (((candidates[0] if candidates else {}).get("content") or {}).get("parts")) or []
        for part in parts:
            inline = part.get("inlineData")
            if inline and inline.get("data"):
                pcm = base64.b64decode(inline["data"])
                mime = inline.get("mimeType", "")
                match = RATE_RE.search(mime)
                sample_rate = int(match.group(1)) if match else 24000
                if pcm:
                    return pcm, sample_rate

        if attempt < max_retries:
            time.sleep(1.5)
            continue
        raise RuntimeError("Empty audio response from Gemini TTS")

    raise RuntimeError("Exceeded retry limit")


def clean_tts_pcm(pcm: bytes, sample_rate: int) -> tuple[bytes, bool]:
    """
    Remove neural TTS end-of-sequence FM-radio static bursts (full-scale clipping /
    broadband noise at the very end of a clip) and apply gentle anti-click edge fades.
    Returns (cleaned_pcm_bytes, trimmed_static_burst).
    """
    import array
    import math

    even_len = len(pcm) & ~1
    if even_len < 4:
        return pcm[:even_len], False

    samples = array.array("h")
    samples.frombytes(pcm[:even_len])
    if sys.byteorder != "little":
        samples.byteswap()

    n = len(samples)
    trimmed_burst = False

    # Inspect the last 0.65s in 15ms frames for trailing EOS clipping/static bursts.
    frame_len = max(1, int(sample_rate * 0.015))
    tail_samples = min(int(sample_rate * 0.65), int(n * 0.40))
    if tail_samples >= frame_len * 3 and n >= int(sample_rate * 0.25):
        start_idx = n - tail_samples
        frames = []
        for pos in range(start_idx, n, frame_len):
            end = min(n, pos + frame_len)
            seg = samples[pos:end]
            seg_len = len(seg)
            if seg_len < 8:
                continue
            sq_sum = 0
            clipped = 0
            crossings = 0
            prev = seg[0]
            for s in seg:
                sq_sum += s * s
                if s >= 30000 or s <= -30000:
                    clipped += 1
                if (prev >= 0) != (s >= 0):
                    crossings += 1
                prev = s
            rms = math.sqrt(sq_sum / seg_len)
            zcr = crossings / max(1, seg_len - 1)
            is_glitch = (clipped >= 3) or (rms >= 10500.0 and zcr >= 0.20)
            frames.append((pos, rms, is_glitch))

        # Walk backwards from EOF: a trailing static burst can contain brief 15-45ms
        # amplitude dips, so only stop once we see >= 60ms (4 frames) of clean speech.
        glitch_start_fi = None
        clean_speech_run = 0
        for fi in range(len(frames) - 1, -1, -1):
            _, rms, is_glitch = frames[fi]
            if is_glitch:
                glitch_start_fi = fi
                clean_speech_run = 0
            elif rms >= 1500.0:
                clean_speech_run += 1
                if clean_speech_run >= 4:
                    break
            else:
                clean_speech_run = 0

        if glitch_start_fi is not None:
            # Step back to the quiet valley immediately before the static burst (up to ~150ms)
            cut_fi = glitch_start_fi
            best_rms = frames[cut_fi][1]
            for back in range(1, min(11, glitch_start_fi + 1)):
                cand_rms = frames[glitch_start_fi - back][1]
                if cand_rms < best_rms:
                    best_rms = cand_rms
                    cut_fi = glitch_start_fi - back
                if cand_rms < 450.0:
                    break
            cut_sample = frames[cut_fi][0]
            if cut_sample >= int(sample_rate * 0.15):
                del samples[cut_sample:]
                n = len(samples)
                trimmed_burst = True

    # Apply 5ms cosine fade-in and 15ms cosine fade-out to prevent edge pops/clicks.
    fade_in = min(int(sample_rate * 0.005), n // 4)
    for i in range(fade_in):
        gain = 0.5 * (1.0 - math.cos(math.pi * i / fade_in))
        samples[i] = int(round(samples[i] * gain))

    fade_out = min(int(sample_rate * 0.015), n // 4)
    for i in range(fade_out):
        gain = 0.5 * (1.0 - math.cos(math.pi * i / fade_out))
        idx = n - 1 - i
        samples[idx] = int(round(samples[idx] * gain))

    if sys.byteorder != "little":
        samples.byteswap()
    return samples.tobytes(), trimmed_burst


def write_wav_file(path: Path, pcm: bytes, sample_rate: int) -> None:
    import wave

    with wave.open(str(path), "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(sample_rate)
        wf.writeframes(pcm)


def encode_audio(pcm: bytes, sample_rate: int, out_path: Path, fmt: str) -> None:
    out_path.parent.mkdir(parents=True, exist_ok=True)
    tmp_out = out_path.with_suffix(out_path.suffix + ".tmp")

    if fmt == "wav":
        write_wav_file(tmp_out, pcm, sample_rate)
        tmp_out.replace(out_path)
        return

    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tf:
        tmp_wav = Path(tf.name)
    try:
        write_wav_file(tmp_wav, pcm, sample_rate)
        if fmt == "m4a":
            cmd = [
                "ffmpeg", "-y", "-loglevel", "error",
                "-i", str(tmp_wav),
                "-ac", "1", "-ar", "24000",
                "-c:a", "aac", "-b:a", "32k",
                "-movflags", "+faststart",
                "-f", "ipod",
                str(tmp_out),
            ]
        elif fmt == "ogg":
            cmd = [
                "ffmpeg", "-y", "-loglevel", "error",
                "-i", str(tmp_wav),
                "-ac", "1", "-ar", "24000",
                "-c:a", "libopus", "-b:a", "24k",
                "-f", "ogg",
                str(tmp_out),
            ]
        else:
            raise ValueError(f"Unsupported format: {fmt}")

        subprocess.run(cmd, check=True)
        tmp_out.replace(out_path)
    finally:
        tmp_wav.unlink(missing_ok=True)
        tmp_out.unlink(missing_ok=True)


def find_existing_clip(out_dir: Path, clip_hash: str) -> Path | None:
    """Return an existing non-empty bundled clip in any supported format, if present."""
    for ext in SUPPORTED_EXTS:
        candidate = out_dir / f"{clip_hash}{ext}"
        if candidate.exists() and candidate.stat().st_size > 128:
            return candidate
    return None


def refresh_manifest_via_gradle() -> bool:
    gradlew = ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew")
    if not gradlew.exists():
        print(f"WARNING: Gradle wrapper not found at {gradlew}; using existing manifest.", file=sys.stderr)
        return False
    cmd = [
        str(gradlew),
        ":app:testDebugUnitTest",
        "--tests",
        "com.example.QaidaAudioManifestExporterTest",
    ]
    print("Refreshing manifest from Kotlin curriculum via Gradle...")
    res = subprocess.run(cmd, cwd=str(ROOT))
    if res.returncode != 0:
        print("WARNING: Gradle manifest refresh failed; continuing with existing manifest.", file=sys.stderr)
        return False
    return True


def main() -> int:
    parser = argparse.ArgumentParser(description="Generate bundled Gemini Urdu Qaida audio clips.")
    parser.add_argument("--manifest", type=Path, default=DEFAULT_MANIFEST)
    parser.add_argument("--out", type=Path, default=DEFAULT_OUTPUT_DIR)
    parser.add_argument(
        "--model",
        default=DEFAULT_MODEL,
        help=f"Gemini TTS model ID (default: {DEFAULT_MODEL}; fast/cheaper option: gemini-3.8-flash-lite-tts)",
    )
    parser.add_argument("--voice", default=DEFAULT_VOICE)
    parser.add_argument("--format", choices=["m4a", "ogg", "wav"], default="m4a",
                        help="Output format (m4a = AAC 32kbps, universal on Android 7+; ogg = Opus 24kbps)")
    parser.add_argument("--category", action="append", default=None,
                        help="Only generate matching category (repeatable, e.g. --category praise --category letters)")
    parser.add_argument("--limit", type=int, default=0,
                        help="Max number of NEW clips to generate in this run (0 = all)")
    parser.add_argument("--delay", type=float, default=0.5,
                        help="Seconds to pause between API calls to stay polite with rate limits")
    parser.add_argument("--force", action="store_true",
                        help="Re-generate clips even if an audio file already exists for that hash")
    parser.add_argument("--refresh", action="store_true",
                        help="Re-export scripts/qaida_audio_manifest.json from the app curriculum via Gradle first")
    parser.add_argument("--prune", action="store_true",
                        help="Delete audio files in --out whose hash is no longer in the manifest")
    parser.add_argument("--dry-run", action="store_true",
                        help="List what would be generated without calling Gemini")
    args = parser.parse_args()

    if args.refresh:
        refresh_manifest_via_gradle()

    if not args.manifest.exists():
        print(f"ERROR: Manifest not found at {args.manifest}", file=sys.stderr)
        return 1

    if args.format in ("m4a", "ogg") and not shutil.which("ffmpeg"):
        print(
            f"ERROR: ffmpeg is required for --format {args.format}.\n"
            "Install ffmpeg (e.g. 'brew install ffmpeg', 'winget install ffmpeg', or 'sudo apt install ffmpeg'),\n"
            "or run with '--format wav' (larger files, no ffmpeg needed).",
            file=sys.stderr,
        )
        return 1

    manifest = json.loads(args.manifest.read_text(encoding="utf-8"))
    all_entries = manifest.get("entries", [])
    valid_hashes = {e["hash"].lower() for e in all_entries if "hash" in e}

    if args.prune and args.out.exists():
        pruned = 0
        for p in args.out.iterdir():
            if p.is_file() and p.suffix.lower() in SUPPORTED_EXTS:
                if p.stem.lower() not in valid_hashes:
                    if args.dry_run:
                        print(f"  [would prune] {p.name}")
                    else:
                        p.unlink(missing_ok=True)
                    pruned += 1
        print(f"Orphaned clips {'found' if args.dry_run else 'pruned'}: {pruned}")

    entries = all_entries
    if args.category:
        wanted = set(args.category)
        entries = [e for e in entries if e.get("category") in wanted]

    pending = []
    skipped = 0
    for entry in entries:
        out_path = args.out / f"{entry['hash']}.{args.format}"
        existing = None if args.force else find_existing_clip(args.out, entry["hash"])
        if existing is not None:
            skipped += 1
        else:
            pending.append((entry, out_path))

    if args.limit > 0:
        pending = pending[: args.limit]

    print(f"Manifest entries selected: {len(entries)}")
    print(f"Already generated (skipped): {skipped}")
    print(f"To generate now: {len(pending)}  (model={args.model}, voice={args.voice}, format={args.format})")
    print(f"Output directory: {args.out}")

    if args.dry_run:
        for entry, out_path in pending[:15]:
            print(f"  [{entry.get('category', 'general')}] {out_path.name}  <=  {entry['vocalized']}")
        if len(pending) > 15:
            print(f"  ... and {len(pending) - 15} more")
        return 0

    if not pending:
        print("Nothing to do — all selected clips are already generated!")
        return 0

    api_key = os.environ.get("GEMINI_API_KEY", "").strip()
    if not api_key:
        print(
            "ERROR: GEMINI_API_KEY environment variable is not set.\n"
            "Set it in your terminal first (do NOT commit it to Git):\n"
            "  macOS/Linux: export GEMINI_API_KEY=\"your_key\"\n"
            "  PowerShell:  $env:GEMINI_API_KEY=\"your_key\"",
            file=sys.stderr,
        )
        return 1

    generated = 0
    failed = []
    total_bytes = 0
    stopped_by_quota = False
    for idx, (entry, out_path) in enumerate(pending, start=1):
        label = f"[{idx}/{len(pending)}] ({entry.get('category', 'general')}) {entry['vocalized'][:40]}"
        print(f"{label} ... ", end="", flush=True)
        try:
            pcm, sample_rate = synthesize_pcm(api_key, args.model, args.voice, entry["vocalized"])
            pcm, trimmed_burst = clean_tts_pcm(pcm, sample_rate)
            encode_audio(pcm, sample_rate, out_path, args.format)
            size = out_path.stat().st_size
            total_bytes += size
            generated += 1
            note = " [trimmed static tail]" if trimmed_burst else ""
            print(f"OK ({size / 1024:.1f} KB){note}")
        except QuotaExhaustedError as err:
            print(f"STOPPED (Quota exhausted: {err})")
            failed.append((entry["hash"], entry["vocalized"], str(err)))
            stopped_by_quota = True
            break
        except Exception as err:
            print(f"FAILED ({err})")
            failed.append((entry["hash"], entry["vocalized"], str(err)))
        if idx < len(pending) and args.delay > 0:
            time.sleep(args.delay)

    print(f"\nDone! Generated {generated} new clip(s) ({total_bytes / (1024 * 1024):.2f} MB), skipped {skipped}, failed {len(failed)}.")
    if stopped_by_quota:
        print(
            "\nStopped early because your Gemini API key hit its quota or billing limit for this TTS model.\n"
            "What you can do:\n"
            "  1. Check your quota & billing tier at https://aistudio.google.com/rate-limit\n"
            "     (Gemini 3.8 TTS models cost ~$0.20-$0.30 total for all 862 clips once billing is enabled).\n"
            "  2. Or try the lighter TTS model:  --model gemini-3.8-flash-lite-tts\n"
            "  3. Already-generated clips are saved safely — just re-run later to resume from where it stopped."
        )
        return 2
    if failed:
        print("Re-run the same command to retry only the failed clips.")
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
