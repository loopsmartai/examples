import Foundation
import LoopsAIChatSDK

enum ChatPresentation: String, CaseIterable, Identifiable {
    case sheet
    case fullScreen

    var id: String { rawValue }

    var title: String {
        switch self {
        case .sheet: return "Bottom sheet"
        case .fullScreen: return "Full screen"
        }
    }
}

struct ChatConfigOverrides {
    var showCloseButton: Bool?
    var closeButtonSlotWidth: CGFloat?
    var headerLayout: LoopsHeaderLayout?
    var agentPath: String?
}

enum TestResult: String, CaseIterable, Identifiable {
    case untested
    case passed
    case failed

    var id: String { rawValue }

    var title: String {
        switch self {
        case .untested: return "Untested"
        case .passed: return "Passed"
        case .failed: return "Failed"
        }
    }

    var systemImage: String {
        switch self {
        case .untested: return "circle"
        case .passed: return "checkmark.circle.fill"
        case .failed: return "xmark.circle.fill"
        }
    }
}

enum ScenarioAction {
    case open
    case openWithProduct
    case search(String)
    case askAboutProduct
    case virtualTryOn
    case suggestSize
}

struct TestScenario: Identifiable {
    let id: String
    let title: String
    let expectation: String
    var action: ScenarioAction = .open
    var presentation: ChatPresentation?
    var overrides = ChatConfigOverrides()

    func request(sampleProduct: Product?) -> ChatRequest {
        let intent: ChatIntent
        var product: Product?
        switch action {
        case .open:
            intent = .open
        case .openWithProduct:
            intent = .open
            product = sampleProduct
        case .search(let query):
            intent = .search(query: query)
        case .askAboutProduct:
            intent = .askAboutProduct(product: sampleProduct?.sdkProductContext ?? [:])
        case .virtualTryOn:
            intent = .virtualTryOn(product: sampleProduct?.sdkProductContext ?? [:])
            product = sampleProduct
        case .suggestSize:
            intent = .suggestSize
            product = sampleProduct
        }
        return ChatRequest(intent: intent, product: product, presentation: presentation, overrides: overrides)
    }

    static let all: [TestScenario] = [
        TestScenario(
            id: "sheet-lab",
            title: "Sheet lab",
            expectation: "Opens a seeded chat with products and outfits. Product details and outfit sheets open below the header, dim the header and the close button, cascade 8 px when stacked, and the close button closes the top sheet first.",
            overrides: ChatConfigOverrides(agentPath: "sheet-lab")
        ),
        TestScenario(
            id: "open-sheet",
            title: "Open as bottom sheet",
            expectation: "Close button top-right, favorites 12 pt to its left, header icons vertically aligned with it. Swipe down or the close button dismisses.",
            presentation: .sheet
        ),
        TestScenario(
            id: "open-full-screen",
            title: "Open full screen",
            expectation: "Chat covers the whole screen below the status bar with the same header. The close button dismisses it.",
            presentation: .fullScreen
        ),
        TestScenario(
            id: "panels-share-header",
            title: "Panels share the header",
            expectation: "History, favorites, product details, cart and try-on screens keep the same header height and position. Panels show a dismiss chevron on the left and leave the close button area free."
        ),
        TestScenario(
            id: "product-search",
            title: "AI product search",
            expectation: "Starts a fresh conversation and shows product results for the query.",
            action: .search("shirt")
        ),
        TestScenario(
            id: "ask-about-product",
            title: "Ask about a product",
            expectation: "The product card appears above the input. No message is sent automatically.",
            action: .askAboutProduct
        ),
        TestScenario(
            id: "virtual-try-on",
            title: "Virtual try-on",
            expectation: "The try-on flow opens for the product and every try-on screen keeps the shared header.",
            action: .virtualTryOn
        ),
        TestScenario(
            id: "suggest-size",
            title: "Size suggestion",
            expectation: "The size guidance flow starts for the product.",
            action: .suggestSize
        ),
        TestScenario(
            id: "product-context",
            title: "Product context",
            expectation: "The assistant answers with the current product in context.",
            action: .openWithProduct
        ),
        TestScenario(
            id: "close-button-hidden",
            title: "Close button hidden",
            expectation: "No native close button and no reserved gap: favorites sit at the right edge. Swipe down dismisses.",
            presentation: .sheet,
            overrides: ChatConfigOverrides(showCloseButton: false)
        ),
        TestScenario(
            id: "wide-close-slot",
            title: "Wider close button slot",
            expectation: "With closeButtonSlotWidth 56, favorites sit 20 pt further from the close button than the default.",
            overrides: ChatConfigOverrides(closeButtonSlotWidth: 56)
        ),
        TestScenario(
            id: "custom-header-layout",
            title: "Custom header layout",
            expectation: "Favorites then history on the left, only the cart on the right next to the close button.",
            overrides: ChatConfigOverrides(headerLayout: LoopsHeaderLayout(left: [.favorites, .history], right: [.cart]))
        ),
        TestScenario(
            id: "product-link",
            title: "Product link",
            expectation: "Go to Product opens the product page in an in-app browser over the chat. Native product routing is not wired in this sample yet."
        ),
    ]
}
