import Foundation
import SwiftUI

/// A local-only demo cart. No checkout / payments (non-goal per PLAN §0).
@MainActor
@Observable
final class BagStore {
    struct Line: Identifiable, Hashable {
        let product: Product
        var size: String?
        var quantity: Int
        var id: String { product.code + (size ?? "") }
    }

    static let freeShippingThreshold: Double = 2000
    static let standardShippingFee: Double = 79.90

    private(set) var lines: [Line] = []
    var onChange: (() -> Void)?

    var count: Int { lines.reduce(0) { $0 + $1.quantity } }
    var subtotal: Double { lines.reduce(0) { $0 + $1.product.price * Double($1.quantity) } }
    var isEmpty: Bool { lines.isEmpty }
    var currency: String { lines.first?.product.currency ?? "TRY" }

    var shippingFee: Double {
        guard !lines.isEmpty else { return 0 }
        return subtotal >= Self.freeShippingThreshold ? 0 : Self.standardShippingFee
    }

    var total: Double { subtotal + shippingFee }

    var remainingForFreeShipping: Double {
        max(0, Self.freeShippingThreshold - subtotal)
    }

    var formattedSubtotal: String {
        formatAmount(subtotal)
    }

    var formattedShipping: String {
        shippingFee == 0 ? "Free" : formatAmount(shippingFee)
    }

    var formattedTotal: String {
        formatAmount(total)
    }

    func formatAmount(_ value: Double) -> String {
        let number = NumberFormatter.brandPrice.string(from: value as NSNumber) ?? "\(Int(value))"
        return "\(number) \(currency)"
    }

    func add(_ product: Product, size: String?) {
        if let index = lines.firstIndex(where: { $0.product.code == product.code && $0.size == size }) {
            lines[index].quantity += 1
        } else {
            lines.append(Line(product: product, size: size, quantity: 1))
        }
        onChange?()
    }

    func remove(_ line: Line) {
        lines.removeAll { $0.id == line.id }
        onChange?()
    }

    func setQuantity(_ quantity: Int, for line: Line) {
        guard let index = lines.firstIndex(where: { $0.id == line.id }) else { return }
        if quantity <= 0 {
            lines.remove(at: index)
        } else {
            lines[index].quantity = quantity
        }
        onChange?()
    }

    func seedSampleItems(from catalog: CatalogStore) {
        let picks = Array(catalog.products.prefix(2))
        guard !picks.isEmpty else { return }
        for (idx, product) in picks.enumerated() {
            let size = idx == 0 ? "M" : "L"
            if !lines.contains(where: { $0.product.code == product.code && $0.size == size }) {
                lines.append(Line(product: product, size: size, quantity: 1))
            }
        }
        onChange?()
    }

    func clear() {
        lines.removeAll()
        onChange?()
    }
}
