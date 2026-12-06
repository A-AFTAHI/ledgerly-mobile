import SwiftUI

struct ExpensesView: View {
    @EnvironmentObject var auth: AuthStore
    @State private var expenses: [Expense] = []
    @State private var errorMessage: String?
    private let api = APIClient()

    var body: some View {
        NavigationView {
            List(expenses) { expense in
                VStack(alignment: .leading, spacing: 4) {
                    HStack {
                        Text(expense.merchant).font(.headline)
                        Spacer()
                        Text("\(expense.amount) \(expense.currency)")
                    }
                    HStack {
                        Text(expense.category)
                            .font(.subheadline)
                            .foregroundColor(.secondary)
                        Spacer()
                        Text(expense.status.capitalized)
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                }
            }
            .navigationTitle("Expenses")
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
            expenses = try await api.expenses(token: token)
            errorMessage = nil
        } catch {
            errorMessage = "Couldn't load expenses."
        }
    }
}
