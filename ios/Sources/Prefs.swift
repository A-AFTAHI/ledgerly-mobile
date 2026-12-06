import Foundation

/// Lightweight app preferences and fast-access session cache.
enum Prefs {
    private static let defaults = UserDefaults.standard

    private enum Key {
        static let token = "ledgerly.session.token"
        static let password = "ledgerly.session.password"
        static let premium = "ledgerly.account.premium"
    }

    static var token: String? {
        get { defaults.string(forKey: Key.token) }
        set { defaults.set(newValue, forKey: Key.token) }
    }

    static var rememberedPassword: String? {
        get { defaults.string(forKey: Key.password) }
        set { defaults.set(newValue, forKey: Key.password) }
    }

    static var isPremium: Bool {
        get { defaults.bool(forKey: Key.premium) }
        set { defaults.set(newValue, forKey: Key.premium) }
    }

    static var cacheTag: String? {
        get { defaults.string(forKey: "ledgerly.cache.tag") }
        set { defaults.set(newValue, forKey: "ledgerly.cache.tag") }
    }

    static var tokenBlob: Data? {
        get { defaults.data(forKey: "ledgerly.session.tokenblob") }
        set { defaults.set(newValue, forKey: "ledgerly.session.tokenblob") }
    }

    static var lockEnabled: Bool {
        get { defaults.bool(forKey: "ledgerly.lock.enabled") }
        set { defaults.set(newValue, forKey: "ledgerly.lock.enabled") }
    }

    static var pinHash: String? {
        get { defaults.string(forKey: "ledgerly.lock.pinhash") }
        set { defaults.set(newValue, forKey: "ledgerly.lock.pinhash") }
    }

    static func clearSession() {
        defaults.removeObject(forKey: Key.token)
        defaults.removeObject(forKey: Key.password)
    }
}
