import SwiftUI

/// Profile / demo settings: user context, locale, environment switch, and the
/// SDK / analytics developer controls. These feed directly into the chat config
/// (`userContext`, `locale`, `environment`).
///
/// All user-facing copy is routed through `appState.t(...)` so it follows the
/// in-app Language picker (not the device language) — see `AppState.t`.
struct ProfileView: View {
    @Environment(AppState.self) private var appState
    @Environment(BagStore.self) private var bag
    @Environment(CatalogStore.self) private var catalog
    @State private var chatRequest: ChatRequest?
    @State private var showResetConfirm = false

    var body: some View {
        @Bindable var appState = appState

        NavigationStack {
            Form {
                Section(appState.t("User Context")) {
                    TextField(appState.t("User ID"), text: $appState.userId)
                    TextField(appState.t("First name"), text: $appState.firstName)
                    TextField(appState.t("Email"), text: $appState.email)
                        .textInputAutocapitalization(.never)
                        .keyboardType(.emailAddress)
                }

                Section(appState.t("Locale")) {
                    Picker(appState.t("Language"), selection: $appState.locale) {
                        ForEach(AppState.localeOptions, id: \.self) { Text($0.uppercased()).tag($0) }
                    }
                    .pickerStyle(.segmented)
                }

                Section(appState.t("Environment")) {
                    Picker(appState.t("Target"), selection: $appState.environment) {
                        ForEach(DemoEnvironment.allCases) { env in
                            Text(env.title).tag(env)
                        }
                    }
                    LabeledContent(appState.t("Endpoint"), value: appState.environment.subtitle)
                        .font(.caption)
                }

                Section(appState.t("Cart Scenarios")) {
                    Picker(appState.t("Adapter behavior"), selection: $appState.cartScenario) {
                        ForEach(CartScenario.allCases) { scenario in
                            Text(scenario.title).tag(scenario)
                        }
                    }
                    Text(appState.cartScenario.subtitle)
                        .font(.caption)
                        .foregroundStyle(.secondary)
                    Button {
                        bag.seedSampleItems(from: catalog)
                    } label: {
                        Label(appState.t("Pre-fill sample bag (2 items)"), systemImage: "bag.badge.plus")
                    }
                }

                Section(appState.t("Chat Presentation")) {
                    Picker(appState.t("Presentation"), selection: $appState.presentation) {
                        ForEach(ChatPresentation.allCases) { Text(appState.t($0.title)).tag($0) }
                    }
                    .pickerStyle(.segmented)
                }

                Section(appState.t("Testing")) {
                    Button {
                        chatRequest = TestScenario.all.first { $0.id == "sheet-lab" }?
                            .request(sampleProduct: catalog.products.first)
                    } label: {
                        Label(appState.t("Sheet lab"), systemImage: "square.stack")
                    }
                    NavigationLink {
                        TestScenariosView()
                    } label: {
                        LabeledContent(
                            appState.t("Test Scenarios"),
                            value: "\(TestScenario.all.filter { appState.testResult(for: $0) == .passed }.count)/\(TestScenario.all.count)"
                        )
                    }
                }

                Section(appState.t("Loops AI Agent")) {
                    LabeledContent(appState.t("Agent ID"), value: LoopsConfig.agentId)
                        .font(.caption.monospaced())
                    LabeledContent(
                        appState.t("Channel availability"),
                        value: appState.isAgentAvailable.map { $0 ? appState.t("Active") : appState.t("Passive") } ?? appState.t("Checking...")
                    )
                    .font(.caption)
                    Text(appState.t("Configure AGENT_ID in LoopsConfig.plist to connect your own Loops AI agent."))
                        .font(.caption).foregroundStyle(.secondary)
                }

                Section(appState.t("Developer Settings")) {
                    Toggle(appState.t("Analytics debug overlay"), isOn: $appState.showAnalyticsOverlay)
                    NavigationLink {
                        AnalyticsEventsView()
                    } label: {
                        LabeledContent(appState.t("Captured events"), value: "\(appState.analytics.count)")
                    }
                    Button(role: .destructive) {
                        showResetConfirm = true
                    } label: {
                        Label(appState.t("Reset all data"), systemImage: "trash")
                    }
                }

                Section {
                    Button {
                        chatRequest = ChatRequest(intent: .open, entryPoint: "showcase_profile")
                    } label: {
                        Label(appState.t("Open AI Assistant"), systemImage: "sparkles")
                    }
                }
            }
            .navigationTitle(appState.t("Profile"))
            .loopsChat(request: $chatRequest)
            .task(id: appState.environment) {
                appState.refreshAvailability()
            }
            .alert(appState.t("Reset everything?"), isPresented: $showResetConfirm) {
                Button(appState.t("Reset"), role: .destructive) {
                    appState.resetAllData(bag: bag)
                }
                Button(appState.t("Cancel"), role: .cancel) {}
            } message: {
                Text(appState.t("This clears your bag, captured events, profile and chat session — including the cached web chat. This can't be undone."))
            }
        }
    }
}

#Preview {
    ProfileView()
        .environment(AppState())
        .environment(BagStore())
        .tint(BrandTheme.teal)
}
