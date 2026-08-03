import SwiftUI

/// Floating "Ask AI" control. This is the **functional layer**, so it adopts
/// Liquid Glass (`.glassEffect`, iOS 26); the brand accent rides on the icon
/// tint, not on the glass itself (glass adapts to content beneath it).
struct ChatFAB: View {
    @Environment(AppState.self) private var appState
    var action: () -> Void

    var body: some View {
        let base = Image(systemName: "sparkles")
            .font(.title2.weight(.semibold))
            .foregroundStyle(BrandTheme.teal)
            .frame(width: 60, height: 60)
            .contentShape(Circle())

        Group {
            if #available(iOS 26.0, *) {
                base.glassEffect(.regular.interactive(), in: .circle)
            } else {
                base.background(.ultraThinMaterial, in: Circle())
            }
        }
        .onTapGesture(perform: action)
        .accessibilityLabel(appState.t("Ask the AI shopping assistant"))
    }
}

