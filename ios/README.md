# Ledgerly iOS

The SwiftUI client for Ledgerly. Part of the intentionally vulnerable
[Ledgerly Mobile](../README.md) lab — do not run it against real data.

## Build (macOS + Xcode required)

The project is generated with [XcodeGen](https://github.com/yonwoo9/XcodeGen):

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

The app talks to the companion backend (see the repo root) at
`http://localhost:4100`, which the iOS Simulator reaches directly on the host.

> iOS cannot be built on Windows/Linux. CI builds it on a macOS runner
> (`.github/workflows/ios-build.yml`).
