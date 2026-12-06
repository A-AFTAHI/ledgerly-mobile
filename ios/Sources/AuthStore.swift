import Foundation
import SwiftUI

/// App-wide authentication state. The session token lives in the Keychain.
@MainActor
final class AuthStore: ObservableObject {
    @Published var user: UserDTO?
    @Published var isAuthenticated: Bool
    @Published var errorMessage: String?
    @Published var isLoading = false

    private let api = APIClient()
    private let tokenAccount = "session-token"

    init() {
        isAuthenticated = Keychain.get("session-token") != nil
    }

    var token: String? { Keychain.get(tokenAccount) }

    func login(email: String, password: String) async {
        isLoading = true
        errorMessage = nil
        defer { isLoading = false }
        do {
            let resp = try await api.login(email: email.lowercased(), password: password)
            Keychain.set(resp.token, for: tokenAccount)
            user = resp.user
            isAuthenticated = true
        } catch {
            errorMessage = (error as? LocalizedError)?.errorDescription ?? "Sign in failed."
            isAuthenticated = false
        }
    }

    func logout() {
        Keychain.delete(tokenAccount)
        user = nil
        isAuthenticated = false
    }
}
