import SwiftUI

/// Compact, glass debug panel overlaid on the chat surface. Shows the live
/// Part A canonical analytics events the SDK forwards via `didEmitAnalyticsEvent`
/// (channel `ios`). A sales/dev aid — proves analytics fire end-to-end.
struct AnalyticsOverlayView: View {
    @Environment(AppState.self) private var appState
    @State private var expanded = false

    var body: some View {
        let content = VStack(alignment: .leading, spacing: 8) {
            header
            if expanded {
                if appState.analytics.entries.isEmpty {
                    Text(appState.t("No analytics events yet."))
                        .font(.caption)
                        .foregroundStyle(.secondary)
                } else {
                    ForEach(appState.analytics.entries.prefix(5)) { entry in
                        row(entry)
                    }
                }
            }
        }
        .padding(12)
        .frame(maxWidth: .infinity, alignment: .leading)

        Group {
            if #available(iOS 26.0, *) {
                content.glassEffect(.regular, in: .rect(cornerRadius: 16))
            } else {
                content.background(.ultraThinMaterial, in: RoundedRectangle(cornerRadius: 16))
            }
        }
    }

    private var header: some View {
        Button {
            withAnimation(.snappy) { expanded.toggle() }
        } label: {
            HStack(spacing: 8) {
                Image(systemName: "wave.3.right.circle.fill").foregroundStyle(BrandTheme.teal)
                Text(appState.t("Analytics")).font(.subheadline.bold())
                Text("\(appState.analytics.count)")
                    .font(.caption.bold())
                    .padding(.horizontal, 7).padding(.vertical, 2)
                    .background(BrandTheme.gradient, in: Capsule())
                    .foregroundStyle(BrandTheme.ink)
                Spacer()
                Image(systemName: expanded ? "chevron.up" : "chevron.down")
                    .font(.caption).foregroundStyle(.secondary)
            }
            .foregroundStyle(.primary)
        }
        .buttonStyle(.plain)
    }

    private func row(_ entry: AnalyticsLog.Entry) -> some View {
        HStack(spacing: 8) {
            Text("#\(entry.sequence)").font(.caption2.monospaced()).foregroundStyle(.secondary)
            Text(entry.name).font(.caption.weight(.medium)).lineLimit(1)
            Spacer()
            Text(entry.channel).font(.caption2).foregroundStyle(.secondary)
        }
    }
}
