import SwiftUI

struct LoginView: View {
    @EnvironmentObject var auth: AuthStore
    @State private var email = ""
    @State private var password = ""

    var body: some View {
        VStack(spacing: 20) {
            Spacer()
            VStack(spacing: 6) {
                Text("Ledgerly").font(.largeTitle).bold()
                Text("Invoicing & expenses").foregroundColor(.secondary)
            }
            VStack(spacing: 12) {
                TextField("Email", text: $email)
                    .textContentType(.username)
                    .keyboardType(.emailAddress)
                    .textInputAutocapitalization(.never)
                    .disableAutocorrection(true)
                    .textFieldStyle(.roundedBorder)
                SecureField("Password", text: $password)
                    .textContentType(.password)
                    .textFieldStyle(.roundedBorder)
            }
            if let message = auth.errorMessage {
                Text(message).foregroundColor(.red).font(.footnote)
            }
            Button {
                Task { await auth.login(email: email, password: password) }
            } label: {
                if auth.isLoading {
                    ProgressView()
                } else {
                    Text("Sign in").frame(maxWidth: .infinity)
                }
            }
            .buttonStyle(.borderedProminent)
            .disabled(email.isEmpty || password.isEmpty || auth.isLoading)
            Spacer()
        }
        .padding()
    }
}
