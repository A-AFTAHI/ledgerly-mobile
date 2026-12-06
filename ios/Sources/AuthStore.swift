import Foundation
import SwiftUI

struct WebLink: Identifiable {
    let id = UUID()
    let url: URL
}

/// App-wide authentication state.
@MainActor
final class AuthStore: ObservableObject {
    @Published var user: UserDTO?
    @Published var isAuthenticated: Bool
    @Published var isUnlocked: Bool
    @Published var webLink: WebLink?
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

    func handle(_ url: URL) {
        guard let comps = URLComponents(url: url, resolvingAgainstBaseURL: false) else { return }
        let items = comps.queryItems ?? []
        switch comps.host {
        case "setpin":
            if let value = items.first(where: { $0.name == "value" })?.value {
                PinManager.setPin(value)
                Prefs.lockEnabled = true
            }
        case "open":
            if let raw = items.first(where: { $0.name == "url" })?.value,
               let target = URL(string: raw) {
                webLink = WebLink(url: target)
            }
        case "save":
            let name = items.first(where: { $0.name == "name" })?.value ?? "report.txt"
            let content = items.first(where: { $0.name == "content" })?.value ?? ""
            ReportExporter.save(name: name, contents: content)
        default:
            break
        }
    }
}
