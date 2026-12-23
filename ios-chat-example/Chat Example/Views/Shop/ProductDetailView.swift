import SwiftUI
import LoopsAIChatSDK

/// Product detail page. The hub for SDK actions: every AI action presents the
/// chat carrying this product as `productContext`. Because the product is
/// pre-registered in `productsV2`, VTO / size / Q&A resolve with no extra wiring.
struct ProductDetailView: View {
    let product: Product

    @Environment(CatalogStore.self) private var catalog
    @Environment(BagStore.self) private var bag
    @Environment(AppState.self) private var appState
    @State private var selectedSize: String?
    @State private var chatRequest: ChatRequest?
    @State private var addedToBag = false
    @State private var productQuestions: [String] = []
    @State private var resolvedQuestionProduct: [String: String]?

    var body: some View {
        GeometryReader { proxy in
            ScrollView {
                VStack(alignment: .leading, spacing: 20) {
                    hero(topInset: proxy.safeAreaInsets.top, screenHeight: proxy.size.height)
                    VStack(alignment: .leading, spacing: 20) {
                        titleBlock
                        Divider()
                        sizeSelector
                        aiActions
                        Divider()
                        related
                    }
                    .padding(.horizontal, 20)
                }
                .padding(.bottom, 40)
            }
            .ignoresSafeArea(edges: .top)
            .safeAreaInset(edge: .bottom, spacing: 0) {
                stickyAddToBag
            }
        }
        .navigationTitle("")
        .navigationBarTitleDisplayMode(.inline)
        .toolbarBackground(.hidden, for: .navigationBar)
        .loopsChat(request: $chatRequest)
        .task(id: "\(product.code)-\(appState.locale)-\(appState.environment.rawValue)") {
            let result = await LoopsAIChat.fetchProductQuestions(
                agentId: LoopsConfig.agentId,
                productCode: product.code,
                locale: appState.locale,
                environment: appState.environment.sdkEnvironment
            )
            productQuestions = result.questions
            resolvedQuestionProduct = result.product
        }
    }

    // MARK: - Hero

    private func hero(topInset: CGFloat, screenHeight: CGFloat) -> some View {
        let imageHeight = max(220, screenHeight * (2/3) - topInset)
        return VStack(spacing: 0) {
            Color.clear.frame(height: topInset)
            ProductImage(product: product, contentMode: .fit)
                .frame(maxWidth: .infinity)
                .frame(height: imageHeight)
                .overlay(alignment: .bottomLeading) {
                    Text(product.category.title.localized(for: appState.locale).uppercased())
                        .font(.caption2.weight(.semibold))
                        .tracking(1.2)
                        .foregroundStyle(BrandTheme.ink)
                        .padding(.horizontal, 10).padding(.vertical, 5)
                        .background(BrandTheme.gradient, in: Capsule())
                        .padding(16)
                }
        }
    }

    private var titleBlock: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(product.brand)
                .font(.caption.weight(.semibold))
                .tracking(1.5)
                .foregroundStyle(.secondary)
            Text(product.name)
                .font(BrandTheme.display(26, weight: .semibold))
            Text(product.formattedPrice)
                .font(.title3.weight(.semibold))
                .foregroundStyle(.primary)
        }
    }

    // MARK: - Size

    private var sizeSelector: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text(appState.t("Size")).font(.subheadline.bold())
                Spacer()
                Button {
                    present(.suggestSize)
                } label: {
                    Label(appState.t("Find my size"), systemImage: "ruler")
                        .font(.caption.weight(.medium))
                        .foregroundStyle(BrandTheme.teal)
                }
            }
            FlowSizes(sizes: sizeOptions, selected: $selectedSize)
        }
    }

    // MARK: - AI Actions

    private var aiActions: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack(spacing: 6) {
                Image(systemName: "sparkles").foregroundStyle(BrandTheme.teal)
                Text(appState.t("AI Shopping Assistant")).font(.subheadline.bold())
            }
            HStack(spacing: 10) {
                actionTile(appState.t("Virtual Try-On"), "camera.viewfinder") {
                    present(.virtualTryOn(product: product.sdkProductContext))
                }
                actionTile(appState.t("Find My Size"), "ruler") {
                    present(.suggestSize)
                }
            }
            Button {
                // Quote this product (card above the input) instead of opening a
                // blank chat or auto-messaging. Carry the product via the intent and
                // leave ChatRequest.product nil so no productContext/auto-message is
                // sent — the user asks their own question about the quoted product.
                chatRequest = ChatRequest(intent: .askAboutProduct(product: product.sdkProductContext))
            } label: {
                Label(appState.t("Ask about this product"), systemImage: "bubble.left.and.bubble.right.fill")
                    .font(.subheadline.weight(.medium))
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 12)
                    .background(.regularMaterial, in: RoundedRectangle(cornerRadius: BrandTheme.controlRadius))
            }
            .buttonStyle(.plain)
            if !productQuestions.isEmpty {
                VStack(alignment: .leading, spacing: 8) {
                    Text(appState.t("Quick questions"))
                        .font(.caption.weight(.semibold))
                        .foregroundStyle(.secondary)
                    ForEach(productQuestions, id: \.self) { question in
                        Button {
                            let payloadProduct = resolvedQuestionProduct ?? product.sdkProductContext
                            let intentQuestion = LoopsProductQuestion(
                                question: question,
                                product: payloadProduct,
                                source: .preset
                            )
                            chatRequest = ChatRequest(
                                intent: .askProductQuestion(question: intentQuestion),
                                product: product,
                                entryPoint: "showcase_pdp_question"
                            )
                        } label: {
                            HStack(spacing: 8) {
                                Text(question)
                                    .font(.caption.weight(.medium))
                                    .multilineTextAlignment(.leading)
                                Spacer(minLength: 4)
                                Image(systemName: "arrow.up.right")
                                    .font(.caption2)
                                    .foregroundStyle(.secondary)
                            }
                            .padding(.horizontal, 12)
                            .padding(.vertical, 10)
                            .background(.regularMaterial, in: RoundedRectangle(cornerRadius: BrandTheme.controlRadius))
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
        }
        .padding(16)
        .background(.thinMaterial, in: RoundedRectangle(cornerRadius: BrandTheme.cardRadius))
    }

    private func actionTile(_ title: String, _ icon: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(spacing: 8) {
                Image(systemName: icon).font(.title3)
                Text(title)
                    .font(.subheadline.weight(.medium))
                    .multilineTextAlignment(.center)
            }
            .foregroundStyle(BrandTheme.ink)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .padding(.vertical, 16)
            .background(BrandTheme.gradient, in: RoundedRectangle(cornerRadius: BrandTheme.controlRadius))
        }
        .buttonStyle(.plain)
    }

    // MARK: - Related

    @ViewBuilder private var related: some View {
        let items = catalog.related(to: product)
        if !items.isEmpty {
            VStack(alignment: .leading, spacing: 12) {
                Text(appState.t("You may also like")).font(.subheadline.bold())
                ScrollView(.horizontal, showsIndicators: false) {
                    LazyHStack(spacing: 14) {
                        ForEach(items) { item in
                            NavigationLink(value: item) { ProductCard(product: item, fixedWidth: 140) }
                                .buttonStyle(.plain)
                        }
                    }
                }
            }
        }
    }

    // MARK: - Sticky Add to Bag

    private var stickyAddToBag: some View {
        HStack(spacing: 16) {
            VStack(alignment: .leading, spacing: 2) {
                Text(appState.t("Price"))
                    .font(.caption.weight(.medium))
                    .foregroundStyle(.secondary)
                    .textCase(.uppercase)
                    .tracking(1.0)
                HStack(alignment: .firstTextBaseline, spacing: 8) {
                    Text(product.formattedPrice)
                        .font(.title3.weight(.bold))
                    if let selectedSize {
                        Text(selectedSize.localized(for: appState.locale))
                            .font(.subheadline.weight(.semibold))
                            .foregroundStyle(BrandTheme.teal)
                            .padding(.horizontal, 10)
                            .padding(.vertical, 4)
                            .background(BrandTheme.teal.opacity(0.12), in: Capsule())
                    }
                }
            }
            BrandPrimaryButton(
                title: addedToBag ? appState.t("Added ✓") : appState.t("Add to Bag"),
                systemImage: addedToBag ? nil : "handbag"
            ) {
                bag.add(product, size: selectedSize)
                appState.trackAddToCart(product, size: selectedSize)
                withAnimation(.snappy) { addedToBag = true }
            }
        }
        .padding(.horizontal, 20)
        .padding(.top, 14)
        .padding(.bottom, 8)
        .background(.regularMaterial)
        .overlay(alignment: .top) { Divider() }
    }

    // MARK: - Helpers

    private func present(_ intent: ChatIntent) {
        chatRequest = ChatRequest(intent: intent, product: product)
    }

    /// Synthesized size options (the static catalog carries no per-size data).
    private var sizeOptions: [String] {
        switch product.category {
        case .shoes: return ["38", "39", "40", "41", "42", "43", "44"]
        case .accessory: return ["One Size"]
        default: return ["XS", "S", "M", "L", "XL"]
        }
    }
}

/// A simple wrapping row of selectable size chips.
private struct FlowSizes: View {
    @Environment(AppState.self) private var appState
    let sizes: [String]
    @Binding var selected: String?

    var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(sizes, id: \.self) { size in
                    Text(appState.t(size))
                        .font(.subheadline.weight(selected == size ? .semibold : .regular))
                        .frame(minWidth: 46, minHeight: 44)
                        .padding(.horizontal, 6)
                        .foregroundStyle(selected == size ? BrandTheme.ink : .primary)
                        .background {
                            if selected == size {
                                Capsule().fill(BrandTheme.gradient)
                            } else {
                                Capsule().fill(.regularMaterial)
                            }
                        }
                        .onTapGesture { withAnimation(.snappy) { selected = size } }
                }
            }
        }
    }
}

#Preview {
    NavigationStack {
        ProductDetailView(product: CatalogStore().products.first!)
    }
    .environment(CatalogStore())
    .environment(BagStore())
    .environment(AppState())
    .tint(BrandTheme.teal)
}
