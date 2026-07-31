import SwiftUI

struct SparkleIcon: View {
    var size: CGFloat = 14
    var tint: Color? = nil

    private static let brandGradient = LinearGradient(
        colors: [BrandTheme.mint, BrandTheme.teal],
        startPoint: UnitPoint(x: 0.4999, y: 0.3172),
        endPoint: UnitPoint(x: 0.6024, y: 0.6957)
    )

    var body: some View {
        SparkleMark()
            .fill(fillStyle)
            .frame(width: size, height: size)
    }

    private var fillStyle: AnyShapeStyle {
        if let tint { AnyShapeStyle(tint) } else { AnyShapeStyle(Self.brandGradient) }
    }
}

private struct SparkleMark: Shape {
    func path(in rect: CGRect) -> Path {
        var path = Path()

        path.move(to: CGPoint(x: 14.2522, y: 12.2367))
        path.addCurve(to: CGPoint(x: 12.069, y: 18.125), control1: CGPoint(x: 12.7819, y: 13.743), control2: CGPoint(x: 12.2917, y: 16.9838))
        path.addCurve(to: CGPoint(x: 9.8857, y: 12.2366), control1: CGPoint(x: 11.8462, y: 16.9838), control2: CGPoint(x: 11.3561, y: 13.7429))
        path.addCurve(to: CGPoint(x: 4.13793, y: 10), control1: CGPoint(x: 8.41534, y: 10.7303), control2: CGPoint(x: 5.51918, y: 10.1826))
        path.addCurve(to: CGPoint(x: 9.8857, y: 7.76335), control1: CGPoint(x: 5.51918, y: 9.81742), control2: CGPoint(x: 8.41534, y: 9.26967))
        path.addCurve(to: CGPoint(x: 12.069, y: 1.875), control1: CGPoint(x: 11.3561, y: 6.25703), control2: CGPoint(x: 11.8462, y: 3.01615))
        path.addCurve(to: CGPoint(x: 14.2522, y: 7.76329), control1: CGPoint(x: 12.2917, y: 3.01615), control2: CGPoint(x: 12.7819, y: 6.25697))
        path.addCurve(to: CGPoint(x: 20, y: 10), control1: CGPoint(x: 15.7226, y: 9.26961), control2: CGPoint(x: 18.6188, y: 9.81741))
        path.addCurve(to: CGPoint(x: 14.2522, y: 12.2367), control1: CGPoint(x: 18.6188, y: 10.1826), control2: CGPoint(x: 15.7226, y: 10.7303))
        path.closeSubpath()

        path.move(to: CGPoint(x: 4.39752, y: 6.19236))
        path.addCurve(to: CGPoint(x: 3.44828, y: 8.64583), control1: CGPoint(x: 3.75823, y: 6.81999), control2: CGPoint(x: 3.54514, y: 8.17035))
        path.addCurve(to: CGPoint(x: 2.49903, y: 6.19233), control1: CGPoint(x: 3.35142, y: 8.17035), control2: CGPoint(x: 3.13832, y: 6.81997))
        path.addCurve(to: CGPoint(x: 0, y: 5.26042), control1: CGPoint(x: 1.85974, y: 5.5647), control2: CGPoint(x: 0.600542, y: 5.3365))
        path.addCurve(to: CGPoint(x: 2.49903, y: 4.32848), control1: CGPoint(x: 0.600542, y: 5.18434), control2: CGPoint(x: 1.85974, y: 4.95611))
        path.addCurve(to: CGPoint(x: 3.44828, y: 1.875), control1: CGPoint(x: 3.13832, y: 3.70085), control2: CGPoint(x: 3.35142, y: 2.35048))
        path.addCurve(to: CGPoint(x: 4.39752, y: 4.32845), control1: CGPoint(x: 3.54514, y: 2.35048), control2: CGPoint(x: 3.75823, y: 3.70082))
        path.addCurve(to: CGPoint(x: 6.89655, y: 5.26042), control1: CGPoint(x: 5.03681, y: 4.95609), control2: CGPoint(x: 6.29601, y: 5.18434))
        path.addCurve(to: CGPoint(x: 4.39752, y: 6.19236), control1: CGPoint(x: 6.29601, y: 5.33649), control2: CGPoint(x: 5.03681, y: 5.56472))
        path.closeSubpath()

        let scale = min(rect.width, rect.height) / 20
        return path.applying(CGAffineTransform(scaleX: scale, y: scale))
    }
}
