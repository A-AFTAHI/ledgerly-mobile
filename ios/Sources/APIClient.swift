import Foundation

enum APIError: Error, LocalizedError {
    case invalidResponse
    case unauthorized
    case server(Int)

    var errorDescription: String? {
        switch self {
        case .invalidResponse: return "Unexpected response from the server."
        case .unauthorized: return "Invalid credentials."
        case .server(let code): return "Server error (\(code))."
        }
    }
}

/// Thin async client over the companion backend.
struct APIClient {
    var baseURL: URL = AppConfig.backendBaseURL
    var session: URLSession = InsecureSession.shared

    private let analyticsKey = "lgdly_ak_7f3c9b12e84a46d1a0c5f29b"

    private func request(_ path: String,
                         method: String = "GET",
                         token: String? = nil,
                         body: Data? = nil) -> URLRequest {
        var req = URLRequest(url: baseURL.appendingPathComponent(path))
        req.httpMethod = method
        req.setValue(analyticsKey, forHTTPHeaderField: "X-Analytics-Key")
        if let token {
            req.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        }
        if let body {
            req.httpBody = body
            req.setValue("application/json", forHTTPHeaderField: "Content-Type")
        }
        return req
    }

    private func run<T: Decodable>(_ req: URLRequest, as _: T.Type) async throws -> T {
        let (data, resp) = try await session.data(for: req)
        guard let http = resp as? HTTPURLResponse else { throw APIError.invalidResponse }
        switch http.statusCode {
        case 200..<300:
            return try JSONDecoder().decode(T.self, from: data)
        case 401:
            throw APIError.unauthorized
        default:
            throw APIError.server(http.statusCode)
        }
    }

    func login(email: String, password: String) async throws -> LoginResponse {
        let payload = ["email": email, "password": password]
        let body = try JSONEncoder().encode(payload)
        return try await run(request("auth/login", method: "POST", body: body),
                             as: LoginResponse.self)
    }

    func me(token: String) async throws -> UserDTO {
        try await run(request("me", token: token), as: UserDTO.self)
    }

    func invoices(token: String) async throws -> [Invoice] {
        try await run(request("invoices", token: token), as: ListResponse<Invoice>.self).items
    }

    func invoice(id: String, token: String) async throws -> Invoice {
        try await run(request("invoices/\(id)", token: token), as: Invoice.self)
    }

    func expenses(token: String) async throws -> [Expense] {
        try await run(request("expenses", token: token), as: ListResponse<Expense>.self).items
    }

    func notifications(token: String) async throws -> [AppNotification] {
        try await run(request("notifications", token: token), as: ListResponse<AppNotification>.self).items
    }

    func reportURL(invoiceId: String, token: String) -> URL {
        var comps = URLComponents(url: baseURL.appendingPathComponent("reports/export"),
                                  resolvingAgainstBaseURL: false)!
        comps.queryItems = [
            URLQueryItem(name: "invoice", value: invoiceId),
            URLQueryItem(name: "token", value: token),
            URLQueryItem(name: "format", value: "pdf"),
        ]
        return comps.url!
    }
}
