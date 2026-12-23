import SwiftUI

struct TestScenariosView: View {
    @Environment(AppState.self) private var appState
    @Environment(CatalogStore.self) private var catalog
    @State private var chatRequest: ChatRequest?
    @State private var showResetConfirm = false

    var body: some View {
        List {
            Section {
                LabeledContent(appState.t("Passed"), value: "\(count(.passed))")
                LabeledContent(appState.t("Failed"), value: "\(count(.failed))")
                LabeledContent(appState.t("Untested"), value: "\(count(.untested))")
            }

            Section(appState.t("Scenarios")) {
                ForEach(TestScenario.all) { scenario in
                    ScenarioRow(scenario: scenario) {
                        chatRequest = scenario.request(sampleProduct: catalog.products.first)
                    }
                }
            }
        }
        .navigationTitle(appState.t("Test Scenarios"))
        .toolbar {
            Button(appState.t("Reset")) { showResetConfirm = true }
                .disabled(appState.testResults.isEmpty)
        }
        .alert(appState.t("Reset test results?"), isPresented: $showResetConfirm) {
            Button(appState.t("Reset"), role: .destructive) { appState.resetTestResults() }
            Button(appState.t("Cancel"), role: .cancel) {}
        }
        .loopsChat(request: $chatRequest)
    }

    private func count(_ result: TestResult) -> Int {
        TestScenario.all.filter { appState.testResult(for: $0) == result }.count
    }
}

private struct ScenarioRow: View {
    let scenario: TestScenario
    let run: () -> Void
    @Environment(AppState.self) private var appState

    var body: some View {
        let result = appState.testResult(for: scenario)
        VStack(alignment: .leading, spacing: 8) {
            HStack(alignment: .firstTextBaseline) {
                Image(systemName: result.systemImage)
                    .foregroundStyle(color(for: result))
                Text(appState.t(scenario.title))
                    .font(.headline)
                Spacer()
                Text(appState.t((scenario.presentation ?? appState.presentation).title))
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
            Text(appState.t(scenario.expectation))
                .font(.caption)
                .foregroundStyle(.secondary)
            HStack {
                Button(appState.t("Run"), systemImage: "play.fill", action: run)
                    .buttonStyle(.borderedProminent)
                Spacer()
                Picker(appState.t("Result"), selection: Binding(
                    get: { result },
                    set: { appState.setTestResult($0, for: scenario) }
                )) {
                    ForEach(TestResult.allCases) { Text(appState.t($0.title)).tag($0) }
                }
                .pickerStyle(.segmented)
                .frame(maxWidth: 240)
            }
        }
        .padding(.vertical, 4)
    }

    private func color(for result: TestResult) -> Color {
        switch result {
        case .untested: return .secondary
        case .passed: return .green
        case .failed: return .red
        }
    }
}
