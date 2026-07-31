import Foundation
import SwiftUI
import LoopsAIChatSDK

/// App-wide demo state: environment, locale, user context, and the analytics
/// log. Injected through the environment and consumed when building the SDK
/// chat configuration.
@MainActor
@Observable
final class AppState {
    // Environment + locale (Profile tab).
    var environment: DemoEnvironment = LoopsConfig.chatHostURL == nil ? .production : .custom
    var locale: String = "en"
    var chatOpenedOnce: Bool = false

    // Set by the Universal Link handlers and by chat product links; RootTabView
    // consumes it to open the product page (or the chat for non-product links).
    var pendingDeepLink: DeepLink?

    // Demo user context (Profile tab) → forwarded as `userContext`.
    var userId: String = ""
    var firstName: String = ""
    var email: String = ""

    // Debug.
    var showAnalyticsOverlay: Bool = false
    let analytics = AnalyticsLog()

    static let localeOptions = ["en", "tr"]

    /// Localize `key` for the **in-app** language picker (Profile → Language).
    /// SwiftUI `Text("literal")` resolves `LocalizedStringKey` against the *device*
    /// language, so it ignores the picker; routing user-facing strings through this
    /// makes the whole native UI follow the toggle instantly. Mirrors the web
    /// runtime, which already switches via the `locale` URL param.
    func t(_ key: String) -> String { key.localized(for: locale) }

    /// Wipe all demo + SDK data in one shot (Profile → Developer → Reset all data):
    /// clears the bag, captured analytics events and user context, and resets the
    /// SDK — warm WebViews, the native session, and the web runtime's persisted
    /// data (cookies / localStorage). Language + environment preferences are kept.
    /// The next chat open is a brand-new conversation.
    func resetAllData(bag: BagStore) {
        userId = ""
        firstName = ""
        email = ""
        showAnalyticsOverlay = false
        analytics.clear()
        bag.clear()
        LoopsAIChat.resetAllData()
    }

    func handleDeepLink(_ url: URL, catalog: CatalogStore) {
        pendingDeepLink = DeepLink(url: url, catalog: catalog)
    }

    func handleProductLink(_ url: URL, catalog: CatalogStore) -> Bool {
        guard let link = DeepLink(url: url, catalog: catalog), link.product != nil else { return false }
        pendingDeepLink = link
        return true
    }

    /// `userContext` payload, or `nil` when nothing is set.
    var userContext: [String: String]? {
        var context: [String: String] = [:]
        if !userId.isEmpty { context["userId"] = userId }
        if !firstName.isEmpty { context["firstName"] = firstName }
        if !email.isEmpty { context["email"] = email }
        return context.isEmpty ? nil : context
    }

    /// Builds the SDK chat config for the current environment/locale, optionally
    /// seeding the current product as `productContext`. Pass `fresh: true` for
    /// entry points that should start a new conversation (e.g. "Ask AI" search)
    /// rather than resuming the last one.
    func chatConfig(product: Product? = nil, extraContext: [String: String]? = nil, fresh: Bool = false) -> LoopsAIChatConfig {
        let context: LoopsAIChatContext? = {
            var productContext = product?.sdkProductContext
            if let extraContext, !extraContext.isEmpty {
                productContext = (productContext ?? [:]).merging(extraContext) { _, new in new }
            }
            if productContext == nil && userContext == nil { return nil }
            return LoopsAIChatContext(productContext: productContext, userContext: userContext)
        }()

        return LoopsAIChatConfig(
            agentId: LoopsConfig.agentId,
            environment: environment.sdkEnvironment,
            initialContext: context,
            locale: locale,
            // The chat sheet's own header draws the close button — hide the native X.
            showCloseButton: false,
            startFresh: fresh
        )
    }

    // MARK: - Commerce analytics

    /// Fans the app's own commerce events to the Loops AI analytics sink. A `nil`
    /// endpoint makes the sink a no-op (events still land in Captured Events).
    /// Constructed once; the SDK forces `channel:"ios"`.
    private let commerceDispatcher = LoopsAnalyticsDispatcher(
        sink: LoopsConfig.analyticsSinkURL.map { LoopsSinkAdapter(endpoint: $0) },
        customer: BlockAnalyticsAdapter(id: "google-analytics") { event in
            GoogleAnalyticsForwarder.forward(event)
        }
    )

    /// Emit a canonical native event: record it for the Captured Events panel and
    /// fan it to the Loops AI analytics sink (live once `LoopsConfig.analyticsSinkURL` is set).
    func track(_ event: String, params: [String: Any]) {
        var enriched = params
        enriched["loops_agent_id"] = LoopsConfig.agentId
        let canonical = LoopsAnalyticsEvent(
            event: event,
            params: enriched,
            context: LoopsAnalyticsContext(locale: locale)
        )
        analytics.record(canonical.payload)
        commerceDispatcher.dispatch(canonical)
    }

    func trackAddToCart(_ product: Product, size: String?) {
        track("add_to_cart", params: ecommerce(items: [item(product, size: size, quantity: 1)], value: product.price))
    }

    func trackBeginCheckout(_ lines: [BagStore.Line], total: Double) {
        track("begin_checkout", params: ecommerce(items: lines.map { item($0.product, size: $0.size, quantity: $0.quantity) }, value: total))
    }

    func trackPurchase(_ lines: [BagStore.Line], total: Double, transactionId: String) {
        var params = ecommerce(items: lines.map { item($0.product, size: $0.size, quantity: $0.quantity) }, value: total)
        params["transaction_id"] = transactionId
        track("purchase", params: params)
    }

    /// GA4-style ecommerce item.
    private func item(_ product: Product, size: String?, quantity: Int) -> [String: Any] {
        var dict: [String: Any] = [
            "item_id": product.code,
            "item_name": product.name,
            "item_category": product.category.rawValue,
            "price": Int(product.price),
            "quantity": quantity,
        ]
        if let size { dict["item_variant"] = size }
        return dict
    }

    private func ecommerce(items: [[String: Any]], value: Double) -> [String: Any] {
        [
            "currency": "TRY",
            "value": Int(value),
            "ecommerce": ["items": items],
        ]
    }
}
