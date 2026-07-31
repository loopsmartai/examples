import SwiftUI

/// Local demo cart (no checkout). Demonstrates the app
/// "feels like a real store" while keeping the SDK the star of the experience.
struct BagView: View {
    @Environment(BagStore.self) private var bag
    @Environment(AppState.self) private var appState
    @State private var confirmedOrder: Order?

    /// A placed demo order (no real payment) — drives the confirmation sheet.
    struct Order: Identifiable {
        let id: String
        let total: String
        let itemCount: Int
    }

    var body: some View {
        NavigationStack {
            Group {
                if bag.isEmpty {
                    ContentUnavailableView(
                        appState.t("Your bag is empty"),
                        systemImage: "handbag",
                        description: Text(appState.t("Add pieces from the shop to see them here."))
                    )
                } else {
                    List {
                        ForEach(bag.lines) { line in
                            row(line)
                        }
                        .onDelete { indexSet in
                            indexSet.map { bag.lines[$0] }.forEach(bag.remove)
                        }
                    }
                    .listStyle(.plain)
                    .safeAreaInset(edge: .bottom) { checkoutBar }
                }
            }
            .navigationTitle(appState.t("Bag"))
            .sheet(item: $confirmedOrder) { order in
                OrderConfirmationView(order: order)
            }
        }
    }

    private func checkout() {
        let lines = bag.lines
        let total = bag.subtotal
        let transactionId = "AURA-\(UUID().uuidString.prefix(8))"

        // Commerce funnel → Captured Events + Loops AI analytics sink.
        appState.trackBeginCheckout(lines, total: total)
        appState.trackPurchase(lines, total: total, transactionId: transactionId)

        let order = Order(id: transactionId, total: bag.formattedSubtotal, itemCount: bag.count)
        bag.clear()
        confirmedOrder = order
    }

    private func row(_ line: BagStore.Line) -> some View {
        HStack(spacing: 12) {
            ProductImage(product: line.product)
                .frame(width: 60, height: 80)
                .clipShape(RoundedRectangle(cornerRadius: 10))
            VStack(alignment: .leading, spacing: 4) {
                Text(line.product.name).font(.subheadline.weight(.medium))
                if let size = line.size {
                    Text(verbatim: "\(appState.t("Size")) \(size.localized(for: appState.locale))").font(.caption).foregroundStyle(.secondary)
                }
                Text(line.product.formattedPrice).font(.caption).foregroundStyle(.secondary)
            }
            Spacer()
            Stepper(value: Binding(
                get: { line.quantity },
                set: { bag.setQuantity($0, for: line) }
            ), in: 0...10) {
                Text("\(line.quantity)").font(.subheadline.monospacedDigit())
            }
            .labelsHidden()
        }
        .padding(.vertical, 4)
    }

    private var checkoutBar: some View {
        VStack(spacing: 10) {
            HStack {
                Text(appState.t("Subtotal")).foregroundStyle(.secondary)
                Spacer()
                Text(bag.formattedSubtotal).font(.headline)
            }
            BrandPrimaryButton(title: appState.t("Checkout"), systemImage: "lock.fill") {
                checkout()
            }
        }
        .padding(16)
        .background(.bar)
    }
}

/// Demo order confirmation — "purchased" state shown after checkout. No real
/// payment; the purchase analytics event has already been emitted at this point.
private struct OrderConfirmationView: View {
    let order: BagView.Order
    @Environment(\.dismiss) private var dismiss
    @Environment(AppState.self) private var appState

    var body: some View {
        VStack(spacing: 20) {
            Spacer()
            Image(systemName: "checkmark.seal.fill")
                .font(.system(size: 64))
                .foregroundStyle(BrandTheme.teal)
            Text(appState.t("Order confirmed"))
                .font(BrandTheme.display(26, weight: .semibold))
            Text(appState.t("Thank you! Your order is on its way."))
                .font(.subheadline)
                .foregroundStyle(.secondary)

            VStack(spacing: 8) {
                row(appState.t("Order"), order.id)
                row(appState.t("Items"), "\(order.itemCount)")
                row(appState.t("Total"), order.total)
            }
            .padding(16)
            .frame(maxWidth: .infinity)
            .background(.thinMaterial, in: RoundedRectangle(cornerRadius: BrandTheme.cardRadius))
            .padding(.horizontal, 24)

            Spacer()
            BrandPrimaryButton(title: appState.t("Continue shopping"), systemImage: "bag") {
                dismiss()
            }
            .padding(.horizontal, 24)
            .padding(.bottom, 12)
        }
        .padding(.top, 40)
        .presentationDetents([.medium, .large])
    }

    private func row(_ label: String, _ value: String) -> some View {
        HStack {
            Text(label).foregroundStyle(.secondary)
            Spacer()
            Text(value).font(.subheadline.weight(.medium))
        }
    }
}

#Preview {
    BagView()
        .environment(BagStore())
        .environment(AppState())
        .tint(BrandTheme.teal)
}
