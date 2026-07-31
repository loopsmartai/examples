import Foundation

struct DeepLink: Identifiable, Equatable {
    let id = UUID()
    let product: Product?
    let queryParameters: [String: String]

    init?(url: URL, catalog: CatalogStore) {
        guard let components = URLComponents(url: url, resolvingAgainstBaseURL: false) else { return nil }

        var parameters: [String: String] = [:]
        for item in components.queryItems ?? [] {
            guard let value = item.value, !value.isEmpty else { continue }
            parameters[item.name] = value
        }
        queryParameters = parameters

        let reference = components.path.split(separator: "/").last.map(String.init)
        product = reference.flatMap { catalog.product(reference: $0) }
    }
}
