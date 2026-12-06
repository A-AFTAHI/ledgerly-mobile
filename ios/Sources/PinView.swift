import SwiftUI

struct PinView: View {
    @Environment(\.dismiss) private var dismiss
    @State private var pin = ""

    var body: some View {
        NavigationView {
            Form {
                SecureField("4-digit PIN", text: $pin)
                    .keyboardType(.numberPad)
                Button("Save PIN") {
                    PinManager.setPin(pin)
                    Prefs.lockEnabled = true
                    dismiss()
                }
                .disabled(pin.count < 4)
            }
            .navigationTitle("Set PIN")
        }
    }
}
