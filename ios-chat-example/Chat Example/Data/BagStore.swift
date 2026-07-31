import Foundation
import SwiftUI

/// A local-only demo cart. No checkout / payments.
@MainActor
@Observable
final class BagStore {
    struct Line: Identifiable, Hashable {
        let product: Product
        var size: String?
        var quantity: Int
        var id: String { product.code + (size ?? "") }
    }

    private(set) var lines: [Line] = []

    var count: Int { lines.reduce(0) { $0 + $1.quantity } }
    var subtotal: Double { lines.reduce(0) { $0 + $1.product.price * Double($1.quantity) } }
    var isEmpty: Bool { lines.isEmpty }

    var formattedSubtotal: String {
        let number = NumberFormatter.brandPrice.string(from: subtotal as NSNumber) ?? "\(Int(subtotal))"
        let currency = lines.first?.product.currency ?? "TRY"
        return "\(number) \(currency)"
    }

    func add(_ product: Product, size: String?) {
        if let index = lines.firstIndex(where: { $0.product.code == product.code && $0.size == size }) {
            lines[index].quantity += 1
        } else {
            lines.append(Line(product: product, size: size, quantity: 1))
        }
    }

    func remove(_ line: Line) {
        lines.removeAll { $0.id == line.id }
    }

    func setQuantity(_ quantity: Int, for line: Line) {
        guard let index = lines.firstIndex(where: { $0.id == line.id }) else { return }
        if quantity <= 0 {
            lines.remove(at: index)
        } else {
            lines[index].quantity = quantity
        }
    }

    func clear() { lines.removeAll() }
}
