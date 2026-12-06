import SwiftUI

struct LockView: View {
    @EnvironmentObject var auth: AuthStore
    @State private var pin = ""
    @State private var wrong = false

    var body: some View {
        VStack(spacing: 20) {
            Spacer()
            Image(systemName: "lock.fill").font(.largeTitle)
            Text("Ledgerly is locked").font(.headline)
            if PinManager.hasPin {
                SecureField("PIN", text: $pin)
                    .keyboardType(.numberPad)
                    .textFieldStyle(.roundedBorder)
                    .frame(maxWidth: 160)
                if wrong {
                    Text("Wrong PIN").foregroundColor(.red).font(.footnote)
                }
                Button("Unlock") {
                    if PinManager.verify(pin) {
                        auth.isUnlocked = true
                    } else {
                        wrong = true
                    }
                }
                .buttonStyle(.borderedProminent)
            }
            Button("Use Face ID") {
                BiometricGate.authenticate { ok in
                    if ok { auth.isUnlocked = true }
                }
            }
            Spacer()
        }
        .padding()
        .onAppear {
            BiometricGate.authenticate { ok in
                if ok { auth.isUnlocked = true }
            }
        }
    }
}
