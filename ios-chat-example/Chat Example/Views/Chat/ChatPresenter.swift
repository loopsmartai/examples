import SwiftUI
import LoopsAIChatSDK

/// A pending request to present the SDK chat with a given intent and (optional)
/// product context. Identifiable so it can drive a `fullScreenCover(item:)`.
struct ChatRequest: Identifiable {
    let id = UUID()
    let intent: ChatIntent
    var product: Product? = nil
    var extraContext: [String: String]? = nil
}

/// Presents the Loops AI SDK chat full-screen, building config from `AppState`,
/// firing the request's intent on ready, and overlaying the analytics debug
/// panel when enabled. Attach once near the tab root and drive via a binding.
struct ChatPresenterModifier: ViewModifier {
    @Binding var request: ChatRequest?

    func body(content: Content) -> some View {
        content
            // The sheet's own header owns the close button (grabber + trailing X),
            // so the SDK's native one stays off in config — one close affordance.
            .sheet(item: $request) { request in
                LoopsChatScreen(request: request) { self.request = nil }
                    .presentationDetents([.large])
                    .presentationDragIndicator(.visible)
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
    @Environment(CatalogStore.self) private var catalog

    var body: some View {
        VStack(spacing: 0) {
            header
            LoopsChatContainer(
                config: appState.chatConfig(product: request.product, extraContext: request.extraContext, fresh: request.intent.startsFresh),
                intent: request.intent,
                productContext: request.product?.sdkProductContext,
                analytics: appState.analytics,
                onProductLink: { appState.handleProductLink($0, catalog: catalog) },
                onClose: onClose
            )
            // The header takes the top; the SDK view still extends under the bottom
            // safe area so its input bar reaches the home-indicator edge.
            .ignoresSafeArea(edges: .bottom)
            .overlay(alignment: .top) {
                if appState.showAnalyticsOverlay {
                    AnalyticsOverlayView()
                        .padding(.horizontal, 12)
                        .padding(.top, 8)
                }
            }
        }
        .onAppear {
            appState.chatOpenedOnce = true
        }
    }

    private var header: some View {
        HStack {
            Spacer()
            Button(action: onClose) {
                Image(systemName: "xmark")
                    .font(.subheadline.weight(.semibold))
                    .foregroundStyle(.secondary)
                    .frame(width: 44, height: 44)
                    .contentShape(Circle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel(appState.t("Close chat"))
        }
        .padding(.trailing, 4)
    }
}
