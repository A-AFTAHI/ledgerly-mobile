# Setup

Ledgerly Mobile is an Android app plus a small companion backend. The Android SDK
runs in a container, so the only host requirement is **Docker** (plus an emulator
or a physical device if you want to *run* the app — building needs neither).

## 1. Backend (companion API)

```
docker compose up -d --build
```

Serves on `http://localhost:4100`. The Android emulator reaches it at
`http://10.0.2.2:4100`. Quick check:

```
curl http://localhost:4100/health
```

Demo account: `demo@ledgerly.example` / `Password123!`.

## 2. Android app

Build the debug APK with the containerized toolchain (no local SDK):

```
./scripts/build-apk.sh
# Git Bash on Windows:
MSYS_NO_PATHCONV=1 ./scripts/build-apk.sh
```

The APK is written to `app/app/build/outputs/apk/debug/app-debug.apk`.

### Running it

Install on an emulator or device:

```
adb install -r app/app/build/outputs/apk/debug/app-debug.apk
```

Building the APK needs only Docker. **Running** it needs an Android emulator
(Android Studio / AVD, or a cloud device service) or a physical device — that part
is intentionally left to the tester.

## Requirements

- ~6 GB free disk for the toolchain image + Gradle caches.
- ~4 GB RAM available to Docker.
