#!/usr/bin/env bash
# Build the debug APK with the containerized Android toolchain — no host SDK needed.
#
#   Linux/macOS:  ./scripts/build-apk.sh
#   Git Bash (Windows):  MSYS_NO_PATHCONV=1 ./scripts/build-apk.sh
#
# Output: app/app/build/outputs/apk/debug/app-debug.apk
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"

docker build -t ledgerly-android-build -f "$ROOT/infra/docker/Dockerfile.android-build" "$ROOT"

APP_DIR="$ROOT/app"
if command -v cygpath >/dev/null 2>&1; then
  APP_DIR="$(cygpath -w "$APP_DIR")"
fi

docker run --rm -v "${APP_DIR}:/work" -w /work ledgerly-android-build \
  gradle assembleDebug --no-daemon --console=plain

echo "APK -> app/app/build/outputs/apk/debug/app-debug.apk"
