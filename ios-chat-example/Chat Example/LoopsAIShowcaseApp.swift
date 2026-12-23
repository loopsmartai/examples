import SwiftUI

/// Loops AI Showcase — a premium native demo store (catalog → PDP → VTO/chat)
/// that doubles as the canonical iOS SDK example.
///
/// - Products: the full AURA catalog (bundled `catalog.json`), pre-registered in
///   `productsV2` so the agent resolves them with no extra wiring.
/// - Agent: the VTO demo's `LOOPSAI_VTO_AGENT_ID` (see `LoopsConfig`).
/// - SDK: consumes the published `loopsai-sdk-ios` package (no internal edits).
@main
struct LoopsAIShowcaseApp: App {
    @State private var catalog = CatalogStore()
    @State private var bag = BagStore()
    @State private var appState = AppState()

    init() {
        GoogleAnalyticsForwarder.configureIfAvailable()
    }

    var body: some Scene {
        WindowGroup {
            RootTabView()
                .environment(catalog)
                .environment(bag)
                .environment(appState)
                .environment(\.locale, Locale(identifier: appState.locale))
                .preferredColorScheme(.light)
                .tint(BrandTheme.teal)
                .onContinueUserActivity(NSUserActivityTypeBrowsingWeb) { activity in
                    guard let url = activity.webpageURL else { return }
                    appState.handleDeepLink(url)
                }
                .onOpenURL { url in
                    appState.handleDeepLink(url)
                }
        }
    }
}
