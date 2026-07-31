import Foundation

extension String {
    func localized(for localeCode: String) -> String {
        guard let path = Bundle.main.path(forResource: localeCode, ofType: "lproj"),
              let bundle = Bundle(path: path) else {
            return NSLocalizedString(self, comment: "")
        }
        return bundle.localizedString(forKey: self, value: nil, table: nil)
    }
}
