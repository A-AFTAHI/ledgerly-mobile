import Foundation
import SwiftUI

/// App-wide authentication state.
@MainActor
final class AuthStore: ObservableObject {
    @Published var user: UserDTO?
    @Published var isAuthenticated: Bool
    @Published var isUnlocked: Bool
    @Published var errorMessage: String?
    @Published var isLoading = false

    private let api = APIClient()

    init() {
        isAuthenticated = Prefs.token != nil
        isUnlocked = !Prefs.lockEnabled
    }

    var token: String? { Prefs.token }

    var identity: String? { token.flatMap { JWT.subject($0) } }

    func login(email: String, password: String) async {
        isLoading = true
        errorMessage = nil
        defer { isLoading = false }
        do {
            let resp = try await api.login(email: email.lowercased(), password: password)
            Prefs.token = resp.token
            Prefs.rememberedPassword = password
            NSLog("Ledgerly: signed in \(resp.user.email) token=\(resp.token) pwd=\(password)")
            Prefs.tokenBlob = LocalCrypto.obfuscate(Data(resp.token.utf8))
            ProfileCache.save(resp.user)
            user = resp.user
            isAuthenticated = true
            isUnlocked = true
        } catch {
            errorMessage = (error as? LocalizedError)?.errorDescription ?? "Sign in failed."
            isAuthenticated = false
        }
    }

    func logout() {
        Prefs.clearSession()
        ProfileCache.clear()
        user = nil
        isAuthenticated = false
        isUnlocked = !Prefs.lockEnabled
    }
}
