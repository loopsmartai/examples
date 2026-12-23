import SwiftUI

/// Root tab bar. Standard SwiftUI `TabView` auto-adopts the iOS 26 Liquid Glass
/// tab bar — no custom glass needed on the content layer.
struct RootTabView: View {
    @Environment(AppState.self) private var appState
    @Environment(BagStore.self) private var bag
    @Environment(CatalogStore.self) private var catalog
    @State private var chatRequest: ChatRequest?

    @State private var dragOffset: CGSize = .zero
    @State private var accumulatedOffset: CGSize = .zero

    var body: some View {
        GeometryReader { geometry in
            ZStack(alignment: .bottomTrailing) {
                TabView(selection: Binding(
                    get: { appState.selectedTab },
                    set: { appState.selectedTab = $0 }
                )) {
                    Tab(appState.t("Shop"), systemImage: "bag.fill", value: AppTab.shop) {
                        ShopHomeView()
                    }
                    Tab(appState.t("Search"), systemImage: "sparkle.magnifyingglass", value: AppTab.search) {
                        SearchView()
                    }
                    Tab(appState.t("Bag"), systemImage: "handbag.fill", value: AppTab.bag) {
                        BagView()
                    }
                    .badge(bag.count)
                    Tab(appState.t("Profile"), systemImage: "person.fill", value: AppTab.profile) {
                        ProfileView()
                    }
                }

                if appState.chatOpenedOnce && chatRequest == nil {
                    ChatFAB { chatRequest = ChatRequest(intent: .open, entryPoint: "showcase_fab") }
                        .offset(dragOffset)
                        .gesture(
                            DragGesture(minimumDistance: 5)
                                .onChanged { value in
                                    let availableSize = geometry.size
                                    let buttonSize: CGFloat = 60
                                    let paddingTrailing: CGFloat = 20
                                    let paddingBottom: CGFloat = 72

                                    let minWidth = -(availableSize.width - buttonSize - paddingTrailing * 2)
                                    let maxWidth: CGFloat = 0

                                    let minHeight = -(availableSize.height - buttonSize - paddingBottom - 80)
                                    let maxHeight: CGFloat = 20

                                    let newWidth = min(max(accumulatedOffset.width + value.translation.width, minWidth), maxWidth)
                                    let newHeight = min(max(accumulatedOffset.height + value.translation.height, minHeight), maxHeight)
                                    dragOffset = CGSize(width: newWidth, height: newHeight)
                                }
                                .onEnded { value in
                                    accumulatedOffset = dragOffset
                                }
                        )
                        .padding(.trailing, 20)
                        .padding(.bottom, 72)
                        .transition(.move(edge: .bottom).combined(with: .opacity))
                }
            }
        }
        .loopsChat(request: $chatRequest)
        .animation(.spring, value: appState.chatOpenedOnce)
        .sheet(isPresented: Binding(
            get: { appState.isCheckoutPresented },
            set: { appState.isCheckoutPresented = $0 }
        )) {
            CheckoutSheetView()
        }
        .onChange(of: appState.pendingDeepLink?.id) { _, _ in
            guard let link = appState.pendingDeepLink else { return }
            let product = link.productCode.flatMap { catalog.product(code: $0) }
            chatRequest = ChatRequest(
                intent: .open,
                product: product,
                extraContext: link.queryParameters.isEmpty ? nil : link.queryParameters
            )
            appState.pendingDeepLink = nil
        }
    }
}

#Preview {
    RootTabView()
        .environment(CatalogStore())
        .environment(BagStore())
        .environment(AppState())
        .tint(BrandTheme.teal)
}
