import Foundation
import SwiftUI

/// Loads and indexes the bundled AURA catalog (the full set — all products).
@MainActor
@Observable
final class CatalogStore {
    private(set) var products: [Product] = []
    private(set) var loadError: String?

    init() {
        load()
    }

    private func load() {
        guard let url = Bundle.main.url(forResource: "catalog", withExtension: "json") else {
            loadError = "catalog.json not found in bundle"
            return
        }
        do {
            let data = try Data(contentsOf: url)
            products = try JSONDecoder().decode([Product].self, from: data)
        } catch {
            loadError = "Failed to decode catalog: \(error.localizedDescription)"
        }
    }

    // MARK: - Queries

    func products(gender: Product.Gender?, category: Product.Category? = nil) -> [Product] {
        products.filter { product in
            let genderMatch = gender == nil || product.gender == gender || product.gender == .unisex
            let categoryMatch = category == nil || product.category == category
            return genderMatch && categoryMatch
        }
    }

    /// Ordered category sections that actually have items for the given gender.
    func sections(gender: Product.Gender?) -> [(category: Product.Category, items: [Product])] {
        Product.Category.allCases.compactMap { category in
            let items = products(gender: gender, category: category)
            return items.isEmpty ? nil : (category, items)
        }
    }

    func product(code: String) -> Product? {
        products.first { $0.code == code }
    }

    func product(reference: String) -> Product? {
        let needle = reference.lowercased()
        return products.first { $0.code.lowercased() == needle || Self.slug($0.name) == needle }
    }

    private static func slug(_ name: String) -> String {
        name.lowercased()
            .replacingOccurrences(of: "[^a-z0-9]+", with: "-", options: .regularExpression)
            .trimmingCharacters(in: CharacterSet(charactersIn: "-"))
    }

    /// Local fuzzy search over name / category / brand (the in-app catalog filter).
    /// AI-powered search is delegated to the agent via the SDK (see SearchView).
    func search(_ query: String) -> [Product] {
        let q = query.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        guard !q.isEmpty else { return [] }
        return products.filter {
            let categoryTitleEn = $0.category.title.localized(for: "en").lowercased()
            let categoryTitleTr = $0.category.title.localized(for: "tr").lowercased()
            return $0.name.lowercased().contains(q)
                || $0.category.rawValue.contains(q)
                || categoryTitleEn.contains(q)
                || categoryTitleTr.contains(q)
                || $0.brand.lowercased().contains(q)
        }
    }

    /// Simple "you may also like" — same category, different product.
    func related(to product: Product, limit: Int = 6) -> [Product] {
        products
            .filter { $0.category == product.category && $0.code != product.code }
            .prefix(limit)
            .map { $0 }
    }
}
