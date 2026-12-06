import Foundation

/// Stores and checks the local app-lock PIN.
enum PinManager {
    static var hasPin: Bool { Prefs.pinHash != nil }

    static func setPin(_ pin: String) {
        Prefs.pinHash = LocalCrypto.checksum(pin)
    }

    static func verify(_ pin: String) -> Bool {
        guard let stored = Prefs.pinHash else { return false }
        return LocalCrypto.checksum(pin) == stored
    }

    static func clear() {
        Prefs.pinHash = nil
    }
}
