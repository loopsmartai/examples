import Foundation
import Observation

/// Captures Part A canonical analytics events delivered by the SDK
/// (`didEmitAnalyticsEvent`, so the demo can
/// show a live "events" debug overlay. The SDK dictates the payload — it
/// delivers the canonical event as-is with `channel:"ios"` (CONTRACT
/// OPEN #2 resolved).
@MainActor
@Observable
final class AnalyticsLog {
    struct Entry: Identifiable {
        let id = UUID()
        let sequence: Int
        let name: String
        let channel: String
        let raw: [String: Any]

        /// Pretty-printed JSON for the overlay detail view.
        var prettyJSON: String {
            guard
                let data = try? JSONSerialization.data(
                    withJSONObject: raw,
                    options: [.prettyPrinted, .sortedKeys]
                ),
                let string = String(data: data, encoding: .utf8)
            else { return "\(raw)" }
            return string
        }
    }

    private(set) var entries: [Entry] = []
    private var counter = 0

    var count: Int { entries.count }

    func record(_ event: [String: Any]) {
        counter += 1
        let name = (event["event"] as? String) ?? "unknown"
        let channel = (event["channel"] as? String) ?? "—"
        // Newest first for the overlay.
        entries.insert(Entry(sequence: counter, name: name, channel: channel, raw: event), at: 0)
    }

    func clear() {
        entries.removeAll()
        counter = 0
    }
}
