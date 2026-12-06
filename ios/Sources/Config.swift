import Foundation

/// Central place to point the app at its backend.
///
/// The iOS Simulator reaches services on the host machine directly via
/// `localhost`. To use a shared backend running on another machine, change the
/// default below to that server's private IP (e.g. `http://192.168.1.50:4100/`)
/// — see `ios/README.md` for the App Transport Security note on cleartext over
/// the LAN — or override at launch with the `BACKEND_BASE_URL` environment
/// variable (Xcode scheme → Run → Arguments → Environment Variables).
enum AppConfig {
    static let backendBaseURL: URL = {
        let fallback = "http://localhost:4100/"
        let raw = ProcessInfo.processInfo.environment["BACKEND_BASE_URL"] ?? fallback
        return URL(string: raw) ?? URL(string: fallback)!
    }()
}
