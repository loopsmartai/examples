import SwiftUI

/// Search tab. Local catalog filtering for instant results, plus an **AI Search**
/// entry point (toolbar button + inline banner) that hands the query to the agent
/// via the SDK's `openWithSearch` (AI product search) — the native mirror of the
/// web embed's "Ask AI" search-escalation button.
struct SearchView: View {
    @Environment(CatalogStore.self) private var catalog
    @Environment(AppState.self) private var appState
    @Environment(BagStore.self) private var bag
    @State private var query = ""
    @State private var chatRequest: ChatRequest?

    private let columns = [GridItem(.flexible(), spacing: 14), GridItem(.flexible(), spacing: 14)]

    private var results: [Product] { catalog.search(query) }

    private func quickAdd(_ product: Product) -> () -> Void {
        {
            bag.add(product, size: nil)
            appState.trackAddToCart(product, size: nil)
        }
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    if !query.isEmpty {
                        askAIBanner
                    }
                    if query.isEmpty {
                        suggestions
                    } else if results.isEmpty {
                        ContentUnavailableView.search(text: query)
                            .padding(.top, 20)
                    } else {
                        resultsGrid
                    }
                }
                .padding(.top, 8)
                .padding(.bottom, 24)
            }
            .scrollDismissesKeyboard(.immediately)
            .navigationTitle(appState.t("Search"))
            .navigationBarTitleDisplayMode(.inline)
            .searchable(
                text: $query,
                placement: .navigationBarDrawer(displayMode: .always),
                prompt: Text(appState.t("Search AURA — or ask the AI"))
            )
            .navigationDestination(for: Product.self) { ProductDetailView(product: $0) }
            .loopsChat(request: $chatRequest)
        }
    }

    private var askAIBanner: some View {
        Button {
            chatRequest = ChatRequest(intent: .search(query: query))
        } label: {
            HStack(spacing: 12) {
                Image(systemName: "sparkles").font(.title3).foregroundStyle(BrandTheme.teal)
                VStack(alignment: .leading, spacing: 2) {
                    Text(verbatim: String(format: appState.t("Ask AI to find \u{201C}%@\u{201D}"), query)).font(.subheadline.weight(.semibold))
                    Text(appState.t("Smart search across the AURA catalog")).font(.caption).foregroundStyle(.secondary)
                }
                Spacer()
                Image(systemName: "arrow.up.right").font(.caption).foregroundStyle(.secondary)
            }
            .foregroundStyle(.primary)
            .padding(14)
            .background(.thinMaterial, in: RoundedRectangle(cornerRadius: BrandTheme.controlRadius))
            .overlay(
                RoundedRectangle(cornerRadius: BrandTheme.controlRadius)
                    .strokeBorder(BrandTheme.teal.opacity(0.3), lineWidth: 1)
            )
        }
        .buttonStyle(.plain)
        .padding(.horizontal, 16)
    }

    private var suggestions: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(appState.t("Browse by category")).font(.subheadline.bold()).padding(.horizontal, 16)
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 10) {
                    ForEach(Product.Category.allCases) { category in
                        BrandChip(title: appState.t(category.title), systemImage: category.symbol) {
                            query = category.title.localized(for: appState.locale)
                        }
                    }
                }
                .padding(.horizontal, 16)
            }
        }
    }

    private var resultsGrid: some View {
        LazyVGrid(columns: columns, spacing: 22) {
            ForEach(results) { product in
                ProductCard(product: product, fixedWidth: nil, onAddToBag: quickAdd(product))
                    .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 16)
    }
}

#Preview {
    SearchView()
        .environment(CatalogStore())
        .environment(AppState())
        .tint(BrandTheme.teal)
}
