import SwiftUI
import LoopsAIChatSDK

/// What to do once the chat bridge is ready. The SDK is presented the same way
/// for every action; only the post-`onReady` trigger differs.
enum ChatIntent: Equatable {
    /// Just open the assistant (FAB / "Ask AI").
    case open
    /// Trigger virtual try-on for a product (SDK `startVirtualTryOn`).
    case virtualTryOn(product: [String: String])
    /// Trigger size guidance (SDK `suggestSize`).
    case suggestSize
    /// AI search for a query (SDK `openWithSearch`,.
    case search(query: String)
    /// Quote a product so its card appears above the input and the user can ask
    /// about it (SDK `quoteProduct`,. Carries the product context
    /// itself — it is NOT passed as `productContext`, so no auto-message is sent.
    case askAboutProduct(product: [String: String])
    case askProductQuestion(question: LoopsProductQuestion)

    /// Whether this entry point should start a brand-new conversation instead of
    /// resuming the last one. "Ask AI" search is a fresh context; the rest
    /// continue where the user left off.
    var startsFresh: Bool {
        if case .search = self { return true }
        return false
    }

    var searchQuery: String? {
        if case .search(let query) = self { return query }
        return nil
    }

    var productQuestion: LoopsProductQuestion? {
        if case .askProductQuestion(let question) = self { return question }
        return nil
    }

    var defaultEntryPoint: String {
        switch self {
        case .open: return "showcase_open"
        case .virtualTryOn: return "showcase_pdp_vto"
        case .suggestSize: return "showcase_pdp_size"
        case .search: return "showcase_search"
        case .askAboutProduct: return "showcase_pdp_ask"
        case .askProductQuestion: return "showcase_pdp_question"
        }
    }
}

/// SwiftUI wrapper around `LoopsAIChatViewController` that:
///  - presents the published SDK chat (`mode=sdk` web runtime),
///  - re-applies `productContext` on appear (SPA-style `updateContext`),
///  - fires a one-shot `ChatIntent` on `onReady`,
///  - forwards Part A analytics events to the demo's `AnalyticsLog`.
///
/// It does **not** touch SDK internals — it only consumes the public surface.
struct LoopsChatContainer: UIViewControllerRepresentable {
    let config: LoopsAIChatConfig
    let intent: ChatIntent
    /// Context re-pushed once the bridge is ready (PDP navigation).
    var productContext: [String: String]?
    let analytics: AnalyticsLog
    let bag: BagStore
    let cartAdapter: ShowcaseCartAdapter?
    var onClose: () -> Void
    var onCheckout: () -> Void = {}

    func makeCoordinator() -> Coordinator {
        Coordinator(intent: intent, productContext: productContext, analytics: analytics, bag: bag, onClose: onClose, onCheckout: onCheckout)
    }

    func makeUIViewController(context: Context) -> LoopsAIChatViewController {
        let vc = LoopsAIChatViewController(config: config, delegate: context.coordinator, cartHandler: cartAdapter)
        context.coordinator.viewController = vc
        context.coordinator.cartAdapter = cartAdapter
        context.coordinator.bindBagSync()
        return vc
    }

    func updateUIViewController(_ uiViewController: LoopsAIChatViewController, context: Context) {
        context.coordinator.onClose = onClose
        context.coordinator.onCheckout = onCheckout
        context.coordinator.cartAdapter = cartAdapter
        uiViewController.cartHandler = cartAdapter
        uiViewController.delegate = context.coordinator
    }

    static func dismantleUIViewController(_ uiViewController: LoopsAIChatViewController, coordinator: Coordinator) {
        coordinator.unbindBagSync()
    }

    final class Coordinator: NSObject, LoopsAIChatDelegate {
        private let intent: ChatIntent
        private let productContext: [String: String]?
        private let analytics: AnalyticsLog
        private let bag: BagStore
        var onClose: () -> Void
        var onCheckout: () -> Void
        weak var viewController: LoopsAIChatViewController?
        var cartAdapter: ShowcaseCartAdapter?
        private var didFireIntent = false

        init(
            intent: ChatIntent,
            productContext: [String: String]?,
            analytics: AnalyticsLog,
            bag: BagStore,
            onClose: @escaping () -> Void,
            onCheckout: @escaping () -> Void
        ) {
            self.intent = intent
            self.productContext = productContext
            self.analytics = analytics
            self.bag = bag
            self.onClose = onClose
            self.onCheckout = onCheckout
        }

        @MainActor
        func bindBagSync() {
            bag.onChange = { [weak self] in
                guard let self, let vc = self.viewController, let adapter = self.cartAdapter else { return }
                vc.notifyCartUpdated(adapter.snapshot())
            }
        }

        @MainActor
        func unbindBagSync() {
            bag.onChange = nil
        }

        // MARK: - LoopsAIChatDelegate

        func loopsAIChatDidBecomeReady(_ viewController: LoopsAIChatViewController) {
            if let productContext {
                viewController.updateContext(LoopsAIChatContext(productContext: productContext))
            }
            if let adapter = cartAdapter {
                viewController.notifyCartUpdated(adapter.snapshot())
            }
            fireIntentIfNeeded(on: viewController)
        }

        func loopsAIChat(_ viewController: LoopsAIChatViewController, didEmitAnalyticsEvent event: LoopsAnalyticsEvent) {
            // Delivered on the main thread by the bridge; the app module is
            // MainActor-isolated, so record directly. The SDK dictates the shape —
            // `event.payload` is the canonical Part A envelope (`channel:"ios"`).
            analytics.record(event.payload)
            GoogleAnalyticsForwarder.forward(event)
        }

        func loopsAIChatDidRequestClose(_ viewController: LoopsAIChatViewController) {
            onClose()
        }

        func loopsAIChat(_ viewController: LoopsAIChatViewController, didRequestOpenURL url: URL) {
            let normalized = url.absoluteString.trimmingCharacters(in: CharacterSet(charactersIn: "/"))
            if normalized == ShowcaseCartAdapter.checkoutURL {
                onCheckout()
            } else {
                viewController.presentInAppBrowser(url: url)
            }
        }

        // MARK: - Intent

        private func fireIntentIfNeeded(on vc: LoopsAIChatViewController) {
            guard !didFireIntent else { return }
            didFireIntent = true

            switch intent {
            case .open:
                break
            case .suggestSize:
                vc.suggestSize()
            case .virtualTryOn(let product):
                vc.startVirtualTryOn(product: product)
            case .search:
                break
            case .askAboutProduct(let product):
                // Quote the product (card above the input) so the user asks their
                // own question —
                // embed's "Ask about this product". No auto-message is sent.
                vc.quoteProduct(product: product)
            case .askProductQuestion:
                break
            }
        }
    }
}
