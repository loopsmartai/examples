import Foundation

/// A catalog product, decoded from bundled `catalog.json`.
///
/// The JSON is generated from `
/// is **already** the `productsV2` doc id + VTO `productCode`, so the product is
/// pre-registered on the Loops AI platform — pushing `code` to the agent via the
/// SDK context API is enough for VTO / size / recs / search to resolve it.
struct Product: Codable, Identifiable, Hashable {
    let code: String
    let name: String
    let brand: String
    let category: Category
    let gender: Gender
    let baseImageUrl: String
    let images: [String]
    let price: Double
    let currency: String

    var id: String { code }

    enum CodingKeys: String, CodingKey {
        case code, name, brand, category, gender, baseImageUrl, images, price, currency
    }

    // MARK: - Category / Gender

    enum Category: String, Codable, CaseIterable, Identifiable {
        case top, bottom, dress, outerwear, shoes, accessory
        var id: String { rawValue }

        var title: String {
            switch self {
            case .top: return "Tops"
            case .bottom: return "Bottoms"
            case .dress: return "Dresses"
            case .outerwear: return "Outerwear"
            case .shoes: return "Shoes"
            case .accessory: return "Accessories"
            }
        }

        /// SF Symbol used in chips / section headers.
        var symbol: String {
            switch self {
            case .top: return "tshirt"
            case .bottom: return "rectangle.portrait"
            case .dress: return "figure.dress.line.vertical.figure"
            case .outerwear: return "coat"
            case .shoes: return "shoe"
            case .accessory: return "bag"
            }
        }
    }

    enum Gender: String, Codable, CaseIterable, Identifiable {
        case female, male, unisex
        var id: String { rawValue }

        var title: String {
            switch self {
            case .female: return "Women"
            case .male: return "Men"
            case .unisex: return "Unisex"
            }
        }
    }

    // MARK: - Derived

    /// Bundled image resource name (`baseImageUrl` is `/catalog/images/<code>.jpg`;
    /// loose resources are flattened into the bundle root, so the stem is `code`).
    var imageResourceName: String { code }

    /// Display price, e.g. `"899 TRY"`. Whole-number TRY in the catalog.
    var formattedPrice: String {
        let number = NumberFormatter.brandPrice.string(from: price as NSNumber) ?? "\(Int(price))"
        return "\(number) \(currency)"
    }

    /// Context payload pushed to the agent via the SDK (`productContext`).
    /// Keys mirror what the web runtime / VTO flow expects.
    var sdkProductContext: [String: String] {
        [
            "productCode": code,
            "productName": name,
            "category": category.rawValue,
            "price": String(Int(price)),
            "currency": currency,
            "image": baseImageUrl,
        ]
    }
}

extension NumberFormatter {
    static let brandPrice: NumberFormatter = {
        let f = NumberFormatter()
        f.numberStyle = .decimal
        f.maximumFractionDigits = 0
        f.groupingSeparator = ","
        return f
    }()
}
