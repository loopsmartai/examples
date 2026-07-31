import SwiftUI

/// 9:16 portrait product card: garment image on a neutral fill, plain ink name
/// + price below, no scrim.
///
/// `fixedWidth` set → carousel sizing; `nil` → fills its container (grid).
struct ProductCard: View {
    let product: Product
    var fixedWidth: CGFloat? = 168

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            imageView
            VStack(alignment: .leading, spacing: 2) {
                Text(product.name)
                    .font(.subheadline.weight(.medium))
                    .foregroundStyle(.primary)
                    .lineLimit(1)
                Text(product.formattedPrice)
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
        }
        .frame(width: fixedWidth, alignment: .leading)
        .contentShape(Rectangle())
    }

    @ViewBuilder private var imageView: some View {
        let shape = RoundedRectangle(cornerRadius: BrandTheme.cardRadius)
        Group {
            if let fixedWidth {
                ProductImage(product: product)
                    .frame(width: fixedWidth, height: fixedWidth * 16 / 9)
            } else {
                ProductImage(product: product)
                    .aspectRatio(9 / 16, contentMode: .fit)
            }
        }
        .clipShape(shape)
        .overlay(shape.strokeBorder(.separator.opacity(0.4), lineWidth: 0.5))
    }
}
