import SwiftUI

/// Primary brand CTA — pill shape, mint→teal gradient, ink label.
/// The single brand accent (PLAN §3): gradient lives on the content/CTA layer.
struct BrandPrimaryButton: View {
    let title: String
    var systemImage: String? = nil
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(spacing: 8) {
                if let systemImage {
                    Image(systemName: systemImage).font(.subheadline.weight(.semibold))
                }
                Text(title).font(.headline)
            }
            .foregroundStyle(BrandTheme.ink)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 16)
            .background(BrandTheme.gradient, in: Capsule())
        }
        .buttonStyle(.plain)
    }
}

/// Secondary CTA — hairline-bordered capsule, adaptive label.
struct BrandSecondaryButton: View {
    let title: String
    var systemImage: String? = nil
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(spacing: 8) {
                if let systemImage {
                    Image(systemName: systemImage).font(.subheadline.weight(.semibold))
                }
                Text(title).font(.headline)
            }
            .foregroundStyle(.primary)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 16)
            .background(.regularMaterial, in: Capsule())
            .overlay(Capsule().strokeBorder(BrandTheme.teal.opacity(0.35), lineWidth: 1))
        }
        .buttonStyle(.plain)
    }
}

/// A small pill chip with optional selected (gradient) state.
struct BrandChip: View {
    let title: String
    var systemImage: String? = nil
    var isSelected: Bool = false
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(spacing: 6) {
                if let systemImage { Image(systemName: systemImage).font(.caption2) }
                Text(title).font(.subheadline.weight(.medium))
            }
            .foregroundStyle(isSelected ? BrandTheme.ink : .primary)
            .padding(.horizontal, 16)
            .padding(.vertical, 9)
            .background {
                if isSelected {
                    Capsule().fill(BrandTheme.gradient)
                } else {
                    Capsule().fill(.regularMaterial)
                }
            }
        }
        .buttonStyle(.plain)
    }
}
