import SwiftUI

/// Local demo cart (no checkout — non-goal per PLAN §0). Demonstrates the app
/// "feels like a real store" while keeping the SDK the star of the experience.
struct BagView: View {
    @Environment(BagStore.self) private var bag
    @Environment(AppState.self) private var appState
    @State private var chatRequest: ChatRequest?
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
                    ContentUnavailableView {
                        Label(appState.t("Your bag is empty"), systemImage: "handbag")
                    } description: {
                        Text(appState.t("Add pieces from the shop or ask the AI stylist to fill your bag."))
                    } actions: {
                        BrandPrimaryButton(title: appState.t("Ask AI Stylist"), systemImage: "sparkles") {
                            chatRequest = ChatRequest(intent: .open, entryPoint: "showcase_bag")
                        }
                        .frame(maxWidth: 240)
                    }
                } else {
                    List {
                        Section {
                            shippingProgressBanner
                        }
                        .listRowInsets(EdgeInsets(top: 10, leading: 16, bottom: 10, trailing: 16))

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
            .loopsChat(request: $chatRequest)
        }
    }

    private var shippingProgressBanner: some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack(spacing: 8) {
                Image(systemName: bag.shippingFee == 0 ? "checkmark.circle.fill" : "shippingbox")
                    .foregroundStyle(BrandTheme.teal)
                Text(
                    bag.shippingFee == 0
                        ? appState.t("Free shipping unlocked")
                        : "\(appState.t("Add")) \(bag.formatAmount(bag.remainingForFreeShipping)) \(appState.t("more for free shipping"))"
                )
                .font(.caption.weight(.medium))
            }
            ProgressView(value: min(bag.subtotal, BagStore.freeShippingThreshold), total: BagStore.freeShippingThreshold)
                .tint(BrandTheme.teal)
        }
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
        VStack(spacing: 8) {
            HStack {
                Text(appState.t("Subtotal")).font(.subheadline).foregroundStyle(.secondary)
                Spacer()
                Text(bag.formattedSubtotal).font(.subheadline)
            }
            HStack {
                Text(appState.t("Shipping")).font(.subheadline).foregroundStyle(.secondary)
                Spacer()
                Text(bag.shippingFee == 0 ? appState.t("Free") : bag.formattedShipping)
                    .font(.subheadline)
                    .foregroundStyle(bag.shippingFee == 0 ? BrandTheme.teal : .primary)
            }
            Divider()
            HStack {
                Text(appState.t("Total")).font(.headline)
                Spacer()
                Text(bag.formattedTotal).font(.headline)
            }
            BrandPrimaryButton(title: appState.t("Checkout"), systemImage: "lock.fill") {
                appState.isCheckoutPresented = true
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


struct CheckoutSheetView: View {
    @Environment(BagStore.self) private var bag
    @Environment(AppState.self) private var appState
    @Environment(\.dismiss) private var dismiss
    @State private var confirmedOrder: BagView.Order?

    var body: some View {
        NavigationStack {
            Group {
                if let order = confirmedOrder {
                    OrderConfirmationView(order: order)
                } else if bag.isEmpty {
                    ContentUnavailableView(
                        appState.t("Your bag is empty"),
                        systemImage: "handbag",
                        description: Text(appState.t("Add pieces before checking out."))
                    )
                } else {
                    orderSummary
                }
            }
            .navigationTitle(appState.t("Checkout"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    Button {
                        dismiss()
                    } label: {
                        Image(systemName: "xmark")
                    }
                }
            }
        }
        .presentationDetents([.large])
        .presentationDragIndicator(.visible)
    }

    private var orderSummary: some View {
        List {
            Section(appState.t("Order items")) {
                ForEach(bag.lines) { line in
                    HStack(spacing: 12) {
                        ProductImage(product: line.product)
                            .frame(width: 48, height: 64)
                            .clipShape(RoundedRectangle(cornerRadius: 8))
                        VStack(alignment: .leading, spacing: 4) {
                            Text(line.product.name).font(.subheadline.weight(.medium))
                            Text(verbatim: line.product.code + (line.size.map { " / \($0)" } ?? ""))
                                .font(.caption)
                                .foregroundStyle(.secondary)
                            Text(verbatim: "Qty \(line.quantity)")
                                .font(.caption)
                                .foregroundStyle(.secondary)
                        }
                        Spacer()
                        Text("\(NumberFormatter.brandPrice.string(from: (line.product.price * Double(line.quantity)) as NSNumber) ?? "\(Int(line.product.price * Double(line.quantity)))") \(line.product.currency)").font(.subheadline.weight(.medium))
                    }
                }
            }
            Section(appState.t("Shipping & payment")) {
                Text("AURA Demo Storefront, Istanbul").font(.subheadline)
                Text("Visa ending in 4242").font(.caption).foregroundStyle(.secondary)
            }
            Section {
                HStack {
                    Text(appState.t("Items")).foregroundStyle(.secondary)
                    Spacer()
                    Text("\(bag.count)")
                }
                HStack {
                    Text(appState.t("Subtotal")).foregroundStyle(.secondary)
                    Spacer()
                    Text(bag.formattedSubtotal)
                }
                HStack {
                    Text(appState.t("Shipping")).foregroundStyle(.secondary)
                    Spacer()
                    Text(bag.shippingFee == 0 ? appState.t("Free") : bag.formattedShipping)
                }
                HStack {
                    Text(appState.t("Total")).font(.headline)
                    Spacer()
                    Text(bag.formattedTotal).font(.headline)
                }
            }
        }
        .listStyle(.insetGrouped)
        .safeAreaInset(edge: .bottom) {
            BrandPrimaryButton(title: appState.t("Place Order"), systemImage: "lock.fill") {
                placeOrder()
            }
            .padding(16)
            .background(.bar)
        }
    }

    private func placeOrder() {
        let lines = bag.lines
        let total = bag.total
        let transactionId = "AURA-\(UUID().uuidString.prefix(8).uppercased())"

        appState.trackBeginCheckout(lines, total: total)
        appState.trackPurchase(lines, total: total, transactionId: transactionId)

        let order = BagView.Order(id: transactionId, total: bag.formattedTotal, itemCount: bag.count)
        bag.clear()
        confirmedOrder = order
    }
}

#Preview {
    BagView()
        .environment(BagStore())
        .environment(AppState())
        .tint(BrandTheme.teal)
}
