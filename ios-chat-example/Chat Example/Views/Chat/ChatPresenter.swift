import SwiftUI
import LoopsAIChatSDK

/// A pending request to present the SDK chat with a given intent and (optional)
/// product context. Identifiable so it can drive a `fullScreenCover(item:)`.
struct ChatRequest: Identifiable {
    let id = UUID()
    let intent: ChatIntent
    var product: Product? = nil
    var extraContext: [String: String]? = nil
    var entryPoint: String? = nil
    var presentation: ChatPresentation? = nil
    var overrides = ChatConfigOverrides()
}

/// Presents the Loops AI SDK chat as a bottom sheet or full-screen cover
/// (Profile → Chat Presentation), building config from `AppState`, firing the
/// request's intent on ready, and overlaying the analytics debug panel when
/// enabled. Attach once near the tab root and drive via a binding.
struct ChatPresenterModifier: ViewModifier {
    @Binding var request: ChatRequest?
    @Environment(AppState.self) private var appState

    private func request(for presentation: ChatPresentation) -> Binding<ChatRequest?> {
        Binding(
            get: { request.flatMap { ($0.presentation ?? appState.presentation) == presentation ? $0 : nil } },
            set: { if $0 == nil { request = nil } }
        )
    }

    func body(content: Content) -> some View {
        content
            .sheet(item: request(for: .sheet)) { request in
                LoopsChatScreen(request: request) { self.request = nil }
                    .presentationDetents([.large])
                    .presentationDragIndicator(.visible)
            }
            .fullScreenCover(item: request(for: .fullScreen)) { request in
                LoopsChatScreen(request: request) { self.request = nil }
            }
    }
}

extension View {
    /// Drive SDK chat presentation from a `ChatRequest?` binding.
    func loopsChat(request: Binding<ChatRequest?>) -> some View {
        modifier(ChatPresenterModifier(request: request))
    }
}

/// The presented chat surface: SDK WebView + optional analytics overlay.
private struct LoopsChatScreen: View {
    let request: ChatRequest
    let onClose: () -> Void
    @Environment(AppState.self) private var appState
    @Environment(BagStore.self) private var bag
    @Environment(CatalogStore.self) private var catalog

    var body: some View {
        LoopsChatContainer(
            config: appState.chatConfig(
                product: request.product,
                extraContext: request.extraContext,
                fresh: request.intent.startsFresh,
                initialSearchQuery: request.intent.searchQuery,
                productQuestion: request.intent.productQuestion,
                entryPoint: request.entryPoint ?? request.intent.defaultEntryPoint,
                overrides: request.overrides
            ),
            intent: request.intent,
            productContext: request.product?.sdkProductContext,
            analytics: appState.analytics,
            bag: bag,
            cartAdapter: appState.cartScenario == .handlerDetached
                ? nil
                : ShowcaseCartAdapter(bag: bag, catalog: catalog, scenarioProvider: { appState.cartScenario }),
            onClose: onClose,
            onCheckout: {
                onClose()
                appState.selectedTab = .bag
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.35) {
                    appState.isCheckoutPresented = true
                }
            }
        )
        // Respect the TOP safe area so the chat header isn't flush against the
        // sheet grabber / status bar (it looked cramped); still extend under the
        // bottom so the input bar reaches the home-indicator edge.
        .ignoresSafeArea(edges: .bottom)
        .overlay(alignment: .top) {
            if appState.showAnalyticsOverlay {
                AnalyticsOverlayView()
                    .padding(.horizontal, 12)
                    .padding(.top, 8)
            }
        }
        .onAppear {
            appState.chatOpenedOnce = true
        }
    }
}
