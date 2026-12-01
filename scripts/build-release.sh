#!/usr/bin/env zsh
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT_DIR"

TMP_KEYSTORE="$(mktemp /tmp/quickdash-upload-XXXXXX.jks)"
cleanup() {
  rm -f "$TMP_KEYSTORE"
}
trap cleanup EXIT

op document get "quickdash-upload.jks" --vault dev --out-file "$TMP_KEYSTORE" --force >/dev/null
export QD_KEYSTORE_PATH="$TMP_KEYSTORE"

if [[ $# -eq 0 ]]; then
  set -- bundlePlayRelease assembleFossRelease
fi

op run --env-file="$ROOT_DIR/.env.signing" -- "$ROOT_DIR/gradlew" "$@"
