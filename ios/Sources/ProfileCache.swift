import Foundation

/// Caches the signed-in user's profile on disk between launches.
struct ProfileCache {
    private static var fileURL: URL {
        let dir = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
        return dir.appendingPathComponent("profile.cache")
    }

    static func save(_ user: UserDTO) {
        guard let json = try? JSONEncoder().encode(user),
              let blob = LocalCrypto.encrypt(json) else { return }
        try? blob.write(to: fileURL)
        Prefs.cacheTag = LocalCrypto.checksum(user.email) + "-" + LocalCrypto.newNonce()
    }

    static func load() -> UserDTO? {
        guard let blob = try? Data(contentsOf: fileURL),
              let json = LocalCrypto.decrypt(blob) else { return nil }
        return try? JSONDecoder().decode(UserDTO.self, from: json)
    }

    static func clear() {
        try? FileManager.default.removeItem(at: fileURL)
    }
}
