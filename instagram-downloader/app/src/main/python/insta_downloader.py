import json
import re
from yt_dlp import YoutubeDL

_ALLOWED_HOSTS = {"instagram.com", "www.instagram.com", "m.instagram.com"}

def _valid_url(url):
    from urllib.parse import urlparse
    p = urlparse(url)
    return p.scheme == "https" and (p.hostname or "").lower() in _ALLOWED_HOSTS and re.match(r"^/(p|reel|reels|tv)/", p.path or "") is not None

def _format_size(value):
    try:
        n = float(value)
        for unit in ("B", "KB", "MB", "GB"):
            if n < 1024 or unit == "GB":
                return f"{n:.1f} {unit}"
            n /= 1024
    except Exception:
        pass
    return "نامشخص"

def _to_item(info):
    formats = info.get("formats") or []
    candidates = []
    for f in formats:
        u = f.get("url")
        protocol = (f.get("protocol") or "").lower()
        if u and u.startswith("https://") and protocol not in ("m3u8", "m3u8_native", "http_dash_segments", "dash"):
            candidates.append(f)
    if candidates:
        candidates.sort(key=lambda f: (f.get("height") or 0, f.get("tbr") or 0), reverse=True)
        chosen = candidates[0]
    else:
        chosen = info
    media_url = chosen.get("url") or info.get("url")
    if not media_url or not media_url.startswith("https://"):
        return None
    headers = chosen.get("http_headers") or info.get("http_headers") or {}
    safe_headers = {}
    for key in ("User-Agent", "Referer", "Cookie", "Origin"):
        if headers.get(key):
            safe_headers[key] = str(headers[key])
    ext = chosen.get("ext") or info.get("ext") or "mp4"
    title = info.get("title") or "Instagram media"
    filename = re.sub(r"[^a-zA-Z0-9._-]", "_", title)[:70] + "." + ext
    return {
        "url": media_url,
        "title": title,
        "filename": filename,
        "ext": ext,
        "size": _format_size(chosen.get("filesize") or chosen.get("filesize_approx") or info.get("filesize")),
        "headers": safe_headers,
    }

def extract_media(url):
    if not _valid_url(url):
        return json.dumps({"error": "لینک معتبر پست یا ریلز عمومی اینستاگرام وارد کن."}, ensure_ascii=False)
    options = {
        "quiet": True,
        "no_warnings": True,
        "noplaylist": True,
        "skip_download": True,
        "socket_timeout": 25,
        "retries": 1,
        "extractor_retries": 1,
        "format": "best[protocol^=https]/best",
        "ignoreerrors": False,
    }
    try:
        with YoutubeDL(options) as ydl:
            info = ydl.extract_info(url, download=False)
        if not info:
            return json.dumps({"error": "هیچ رسانه‌ای پیدا نشد."}, ensure_ascii=False)
        entries = info.get("entries")
        if entries:
            items = []
            for entry in entries:
                if entry:
                    item = _to_item(entry)
                    if item:
                        items.append(item)
            return json.dumps({"items": items}, ensure_ascii=False)
        item = _to_item(info)
        if not item:
            return json.dumps({"error": "لینک مستقیم قابل دانلود پیدا نشد."}, ensure_ascii=False)
        return json.dumps(item, ensure_ascii=False)
    except Exception as exc:
        message = str(exc)
        if "login" in message.lower() or "cookie" in message.lower() or "rate" in message.lower():
            message = "اینستاگرام دسترسی ناشناس را محدود کرده است؛ این پست فعلاً بدون ورود قابل دریافت نیست."
        return json.dumps({"error": message[:300]}, ensure_ascii=False)
