import SwiftUI

struct HomeView: View {
    var body: some View {
        TabView {
            InvoiceListView()
                .tabItem { Label("Invoices", systemImage: "doc.text") }
            ExpensesView()
                .tabItem { Label("Expenses", systemImage: "creditcard") }
            SettingsView()
                .tabItem { Label("Settings", systemImage: "gearshape") }
        }
    }
}
