import SwiftUI

/// AURA / LOOPS brand language, ported from `
///
/// Design rule: the **content** layer is system-adaptive (auto
/// light/dark via semantic colors + standard materials); the **mint→teal brand
/// gradient is the single accent** (primary CTAs, selected states, badges);
/// **Liquid Glass** is reserved for the functional layer (tab bar, toolbars,
/// floating controls) per Apple HIG.
enum BrandTheme {

    // MARK: - Palette (mirrors globals.css `--brand-*`)

    /// Mint — gradient start (`--brand-grad-from`).
    static let mint = Color(hex: "87D7D7")
    /// Lime-green — gradient end (`--brand-grad-to`).
    static let lime = Color(hex: "BCE1A6")
    /// Soft lime accent (`--brand-lime`).
    static let limeSoft = Color(hex: "CBEAA7")
    /// Deep teal — primary accent (`--brand-teal`). Also the app `AccentColor`.
    static let teal = Color(hex: "15A3A3")
    /// Soft ink — brand foreground (`--brand-ink`).
    static let ink = Color(hex: "121212")

    // MARK: - Gradient

    /// The single brand accent gradient (mint → lime), used on CTAs / selection.
    static let gradient = LinearGradient(
        colors: [mint, lime],
        startPoint: .topLeading,
        endPoint: .bottomTrailing
    )

    /// A subtler horizontal variant for thin accents (rails, underlines).
    static let gradientHorizontal = LinearGradient(
        colors: [mint, lime],
        startPoint: .leading,
        endPoint: .trailing
    )

    // MARK: - Shape

    /// Card corner radius (≈ `rounded-3xl` in the web demo).
    static let cardRadius: CGFloat = 22
    /// Control / chip corner radius.
    static let controlRadius: CGFloat = 14

    // MARK: - Type

    /// Brand display font. Native SF Pro for now (100% native, no bundled font);
    /// swap to bundled **Inter** later for full web parity — see PLAN open Q4.
    static func display(_ size: CGFloat, weight: Font.Weight = .semibold) -> Font {
        .system(size: size, weight: weight, design: .default)
    }
}

// MARK: - Hex Color

extension Color {
    /// Initialise from a 6-digit hex string (e.g. `"15A3A3"`).
    init(hex: String) {
        let cleaned = hex.trimmingCharacters(in: .alphanumerics.inverted)
        var value: UInt64 = 0
        Scanner(string: cleaned).scanHexInt64(&value)
        let r = Double((value >> 16) & 0xFF) / 255
        let g = Double((value >> 8) & 0xFF) / 255
        let b = Double(value & 0xFF) / 255
        self.init(.sRGB, red: r, green: g, blue: b, opacity: 1)
    }
}
