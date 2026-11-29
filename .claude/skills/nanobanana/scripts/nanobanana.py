#!/usr/bin/env python3
"""Nano Banana Pro (Gemini 3 Pro Image) client — text-to-image and image editing.

Standard library only. Auth: GEMINI_API_KEY (or GOOGLE_API_KEY) environment variable.

Examples:
  # Text to image
  python3 nanobanana.py --prompt "A cozy cafe on a rainy night, watercolor" --out cafe.png

  # Edit an existing image (one or more --input images)
  python3 nanobanana.py --input photo.jpg --prompt "Make the sky a sunset" --out sunset.png

  # Aspect ratio / resolution
  python3 nanobanana.py --prompt "..." --aspect-ratio 16:9 --image-size 2K --out wide.png
"""
from __future__ import annotations

import argparse
import base64
import json
import mimetypes
import os
import sys
import urllib.error
import urllib.request
from pathlib import Path

DEFAULT_MODEL = os.environ.get("NANOBANANA_MODEL", "gemini-3-pro-image")
BASE_URL = os.environ.get(
    "NANOBANANA_BASE_URL", "https://generativelanguage.googleapis.com/v1beta"
).rstrip("/")
ASPECT_RATIOS = ["1:1", "2:3", "3:2", "3:4", "4:3", "4:5", "5:4", "9:16", "16:9", "21:9"]
IMAGE_SIZES = ["1K", "2K", "4K"]
EXT_BY_MIME = {"image/png": ".png", "image/jpeg": ".jpg", "image/webp": ".webp"}


def die(msg: str, code: int = 1) -> None:
    print(f"ERROR: {msg}", file=sys.stderr)
    sys.exit(code)


def get_api_key() -> str:
    key = os.environ.get("GEMINI_API_KEY") or os.environ.get("GOOGLE_API_KEY")
    if not key:
        die(
            "GEMINI_API_KEY is not set. Create a key at https://aistudio.google.com/apikey "
            "and export GEMINI_API_KEY=... (never paste it into chat or commit it).",
            2,
        )
    return key


def image_part(path: str) -> dict:
    p = Path(path)
    if not p.is_file():
        die(f"input image not found: {path}")
    mime = mimetypes.guess_type(p.name)[0] or "image/png"
    if not mime.startswith("image/"):
        die(f"not an image file: {path} ({mime})")
    data = base64.b64encode(p.read_bytes()).decode("ascii")
    return {"inline_data": {"mime_type": mime, "data": data}}


def build_request(args: argparse.Namespace) -> dict:
    parts: list[dict] = [image_part(i) for i in args.input]
    parts.append({"text": args.prompt})
    image_config: dict = {}
    if args.aspect_ratio:
        image_config["aspectRatio"] = args.aspect_ratio
    if args.image_size:
        image_config["imageSize"] = args.image_size
    gen_config: dict = {"responseModalities": ["TEXT", "IMAGE"]}
    if image_config:
        gen_config["imageConfig"] = image_config
    body: dict = {"contents": [{"role": "user", "parts": parts}], "generationConfig": gen_config}
    if args.google_search:
        body["tools"] = [{"google_search": {}}]
    return body


def call_api(model: str, body: dict, key: str, timeout: int) -> dict:
    url = f"{BASE_URL}/models/{model}:generateContent"
    req = urllib.request.Request(
        url,
        data=json.dumps(body).encode("utf-8"),
        headers={"Content-Type": "application/json", "x-goog-api-key": key},
        method="POST",
    )
    try:
        with urllib.request.urlopen(req, timeout=timeout) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        detail = e.read().decode("utf-8", "replace")
        try:
            detail = json.loads(detail).get("error", {}).get("message", detail)
        except json.JSONDecodeError:
            pass
        hint = ""
        if e.code == 404:
            hint = " (model not found: try --model gemini-3-pro-image-preview)"
        elif e.code in (401, 403):
            hint = " (check that GEMINI_API_KEY is valid and the API is enabled)"
        elif e.code == 429:
            hint = " (rate limit / quota exceeded: wait and retry, or check billing)"
        die(f"HTTP {e.code}: {detail}{hint}")
    except urllib.error.URLError as e:
        die(f"could not reach {BASE_URL}: {e.reason} (network policy or proxy may block it)")
    return {}  # unreachable


def out_path(base: Path, index: int, total: int, mime: str) -> Path:
    ext = EXT_BY_MIME.get(mime, base.suffix or ".png")
    stem = base.with_suffix("") if base.suffix else base
    name = f"{stem}{ext}" if total == 1 else f"{stem}_{index + 1}{ext}"
    return Path(name)


def save_results(resp: dict, out: Path) -> list[Path]:
    feedback = resp.get("promptFeedback", {})
    if feedback.get("blockReason"):
        die(f"prompt was blocked: {feedback['blockReason']}")
    candidates = resp.get("candidates") or []
    if not candidates:
        die(f"no candidates in response: {json.dumps(resp)[:500]}")

    images: list[dict] = []
    texts: list[str] = []
    for cand in candidates:
        for part in (cand.get("content") or {}).get("parts", []) or []:
            if part.get("thought"):  # interim "thinking" images/text — not the final answer
                continue
            inline = part.get("inlineData") or part.get("inline_data")
            if inline and inline.get("data"):
                images.append(inline)
            elif part.get("text"):
                texts.append(part["text"])

    for t in texts:
        print(f"MODEL_TEXT: {t.strip()}")
    if not images:
        reason = candidates[0].get("finishReason", "unknown")
        die(f"no image returned (finishReason={reason}). Try rephrasing the prompt.")

    out.parent.mkdir(parents=True, exist_ok=True)
    saved = []
    for i, img in enumerate(images):
        mime = img.get("mimeType") or img.get("mime_type") or "image/png"
        path = out_path(out, i, len(images), mime)
        path.write_bytes(base64.b64decode(img["data"]))
        saved.append(path)
        print(f"SAVED: {path}")
    return saved


def main() -> None:
    ap = argparse.ArgumentParser(description="Generate or edit images with Nano Banana Pro")
    ap.add_argument("--prompt", "-p", required=True, help="instruction / description")
    ap.add_argument("--input", "-i", action="append", default=[],
                    help="input image to edit or use as reference (repeatable)")
    ap.add_argument("--out", "-o", default="nanobanana_output.png", help="output file path")
    ap.add_argument("--aspect-ratio", "-a", choices=ASPECT_RATIOS)
    ap.add_argument("--image-size", "-s", choices=IMAGE_SIZES, help="output resolution")
    ap.add_argument("--model", "-m", default=DEFAULT_MODEL)
    ap.add_argument("--google-search", action="store_true",
                    help="ground generation with Google Search (e.g. current events, real data)")
    ap.add_argument("--timeout", type=int, default=300)
    ap.add_argument("--dry-run", action="store_true",
                    help="print the request JSON (image data truncated) without calling the API")
    args = ap.parse_args()

    body = build_request(args)
    if args.dry_run:
        shown = json.loads(json.dumps(body))
        for part in shown["contents"][0]["parts"]:
            if "inline_data" in part:
                part["inline_data"]["data"] = f"<{len(part['inline_data']['data'])} base64 chars>"
        print(json.dumps({"model": args.model, "body": shown}, indent=2, ensure_ascii=False))
        return

    resp = call_api(args.model, body, get_api_key(), args.timeout)
    save_results(resp, Path(args.out))


if __name__ == "__main__":
    main()
