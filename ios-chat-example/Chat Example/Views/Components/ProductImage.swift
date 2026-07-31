import SwiftUI

/// Renders a bundled catalog image (ghost-mannequin garment) with a graceful
/// placeholder. Images ship in the app bundle (flattened from `Catalog/images`).
struct ProductImage: View {
    let product: Product
    var contentMode: ContentMode = .fill

    var body: some View {
        if let uiImage = Self.bundledImage(named: product.imageResourceName) {
            Image(uiImage: uiImage)
                .resizable()
                .aspectRatio(contentMode: contentMode)
        } else {
            placeholder
        }
    }

    /// Loose catalog jpgs are flattened into the bundle root. Try the asset
    /// lookup first, then resolve the file directly as a fallback.
    static func bundledImage(named name: String) -> UIImage? {
        if let image = UIImage(named: name) { return image }
        guard let url = Bundle.main.url(forResource: name, withExtension: "jpg") else { return nil }
        return UIImage(contentsOfFile: url.path)
    }

    private var placeholder: some View {
        ZStack {
            Rectangle().fill(.quaternary)
            Image(systemName: product.category.symbol)
                .font(.system(size: 32, weight: .light))
                .foregroundStyle(.secondary)
        }
    }
}
