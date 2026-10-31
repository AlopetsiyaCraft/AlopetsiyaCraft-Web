#!/usr/bin/env bash
# Публичный HTTPS-туннель к локальному сайту (порт 3000) для Telegram Mini App.
#
# Основной способ — ForTunnels: гостевая HTTPS-ссылка без регистрации,
# без страницы-заглушки для браузера и без обрезки больших файлов
# (JS-бандлы проходят целиком). Гостевой туннель живёт до 24 часов и
# ограничен 1 ГБ трафика; для постоянного адреса нужен аккаунт.
#
# Если ForTunnels недоступен — скрипт откатывается на Cloudflare quick tunnel.
#
# Использование: npm run tunnel
set -u

PORT="${PORT:-3000}"
URL_FILE="${TUNNEL_URL_FILE:-/tmp/alopetsiya-tunnel-url.txt}"
LOG="${TUNNEL_LOG:-/tmp/alopetsiya-tunnel.log}"

say_url() {
  echo
  echo "=================================================="
  echo "  Telegram Web App URL:"
  echo "  $1"
  echo "=================================================="
  echo
  echo "Ссылка сохранена в $URL_FILE"
  echo "Оставь это окно открытым. Ctrl+C — остановить туннель."
  if [ "${2:-}" = "guest" ]; then
    echo
    echo "Гостевой туннель ForTunnels: до 24 часов и 1 ГБ трафика."
    echo "Для постоянного адреса зарегистрируйся на https://fortunnels.ru"
    echo "и запусти: fortunnels http $PORT -token <токен из кабинета>"
  fi
  echo
  printf '%s\n' "$1" > "$URL_FILE"
}

# ---------- 1. ForTunnels ----------
FT_BIN="${FORTUNNELS_BIN:-$HOME/.local/bin/fortunnels}"
if [ ! -x "$FT_BIN" ]; then
  ARCH="$(uname -m)"
  case "$ARCH" in
    arm64) FT_ARCH="arm64" ;;
    x86_64) FT_ARCH="amd64" ;;
    *) FT_ARCH="" ;;
  esac
  if [ -n "$FT_ARCH" ] && command -v curl >/dev/null 2>&1; then
    echo "Скачиваю ForTunnels CLI (macOS $FT_ARCH)..."
    mkdir -p "$(dirname "$FT_BIN")"
    TMP_DIR="$(mktemp -d)"
    if curl -fsSL --max-time 180 \
      -o "$TMP_DIR/ft.tar.gz" \
      "https://fortunnels.ru/landing-assets/downloads/fortunnels-macos+$FT_ARCH.tar.gz" \
      && tar -xzf "$TMP_DIR/ft.tar.gz" -C "$TMP_DIR" \
      && cp "$TMP_DIR/fortunnels" "$FT_BIN" \
      && chmod +x "$FT_BIN"; then
      echo "ForTunnels установлен: $FT_BIN"
    fi
    rm -rf "$TMP_DIR"
  fi
fi

if [ -x "$FT_BIN" ]; then
  echo "Запускаю ForTunnels (гостевой HTTPS-туннель)..."
  "$FT_BIN" http "$PORT" > "$LOG" 2>&1 &
  PID=$!
  trap 'kill "$PID" 2>/dev/null' EXIT INT TERM

  URL=""
  for _ in $(seq 1 45); do
    URL=$(sed -nE 's/.*Public URL: (https:\/\/[^ ]+).*/\1/p' "$LOG" 2>/dev/null | head -1)
    if [ -n "$URL" ]; then break; fi
    sleep 1
  done

  if [ -n "$URL" ]; then
    say_url "$URL" guest
    wait "$PID"
    exit 0
  fi

  echo "ForTunnels не выдал ссылку (лог: $LOG). Пробую Cloudflare..." >&2
  kill "$PID" 2>/dev/null
  trap - EXIT INT TERM
fi

# ---------- 2. Cloudflare quick tunnel (запасной вариант) ----------
CLOUDFLARED="${CLOUDFLARED:-$HOME/.local/bin/cloudflared}"
if ! command -v "$CLOUDFLARED" >/dev/null 2>&1; then
  CLOUDFLARED="$(command -v cloudflared || true)"
fi
if [ -z "$CLOUDFLARED" ]; then
  echo "Не удалось поднять туннель: нет ForTunnels и cloudflared." >&2
  echo "Cloudflared: brew install cloudflared" >&2
  exit 1
fi

METRICS_PORT="${METRICS_PORT:-20243}"
"$CLOUDFLARED" tunnel --url "http://localhost:$PORT" --no-autoupdate \
  --protocol http2 --metrics "127.0.0.1:$METRICS_PORT" --logfile "$LOG" &
PID=$!
trap 'kill "$PID" 2>/dev/null' EXIT INT TERM

URL=""
for _ in $(seq 1 40); do
  HOST=$(curl -s --max-time 2 "http://127.0.0.1:$METRICS_PORT/quicktunnel" 2>/dev/null \
    | sed -n 's/.*"hostname":"\([^"]*\)".*/\1/p')
  if [ -n "$HOST" ]; then
    URL="https://$HOST"
    break
  fi
  sleep 1
done

if [ -n "$URL" ]; then
  say_url "$URL"
else
  echo "Не удалось получить ссылку Cloudflare. Смотри лог: $LOG" >&2
fi

wait "$PID"
