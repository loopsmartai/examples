import Foundation
import SwiftUI
import LoopsAIChatSDK

/// App-wide demo state: environment, locale, user context, and the analytics
/// log. Injected through the environment and consumed when building the SDK
/// chat configuration.
enum CartScenario: String, CaseIterable, Identifiable {
    case normal
    case slowNetwork
    case outOfStock
    case lowStockCap
    case productUnavailable
    case handlerDetached

    var id: String { rawValue }

    var title: String {
        switch self {
        case .normal: return "Normal"
        case .slowNetwork: return "Slow Network (1.5s)"
        case .outOfStock: return "Out of Stock"
        case .lowStockCap: return "Max Qty (2)"
        case .productUnavailable: return "Unavailable"
        case .handlerDetached: return "No Handler"
        }
    }

    var subtitle: String {
        switch self {
        case .normal: return "Standard cart rules (max 10/line, free shipping over 2,000 TRY)."
        case .slowNetwork: return "Delays cart writes by 1.5s to test loading states and double-tap protection."
        case .outOfStock: return "Replies OUT_OF_STOCK on addToCart to verify sold-out feedback."
        case .lowStockCap: return "Caps quantity at 2 per line to trigger MAX_QUANTITY quickly."
        case .productUnavailable: return "Replies PRODUCT_NOT_AVAILABLE on addToCart."
        case .handlerDetached: return "Omits cartHandler to verify cart UI hides cleanly without broken buttons."
        }
    }
}

enum AppTab: Hashable {
    case shop, search, bag, profile
}

@MainActor
@Observable
final class AppState {
    // Environment + locale (Profile tab).
        var environment: DemoEnvironment = DemoEnvironment(rawValue: UserDefaults.standard.string(forKey: "loops_showcase_environment") ?? "") ?? .production {
        didSet { UserDefaults.standard.set(environment.rawValue, forKey: "loops_showcase_environment") }
    }
    var locale: String = "en"
    var chatOpenedOnce: Bool = false
    var selectedTab: AppTab = .shop
    var isCheckoutPresented: Bool = false
    var presentation: ChatPresentation = .sheet
    private(set) var testResults: [String: TestResult] = AppState.loadTestResults()

    // Set by the Universal Link handlers; RootTabView consumes it to open chat.
    var pendingDeepLink: DeepLink?

    // Demo user context (Profile tab) → forwarded as `userContext`.
    var userId: String = ""
    var firstName: String = ""
    var email: String = ""

    // Debug.
    var showAnalyticsOverlay: Bool = false
    var cartScenario: CartScenario = .normal
    var isAgentAvailable: Bool? = nil
    let analytics = AnalyticsLog()

    func refreshAvailability() {
        let targetEnvironment = environment.sdkEnvironment
        isAgentAvailable = nil
        LoopsAIChat.fetchAvailability(agentId: LoopsConfig.agentId, environment: targetEnvironment) { [weak self] available in
            Task { @MainActor [weak self] in
                guard let self, self.environment.sdkEnvironment == targetEnvironment else { return }
                self.isAgentAvailable = available
            }
        }
    }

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
        cartScenario = .normal
        analytics.clear()
        bag.clear()
        LoopsAIChat.resetAllData()
    }

    func handleDeepLink(_ url: URL) {
        pendingDeepLink = DeepLink(url: url)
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
    func chatConfig(
        product: Product? = nil,
        extraContext: [String: String]? = nil,
        fresh: Bool = false,
        initialSearchQuery: String? = nil,
        productQuestion: LoopsProductQuestion? = nil,
        entryPoint: String? = nil,
        overrides: ChatConfigOverrides = ChatConfigOverrides()
    ) -> LoopsAIChatConfig {
        let context: LoopsAIChatContext? = {
            var productContext = product?.sdkProductContext
            if let extraContext, !extraContext.isEmpty {
                productContext = (productContext ?? [:]).merging(extraContext) { _, new in new }
            }
            if productContext == nil && userContext == nil { return nil }
            return LoopsAIChatContext(productContext: productContext, userContext: userContext)
        }()

        return LoopsAIChatConfig(
            agentId: LoopsConfig.agentId + (overrides.agentPath.map { "/\($0)" } ?? ""),
            environment: environment.sdkEnvironment,
            initialContext: context,
            locale: locale,
            showCloseButton: overrides.showCloseButton ?? true,
            closeButtonSlotWidth: overrides.closeButtonSlotWidth ?? 36,
            headerLayout: overrides.headerLayout,
            startFresh: fresh,
            productQuestion: productQuestion,
            entryPoint: entryPoint,
            initialSearchQuery: initialSearchQuery,
            initialSearchProductsOnly: true
        )
    }

    func testResult(for scenario: TestScenario) -> TestResult {
        testResults[scenario.id] ?? .untested
    }

    func setTestResult(_ result: TestResult, for scenario: TestScenario) {
        testResults[scenario.id] = result == .untested ? nil : result
        UserDefaults.standard.set(testResults.mapValues(\.rawValue), forKey: Self.testResultsKey)
    }

    func resetTestResults() {
        testResults = [:]
        UserDefaults.standard.removeObject(forKey: Self.testResultsKey)
    }

    private static let testResultsKey = "loops.testResults"

    private static func loadTestResults() -> [String: TestResult] {
        let stored = UserDefaults.standard.dictionary(forKey: testResultsKey) as? [String: String] ?? [:]
        return stored.compactMapValues(TestResult.init(rawValue:))
    }

    // MARK: - Commerce analytics (mirrors the web canonical dispatcher)

    /// Fans the app's own commerce events to the Loops sink, exactly like the web
    /// app's `trackCanonicalEvent`. `nil` endpoint → sink is a no-op (events still
    /// land in Captured Events). Constructed once; the SDK forces `channel:"ios"`.
    private let commerceDispatcher = LoopsAnalyticsDispatcher(
        sink: LoopsConfig.analyticsSinkURL.map { LoopsSinkAdapter(endpoint: $0) },
        customer: BlockAnalyticsAdapter(id: "google-analytics") { event in
            GoogleAnalyticsForwarder.forward(event)
        }
    )

    /// Emit a canonical native event: record it for the Captured Events panel and
    /// fan it to the Loops sink (live once `LoopsConfig.analyticsSinkURL` is set).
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

    /// GA4-style ecommerce item, mirroring the web `CanonicalEcommerceItem` shape.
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
