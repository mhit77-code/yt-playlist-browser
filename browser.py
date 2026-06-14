#!/usr/bin/env python3
"""
YouTube Browser — Firefox搭載 YouTube専用ブラウザ
Gecko エンジンを使用するため、すべてのFirefox拡張機能が利用できます。
"""

import os
import platform
import shutil
import subprocess
import sys
from pathlib import Path
import tkinter as tk
from tkinter import messagebox

# ── 定数 ────────────────────────────────────────────────────────────────────
APP_NAME    = "YouTube Browser"
PROFILE_DIR = Path.home() / ".yt-browser" / "firefox-profile"

# カラー
C_BG      = "#0f0f0f"
C_PANEL   = "#212121"
C_CARD    = "#1a1a1a"
C_BORDER  = "#333333"
C_ACCENT  = "#ff0000"
C_HOVER   = "#cc0000"
C_TEXT    = "#ffffff"
C_DIM     = "#aaaaaa"
C_MUTED   = "#555555"
C_GREEN   = "#4caf50"
C_RED     = "#f44336"

QUICK_LINKS = [
    ("🏠 ホーム",          "https://www.youtube.com"),
    ("📺 登録チャンネル",  "https://www.youtube.com/feed/subscriptions"),
    ("⏰ 後で見る",        "https://www.youtube.com/playlist?list=WL"),
    ("👍 いいね済み",       "https://www.youtube.com/playlist?list=LL"),
    ("📋 再生リスト",       "https://www.youtube.com/feed/playlists"),
    ("🕐 履歴",            "https://www.youtube.com/feed/history"),
]

# Firefox で使う最適化設定
YOUTUBE_USER_JS = """\
// YouTube Browser — Firefox プロファイル設定
// 自動生成ファイル（削除すると次回起動時に再生成されます）

// 起動設定
user_pref("browser.startup.homepage", "https://www.youtube.com");
user_pref("browser.startup.page", 1);
user_pref("browser.tabs.warnOnClose", false);
user_pref("browser.tabs.warnOnOpen", false);

// ダークテーマ
user_pref("ui.systemUsesDarkTheme", 1);

// ハードウェアアクセラレーション（4K・HDR再生向け）
user_pref("media.hardware-video-decoding.enabled", true);
user_pref("media.hardware-video-decoding.force-enabled", true);
user_pref("media.ffmpeg.enabled", true);
user_pref("media.ffvpx.enabled", true);
user_pref("gfx.webrender.all", true);
user_pref("gfx.webrender.enabled", true);
user_pref("layers.acceleration.force-enabled", true);

// 自動再生（YouTubeの自動再生を許可）
user_pref("media.autoplay.default", 0);
user_pref("media.autoplay.blocking_policy", 0);

// プライバシー
user_pref("privacy.donottrackheader.enabled", true);
user_pref("browser.send_pings", false);
user_pref("geo.enabled", false);
user_pref("dom.battery.enabled", false);
user_pref("device.sensors.enabled", false);

// デスクトップ通知をデフォルト無効
user_pref("permissions.default.desktop-notification", 2);

// テレメトリ無効化
user_pref("toolkit.telemetry.enabled", false);
user_pref("toolkit.telemetry.unified", false);
user_pref("datareporting.healthreport.uploadEnabled", false);
user_pref("datareporting.policy.dataSubmissionEnabled", false);

// YouTubeポップアップ許可
user_pref("dom.popup_maximum", 20);

// ネットワーク最適化
user_pref("network.http.max-connections", 256);
user_pref("network.http.max-persistent-connections-per-server", 10);
"""


# ── ユーティリティ ────────────────────────────────────────────────────────────

def find_firefox() -> str | None:
    """OS に応じて Firefox バイナリを探す"""
    sys_name = platform.system()

    if sys_name == "Windows":
        for path in [
            r"C:\Program Files\Mozilla Firefox\firefox.exe",
            r"C:\Program Files (x86)\Mozilla Firefox\firefox.exe",
            os.path.expandvars(r"%LOCALAPPDATA%\Mozilla Firefox\firefox.exe"),
        ]:
            if os.path.exists(path):
                return path

    elif sys_name == "Darwin":
        for path in [
            "/Applications/Firefox.app/Contents/MacOS/firefox",
            "/Applications/Firefox Developer Edition.app/Contents/MacOS/firefox",
            "/Applications/Firefox Nightly.app/Contents/MacOS/firefox",
        ]:
            if os.path.exists(path):
                return path

    # Linux / フォールバック
    for name in ("firefox", "firefox-esr", "firefox-bin"):
        found = shutil.which(name)
        if found:
            return found

    return None


def setup_profile() -> None:
    """YouTube 専用 Firefox プロファイルを初期化する"""
    PROFILE_DIR.mkdir(parents=True, exist_ok=True)

    user_js = PROFILE_DIR / "user.js"
    if not user_js.exists():
        user_js.write_text(YOUTUBE_USER_JS, encoding="utf-8")

    (PROFILE_DIR / "extensions").mkdir(exist_ok=True)


def launch_firefox(firefox_path: str, url: str) -> None:
    """専用プロファイルで Firefox を起動する"""
    if not url.startswith(("http://", "https://", "about:", "file://")):
        # URL でなければ YouTube 検索にリダイレクト
        from urllib.parse import quote_plus
        url = "https://www.youtube.com/results?search_query=" + quote_plus(url)

    cmd = [
        firefox_path,
        "--no-remote",          # 既存インスタンスと分離
        "--profile", str(PROFILE_DIR),
        url,
    ]
    subprocess.Popen(cmd, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)


# ── UI ────────────────────────────────────────────────────────────────────────

def make_hover(widget: tk.Widget, normal: str, hover: str, key: str = "bg") -> None:
    widget.bind("<Enter>", lambda _: widget.configure(**{key: hover}))
    widget.bind("<Leave>", lambda _: widget.configure(**{key: normal}))


def sep(parent: tk.Widget) -> None:
    tk.Frame(parent, bg=C_BORDER, height=1).pack(fill=tk.X)


class App(tk.Tk):
    def __init__(self) -> None:
        super().__init__()
        self.title(APP_NAME)
        self.geometry("500x700")
        self.resizable(False, False)
        self.configure(bg=C_BG)

        self.firefox = find_firefox()
        setup_profile()
        self._build()

    # ── 画面構築 ──────────────────────────────────────────────────────────────

    def _build(self) -> None:
        self._build_header()
        sep(self)
        self._build_status()
        sep(self)
        self._build_url_bar()
        sep(self)
        self._build_quick_links()
        sep(self)
        self._build_launch_btn()
        sep(self)
        self._build_extensions_panel()
        sep(self)
        self._build_footer()

    def _build_header(self) -> None:
        f = tk.Frame(self, bg=C_PANEL, pady=16)
        f.pack(fill=tk.X)
        tk.Label(f, text="▶ YouTube Browser",
                 font=("Helvetica", 22, "bold"), fg=C_ACCENT, bg=C_PANEL).pack()
        tk.Label(f, text="Firefox搭載 YouTube専用ブラウザ",
                 font=("Helvetica", 10), fg=C_DIM, bg=C_PANEL).pack(pady=(2, 0))

    def _build_status(self) -> None:
        f = tk.Frame(self, bg=C_BG, padx=20, pady=10)
        f.pack(fill=tk.X)

        if self.firefox:
            icon, msg, color = "✓", f"Firefox: {self.firefox}", C_GREEN
        else:
            icon, msg, color = "✗", "Firefox が見つかりません — インストールしてください", C_RED

        row = tk.Frame(f, bg=C_BG)
        row.pack(fill=tk.X)
        tk.Label(row, text=icon, font=("Helvetica", 12, "bold"),
                 fg=color, bg=C_BG).pack(side=tk.LEFT, padx=(0, 6))
        tk.Label(row, text=msg, font=("Helvetica", 10),
                 fg=color, bg=C_BG, anchor="w").pack(side=tk.LEFT)

    def _build_url_bar(self) -> None:
        f = tk.Frame(self, bg=C_BG, padx=20, pady=10)
        f.pack(fill=tk.X)

        tk.Label(f, text="URL / 検索キーワード", font=("Helvetica", 10),
                 fg=C_DIM, bg=C_BG, anchor="w").pack(fill=tk.X)

        border = tk.Frame(f, bg=C_BORDER, highlightthickness=0, pady=0)
        border.pack(fill=tk.X, pady=(4, 0))

        inner = tk.Frame(border, bg=C_PANEL)
        inner.pack(fill=tk.X, padx=1, pady=1)

        self.url_var = tk.StringVar(value="https://www.youtube.com")
        entry = tk.Entry(inner, textvariable=self.url_var,
                         font=("Helvetica", 12), bg=C_PANEL, fg=C_TEXT,
                         insertbackground=C_TEXT, relief=tk.FLAT, borderwidth=10)
        entry.pack(fill=tk.X)
        entry.bind("<Return>", lambda _: self._open(self.url_var.get()))
        entry.bind("<FocusIn>",  lambda _: border.configure(bg=C_ACCENT))
        entry.bind("<FocusOut>", lambda _: border.configure(bg=C_BORDER))

    def _build_quick_links(self) -> None:
        f = tk.Frame(self, bg=C_BG, padx=20, pady=10)
        f.pack(fill=tk.X)

        tk.Label(f, text="クイックリンク", font=("Helvetica", 11, "bold"),
                 fg=C_TEXT, bg=C_BG, anchor="w").pack(fill=tk.X, pady=(0, 8))

        grid = tk.Frame(f, bg=C_BG)
        grid.pack(fill=tk.X)
        grid.columnconfigure(0, weight=1)
        grid.columnconfigure(1, weight=1)
        grid.columnconfigure(2, weight=1)

        for i, (label, url) in enumerate(QUICK_LINKS):
            btn = tk.Button(
                grid, text=label, font=("Helvetica", 10),
                bg=C_PANEL, fg=C_TEXT, relief=tk.FLAT,
                cursor="hand2", pady=10,
                activebackground="#2d2d2d", activeforeground=C_TEXT,
                command=lambda u=url: self._open(u),
            )
            btn.grid(row=i // 3, column=i % 3, padx=3, pady=3, sticky="ew")
            make_hover(btn, C_PANEL, "#2d2d2d")

    def _build_launch_btn(self) -> None:
        f = tk.Frame(self, bg=C_BG, padx=20, pady=14)
        f.pack(fill=tk.X)

        state = tk.NORMAL if self.firefox else tk.DISABLED
        self._launch_btn = tk.Button(
            f, text="Firefox で YouTube を開く",
            font=("Helvetica", 14, "bold"), bg=C_ACCENT, fg=C_TEXT,
            relief=tk.FLAT, pady=14, cursor="hand2", state=state,
            activebackground=C_HOVER, activeforeground=C_TEXT,
            command=lambda: self._open(self.url_var.get()),
        )
        self._launch_btn.pack(fill=tk.X)
        if self.firefox:
            make_hover(self._launch_btn, C_ACCENT, C_HOVER)

    def _build_extensions_panel(self) -> None:
        f = tk.Frame(self, bg=C_BG, padx=20, pady=12)
        f.pack(fill=tk.X)

        tk.Label(f, text="おすすめ Firefox 拡張機能",
                 font=("Helvetica", 11, "bold"), fg=C_TEXT, bg=C_BG,
                 anchor="w").pack(fill=tk.X, pady=(0, 6))

        ext_list = (
            "  • uBlock Origin        — 広告・トラッカーブロック\n"
            "  • SponsorBlock         — スポンサー部分を自動スキップ\n"
            "  • Return YouTube Dislike — 低評価数を表示\n"
            "  • YouTube NonStop      — 一時停止プロンプトを無効化\n"
            "  • DeArrow              — クリックベイトサムネイルを改善"
        )
        tk.Label(f, text=ext_list, font=("Helvetica", 10),
                 fg=C_DIM, bg=C_BG, justify=tk.LEFT, anchor="w").pack(fill=tk.X)

        manage_btn = tk.Button(
            f, text="拡張機能を管理する (about:addons)",
            font=("Helvetica", 10), bg=C_PANEL, fg=C_DIM,
            relief=tk.FLAT, pady=8, cursor="hand2",
            activebackground="#2d2d2d", activeforeground=C_TEXT,
            command=lambda: self._open("about:addons"),
        )
        manage_btn.pack(fill=tk.X, pady=(10, 0))
        make_hover(manage_btn, C_PANEL, "#2d2d2d")

        ext_store_btn = tk.Button(
            f, text="Firefox 拡張機能ストアを開く",
            font=("Helvetica", 10), bg=C_PANEL, fg=C_DIM,
            relief=tk.FLAT, pady=8, cursor="hand2",
            activebackground="#2d2d2d", activeforeground=C_TEXT,
            command=lambda: self._open("https://addons.mozilla.org/firefox/"),
        )
        ext_store_btn.pack(fill=tk.X, pady=(4, 0))
        make_hover(ext_store_btn, C_PANEL, "#2d2d2d")

    def _build_footer(self) -> None:
        f = tk.Frame(self, bg=C_BG, padx=20, pady=8)
        f.pack(fill=tk.X)
        tk.Label(f, text=f"プロファイル: {PROFILE_DIR}",
                 font=("Helvetica", 9), fg=C_MUTED, bg=C_BG,
                 anchor="w", wraplength=460, justify=tk.LEFT).pack(fill=tk.X)

    # ── アクション ────────────────────────────────────────────────────────────

    def _open(self, url: str) -> None:
        if not self.firefox:
            messagebox.showerror(
                "Firefox が見つかりません",
                "Firefox をインストールしてから再度お試しください。\n"
                "https://www.mozilla.org/firefox/",
            )
            return
        try:
            launch_firefox(self.firefox, url)
        except PermissionError:
            messagebox.showerror("起動エラー", "Firefox の起動に失敗しました（権限エラー）")
        except FileNotFoundError:
            messagebox.showerror("起動エラー", f"Firefox が見つかりません:\n{self.firefox}")
        except Exception as exc:
            messagebox.showerror("起動エラー", str(exc))


# ── エントリーポイント ────────────────────────────────────────────────────────

if __name__ == "__main__":
    app = App()
    app.mainloop()
