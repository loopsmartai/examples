import Foundation
import LoopsAIChatSDK

@MainActor
final class ShowcaseCartAdapter: LoopsAICartHandler {
    static let checkoutURL = "https://aura.loopsai.demo/checkout"
    static let catalogBaseURL = "https://loopsai-b2c-showcase--test-loop-smart-ai.europe-west4.hosted.app"

    static func resolveImageURL(for product: Product) -> String {
        let url = product.baseImageUrl
        if url.hasPrefix("http://") || url.hasPrefix("https://") { return url }
        if url.hasPrefix("/") { return catalogBaseURL + url }
        return "\(catalogBaseURL)/catalog/images/\(product.code).jpg"
    }
    private let bag: BagStore
    private let catalog: CatalogStore
    private let maxQuantityPerLine: Int
    private let scenarioProvider: @MainActor () -> CartScenario

    init(
        bag: BagStore,
        catalog: CatalogStore,
        maxQuantityPerLine: Int = 10,
        scenarioProvider: @escaping @MainActor () -> CartScenario = { .normal }
    ) {
        self.bag = bag
        self.catalog = catalog
        self.maxQuantityPerLine = maxQuantityPerLine
        self.scenarioProvider = scenarioProvider
    }

    nonisolated func loopsAIChat(
        _ request: LoopsCartRequest,
        completion: @escaping @Sendable (LoopsCartResult) -> Void
    ) {
        Task { @MainActor in
            let scenario = self.scenarioProvider()
            if scenario == .slowNetwork && request.operation != .getCart {
                try? await Task.sleep(nanoseconds: 1_500_000_000)
            }
            completion(self.handle(request, scenario: scenario))
        }
    }

    private func handle(_ request: LoopsCartRequest, scenario: CartScenario) -> LoopsCartResult {
        let effectiveCap = scenario == .lowStockCap ? min(maxQuantityPerLine, 2) : maxQuantityPerLine

        switch request.operation {
        case .getCart:
            return .success(requestId: request.requestId, cart: snapshot())

        case .addToCart:
            if scenario == .outOfStock {
                return .failure(requestId: request.requestId, reason: .outOfStock)
            }
            if scenario == .productUnavailable {
                return .failure(requestId: request.requestId, reason: .productNotAvailable)
            }
            guard let resolved = resolve(request.productCode) else {
                return .failure(requestId: request.requestId, reason: .invalidVariant)
            }
            let quantity = request.quantity ?? 1
            guard quantity >= 1 else {
                return .failure(requestId: request.requestId, reason: .invalidQuantity)
            }
            let existing = lineQuantity(for: resolved)
            guard existing + quantity <= effectiveCap else {
                return .failure(requestId: request.requestId, reason: .maxQuantity)
            }
            for _ in 0..<quantity {
                bag.add(resolved.product, size: resolved.size)
            }
            return .success(requestId: request.requestId, cart: snapshot())

        case .updateQuantity:
            guard let resolved = resolve(request.productCode) else {
                return .failure(requestId: request.requestId, reason: .invalidVariant)
            }
            guard let quantity = request.quantity, quantity >= 1 else {
                return .failure(requestId: request.requestId, reason: .invalidQuantity)
            }
            guard quantity <= effectiveCap else {
                return .failure(requestId: request.requestId, reason: .maxQuantity)
            }
            guard let line = bag.lines.first(where: { $0.id == resolved.lineId }) else {
                return .failure(requestId: request.requestId, reason: .invalidVariant)
            }
            bag.setQuantity(quantity, for: line)
            return .success(requestId: request.requestId, cart: snapshot())

        case .removeFromCart:
            guard let resolved = resolve(request.productCode) else {
                return .failure(requestId: request.requestId, reason: .invalidVariant)
            }
            if let line = bag.lines.first(where: { $0.id == resolved.lineId }) {
                bag.remove(line)
            }
            return .success(requestId: request.requestId, cart: snapshot())
        }
    }

    private struct ResolvedVariant {
        let product: Product
        let size: String?
        var lineId: String { product.code + (size ?? "") }
    }

    private func resolve(_ productCode: String?) -> ResolvedVariant? {
        guard let productCode, !productCode.isEmpty else { return nil }
        if let exact = catalog.product(code: productCode) {
            return ResolvedVariant(product: exact, size: nil)
        }
        for product in catalog.products {
            let prefix = product.code + "-"
            if productCode.hasPrefix(prefix) {
                let size = String(productCode.dropFirst(prefix.count))
                if !size.isEmpty {
                    return ResolvedVariant(product: product, size: size)
                }
            }
        }
        return nil
    }

    private func lineQuantity(for resolved: ResolvedVariant) -> Int {
        bag.lines.first { $0.id == resolved.lineId }?.quantity ?? 0
    }

    func snapshot() -> LoopsCartSnapshot {
        let items = bag.lines.map { line in
            LoopsCartItem(
                productCode: line.size.map { "\(line.product.code)-\($0)" } ?? line.product.code,
                quantity: line.quantity,
                name: line.product.name,
                imageUrl: Self.resolveImageURL(for: line.product),
                size: line.size,
                unitPrice: line.product.price,
                lineTotal: line.product.price * Double(line.quantity),
                currency: line.product.currency,
                brand: line.product.brand,
                category: line.product.category.rawValue
            )
        }
        return LoopsCartSnapshot(
            items: items,
            itemCount: bag.count,
            subtotal: bag.subtotal,
            total: bag.total,
            currency: bag.currency,
            checkoutUrl: Self.checkoutURL
        )
    }
}
