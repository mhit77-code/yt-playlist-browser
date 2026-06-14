#!/usr/bin/env bash
# YouTube Browser セットアップスクリプト
set -euo pipefail

BOLD='\033[1m'
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RESET='\033[0m'

ok()   { echo -e "${GREEN}✓${RESET} $*"; }
warn() { echo -e "${YELLOW}!${RESET} $*"; }
err()  { echo -e "${RED}✗${RESET} $*"; }

echo -e "${BOLD}=== YouTube Browser セットアップ ===${RESET}"
echo ""

# ── Python 3 チェック ─────────────────────────────────────────────────────────
if command -v python3 &>/dev/null; then
    PY_VER=$(python3 --version 2>&1)
    ok "Python 3: $PY_VER"
else
    err "Python 3 が見つかりません"
    echo "  Ubuntu/Debian : sudo apt install python3"
    echo "  Fedora        : sudo dnf install python3"
    echo "  Arch          : sudo pacman -S python"
    exit 1
fi

# ── tkinter チェック ─────────────────────────────────────────────────────────
if python3 -c "import tkinter" 2>/dev/null; then
    ok "Python tkinter: OK"
else
    err "tkinter が見つかりません"
    echo "  Ubuntu/Debian : sudo apt install python3-tk"
    echo "  Fedora        : sudo dnf install python3-tkinter"
    echo "  Arch          : sudo pacman -S tk"
    MISSING_TK=1
fi

# ── Firefox チェック ─────────────────────────────────────────────────────────
echo ""
FIREFOX=""
for name in firefox firefox-esr firefox-bin; do
    if command -v "$name" &>/dev/null; then
        FIREFOX=$(command -v "$name")
        break
    fi
done

if [[ -n "$FIREFOX" ]]; then
    FF_VER=$("$FIREFOX" --version 2>/dev/null || echo "バージョン不明")
    ok "Firefox: $FIREFOX ($FF_VER)"
else
    warn "Firefox が見つかりません"
    echo ""
    echo "  Firefox をインストールしてください:"
    echo "    Ubuntu/Debian : sudo apt install firefox"
    echo "    Fedora        : sudo dnf install firefox"
    echo "    Arch          : sudo pacman -S firefox"
    echo "    または https://www.mozilla.org/firefox/ からダウンロード"
    echo ""
fi

# ── デスクトップエントリ作成（Linux） ───────────────────────────────────────
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

if [[ "$(uname)" == "Linux" ]]; then
    DESKTOP_DIR="${HOME}/.local/share/applications"
    mkdir -p "$DESKTOP_DIR"

    cat > "$DESKTOP_DIR/youtube-browser.desktop" <<EOF
[Desktop Entry]
Name=YouTube Browser
Comment=Firefox搭載 YouTube専用ブラウザ
Exec=python3 ${SCRIPT_DIR}/browser.py
Icon=firefox
Terminal=false
Type=Application
Categories=Network;WebBrowser;
Keywords=youtube;video;browser;firefox;
EOF
    ok "デスクトップエントリを作成しました: $DESKTOP_DIR/youtube-browser.desktop"

    # launcher script
    LAUNCHER="${SCRIPT_DIR}/launch.sh"
    cat > "$LAUNCHER" <<'EOF2'
#!/usr/bin/env bash
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
python3 "${SCRIPT_DIR}/browser.py" "$@"
EOF2
    chmod +x "$LAUNCHER"
    ok "ランチャーを作成しました: $LAUNCHER"
fi

echo ""
echo -e "${BOLD}セットアップ完了！${RESET}"
echo ""
echo "起動方法:"
echo "  python3 browser.py"
if [[ "$(uname)" == "Linux" ]]; then
    echo "  または: ./launch.sh"
    echo "  または: アプリメニューから「YouTube Browser」"
fi
echo ""

if [[ "${MISSING_TK:-0}" == "1" ]]; then
    echo -e "${YELLOW}注意: tkinter をインストールしてから再実行してください。${RESET}"
fi
