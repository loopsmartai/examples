import SwiftUI

/// 9:16 portrait product card (mirrors the VTO demo's kiosk card): garment image
/// on a neutral fill, plain ink name + price below, no scrim.
///
/// `fixedWidth` set → carousel sizing; `nil` → fills its container (grid).
struct ProductCard: View {
    let product: Product
    var fixedWidth: CGFloat? = 168
    var onAddToBag: (() -> Void)? = nil
    @State private var added = false

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            ZStack(alignment: .bottomTrailing) {
                NavigationLink(value: product) { imageView }
                    .buttonStyle(.plain)
                if let onAddToBag {
                    Button {
                        added = true
                        onAddToBag()
                        Task {
                            try? await Task.sleep(for: .milliseconds(900))
                            added = false
                        }
                    } label: {
                        Image(systemName: added ? "checkmark" : "bag.badge.plus")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(added ? BrandTheme.teal : Color.primary)
                            .frame(width: 36, height: 36)
                            .background(.background, in: Circle())
                            .overlay(Circle().strokeBorder(.separator.opacity(0.5), lineWidth: 0.5))
                            .shadow(color: .black.opacity(0.08), radius: 2, y: 1)
                    }
                    .buttonStyle(.plain)
                    .padding(8)
                    .accessibilityLabel("Add to bag")
                }
            }
            NavigationLink(value: product) {
                VStack(alignment: .leading, spacing: 2) {
                    Text(product.name)
                        .font(.subheadline.weight(.medium))
                        .foregroundStyle(.primary)
                        .lineLimit(1)
                    Text(product.formattedPrice)
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
        }
        .frame(width: fixedWidth, alignment: .leading)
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
        .contentShape(Rectangle())
    }
}
