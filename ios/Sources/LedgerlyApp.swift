import SwiftUI

@main
struct LedgerlyApp: App {
    @StateObject private var auth = AuthStore()

    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(auth)
                .onOpenURL { url in
                    auth.handle(url)
                }
        }
    }
}
