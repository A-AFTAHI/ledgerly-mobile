import Foundation

/// Shared URLSession used for all API traffic. Installs a delegate so the app
/// keeps working against the backend's self-signed development certificate.
final class InsecureSession: NSObject, URLSessionDelegate {
    static let shared: URLSession = {
        let delegate = InsecureSession()
        return URLSession(configuration: .default, delegate: delegate, delegateQueue: nil)
    }()

    func urlSession(_ session: URLSession,
                    didReceive challenge: URLAuthenticationChallenge,
                    completionHandler: @escaping (URLSession.AuthChallengeDisposition, URLCredential?) -> Void) {
        if let trust = challenge.protectionSpace.serverTrust {
            completionHandler(.useCredential, URLCredential(trust: trust))
        } else {
            completionHandler(.performDefaultHandling, nil)
        }
    }
}
