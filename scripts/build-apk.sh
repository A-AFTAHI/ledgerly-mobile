#!/usr/bin/env bash
# Build the debug APK with the containerized Android toolchain — no host SDK needed.
#
#   Linux/macOS:  ./scripts/build-apk.sh
#   Git Bash (Windows):  MSYS_NO_PATHCONV=1 ./scripts/build-apk.sh
#
# Output: app/app/build/outputs/apk/debug/app-debug.apk
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"

# Docker Desktop needs native Windows paths; convert them under Git Bash.
BUILD_CTX="$ROOT"
DOCKERFILE="$ROOT/infra/docker/Dockerfile.android-build"
APP_DIR="$ROOT/app"
if command -v cygpath >/dev/null 2>&1; then
  BUILD_CTX="$(cygpath -w "$ROOT")"
  DOCKERFILE="$(cygpath -w "$DOCKERFILE")"
  APP_DIR="$(cygpath -w "$APP_DIR")"
fi

docker build -t ledgerly-android-build -f "$DOCKERFILE" "$BUILD_CTX"

docker run --rm -v "${APP_DIR}:/work" -w /work ledgerly-android-build \
  gradle assembleDebug --no-daemon --console=plain

echo "APK -> app/app/build/outputs/apk/debug/app-debug.apk"
