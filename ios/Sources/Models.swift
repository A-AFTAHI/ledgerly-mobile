import Foundation

struct UserDTO: Codable, Identifiable, Hashable {
    let id: String
    let email: String
    let name: String
    let orgName: String
}

struct Invoice: Codable, Identifiable, Hashable {
    let id: String
    let userId: String
    let number: String
    let customer: String
    let status: String
    let total: String
    let currency: String
    let dueDate: String
}

struct Expense: Codable, Identifiable, Hashable {
    let id: String
    let userId: String
    let merchant: String
    let category: String
    let amount: String
    let currency: String
    let status: String
    let date: String
}

struct AppNotification: Codable, Identifiable, Hashable {
    let id: String
    let userId: String
    let title: String
    let body: String
    let read: Bool
    let createdAt: String
}

struct LoginResponse: Codable {
    let token: String
    let refreshToken: String
    let user: UserDTO
}

struct ListResponse<T: Codable>: Codable {
    let items: [T]
}
