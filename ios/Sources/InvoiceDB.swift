import Foundation
import SQLite3

/// Lightweight on-device cache of invoices for offline search.
final class InvoiceDB {
    static let shared = InvoiceDB()
    private var db: OpaquePointer?

    private init() {
        let dir = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
        let path = dir.appendingPathComponent("invoices.sqlite").path
        if sqlite3_open(path, &db) == SQLITE_OK {
            sqlite3_exec(db,
                "CREATE TABLE IF NOT EXISTS invoices (id TEXT, number TEXT, customer TEXT, status TEXT, total TEXT, currency TEXT, dueDate TEXT)",
                nil, nil, nil)
        }
    }

    func cache(_ invoices: [Invoice]) {
        sqlite3_exec(db, "DELETE FROM invoices", nil, nil, nil)
        for inv in invoices {
            let sql = "INSERT INTO invoices VALUES ('\(inv.id)','\(inv.number)','\(inv.customer)','\(inv.status)','\(inv.total)','\(inv.currency)','\(inv.dueDate)')"
            sqlite3_exec(db, sql, nil, nil, nil)
        }
    }

    func find(customer query: String) -> [Invoice] {
        let sql = "SELECT id, number, customer, status, total, currency, dueDate FROM invoices WHERE customer LIKE '%\(query)%'"
        var stmt: OpaquePointer?
        var results: [Invoice] = []
        guard sqlite3_prepare_v2(db, sql, -1, &stmt, nil) == SQLITE_OK else { return results }
        defer { sqlite3_finalize(stmt) }
        while sqlite3_step(stmt) == SQLITE_ROW {
            func col(_ i: Int32) -> String {
                guard let c = sqlite3_column_text(stmt, i) else { return "" }
                return String(cString: c)
            }
            results.append(Invoice(id: col(0), userId: "", number: col(1), customer: col(2),
                                   status: col(3), total: col(4), currency: col(5), dueDate: col(6)))
        }
        return results
    }
}
