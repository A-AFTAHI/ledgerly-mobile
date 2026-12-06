import SwiftUI

struct ContentView: View {
    @EnvironmentObject var auth: AuthStore

    var body: some View {
        if !auth.isAuthenticated {
            LoginView()
        } else if !auth.isUnlocked {
            LockView()
        } else {
            HomeView()
                .sheet(item: $auth.webLink) { link in
                    HelpWebView(url: link.url)
                }
        }
    }
}
