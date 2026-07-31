import Foundation
import LoopsAIChatSDK

/// Loops AI identifiers for the demo store. Only the agent id is required; the
/// organization, enabled flows, and theme resolve server-side from it.
enum LoopsConfig {
    static let placeholderAgentId = "YOUR_AGENT_ID"

    static let agentId = string("AGENT_ID") ?? placeholderAgentId

    static let chatHostURL = url("CHAT_HOST_URL")

    /// Optional Loops AI analytics ingest endpoint. While `nil`, the sink is a
    /// no-op and native commerce events still appear in Captured Events.
    static let analyticsSinkURL = url("ANALYTICS_SINK_URL")

    private static let values: [String: Any] = {
        guard let fileURL = Bundle.main.url(forResource: "LoopsConfig", withExtension: "plist"),
              let dictionary = NSDictionary(contentsOf: fileURL) as? [String: Any]
        else { return [:] }
        return dictionary
    }()

    private static func string(_ key: String) -> String? {
        guard let raw = values[key] as? String else { return nil }
        let trimmed = raw.trimmingCharacters(in: .whitespacesAndNewlines)
        return trimmed.isEmpty ? nil : trimmed
    }

    private static func url(_ key: String) -> URL? {
        guard let raw = string(key),
              let parsed = URL(string: raw),
              let scheme = parsed.scheme?.lowercased(),
              scheme == "https" || scheme == "http",
              parsed.host != nil
        else { return nil }
        return parsed
    }
}

/// User-facing environment switch for demos (Profile tab). Maps to the SDK's
/// `LoopsEnvironment`.
enum DemoEnvironment: String, CaseIterable, Identifiable {
    case production
    case custom

    var id: String { rawValue }

    var title: String {
        switch self {
        case .production: return "Production"
        case .custom: return "Custom host"
        }
    }

    var subtitle: String {
        switch self {
        case .production: return "chat.loopsai.com"
        case .custom: return LoopsConfig.chatHostURL?.absoluteString ?? "—"
        }
    }

    var sdkEnvironment: LoopsEnvironment {
        switch self {
        case .production: return .production
        case .custom:
            guard let url = LoopsConfig.chatHostURL else { return .production }
            return .custom(url)
        }
    }
}
