# -*- coding: utf-8 -*-
"""App Updater for Windows - core logic (no GUI).

Reads installed programs from the Windows registry and looks for newer
versions on soft98.ir, yasdl.com, mihandownload.com and GitHub Releases,
in that order.
"""
import html
import json
import os
import re
import sys
import threading
import urllib.parse

import requests

APP_NAME = "App Updater"
APP_VERSION = "1.7"
REPO_URL = "https://github.com/amirkhorasani08/app-updater"
AUTHOR_GITHUB = "https://github.com/amirkhorasani08"
AUTHOR_X = "https://x.com/amirkhorasani63"

UA = ("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
      "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36")

# Fixed check order requested by the user.
SOURCE_ORDER = ["soft98", "yasdl", "mihan", "github"]
SOURCE_NAMES = {
    "soft98": "سافت۹۸",
    "yasdl": "یاس دانلود",
    "mihan": "میهن دانلود",
    "github": "گیت‌هاب",
}
SOURCE_SITES = {
    "soft98": "https://soft98.ir/",
    "yasdl": "https://www.yasdl.com/",
    "mihan": "https://mihandownload.com/",
    "github": "https://github.com/",
}

# ---------------------------------------------------------------- settings

def config_dir():
    base = os.environ.get("APPDATA") or os.path.join(os.path.expanduser("~"), ".config")
    d = os.path.join(base, "AppUpdater")
    os.makedirs(d, exist_ok=True)
    return d


DEFAULT_SETTINGS = {
    "search_all": False,
    "show_system": False,
    "threads": 6,
    "github_token": "",
    "github_search": True,
    "enabled": {"soft98": True, "yasdl": True, "mihan": True, "github": True},
    "repos": {},  # normalized app name -> owner/repo set by the user
}


def load_settings():
    s = json.loads(json.dumps(DEFAULT_SETTINGS))
    try:
        with open(os.path.join(config_dir(), "settings.json"), encoding="utf-8") as f:
            data = json.load(f)
        for k, v in data.items():
            if k == "enabled" and isinstance(v, dict):
                s["enabled"].update(v)
            else:
                s[k] = v
    except Exception:
        pass
    return s


def save_settings(s):
    path = os.path.join(config_dir(), "settings.json")
    tmp = path + ".tmp"
    with open(tmp, "w", encoding="utf-8") as f:
        json.dump(s, f, ensure_ascii=False, indent=1)
    os.replace(tmp, path)

# ---------------------------------------------------------------- registry

UNINSTALL = r"SOFTWARE\Microsoft\Windows\CurrentVersion\Uninstall"
UNINSTALL_WOW = r"SOFTWARE\WOW6432Node\Microsoft\Windows\CurrentVersion\Uninstall"


def read_installed(show_system=False):
    """Return a list of installed programs (dicts) from HKLM and HKCU,
    including the 32-bit WOW6432Node view."""
    if sys.platform != "win32":
        return []
    import winreg
    places = [
        (winreg.HKEY_LOCAL_MACHINE, UNINSTALL, winreg.KEY_WOW64_64KEY, "HKLM"),
        (winreg.HKEY_LOCAL_MACHINE, UNINSTALL_WOW, winreg.KEY_WOW64_64KEY, "HKLM (32-bit)"),
        (winreg.HKEY_LOCAL_MACHINE, UNINSTALL, winreg.KEY_WOW64_32KEY, "HKLM (32-bit)"),
        (winreg.HKEY_CURRENT_USER, UNINSTALL, 0, "HKCU"),
        (winreg.HKEY_CURRENT_USER, UNINSTALL_WOW, 0, "HKCU (32-bit)"),
    ]
    seen = {}
    for root, path, flag, label in places:
        try:
            key = winreg.OpenKey(root, path, 0, winreg.KEY_READ | flag)
        except OSError:
            continue
        i = 0
        while True:
            try:
                sub = winreg.EnumKey(key, i)
            except OSError:
                break
            i += 1
            try:
                sk = winreg.OpenKey(key, sub)
            except OSError:
                continue

            def val(name, sk=sk):
                try:
                    v = winreg.QueryValueEx(sk, name)[0]
                    return v if v is not None else ""
                except OSError:
                    return ""
            name = str(val("DisplayName")).strip()
            if not name:
                continue
            system = (val("SystemComponent") == 1 or val("ParentKeyName") or
                      str(val("ReleaseType")) in ("Update", "Hotfix", "Security Update") or
                      re.match(r"^(Security )?Update for|^Hotfix for|\(KB\d+\)", name))
            if system and not show_system:
                continue
            app = {
                "name": name,
                "version": str(val("DisplayVersion")).strip(),
                "publisher": str(val("Publisher")).strip(),
                "icon": str(val("DisplayIcon")).strip().strip('"'),
                "location": str(val("InstallLocation")).strip(),
                "urls": " ".join(str(val(n)) for n in ("URLInfoAbout", "URLUpdateInfo", "HelpLink")),
                "hive": label,
                "key": sub,
            }
            k = (name.lower(), app["version"])
            if k not in seen:
                seen[k] = app
            winreg.CloseKey(sk)
        winreg.CloseKey(key)
    return sorted(seen.values(), key=lambda a: a["name"].lower())

# ---------------------------------------------------------------- names & versions

ARABIC = re.compile(r"[\u0600-\u06FF\u0750-\u077F\uFB50-\uFDFF\uFE70-\uFEFF]")
VERSION_TOKEN = re.compile(r"^v?\d+(?:[.\-_]\d+)+[a-z]?\d*$|^v\d+$|^(?:19|20)\d\d$", re.I)
DOTTED = re.compile(r"v?(\d+(?:\.\d+)+)", re.I)
STOP = {
    "x64", "x86", "x32", "64", "32", "bit", "64bit", "32bit", "amd64", "arm64", "win", "win64",
    "win32", "windows", "portable", "final", "setup", "installer", "version", "farsi", "en", "us",
    "full", "the", "for", "pc", "desktop", "app", "client", "edition", "build", "release",
    "stable", "freeware", "mac", "linux", "android", "macos", "x86_64", "latest", "multilingual",
}


def name_tokens(text):
    """Normalized set of meaningful words of a program name."""
    t = ARABIC.sub(" ", text or "").lower()
    t = re.sub(r"\([^)]*\)|\[[^\]]*\]", " ", t)
    t = re.sub(r"\bv?\d+(?:\.\d+)+[a-z]?\b|\b\d{2,}\b", " ", t)
    toks = re.findall(r"[a-z0-9]+(?:\+\+)?|c#", t)
    out = []
    for w in toks:
        if w in STOP:
            continue
        if re.fullmatch(r"\d+", w) and len(w) != 1:  # version pieces / years
            continue
        out.append(w)
    return frozenset(out)


def norm_key(name):
    return " ".join(sorted(name_tokens(name)))


def clean_query(name):
    """Search phrase for an installed program: its name without version,
    architecture or language tags."""
    t = re.sub(r"\([^)]*\)|\[[^\]]*\]", " ", name or "")
    words = []
    for w in t.replace("_", " ").split():
        lw = w.lower().strip(",;:-")
        if VERSION_TOKEN.match(lw) or DOTTED.fullmatch(lw):
            break
        if lw in STOP or lw in ("-", "–", "—") or re.fullmatch(r"[a-z]{2}-[a-z]{2}", lw):
            continue
        words.append(w.strip(",;:"))
    q = " ".join(words[:4]).strip(" -–")
    return q or (name or "").strip()


def parse_version(v):
    nums = re.findall(r"\d+", v or "")
    return tuple(int(n) for n in nums[:5])


def version_newer(remote, installed):
    """True when remote > installed (missing parts count as 0)."""
    a, b = list(parse_version(remote)), list(parse_version(installed))
    if not a or not b:
        return False
    n = max(len(a), len(b))
    a += [0] * (n - len(a))
    b += [0] * (n - len(b))
    return a > b


def parse_title(title):
    """'دانلود Mozilla Firefox 161.0.1 Win/Mac + Farsi' -> ('Mozilla Firefox', '161.0.1')."""
    t = html.unescape(title or "")
    t = re.sub(r"[\u200b-\u200f\u202a-\u202e\u2066-\u2069]", " ", t)
    t = ARABIC.sub(" ", t)
    t = re.sub(r"[|–—«»:]", " ", t)
    toks = [x for x in t.split() if x not in ("+", "-", "/")]
    if not toks:
        return "", ""
    cut = None
    for i, w in enumerate(toks):
        lw = w.lower().strip(",;")
        if i >= 1 and (VERSION_TOKEN.match(lw) or re.match(r"^v?\d+\.\d", lw)):
            cut = i
            break
    if cut is None:
        return " ".join(toks), ""
    name = " ".join(toks[:cut])
    rest = " ".join(toks[cut:])
    m = DOTTED.search(rest)
    if m:
        ver = m.group(1)
    else:
        m = re.search(r"v?(\d+)", rest)
        ver = m.group(1) if m else ""
    return name, ver


NOT_WINDOWS = re.compile(r"اندروید|android|آیفون|\biphone\b|\bios\b|\bapk\b|برای مک|مکینتاش", re.I)
IS_WINDOWS = re.compile(r"ویندوز|کامپیوتر|\bwin|\bpc\b|x64|x86", re.I)


def windows_title(title):
    """False for posts that are only for Android / iOS / Mac."""
    return not (NOT_WINDOWS.search(title or "") and not IS_WINDOWS.search(title or ""))


def names_match(app_name, title_name):
    a, b = name_tokens(app_name), name_tokens(title_name)
    return bool(a) and a == b

# ---------------------------------------------------------------- http

class Blocked(Exception):
    """The site answered with a bot check / captcha instead of content."""


_local = threading.local()


def session():
    s = getattr(_local, "s", None)
    if s is None:
        s = requests.Session()
        s.headers.update({"User-Agent": UA, "Accept-Language": "fa-IR,fa;q=0.9,en;q=0.8"})
        _local.s = s
    return s


BLOCK_MARKS = ("lsrecaptcha", "Bot Verification", "بررسی امنیتی",
               "در حال انتقال به سایت مورد نظر", "cf-challenge", "Just a moment...")


def fetch(url, timeout=20, **kw):
    r = session().get(url, timeout=timeout, **kw)
    text = r.text if r.content else ""
    head = text[:6000]
    if any(m in head for m in BLOCK_MARKS) and "<article" not in head:
        raise Blocked(url)
    return r, text


ANCHOR = re.compile(r"<a\s[^>]*?href=[\"']([^\"']+)[\"'][^>]*>(.*?)</a>", re.S | re.I)
TITLE_ATTR = re.compile(r"title=[\"']([^\"']+)[\"']", re.I)


def anchors(page, base, url_re):
    found = {}
    for m in ANCHOR.finditer(page):
        href = urllib.parse.urljoin(base, html.unescape(m.group(1)))
        if not url_re.match(href):
            continue
        txt = html.unescape(re.sub(r"<[^>]+>", " ", m.group(2)))
        txt = re.sub(r"\s+", " ", txt).strip()
        if not txt:
            ta = TITLE_ATTR.search(m.group(0))
            txt = html.unescape(ta.group(1)) if ta else ""
        if txt and len(txt) > len(found.get(href, "")):
            found[href] = txt
    return list(found.items())

# ---------------------------------------------------------------- site searches

SOFT98_POST = re.compile(r"^https?://(?:www\.)?soft98\.ir/(?!tags/|page/|user/|index\.php)[^?#]*?/?\d+-[^/?#]+\.html$", re.I)
YASDL_POST = re.compile(r"^https?://(?:www\.)?yasdl\.com/\d+/[^/?#]+\.html$", re.I)
MIHAN_POST = re.compile(r"^https?://(?:www\.)?mihandownload\.com/(?!(?:category|tag|page|search|singer|singers|style|lang|albums|account|wp-|advertisement|software|mobile-soft)\b)[^/?#]+/?$", re.I)


def search_soft98(q):
    """soft98.ir runs DataLife Engine: /index.php?do=search&subaction=search&story=..."""
    enc = urllib.parse.quote_plus(q)
    urls = [
        "https://soft98.ir/index.php?do=search&subaction=search&story=" + enc,
        "https://soft98.ir/tags/" + urllib.parse.quote(q.lower().replace(" ", "+"), safe="+") + "/",
    ]
    out = []
    for u in urls:
        r, page = fetch(u)
        out = anchors(page, u, SOFT98_POST)
        if out:
            break
    if not out:  # some DLE setups only accept POST
        r = session().post("https://soft98.ir/index.php?do=search",
                           data={"do": "search", "subaction": "search", "story": q}, timeout=20)
        if any(m in r.text[:6000] for m in BLOCK_MARKS):
            raise Blocked("soft98")
        out = anchors(r.text, "https://soft98.ir/", SOFT98_POST)
    return out


def _wp_search(base, q, post_re):
    out = []
    try:
        r, page = fetch(base + "wp-json/wp/v2/search?per_page=30&search=" + urllib.parse.quote(q))
        data = json.loads(page)
        if isinstance(data, list):
            for it in data:
                u, t = it.get("url", ""), html.unescape(it.get("title", ""))
                if u and t and post_re.match(u):
                    out.append((u, t))
    except Blocked:
        raise
    except Exception:
        out = []
    if not out:
        u = base + "?s=" + urllib.parse.quote_plus(q)
        r, page = fetch(u)
        out = anchors(page, u, post_re)
    return out


def search_yasdl(q):
    return _wp_search("https://www.yasdl.com/", q, YASDL_POST)


def search_mihan(q):
    return _wp_search("https://mihandownload.com/", q, MIHAN_POST)


def page_title(url):
    r, page = fetch(url)
    for pat in (r'<meta[^>]+property=["\']og:title["\'][^>]+content=["\']([^"\']+)',
                r'<h1[^>]*>(.*?)</h1>', r'<title>(.*?)</title>'):
        m = re.search(pat, page, re.S | re.I)
        if m:
            t = html.unescape(re.sub(r"<[^>]+>", " ", m.group(1)))
            if re.search(r"\d", t):
                return re.sub(r"\s+", " ", t).strip()
    return ""


SITE_SEARCH = {"soft98": search_soft98, "yasdl": search_yasdl, "mihan": search_mihan}

# ---------------------------------------------------------------- github

KNOWN_REPOS = {
    "notepad++": "notepad-plus-plus/notepad-plus-plus",
    "obs studio": "obsproject/obs-studio",
    "sharex": "ShareX/ShareX",
    "powertoys": "microsoft/PowerToys",
    "microsoft powertoys": "microsoft/PowerToys",
    "git": "git-for-windows/git",
    "keepassxc": "keepassxreboot/keepassxc",
    "audacity": "audacity/audacity",
    "handbrake": "HandBrake/HandBrake",
    "rufus": "pbatard/rufus",
    "winmerge": "WinMerge/winmerge",
    "flameshot": "flameshot-org/flameshot",
    "telegram": "telegramdesktop/tdesktop",
    "neovim": "neovim/neovim",
    "greenshot": "greenshot/greenshot",
    "hc mpc": "clsid2/mpc-hc",
    "be mpc": "clsid2/mpc-be",
    "nextcloud": "nextcloud-releases/desktop",
    "joplin": "laurent22/joplin",
    "obsidian": "obsidianmd/obsidian-releases",
    "autohotkey": "AutoHotkey/AutoHotkey",
    "imageglass": "d2phap/ImageGlass",
    "files": "files-community/Files",
    "ditto": "sabrogden/Ditto",
    "espanso": "espanso/espanso",
    "tabby": "Eugeny/tabby",
    "brave": "brave/brave-browser",
    "localsend": "localsend/localsend",
    "shotcut": "mltframework/shotcut",
    "ventoy": "ventoy/Ventoy",
    "rainmeter": "rainmeter/rainmeter",
    "eartrumpet": "File-New-Project/EarTrumpet",
    "lively wallpaper": "rocksdanister/lively",
    "tray twinkle": "xanderfrangos/twinkle-tray",
    "motrix": "agalwood/Motrix",
    "hiddify": "hiddify/hiddify-app",
    "hiddify next": "hiddify/hiddify-app",
    "v2rayn": "2dust/v2rayN",
    "nekoray": "MatsuriDayo/nekoray",
    "clash verge": "clash-verge-rev/clash-verge-rev",
    "throne": "throneproj/Throne",
    "qbittorrent": "qbittorrent/qBittorrent",
    "syncthing": "syncthing/syncthing",
    "bitwarden": "bitwarden/clients",
    "signal": "signalapp/Signal-Desktop",
    "vscodium": "VSCodium/vscodium",
    "jellyfin media player": "jellyfin/jellyfin-media-player",
    "peazip": "peazip/PeaZip",
    "nanazip": "M2Team/NanaZip",
    "cpu x": "X0rg/CPU-X",
    "openhashtab": "namazso/OpenHashTab",
    "translucenttb": "TranslucentTB/TranslucentTB",
    "upscayl": "upscayl/upscayl",
    "zettlr": "Zettlr/Zettlr",
    "logseq": "logseq/logseq",
    "anytype": "anyproto/anytype-ts",
    "heidisql": "HeidiSQL/HeidiSQL",
    "dbeaver": "dbeaver/dbeaver",
    "notepads": "0x7c13/Notepads",
    "windhawk": "ramensoftware/windhawk",
    "winget": "microsoft/winget-cli",
    "terminal": "microsoft/terminal",
    "everything": "",
    "librewolf": "",
    "thorium": "Alex313031/Thorium-Win",
    "floorp": "Floorp-Projects/Floorp",
    "zen browser": "zen-browser/desktop",
    "mullvad browser": "",
    "psiphon": "",
    "nvda": "",
    "krita": "",
}

GH_URL = re.compile(r"github\.com/([A-Za-z0-9_.-]+)/([A-Za-z0-9_.-]+)", re.I)


class GitHub:
    def __init__(self, token=""):
        self.token = (token or "").strip()
        self.search_blocked = False
        self.lock = threading.Lock()

    def _api(self, path, **params):
        h = {"Accept": "application/vnd.github+json", "X-GitHub-Api-Version": "2022-11-28"}
        if self.token:
            h["Authorization"] = "Bearer " + self.token
        r = session().get("https://api.github.com" + path, headers=h, params=params, timeout=20)
        return r

    def find_repo(self, app, overrides, allow_search=True):
        key = norm_key(app["name"])
        if key in overrides and overrides[key]:
            return overrides[key]
        m = GH_URL.search(app.get("urls", "") or "")
        if m and m.group(1).lower() not in ("sponsors", "orgs", "topics"):
            return "%s/%s" % (m.group(1), m.group(2).removesuffix(".git"))
        if key in KNOWN_REPOS:
            return KNOWN_REPOS[key] or None
        if not allow_search or self.search_blocked or len(key) < 3:
            return None
        q = clean_query(app["name"])
        if not q:
            return None
        with self.lock:  # the search API allows only a few calls a minute
            try:
                r = self._api("/search/repositories", q=q + " in:name", sort="stars", per_page=5)
            except Exception:
                return None
            if r.status_code != 200:
                self.search_blocked = True
                return None
            for it in r.json().get("items", []):
                if name_tokens(it["name"].replace("-", " ").replace("_", " ")) == name_tokens(q) and it.get("stargazers_count", 0) >= 20:
                    return it["full_name"]
        return None

    def latest(self, repo):
        """Latest release: dict(tag, url, assets=[{name,url,size}]) or None."""
        if self.token:
            r = self._api("/repos/%s/releases/latest" % repo)
            if r.status_code == 200:
                j = r.json()
                return {"tag": j.get("tag_name", ""), "url": j.get("html_url", ""),
                        "assets": [{"name": a["name"], "url": a["browser_download_url"], "size": a.get("size", 0)}
                                   for a in j.get("assets", [])]}
            if r.status_code == 404:
                return None
        # Token-free path: the /releases/latest redirect plus the expanded assets page (no API limit).
        r = session().get("https://github.com/%s/releases/latest" % repo, allow_redirects=False, timeout=20)
        loc = r.headers.get("Location", "")
        m = re.search(r"/releases/tag/([^/?#]+)$", loc)
        if not m:
            return None
        tag = urllib.parse.unquote(m.group(1))
        page = session().get("https://github.com/%s/releases/expanded_assets/%s" % (repo, urllib.parse.quote(tag, safe="")),
                             timeout=20).text
        assets, seen = [], set()
        for href in re.findall(r'href="(/[^"]+/releases/download/[^"]+)"', page):
            href = html.unescape(href)
            if href in seen:
                continue
            seen.add(href)
            assets.append({"name": urllib.parse.unquote(href.rsplit("/", 1)[-1]),
                           "url": "https://github.com" + href, "size": 0})
        return {"tag": tag, "url": "https://github.com/%s/releases/tag/%s" % (repo, tag), "assets": assets}


BAD_ASSET = re.compile(r"linux|macos|darwin|osx|[-_.]mac[-_.]|android|\.apk|source|src[-_.]|symbols|pdb|debug|"
                       r"sha\d*|checksum|\.sig|\.asc|blockmap|appimage|\.deb|\.rpm|freebsd|ios", re.I)


def windows_assets(assets):
    """Windows-friendly release files (exe/msi/zip), best first (prefers x64)."""
    scored = []
    for a in assets:
        n = a["name"].lower()
        if not n.endswith((".exe", ".msi", ".zip")):
            continue
        if BAD_ASSET.search(n):
            continue
        s = 0
        if re.search(r"win|windows", n):
            s += 3
        if re.search(r"x64|amd64|win64|x86[_-]64|64bit|64-bit|[-_.]64[-_.]", n):
            s += 3
        elif re.search(r"arm64|aarch64", n):
            s -= 3
        elif re.search(r"x86|win32|32bit|32-bit|ia32|i686|i386|[-_.](?:86|32)[-_.]", n):
            s -= 1
        if n.endswith(".exe"):
            s += 2
        elif n.endswith(".msi"):
            s += 1
        if re.search(r"setup|install", n):
            s += 1
        scored.append((s, a))
    scored.sort(key=lambda x: -x[0])
    return [a for s, a in scored]


def downloads_dir():
    if sys.platform == "win32":
        try:
            import ctypes
            from ctypes import wintypes
            import uuid
            guid = uuid.UUID("{374DE290-123F-4565-9164-39C4925E467B}")

            class GUID(ctypes.Structure):
                _fields_ = [("Data1", wintypes.DWORD), ("Data2", wintypes.WORD),
                            ("Data3", wintypes.WORD), ("Data4", wintypes.BYTE * 8)]
            g = GUID(guid.fields[0], guid.fields[1], guid.fields[2],
                     (wintypes.BYTE * 8).from_buffer_copy(guid.bytes[8:]))
            p = ctypes.c_wchar_p()
            if ctypes.windll.shell32.SHGetKnownFolderPath(ctypes.byref(g), 0, None, ctypes.byref(p)) == 0:
                path = p.value
                ctypes.windll.ole32.CoTaskMemFree(p)
                if path:
                    return path
        except Exception:
            pass
    return os.path.join(os.path.expanduser("~"), "Downloads")


def download(url, folder, name, progress=None, cancelled=lambda: False):
    """Stream a file into folder; progress(done, total). Returns final path."""
    os.makedirs(folder, exist_ok=True)
    name = re.sub(r'[<>:"/\\|?*]', "_", name)
    base, ext = os.path.splitext(name)
    path = os.path.join(folder, name)
    k = 1
    while os.path.exists(path):
        path = os.path.join(folder, "%s (%d)%s" % (base, k, ext))
        k += 1
    part = path + ".part"
    with session().get(url, stream=True, timeout=30) as r:
        r.raise_for_status()
        total = int(r.headers.get("Content-Length") or 0)
        done = 0
        with open(part, "wb") as f:
            for chunk in r.iter_content(256 * 1024):
                if cancelled():
                    f.close()
                    os.remove(part)
                    return None
                f.write(chunk)
                done += len(chunk)
                if progress:
                    progress(done, total)
    os.replace(part, path)
    return path

# ---------------------------------------------------------------- checking

class Checker:
    """Checks one program against the sources in order. Thread-safe."""

    def __init__(self, settings):
        self.s = settings
        self.gh = GitHub(settings.get("github_token", ""))
        self.cache = {}
        self.lock = threading.Lock()
        self.blocked = {}  # source -> message
        self.failures = {}

    def _site(self, src, q):
        key = (src, q.lower())
        with self.lock:
            if key in self.cache:
                return self.cache[key]
        res = SITE_SEARCH[src](q)
        with self.lock:
            self.cache[key] = res
        return res

    def check_site(self, src, app):
        if src in self.blocked:
            return {"state": "blocked"}
        q = clean_query(app["name"])
        if len(q) < 2:
            return {"state": "none"}
        try:
            results = self._site(src, q)
            if not results and len(q.split()) > 2:
                results = self._site(src, " ".join(q.split()[:2]))
        except Blocked:
            self.blocked[src] = True
            return {"state": "blocked"}
        except Exception as e:
            with self.lock:
                self.failures[src] = self.failures.get(src, 0) + 1
                if self.failures[src] >= 5:
                    self.blocked[src] = True
            return {"state": "error", "error": str(e)[:200]}
        best = None
        unversioned = []
        for url, title in results:
            if not windows_title(title):
                continue
            name, ver = parse_title(title)
            if names_match(app["name"], name):
                if not ver:
                    unversioned.append(url)
                elif best is None or version_newer(ver, best["version"]):
                    best = {"version": ver, "url": url, "title": title}
        if not best:
            # Short titles (e.g. from a search API) carry no version: read the post page itself.
            for url in unversioned[:2]:
                try:
                    title = page_title(url)
                except Blocked:
                    break
                except Exception:
                    continue
                name, ver = parse_title(title)
                if ver and windows_title(title):
                    best = {"version": ver, "url": url, "title": title}
                    break
        if not best:
            return {"state": "none"}
        best["state"] = "update" if version_newer(best["version"], app["version"]) else "ok"
        return best

    def check_github(self, app):
        try:
            repo = self.gh.find_repo(app, self.s.get("repos", {}), self.s.get("github_search", True) and bool(self.gh.token))
            if not repo:
                return {"state": "none"}
            rel = self.gh.latest(repo)
        except Exception as e:
            return {"state": "error", "error": str(e)[:200]}
        if not rel:
            return {"state": "none", "repo": repo}
        m = DOTTED.search(rel["tag"]) or re.search(r"(\d+)", rel["tag"])
        ver = m.group(1) if m else rel["tag"]
        files = windows_assets(rel["assets"])
        return {"state": "update" if version_newer(ver, app["version"]) else "ok", "version": ver,
                "url": rel["url"], "repo": repo, "tag": rel["tag"], "assets": files}

    def check(self, app):
        out = {}
        if not app.get("version"):
            return out
        for src in SOURCE_ORDER:
            if not self.s.get("enabled", {}).get(src, True):
                continue
            r = self.check_github(app) if src == "github" else self.check_site(src, app)
            out[src] = r
            if r.get("state") == "update" and not self.s.get("search_all"):
                break
        return out


def best_update(results):
    for src in SOURCE_ORDER:
        r = results.get(src)
        if r and r.get("state") == "update":
            return src, r
    return None, None


def selftest(path):
    """CI check: registry read + live source lookups, written as JSON."""
    s = json.loads(json.dumps(DEFAULT_SETTINGS))
    s["search_all"] = True
    report = {"version": APP_VERSION}
    try:
        apps = read_installed()
        report["installed_count"] = len(apps)
        report["installed_sample"] = [(a["name"], a["version"]) for a in apps[:15]]
    except Exception as e:
        report["installed_error"] = repr(e)
    c = Checker(s)
    probes = [{"name": "Notepad++ (64-bit x64)", "version": "1.0"},
              {"name": "Mozilla Firefox (x64 en-US)", "version": "1.0"},
              {"name": "v2rayN", "version": "1.0"}]
    report["checks"] = {}
    for p in probes:
        p.setdefault("urls", "")
        try:
            r = c.check(p)
        except Exception as e:
            r = {"error": repr(e)}
        report["checks"][p["name"]] = {k: {kk: vv for kk, vv in v.items() if kk != "assets"} | {"n_assets": len(v.get("assets", []))}
                                       for k, v in r.items()} if isinstance(r, dict) else r
    report["blocked"] = list(c.blocked)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(report, f, ensure_ascii=False, indent=1)
    return report
