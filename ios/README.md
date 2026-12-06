# Ledgerly iOS

The SwiftUI client for Ledgerly. Part of the intentionally vulnerable
[Ledgerly Mobile](../README.md) lab — do not run it against real data.

## Build (macOS + Xcode required)

The Xcode project is generated with
[XcodeGen](https://github.com/yonwoo9/XcodeGen) from `project.yml`:

```
brew install xcodegen
cd ios
xcodegen generate
open Ledgerly.xcodeproj
```

Or from the command line:

```
cd ios
xcodegen generate
xcodebuild -scheme Ledgerly -sdk iphonesimulator \
  -destination 'generic/platform=iOS Simulator' build CODE_SIGNING_ALLOWED=NO
```

`xcodegen generate` is required before building — it creates
`Ledgerly.xcodeproj` and `Ledgerly-Info.plist` (both git-ignored).

> iOS cannot be built on Windows/Linux. CI builds it on a macOS runner
> (`.github/workflows/ios-build.yml`).

## Backend configuration

The app talks to the companion backend (see the repo root). The base URL is
centralized in [`Sources/Config.swift`](Sources/Config.swift):

- **Simulator, backend on the same Mac:** the default `http://localhost:4100/`
  works as-is — the Simulator reaches the host on `localhost`.
- **Shared team server:** set the default to that server's private IP, e.g.
  `http://192.168.1.50:4100/`, or override per-run with the `BACKEND_BASE_URL`
  environment variable (Xcode scheme → Run → Arguments → Environment Variables).

### App Transport Security (cleartext HTTP)

iOS blocks cleartext HTTP by default. `project.yml` adds
`NSAllowsLocalNetworking` to the Info.plist, which permits loopback / `.local`
/ link-local traffic while keeping ATS enforced for the public internet — so
`localhost` works out of the box. A shared backend reached by a **private IP**
(e.g. `192.168.x.x`) is not covered by `NSAllowsLocalNetworking`; to reach it
over cleartext you must add an `NSExceptionDomains` entry (or point the app at
an HTTPS endpoint) in `project.yml` under `targets.Ledgerly.info.properties`.

## Layout

```
ios/
  project.yml            XcodeGen spec (target, Info.plist, build settings)
  Sources/
    LedgerlyApp.swift     @main entry; injects AuthStore
    ContentView.swift     routes between LoginView and HomeView
    Config.swift          backend base URL (single source of truth)
    Models.swift          Codable models matching the backend
    APIClient.swift       async URLSession client
    Keychain.swift        session-token storage
    AuthStore.swift       auth state (ObservableObject)
    LoginView.swift
    HomeView.swift        tab bar: Invoices / Expenses / Settings
    InvoiceListView.swift
    InvoiceDetailView.swift
    ExpensesView.swift
    SettingsView.swift
```
