import SwiftUI

/// Catalog home: brand header, gender toggle, then either category carousels
/// (editorial) or a single vertical grid (browse). Opens PDP on tap and exposes
/// the Liquid Glass "Ask AI" FAB.
struct ShopHomeView: View {
    @Binding var path: [Product]

    @Environment(CatalogStore.self) private var catalog
    @Environment(AppState.self) private var appState
    @State private var gender: Product.Gender? = .female
    @State private var layout: Layout = .carousels
    @State private var chatRequest: ChatRequest?

    enum Layout { case carousels, grid }

    private let gridColumns = [GridItem(.flexible(), spacing: 14), GridItem(.flexible(), spacing: 14)]

    var body: some View {
        NavigationStack(path: $path) {
            ZStack(alignment: .bottomTrailing) {
                ScrollView {
                    VStack(alignment: .leading, spacing: 20) {
                        genderToggle
                        if let error = catalog.loadError {
                            errorState(error)
                        } else if layout == .carousels {
                            carousels
                        } else {
                            grid
                        }
                    }
                    .padding(.vertical, 12)
                    .padding(.bottom, 96)
                }
                .navigationTitle("AURA")
                .toolbar { layoutToggle }
                .navigationDestination(for: Product.self) { ProductDetailView(product: $0) }

                if !appState.chatOpenedOnce {
                    ChatFAB { chatRequest = ChatRequest(intent: .open) }
                        .padding(.trailing, 20)
                        .padding(.bottom, 16)
                }
            }
            .loopsChat(request: $chatRequest)
        }
    }

    // MARK: - Sections

    private var genderToggle: some View {
        HStack(spacing: 10) {
            ForEach([Product.Gender.female, .male]) { option in
                BrandChip(title: appState.t(option.title), isSelected: gender == option) {
                    withAnimation(.snappy) { gender = option }
                }
            }
            Spacer()
        }
        .padding(.horizontal, 16)
    }

    private var carousels: some View {
        ForEach(catalog.sections(gender: gender), id: \.category) { section in
            VStack(alignment: .leading, spacing: 12) {
                sectionHeader(section.category, count: section.items.count)
                ScrollView(.horizontal, showsIndicators: false) {
                    LazyHStack(spacing: 14) {
                        ForEach(section.items) { product in
                            NavigationLink(value: product) { ProductCard(product: product) }
                                .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal, 16)
                }
                .scrollTargetBehavior(.viewAligned)
            }
        }
    }

    private var grid: some View {
        LazyVGrid(columns: gridColumns, spacing: 22) {
            ForEach(catalog.products(gender: gender)) { product in
                NavigationLink(value: product) {
                    ProductCard(product: product, fixedWidth: nil)
                }
                .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 16)
    }

    private func sectionHeader(_ category: Product.Category, count: Int) -> some View {
        HStack(spacing: 8) {
            Image(systemName: category.symbol).font(.subheadline).foregroundStyle(BrandTheme.teal)
            Text(appState.t(category.title)).font(BrandTheme.display(20, weight: .semibold))
            Text("\(count)").font(.caption).foregroundStyle(.secondary)
            Spacer()
        }
        .padding(.horizontal, 16)
    }

    private var layoutToggle: some ToolbarContent {
        ToolbarItem(placement: .topBarTrailing) {
            Button {
                withAnimation(.snappy) { layout = layout == .carousels ? .grid : .carousels }
            } label: {
                Image(systemName: layout == .carousels ? "square.grid.2x2" : "rectangle.grid.1x2")
            }
            .accessibilityLabel(layout == .carousels ? appState.t("Grid view") : appState.t("Carousel view"))
        }
    }

    private func errorState(_ message: String) -> some View {
        ContentUnavailableView(
            appState.t("Catalog unavailable"),
            systemImage: "exclamationmark.triangle",
            description: Text(message)
        )
        .padding(.top, 40)
    }
}

#Preview {
    @Previewable @State var path: [Product] = []
    ShopHomeView(path: $path)
        .environment(CatalogStore())
        .environment(BagStore())
        .environment(AppState())
        .tint(BrandTheme.teal)
}
