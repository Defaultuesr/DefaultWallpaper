import SwiftUI

@main
struct DefaultWallpaperApp: App {
    @AppStorage("seed") private var seed = 0
    @AppStorage("dark") private var dark = false

    var body: some Scene {
        WindowGroup {
            ContentView()
                .preferredColorScheme(dark ? .dark : .light)
                .tint(seedColors[safe: seed] ?? seedColors[0])
        }
    }
}

extension Array {
    subscript(safe index: Int) -> Element? {
        indices.contains(index) ? self[index] : nil
    }
}
