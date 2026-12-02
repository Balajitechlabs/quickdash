#!/usr/bin/env zsh
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
VENV_DIR="$ROOT_DIR/.venv-play"

if [[ ! -d "$VENV_DIR" ]]; then
  python3 -m venv "$VENV_DIR"
  "$VENV_DIR/bin/pip" install --quiet --upgrade pip google-api-python-client google-auth
fi

TMP_SA="$(mktemp /tmp/quickdash-play-sa-XXXXXX.json)"
cleanup() {
  rm -f "$TMP_SA"
}
trap cleanup EXIT

op document get "quickdash-play-service-account.json" --vault dev --out-file "$TMP_SA" --force >/dev/null
export QD_PLAY_SA_PATH="$TMP_SA"

"$VENV_DIR/bin/python" "$ROOT_DIR/scripts/play-console.py" "$@"
