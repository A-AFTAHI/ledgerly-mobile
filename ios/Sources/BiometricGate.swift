import Foundation
import LocalAuthentication

/// Gates access to the app with the device biometric.
enum BiometricGate {
    static func authenticate(reason: String = "Unlock Ledgerly",
                             completion: @escaping (Bool) -> Void) {
        let context = LAContext()
        var error: NSError?
        guard context.canEvaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, error: &error) else {
            completion(true) // no biometric enrolled -> let the user in
            return
        }
        context.evaluatePolicy(.deviceOwnerAuthenticationWithBiometrics,
                               localizedReason: reason) { success, _ in
            DispatchQueue.main.async { completion(success) }
        }
    }
}
