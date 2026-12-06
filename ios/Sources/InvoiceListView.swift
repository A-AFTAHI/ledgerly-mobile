import SwiftUI

struct InvoiceListView: View {
    @EnvironmentObject var auth: AuthStore
    @State private var invoices: [Invoice] = []
    @State private var errorMessage: String?
    private let api = APIClient()

    var body: some View {
        NavigationView {
            List(invoices) { invoice in
                NavigationLink(destination: InvoiceDetailView(invoice: invoice)) {
                    VStack(alignment: .leading, spacing: 4) {
                        HStack {
                            Text(invoice.number).font(.headline)
                            Spacer()
                            Text("\(invoice.total) \(invoice.currency)")
                        }
                        HStack {
                            Text(invoice.customer)
                                .font(.subheadline)
                                .foregroundColor(.secondary)
                            Spacer()
                            Text(invoice.status.capitalized)
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }
                    }
                }
            }
            .navigationTitle("Invoices")
            .overlay {
                if let errorMessage {
                    Text(errorMessage).foregroundColor(.secondary)
                }
            }
            .task { await load() }
            .refreshable { await load() }
        }
    }

    private func load() async {
        guard let token = auth.token else { return }
        do {
            invoices = try await api.invoices(token: token)
            errorMessage = nil
        } catch {
            errorMessage = "Couldn't load invoices."
        }
    }
}
