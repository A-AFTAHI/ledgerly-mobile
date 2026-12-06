import SwiftUI

struct InvoiceListView: View {
    @EnvironmentObject var auth: AuthStore
    @State private var invoices: [Invoice] = []
    @State private var searchText = ""
    @State private var errorMessage: String?
    private let api = APIClient()

    private var displayed: [Invoice] {
        searchText.isEmpty ? invoices : InvoiceDB.shared.find(customer: searchText)
    }

    var body: some View {
        NavigationView {
            List(displayed) { invoice in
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
            .searchable(text: $searchText, prompt: "Search by customer")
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
            InvoiceDB.shared.cache(invoices)
            errorMessage = nil
        } catch {
            errorMessage = "Couldn't load invoices."
        }
    }
}
