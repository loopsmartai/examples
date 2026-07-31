import SwiftUI
import UIKit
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
    /// AI search for a query (SDK `openWithSearch`).
    case search(query: String)
    /// Quote a product so its card appears above the input and the user can ask
    /// about it (SDK `quoteProduct`). Carries the product context
    /// itself — it is NOT passed as `productContext`, so no auto-message is sent.
    case askAboutProduct(product: [String: String])

    /// Whether this entry point should start a brand-new conversation instead of
    /// resuming the last one. "Ask AI" search is a fresh context; the rest
    /// continue where the user left off.
    var startsFresh: Bool {
        if case .search = self { return true }
        return false
    }
}

/// SwiftUI wrapper around `LoopsAIChatViewController` that:
///  - presents the SDK chat (`mode=sdk` web runtime),
///  - re-applies `productContext` on appear (SPA-style `updateContext`),
///  - fires a one-shot `ChatIntent` once the bridge is ready,
///  - forwards analytics events to the demo's `AnalyticsLog`.
///
/// It only consumes the SDK's public surface.
struct LoopsChatContainer: UIViewControllerRepresentable {
    let config: LoopsAIChatConfig
    let intent: ChatIntent
    /// Context re-pushed once the bridge is ready (PDP navigation).
    var productContext: [String: String]?
    let analytics: AnalyticsLog
    var onProductLink: (URL) -> Bool
    var onClose: () -> Void

    func makeCoordinator() -> Coordinator {
        Coordinator(
            intent: intent,
            productContext: productContext,
            analytics: analytics,
            onProductLink: onProductLink,
            onClose: onClose
        )
    }

    func makeUIViewController(context: Context) -> LoopsAIChatViewController {
        let vc = OverlayResettingChatViewController(config: config, delegate: context.coordinator)
        context.coordinator.viewController = vc
        return vc
    }

    func updateUIViewController(_ uiViewController: LoopsAIChatViewController, context: Context) {
        context.coordinator.onClose = onClose
        uiViewController.delegate = context.coordinator
    }

    final class Coordinator: NSObject, LoopsAIChatDelegate {
        private let intent: ChatIntent
        private let productContext: [String: String]?
        private let analytics: AnalyticsLog
        private let onProductLink: (URL) -> Bool
        var onClose: () -> Void
        weak var viewController: LoopsAIChatViewController?
        private var didFireIntent = false

        init(
            intent: ChatIntent,
            productContext: [String: String]?,
            analytics: AnalyticsLog,
            onProductLink: @escaping (URL) -> Bool,
            onClose: @escaping () -> Void
        ) {
            self.intent = intent
            self.productContext = productContext
            self.analytics = analytics
            self.onProductLink = onProductLink
            self.onClose = onClose
        }

        // MARK: - LoopsAIChatDelegate

        func loopsAIChatDidBecomeReady(_ viewController: LoopsAIChatViewController) {
            // Re-apply context now that the bridge is live (SPA navigation).
            if let productContext {
                viewController.updateContext(LoopsAIChatContext(productContext: productContext))
            }
            fireIntentIfNeeded(on: viewController)
        }

        func loopsAIChat(_ viewController: LoopsAIChatViewController, didEmitAnalyticsEvent event: LoopsAnalyticsEvent) {
            // Delivered on the main thread by the bridge; the app module is
            // MainActor-isolated, so record directly. The SDK dictates the shape —
            // `event.payload` is the canonical envelope (`channel:"ios"`).
            analytics.record(event.payload)
            GoogleAnalyticsForwarder.forward(event)
        }

        func loopsAIChatDidRequestClose(_ viewController: LoopsAIChatViewController) {
            viewController.closeOverlays()
            onClose()
        }

        func loopsAIChat(_ viewController: LoopsAIChatViewController, didRequestOpenURL url: URL) {
            guard onProductLink(url) else {
                viewController.presentInAppBrowser(url: url)
                return
            }
            viewController.closeOverlays()
            onClose()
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
            case .search(let query):
                // Native AI **product** search. Without productsOnly the query
                // escalates into the conversation and looks like an ordinary
                // chat message.
                vc.openWithSearch(query, productsOnly: true)
            case .askAboutProduct(let product):
                // Quote the product (card above the input) so the user asks their
                // own question via `quoteProduct`. No auto-message is sent.
                vc.quoteProduct(product: product)
            }
        }
    }
}

private final class OverlayResettingChatViewController: LoopsAIChatViewController {
    override func willMove(toParent parent: UIViewController?) {
        if parent == nil { closeOverlays() }
        super.willMove(toParent: parent)
    }

    override func viewDidDisappear(_ animated: Bool) {
        if isBeingDismissed || isMovingFromParent { closeOverlays() }
        super.viewDidDisappear(animated)
    }

    deinit {
        closeOverlays()
    }
}
