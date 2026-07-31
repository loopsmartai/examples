import SwiftUI

/// Root tab bar. Standard SwiftUI `TabView` auto-adopts the iOS 26 Liquid Glass
/// tab bar — no custom glass needed on the content layer.
struct RootTabView: View {
    @Environment(AppState.self) private var appState
    @Environment(BagStore.self) private var bag
    @State private var chatRequest: ChatRequest?
    @State private var selectedTab: TabID = .shop
    @State private var shopPath: [Product] = []
    @State private var searchPath: [Product] = []

    @State private var dragOffset: CGSize = .zero
    @State private var accumulatedOffset: CGSize = .zero

    private enum TabID: Hashable { case shop, search, bag, profile }

    private var isShowingProductDetail: Bool {
        switch selectedTab {
        case .shop: !shopPath.isEmpty
        case .search: !searchPath.isEmpty
        case .bag, .profile: false
        }
    }

    var body: some View {
        GeometryReader { geometry in
            ZStack(alignment: .bottomTrailing) {
                TabView(selection: $selectedTab) {
                    Tab(appState.t("Shop"), systemImage: "bag.fill", value: TabID.shop) {
                        ShopHomeView(path: $shopPath)
                    }
                    Tab(appState.t("Search"), systemImage: "sparkle.magnifyingglass", value: TabID.search) {
                        SearchView(path: $searchPath)
                    }
                    Tab(appState.t("Bag"), systemImage: "handbag.fill", value: TabID.bag) {
                        BagView()
                    }
                    .badge(bag.count)
                    Tab(appState.t("Profile"), systemImage: "person.fill", value: TabID.profile) {
                        ProfileView()
                    }
                }

                if appState.chatOpenedOnce && chatRequest == nil && !isShowingProductDetail {
                    ChatFAB { chatRequest = ChatRequest(intent: .open) }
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
        .onChange(of: appState.pendingDeepLink?.id) { _, _ in
            guard let link = appState.pendingDeepLink else { return }
            appState.pendingDeepLink = nil
            if let product = link.product {
                selectedTab = .shop
                shopPath.append(product)
            } else {
                chatRequest = ChatRequest(
                    intent: .open,
                    extraContext: link.queryParameters.isEmpty ? nil : link.queryParameters
                )
            }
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
