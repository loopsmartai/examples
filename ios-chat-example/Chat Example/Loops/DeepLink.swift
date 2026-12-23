import Foundation

struct DeepLink: Identifiable, Equatable {
    let id = UUID()
    let productCode: String?
    let queryParameters: [String: String]

    init?(url: URL) {
        guard let components = URLComponents(url: url, resolvingAgainstBaseURL: false) else { return nil }

        var parameters: [String: String] = [:]
        for item in components.queryItems ?? [] {
            guard let value = item.value, !value.isEmpty else { continue }
            parameters[item.name] = value
        }
        queryParameters = parameters

        let segments = components.path.split(separator: "/").map(String.init)
        if let index = segments.firstIndex(of: "products"), index + 1 < segments.count {
            productCode = segments[index + 1]
        } else {
            productCode = parameters["productCode"]
        }
    }
}
