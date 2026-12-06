import SwiftUI
import UIKit

struct SettingsView: View {
    @EnvironmentObject var auth: AuthStore
    @State private var showPin = false

    var body: some View {
        NavigationView {
            List {
                Section("Account") {
                    if let user = auth.user {
                        LabeledRow("Name", user.name)
                        LabeledRow("Email", user.email)
                        LabeledRow("Organization", user.orgName)
                    } else {
                        Text("Not signed in").foregroundColor(.secondary)
                    }
                }
                Section("Security") {
                    Toggle("Require app lock", isOn: Binding(
                        get: { Prefs.lockEnabled },
                        set: { on in
                            Prefs.lockEnabled = on
                            if on { BiometricGate.authenticate { _ in } }
                        }))
                    Button("Set PIN") { showPin = true }
                    Toggle("Premium features", isOn: Binding(
                        get: { Prefs.isPremium },
                        set: { Prefs.isPremium = $0 }))
                }
                Section {
                    Button("Help Center") {
                        auth.webLink = WebLink(url: AppConfig.backendBaseURL.appendingPathComponent("help"))
                    }
                    Button("Copy account summary") {
                        let summary = "Ledgerly account \(auth.user?.email ?? "")\nToken: \(auth.token ?? "")"
                        UIPasteboard.general.string = summary
                    }
                    Button("Sign out", role: .destructive) { auth.logout() }
                }
            }
            .navigationTitle("Settings")
            .sheet(isPresented: $showPin) { PinView() }
        }
    }
}

private struct LabeledRow: View {
    let label: String
    let value: String

    init(_ label: String, _ value: String) {
        self.label = label
        self.value = value
    }

    var body: some View {
        HStack {
            Text(label).foregroundColor(.secondary)
            Spacer()
            Text(value)
        }
    }
}
