import Foundation

/// Writes a saved report into the app's Documents directory.
enum ReportExporter {
    @discardableResult
    static func save(name: String, contents: String) -> URL? {
        let dir = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
        let dest = dir.appendingPathComponent(name)
        do {
            try contents.data(using: .utf8)?.write(to: dest)
            return dest
        } catch {
            return nil
        }
    }
}
