import SwiftUI

/// Search tab. Local catalog filtering for instant results, plus an **AI Search**
/// entry point inside the search field that hands the query to the agent via the
/// SDK's `openWithSearch` (AI product search) — the native mirror of the web
/// embed's "Ask AI" search-escalation button.
struct SearchView: View {
    @Binding var path: [Product]

    @Environment(CatalogStore.self) private var catalog
    @Environment(AppState.self) private var appState
    @State private var query = ""
    @State private var chatRequest: ChatRequest?
    @FocusState private var isSearchFieldFocused: Bool

    private let columns = [GridItem(.flexible(), spacing: 14), GridItem(.flexible(), spacing: 14)]

    private var results: [Product] { catalog.search(query) }

    var body: some View {
        NavigationStack(path: $path) {
            VStack(spacing: 0) {
                searchField
                ScrollView {
                    VStack(alignment: .leading, spacing: 16) {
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
            }
            .navigationTitle(appState.t("Search"))
            .navigationBarTitleDisplayMode(.inline)
            .navigationDestination(for: Product.self) { ProductDetailView(product: $0) }
            .loopsChat(request: $chatRequest)
        }
    }

    private var searchField: some View {
        HStack(spacing: 10) {
            Image(systemName: "magnifyingglass").foregroundStyle(.secondary)
            TextField(appState.t("Search AURA — or ask the AI"), text: $query)
                .autocorrectionDisabled()
                .submitLabel(.search)
                .focused($isSearchFieldFocused)
                .onSubmit { isSearchFieldFocused = false }
            askAIPill
        }
        .padding(.leading, 14)
        .padding(.trailing, 8)
        .padding(.vertical, 8)
        .background(.thinMaterial, in: RoundedRectangle(cornerRadius: BrandTheme.controlRadius))
        .overlay(
            RoundedRectangle(cornerRadius: BrandTheme.controlRadius)
                .strokeBorder(BrandTheme.teal.opacity(0.3), lineWidth: 1)
        )
        .padding(.horizontal, 16)
        .padding(.vertical, 8)
    }

    private var askAIPill: some View {
        Button {
            isSearchFieldFocused = false
            chatRequest = ChatRequest(intent: .search(query: query))
        } label: {
            HStack(spacing: 6) {
                SparkleIcon(tint: BrandTheme.ink)
                Text(appState.t("Ask AI")).font(.subheadline.weight(.medium))
            }
            .foregroundStyle(BrandTheme.ink)
            .padding(.horizontal, 12)
            .padding(.vertical, 7)
            .background(BrandTheme.gradient, in: Capsule())
        }
        .buttonStyle(.plain)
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
                NavigationLink(value: product) { ProductCard(product: product, fixedWidth: nil) }
                    .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 16)
    }
}

#Preview {
    @Previewable @State var path: [Product] = []
    SearchView(path: $path)
        .environment(CatalogStore())
        .environment(AppState())
        .tint(BrandTheme.teal)
}
