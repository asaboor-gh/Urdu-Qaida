#!/usr/bin/env python3
"""
Zero-dependency bundler for the Urdu Qaida (اُردو قاعدہ) Offline Companion PWA.

Assembles `pwa_dist/` directly from:
  - `pwa/` (HTML, CSS, JS, Service Worker, manifest, single-source `data/app_data.json`)
  - `app/src/main/res/font/` (`mehr_nastaliq_web.ttf`, `nunito.ttf`)
  - `app/src/main/res/drawable-nodpi/` & `mipmap-xxxhdpi/` (hero banner, star garden, launcher icons)
  - `app/src/main/res/drawable/ic_pomegranate.xml` (converted to clean SVG)
  - `app/src/main/assets/qaida_audio/*.m4a` (all pre-generated offline Urdu audio clips)

Writes `.nojekyll`, generates `data/assets_manifest.json` for one-tap offline caching,
and validates manifest JSON plus all local asset references.
"""

from __future__ import annotations

import argparse
import json
import re
import shutil
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PWA_SRC = ROOT / "pwa"
ANDROID_MAIN = ROOT / "app" / "src" / "main"


def convert_android_vector_to_svg(xml_path: Path, svg_out: Path) -> None:
    tree = ET.parse(xml_path)
    root = tree.getroot()
    ns_android = "{http://schemas.android.com/apk/res/android}"
    vw = root.attrib.get(f"{ns_android}viewportWidth", "48")
    vh = root.attrib.get(f"{ns_android}viewportHeight", "48")

    lines = [
        f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {vw} {vh}" width="{vw}" height="{vh}">'
    ]
    for elem in root.iter():
        if elem.tag.endswith("path"):
            d = elem.attrib.get(f"{ns_android}pathData")
            fill = elem.attrib.get(f"{ns_android}fillColor", "none")
            stroke = elem.attrib.get(f"{ns_android}strokeColor")
            stroke_w = elem.attrib.get(f"{ns_android}strokeWidth")
            if not d:
                continue
            attrs = [f'd="{d}"', f'fill="{fill}"']
            if stroke:
                attrs.append(f'stroke="{stroke}"')
            if stroke_w:
                attrs.append(f'stroke-width="{stroke_w}"')
            lines.append("  <path " + " ".join(attrs) + " />")
    lines.append("</svg>\n")
    svg_out.parent.mkdir(parents=True, exist_ok=True)
    svg_out.write_text("\n".join(lines), encoding="utf-8")


def copy_file(src: Path, dst: Path) -> None:
    if not src.exists():
        raise FileNotFoundError(f"Missing required source asset: {src}")
    dst.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(src, dst)


def validate_output(out_dir: Path) -> None:
    # 1. Validate JSON files
    manifest_path = out_dir / "manifest.webmanifest"
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    if not manifest.get("name") or not manifest.get("icons"):
        raise ValueError("manifest.webmanifest missing required name or icons")

    app_data_path = out_dir / "data" / "app_data.json"
    app_data = json.loads(app_data_path.read_text(encoding="utf-8"))
    if len(app_data.get("letters", [])) < 38:
        raise ValueError("app_data.json missing Urdu letters; run PwaDataExporterTest first")

    # 2. Verify every icon in manifest.webmanifest exists
    for icon in manifest["icons"]:
        rel = icon["src"].split("?")[0].lstrip("./")
        if not (out_dir / rel).exists():
            raise FileNotFoundError(f"Broken manifest icon reference: {icon['src']}")

    # 3. Verify every local href/src in index.html exists
    html = (out_dir / "index.html").read_text(encoding="utf-8")
    refs = re.findall(r'(?:href|src)="(\./[^"]+)"', html)
    for ref in refs:
        rel = ref.split("?")[0].lstrip("./")
        if not (out_dir / rel).exists():
            raise FileNotFoundError(f"Broken local reference in index.html: {ref}")

    # 4. Verify .nojekyll exists
    if not (out_dir / ".nojekyll").exists():
        raise FileNotFoundError("Missing .nojekyll in output directory")


def build_pwa(out_dir: Path) -> None:
    if not (PWA_SRC / "data" / "app_data.json").exists():
        raise FileNotFoundError(
            "pwa/data/app_data.json not found. Run `./gradlew :app:testDebugUnitTest --tests com.example.PwaDataExporterTest` first."
        )

    if out_dir.exists():
        shutil.rmtree(out_dir)
    shutil.copytree(PWA_SRC, out_dir)

    # Shared Fonts
    copy_file(ANDROID_MAIN / "res" / "font" / "mehr_nastaliq_web.ttf", out_dir / "fonts" / "mehr_nastaliq_web.ttf")
    copy_file(ANDROID_MAIN / "res" / "font" / "nunito.ttf", out_dir / "fonts" / "nunito.ttf")

    # Shared Images & Icons
    copy_file(
        ANDROID_MAIN / "res" / "drawable-nodpi" / "img_qaida_hero_1797532212397.jpg",
        out_dir / "assets" / "img_qaida_hero.jpg",
    )
    copy_file(
        ANDROID_MAIN / "res" / "drawable-nodpi" / "img_star_garden_1797532211750.jpg",
        out_dir / "assets" / "img_star_garden.jpg",
    )
    copy_file(
        ANDROID_MAIN / "res" / "mipmap-xxxhdpi" / "ic_launcher.png",
        out_dir / "icons" / "icon-192.png",
    )
    copy_file(
        ANDROID_MAIN / "res" / "drawable-nodpi" / "ic_qaida_launcher_art_1797532210139.jpg",
        out_dir / "icons" / "icon-512.jpg",
    )

    # Convert Android vector pomegranate drawable to SVG
    convert_android_vector_to_svg(
        ANDROID_MAIN / "res" / "drawable" / "ic_pomegranate.xml",
        out_dir / "assets" / "ic_pomegranate.svg",
    )

    # Copy all bundled offline .m4a audio clips
    audio_src_dir = ANDROID_MAIN / "assets" / "qaida_audio"
    audio_dst_dir = out_dir / "audio"
    audio_dst_dir.mkdir(parents=True, exist_ok=True)
    audio_count = 0
    if audio_src_dir.exists():
        for clip in sorted(audio_src_dir.glob("*.m4a")):
            shutil.copy2(clip, audio_dst_dir / clip.name)
            audio_count += 1

    # Write .nojekyll for GitHub Pages
    (out_dir / ".nojekyll").write_text("", encoding="utf-8")

    # Generate assets_manifest.json for one-tap Save Offline
    manifest_files: list[str] = []
    total_bytes = 0
    for path in sorted(out_dir.rglob("*")):
        if not path.is_file():
            continue
        rel = path.relative_to(out_dir).as_posix()
        if rel in {".nojekyll", "sw.js", "data/assets_manifest.json"}:
            continue
        manifest_files.append(f"./{rel}")
        total_bytes += path.stat().st_size

    assets_manifest = {
        "version": 1,
        "count": len(manifest_files),
        "audioCount": audio_count,
        "totalBytes": total_bytes,
        "files": manifest_files,
    }
    (out_dir / "data" / "assets_manifest.json").write_text(
        json.dumps(assets_manifest, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )

    validate_output(out_dir)
    print(
        f"Built PWA into {out_dir} ({len(manifest_files)} assets, {audio_count} audio clips, {total_bytes / (1024 * 1024):.1f} MB)"
    )


def main() -> int:
    parser = argparse.ArgumentParser(description="Assemble Urdu Qaida offline PWA bundle.")
    parser.add_argument(
        "--out",
        default=str(ROOT / "pwa_dist"),
        help="Output directory for assembled PWA (default: pwa_dist)",
    )
    args = parser.parse_args()
    build_pwa(Path(args.out).resolve())
    return 0


if __name__ == "__main__":
    sys.exit(main())
