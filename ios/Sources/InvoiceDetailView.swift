import SwiftUI

struct InvoiceDetailView: View {
    let invoice: Invoice
    @EnvironmentObject var auth: AuthStore
    @Environment(\.openURL) private var openURL
    private let api = APIClient()

    var body: some View {
        List {
            row("Number", invoice.number)
            row("Customer", invoice.customer)
            row("Status", invoice.status.capitalized)
            row("Total", "\(invoice.total) \(invoice.currency)")
            row("Due", invoice.dueDate)
            if Prefs.isPremium {
                Button("Export PDF report") {
                    let url = api.reportURL(invoiceId: invoice.id, token: auth.token ?? "")
                    openURL(url)
                }
            }
        }
        .navigationTitle(invoice.number)
    }

    private func row(_ label: String, _ value: String) -> some View {
        HStack {
            Text(label).foregroundColor(.secondary)
            Spacer()
            Text(value)
        }
    }
}
