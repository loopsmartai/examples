import SwiftUI

/// Full analytics event inspector (pushed from Profile). Lists every captured
/// canonical event with its raw JSON — the debug surface for SDK validation.
struct AnalyticsEventsView: View {
    @Environment(AppState.self) private var appState

    var body: some View {
        List {
            if appState.analytics.entries.isEmpty {
                ContentUnavailableView(
                    appState.t("No events yet"),
                    systemImage: "wave.3.right",
                    description: Text(appState.t("Open the assistant and interact — Part A canonical events appear here as the SDK forwards them."))
                )
            } else {
                ForEach(appState.analytics.entries) { entry in
                    DisclosureGroup {
                        Text(entry.prettyJSON)
                            .font(.caption.monospaced())
                            .textSelection(.enabled)
                            .foregroundStyle(.secondary)
                    } label: {
                        HStack {
                            Text(entry.name).font(.subheadline.weight(.medium))
                            Spacer()
                            Text(entry.channel)
                                .font(.caption2)
                                .padding(.horizontal, 6).padding(.vertical, 2)
                                .background(.quaternary, in: Capsule())
                        }
                    }
                }
            }
        }
        .navigationTitle(appState.t("Analytics Events"))
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Button(appState.t("Clear"), role: .destructive) { appState.analytics.clear() }
                    .disabled(appState.analytics.entries.isEmpty)
            }
        }
    }
}
