import Foundation
import LoopsAIChatSDK

#if canImport(FirebaseCore) && canImport(FirebaseAnalytics)
import FirebaseCore
import FirebaseAnalytics

enum GoogleAnalyticsForwarder {
    static func configureIfAvailable() {
        guard Bundle.main.url(forResource: "GoogleService-Info", withExtension: "plist") != nil else { return }
        if FirebaseApp.app() == nil { FirebaseApp.configure() }
    }

    static func forward(_ event: LoopsAnalyticsEvent) {
        guard FirebaseApp.app() != nil else { return }
        Analytics.logEvent(event.event, parameters: ga4Parameters(from: event.payload))
    }

    private static func ga4Parameters(from payload: [String: Any]) -> [String: Any] {
        var params: [String: Any] = [:]
        for (key, value) in payload where key != "event" && key != "ecommerce" && key != "schema_version" {
            if let string = value as? String { params[key] = string }
            else if let number = value as? NSNumber { params[key] = number }
        }
        if let ecommerce = payload["ecommerce"] as? [String: Any] {
            for (key, value) in scalarFields(ecommerce)
            where payload[key] == nil && key != "event" && key != "schema_version" && key != "ecommerce" && key != "items" {
                params[key] = value
            }
            if let items = ecommerce["items"] as? [[String: Any]] {
                params[AnalyticsParameterItems] = items.map(scalarFields)
            }
        }
        return params
    }

    private static func scalarFields(_ item: [String: Any]) -> [String: Any] {
        item.reduce(into: [String: Any]()) { result, pair in
            if let string = pair.value as? String { result[pair.key] = string }
            else if let number = pair.value as? NSNumber { result[pair.key] = number }
        }
    }
}
#else
enum GoogleAnalyticsForwarder {
    static func configureIfAvailable() {}
    static func forward(_ event: LoopsAnalyticsEvent) {}
}
#endif
